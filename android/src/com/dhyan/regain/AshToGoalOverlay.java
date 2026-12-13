package com.dhyan.regain.v4;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.*;
import android.os.Build;
import android.view.*;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/** Carries a saved session from the captured timer circle to the live Daily Goal orbit. */
final class AshToGoalOverlay extends View {
 private static final int PAIRS = 11;
 private static final int IGNITION_MS = 220;
 private static final int IMPACT_MS = 840;
 private static final int DURATION_MS = 1720;
 private static final int CORE = 0xffffffff;
 private static final int ORANGE_CORE = 0xffffedd5;
 private static final int ORANGE = 0xffff9f0a;
 private static final int ORANGE_DEEP = 0xffff5e00;
 private static final int WHITE_SOFT = 0xffe2e8f0;

 private static final class Orb {
  float sx, sy, c1x, c1y;
  float landingX, landingY; // Unit vector from the goal center to the contact point.
  float size, igniteMs, launchMs, landMs;
 }

 private final Orb[] orbs = new Orb[PAIRS * 2];
 private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint orangeHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint whiteHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillText = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF ringBounds = new RectF();
 private final RectF pillRect = new RectF();
 private final int[] origin = new int[2], orbit = new int[2];
 private final float dp, ringCx, ringCy, ringR, fillFraction;
 private final View goalHero;
 private final boolean goalComplete;
 private final String pillLabel;
 private final float pillTextOffsetY, pillWidth;

 private float tx, ty, targetRingRadius;
 private ValueAnimator anim;
 private float elapsedMs;
 private boolean impactFired;

 static void play(Activity host, RectF capturedSourceRect, View timerFallback, View goalHero, long sessionMs, boolean goalComplete) {
  play(host, capturedSourceRect, timerFallback, goalHero, sessionMs, goalComplete, 1f);
 }

 static void play(Activity host, RectF capturedSourceRect, View timerFallback, View goalHero, long sessionMs, boolean goalComplete, float fillFraction) {
  if (host == null || host.isFinishing() || host.isDestroyed() || !NativeUI.motion(host)) return;
  ViewGroup decor = (ViewGroup) host.getWindow().getDecorView();
  if (!decor.isAttachedToWindow() || decor.getWidth() <= 0 || decor.getHeight() <= 0) return;

  // MainActivity captures the old timer in decor coordinates before rebuilding the screen.
  RectF sourceRect = capturedSourceRect;
  if (sourceRect == null || sourceRect.isEmpty()) {
   if (timerFallback == null || timerFallback.getWidth() <= 0 || timerFallback.getHeight() <= 0) return;
   int[] d = new int[2], t = new int[2];
   decor.getLocationInWindow(d);
   timerFallback.getLocationInWindow(t);
   float x = t[0] - d[0], y = t[1] - d[1];
   sourceRect = new RectF(x, y, x + timerFallback.getWidth(), y + timerFallback.getHeight());
  }

  AshToGoalOverlay overlay = new AshToGoalOverlay(host, sourceRect, goalHero, sessionMs, goalComplete, fillFraction);
  decor.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
  overlay.start(host);
 }

 private AshToGoalOverlay(Activity host, RectF sourceRect, View goalHero, long sessionMs, boolean goalComplete, float fillFraction) {
  super(host);
  this.goalHero = goalHero;
  this.goalComplete = goalComplete;
  this.fillFraction = Math.max(0.06f, Math.min(1f, fillFraction));
  dp = getResources().getDisplayMetrics().density;
  ringCx = sourceRect.centerX();
  ringCy = sourceRect.centerY();
  ringR = Math.max(48f * dp, Math.min(140f * dp, Math.min(sourceRect.width(), sourceRect.height()) * 0.451f));
  ringBounds.set(ringCx - ringR, ringCy - ringR, ringCx + ringR, ringCy + ringR);
  setElevation(50f * dp);
  setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

  View decor = host.getWindow().getDecorView();
  decor.getLocationInWindow(origin);
  tx = decor.getWidth() * 0.56f;
  ty = 148f * dp;
  targetRingRadius = 33f * dp;
  updateTarget();
  initOrbs();

  stroke.setStyle(Paint.Style.STROKE);
  stroke.setStrokeCap(Paint.Cap.ROUND);
  // Two unit-space shaders let each orb morph smoothly from orange aura on the ring to white glow in flight.
  orangeHalo.setShader(new RadialGradient(0f, 0f, 4.5f,
   new int[]{ORANGE_CORE, ORANGE, 0xaaff9f0a, 0x44ff5e00, 0x00ff5e00},
   new float[]{0f, 0.22f, 0.42f, 0.70f, 1f}, Shader.TileMode.CLAMP));
  whiteHalo.setShader(new RadialGradient(0f, 0f, 4.5f,
   new int[]{CORE, WHITE_SOFT, 0xaae2e8f0, 0x44ffffff, 0x00ffffff},
   new float[]{0f, 0.24f, 0.46f, 0.72f, 1f}, Shader.TileMode.CLAMP));
  core.setColor(CORE);

  boolean light = AppAppearance.light(host);
  pillPaint.setColor(light ? 0xffffffff : 0xff0b192c);
  pillText.setColor(light ? 0xff0f172a : 0xfff0f9ff);
  pillText.setTextSize(13.5f * dp);
  pillText.setTypeface(NativeUI.font(host, true));
  pillText.setTextAlign(Paint.Align.CENTER);
  pillTextOffsetY = -(pillText.ascent() + pillText.descent()) * 0.5f;
  long mins = sessionMs / 60000L;
  String delta = mins == 0 ? "+" + Math.max(1L, sessionMs / 1000L) + "s"
   : (mins < 60L ? "+" + mins + "m" : "+" + J.duration(sessionMs));
  pillLabel = goalComplete ? "★ " + delta + " · Goal" : delta;
  pillWidth = pillText.measureText(pillLabel) + 28f * dp;
 }

 private void updateTarget() {
  if (goalHero == null || !goalHero.isAttachedToWindow()) return;
  if (goalHero instanceof GoalHero && ((GoalHero) goalHero).getOrbitCenterInWindow(orbit)) {
   tx = orbit[0] - origin[0];
   ty = orbit[1] - origin[1];
   float radius = ((GoalHero) goalHero).getOrbitRingRadiusPx();
   if (radius > 0f) targetRingRadius = radius;
  } else if (goalHero.getWidth() > 0) {
   goalHero.getLocationInWindow(orbit);
   tx = orbit[0] - origin[0] + goalHero.getWidth() * 0.62f;
   ty = orbit[1] - origin[1] + goalHero.getHeight() * 0.48f;
  }
 }

 private void initOrbs() {
  double approach = Math.atan2(ringCy - ty, ringCx - tx);
  double filledSpan = 2.0 * Math.PI * fillFraction;
  for (int i = 0; i < orbs.length; i++) {
   Orb o = orbs[i] = new Orb();
   int step = i % PAIRS;
   double frac = orbs.length <= 1 ? 0.5 : i / (double) (orbs.length - 1);
   double angle = -Math.PI * 0.5 + filledSpan * frac;
   float ux = (float) Math.cos(angle), uy = (float) Math.sin(angle);
   o.sx = ringCx + ringR * ux;
   o.sy = ringCy + ringR * uy;
   // Leave only the filled arc outward with a subtle swirl, then bend into the Daily Goal ring.
   o.c1x = o.sx + ringR * (0.48f * ux - 0.52f * uy);
   o.c1y = o.sy + ringR * (0.48f * uy + 0.52f * ux);
   double contact = approach + Math.sin(angle - approach) * 1.24;
   o.landingX = (float) Math.cos(contact);
   o.landingY = (float) Math.sin(contact);
   o.size = (2.4f + (i * 7 % 5) * 0.42f) * dp;
   o.igniteMs = step * 180f / PAIRS;
   o.launchMs = 115f + o.igniteMs;
   o.landMs = IMPACT_MS + (step - PAIRS / 2) * 12f;
  }
 }

 private void start(Activity host) {
  anim = ValueAnimator.ofFloat(0f, 1f);
  anim.setDuration(DURATION_MS);
  anim.setInterpolator(new LinearInterpolator());
  anim.addUpdateListener(a -> {
   if (host.isFinishing() || host.isDestroyed()) {
    a.cancel();
    return;
   }
   elapsedMs = a.getAnimatedFraction() * DURATION_MS;
   if (!impactFired && elapsedMs >= IMPACT_MS) {
    impactFired = true;
    if (goalHero != null && goalHero.isAttachedToWindow()) {
     goalHero.performHapticFeedback(Build.VERSION.SDK_INT >= 30
      ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
     if (goalHero instanceof GoalHero) ((GoalHero) goalHero).triggerAuraAbsorb(goalComplete);
    }
   }
   invalidate();
  });
  anim.addListener(new AnimatorListenerAdapter() {
   @Override public void onAnimationEnd(Animator animation) {
    anim = null;
    ViewParent parent = getParent();
    if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(AshToGoalOverlay.this);
   }
  });
  anim.start();
 }

 @Override protected void onDetachedFromWindow() {
  if (anim != null) {
   // External detach is already removing us. Cancel without re-entering removeView.
   anim.removeAllListeners();
   anim.removeAllUpdateListeners();
   anim.cancel();
   anim = null;
  }
  super.onDetachedFromWindow();
 }

 @Override protected void onDraw(Canvas canvas) {
  // The page may still be scrolling to the goal during takeoff.
  getLocationInWindow(origin);
  updateTarget();
  if (elapsedMs < IGNITION_MS) drawIgnition(canvas);
  if (elapsedMs >= IMPACT_MS) drawAbsorption(canvas);
  for (Orb orb : orbs) {
   if (elapsedMs >= orb.igniteMs && elapsedMs < orb.landMs + 60f) drawOrb(canvas, orb);
  }
 }

 private void setStroke(int color, float width, float alpha) {
  stroke.setColor(color);
  stroke.setStrokeWidth(width * dp);
  stroke.setAlpha(Math.round(alpha));
 }

 private void drawIgnition(Canvas canvas) {
  float t = elapsedMs / IGNITION_MS;
  float pulse = (float) Math.sin(Math.PI * t);
  float shakeAmp = 4.2f * dp * pulse;
  float shakeX = (float) Math.sin(elapsedMs * 0.22f) * shakeAmp;
  float shakeY = (float) Math.cos(elapsedMs * 0.29f) * shakeAmp;
  float filledSweep = 360f * fillFraction;

  canvas.save();
  canvas.translate(shakeX, shakeY);
  setStroke(ORANGE_DEEP, 13f, 64f * pulse);
  canvas.drawArc(ringBounds, -90f, filledSweep, false, stroke);
  setStroke(ORANGE, 5.2f, 168f * pulse);
  canvas.drawArc(ringBounds, -90f, filledSweep, false, stroke);
  setStroke(ORANGE_CORE, 1.8f, 235f * pulse);
  canvas.drawArc(ringBounds, -90f, filledSweep, false, stroke);

  // Sweeping ignition crest travels strictly along the filled portion of the circumference.
  float sweep = filledSweep * Math.min(1f, t * 1.15f);
  float length = Math.min(Math.max(18f, filledSweep * 0.38f), sweep);
  float tip = -90f + sweep;
  setStroke(ORANGE_DEEP, 9.5f, 138f * pulse);
  canvas.drawArc(ringBounds, tip - length, length, false, stroke);
  setStroke(ORANGE, 4.4f, 255f * pulse);
  canvas.drawArc(ringBounds, tip - length, length, false, stroke);
  setStroke(ORANGE_CORE, 2.2f, 255f * pulse);
  canvas.drawArc(ringBounds, tip - length * 0.65f, length * 0.65f, false, stroke);
  canvas.restore();
 }

 private static float unit(float value) {
  return Math.max(0f, Math.min(1f, value));
 }

 private static int lerpColor(int a, int b, float t) {
  float k = unit(t);
  int ca = Math.round(((a >>> 24) & 0xff) + (((b >>> 24) & 0xff) - ((a >>> 24) & 0xff)) * k);
  int cr = Math.round(((a >>> 16) & 0xff) + (((b >>> 16) & 0xff) - ((a >>> 16) & 0xff)) * k);
  int cg = Math.round(((a >>> 8) & 0xff) + (((b >>> 8) & 0xff) - ((a >>> 8) & 0xff)) * k);
  int cb = Math.round((a & 0xff) + ((b & 0xff) - (a & 0xff)) * k);
  return (ca << 24) | (cr << 16) | (cg << 8) | cb;
 }

 private static float cubic(float start, float c1, float c2, float end, float t) {
  float u = 1f - t;
  return u * u * u * start + 3f * u * t * (u * c1 + t * c2) + t * t * t * end;
 }

 private void drawOrb(Canvas canvas, Orb o) {
  float endX = tx + targetRingRadius * o.landingX;
  float endY = ty + targetRingRadius * o.landingY;
  float approach = Math.min(86f * dp, ringR * 0.85f);
  float c2x = endX + approach * o.landingX;
  float c2y = endY + approach * o.landingY;
  float alpha = unit((elapsedMs - o.igniteMs) / 42f) * unit((o.landMs + 60f - elapsedMs) / 60f);
  float flightMs = o.landMs - o.launchMs;
  float t = unit((elapsedMs - o.launchMs) / flightMs);
  float u = t * t * (2f - t);
  float headX = cubic(o.sx, o.c1x, c2x, endX, u);
  float headY = cubic(o.sy, o.c1y, c2y, endY, u);
  float morph = unit((u - 0.14f) / 0.68f);
  int outerColor = lerpColor(ORANGE_DEEP, WHITE_SOFT, morph);
  int innerColor = lerpColor(ORANGE, CORE, morph);

  // Sample earlier positions on the same cubic so the tail follows every bend.
  float x = headX, y = headY;
  for (int i = 1; i <= 5 && t > 0f; i++) {
   t = unit((elapsedMs - o.launchMs - i * 12f) / flightMs);
   u = t * t * (2f - t);
   float px = cubic(o.sx, o.c1x, c2x, endX, u);
   float py = cubic(o.sy, o.c1y, c2y, endY, u);
   float fade = (6f - i) * 0.2f;
   setStroke(outerColor, 6f * fade, 62f * fade * alpha);
   canvas.drawLine(x, y, px, py, stroke);
   setStroke(innerColor, 2.4f * fade, 178f * fade * alpha);
   canvas.drawLine(x, y, px, py, stroke);
   x = px;
   y = py;
  }

  float size = o.size * (0.65f + 0.35f * alpha);
  int orangeAlpha = Math.round(255f * alpha * (1f - morph));
  int whiteAlpha = Math.round(255f * alpha * morph);
  core.setColor(lerpColor(ORANGE_CORE, CORE, morph));
  core.setAlpha(Math.round(255f * alpha));
  canvas.save();
  canvas.translate(headX, headY);
  canvas.scale(size, size);
  if (orangeAlpha > 2) {
   orangeHalo.setAlpha(orangeAlpha);
   canvas.drawCircle(0f, 0f, 4.5f, orangeHalo);
  }
  if (whiteAlpha > 2) {
   whiteHalo.setAlpha(whiteAlpha);
   canvas.drawCircle(0f, 0f, 4.5f, whiteHalo);
  }
  canvas.drawCircle(0f, 0f, 0.85f, core);
  canvas.restore();
 }

 private void drawAbsorption(Canvas canvas) {
  float age = elapsedMs - IMPACT_MS;
  float bloom = 1f - unit(age / 420f);
  float wave = 1f - unit(age / 680f);
  float radius = targetRingRadius + 38f * dp * (1f - wave * wave * wave);
  setStroke(WHITE_SOFT, 9f * wave, 74f * wave * wave);
  canvas.drawCircle(tx, ty, radius, stroke);
  setStroke(CORE, 1.8f, 215f * wave * wave);
  canvas.drawCircle(tx, ty, radius, stroke);
  setStroke(WHITE_SOFT, 10f, 138f * bloom);
  canvas.drawCircle(tx, ty, targetRingRadius, stroke);
  setStroke(CORE, 2.2f, 250f * bloom);
  canvas.drawCircle(tx, ty, targetRingRadius, stroke);

  float t = age / (DURATION_MS - IMPACT_MS);
  float alpha = unit(t / 0.16f) * unit((1f - t) / 0.28f);
  float rise = 46f * dp * t * (2f - t);
  float y = Math.max(44f * dp, ty - targetRingRadius - 14f * dp - rise);
  float halfW = pillWidth * 0.5f, halfH = 16f * dp;
  float x = Math.max(halfW, Math.min(getWidth() - halfW, tx));
  pillRect.set(x - halfW, y - halfH, x + halfW, y + halfH);
  pillPaint.setAlpha(Math.round(232f * alpha));
  pillText.setAlpha(Math.round(255f * alpha));
  setStroke(CORE, 1f, 170f * alpha);
  canvas.drawRoundRect(pillRect, halfH, halfH, pillPaint);
  canvas.drawRoundRect(pillRect, halfH, halfH, stroke);
  canvas.drawText(pillLabel, x, y + pillTextOffsetY, pillText);
 }
}
