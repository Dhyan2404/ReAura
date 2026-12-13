package com.dhyan.regain.v4;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.util.SizeF;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

/** Responsive Liquid Glass goal card using the user's original character assets. */
public class GoalWidget extends AppWidgetProvider {
 private static final String PREFS = "widget_style";
 private static final String KEY_PRESET = "glassPreset";
 private static final String KEY_OPACITY = "bgOpacity";
 private static final String KEY_CORNER = "cornerDp";
 private static final String KEY_MASCOT = "showMascot";
 private static final String KEY_RING = "showRing";
 private static final String KEY_SUBTITLE = "showSubtitle";
 private static final String KEY_SCALE = "contentScale";

 private static final String DEFAULT_PRESET = "liquid";
 private static final int DEFAULT_OPACITY = 88;
 private static final int DEFAULT_CORNER = 24;
 private static final int DEFAULT_SCALE = 100;

 private static final String[] PRESET_IDS = {"liquid", "obsidian", "aurora", "frosted", "wallpaper"};
 private static final String[] PRESET_LABELS = {"Liquid", "Obsidian", "Aurora", "Frosted", "Wallpaper"};

 private static final android.util.LruCache<String, Bitmap> faces = new android.util.LruCache<>(6);

 public static void updateAll(Context c) {
  AppWidgetManager m = AppWidgetManager.getInstance(c);
  if (m == null) return;
  new GoalWidget().onUpdate(c, m, m.getAppWidgetIds(new ComponentName(c, GoalWidget.class)));
 }

 @Override
 public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) {
  onUpdate(c, m, new int[]{id});
 }

 static synchronized Bitmap face(Context c, String state) throws java.io.IOException {
  Bitmap cached = faces.get(state);
  if (cached != null && !cached.isRecycled()) return cached;
  try (java.io.InputStream stream = c.getAssets().open("media/goal-" + state + ".webp")) {
   Bitmap result = BitmapFactory.decodeStream(stream);
   if (result != null) faces.put(state, result);
   return result;
  }
 }

 private static Bitmap safeFace(Context c, String state) {
  try { return face(c, state); } catch (Exception ignored) { return null; }
 }

 private static String duration(int n) {
  int mins = Math.max(0, n);
  return (mins / 60) + "h " + (mins % 60) + "m";
 }

 private static int clamp(int v, int min, int max) {
  return Math.max(min, Math.min(max, v));
 }

 private static float clamp(float v, float min, float max) {
  return Math.max(min, Math.min(max, v));
 }

 private static int withAlpha(int color, int alpha) {
  return (color & 0x00ffffff) | (clamp(alpha, 0, 255) << 24);
 }

 private static String sanitizePreset(String preset) {
  if (preset != null) {
   for (String id : PRESET_IDS) {
    if (id.equals(preset)) return id;
   }
  }
  return DEFAULT_PRESET;
 }

 private static SharedPreferences prefs(Context c) {
  return c.getSharedPreferences(PREFS, 0);
 }

 private static RemoteViews view(Context c, JSONObject j, float wDp, float hDp) {
  float safeW = Math.max(80f, wDp);
  float safeH = Math.max(48f, hDp);
  float densityScale = clamp(c.getResources().getDisplayMetrics().density, 2f, 2.5f);
  int pxW = Math.max(80, Math.round(safeW * densityScale));
  int pxH = Math.max(48, Math.round(safeH * densityScale));
  long area = (long) pxW * (long) pxH;
  if (area > 220000L) {
   double k = Math.sqrt(220000.0 / area);
   pxW = Math.max(80, (int) Math.round(pxW * k));
   pxH = Math.max(48, (int) Math.round(pxH * k));
  }

  RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.goal_widget);
  v.setImageViewBitmap(R.id.widget_art, drawInternal(c, j, pxW, pxH, safeW, safeH));
  v.setContentDescription(R.id.widget_art,
   "Daily study goal: " + duration(GoalProjection.minutes(j, SyncClock.now()))
    + " of " + duration(Math.max(1, j.optInt("goalMinutes", 120))) + ". Tap to open Stillpoint.");
  v.setOnClickPendingIntent(R.id.widget_root,
   PendingIntent.getActivity(c, 800,
    new Intent(c, MainActivity.class).putExtra("page", "Today"),
    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
  return v;
 }

 @Override
 public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
  if (ids == null || ids.length == 0) return;
  try {
   JSONObject j = new JSONObject(c.getSharedPreferences("regain_native", 0).getString("config", "{}"));
   boolean landscape = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
   for (int id : ids) {
    Bundle o = m.getAppWidgetOptions(id);
    if (o == null) o = Bundle.EMPTY;
    RemoteViews views = null;
    if (Build.VERSION.SDK_INT >= 31) {
     ArrayList<SizeF> sizes = o.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);
     if (sizes != null && !sizes.isEmpty()) {
      Map<SizeF, RemoteViews> layout = new LinkedHashMap<>();
      for (SizeF size : sizes) {
       if (size != null && size.getWidth() > 0 && size.getHeight() > 0 && layout.size() < 6) {
        layout.put(size, view(c, j, size.getWidth(), size.getHeight()));
       }
      }
      if (!layout.isEmpty()) views = new RemoteViews(layout);
     }
    }
    if (views == null) {
     int minW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
     int maxW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0);
     int minH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
     int maxH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
     int w = landscape ? (maxW > 0 ? maxW : minW) : (minW > 0 ? minW : maxW);
     int h = landscape ? (minH > 0 ? minH : maxH) : (maxH > 0 ? maxH : minH);
     if (w <= 0) w = 250;
     if (h <= 0) h = 130;
     views = view(c, j, w, h);
    }
    m.updateAppWidget(id, views);
   }
  } catch (Exception ignored) {
  }
 }

 static Bitmap draw(Context c, JSONObject j, int width, int height) {
  int safeW = Math.max(1, width);
  int safeH = Math.max(1, height);
  return drawInternal(c, j, safeW, safeH, safeW / 2f, safeH / 2f);
 }

 private static final class Palette {
  int ink, soft, accentStart, accentEnd, ringTrack, ringWell;
 }

 private static Palette paintGlassBackground(
  Context c, Canvas cv, Paint p, float w, float h, float corner, String preset, int bgOpacity, boolean light
 ) {
  Palette pal = new Palette();
  float opacityFrac = clamp(bgOpacity, 20, 100) / 100f;
  int fillAlpha = clamp(Math.round(opacityFrac * 255f), 51, 255);
  float specularBoost = 0.28f + 0.72f * opacityFrac;

  RectF frame = new RectF(0, 0, w, h);
  int[] grad;
  int orbColor;
  int seamTop = 0x00ffffff, seamBot;
  int[] rimColors;

  if ("obsidian".equals(preset)) {
   grad = new int[]{
    withAlpha(0x1b202b, fillAlpha),
    withAlpha(0x0b0e14, fillAlpha),
    withAlpha(0x030407, fillAlpha)
   };
   orbColor = withAlpha(0xcbe2ff, Math.round(52 * specularBoost));
   seamBot = withAlpha(0x3a5275, Math.round(42 * specularBoost));
   rimColors = new int[]{
    withAlpha(0xffffff, Math.round(165 * Math.max(0.45f, specularBoost))),
    withAlpha(0x8aa4c8, Math.round(38 * specularBoost)),
    withAlpha(0xb8d4ff, Math.round(92 * Math.max(0.4f, specularBoost)))
   };
   pal.ink = 0xfff8fafc;
   pal.soft = 0xffa7b6c9;
   pal.accentStart = 0xffcbd5e1;
   pal.accentEnd = 0xff7dd3fc;
   pal.ringWell = withAlpha(0x111824, Math.round(135 * Math.max(0.45f, opacityFrac)));
   pal.ringTrack = 0x3894a3b8;
  } else if ("aurora".equals(preset)) {
   grad = new int[]{
    withAlpha(0x165e4c, fillAlpha),
    withAlpha(0x0f3b45, fillAlpha),
    withAlpha(0x061b18, fillAlpha)
   };
   orbColor = withAlpha(0x6ee7b7, Math.round(105 * specularBoost));
   seamBot = withAlpha(0x0d9488, Math.round(68 * specularBoost));
   rimColors = new int[]{
    withAlpha(0xd1fae5, Math.round(215 * Math.max(0.45f, specularBoost))),
    withAlpha(0x34d399, Math.round(48 * specularBoost)),
    withAlpha(0x67e8f9, Math.round(135 * Math.max(0.4f, specularBoost)))
   };
   pal.ink = 0xffecfdf5;
   pal.soft = 0xffa7f3d0;
   pal.accentStart = 0xff34d399;
   pal.accentEnd = 0xff67e8f9;
   pal.ringWell = withAlpha(0x07261f, Math.round(135 * Math.max(0.45f, opacityFrac)));
   pal.ringTrack = 0x426ee7b7;
  } else if ("frosted".equals(preset)) {
   if (light) {
    grad = new int[]{
     withAlpha(0xfafcff, fillAlpha),
     withAlpha(0xe9eff8, fillAlpha),
     withAlpha(0xd7e1ef, fillAlpha)
    };
    orbColor = withAlpha(0xffffff, Math.round(190 * specularBoost));
    seamBot = withAlpha(0x889bb5, Math.round(52 * specularBoost));
    rimColors = new int[]{
     withAlpha(0xffffff, Math.round(235 * Math.max(0.5f, specularBoost))),
     withAlpha(0x94a3b8, Math.round(56 * specularBoost)),
     withAlpha(0xffffff, Math.round(160 * Math.max(0.45f, specularBoost)))
    };
    pal.ink = 0xff0f172a;
    pal.soft = 0xff475569;
    pal.accentStart = 0xff334155;
    pal.accentEnd = 0xff0284c7;
    pal.ringWell = withAlpha(0xffffff, Math.round(115 * Math.max(0.45f, opacityFrac)));
    pal.ringTrack = 0x2d475569;
   } else {
    grad = new int[]{
     withAlpha(0x343d4c, fillAlpha),
     withAlpha(0x212834, fillAlpha),
     withAlpha(0x131821, fillAlpha)
    };
    orbColor = withAlpha(0xf1f5f9, Math.round(78 * specularBoost));
    seamBot = withAlpha(0x475569, Math.round(62 * specularBoost));
    rimColors = new int[]{
     withAlpha(0xffffff, Math.round(195 * Math.max(0.45f, specularBoost))),
     withAlpha(0x94a3b8, Math.round(44 * specularBoost)),
     withAlpha(0xe2e8f0, Math.round(125 * Math.max(0.4f, specularBoost)))
    };
    pal.ink = 0xfff8fafc;
    pal.soft = 0xffcbd5e1;
    pal.accentStart = 0xffcbd5e1;
    pal.accentEnd = 0xff7dd3fc;
    pal.ringWell = withAlpha(0x131923, Math.round(125 * Math.max(0.45f, opacityFrac)));
    pal.ringTrack = 0x3bcbd5e1;
   }
  } else if ("wallpaper".equals(preset)) {
   Bitmap wp = AppAppearance.bgBitmap(c);
   if (wp != null && !wp.isRecycled()) {
    float sc = Math.max(w / wp.getWidth(), h / wp.getHeight());
    float dx = (w - wp.getWidth() * sc) * 0.5f;
    float dy = (h - wp.getHeight() * sc) * 0.5f;
    Matrix m = new Matrix();
    m.setScale(sc, sc);
    m.postTranslate(dx, dy);
    p.setAlpha(fillAlpha);
    cv.drawBitmap(wp, m, p);
    p.setAlpha(255);
    int dimA = clamp(Math.round((0.36f + 0.24f * (AppAppearance.bgDim(c) / 85f)) * fillAlpha), 28, 175);
    p.setColor(withAlpha(0x07101c, dimA));
    cv.drawRect(frame, p);
    grad = null;
   } else {
    grad = new int[]{
     withAlpha(0x242e3f, fillAlpha),
     withAlpha(0x141b27, fillAlpha),
     withAlpha(0x0b1018, fillAlpha)
    };
   }
   orbColor = withAlpha(0xbae6fd, Math.round(68 * specularBoost));
   seamBot = withAlpha(0x0b1524, Math.round(80 * specularBoost));
   rimColors = new int[]{
    withAlpha(0xffffff, Math.round(205 * Math.max(0.45f, specularBoost))),
    withAlpha(0x7dd3fc, Math.round(45 * specularBoost)),
    withAlpha(0xe0f2fe, Math.round(135 * Math.max(0.4f, specularBoost)))
   };
   pal.ink = 0xfff8fafc;
   pal.soft = 0xffd1e2f6;
   pal.accentStart = 0xff60a5fa;
   pal.accentEnd = 0xffa5f3fc;
   pal.ringWell = withAlpha(0x091322, Math.round(128 * Math.max(0.45f, opacityFrac)));
   pal.ringTrack = 0x42bae6fd;
  } else {
   // "liquid" (Apple blue/cyan liquid glass)
   if (light) {
    grad = new int[]{
     withAlpha(0xf4faff, fillAlpha),
     withAlpha(0xd0e6ff, fillAlpha),
     withAlpha(0x91c3fb, fillAlpha)
    };
    orbColor = withAlpha(0xffffff, Math.round(204 * specularBoost));
    seamBot = withAlpha(0x5988c3, Math.round(77 * specularBoost));
    rimColors = new int[]{
     withAlpha(0xffffff, Math.round(245 * Math.max(0.5f, specularBoost))),
     withAlpha(0x7bb7f9, Math.round(52 * specularBoost)),
     withAlpha(0xc6e9ff, Math.round(160 * Math.max(0.45f, specularBoost)))
    };
    pal.ink = 0xff102a4e;
    pal.soft = 0xff345271;
    pal.accentStart = 0xff075ec8;
    pal.accentEnd = 0xff2487ef;
    pal.ringWell = withAlpha(0xffffff, Math.round(108 * Math.max(0.45f, opacityFrac)));
    pal.ringTrack = 0x334476ad;
   } else {
    grad = new int[]{
     withAlpha(0x294e85, fillAlpha),
     withAlpha(0x152d53, fillAlpha),
     withAlpha(0x091728, fillAlpha)
    };
    orbColor = withAlpha(0x6bb8ff, Math.round(105 * specularBoost));
    seamBot = withAlpha(0x2a507c, Math.round(70 * specularBoost));
    rimColors = new int[]{
     withAlpha(0xffffff, Math.round(235 * Math.max(0.45f, specularBoost))),
     withAlpha(0x7bb7f9, Math.round(52 * specularBoost)),
     withAlpha(0xc6e9ff, Math.round(153 * Math.max(0.4f, specularBoost)))
    };
    pal.ink = 0xfff5f9ff;
    pal.soft = 0xffbed5f1;
    pal.accentStart = 0xff83c9ff;
    pal.accentEnd = 0xffbcf0ff;
    pal.ringWell = withAlpha(0x102844, Math.round(127 * Math.max(0.45f, opacityFrac)));
    pal.ringTrack = 0x456ea6dd;
   }
  }

  if (grad != null) {
   p.setShader(new LinearGradient(0, 0, w, h, grad, null, Shader.TileMode.CLAMP));
   cv.drawRect(frame, p);
   p.setShader(null);
  }

  // Top-right specular glass caustic glow
  p.setShader(new RadialGradient(w * 0.82f, h * 0.20f, Math.max(w, h) * 0.54f,
   orbColor, 0x00ffffff, Shader.TileMode.CLAMP));
  cv.drawRect(frame, p);
  p.setShader(null);

  // Subtle upper liquid meniscus sheen
  p.setShader(new LinearGradient(0, 0, 0, h * 0.36f,
   withAlpha(0xffffff, Math.round((light ? 72 : 34) * specularBoost)),
   0x00ffffff, Shader.TileMode.CLAMP));
  cv.drawRect(0, 0, w, h * 0.36f, p);
  p.setShader(null);

  // Bottom glass refraction seam
  float seam = h * 0.67f;
  p.setShader(new LinearGradient(0, seam, 0, h, seamTop, seamBot, Shader.TileMode.CLAMP));
  cv.drawRect(0, seam, w, h, p);
  p.setShader(null);

  // Crisp refractive border catchlight
  float strokeW = Math.max(1.1f, Math.min(1.5f, Math.min(w, h) * 0.015f));
  float inset = strokeW * 0.6f;
  p.setStyle(Paint.Style.STROKE);
  p.setStrokeWidth(strokeW);
  p.setShader(new LinearGradient(0, 0, w, h, rimColors, null, Shader.TileMode.CLAMP));
  cv.drawRoundRect(inset, inset, w - inset, h - inset,
   Math.max(2f, corner - inset), Math.max(2f, corner - inset), p);
  p.setShader(null);
  p.setStyle(Paint.Style.FILL);
  return pal;
 }

 private static String ellipsize(Paint p, String text, float maxW) {
  if (text == null || maxW <= 3f) return "";
  if (p.measureText(text) <= maxW) return text;
  String ell = "\u2026";
  float ellW = p.measureText(ell);
  if (ellW >= maxW) return "";
  int end = text.length();
  while (end > 0 && p.measureText(text, 0, end) + ellW > maxW) end--;
  return end <= 0 ? "" : text.substring(0, end) + ell;
 }

 private static String fitText(Paint p, String text, float maxSize, float minSize, float maxW) {
  float sz = Math.max(minSize, maxSize);
  p.setTextSize(sz);
  while (p.measureText(text) > maxW && sz > minSize) {
   sz = Math.max(minSize, sz - 0.5f);
   p.setTextSize(sz);
  }
  return ellipsize(p, text, maxW);
 }

 private static void drawRing(
  Context c, Canvas cv, Paint p, Palette pal, float cx, float cy, float r,
  float progress, String value, String ofGoal, boolean showInnerText, boolean showPercentFallback, float cs
 ) {
  if (r < 6f) return;
  float stroke = clamp(r * 0.145f, 2.5f, 6.2f);
  p.setStyle(Paint.Style.FILL);
  p.setColor(pal.ringWell);
  cv.drawCircle(cx, cy, r + stroke * 1.15f, p);

  p.setStyle(Paint.Style.STROKE);
  p.setStrokeWidth(stroke);
  p.setStrokeCap(Paint.Cap.ROUND);
  p.setColor(pal.ringTrack);
  cv.drawCircle(cx, cy, r, p);

  if (progress > 0.002f) {
   p.setShader(new LinearGradient(cx - r, cy + r, cx + r, cy - r,
    pal.accentStart, pal.accentEnd, Shader.TileMode.CLAMP));
   cv.drawArc(cx - r, cy - r, cx + r, cy + r, -90f, 360f * progress, false, p);
   p.setShader(null);
  }
  p.setStyle(Paint.Style.FILL);

  if (showInnerText && r >= 22f) {
   p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(NativeUI.font(c, true));
   p.setColor(pal.ink);
   boolean drawSubInside = (ofGoal != null && !ofGoal.isEmpty() && r >= 28f);
   float valMax = clamp(r * 0.48f * Math.min(1.08f, cs), 10f, 25f * cs);
   String fittedVal = fitText(p, value, valMax, 9.5f, r * 1.66f);
   float valY = drawSubInside ? (cy + p.getTextSize() * 0.06f) : (cy + p.getTextSize() * 0.34f);
   cv.drawText(fittedVal, cx, valY, p);
   if (drawSubInside) {
    p.setTypeface(NativeUI.font(c, false));
    p.setColor(pal.soft);
    float subMax = clamp(r * 0.24f * Math.min(1.05f, cs), 7.5f, 11.5f);
    String fittedSub = fitText(p, ofGoal, subMax, 7f, r * 1.56f);
    cv.drawText(fittedSub, cx, valY + p.getTextSize() * 1.45f, p);
   }
   p.setTextAlign(Paint.Align.LEFT);
  } else if (showPercentFallback && r >= 15f) {
   p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(NativeUI.font(c, true));
   p.setColor(pal.ink);
   String pct = Math.round(progress * 100f) + "%";
   String fittedPct = fitText(p, pct, clamp(r * 0.56f, 8.5f, 13f), 8f, r * 1.55f);
   cv.drawText(fittedPct, cx, cy + p.getTextSize() * 0.34f, p);
   p.setTextAlign(Paint.Align.LEFT);
  }
 }

 private static RectF drawMascot(
  Canvas cv, Paint p, Bitmap art, float right, float bottom, float maxW, float maxH, boolean light
 ) {
  if (art == null || art.isRecycled() || maxW <= 8f || maxH <= 8f) return null;
  float fs = Math.min(maxW / art.getWidth(), maxH / art.getHeight());
  float fw = art.getWidth() * fs;
  float fh = art.getHeight() * fs;
  float left = right - fw;
  float top = bottom - fh;
  float cx = left + fw * 0.5f;

  cv.save();
  cv.translate(cx, bottom - Math.max(2f, fh * 0.03f));
  cv.scale(Math.max(1f, fw * 0.39f), clamp(fh * 0.065f, 2.5f, 7.5f));
  p.setShader(new RadialGradient(0, 0, 1,
   light ? 0x70416895 : 0x96000d20, 0x00152c49, Shader.TileMode.CLAMP));
  cv.drawCircle(0, 0, 1, p);
  p.setShader(null);
  cv.restore();

  p.setColor(Color.WHITE);
  RectF dst = new RectF(left, top, right, bottom);
  cv.drawBitmap(art, null, dst, p);
  return dst;
 }

 private static void drawProgressBar(
  Canvas cv, Paint p, Palette pal, float x, float y, float width, float height, float progress
 ) {
  if (width < 20f) return;
  float r = height * 0.5f;
  p.setColor(pal.ringTrack);
  cv.drawRoundRect(x, y, x + width, y + height, r, r, p);
  float fillW = Math.max(height, width * clamp(progress, 0f, 1f));
  if (progress > 0.002f) {
   p.setShader(new LinearGradient(x, y, x + fillW, y,
    pal.accentStart, pal.accentEnd, Shader.TileMode.CLAMP));
   cv.drawRoundRect(x, y, x + Math.min(width, fillW), y + height, r, r, p);
   p.setShader(null);
  }
 }

 private static Bitmap drawInternal(Context c, JSONObject j, int width, int height, float dpW, float dpH) {
  Bitmap image = Bitmap.createBitmap(Math.max(1, width), Math.max(1, height), Bitmap.Config.ARGB_8888);
  Canvas cv = new Canvas(image);
  Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

  float w = Math.max(40f, dpW);
  float h = Math.max(40f, dpH);
  cv.scale(width / w, height / h);

  SharedPreferences sp = prefs(c);
  String preset = sanitizePreset(sp.getString(KEY_PRESET, DEFAULT_PRESET));
  int bgOpacity = clamp(sp.getInt(KEY_OPACITY, DEFAULT_OPACITY), 20, 100);
  int cornerDp = clamp(sp.getInt(KEY_CORNER, DEFAULT_CORNER), 10, 34);
  boolean showMascot = sp.getBoolean(KEY_MASCOT, true);
  boolean showRing = sp.getBoolean(KEY_RING, true);
  boolean showSubtitle = sp.getBoolean(KEY_SUBTITLE, true);
  float cs = clamp(sp.getInt(KEY_SCALE, DEFAULT_SCALE), 85, 120) / 100f;

  float corner = Math.min(cornerDp, Math.min(w, h) * 0.48f);
  Path shape = new Path();
  shape.addRoundRect(new RectF(0, 0, w, h), corner, corner, Path.Direction.CW);
  cv.clipPath(shape);

  String theme = AppAppearance.choice(c);
  boolean light = "light".equals(theme)
   || ("system".equals(theme)
   && (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES);

  Palette pal = paintGlassBackground(c, cv, p, w, h, corner, preset, bgOpacity, light);

  JSONObject data = j != null ? j : new JSONObject();
  long now = SyncClock.now();
  int done = GoalProjection.minutes(data, now);
  int goal = Math.max(1, data.optInt("goalMinutes", 120));
  float progress = clamp(done / (float) goal, 0f, 1f);

  String state = done >= goal ? "cheering"
   : (data.optBoolean("autoPaused") || data.optBoolean("creditPaused")) ? "pleading"
   : ("break".equals(data.optString("timerMode")) && data.optBoolean("timerPresent")) ? "sleepy"
   : (data.optBoolean("timerPresent") && !data.optBoolean("timerPaused")) ? "focusing"
   : done > 0 ? "fresh" : "wave";

  String value = duration(done);
  String ofGoal = "of " + duration(goal);
  String title = state.equals("cheering") ? "Goal complete"
   : state.equals("sleepy") ? "On a break"
   : state.equals("focusing") ? "In focus"
   : state.equals("pleading") ? "Ready to refocus"
   : "Your next good hour";
  String subtitle = done >= goal ? "You reached today\u2019s target"
   : duration(Math.max(0, goal - done)) + " to go";

  Bitmap art = showMascot ? safeFace(c, state) : null;
  float aspect = w / h;
  boolean ultraShort = h < 88f;
  boolean compact = w < 165f || h < 105f;

  if (ultraShort) {
   // Mode A: Compact Pill / Micro bar (e.g. 110x56 .. 360x84)
   float padX = clamp(w * 0.055f, 9f, 16f);
   float padY = clamp(h * 0.12f, 5f, 10f);
   float innerH = h - padY * 2f;

   float ringR = 0f;
   float ringCx = padX;
   if (showRing) {
    ringR = clamp(Math.min(innerH * 0.43f, w * 0.16f) * Math.min(1.06f, cs), 10f, 25f);
    ringCx = padX + ringR + 1.5f;
    drawRing(c, cv, p, pal, ringCx, h * 0.5f, ringR, progress, value, null, false, ringR >= 16f, cs);
   }

   float rightEdge = w - padX;
   boolean canFitMascot = art != null && (w >= 160f || (!showRing && w >= 118f));
   if (canFitMascot) {
    float maxMH = innerH * 0.96f;
    float maxMW = Math.min(w * 0.24f, maxMH * 1.15f);
    RectF mRect = drawMascot(cv, p, art, rightEdge, h - padY * 0.75f, maxMW, maxMH, light);
    if (mRect != null) rightEdge = mRect.left - 7f;
   }

   float textLeft = showRing ? (ringCx + ringR + 7.5f) : padX;
   float textW = Math.max(22f, rightEdge - textLeft);
   p.setTextAlign(Paint.Align.LEFT);

   boolean twoLines = h >= 50f && (showSubtitle || textW >= 62f);
   if (twoLines) {
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.ink);
    float valSize = clamp(Math.min(16f, h * 0.24f) * cs, 11f, 18f);
    String fittedVal = fitText(p, value, valSize, 10f, textW);
    float valActualSz = p.getTextSize();
    float valWidth = p.measureText(fittedVal);

    float lineGap = clamp(h * 0.06f, 2f, 5f);
    String line2 = showSubtitle ? (textW >= 145f ? (title + " \u00b7 " + subtitle) : subtitle) : title;
    p.setTypeface(NativeUI.font(c, false));
    float subMaxSz = clamp(Math.min(10.5f, h * 0.16f) * cs, 8f, 11.5f);
    String fittedSub = fitText(p, line2, subMaxSz, 7.5f, textW);
    float subActualSz = p.getTextSize();

    float blockH = valActualSz + lineGap + subActualSz;
    float topY = (h - blockH) * 0.5f + valActualSz * 0.85f;
    p.setTypeface(NativeUI.font(c, true));
    p.setTextSize(valActualSz);
    p.setColor(pal.ink);
    cv.drawText(fittedVal, textLeft, topY, p);

    if (textW - valWidth > 42f) {
     p.setTypeface(NativeUI.font(c, false));
     p.setColor(pal.soft);
     String inlineGoal = fitText(p, ofGoal, Math.min(subActualSz + 0.5f, valActualSz * 0.72f), 7.5f, textW - valWidth - 6f);
     if (!inlineGoal.isEmpty()) cv.drawText(inlineGoal, textLeft + valWidth + 5f, topY, p);
    }

    p.setTypeface(NativeUI.font(c, false));
    p.setTextSize(subActualSz);
    p.setColor(pal.soft);
    cv.drawText(fittedSub, textLeft, topY + lineGap + subActualSz * 0.88f, p);
   } else {
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.ink);
    String fittedVal = fitText(p, value, clamp(h * 0.28f * cs, 11f, 18f), 10f, textW);
    cv.drawText(fittedVal, textLeft, h * 0.5f + p.getTextSize() * 0.35f, p);
   }
   return image;
  }

  if (compact && w < 165f) {
   // Mode B: Compact Narrow Box (w < 165dp, h >= 88dp, e.g. 110x110, 145x145, 150x180)
   float padX = clamp(w * 0.08f, 10f, 15f);
   float padY = clamp(h * 0.075f, 8f, 14f);
   float availW = w - padX * 2f;

   p.setTypeface(NativeUI.font(c, true));
   float titleSz = clamp(13.5f * cs, 10.5f, 15.5f);
   String fittedTitle = fitText(p, title, titleSz, 9.5f, availW);
   float actualTitleSz = p.getTextSize();

   String fittedSub = "";
   float actualSubSz = 0f;
   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    fittedSub = fitText(p, subtitle, clamp(9.5f * cs, 8f, 11f), 7.5f, availW);
    actualSubSz = p.getTextSize();
   }

   float titleY = h - padY - (showSubtitle ? (actualSubSz + 4f) : 0f);
   float topSpaceH = Math.max(24f, titleY - actualTitleSz - padY - 6f);

   if (showRing) {
    boolean sideBySide = art != null && w >= 134f && topSpaceH >= 38f;
    if (sideBySide) {
     float r = clamp(Math.min(availW * 0.27f, topSpaceH * 0.43f) * Math.min(1.08f, cs), 14f, 34f);
     float cx = padX + r + 1f;
     float cy = padY + topSpaceH * 0.5f;
     drawRing(c, cv, p, pal, cx, cy, r, progress, value, ofGoal, r >= 23f, r < 23f, cs);
     float mLeft = cx + r + 6f;
     drawMascot(cv, p, art, w - padX, padY + topSpaceH, Math.max(12f, w - padX - mLeft), topSpaceH * 0.94f, light);
     if (r < 23f && titleY - actualTitleSz - (cy + r + 4f) >= 11f) {
      // Surface value cleanly when ring was too small to show it inside
      p.setTypeface(NativeUI.font(c, true));
      p.setColor(pal.ink);
      String inlineVal = fitText(p, value, 11.5f, 9f, cx + r - padX + 18f);
      cv.drawText(inlineVal, padX, Math.min(titleY - actualTitleSz - 3f, cy + r + 12f), p);
     }
    } else {
     float r = clamp(Math.min(availW * 0.36f, topSpaceH * 0.44f) * Math.min(1.08f, cs), 15f, 40f);
     float cx = w * 0.5f;
     float cy = padY + topSpaceH * 0.5f;
     drawRing(c, cv, p, pal, cx, cy, r, progress, value, ofGoal, r >= 22f, r < 22f, cs);
    }
   } else {
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.soft);
    p.setTextSize(clamp(9f * cs, 8f, 10.5f));
    cv.drawText("DAILY GOAL", padX, padY + p.getTextSize(), p);

    float mSpace = art != null ? availW * 0.38f : 0f;
    if (art != null) {
     drawMascot(cv, p, art, w - padX, padY + topSpaceH, mSpace, topSpaceH * 0.88f, light);
    }
    float valMaxW = availW - (art != null ? mSpace + 6f : 0f);
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.ink);
    String fittedVal = fitText(p, value, clamp(20f * cs, 13f, 24f), 11f, valMaxW);
    float valY = padY + topSpaceH * 0.58f + p.getTextSize() * 0.3f;
    cv.drawText(fittedVal, padX, valY, p);
    p.setTypeface(NativeUI.font(c, false));
    p.setColor(pal.soft);
    String fittedGoal = fitText(p, ofGoal, clamp(9.5f * cs, 8f, 11f), 7.5f, valMaxW);
    cv.drawText(fittedGoal, padX, valY + p.getTextSize() * 1.35f, p);
   }

   p.setTextAlign(Paint.Align.LEFT);
   p.setTypeface(NativeUI.font(c, true));
   p.setTextSize(actualTitleSz);
   p.setColor(pal.ink);
   cv.drawText(fittedTitle, padX, titleY, p);

   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    p.setTextSize(actualSubSz);
    p.setColor(pal.soft);
    cv.drawText(fittedSub, padX, h - padY, p);
   }
   return image;
  }

  if (aspect < 0.78f) {
   // Mode C: Tall Narrow (w >= 165dp, h >= 212dp, vertical portrait card)
   float padX = clamp(w * 0.085f, 14f, 22f);
   float padY = clamp(h * 0.055f, 13f, 22f);
   float availW = w - padX * 2f;

   p.setTypeface(NativeUI.font(c, true));
   p.setColor(pal.soft);
   p.setTextSize(clamp(10f * cs, 9f, 12f));
   float eyeY = padY + p.getTextSize();
   cv.drawText("DAILY GOAL", padX, eyeY, p);

   p.setTypeface(NativeUI.font(c, true));
   String fittedTitle = fitText(p, title, clamp(15.5f * cs, 12f, 19f), 10f, availW);
   float actualTitleSz = p.getTextSize();

   String fittedSub = "";
   float actualSubSz = 0f;
   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    fittedSub = fitText(p, subtitle, clamp(10.5f * cs, 9f, 12.5f), 8.5f, availW);
    actualSubSz = p.getTextSize();
   }

   float titleY = h - padY - (showSubtitle ? (actualSubSz + 5f) : 0f);
   float bodyTop = eyeY + 10f;
   float bodyBot = titleY - actualTitleSz - 10f;
   float bodyH = Math.max(40f, bodyBot - bodyTop);

   float heroBottom = bodyTop;
   if (showRing) {
    float maxR = art != null ? Math.min(availW * 0.37f, bodyH * 0.25f) : Math.min(availW * 0.42f, bodyH * 0.42f);
    float r = clamp(maxR * cs, 20f, 64f);
    if (r > maxR * 1.05f) r = Math.max(18f, maxR);
    float cx = w * 0.5f;
    float cy = art != null ? (bodyTop + r + 6f) : (bodyTop + bodyH * 0.48f);
    drawRing(c, cv, p, pal, cx, cy, r, progress, value, ofGoal, true, true, cs);
    heroBottom = cy + r + 10f;
   } else {
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.ink);
    String fittedVal = fitText(p, value, clamp(28f * cs, 18f, 34f), 14f, availW);
    float valY = bodyTop + p.getTextSize() + 6f;
    cv.drawText(fittedVal, padX, valY, p);
    p.setTypeface(NativeUI.font(c, false));
    p.setColor(pal.soft);
    String fittedGoal = fitText(p, ofGoal, clamp(11f * cs, 9f, 13f), 8.5f, availW);
    cv.drawText(fittedGoal, padX, valY + p.getTextSize() + 5f, p);
    heroBottom = valY + p.getTextSize() + 14f;
   }

   float mascotSpaceH = bodyBot - heroBottom;
   if (art != null && mascotSpaceH >= 32f) {
    float maxMW = availW * 0.72f;
    float fs = Math.min(maxMW / art.getWidth(), mascotSpaceH / art.getHeight());
    float fw = art.getWidth() * fs;
    float mascotRight = w * 0.5f + fw * 0.5f;
    drawMascot(cv, p, art, mascotRight, bodyBot, maxMW, mascotSpaceH, light);
   }

   p.setTypeface(NativeUI.font(c, true));
   p.setTextSize(actualTitleSz);
   p.setColor(pal.ink);
   cv.drawText(fittedTitle, padX, titleY, p);

   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    p.setTextSize(actualSubSz);
    p.setColor(pal.soft);
    cv.drawText(fittedSub, padX, h - padY, p);
   }
   return image;
  }

  if (aspect >= 1.38f) {
   // Mode D: Wide (w >= 165dp, h >= 105dp, aspect >= 1.38)
   float padX = clamp(w * 0.055f, 14f, 22f);
   float padY = clamp(h * 0.08f, 10f, 18f);

   if (h < 132f) {
    // Wide compact-height (e.g. 180x110, 260x115, 340x120): 3-column horizontal flow
    float ringR = 0f;
    float ringCx = padX;
    if (showRing) {
     float maxR = Math.min((h - padY * 2f) * 0.45f, w * 0.16f);
     ringR = clamp(maxR * cs, 20f, maxR);
     ringCx = padX + ringR + 2f;
     drawRing(c, cv, p, pal, ringCx, h * 0.5f, ringR, progress, value, ofGoal, ringR >= 24f, ringR < 24f, cs);
    }

    float rightEdge = w - padX;
    if (art != null) {
     float maxMH = h - padY * 1.4f;
     float maxMW = Math.min(w * 0.28f, maxMH * 1.1f);
     RectF mRect = drawMascot(cv, p, art, rightEdge, h - padY * 0.85f, maxMW, maxMH, light);
     if (mRect != null) rightEdge = mRect.left - 10f;
    }

    float colLeft = showRing ? (ringCx + ringR + 12f) : padX;
    float colW = Math.max(40f, rightEdge - colLeft);

    p.setTypeface(NativeUI.font(c, true));
    float eyeSz = clamp(9.5f * cs, 8.5f, 11f);
    String fittedEye = fitText(p, "DAILY GOAL", eyeSz, 8f, colW);
    float titleSz = clamp(15f * cs, 11.5f, 18f);
    String fittedTitle = fitText(p, showRing ? title : (value + " \u00b7 " + title), titleSz, 10f, colW);
    float actualTitleSz = p.getTextSize();
    String subStr = showSubtitle ? subtitle : (showRing && ringR < 28f ? ofGoal : "");
    p.setTypeface(NativeUI.font(c, false));
    String fittedSub = subStr.isEmpty() ? "" : fitText(p, subStr, clamp(10f * cs, 8.5f, 12f), 8f, colW);
    float actualSubSz = fittedSub.isEmpty() ? 0f : p.getTextSize();

    float totalH = eyeSz + 6f + actualTitleSz + (fittedSub.isEmpty() ? 0f : (5f + actualSubSz));
    float y = (h - totalH) * 0.5f + eyeSz;

    p.setTypeface(NativeUI.font(c, true));
    p.setTextSize(eyeSz);
    p.setColor(pal.soft);
    cv.drawText(fittedEye, colLeft, y, p);
    y += 6f + actualTitleSz;

    p.setTextSize(actualTitleSz);
    p.setColor(pal.ink);
    cv.drawText(fittedTitle, colLeft, y, p);

    if (!fittedSub.isEmpty()) {
     y += 5f + actualSubSz;
     p.setTypeface(NativeUI.font(c, false));
     p.setTextSize(actualSubSz);
     p.setColor(pal.soft);
     cv.drawText(fittedSub, colLeft, y, p);
    }
    return image;
   }

   // Standard & spacious wide card (e.g. 250x140, 306x168, 400x200)
   p.setTypeface(NativeUI.font(c, true));
   p.setTextSize(clamp(10f * cs, 9f, 12f));
   p.setColor(pal.soft);
   float eyeY = padY + p.getTextSize();
   cv.drawText("DAILY GOAL", padX, eyeY, p);

   float rightEdge = w - padX;
   if (art != null) {
    float maxMH = Math.min(h - padY * 1.4f, 190f);
    float maxMW = Math.min(w * 0.39f, 180f);
    RectF mRect = drawMascot(cv, p, art, rightEdge, h - padY, maxMW, maxMH, light);
    if (mRect != null) rightEdge = mRect.left - 12f;
   }

   float leftW = Math.max(80f, rightEdge - padX);
   p.setTypeface(NativeUI.font(c, true));
   String fittedTitle = fitText(p, title, clamp(15.5f * cs, 12f, 20f), 10f, leftW);
   float actualTitleSz = p.getTextSize();

   String fittedSub = "";
   float actualSubSz = 0f;
   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    fittedSub = fitText(p, subtitle, clamp(10.5f * cs, 9f, 12.5f), 8.5f, leftW);
    actualSubSz = p.getTextSize();
   }

   float titleY = h - padY - (showSubtitle ? (actualSubSz + 5f) : 0f);
   float midTop = eyeY + 8f;
   float midBot = titleY - actualTitleSz - 8f;
   float midH = Math.max(36f, midBot - midTop);

   if (showRing) {
    float maxR = Math.min(midH * 0.46f, leftW * 0.42f);
    float r = clamp(Math.min(48f, maxR) * cs, 20f, maxR);
    float cx = padX + Math.max(r + 2f, leftW * 0.36f);
    if (cx + r > rightEdge) cx = padX + r + 2f;
    float cy = midTop + midH * 0.5f;
    drawRing(c, cv, p, pal, cx, cy, r, progress, value, ofGoal, true, true, cs);
    if (art == null && leftW - (r * 2f + 22f) >= 95f) {
     // Extra space when mascot is hidden: add completion pill + bar on right
     float infoX = cx + r + 18f;
     float infoW = rightEdge - infoX;
     String pct = Math.round(progress * 100f) + "% complete";
     p.setTypeface(NativeUI.font(c, true));
     p.setColor(pal.ink);
     String fittedPct = fitText(p, pct, clamp(14f * cs, 11f, 17f), 10f, infoW);
     cv.drawText(fittedPct, infoX, cy - 3f, p);
     drawProgressBar(cv, p, pal, infoX, cy + 8f, Math.min(infoW, 150f), 6f, progress);
    }
   } else {
    p.setTypeface(NativeUI.font(c, true));
    p.setColor(pal.ink);
    String fittedVal = fitText(p, value, clamp(30f * cs, 20f, 38f), 16f, leftW);
    float valY = midTop + midH * 0.5f + p.getTextSize() * 0.15f;
    cv.drawText(fittedVal, padX, valY, p);
    p.setTypeface(NativeUI.font(c, false));
    p.setColor(pal.soft);
    String fittedGoal = fitText(p, ofGoal, clamp(11.5f * cs, 9.5f, 13.5f), 8.5f, leftW);
    cv.drawText(fittedGoal, padX, valY + p.getTextSize() + 5f, p);
    drawProgressBar(cv, p, pal, padX, valY + p.getTextSize() + 14f, Math.min(leftW * 0.85f, 160f), 5.5f, progress);
   }

   p.setTypeface(NativeUI.font(c, true));
   p.setTextSize(actualTitleSz);
   p.setColor(pal.ink);
   cv.drawText(fittedTitle, padX, titleY, p);

   if (showSubtitle) {
    p.setTypeface(NativeUI.font(c, false));
    p.setTextSize(actualSubSz);
    p.setColor(pal.soft);
    cv.drawText(fittedSub, padX, h - padY, p);
   }
   return image;
  }

  // Mode E: Square / Medium-Large (w >= 165dp, h >= 105dp, 0.78 <= aspect < 1.38)
  float padX = clamp(w * 0.068f, 14f, 22f);
  float padY = clamp(h * 0.065f, 12f, 20f);
  float availW = w - padX * 2f;

  p.setTypeface(NativeUI.font(c, true));
  p.setTextSize(clamp(10f * cs, 9f, 12f));
  p.setColor(pal.soft);
  float eyeY = padY + p.getTextSize();
  cv.drawText("DAILY GOAL", padX, eyeY, p);

  if (w >= 210f) {
   String pct = Math.round(progress * 100f) + "%";
   p.setTextSize(clamp(9.5f * cs, 8.5f, 11.5f));
   float pw = p.measureText(pct) + 14f;
   float ph = p.getTextSize() + 7f;
   float px = w - padX - pw;
   float py = eyeY - ph + 3f;
   p.setColor(pal.ringWell);
   cv.drawRoundRect(px, py, px + pw, py + ph, ph * 0.5f, ph * 0.5f, p);
   p.setColor(pal.ink);
   p.setTextAlign(Paint.Align.CENTER);
   cv.drawText(pct, px + pw * 0.5f, py + ph * 0.5f + p.getTextSize() * 0.34f, p);
   p.setTextAlign(Paint.Align.LEFT);
  }

  p.setTypeface(NativeUI.font(c, true));
  float titleMaxW = (art != null && w >= 220f) ? availW * 0.58f : availW;
  String fittedTitle = fitText(p, title, clamp(15.5f * cs, 12f, 20f), 10f, titleMaxW);
  float actualTitleSz = p.getTextSize();

  String fittedSub = "";
  float actualSubSz = 0f;
  if (showSubtitle) {
   p.setTypeface(NativeUI.font(c, false));
   fittedSub = fitText(p, subtitle, clamp(10.5f * cs, 9f, 13f), 8.5f, titleMaxW);
   actualSubSz = p.getTextSize();
  }

  float titleY = h - padY - (showSubtitle ? (actualSubSz + 5f) : 0f);
  float midTop = eyeY + 8f;
  float midBot = titleY - actualTitleSz - 8f;
  float midH = Math.max(38f, midBot - midTop);

  float rightLimit = w - padX;
  if (art != null) {
   float mBottom = (w >= 220f) ? (h - padY) : midBot;
   float mMaxH = Math.min(mBottom - midTop, h * 0.62f);
   float mMaxW = Math.min(availW * 0.38f, 165f);
   RectF mRect = drawMascot(cv, p, art, w - padX, mBottom, mMaxW, mMaxH, light);
   if (mRect != null) rightLimit = mRect.left - 10f;
  }

  float leftAreaW = Math.max(60f, rightLimit - padX);
  if (showRing) {
   float maxR = Math.min(midH * 0.45f, leftAreaW * 0.46f);
   float r = clamp(Math.min(58f, maxR) * cs, 20f, maxR);
   float cx = art != null ? (padX + r + 2f) : (w * 0.5f);
   float cy = midTop + midH * 0.5f;
   drawRing(c, cv, p, pal, cx, cy, r, progress, value, ofGoal, true, true, cs);
  } else {
   p.setTypeface(NativeUI.font(c, true));
   p.setColor(pal.ink);
   String fittedVal = fitText(p, value, clamp(28f * cs, 18f, 36f), 14f, leftAreaW);
   float valY = midTop + midH * 0.46f + p.getTextSize() * 0.12f;
   cv.drawText(fittedVal, padX, valY, p);
   p.setTypeface(NativeUI.font(c, false));
   p.setColor(pal.soft);
   String fittedGoal = fitText(p, ofGoal, clamp(11f * cs, 9f, 13f), 8.5f, leftAreaW);
   cv.drawText(fittedGoal, padX, valY + p.getTextSize() + 5f, p);
   drawProgressBar(cv, p, pal, padX, valY + p.getTextSize() + 14f, Math.min(leftAreaW * 0.9f, 150f), 5.5f, progress);
  }

  p.setTypeface(NativeUI.font(c, true));
  p.setTextSize(actualTitleSz);
  p.setColor(pal.ink);
  cv.drawText(fittedTitle, padX, titleY, p);

  if (showSubtitle) {
   p.setTypeface(NativeUI.font(c, false));
   p.setTextSize(actualSubSz);
   p.setColor(pal.soft);
   cv.drawText(fittedSub, padX, h - padY, p);
  }
  return image;
 }

 static void showCustomizeDialog(final Activity host) {
  if (host == null || host.isFinishing()) return;
  final SharedPreferences sp = prefs(host);
  final boolean light = AppAppearance.light(host);
  final boolean bw = AppAppearance.bw(host);
  final int ink = AppAppearance.ink(host);
  final int muted = AppAppearance.muted(host);
  final int accent = AppAppearance.accent(host);

  JSONObject cfgTmp;
  try {
   cfgTmp = new JSONObject(host.getSharedPreferences("regain_native", 0).getString("config", "{}"));
  } catch (Exception ignored) {
   cfgTmp = new JSONObject();
  }
  final JSONObject cfg = cfgTmp;

  final Handler mainHandler = new Handler(Looper.getMainLooper());
  final Runnable pushWidgetUpdate = () -> updateAll(host);

  LinearLayout root = new LinearLayout(host);
  root.setOrientation(LinearLayout.VERTICAL);
  int p20 = NativeUI.dp(host, 20);
  int p14 = NativeUI.dp(host, 14);
  root.setPadding(p20, p14, p20, NativeUI.dp(host, 8));

  // Header
  TextView titleView = new TextView(host);
  titleView.setText("Customize Home Widget");
  titleView.setTextSize(19);
  titleView.setTypeface(NativeUI.font(host, true));
  titleView.setTextColor(ink);
  root.addView(titleView);

  TextView subView = new TextView(host);
  subView.setText("Liquid Glass surface, corner roundness, scale & visible modules");
  subView.setTextSize(12.5f);
  subView.setTypeface(NativeUI.font(host, false));
  subView.setTextColor(muted);
  subView.setPadding(0, NativeUI.dp(host, 3), 0, NativeUI.dp(host, 12));
  root.addView(subView);

  // Live Preview container with subtle backdrop so glass opacity is immediately visible
  FrameLayout previewWrap = new FrameLayout(host);
  previewWrap.setPadding(NativeUI.dp(host, 12), NativeUI.dp(host, 12), NativeUI.dp(host, 12), NativeUI.dp(host, 12));
  GradientDrawable backdrop = new GradientDrawable(
   GradientDrawable.Orientation.TL_BR,
   bw ? new int[]{0xff181818, 0xff090909}
    : light ? new int[]{0xffc7dfff, 0xffa4ccf8, 0xffd9e9ff}
    : new int[]{0xff112b4a, 0xff0c1c32, 0xff163a47}
  );
  backdrop.setCornerRadius(NativeUI.dp(host, 18));
  backdrop.setStroke(NativeUI.dp(host, 1), bw ? 0xff2c2c2c : light ? 0xffb7d0ee : 0xff2b4363);
  previewWrap.setBackground(backdrop);

  final ImageView preview = new ImageView(host);
  preview.setAdjustViewBounds(true);
  preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
  FrameLayout.LayoutParams prevLp = new FrameLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT, NativeUI.dp(host, 138));
  previewWrap.addView(preview, prevLp);
  LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
  wrapLp.bottomMargin = NativeUI.dp(host, 12);
  root.addView(previewWrap, wrapLp);

  ScrollView scroll = new ScrollView(host);
  scroll.setVerticalScrollBarEnabled(false);
  LinearLayout body = new LinearLayout(host);
  body.setOrientation(LinearLayout.VERTICAL);
  body.setPadding(0, NativeUI.dp(host, 2), 0, NativeUI.dp(host, 6));
  scroll.addView(body);
  root.addView(scroll, new LinearLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

  final Runnable refreshPreview = () -> {
   int pw = NativeUI.dp(host, 276);
   int ph = NativeUI.dp(host, 136);
   preview.setImageBitmap(drawInternal(host, cfg, pw, ph, 276f, 136f));
  };

  final Runnable scheduleLiveUpdate = () -> {
   refreshPreview.run();
   mainHandler.removeCallbacks(pushWidgetUpdate);
   mainHandler.postDelayed(pushWidgetUpdate, 65);
  };

  final Runnable immediateLiveUpdate = () -> {
   refreshPreview.run();
   mainHandler.removeCallbacks(pushWidgetUpdate);
   updateAll(host);
  };

  // Preset selector
  TextView presetLabel = new TextView(host);
  presetLabel.setText("Glass style");
  presetLabel.setTextSize(13);
  presetLabel.setTypeface(NativeUI.font(host, true));
  presetLabel.setTextColor(ink);
  presetLabel.setPadding(0, NativeUI.dp(host, 2), 0, NativeUI.dp(host, 8));
  body.addView(presetLabel);

  final List<Button> presetButtons = new ArrayList<>();
  final String[] currentPreset = {sanitizePreset(sp.getString(KEY_PRESET, DEFAULT_PRESET))};

  final Runnable stylePresetButtons = () -> {
   for (int i = 0; i < PRESET_IDS.length; i++) {
    Button b = presetButtons.get(i);
    boolean active = PRESET_IDS[i].equals(currentPreset[0]);
    GradientDrawable bg = NativeUI.bg(active ? AppAppearance.selected(host) : (bw ? 0xff141414 : light ? 0xffeef4fc : 0xff142235), 14);
    bg.setStroke(NativeUI.dp(host, active ? 1.6f : 1f), active ? accent : (bw ? 0xff2c2c2c : light ? 0xffcdddf1 : 0xff2d415e));
    b.setBackground(bg);
    b.setTextColor(active ? (bw ? 0xffffffff : accent) : ink);
    b.setTypeface(NativeUI.font(host, active));
   }
  };

  LinearLayout row1 = new LinearLayout(host);
  row1.setOrientation(LinearLayout.HORIZONTAL);
  LinearLayout row2 = new LinearLayout(host);
  row2.setOrientation(LinearLayout.HORIZONTAL);
  LinearLayout.LayoutParams r2Lp = new LinearLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
  r2Lp.topMargin = NativeUI.dp(host, 8);
  r2Lp.bottomMargin = NativeUI.dp(host, 12);

  for (int i = 0; i < PRESET_IDS.length; i++) {
   final String pid = PRESET_IDS[i];
   Button chip = new Button(host);
   chip.setAllCaps(false);
   chip.setText(PRESET_LABELS[i]);
   chip.setTextSize(12.5f);
   chip.setSingleLine(true);
   chip.setStateListAnimator(null);
   chip.setMinHeight(NativeUI.dp(host, 42));
   chip.setMinimumHeight(NativeUI.dp(host, 42));
   chip.setPadding(NativeUI.dp(host, 8), NativeUI.dp(host, 6), NativeUI.dp(host, 8), NativeUI.dp(host, 6));
   chip.setOnClickListener(v -> {
    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    currentPreset[0] = pid;
    sp.edit().putString(KEY_PRESET, pid).apply();
    stylePresetButtons.run();
    immediateLiveUpdate.run();
   });
   presetButtons.add(chip);
   LinearLayout targetRow = i < 3 ? row1 : row2;
   LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
   boolean isLastInRow = (i == 2 || i == PRESET_IDS.length - 1);
   if (!isLastInRow) clp.setMarginEnd(NativeUI.dp(host, 8));
   targetRow.addView(chip, clp);
  }
  body.addView(row1);
  body.addView(row2, r2Lp);
  stylePresetButtons.run();

  final boolean[] programmatic = {false};

  // Helper to add a SeekBar card row
  class SliderHolder {
   final SeekBar bar;
   final TextView valLabel;
   SliderHolder(SeekBar b, TextView v) { bar = b; valLabel = v; }
  }

  // Opacity SeekBar (20..100)
  int curOpacity = clamp(sp.getInt(KEY_OPACITY, DEFAULT_OPACITY), 20, 100);
  int curCorner = clamp(sp.getInt(KEY_CORNER, DEFAULT_CORNER), 10, 34);
  int curScale = clamp(sp.getInt(KEY_SCALE, DEFAULT_SCALE), 85, 120);

  final SliderHolder[] sliders = new SliderHolder[3];
  String[] sliderTitles = {"Glass opacity", "Corner radius", "Content scale"};
  final String[] sliderUnits = {"%", " dp", "%"};
  final int[] sliderMins = {20, 10, 85};
  int[] sliderMaxes = {100, 34, 120};
  int[] sliderInitials = {curOpacity, curCorner, curScale};
  final String[] sliderKeys = {KEY_OPACITY, KEY_CORNER, KEY_SCALE};

  for (int i = 0; i < 3; i++) {
   final int idx = i;
   LinearLayout box = new LinearLayout(host);
   box.setOrientation(LinearLayout.VERTICAL);
   box.setBackground(NativeUI.wellCard(host, 14));
   box.setPadding(NativeUI.dp(host, 14), NativeUI.dp(host, 10), NativeUI.dp(host, 14), NativeUI.dp(host, 10));
   LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
   boxLp.bottomMargin = NativeUI.dp(host, 10);

   LinearLayout header = new LinearLayout(host);
   header.setOrientation(LinearLayout.HORIZONTAL);
   header.setGravity(Gravity.CENTER_VERTICAL);

   TextView lbl = new TextView(host);
   lbl.setText(sliderTitles[i]);
   lbl.setTextSize(13.5f);
   lbl.setTypeface(NativeUI.font(host, false));
   lbl.setTextColor(ink);
   header.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

   final TextView val = new TextView(host);
   val.setText(sliderInitials[i] + sliderUnits[i]);
   val.setTextSize(13f);
   val.setFontFeatureSettings("tnum");
   val.setTypeface(NativeUI.font(host, true));
   val.setTextColor(bw ? 0xffffffff : accent);
   header.addView(val);
   box.addView(header);

   SeekBar sb = new SeekBar(host);
   sb.setMax(sliderMaxes[i] - sliderMins[i]);
   sb.setProgress(sliderInitials[i] - sliderMins[i]);
   sb.setProgressTintList(ColorStateList.valueOf(bw ? 0xffffffff : accent));
   sb.setThumbTintList(ColorStateList.valueOf(bw ? 0xffffffff : accent));
   sb.setProgressBackgroundTintList(ColorStateList.valueOf(light ? 0x30102a4e : 0x30ffffff));
   sb.setPadding(NativeUI.dp(host, 4), NativeUI.dp(host, 8), NativeUI.dp(host, 4), NativeUI.dp(host, 2));
   sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
    @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
     int actual = sliderMins[idx] + progress;
     val.setText(actual + sliderUnits[idx]);
     if (!fromUser || programmatic[0]) return;
     sp.edit().putInt(sliderKeys[idx], actual).apply();
     scheduleLiveUpdate.run();
    }
    @Override public void onStartTrackingTouch(SeekBar seekBar) {}
    @Override public void onStopTrackingTouch(SeekBar seekBar) {
     if (programmatic[0]) return;
     int actual = sliderMins[idx] + seekBar.getProgress();
     sp.edit().putInt(sliderKeys[idx], actual).apply();
     immediateLiveUpdate.run();
    }
   });
   box.addView(sb, new LinearLayout.LayoutParams(
    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
   body.addView(box, boxLp);
   sliders[i] = new SliderHolder(sb, val);
  }

  // Switches for Mascot, Ring, Subtitle
  String[] switchLabels = {"Show mascot character", "Show progress ring", "Show subtitle text"};
  final String[] switchKeys = {KEY_MASCOT, KEY_RING, KEY_SUBTITLE};
  final Switch[] switches = new Switch[3];

  LinearLayout switchCard = new LinearLayout(host);
  switchCard.setOrientation(LinearLayout.VERTICAL);
  switchCard.setBackground(NativeUI.wellCard(host, 14));
  switchCard.setPadding(NativeUI.dp(host, 14), NativeUI.dp(host, 4), NativeUI.dp(host, 14), NativeUI.dp(host, 4));
  LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
   ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
  scLp.bottomMargin = NativeUI.dp(host, 6);

  for (int i = 0; i < 3; i++) {
   final String key = switchKeys[i];
   Switch sw = new Switch(host);
   sw.setText(switchLabels[i]);
   sw.setTextSize(13.5f);
   sw.setTypeface(NativeUI.font(host, false));
   sw.setTextColor(ink);
   sw.setSwitchMinWidth(NativeUI.dp(host, 44));
   sw.setSwitchPadding(NativeUI.dp(host, 12));
   sw.setPadding(0, NativeUI.dp(host, 10), 0, NativeUI.dp(host, 10));
   sw.setChecked(sp.getBoolean(key, true));
   NativeUI.glassSwitch(sw);
   sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
    if (programmatic[0]) return;
    sp.edit().putBoolean(key, isChecked).apply();
    immediateLiveUpdate.run();
   });
   switchCard.addView(sw, new LinearLayout.LayoutParams(
    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
   switches[i] = sw;
  }
  body.addView(switchCard, scLp);

  refreshPreview.run();

  int themeRes = light ? android.R.style.Theme_Material_Light_Dialog_Alert : R.style.RegainDialog;
  final AlertDialog dialog = new AlertDialog.Builder(host, themeRes)
   .setView(root)
   .setNeutralButton("Reset", null)
   .setPositiveButton("Done", (d, which) -> immediateLiveUpdate.run())
   .create();

  dialog.setOnDismissListener(d -> mainHandler.removeCallbacks(pushWidgetUpdate));
  dialog.show();

  if (dialog.getWindow() != null) {
   dialog.getWindow().setBackgroundDrawable(NativeUI.glass(host, AppAppearance.surface(host), 24, LiquidSurface.SHEET));
   dialog.getWindow().setDimAmount(0.32f);
   dialog.getWindow().setLayout(
    Math.min(NativeUI.dp(host, 560), host.getResources().getDisplayMetrics().widthPixels - NativeUI.dp(host, 24)),
    ViewGroup.LayoutParams.WRAP_CONTENT
   );
  }

  for (int btnId : new int[]{DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEUTRAL}) {
   Button b = dialog.getButton(btnId);
   if (b != null) {
    b.setAllCaps(false);
    b.setTextColor(bw ? 0xffffffff : accent);
    b.setTypeface(NativeUI.font(host, true));
    b.setMinHeight(NativeUI.dp(host, 48));
    b.setBackground(NativeUI.flatRipple(host, 0x00ffffff, 14));
    b.setPadding(NativeUI.dp(host, 16), NativeUI.dp(host, 8), NativeUI.dp(host, 16), NativeUI.dp(host, 8));
   }
  }

  Button resetBtn = dialog.getButton(DialogInterface.BUTTON_NEUTRAL);
  if (resetBtn != null) {
   resetBtn.setOnClickListener(v -> {
    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    programmatic[0] = true;
    try {
     sp.edit()
      .putString(KEY_PRESET, DEFAULT_PRESET)
      .putInt(KEY_OPACITY, DEFAULT_OPACITY)
      .putInt(KEY_CORNER, DEFAULT_CORNER)
      .putInt(KEY_SCALE, DEFAULT_SCALE)
      .putBoolean(KEY_MASCOT, true)
      .putBoolean(KEY_RING, true)
      .putBoolean(KEY_SUBTITLE, true)
      .apply();
     currentPreset[0] = DEFAULT_PRESET;
     stylePresetButtons.run();
     sliders[0].bar.setProgress(DEFAULT_OPACITY - sliderMins[0]);
     sliders[1].bar.setProgress(DEFAULT_CORNER - sliderMins[1]);
     sliders[2].bar.setProgress(DEFAULT_SCALE - sliderMins[2]);
     for (Switch sw : switches) sw.setChecked(true);
    } finally {
     programmatic[0] = false;
    }
    immediateLiveUpdate.run();
   });
  }
 }
}
