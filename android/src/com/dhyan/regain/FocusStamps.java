package com.dhyan.regain.v4;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.text.TextUtils;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Regain-style Ruled Paper Study Photo Stamp Journal with camera proof, postage-stamp polaroids, yellow marker total, and Certified green seal. */
final class FocusStamps {
 private static File stampsDir(Context c) {
  File d = new File(c.getFilesDir(), "stamps");
  if (!d.exists()) d.mkdirs();
  return d;
 }

 private static File indexFile(Context c) {
  return new File(stampsDir(c), "index.json");
 }

 static synchronized JSONObject loadIndex(Context c) {
  File f = indexFile(c);
  if (!f.exists()) return new JSONObject();
  try (FileInputStream is = new FileInputStream(f)) {
   String txt = NativeStore.read(is).trim();
   return txt.isEmpty() ? new JSONObject() : new JSONObject(txt);
  } catch (Exception e) {
   return new JSONObject();
  }
 }

 private static synchronized void saveIndex(Context c, JSONObject obj) {
  try (FileOutputStream os = new FileOutputStream(indexFile(c))) {
   os.write(obj.toString().getBytes("UTF-8"));
  } catch (Exception ignored) {}
 }

 static synchronized JSONArray listDay(Context c, String dayKey) {
  JSONArray arr = loadIndex(c).optJSONArray(dayKey);
  return arr == null ? new JSONArray() : arr;
 }

 static int countForDay(Context c, String dayKey) {
  return listDay(c, dayKey).length();
 }

 static int totalPhotoCount(Context c) {
  JSONObject idx = loadIndex(c);
  int n = 0;
  Iterator<String> it = idx.keys();
  while (it.hasNext()) {
   JSONArray a = idx.optJSONArray(it.next());
   if (a != null) n += a.length();
  }
  return n;
 }

 static String shiftDay(String dayKey, int deltaDays) {
  try {
   SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
   Date d = fmt.parse(dayKey);
   Calendar cal = Calendar.getInstance();
   if (d != null) cal.setTime(d);
   cal.add(Calendar.DAY_OF_MONTH, deltaDays);
   return fmt.format(cal.getTime());
  } catch (Exception e) {
   return J.day(SyncClock.now() + deltaDays * 86400000L);
  }
 }

 static String formatDatePill(String dayKey) {
  try {
   Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dayKey);
   return new SimpleDateFormat("EEE, d MMM", Locale.US).format(d);
  } catch (Exception e) {
   return dayKey;
  }
 }

 static long dayStudyMs(NativeStore s, String dayKey) {
  long total = 0;
  JSONArray sessions = s.all("session");
  for (int i = 0; i < sessions.length(); i++) {
   JSONObject se = sessions.optJSONObject(i);
   if (se == null || !"focus".equals(se.optString("mode"))) continue;
   if (dayKey.equals(J.day(se.optLong("endedAt")))) total += Math.max(0, se.optLong("durationMs"));
  }
  JSONArray stamps = listDay(s.context, dayKey);
  long photoSum = 0;
  for (int i = 0; i < stamps.length(); i++) photoSum += Math.max(0, stamps.optJSONObject(i).optLong("durationMs"));
  return Math.max(total, photoSum);
 }

 static String reflectionQuote(long studyMs, int photoCount) {
  if (studyMs <= 0 && photoCount == 0) return "Blank page.\nStart a session and snap your desk.";
  double hrs = studyMs / 3600000.0;
  if (hrs >= 5.0) return "A long, deep stretch.\nRare, and you did it.";
  if (hrs >= 2.0) return "Steady momentum.\nBuilding real depth today.";
  return "A quiet start.\nEvery focused block adds up.";
 }

 /** Decodes a captured or picked Uri, fixes EXIF rotation, downscales to <= 820px, and stores as JPEG in files/stamps/. */
 static synchronized JSONObject savePhotoFromUri(Context c, Uri sourceUri, String dayKey, long durationMs, String caption) throws Exception {
  File dir = stampsDir(c);
  File temp = new File(dir, "tmp_decode.jpg");
  try (InputStream is = c.getContentResolver().openInputStream(sourceUri); FileOutputStream os = new FileOutputStream(temp)) {
   if (is == null) throw new IOException("Could not open selected image.");
   byte[] buf = new byte[16384];
   int n;
   while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
  }
  BitmapFactory.Options bounds = new BitmapFactory.Options();
  bounds.inJustDecodeBounds = true;
  BitmapFactory.decodeFile(temp.getAbsolutePath(), bounds);
  int maxSide = Math.max(bounds.outWidth, bounds.outHeight);
  int sample = 1;
  while (maxSide / (sample * 2) >= 820) sample *= 2;
  BitmapFactory.Options opts = new BitmapFactory.Options();
  opts.inSampleSize = sample;
  Bitmap bmp = BitmapFactory.decodeFile(temp.getAbsolutePath(), opts);
  if (bmp == null) throw new IOException("Could not decode photo.");

  int rot = 0;
  try {
   ExifInterface ex = new ExifInterface(temp.getAbsolutePath());
   int ori = ex.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
   if (ori == ExifInterface.ORIENTATION_ROTATE_90) rot = 90;
   else if (ori == ExifInterface.ORIENTATION_ROTATE_180) rot = 180;
   else if (ori == ExifInterface.ORIENTATION_ROTATE_270) rot = 270;
  } catch (Exception ignored) {}
  temp.delete();

  float scale = Math.min(1f, 820f / Math.max(bmp.getWidth(), bmp.getHeight()));
  Matrix mx = new Matrix();
  if (scale < 0.99f) mx.postScale(scale, scale);
  if (rot != 0) mx.postRotate(rot);
  Bitmap clean = (scale < 0.99f || rot != 0) ? Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), mx, true) : bmp;
  if (clean != bmp) bmp.recycle();

  String id = "ps_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 900 + 100);
  String fileName = id + ".jpg";
  File outFile = new File(dir, fileName);
  try (FileOutputStream fos = new FileOutputStream(outFile)) {
   clean.compress(Bitmap.CompressFormat.JPEG, 82, fos);
  }
  clean.recycle();

  JSONObject idx = loadIndex(c);
  JSONArray list = idx.optJSONArray(dayKey);
  if (list == null) list = new JSONArray();
  double[] tilts = {-3.2, 2.5, -2.1, 3.0, -1.7};
  long dur = Math.max(60000L, durationMs);
  String cap = caption != null && !caption.trim().isEmpty() ? caption.trim() : J.duration(dur);
  JSONObject item = J.o("id", id, "file", fileName, "durationMs", dur, "caption", cap, "tilt", tilts[list.length() % tilts.length], "createdAt", System.currentTimeMillis());
  list.put(item);
  J.set(idx, dayKey, list);
  saveIndex(c, idx);
  return item;
 }

 static synchronized void deletePhoto(Context c, String dayKey, String id) {
  JSONObject idx = loadIndex(c);
  JSONArray list = idx.optJSONArray(dayKey);
  if (list == null) return;
  JSONArray next = new JSONArray();
  for (int i = 0; i < list.length(); i++) {
   JSONObject item = list.optJSONObject(i);
   if (item == null) continue;
   if (id.equals(item.optString("id"))) {
    new File(stampsDir(c), item.optString("file")).delete();
   } else {
    next.put(item);
   }
  }
  if (next.length() > 0) J.set(idx, dayKey, next);
  else idx.remove(dayKey);
  saveIndex(c, idx);
 }

 static void slam(View sealView) {
  if (sealView == null || !NativeUI.motion(sealView.getContext())) return;
  sealView.animate().cancel();
  sealView.setScaleX(1.7f);
  sealView.setScaleY(1.7f);
  sealView.setRotation(-18f);
  sealView.setAlpha(0.65f);
  sealView.animate().scaleX(1f).scaleY(1f).rotation(-8f).alpha(1f).setDuration(420).setInterpolator(new OvershootInterpolator(2.0f)).start();
 }

 static Bitmap decodeThumb(Context c, String fileName) {
  try {
   File f = new File(stampsDir(c), fileName);
   if (!f.exists()) return null;
   return BitmapFactory.decodeFile(f.getAbsolutePath());
  } catch (Exception e) {
   return null;
  }
 }

 interface DayChanged { void onDay(String dayKey); }

 /** Renders the Ruled Paper Study Photo Stamp Notebook Card matching the user's screenshot. */
 static LinearLayout journalCard(MainActivity host, NativeStore s, String dayKey, DayChanged onDayChanged) {
  Context c = host;
  LinearLayout sheet = new LinearLayout(c);
  sheet.setOrientation(LinearLayout.VERTICAL);
  sheet.setPadding(NativeUI.dp(c, 18), NativeUI.dp(c, 16), NativeUI.dp(c, 18), NativeUI.dp(c, 16));
  sheet.setBackground(new RuledNotebookDrawable(c));
  sheet.setElevation(NativeUI.dp(c, 8));
  sheet.setClipChildren(false);
  sheet.setClipToPadding(false);

  // Top Bar: Camera + Gallery action buttons (left) & Date Navigation Pill (right)
  LinearLayout topBar = new LinearLayout(c);
  topBar.setOrientation(LinearLayout.HORIZONTAL);
  topBar.setGravity(Gravity.CENTER_VERTICAL);

  Button camBtn = new Button(c);
  camBtn.setAllCaps(false);
  camBtn.setText("📷 Take Photo");
  camBtn.setTextSize(12.5f);
  camBtn.setTypeface(NativeUI.font(c, true));
  camBtn.setTextColor(0xffffffff);
  camBtn.setPadding(NativeUI.dp(c, 14), NativeUI.dp(c, 6), NativeUI.dp(c, 14), NativeUI.dp(c, 6));
  camBtn.setMinHeight(NativeUI.dp(c, 36));
  camBtn.setMinimumHeight(NativeUI.dp(c, 36));
  camBtn.setStateListAnimator(null);
  GradientDrawable camBg = new GradientDrawable();
  camBg.setColor(0xff064e3b);
  camBg.setCornerRadius(NativeUI.dp(c, 20));
  camBg.setStroke(NativeUI.dp(c, 1), 0xff10b981);
  camBtn.setBackground(camBg);
  NativeUI.attachPressDepth(camBtn);
  camBtn.setOnClickListener(v -> host.promptAddPhotoStamp(dayKey, true));
  topBar.addView(camBtn);

  Button galBtn = new Button(c);
  galBtn.setAllCaps(false);
  galBtn.setText("Gallery");
  galBtn.setTextSize(12f);
  galBtn.setTypeface(NativeUI.font(c, true));
  galBtn.setTextColor(0xff1e293b);
  galBtn.setPadding(NativeUI.dp(c, 11), NativeUI.dp(c, 6), NativeUI.dp(c, 11), NativeUI.dp(c, 6));
  galBtn.setMinHeight(NativeUI.dp(c, 36));
  galBtn.setMinimumHeight(NativeUI.dp(c, 36));
  galBtn.setStateListAnimator(null);
  GradientDrawable galBg = new GradientDrawable();
  galBg.setColor(0xffffffff);
  galBg.setCornerRadius(NativeUI.dp(c, 18));
  galBg.setStroke(NativeUI.dp(c, 1), 0xffcbd5e1);
  galBtn.setBackground(galBg);
  LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(-2, -2);
  gLp.leftMargin = NativeUI.dp(c, 8);
  topBar.addView(galBtn, gLp);
  galBtn.setOnClickListener(v -> host.promptAddPhotoStamp(dayKey, false));

  topBar.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));

  // Right date switcher pill: ‹ Thu, 3 Dec ›
  LinearLayout navWrap = new LinearLayout(c);
  navWrap.setOrientation(LinearLayout.HORIZONTAL);
  navWrap.setGravity(Gravity.CENTER_VERTICAL);
  TextView prev = dateNavArrow(c, "‹", true, () -> onDayChanged.onDay(shiftDay(dayKey, -1)));
  navWrap.addView(prev);

  TextView pill = new TextView(c);
  pill.setText(formatDatePill(dayKey));
  pill.setTextSize(12.5f);
  pill.setTextColor(0xff1e293b);
  pill.setTypeface(NativeUI.font(c, true));
  pill.setPadding(NativeUI.dp(c, 10), NativeUI.dp(c, 5), NativeUI.dp(c, 10), NativeUI.dp(c, 5));
  GradientDrawable pillBg = new GradientDrawable();
  pillBg.setColor(0xf2ffffff);
  pillBg.setCornerRadius(NativeUI.dp(c, 8));
  pillBg.setStroke(NativeUI.dp(c, 1), 0xffcbd5e1);
  pill.setBackground(pillBg);
  LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(-2, -2);
  pLp.leftMargin = NativeUI.dp(c, 4);
  pLp.rightMargin = NativeUI.dp(c, 4);
  navWrap.addView(pill, pLp);

  boolean isToday = J.day(SyncClock.now()).equals(dayKey);
  TextView next = dateNavArrow(c, "›", !isToday, () -> onDayChanged.onDay(shiftDay(dayKey, 1)));
  navWrap.addView(next);
  topBar.addView(navWrap);
  sheet.addView(topBar);

  // Horizontal photo stamps rail
  JSONArray photos = listDay(c, dayKey);
  HorizontalScrollView railScroll = new HorizontalScrollView(c);
  railScroll.setHorizontalScrollBarEnabled(false);
  railScroll.setClipChildren(false);
  railScroll.setClipToPadding(false);
  LinearLayout rail = new LinearLayout(c);
  rail.setOrientation(LinearLayout.HORIZONTAL);
  rail.setGravity(Gravity.CENTER_VERTICAL);
  rail.setClipChildren(false);
  rail.setClipToPadding(false);
  rail.setPadding(NativeUI.dp(c, 4), NativeUI.dp(c, 14), NativeUI.dp(c, 4), NativeUI.dp(c, 14));

  if (photos.length() == 0) {
   LinearLayout emptyBox = new LinearLayout(c);
   emptyBox.setOrientation(LinearLayout.VERTICAL);
   emptyBox.setPadding(NativeUI.dp(c, 18), NativeUI.dp(c, 16), NativeUI.dp(c, 18), NativeUI.dp(c, 16));
   GradientDrawable dash = new GradientDrawable();
   dash.setColor(0xb8ffffff);
   dash.setCornerRadius(NativeUI.dp(c, 14));
   dash.setStroke(NativeUI.dp(c, 1.5f), 0xff94a3b8, NativeUI.dp(c, 6), NativeUI.dp(c, 5));
   emptyBox.setBackground(dash);
   TextView et = new TextView(c);
   et.setText("📷 Snap your notebook or study setup");
   et.setTextSize(14);
   et.setTypeface(NativeUI.font(c, true));
   et.setTextColor(0xff1e293b);
   TextView es = new TextView(c);
   es.setText("Each photo turns into a perforated study stamp with duration.");
   es.setTextSize(12);
   es.setTextColor(0xff64748b);
   es.setPadding(0, NativeUI.dp(c, 4), 0, 0);
   emptyBox.addView(et);
   emptyBox.addView(es);
   emptyBox.setOnClickListener(v -> host.promptAddPhotoStamp(dayKey, true));
   rail.addView(emptyBox);
  } else {
   for (int i = 0; i < photos.length(); i++) {
    JSONObject item = photos.optJSONObject(i);
    if (item == null) continue;
    PerforatedPhotoView polaroid = new PerforatedPhotoView(c, item);
    LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(NativeUI.dp(c, 126), NativeUI.dp(c, 162));
    fLp.rightMargin = NativeUI.dp(c, 14);
    polaroid.setOnClickListener(v -> showPhotoDetailDialog(host, dayKey, item));
    rail.addView(polaroid, fLp);
   }
  }
  railScroll.addView(rail);
  sheet.addView(railScroll);

  // Bottom summary row: "Studied that day" + Yellow marker total + reflection + Certified Green Seal
  long studyMs = dayStudyMs(s, dayKey);
  boolean stamped = studyMs > 0 || photos.length() > 0;

  LinearLayout bottom = new LinearLayout(c);
  bottom.setOrientation(LinearLayout.HORIZONTAL);
  bottom.setGravity(Gravity.BOTTOM);
  bottom.setPadding(0, NativeUI.dp(c, 8), 0, 0);

  LinearLayout leftCol = new LinearLayout(c);
  leftCol.setOrientation(LinearLayout.VERTICAL);
  TextView studiedLbl = new TextView(c);
  studiedLbl.setText("Studied that day");
  studiedLbl.setTextSize(13.5f);
  studiedLbl.setTextColor(0xff525866);
  studiedLbl.setTypeface(NativeUI.font(c, false));
  leftCol.addView(studiedLbl);

  TextView totalVal = new TextView(c);
  totalVal.setText(J.duration(studyMs));
  totalVal.setTextSize(28f);
  totalVal.setTextColor(0xff111827);
  totalVal.setTypeface(NativeUI.font(c, true));
  totalVal.setPadding(NativeUI.dp(c, 8), NativeUI.dp(c, 2), NativeUI.dp(c, 12), NativeUI.dp(c, 3));
  totalVal.setBackground(new YellowMarkerDrawable(c));
  LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(-2, -2);
  tvLp.topMargin = NativeUI.dp(c, 4);
  tvLp.bottomMargin = NativeUI.dp(c, 8);
  leftCol.addView(totalVal, tvLp);

  TextView quote = new TextView(c);
  quote.setText(reflectionQuote(studyMs, photos.length()));
  quote.setTextSize(13.5f);
  quote.setTextColor(0xff1f2937);
  quote.setLineSpacing(NativeUI.dp(c, 2), 1.08f);
  quote.setTypeface(NativeUI.font(c, false));
  leftCol.addView(quote);
  bottom.addView(leftCol, new LinearLayout.LayoutParams(0, -2, 1f));

  CertifiedSealView seal = new CertifiedSealView(c, stamped);
  LinearLayout.LayoutParams sealLp = new LinearLayout.LayoutParams(NativeUI.dp(c, 102), NativeUI.dp(c, 102));
  sealLp.leftMargin = NativeUI.dp(c, 8);
  seal.setOnClickListener(v -> {
   v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
   slam(seal);
  });
  bottom.addView(seal, sealLp);
  sheet.addView(bottom);
  return sheet;
 }

 private static TextView dateNavArrow(Context c, String label, boolean enabled, Runnable onClick) {
  TextView tv = new TextView(c);
  tv.setText(label);
  tv.setTextSize(16);
  tv.setGravity(Gravity.CENTER);
  tv.setTypeface(NativeUI.font(c, true));
  tv.setTextColor(enabled ? 0xff1e293b : 0xffcbd5e1);
  GradientDrawable bg = new GradientDrawable();
  bg.setColor(0xe0ffffff);
  bg.setCornerRadius(NativeUI.dp(c, 8));
  bg.setStroke(NativeUI.dp(c, 1), 0xffd1d5db);
  tv.setBackground(bg);
  tv.setLayoutParams(new LinearLayout.LayoutParams(NativeUI.dp(c, 28), NativeUI.dp(c, 28)));
  tv.setEnabled(enabled);
  if (enabled) tv.setOnClickListener(v -> onClick.run());
  return tv;
 }

 static void showPhotoDetailDialog(MainActivity host, String dayKey, JSONObject item) {
  LinearLayout box = new LinearLayout(host);
  box.setOrientation(LinearLayout.VERTICAL);
  box.setPadding(NativeUI.dp(host, 20), NativeUI.dp(host, 12), NativeUI.dp(host, 20), NativeUI.dp(host, 16));
  Bitmap bmp = decodeThumb(host, item.optString("file"));
  if (bmp != null) {
   ImageView iv = new ImageView(host);
   iv.setImageBitmap(bmp);
   iv.setAdjustViewBounds(true);
   iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
   box.addView(iv, new LinearLayout.LayoutParams(-1, NativeUI.dp(host, 340)));
  }
  TextView cap = new TextView(host);
  cap.setText("Session duration: " + item.optString("caption", J.duration(item.optLong("durationMs"))));
  cap.setTextSize(15);
  cap.setTypeface(NativeUI.font(host, true));
  cap.setTextColor(AppAppearance.ink(host));
  cap.setPadding(0, NativeUI.dp(host, 12), 0, 0);
  box.addView(cap);

  new AlertDialog.Builder(host)
   .setTitle("Study Photo Stamp")
   .setView(box)
   .setNegativeButton("Close", null)
   .setNeutralButton("Delete Stamp", (d, w) -> {
    deletePhoto(host, dayKey, item.optString("id"));
    host.render();
    host.toast("Photo stamp removed.");
   })
   .show();
 }

 /** Ruled notebook paper background with horizontal gray lines and rounded sheet corners. */
 static final class RuledNotebookDrawable extends Drawable {
  private final Context c;
  private final Paint paper = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint rule = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final RectF rect = new RectF();
  private final float r;
  private final float step;

  RuledNotebookDrawable(Context c) {
   this.c = c;
   this.r = NativeUI.dp(c, 26);
   this.step = NativeUI.dp(c, 26);
   paper.setColor(0xfffafafa);
   rule.setColor(0xffe5e7eb);
   rule.setStrokeWidth(NativeUI.dp(c, 1));
   border.setStyle(Paint.Style.STROKE);
   border.setStrokeWidth(NativeUI.dp(c, 1));
   border.setColor(0x220f172a);
  }

  @Override public void draw(Canvas canvas) {
   rect.set(getBounds());
   Path clip = new Path();
   clip.addRoundRect(rect, r, r, Path.Direction.CW);
   int save = canvas.save();
   canvas.clipPath(clip);
   canvas.drawColor(0xfffafafa);
   float y = NativeUI.dp(c, 28);
   while (y < rect.bottom - NativeUI.dp(c, 12)) {
    canvas.drawLine(rect.left, y, rect.right, y, rule);
    y += step;
   }
   canvas.restoreToCount(save);
   canvas.drawRoundRect(rect, r, r, border);
  }

  @Override public void setAlpha(int a) {}
  @Override public void setColorFilter(ColorFilter cf) {}
  @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
 }

 /** Yellow highlighter swipe drawable placed directly behind the daily total. */
 static final class YellowMarkerDrawable extends Drawable {
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final float r;
  YellowMarkerDrawable(Context c) {
   this.r = NativeUI.dp(c, 8);
   p.setColor(0xfffde047);
  }
  @Override public void draw(Canvas canvas) {
   Rect b = getBounds();
   RectF rf = new RectF(b.left, b.top + b.height() * 0.16f, b.right, b.bottom - b.height() * 0.08f);
   canvas.save();
   canvas.rotate(-1.1f, rf.centerX(), rf.centerY());
   canvas.drawRoundRect(rf, r, r, p);
   canvas.restore();
  }
  @Override public void setAlpha(int a) {}
  @Override public void setColorFilter(ColorFilter cf) {}
  @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
 }

 /** Postage-stamp perforated polaroid card with custom scalloped edge cutouts and caption. */
 static final class PerforatedPhotoView extends View {
  private final Bitmap bmp;
  private final String caption;
  private final float tilt;
  private final Paint white = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
  private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Rect src = new Rect();
  private final RectF dst = new RectF();

  PerforatedPhotoView(Context c, JSONObject item) {
   super(c);
   this.bmp = decodeThumb(c, item.optString("file"));
   this.caption = item.optString("caption", J.duration(item.optLong("durationMs", 3600000)));
   this.tilt = (float) item.optDouble("tilt", -2.5);
   white.setColor(0xffffffff);
   shadow.setColor(0x280f172a);
   textPaint.setColor(0xff1e293b);
   textPaint.setTypeface(NativeUI.font(c, true));
   textPaint.setTextSize(NativeUI.dp(c, 12));
   setRotation(tilt);
  }

  @Override protected void onDraw(Canvas canvas) {
   float w = getWidth(), h = getHeight();
   if (w <= 0 || h <= 0) return;
   float m = NativeUI.dp(getContext(), 5);
   float tooth = NativeUI.dp(getContext(), 4.2f);
   Path stamp = buildStampPath(m, m, w - m, h - m, tooth);
   canvas.save();
   canvas.translate(NativeUI.dp(getContext(), 2), NativeUI.dp(getContext(), 3));
   canvas.drawPath(stamp, shadow);
   canvas.restore();
   canvas.drawPath(stamp, white);

   float pad = NativeUI.dp(getContext(), 12);
   float capH = NativeUI.dp(getContext(), 22);
   dst.set(pad, pad, w - pad, h - pad - capH);
   if (bmp != null) {
    // Center crop bitmap into dst
    float bw = bmp.getWidth(), bh = bmp.getHeight();
    float scale = Math.max(dst.width() / bw, dst.height() / bh);
    float cw = dst.width() / scale, ch = dst.height() / scale;
    src.set((int) ((bw - cw) / 2f), (int) ((bh - ch) / 2f), (int) ((bw + cw) / 2f), (int) ((bh + ch) / 2f));
    canvas.drawBitmap(bmp, src, dst, imgPaint);
   } else {
    Paint ph = new Paint();
    ph.setColor(0xffe2e8f0);
    canvas.drawRect(dst, ph);
   }
   canvas.drawText(caption, pad, h - NativeUI.dp(getContext(), 13), textPaint);
  }

  private Path buildStampPath(float l, float t, float r, float b, float step) {
   Path p = new Path();
   p.moveTo(l, t);
   for (float x = l; x < r; x += step * 2f) {
    p.lineTo(Math.min(r, x + step), t - step * 0.45f);
    p.lineTo(Math.min(r, x + step * 2f), t);
   }
   for (float y = t; y < b; y += step * 2f) {
    p.lineTo(r + step * 0.45f, Math.min(b, y + step));
    p.lineTo(r, Math.min(b, y + step * 2f));
   }
   for (float x = r; x > l; x -= step * 2f) {
    p.lineTo(Math.max(l, x - step), b + step * 0.45f);
    p.lineTo(Math.max(l, x - step * 2f), b);
   }
   for (float y = b; y > t; y -= step * 2f) {
    p.lineTo(l - step * 0.45f, Math.max(t, y - step));
    p.lineTo(l, Math.max(t, y - step * 2f));
   }
   p.close();
   return p;
  }
 }

 /** Circular official green REAURA CERTIFIED stamp with curved text and hourglass center. */
 static final class CertifiedSealView extends View {
  private final boolean active;
  private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

  CertifiedSealView(Context c, boolean active) {
   super(c);
   this.active = active;
   int ink = active ? 0xff3b8d3e : 0x606b7280;
   ring.setStyle(Paint.Style.STROKE);
   ring.setColor(ink);
   fill.setStyle(Paint.Style.FILL);
   fill.setColor(ink);
   text.setColor(ink);
   text.setTypeface(NativeUI.font(c, true));
   text.setTextSize(NativeUI.dp(c, 9.2f));
   text.setLetterSpacing(0.14f);
   setRotation(-8f);
  }

  @Override protected void onDraw(Canvas canvas) {
   float w = getWidth(), h = getHeight();
   if (w <= 0 || h <= 0) return;
   float cx = w / 2f, cy = h / 2f;
   float rOut = Math.min(cx, cy) - NativeUI.dp(getContext(), 3);
   ring.setStrokeWidth(NativeUI.dp(getContext(), 2.2f));
   canvas.drawCircle(cx, cy, rOut, ring);
   ring.setStrokeWidth(NativeUI.dp(getContext(), 1f));
   canvas.drawCircle(cx, cy, rOut * 0.91f, ring);
   ring.setStrokeWidth(NativeUI.dp(getContext(), 1.3f));
   canvas.drawCircle(cx, cy, rOut * 0.56f, ring);

   Path txtPath = new Path();
   txtPath.addCircle(cx, cy, rOut * 0.69f, Path.Direction.CW);
   canvas.drawTextOnPath("· REAURA · CERTIFIED · REAURA · CERTIFIED", txtPath, 0, NativeUI.dp(getContext(), 2.5f), text);

   // Center Hourglass Silhouette
   float hr = rOut * 0.25f;
   Path hg = new Path();
   hg.moveTo(cx - hr, cy - hr);
   hg.lineTo(cx + hr, cy - hr);
   hg.lineTo(cx + hr * 0.25f, cy - hr * 0.1f);
   hg.lineTo(cx + hr * 0.25f, cy + hr * 0.1f);
   hg.lineTo(cx + hr, cy + hr);
   hg.lineTo(cx - hr, cy + hr);
   hg.lineTo(cx - hr * 0.25f, cy + hr * 0.1f);
   hg.lineTo(cx - hr * 0.25f, cy - hr * 0.1f);
   hg.close();
   canvas.drawPath(hg, fill);
  }
 }
}
