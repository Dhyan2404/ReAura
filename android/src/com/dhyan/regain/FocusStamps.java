package com.dhyan.regain.v4;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;

/** Collectible Regain Focus Stamps passport with signature tactile ink-slam animations. */
final class FocusStamps {
 static final class StampSpec {
  final String id, title, tag, asset;
  final int hours, accentColor;
  StampSpec(String id, int hours, String title, String tag, int accentColor, String asset) {
   this.id = id; this.hours = hours; this.title = title; this.tag = tag; this.accentColor = accentColor; this.asset = asset;
  }
 }

 static final StampSpec[] CATALOG = {
  new StampSpec("spark", 1, "First Spark", "IGNITED", 0xff34d399, "goal-fresh.webp"),
  new StampSpec("flow", 5, "Deep Flow", "LOCKED IN", 0xff60a5fa, "goal-focusing.webp"),
  new StampSpec("storm", 15, "Storm Scholar", "UNSTOPPABLE", 0xff818cf8, "goal-rain.webp"),
  new StampSpec("reader", 30, "Night Reader", "BOOKWORM", 0xffc084fc, "goal-reading.webp"),
  new StampSpec("wave", 50, "Morning Wave", "STREAK", 0xff22d3ee, "goal-wave.webp"),
  new StampSpec("triumph", 100, "Triumph Seal", "CHAMPION", 0xfffbbf24, "goal-cheering.webp"),
  new StampSpec("silver", 250, "Silver Crest", "ELITE", 0xffcbd5e1, "league_silver_badge.webp"),
  new StampSpec("gold", 500, "Gold Crown", "LEGEND", 0xfff59e0b, "league_gold_badge.webp")
 };

 static boolean isTodayStamped(NativeStore s, long todayMs) {
  String today = J.day(SyncClock.now());
  return today.equals(s.prefs.getString("dailyStampDay", "")) || todayMs >= 25 * 60000L;
 }

 static void claimToday(NativeStore s) {
  s.prefs.edit().putString("dailyStampDay", J.day(SyncClock.now())).apply();
 }

 static int earnedCount(long totalMs) {
  int c = 0;
  for (StampSpec sp : CATALOG) if (totalMs >= sp.hours * 3600000L) c++;
  return c;
 }

 static StampSpec nextStamp(long totalMs) {
  for (StampSpec sp : CATALOG) if (totalMs < sp.hours * 3600000L) return sp;
  return CATALOG[CATALOG.length - 1];
 }

 static Bitmap loadArt(Context c, String asset) {
  try (java.io.InputStream is = c.getAssets().open("media/" + asset)) {
   return BitmapFactory.decodeStream(is);
  } catch (Exception e) {
   return null;
  }
 }

 /** Plays Regain's signature slam-down, overshoot rebound & expanding ink shockwave ring. */
 static void slam(View sealView, View shockRing) {
  if (sealView == null || !NativeUI.motion(sealView.getContext())) return;
  sealView.animate().cancel();
  sealView.setScaleX(2.05f);
  sealView.setScaleY(2.05f);
  sealView.setRotation(-14f);
  sealView.setAlpha(0.7f);
  sealView.animate()
   .scaleX(1f).scaleY(1f).rotation(-3f).alpha(1f)
   .setDuration(420)
   .setInterpolator(new OvershootInterpolator(2.1f))
   .start();
  if (shockRing != null) {
   shockRing.animate().cancel();
   shockRing.setVisibility(View.VISIBLE);
   shockRing.setScaleX(0.7f);
   shockRing.setScaleY(0.7f);
   shockRing.setAlpha(0.85f);
   shockRing.animate()
    .scaleX(1.55f).scaleY(1.55f).alpha(0f)
    .setDuration(520)
    .withEndAction(() -> shockRing.setVisibility(View.INVISIBLE))
    .start();
  }
 }

 /** Compact Today passport strip showing today's collectible seal + Slam button. */
 static LinearLayout todayStrip(MainActivity host, NativeStore s, long todayMs, long totalMs, Runnable openBook) {
  Context c = host;
  int ink = AppAppearance.ink(c), muted = AppAppearance.muted(c);
  StampSpec next = nextStamp(totalMs);
  boolean stamped = isTodayStamped(s, todayMs);

  LinearLayout card = new LinearLayout(c);
  card.setOrientation(LinearLayout.HORIZONTAL);
  card.setGravity(Gravity.CENTER_VERTICAL);
  card.setPadding(NativeUI.dp(c, 16), NativeUI.dp(c, 15), NativeUI.dp(c, 16), NativeUI.dp(c, 15));
  card.setBackground(NativeUI.surface(c, 0xffffffff, 22));
  card.setElevation(NativeUI.dp(c, 7));
  NativeUI.attachPressDepth(card);

  FrameLayout sealHost = new FrameLayout(c);
  View ring = new View(c);
  GradientDrawable ringGd = new GradientDrawable();
  ringGd.setShape(GradientDrawable.OVAL);
  ringGd.setStroke(NativeUI.dp(c, 2), next.accentColor);
  ring.setBackground(ringGd);
  ring.setVisibility(View.INVISIBLE);
  sealHost.addView(ring, new FrameLayout.LayoutParams(NativeUI.dp(c, 58), NativeUI.dp(c, 58), Gravity.CENTER));

  SealView seal = new SealView(c, next, stamped);
  sealHost.addView(seal, new FrameLayout.LayoutParams(NativeUI.dp(c, 58), NativeUI.dp(c, 58), Gravity.CENTER));
  card.addView(sealHost, new LinearLayout.LayoutParams(NativeUI.dp(c, 64), NativeUI.dp(c, 64)));

  LinearLayout copy = new LinearLayout(c);
  copy.setOrientation(LinearLayout.VERTICAL);
  LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(0, -2, 1f);
  copyLp.leftMargin = NativeUI.dp(c, 12);
  copyLp.rightMargin = NativeUI.dp(c, 8);

  TextView eye = host.text("DAILY PASSPORT STAMP", 10, next.accentColor);
  eye.setTypeface(NativeUI.font(c, true));
  eye.setLetterSpacing(0.12f);
  TextView title = host.text(stamped ? "Stamped for Today ✓" : "Tap to claim today’s stamp", 15, ink);
  title.setTypeface(NativeUI.font(c, true));
  title.setPadding(0, NativeUI.dp(c, 2), 0, NativeUI.dp(c, 2));
  TextView sub = host.text(earnedCount(totalMs) + "/" + CATALOG.length + " seals unlocked · Next: " + next.title, 12, muted);
  copy.addView(eye); copy.addView(title); copy.addView(sub);
  card.addView(copy, copyLp);

  Button btn = new Button(c);
  btn.setAllCaps(false);
  btn.setText(stamped ? "Passport" : "Stamp!");
  btn.setTextSize(13);
  btn.setTypeface(NativeUI.font(c, true));
  btn.setTextColor(stamped ? ink : (AppAppearance.bw(c) ? 0xff000000 : 0xffffffff));
  btn.setBackground(NativeUI.liquidButton(c, !stamped));
  btn.setStateListAnimator(null);
  btn.setPadding(NativeUI.dp(c, 14), 0, NativeUI.dp(c, 14), 0);
  NativeUI.attachPressDepth(btn);
  card.addView(btn, new LinearLayout.LayoutParams(-2, NativeUI.dp(c, 42)));

  View.OnClickListener doStamp = v -> {
   v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
   claimToday(s);
   seal.setStamped(true);
   title.setText("Stamped for Today ✓");
   slam(seal, ring);
   if (stamped && openBook != null && v == btn) openBook.run();
  };
  sealHost.setOnClickListener(doStamp);
  btn.setOnClickListener(doStamp);
  card.setOnClickListener(v -> {
   if (openBook != null) openBook.run();
  });
  return card;
 }

 /** Builds the full tactile Stamp Passport grid inside a parent container (Settings folder or dialog). */
 static void populatePassport(MainActivity host, LinearLayout parent, NativeStore s, long totalMs) {
  Context c = host;
  int ink = AppAppearance.ink(c), muted = AppAppearance.muted(c);
  for (int i = 0; i < CATALOG.length; i += 2) {
   LinearLayout row = new LinearLayout(c);
   row.setOrientation(LinearLayout.HORIZONTAL);
   LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, -2);
   rLp.bottomMargin = NativeUI.dp(c, 10);
   for (int k = i; k < Math.min(i + 2, CATALOG.length); k++) {
    final StampSpec sp = CATALOG[k];
    final boolean unlocked = totalMs >= sp.hours * 3600000L;
    LinearLayout tile = new LinearLayout(c);
    tile.setOrientation(LinearLayout.VERTICAL);
    tile.setGravity(Gravity.CENTER_HORIZONTAL);
    tile.setPadding(NativeUI.dp(c, 10), NativeUI.dp(c, 14), NativeUI.dp(c, 10), NativeUI.dp(c, 12));
    tile.setBackground(NativeUI.wellCard(c, 18));
    tile.setElevation(NativeUI.dp(c, unlocked ? 5 : 2));
    NativeUI.attachPressDepth(tile);

    FrameLayout sealHost = new FrameLayout(c);
    View ring = new View(c);
    GradientDrawable ringGd = new GradientDrawable();
    ringGd.setShape(GradientDrawable.OVAL);
    ringGd.setStroke(NativeUI.dp(c, 2), sp.accentColor);
    ring.setBackground(ringGd);
    ring.setVisibility(View.INVISIBLE);
    sealHost.addView(ring, new FrameLayout.LayoutParams(NativeUI.dp(c, 74), NativeUI.dp(c, 74), Gravity.CENTER));

    SealView seal = new SealView(c, sp, unlocked);
    sealHost.addView(seal, new FrameLayout.LayoutParams(NativeUI.dp(c, 74), NativeUI.dp(c, 74), Gravity.CENTER));
    tile.addView(sealHost, new LinearLayout.LayoutParams(NativeUI.dp(c, 78), NativeUI.dp(c, 78)));

    TextView tTitle = host.text(sp.title, 14, ink);
    tTitle.setTypeface(NativeUI.font(c, true));
    tTitle.setPadding(0, NativeUI.dp(c, 6), 0, NativeUI.dp(c, 2));
    TextView tSub = host.text(unlocked ? sp.hours + "h · " + sp.tag : J.duration(Math.max(0, sp.hours * 3600000L - totalMs)) + " left", 11, unlocked ? sp.accentColor : muted);
    tSub.setTypeface(NativeUI.font(c, unlocked));
    tile.addView(tTitle);
    tile.addView(tSub);

    tile.setOnClickListener(v -> {
     v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
     if (unlocked) slam(seal, ring);
     else {
      seal.animate().rotation(-6f).setDuration(70).withEndAction(() ->
       seal.animate().rotation(6f).setDuration(70).withEndAction(() ->
        seal.animate().rotation(0f).setDuration(90).start()
       ).start()
      ).start();
      host.toast("Focus " + J.duration(Math.max(0, sp.hours * 3600000L - totalMs)) + " more to unlock " + sp.title + ".");
     }
    });

    LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, -2, 1f);
    if (k % 2 == 0) tLp.rightMargin = NativeUI.dp(c, 5);
    else tLp.leftMargin = NativeUI.dp(c, 5);
    row.addView(tile, tLp);
   }
   parent.addView(row, rLp);
  }
 }

 /** Circular embossed stamp canvas drawing character art inside a dashed passport ink border. */
 static final class SealView extends View {
  private final StampSpec spec;
  private boolean stamped;
  private final Bitmap art;
  private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
  private final ColorMatrixColorFilter dimFilter;

  SealView(Context c, StampSpec spec, boolean stamped) {
   super(c);
   this.spec = spec;
   this.stamped = stamped;
   this.art = loadArt(c, spec.asset);
   ColorMatrix cm = new ColorMatrix();
   cm.setSaturation(0.12f);
   dimFilter = new ColorMatrixColorFilter(cm);
   if (stamped) setRotation(-4f);
  }

  void setStamped(boolean value) {
   stamped = value;
   invalidate();
  }

  @Override protected void onDraw(Canvas canvas) {
   super.onDraw(canvas);
   float w = getWidth(), h = getHeight(), cx = w * 0.5f, cy = h * 0.5f;
   float r = Math.min(w, h) * 0.46f;
   if (r <= 2f) return;

   // Soft recessed seal base
   p.reset();
   p.setFlags(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
   p.setStyle(Paint.Style.FILL);
   p.setColor(stamped ? ((spec.accentColor & 0x00ffffff) | 0x26000000) : 0x16ffffff);
   canvas.drawCircle(cx, cy, r, p);

   // Dashed passport ring
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(NativeUI.dp(getContext(), stamped ? 2.2f : 1.3f));
   p.setColor(stamped ? spec.accentColor : 0x45ffffff);
   p.setPathEffect(new DashPathEffect(new float[]{NativeUI.dp(getContext(), 5), NativeUI.dp(getContext(), 3)}, 0));
   canvas.drawCircle(cx, cy, r - NativeUI.dp(getContext(), 2), p);
   p.setPathEffect(null);

   if (art != null) {
    float pad = r * 0.68f;
    RectF dst = new RectF(cx - pad, cy - pad, cx + pad, cy + pad);
    p.setStyle(Paint.Style.FILL);
    p.setAlpha(stamped ? 255 : 95);
    p.setColorFilter(stamped ? null : dimFilter);
    canvas.drawBitmap(art, null, dst, p);
    p.setColorFilter(null);
    p.setAlpha(255);
   }
  }
 }
}
