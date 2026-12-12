package com.dhyan.regain.v4;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.*;

/**
 * Regain-inspired Focus Completion Overlay:
 * Dissolves the focus/stopwatch card into ash flakes & glowing ember particles that arc into the Daily Goal ring.
 */
final class AshToGoalOverlay extends View {
 private static final class Particle {
  boolean isAsh;
  float sx, sy, px, py, cx, cy, vx, vy, size, delay, dur, seed;
  int color;
 }

 private final Particle[] particles = new Particle[112];
 private final Paint ashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint emberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint pillText = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final float tx, ty;
 private final long addedMs;
 private final View heroTarget;
 private ValueAnimator anim;
 private float elapsedSec = 0f;
 private boolean impactFired = false;

 static void play(FrameLayout stage, View timerSource, View goalHero, long sessionMs) {
  if (stage == null || timerSource == null || goalHero == null || !NativeUI.motion(stage.getContext())) return;
  int[] stLoc = new int[2], srcLoc = new int[2], dstLoc = new int[2];
  stage.getLocationInWindow(stLoc);
  timerSource.getLocationInWindow(srcLoc);
  goalHero.getLocationInWindow(dstLoc);
  RectF sRect = new RectF(
   srcLoc[0] - stLoc[0], srcLoc[1] - stLoc[1],
   srcLoc[0] - stLoc[0] + timerSource.getWidth(),
   srcLoc[1] - stLoc[1] + timerSource.getHeight()
  );
  float targetX = (dstLoc[0] - stLoc[0]) + goalHero.getWidth() * 0.65f;
  float targetY = (dstLoc[1] - stLoc[1]) + goalHero.getHeight() * 0.45f;
  if (sRect.width() <= 0 || goalHero.getWidth() <= 0) return;

  // Shatter pulse on the source timer card
  timerSource.animate().cancel();
  timerSource.setScaleX(0.97f);
  timerSource.setScaleY(0.97f);
  timerSource.setAlpha(0.75f);
  timerSource.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(420).setInterpolator(new OvershootInterpolator(1.5f)).start();

  AshToGoalOverlay ov = new AshToGoalOverlay(stage.getContext(), sRect, targetX, targetY, Math.max(0, sessionMs), goalHero);
  stage.addView(ov, new FrameLayout.LayoutParams(-1, -1));
  ov.start();
 }

 private AshToGoalOverlay(Context c, RectF sRect, float tx, float ty, long addedMs, View heroTarget) {
  super(c);
  this.tx = tx;
  this.ty = ty;
  this.addedMs = addedMs;
  this.heroTarget = heroTarget;
  setElevation(NativeUI.dp(c, 30));

  emberPaint.setStyle(Paint.Style.STROKE);
  emberPaint.setStrokeCap(Paint.Cap.ROUND);
  corePaint.setColor(0xffffffff);
  ringPaint.setStyle(Paint.Style.STROKE);
  ringPaint.setColor(0xff34d399);
  pillPaint.setColor(0xff064e3b);
  pillBorder.setStyle(Paint.Style.STROKE);
  pillBorder.setStrokeWidth(NativeUI.dp(c, 1.2f));
  pillBorder.setColor(0xff34d399);
  pillText.setColor(0xff6ee7b7);
  pillText.setTextSize(NativeUI.dp(c, 13.5f));
  pillText.setTypeface(NativeUI.font(c, true));
  pillText.setTextAlign(Paint.Align.CENTER);

  int[] palette = {0xff6ee7b7, 0xff34d399, 0xfffde047, 0xffffffff, 0xff93c5fd};
  float d = NativeUI.dp(c, 1);
  for (int i = 0; i < particles.length; i++) {
   Particle p = new Particle();
   p.isAsh = (i % 3 == 0);
   p.sx = sRect.left + (float) Math.random() * sRect.width();
   p.sy = sRect.top + sRect.height() * (0.16f + (float) Math.random() * 0.68f);
   p.px = p.sx;
   p.py = p.sy;
   p.cx = (p.sx + tx) * 0.5f + ((float) Math.random() - 0.5f) * 160f * d;
   p.cy = Math.min(p.sy, ty) - (55f + (float) Math.random() * 140f) * d;
   p.vx = ((float) Math.random() - 0.5f) * 85f * d;
   p.vy = (25f + (float) Math.random() * 80f) * d;
   p.size = (p.isAsh ? (2.6f + (float) Math.random() * 3.0f) : (2.4f + (float) Math.random() * 3.4f)) * d;
   p.color = p.isAsh ? (i % 2 == 0 ? 0xff71717a : 0xffd4d4d8) : palette[i % palette.length];
   p.delay = (float) Math.random() * 0.24f;
   p.dur = p.isAsh ? (0.72f + (float) Math.random() * 0.42f) : (0.70f + (float) Math.random() * 0.36f);
   p.seed = (float) (Math.random() * Math.PI * 2.0);
   particles[i] = p;
  }
 }

 void start() {
  anim = ValueAnimator.ofFloat(0f, 1.52f);
  anim.setDuration(1520L);
  anim.setInterpolator(new android.view.animation.LinearInterpolator());
  anim.addUpdateListener(a -> {
   elapsedSec = (float) a.getAnimatedValue();
   if (!impactFired && elapsedSec >= 0.80f) {
    impactFired = true;
    heroTarget.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
    heroTarget.animate().cancel();
    heroTarget.animate().scaleX(1.032f).scaleY(1.032f).setDuration(170).withEndAction(() ->
     heroTarget.animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(new OvershootInterpolator(1.8f)).start()
    ).start();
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
  for (Particle p : particles) {
   float t = (elapsedSec - p.delay) / p.dur;
   if (t < 0f || t > 1f) continue;
   if (p.isAsh) {
    float x = p.sx + p.vx * t + (float) Math.sin(t * 11f + p.seed) * 9f * density;
    float y = p.sy + p.vy * t * t + (float) Math.cos(t * 8f + p.seed) * 5f * density;
    int a = Math.max(0, Math.min(255, Math.round(215 * (1f - t))));
    ashPaint.setColor((p.color & 0xffffff) | (a << 24));
    canvas.save();
    canvas.translate(x, y);
    canvas.rotate((t * 280f) + p.seed * 40f);
    canvas.drawRect(-p.size / 2f, -p.size / 2f, p.size / 2f, p.size * 0.35f, ashPaint);
    canvas.restore();
   } else {
    float ease = 1f - (float) Math.pow(1f - t, 2.2);
    float inv = 1f - ease;
    float x = inv * inv * p.sx + 2f * inv * ease * p.cx + ease * ease * tx + (float) Math.sin(ease * 9f + p.seed) * 8f * density * (1f - ease);
    float y = inv * inv * p.sy + 2f * inv * ease * p.cy + ease * ease * ty;
    int a = Math.max(0, Math.min(255, (int) Math.round(255 * Math.sin(Math.min(1f, t) * Math.PI))));
    emberPaint.setColor((p.color & 0xffffff) | (a << 24));
    emberPaint.setStrokeWidth(p.size * 0.85f);
    canvas.drawLine(p.px, p.py, x, y, emberPaint);
    corePaint.setAlpha(a);
    canvas.drawCircle(x, y, p.size * 0.52f, corePaint);
    p.px = x;
    p.py = y;
   }
  }

  // Impact shockwave ring + floating "+Xm → Goal" pill
  if (elapsedSec >= 0.80f) {
   float s = Math.min(1f, (elapsedSec - 0.80f) / 0.65f);
   int a = Math.max(0, Math.min(255, Math.round(220 * (1f - s))));
   ringPaint.setAlpha(a);
   ringPaint.setStrokeWidth(NativeUI.dp(getContext(), 3.2f) * (1f - 0.55f * s));
   canvas.drawCircle(tx, ty, NativeUI.dp(getContext(), 20 + 68 * s), ringPaint);

   if (addedMs >= 60000L) {
    String label = "+" + J.duration(addedMs) + " → Daily Goal";
    float tw = pillText.measureText(label) + NativeUI.dp(getContext(), 28);
    float rise = NativeUI.dp(getContext(), 44) * s;
    float py = ty - NativeUI.dp(getContext(), 8) - rise;
    RectF r = new RectF(tx - tw / 2f, py - NativeUI.dp(getContext(), 15), tx + tw / 2f, py + NativeUI.dp(getContext(), 15));
    int pa = Math.max(0, Math.min(255, (int) Math.round(255 * Math.sin(Math.min(1f, s) * Math.PI))));
    pillPaint.setAlpha(pa);
    pillBorder.setAlpha(pa);
    pillText.setAlpha(pa);
    canvas.drawRoundRect(r, NativeUI.dp(getContext(), 16), NativeUI.dp(getContext(), 16), pillPaint);
    canvas.drawRoundRect(r, NativeUI.dp(getContext(), 16), NativeUI.dp(getContext(), 16), pillBorder);
    canvas.drawText(label, tx, py + NativeUI.dp(getContext(), 4.5f), pillText);
   }
  }
 }
}
