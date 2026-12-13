package com.dhyan.regain.v4;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;

/** Stateful Canvas artwork for platform Switch and CheckBox controls. */
final class GlassControl extends Drawable implements Drawable.Callback {
 static final int TRACK = 0, THUMB = 1, CHECK = 2;

 final Context context;
 final int kind;
 final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF box = new RectF();
 private final RectF inner = new RectF();
 private final Path tickFull = new Path();
 private final Path tickSeg = new Path();
 private final PathMeasure tickMeasure = new PathMeasure();

 boolean checked, enabled = true, focused, pressed;
 int alpha = 255;
 private float checkProgress, pressProgress;
 private boolean laidOut;
 private ValueAnimator checkAnim, pressAnim;
 private Shader cachedSheen;
 private int sheenW = -1, sheenH = -1;
 private boolean sheenLight, sheenBw;

 GlassControl(Context c, int type) {
  context = c;
  kind = type;
  rimPaint.setStyle(Paint.Style.STROKE);
 }

 @Override public boolean isStateful() { return true; }

 @Override protected boolean onStateChange(int[] states) {
  boolean on = false, active = false, foc = false, down = false;
  for (int state : states) {
   if (state == android.R.attr.state_checked) on = true;
   else if (state == android.R.attr.state_enabled) active = true;
   else if (state == android.R.attr.state_focused) foc = true;
   else if (state == android.R.attr.state_pressed) down = true;
  }
  boolean changed = on != checked || active != enabled || foc != focused || down != pressed;
  if (!changed) return false;

  boolean checkChanged = on != checked;
  boolean pressChanged = down != pressed;
  checked = on;
  enabled = active;
  focused = foc;
  pressed = down;

  boolean canAnimate = laidOut && NativeUI.motion(context) && Looper.myLooper() != null;
  if (checkChanged) {
   animateCheck(on ? 1f : 0f, canAnimate);
  }
  if (pressChanged) {
   animatePress(down ? 1f : 0f, canAnimate);
  }
  invalidateSelf();
  return true;
 }

 private void animateCheck(float target, boolean animate) {
  if (checkAnim != null) checkAnim.cancel();
  if (!animate || Math.abs(checkProgress - target) < 0.001f) {
   checkProgress = target;
   return;
  }
  checkAnim = ValueAnimator.ofFloat(checkProgress, target);
  checkAnim.setDuration(kind == CHECK ? 190L : 205L);
  checkAnim.setInterpolator(new DecelerateInterpolator(1.6f));
  checkAnim.addUpdateListener(a -> {
   checkProgress = (float) a.getAnimatedValue();
   invalidateSelf();
  });
  checkAnim.start();
 }

 private void animatePress(float target, boolean animate) {
  if (pressAnim != null) pressAnim.cancel();
  if (!animate || Math.abs(pressProgress - target) < 0.001f) {
   pressProgress = target;
   return;
  }
  pressAnim = ValueAnimator.ofFloat(pressProgress, target);
  pressAnim.setDuration(target > 0.5f ? 85L : 160L);
  pressAnim.setInterpolator(new DecelerateInterpolator(1.4f));
  pressAnim.addUpdateListener(a -> {
   pressProgress = (float) a.getAnimatedValue();
   invalidateSelf();
  });
  pressAnim.start();
 }

 @Override protected void onBoundsChange(Rect bounds) {
  super.onBoundsChange(bounds);
  if (!bounds.isEmpty() && !laidOut) {
   laidOut = true;
   checkProgress = checked ? 1f : 0f;
   pressProgress = pressed ? 1f : 0f;
  }
 }

 @Override public int getIntrinsicWidth() { return NativeUI.dp(context, kind == TRACK ? 50 : kind == THUMB ? 24 : 25); }
 @Override public int getIntrinsicHeight() { return NativeUI.dp(context, kind == TRACK ? 28 : kind == THUMB ? 24 : 25); }

 @Override public boolean getPadding(Rect out) {
  int p = kind == TRACK ? NativeUI.dp(context, 2) : 0;
  out.set(p, p, p, p);
  return p > 0;
 }

 @Override public void draw(Canvas canvas) {
  Rect bounds = getBounds();
  int w = bounds.width(), h = bounds.height();
  if (w < 1 || h < 1) return;
  if (!laidOut) {
   laidOut = true;
   checkProgress = checked ? 1f : 0f;
   pressProgress = pressed ? 1f : 0f;
  }

  boolean light = AppAppearance.light(context);
  boolean bw = AppAppearance.bw(context);
  boolean solid = AppAppearance.reduceTransparency(context);
  float blurFactor = AppAppearance.blur(context) / 100f;
  float dp1 = Math.max(1f, NativeUI.dp(context, 1));
  int effAlpha = enabled ? alpha : Math.round(alpha * 0.45f);
  float p = Math.max(0f, Math.min(1f, checkProgress));
  float pr = Math.max(0f, Math.min(1f, pressProgress));

  if (kind == TRACK) {
   drawTrack(canvas, bounds, dp1, light, bw, solid, blurFactor, effAlpha, p, pr);
  } else if (kind == THUMB) {
   drawThumb(canvas, bounds, dp1, light, bw, solid, blurFactor, effAlpha, p, pr);
  } else {
   drawCheck(canvas, bounds, dp1, light, bw, solid, blurFactor, effAlpha, p, pr);
  }
 }

 private void drawTrack(Canvas canvas, Rect bounds, float dp1, boolean light, boolean bw, boolean solid, float blurFactor, int effAlpha, float p, float pr) {
  float inset = dp1 * 0.75f;
  box.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset);
  float radius = box.height() * 0.5f;

  int offFill = bw ? 0xff161616 : (light ? 0xffd2dfec : 0xff28394d);
  int onFill = bw ? 0xfff3f3f3 : (light ? 0xff0068d9 : 0xff438bdb);
  int fillColor = lerpArgb(offFill, onFill, p);
  if (!solid) {
   int glassAlpha = bw ? 236 : (light ? 222 : 210);
   fillColor = withScaledAlpha(fillColor, glassAlpha * effAlpha / 255);
  } else {
   fillColor = withScaledAlpha(fillColor, effAlpha);
  }
  paint.setStyle(Paint.Style.FILL);
  paint.setShader(null);
  paint.setColor(fillColor);
  canvas.drawRoundRect(box, radius, radius, paint);

  if (!solid) {
   paintSheen(canvas, box, radius, light, bw, Math.round(effAlpha * (0.45f + blurFactor * 0.35f + pr * 0.12f)));
  }

  int offRim = bw ? 0xff4a4a4a : (light ? 0xff9eb3c8 : 0x45ffffff);
  int onRim = bw ? 0xffffffff : (light ? 0xff2b83e6 : 0x7099ccff);
  int rimColor = lerpArgb(offRim, onRim, p);
  rimPaint.setStrokeWidth(focused ? dp1 * 2f : dp1);
  if (focused) {
   rimColor = bw ? 0xffffffff : AppAppearance.accent(context);
  }
  rimPaint.setColor(withScaledAlpha(rimColor, effAlpha));
  canvas.drawRoundRect(box, radius, radius, rimPaint);
 }

 private void drawThumb(Canvas canvas, Rect bounds, float dp1, boolean light, boolean bw, boolean solid, float blurFactor, int effAlpha, float p, float pr) {
  float motionMorph = (float) Math.sin(Math.PI * p);
  float shrink = dp1 * (1.25f - pr * 0.65f);
  float morphX = dp1 * 1.1f * motionMorph;
  float left = bounds.left + shrink - morphX * 0.4f;
  float right = bounds.right - shrink + morphX * 0.4f;
  float top = bounds.top + shrink + morphX * 0.25f;
  float bottom = bounds.bottom - shrink - morphX * 0.25f;

  // Soft elevation contact shadow beneath the droplet thumb.
  paint.setStyle(Paint.Style.FILL);
  paint.setShader(null);
  paint.setColor(withScaledAlpha(0x36000000, effAlpha));
  box.set(left, top + dp1 * 0.9f, right, bottom + dp1 * 1.1f);
  canvas.drawRoundRect(box, box.height() * 0.5f, box.height() * 0.5f, paint);

  box.set(left, top, right, bottom);
  float radius = box.height() * 0.5f;

  int offThumb = bw ? 0xffe4e4e4 : (light ? 0xffffffff : 0xffd5dfee);
  int onThumb = bw ? 0xff101010 : (light ? 0xffffffff : 0xfff1f7ff);
  int thumbColor = lerpArgb(offThumb, onThumb, p);
  if (pr > 0.01f && !(bw && checked)) {
   thumbColor = lerpArgb(thumbColor, 0xffffffff, pr * 0.25f);
  }
  paint.setColor(withScaledAlpha(thumbColor, effAlpha));
  canvas.drawRoundRect(box, radius, radius, paint);

  if (!solid) {
   paintSheen(canvas, box, radius, light, bw, Math.round(effAlpha * (0.55f + blurFactor * 0.3f)));
  }

  int rimColor = bw ? (checked ? 0xff3c3c3c : 0xffffffff) : (light ? 0x559cb2ca : 0x7affffff);
  if (focused) {
   rimPaint.setStrokeWidth(dp1 * 1.8f);
   rimColor = bw ? 0xffffffff : AppAppearance.accent(context);
  } else {
   rimPaint.setStrokeWidth(dp1 * 0.85f);
  }
  rimPaint.setColor(withScaledAlpha(rimColor, effAlpha));
  canvas.drawRoundRect(box, radius, radius, rimPaint);
 }

 private void drawCheck(Canvas canvas, Rect bounds, float dp1, boolean light, boolean bw, boolean solid, float blurFactor, int effAlpha, float p, float pr) {
  float inset = dp1 * (1f + pr * 0.45f);
  box.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset);
  float corner = Math.min(NativeUI.dp(context, 7), Math.min(box.width(), box.height()) * 0.36f);

  int offFill = bw ? 0xff161616 : (light ? 0xffeef4fc : 0xff223247);
  int onFill = bw ? 0xffffffff : (light ? 0xff0068d9 : 0xff8dc6ff);
  int fillColor = lerpArgb(offFill, onFill, p);
  paint.setStyle(Paint.Style.FILL);
  paint.setShader(null);
  paint.setColor(withScaledAlpha(fillColor, solid ? effAlpha : Math.round(effAlpha * 0.94f)));
  canvas.drawRoundRect(box, corner, corner, paint);

  if (!solid) {
   paintSheen(canvas, box, corner, light, bw, Math.round(effAlpha * (0.4f + blurFactor * 0.35f)));
  }

  int offRim = bw ? 0xff4e4e4e : (light ? 0xff9fb4ca : 0x45ffffff);
  int onRim = bw ? 0xffffffff : (light ? 0xff0055b8 : 0x99d6ebff);
  int rimColor = focused ? (bw ? 0xffffffff : AppAppearance.accent(context)) : lerpArgb(offRim, onRim, p);
  rimPaint.setStrokeWidth(focused ? dp1 * 2f : dp1);
  rimPaint.setColor(withScaledAlpha(rimColor, effAlpha));
  canvas.drawRoundRect(box, corner, corner, rimPaint);

  if (p > 0.02f) {
   int tickColor = bw ? 0xff000000 : (light ? 0xffffffff : 0xff0d233a);
   paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeWidth(dp1 * 2.1f);
   paint.setStrokeCap(Paint.Cap.ROUND);
   paint.setStrokeJoin(Paint.Join.ROUND);
   paint.setColor(withScaledAlpha(tickColor, Math.round(effAlpha * Math.min(1f, p * 1.4f))));

   tickFull.rewind();
   tickFull.moveTo(box.left + box.width() * 0.23f, box.top + box.height() * 0.51f);
   tickFull.lineTo(box.left + box.width() * 0.42f, box.top + box.height() * 0.70f);
   tickFull.lineTo(box.left + box.width() * 0.78f, box.top + box.height() * 0.31f);

   if (p >= 0.995f) {
    canvas.drawPath(tickFull, paint);
   } else {
    tickMeasure.setPath(tickFull, false);
    float len = tickMeasure.getLength();
    tickSeg.rewind();
    tickMeasure.getSegment(0f, len * p, tickSeg, true);
    canvas.drawPath(tickSeg, paint);
   }
   paint.setStyle(Paint.Style.FILL);
  }
 }

 private void paintSheen(Canvas canvas, RectF rect, float radius, boolean light, boolean bw, int sheenAlpha) {
  int w = Math.max(1, Math.round(rect.width())), h = Math.max(1, Math.round(rect.height()));
  if (cachedSheen == null || w != sheenW || h != sheenH || light != sheenLight || bw != sheenBw) {
   sheenW = w;
   sheenH = h;
   sheenLight = light;
   sheenBw = bw;
   int top = bw ? 0x26ffffff : (light ? 0x60ffffff : 0x32ffffff);
   cachedSheen = new LinearGradient(0f, 0f, 0f, h, new int[]{top, 0x00ffffff}, new float[]{0f, 0.72f}, Shader.TileMode.CLAMP);
  }
  inner.set(rect);
  float inset = Math.max(0.5f, rect.height() * 0.04f);
  inner.inset(inset, inset);
  int save = canvas.save();
  canvas.translate(inner.left, inner.top);
  sheenPaint.setShader(cachedSheen);
  sheenPaint.setAlpha(Math.max(0, Math.min(255, sheenAlpha)));
  canvas.drawRoundRect(0f, 0f, inner.width(), inner.height(), Math.max(0f, radius - inset), Math.max(0f, radius - inset), sheenPaint);
  sheenPaint.setShader(null);
  canvas.restoreToCount(save);
 }

 private static int lerpArgb(int a, int b, float t) {
  float k = Math.max(0f, Math.min(1f, t));
  int aa = Color.alpha(a), ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
  int ba = Color.alpha(b), br = Color.red(b), bg = Color.green(b), bb = Color.blue(b);
  return Color.argb(
   Math.round(aa + (ba - aa) * k),
   Math.round(ar + (br - ar) * k),
   Math.round(ag + (bg - ag) * k),
   Math.round(ab + (bb - ab) * k)
  );
 }

 private static int withScaledAlpha(int argb, int scaleAlpha) {
  int a = Math.max(0, Math.min(255, Color.alpha(argb) * Math.max(0, Math.min(255, scaleAlpha)) / 255));
  return (argb & 0x00ffffff) | (a << 24);
 }

 @Override public boolean setVisible(boolean visible, boolean restart) {
  boolean changed = super.setVisible(visible, restart);
  if (!visible) {
   if (checkAnim != null) checkAnim.cancel();
   if (pressAnim != null) pressAnim.cancel();
   checkProgress = checked ? 1f : 0f;
   pressProgress = pressed ? 1f : 0f;
  }
  return changed;
 }

 @Override public void setAlpha(int value) {
  alpha = Math.max(0, Math.min(255, value));
  invalidateSelf();
 }

 @Override public void setColorFilter(ColorFilter f) {
  paint.setColorFilter(f);
  rimPaint.setColorFilter(f);
  sheenPaint.setColorFilter(f);
  invalidateSelf();
 }

 @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
 @Override public void invalidateDrawable(Drawable d) { invalidateSelf(); }
 @Override public void scheduleDrawable(Drawable d, Runnable r, long at) { scheduleSelf(r, at); }
 @Override public void unscheduleDrawable(Drawable d, Runnable r) { unscheduleSelf(r); }
}
