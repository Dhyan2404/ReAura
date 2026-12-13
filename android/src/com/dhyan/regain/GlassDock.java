package com.dhyan.regain.v4;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Drag behavior adapted from Kyant0/AndroidLiquidGlass LiquidBottomTabs,
 * Apache-2.0 (see bundled license). Reimplemented for Android Views.
 * Persistent native navigation. Only the selection lens moves; text and hit targets stay fixed. */
final class GlassDock extends LinearLayout {
 interface Listener { void select(String page); }
 static final String[] PAGES = {"Today", "Blocking", "Planner", "Activity", "Settings"};

 static int direction(String previous, String next) {
  int a = -1, b = -1;
  for (int i = 0; i < PAGES.length; i++) {
   if (PAGES[i].equals(previous)) a = i;
   if (PAGES[i].equals(next)) b = i;
  }
  return a < 0 || b < 0 ? 0 : Integer.compare(b, a);
 }

 private final Drawable lens;
 private DockBackdrop backdrop;
 private Shader sample;
 private final Listener listener;
 private final int slop;
 private boolean candidate, dragging;
 private float startX, startY, lastDragX, dragVelocity;
 private final TextView[] labels = new TextView[PAGES.length];
 private final NativeUI.Icon[] icons = new NativeUI.Icon[PAGES.length];
 private ValueAnimator animator;
 private int selected = -1, hovered = -1;
 private float position, stretch, stretchPeak = 0.7f;

 private final RectF lensRect = new RectF();
 private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
 private LinearGradient sheenShader;
 private int sheenWidth = -1, sheenHeight = -1;
 private boolean sheenLight, sheenBw;

 GlassDock(Context c, Listener listener) {
  super(c);
  this.listener = listener;
  this.slop = ViewConfiguration.get(c).getScaledTouchSlop();
  setBaselineAligned(false);
  setPadding(dp(5), dp(5), dp(5), dp(5));
  setWillNotDraw(false);
  setBackground(NativeUI.glass(c, AppAppearance.bw(c) ? 0xff0c0c0c : AppAppearance.light(c) ? 0xffe9f2fe : 0xff253b55, 29, LiquidSurface.DOCK));
  setElevation(dp(8));

  lens = NativeUI.glass(c, AppAppearance.bw(c) ? 0xffffffff : AppAppearance.selected(c), 28, LiquidSurface.CAPSULE);
  lens.setCallback(this);
  edgePaint.setStyle(Paint.Style.STROKE);

  float scale = c.getResources().getConfiguration().fontScale;
  String[] compact = {scale >= 1.8f ? "Now" : "Today", "Block", "Plan", "Usage", "More"};
  for (int i = 0; i < PAGES.length; i++) {
   final int index = i;
   final String page = PAGES[i];
   LinearLayout tab = new LinearLayout(c);
   tab.setOrientation(VERTICAL);
   tab.setGravity(17);
   tab.setPadding(dp(2), dp(5), dp(2), dp(4));
   tab.setBackground(NativeUI.flatRipple(c, 0x00ffffff, 23));
   tab.setContentDescription(page);
   tab.setFocusable(true);
   tab.setClickable(true);
   tab.setMinimumHeight(dp(56));
   tab.setAccessibilityDelegate(new View.AccessibilityDelegate() {
    @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
     super.onInitializeAccessibilityNodeInfo(host, info);
     info.setClassName(Button.class.getName());
     info.setSelected(host.isSelected());
    }
   });

   icons[i] = new NativeUI.Icon(c, page, AppAppearance.muted(c));
   tab.addView(icons[i], new LayoutParams(dp(23), dp(23)));

   labels[i] = new TextView(c);
   labels[i].setText(scale >= 1.3f ? compact[i] : page);
   labels[i].setTextSize(scale >= 1.3f ? 10 : 11);
   labels[i].setPadding(0, dp(4), 0, 0);
   labels[i].setGravity(17);
   labels[i].setMaxLines(1);
   labels[i].setEllipsize(android.text.TextUtils.TruncateAt.END);
   labels[i].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
   tab.addView(labels[i], new LayoutParams(-1, -2));

   addView(tab, new LayoutParams(0, -2, 1));
   tab.setOnTouchListener((v, ev) -> {
    if (!NativeUI.motion(v.getContext())) return false;
    int action = ev.getActionMasked();
    if (action == MotionEvent.ACTION_DOWN) {
     icons[index].animate().cancel();
     icons[index].animate().scaleX(0.90f).scaleY(0.90f).setDuration(85).start();
    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
     float target = (dragging && hovered == index) ? 1.08f : 1f;
     icons[index].animate().cancel();
     icons[index].animate().scaleX(target).scaleY(target).setDuration(190).setInterpolator(new OvershootInterpolator(1.8f)).start();
    }
    return false;
   });
   tab.setOnClickListener(v -> {
    if (v.isSelected()) return;
    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    listener.select(page);
   });
  }
 }

 void sample(View page) {
  backdrop = new DockBackdrop(this, page);
  addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> refreshBackdrop());
 }

 void finishMotion() {
  if (animator != null) animator.cancel();
  for (int i = 0; i < icons.length; i++) {
   icons[i].animate().cancel();
   icons[i].setScaleX(1f);
   icons[i].setScaleY(1f);
  }
  hovered = -1;
  position = Math.max(0, selected);
  stretch = 0f;
  invalidate();
 }

 void refreshBackdrop() {
  if (backdrop != null) backdrop.update();
 }

 void setBackdrop(Shader shader) {
  sample = shader;
  if (getBackground() instanceof LiquidSurface) ((LiquidSurface) getBackground()).setBackdrop(shader);
 }

 private int dp(float n) { return NativeUI.dp(getContext(), n); }

 void select(String page) {
  int next = 0;
  for (int i = 0; i < PAGES.length; i++) if (PAGES[i].equals(page)) next = i;
  if (selected == next) return;
  boolean animate = selected >= 0;
  selected = next;
  hovered = -1;
  Context ctx = getContext();
  boolean motion = NativeUI.motion(ctx);
  boolean bw = AppAppearance.bw(ctx);
  int activeColor = bw ? 0xff000000 : AppAppearance.accent(ctx);
  int inactiveColor = bw ? 0xffffffff : AppAppearance.ink(ctx);
  for (int i = 0; i < PAGES.length; i++) {
   boolean active = i == next;
   int color = active ? activeColor : inactiveColor;
   getChildAt(i).setSelected(active);
   labels[i].setTextColor(color);
   labels[i].setTypeface(NativeUI.font(ctx, active));
   icons[i].setColor(color);
   icons[i].animate().cancel();
   if (active && animate && motion) {
    icons[i].setScaleX(0.78f);
    icons[i].setScaleY(0.78f);
    icons[i].animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(new OvershootInterpolator(2.2f)).start();
   } else {
    icons[i].setScaleX(1f);
    icons[i].setScaleY(1f);
   }
  }
  settle(next, animate);
 }

 private void settle(int next, boolean animate) {
  if (animator != null) animator.cancel();
  if (animate && isLaidOut() && NativeUI.motion(getContext())) {
   float dist = Math.abs(next - position);
   stretchPeak = Math.max(0.55f, Math.min(1f, 0.55f + dist * 0.2f + dragVelocity * 0.25f));
   long duration = Math.round(215 + Math.min(3f, dist) * 28f);
   animator = ValueAnimator.ofFloat(position, next);
   animator.setDuration(duration);
   animator.setInterpolator(t -> t <= 0f ? 0f : (t >= 1f ? 1f : (float) (1.0 - Math.exp(-6.8 * t) * Math.cos(8.5 * t))));
   animator.addUpdateListener(a -> {
    position = (float) a.getAnimatedValue();
    stretch = (float) Math.sin(Math.PI * Math.min(1f, a.getAnimatedFraction())) * stretchPeak;
    invalidate();
   });
   animator.start();
  } else {
   position = next;
   stretch = 0f;
   invalidate();
  }
  dragVelocity = 0f;
 }

 private void updateHoveredTab(int nextHovered) {
  if (nextHovered == hovered) return;
  int previous = hovered;
  hovered = nextHovered;
  boolean motion = NativeUI.motion(getContext());
  if (previous >= 0 && previous < icons.length) {
   icons[previous].animate().cancel();
   if (motion) icons[previous].animate().scaleX(1f).scaleY(1f).setDuration(140).start();
   else { icons[previous].setScaleX(1f); icons[previous].setScaleY(1f); }
  }
  if (hovered >= 0 && hovered < icons.length) {
   icons[hovered].animate().cancel();
   if (motion) icons[hovered].animate().scaleX(1.08f).scaleY(1.08f).setDuration(130).setInterpolator(new OvershootInterpolator(1.6f)).start();
   if (previous >= 0 && Build.VERSION.SDK_INT >= 21) {
    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
   }
  }
 }

 @Override public boolean onInterceptTouchEvent(MotionEvent e) {
  switch (e.getActionMasked()) {
   case MotionEvent.ACTION_DOWN:
    candidate = false;
    dragging = false;
    startX = e.getX();
    startY = e.getY();
    lastDragX = startX;
    dragVelocity = 0f;
    if (selected >= 0 && selected < getChildCount()) {
     View tab = getChildAt(selected);
     candidate = startX >= tab.getLeft() && startX < tab.getRight();
    }
    break;
   case MotionEvent.ACTION_MOVE:
    if (candidate) {
     float dx = Math.abs(e.getX() - startX), dy = Math.abs(e.getY() - startY);
     if (dy > slop && dy > dx) candidate = false;
     else if (dx > slop && dx > dy) {
      if (animator != null) animator.cancel();
      dragging = true;
      if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
      dragTo(e.getX());
      return true;
     }
    }
    break;
   case MotionEvent.ACTION_CANCEL:
   case MotionEvent.ACTION_UP:
   case MotionEvent.ACTION_POINTER_DOWN:
    candidate = false;
    break;
  }
  return super.onInterceptTouchEvent(e);
 }

 private void dragTo(float x) {
  if (getChildCount() < PAGES.length) return;
  View first = getChildAt(0), last = getChildAt(PAGES.length - 1);
  float left = (first.getLeft() + first.getRight()) * 0.5f;
  float end = (last.getLeft() + last.getRight()) * 0.5f;
  if (left == end) return;

  float stepWidth = Math.max(1f, (end - left) / (PAGES.length - 1));
  float instant = Math.min(1f, Math.abs(x - lastDragX) / (stepWidth * 0.28f));
  dragVelocity = dragVelocity * 0.65f + instant * 0.35f;
  lastDragX = x;

  position = Math.max(0f, Math.min(PAGES.length - 1, (PAGES.length - 1) * (x - left) / (end - left)));
  stretch = NativeUI.motion(getContext()) ? Math.min(0.95f, 0.38f + dragVelocity * 0.55f) : 0f;
  updateHoveredTab(Math.round(position));
  invalidate();
 }

 @Override public boolean onTouchEvent(MotionEvent e) {
  if (!dragging) return super.onTouchEvent(e);
  switch (e.getActionMasked()) {
   case MotionEvent.ACTION_MOVE:
    dragTo(e.getX());
    break;
   case MotionEvent.ACTION_UP:
    dragTo(e.getX());
    int next = Math.round(position);
    dragging = false;
    candidate = false;
    updateHoveredTab(-1);
    if (next != selected) {
     performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
     listener.select(PAGES[next]);
    } else {
     settle(selected, true);
    }
    break;
   case MotionEvent.ACTION_CANCEL:
   case MotionEvent.ACTION_POINTER_DOWN:
    dragging = false;
    candidate = false;
    updateHoveredTab(-1);
    settle(selected, true);
    break;
  }
  return true;
 }

 @Override protected void onDraw(Canvas canvas) {
  super.onDraw(canvas);
  if (selected < 0 || getChildCount() < PAGES.length) return;
  float at = Math.max(0f, Math.min(PAGES.length - 1, position));
  int left = (int) at, right = Math.min(PAGES.length - 1, left + 1);
  View a = getChildAt(left), b = getChildAt(right);
  float f = at - left;
  int x = Math.round(a.getLeft() + (b.getLeft() - a.getLeft()) * f);
  int w = Math.round(a.getWidth() + (b.getWidth() - a.getWidth()) * f);
  int spread = Math.round(w * 0.08f * stretch);
  int inset = Math.round(dp(2.2f) * stretch);
  int l = Math.max(getPaddingLeft(), x - spread);
  int t = getPaddingTop() + inset;
  int r = Math.min(getWidth() - getPaddingRight(), x + w + spread);
  int bm = getHeight() - getPaddingBottom() - inset;
  if (r <= l || bm <= t) return;

  lens.setBounds(l, t, r, bm);
  if (lens instanceof LiquidSurface) ((LiquidSurface) lens).sampleBackdrop(sample, l, t);
  lens.draw(canvas);

  Context ctx = getContext();
  if (!AppAppearance.reduceTransparency(ctx)) {
   boolean light = AppAppearance.light(ctx), bw = AppAppearance.bw(ctx);
   int lw = r - l, lh = bm - t;
   if (sheenShader == null || lw != sheenWidth || lh != sheenHeight || light != sheenLight || bw != sheenBw) {
    sheenWidth = lw;
    sheenHeight = lh;
    sheenLight = light;
    sheenBw = bw;
    int topSheen = bw ? 0x24ffffff : (light ? 0x62ffffff : 0x2effffff);
    int midSheen = bw ? 0x06ffffff : (light ? 0x16ffffff : 0x0affffff);
    sheenShader = new LinearGradient(0f, 0f, lw * 0.25f, lh, new int[]{topSheen, midSheen, 0x00ffffff}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
   }
   float blurBoost = 0.6f + (AppAppearance.blur(ctx) / 100f) * 0.4f;
   float corner = lh * 0.5f;
   lensRect.set(l, t, r, bm);
   int save = canvas.save();
   canvas.translate(l, t);
   sheenPaint.setShader(sheenShader);
   sheenPaint.setAlpha(Math.min(255, Math.round(255f * blurBoost * (1f + stretch * 0.2f))));
   canvas.drawRoundRect(0f, 0f, lw, lh, corner, corner, sheenPaint);
   sheenPaint.setShader(null);
   canvas.restoreToCount(save);

   edgePaint.setStrokeWidth(Math.max(1f, dp(1) * 0.9f));
   edgePaint.setColor(bw ? (0x55ffffff) : (light ? 0x99ffffff : 0x45bfe0ff));
   edgePaint.setAlpha(Math.min(255, Math.round(ColorAlpha(edgePaint.getColor()) * (0.75f + stretch * 0.45f))));
   float halfStroke = edgePaint.getStrokeWidth() * 0.5f;
   lensRect.inset(halfStroke, halfStroke);
   canvas.drawRoundRect(lensRect, Math.max(0f, corner - halfStroke), Math.max(0f, corner - halfStroke), edgePaint);
  }
 }

 private static int ColorAlpha(int argb) {
  return (argb >>> 24) & 0xff;
 }

 @Override protected boolean verifyDrawable(Drawable d) {
  return d == lens || super.verifyDrawable(d);
 }

 @Override protected void onDetachedFromWindow() {
  if (animator != null) animator.cancel();
  for (int i = 0; i < icons.length; i++) {
   icons[i].animate().cancel();
   icons[i].setScaleX(1f);
   icons[i].setScaleY(1f);
  }
  hovered = -1;
  position = Math.max(0, selected);
  stretch = 0f;
  if (backdrop != null) backdrop.stop();
  super.onDetachedFromWindow();
 }
}
