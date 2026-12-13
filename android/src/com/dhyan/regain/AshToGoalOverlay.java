package com.dhyan.regain.v4;

import android.animation.*;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;

/**
 * Next-level Regain Focus & Stopwatch Completion Effect:
 * Attaches to Window DecorView so it is ALWAYS visible full-screen even when scrolled.
 * 1) Sweeping ember burn line dissolves the timer bar into ash cinders + bright comet particles.
 * 2) Embers arc in swirling vortex helices straight to the Daily Goal card.
 * 3) Double shockwaves + overshoot bounce + optional Daily Goal Complete fireworks!
 */
final class AshToGoalOverlay extends View {
 private static final class Particle {
  int kind; // 0 = ash cinder, 1 = comet ember to goal, 2 = goal-complete firework burst
  float sx, sy, px, py, cx, cy, vx, vy, size, delay, dur, seed;
  int color;
 }

 private final Particle[] particles;
 private final Paint ashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint emberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint burnLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillText = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF sourceRect;
 private final float tx, ty;
 private final long addedMs;
 private final boolean goalComplete;
 private final View heroTarget;
 private ValueAnimator anim;
 private float elapsedSec = 0f;
 private boolean impactFired = false;

 static void play(Activity host, RectF capturedSourceRect, View timerFallback, View goalHero, long sessionMs, boolean goalComplete) {
  if (host == null || !NativeUI.motion(host)) return;
  ViewGroup decor = (ViewGroup) host.getWindow().getDecorView();
  if (decor == null) return;

  int[] dLoc = new int[2];
  decor.getLocationInWindow(dLoc);
  int sw = decor.getWidth(), sh = decor.getHeight();
  if (sw <= 0 || sh <= 0) return;

  RectF sRect = capturedSourceRect != null && capturedSourceRect.width() > 0 ? new RectF(capturedSourceRect) : new RectF(sw * 0.12f, sh * 0.45f, sw * 0.88f, sh * 0.62f);
  if (capturedSourceRect == null && timerFallback != null && timerFallback.getWidth() > 0) {
   int[] sl = new int[2];
   timerFallback.getLocationInWindow(sl);
   sRect.set(sl[0] - dLoc[0], sl[1] - dLoc[1], sl[0] - dLoc[0] + timerFallback.getWidth(), sl[1] - dLoc[1] + timerFallback.getHeight());
  }

  float targetX = sw * 0.56f;
  float targetY = NativeUI.dp(host, 148);
  if (goalHero != null && goalHero.getWidth() > 0) {
   int[] gl = new int[2];
   goalHero.getLocationInWindow(gl);
   targetX = (gl[0] - dLoc[0]) + goalHero.getWidth() * 0.62f;
   float gy = (gl[1] - dLoc[1]) + goalHero.getHeight() * 0.48f;
   // If hero was scrolled slightly above top, target top safe anchor so explosion stays visible!
   targetY = Math.max(NativeUI.dp(host, 118), Math.min(sh * 0.42f, gy));
  }

  if (timerFallback != null) {
   timerFallback.animate().cancel();
   timerFallback.setScaleX(0.95f);
   timerFallback.setScaleY(0.95f);
   timerFallback.setAlpha(0.45f);
   timerFallback.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(480).setInterpolator(new OvershootInterpolator(1.7f)).start();
  }

  AshToGoalOverlay ov = new AshToGoalOverlay(host, sRect, targetX, targetY, Math.max(1000L, sessionMs), goalComplete, goalHero);
  decor.addView(ov, new FrameLayout.LayoutParams(-1, -1));
  ov.start();
 }

 private AshToGoalOverlay(Context c, RectF sRect, float tx, float ty, long addedMs, boolean goalComplete, View heroTarget) {
  super(c);
  this.sourceRect = sRect;
  this.tx = tx;
  this.ty = ty;
  this.addedMs = addedMs;
  this.goalComplete = goalComplete;
  this.heroTarget = heroTarget;
  setElevation(NativeUI.dp(c, 50));

  emberPaint.setStyle(Paint.Style.STROKE);
  emberPaint.setStrokeCap(Paint.Cap.ROUND);
  corePaint.setColor(0xffffffff);
  burnLinePaint.setStyle(Paint.Style.STROKE);
  burnLinePaint.setStrokeCap(Paint.Cap.ROUND);
  ringPaint.setStyle(Paint.Style.STROKE);
  pillPaint.setColor(goalComplete ? 0xff422006 : 0xff064e3b);
  pillBorder.setStyle(Paint.Style.STROKE);
  pillBorder.setStrokeWidth(NativeUI.dp(c, 1.5f));
  pillBorder.setColor(goalComplete ? 0xfffbbf24 : 0xff34d399);
  pillText.setColor(goalComplete ? 0xfffef08a : 0xff6ee7b7);
  pillText.setTextSize(NativeUI.dp(c, 14f));
  pillText.setTypeface(NativeUI.font(c, true));
  pillText.setTextAlign(Paint.Align.CENTER);

  int count = goalComplete ? 240 : 180;
  particles = new Particle[count];
  int[] emberPalette = {0xff6ee7b7, 0xff34d399, 0xfffde047, 0xffffffff, 0xff60a5fa};
  int[] fwPalette = {0xfffbbf24, 0xff34d399, 0xfffef08a, 0xffa78bfa, 0xfffb7185};
  float d = NativeUI.dp(c, 1);

  for (int i = 0; i < count; i++) {
   Particle p = new Particle();
   if (goalComplete && i >= 180) {
    p.kind = 2; // Goal-complete firework spark bursting from hero center
    double ang = (Math.PI * 2.0) * ((i - 180) / 60.0) + (Math.random() - 0.5) * 0.2;
    float spd = (110f + (float) Math.random() * 190f) * d;
    p.sx = tx;
    p.sy = ty;
    p.px = tx;
    p.py = ty;
    p.vx = (float) Math.cos(ang) * spd;
    p.vy = (float) Math.sin(ang) * spd;
    p.size = (2.8f + (float) Math.random() * 3.2f) * d;
    p.color = fwPalette[i % fwPalette.length];
    p.delay = 0.78f + (float) Math.random() * 0.14f;
    p.dur = 0.72f + (float) Math.random() * 0.35f;
    p.seed = (float) Math.random() * 6.28f;
   } else {
    float normX = (i % 90) / 90f;
    p.kind = (i % 5 == 0 || i % 5 == 3) ? 0 : 1; // 40% ash cinders, 60% flying embers
    p.sx = sRect.left + normX * sRect.width();
    p.sy = sRect.top + sRect.height() * (0.14f + (float) Math.random() * 0.72f);
    p.px = p.sx;
    p.py = p.sy;
    p.cx = (p.sx + tx) * 0.5f + ((float) Math.random() - 0.5f) * 200f * d;
    p.cy = Math.min(p.sy, ty) - (65f + (float) Math.random() * 165f) * d;
    p.vx = ((float) Math.random() - 0.5f) * 110f * d;
    p.vy = (35f + (float) Math.random() * 110f) * d;
    p.size = (p.kind == 0 ? (3.2f + (float) Math.random() * 3.8f) : (2.8f + (float) Math.random() * 3.8f)) * d;
    p.color = p.kind == 0 ? (i % 2 == 0 ? 0xff71717a : 0xffe4e4e7) : emberPalette[i % emberPalette.length];
    p.delay = normX * 0.28f; // Sweeping left-to-right burn wave!
    p.dur = p.kind == 0 ? (0.76f + (float) Math.random() * 0.42f) : (0.64f + (float) Math.random() * 0.30f);
    p.seed = (float) (Math.random() * Math.PI * 2.0);
   }
   particles[i] = p;
  }
 }

 void start() {
  anim = ValueAnimator.ofFloat(0f, 1.72f);
  anim.setDuration(1720L);
  anim.setInterpolator(new android.view.animation.LinearInterpolator());
  anim.addUpdateListener(a -> {
   elapsedSec = (float) a.getAnimatedValue();
   if (!impactFired && elapsedSec >= 0.78f) {
    impactFired = true;
    if (heroTarget != null) {
     heroTarget.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
     heroTarget.animate().cancel();
     heroTarget.animate().scaleX(1.045f).scaleY(1.045f).setDuration(170).withEndAction(() ->
      heroTarget.animate().scaleX(1f).scaleY(1f).setDuration(340).setInterpolator(new OvershootInterpolator(2.1f)).start()
     ).start();
    }
   }
   invalidate();
  });
  anim.addListener(new AnimatorListenerAdapter() {
   @Override public void onAnimationEnd(Animator animation) {
    ViewGroup parent = (ViewGroup) getParent();
    if (parent != null) parent.removeView(AshToGoalOverlay.this);
   }
  });
  anim.start();
 }

 @Override protected void onDraw(Canvas canvas) {
  float density = NativeUI.dp(getContext(), 1);

  // Incandescent sweep burn line across timer card (0.0s -> 0.34s)
  if (elapsedSec <= 0.36f) {
   float pSweep = elapsedSec / 0.36f;
   float bx = sourceRect.left + pSweep * sourceRect.width();
   int ba = (int) Math.max(0, Math.min(255, Math.round(230 * Math.sin(pSweep * Math.PI))));
   burnLinePaint.setColor(0x00fde047 | (ba << 24));
   burnLinePaint.setStrokeWidth(4f * density);
   canvas.drawLine(bx, sourceRect.top + 8f * density, bx, sourceRect.bottom - 8f * density, burnLinePaint);
  }

  for (Particle p : particles) {
   float t = (elapsedSec - p.delay) / p.dur;
   if (t < 0f || t > 1f) continue;
   if (p.kind == 0) {
    float x = p.sx + p.vx * t + (float) Math.sin(t * 12f + p.seed) * 10f * density;
    float y = p.sy + p.vy * t * t + (float) Math.cos(t * 8f + p.seed) * 6f * density;
    int a = Math.max(0, Math.min(255, Math.round(225f * (1f - t))));
    ashPaint.setColor((p.color & 0xffffff) | (a << 24));
    canvas.save();
    canvas.translate(x, y);
    canvas.rotate((t * 320f) + p.seed * 50f);
    canvas.drawRect(-p.size / 2f, -p.size / 2f, p.size / 2f, p.size * 0.42f, ashPaint);
    canvas.restore();
   } else if (p.kind == 1) {
    float ease = 1f - (float) Math.pow(1f - t, 2.3);
    float inv = 1f - ease;
    float x = inv * inv * p.sx + 2f * inv * ease * p.cx + ease * ease * tx + (float) Math.sin(ease * 10f + p.seed) * 10f * density * (1f - ease);
    float y = inv * inv * p.sy + 2f * inv * ease * p.cy + ease * ease * ty;
    int a = Math.max(0, Math.min(255, (int) Math.round(255 * Math.sin(Math.min(1f, t) * Math.PI))));
    emberPaint.setColor((p.color & 0xffffff) | (a << 24));
    emberPaint.setStrokeWidth(p.size * 0.9f);
    canvas.drawLine(p.px, p.py, x, y, emberPaint);
    corePaint.setAlpha(a);
    canvas.drawCircle(x, y, p.size * 0.56f, corePaint);
    p.px = x;
    p.py = y;
   } else {
    float dec = 1f - (float) Math.pow(1f - t, 2.0);
    float x = p.sx + p.vx * dec;
    float y = p.sy + p.vy * dec + (45f * density * t * t);
    int a = Math.max(0, Math.min(255, Math.round(255f * (1f - t))));
    emberPaint.setColor((p.color & 0xffffff) | (a << 24));
    emberPaint.setStrokeWidth(p.size * 0.85f);
    canvas.drawLine(p.px, p.py, x, y, emberPaint);
    corePaint.setAlpha(a);
    canvas.drawCircle(x, y, p.size * 0.48f, corePaint);
    p.px = x;
    p.py = y;
   }
  }

  // Dual shockwave rings + rising Victory Capsule
  if (elapsedSec >= 0.78f) {
   float s = Math.min(1f, (elapsedSec - 0.78f) / 0.80f);
   int a = Math.max(0, Math.min(255, Math.round(235f * (1f - s))));
   ringPaint.setColor(((goalComplete ? 0xfffbbf24 : 0xff34d399) & 0xffffff) | (a << 24));
   ringPaint.setStrokeWidth(NativeUI.dp(getContext(), 3.6f) * (1f - 0.5f * s));
   canvas.drawCircle(tx, ty, NativeUI.dp(getContext(), 22 + 92 * s), ringPaint);
   ringPaint.setStrokeWidth(NativeUI.dp(getContext(), 2f) * (1f - 0.4f * s));
   canvas.drawCircle(tx, ty, NativeUI.dp(getContext(), 12 + 54 * s), ringPaint);

   String label = goalComplete
    ? "★ DAILY GOAL CRUSHED! (+" + J.duration(addedMs) + ")"
    : "+" + J.duration(addedMs) + " → Daily Goal ⚡";
   float tw = pillText.measureText(label) + NativeUI.dp(getContext(), 32);
   float rise = NativeUI.dp(getContext(), 54) * s;
   float py = ty - NativeUI.dp(getContext(), 6) - rise;
   RectF r = new RectF(tx - tw / 2f, py - NativeUI.dp(getContext(), 17), tx + tw / 2f, py + NativeUI.dp(getContext(), 17));
   int pa = Math.max(0, Math.min(255, (int) Math.round(255 * Math.sin(Math.min(1f, s) * Math.PI))));
   pillPaint.setAlpha(pa);
   pillBorder.setAlpha(pa);
   pillText.setAlpha(pa);
   canvas.drawRoundRect(r, NativeUI.dp(getContext(), 18), NativeUI.dp(getContext(), 18), pillPaint);
   canvas.drawRoundRect(r, NativeUI.dp(getContext(), 18), NativeUI.dp(getContext(), 18), pillBorder);
   canvas.drawText(label, tx, py + NativeUI.dp(getContext(), 5f), pillText);
  }
 }
}
