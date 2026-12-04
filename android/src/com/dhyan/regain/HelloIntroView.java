package com.dhyan.regain.v4;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.*;

/** Native Apple "hello" + "नमस्ते" writing -> "Made by Dhyan" writing -> Quick Tutorial (with Skip) -> Home. */
final class HelloIntroView extends FrameLayout {
 private static final String[] EN_PATHS = {
  "M-109.06,95.93 C1.95,157.64 103.11,237.00 217.88,372.08 C296,464.28 338,569.57 340,642.19 C341,696.19 314.67,737.16 266,737.16 C212,737.16 178,696.19 157,602.16 C134,498.82 117,380.24 74,0",
  "M78.21,37.16 C100.23,230.68 184,372 291,372 C355,372 395.67,321 384.13,248 C377.62,205 370.09,161 361.31,110 C351.07,46 380.33,-4 468.96,-4 C598.22,-4 739.24,67.83 811.41,179.09 C836,217 846,251 847,284 C848,344 814,389 754,389 C678,389 620,303 620,193 C620,75 684,-8 819.92,-8 C1004.72,-8 1209.42,213.85 1303.48,461.42 C1330.04,531.33 1340,596.23 1340,641.59 C1340,695.38 1323,736.67 1275,736.67 C1228,736.67 1197,700.18 1169,642.55 C1136.19,575.72 1111.93,479.33 1102,370.36 C1077,96.94 1133,-4 1266.15,-4 C1427.61,-4 1607.12,220.93 1698.77,462.19 C1725.04,531.33 1735,596.23 1735,641.59 C1735,695.38 1718,736.67 1670,736.67 C1623,736.67 1592,700.18 1564,642.55 C1531.19,575.72 1506.93,479.33 1497,370.36 C1472,96.94 1528,-4 1646.91,-4 C1765.62,-4 1830.11,99.48 1868.78,209.37 C1907,318 1954,385 2052,385 C2133,385 2197,325 2197,212 C2197,87 2115.90,-7 2013.42,-8 C1923.23,-9 1864,64 1870,174 C1877,296 1951,385 2048,385 C2104,385 2151.04,360.11 2188,333 C2288.21,259.89 2365.43,305.07 2395,377.36"
 };
 private static final String[] HI_PATHS = {
  "M148,413 C191.96,399.01 221,363.48 221,310 C221,252 180,207 125,207 C74,207 37,243 37,296 C37,371.63 103.00,420 205,417 C308.00,414 395.19,357.95 462.27,271.68",
  "M515.21,640.37 C478.76,397.39 449.92,172.49 427.38,-50.39",
  "M849.92,651.11 C852.18,542.06 850.94,462.62 843.11,372.44 C831.58,239.49 783.67,158.65 706.36,158.65 C659.45,158.65 625.39,190.01 625.39,238.11 C625.39,303.31 686.08,355.46 797.92,351.04 C903.54,346.87 1011.50,312.81 1086.00,243.65",
  "M1143.83,654.78 C1106.62,412.36 1076.06,180.14 1054.73,-42.39",
  "M1484.21,654.73 C1568.30,606.24 1621.82,499.24 1621.82,396.57 C1621.82,271.39 1538.67,189 1421.82,189 C1308.09,189 1231.10,267.78 1256.82,331 C1278.33,383.87 1352.94,385.56 1412.82,337 C1487.13,276.75 1516.83,143.95 1528.82,-35",
  "M1603.19,301.99 C1662.07,278.73 1747.02,274.72 1824.64,292.90",
  "M2221.82,662.33 C2180.82,414.55 2146.82,183.26 2120.82,-42",
  "M2140.86,120.99 C2161.39,278.67 2107.81,403 1977.82,403 C1880.82,403 1805.82,312 1805.82,199 C1805.82,117 1835.82,27 1891.82,-36",
  "M2077.87,834.42 C1934.24,844.17 1890.86,886.97 1890.86,930.74 C1890.86,965.80 1922.52,989.12 1966.02,987.42 C2065.90,983.78 2165.32,875.12 2216.17,733.63",
  "M7.19,660.13 C101.76,659.36 215,658 361.54,658 C509.87,658 816.10,657.80 999.29,658.02 C1166.41,658.21 1575.82,658.75 1801.91,658.75 C2017.11,658.74 2205.16,661.08 2382.82,665.76"
 };
 private static final String[] UNDERLINE_PATH = {
  "M20,30 C160,10 340,12 520,32"
 };
 private static final String[][] TUTORIAL = {
  {"FOCUS TIMER & BATTERY SAVER", "Stay in flow with 0% drain", "Run Countdown, Pomodoro, or Stopwatch. With Super Battery Saver ON, timers sync to the cloud and compute exact elapsed time when you reopen."},
  {"ON-DEVICE APP BLOCKING", "Block distractions privately", "Block chosen apps, YouTube Shorts, and Reels. We don’t keep your data — your data stays in your mobile with no screen content uploaded."},
  {"PDF TIMETABLE & JEE SYLLABUS", "FR05 schedule & 10+ topics", "Import your weekly coaching PDF matched strictly to your batch row, track 10+ topics per chapter, and turn backlogs into To-Dos."},
  {"GLOBAL RANK & QR SYNC", "Connect phones & track rank", "Sign in with Gmail or scan QR to pair two Android phones or PC, and check the Global Community Leaderboard."}
 };

 private boolean finished = false;
 private int tutIndex = 0;
 private final Runnable onDone;
 private ValueAnimator animEn, animHi, animUnder;

 HelloIntroView(Context c, Runnable onDone) {
  super(c);
  this.onDone = onDone;
  setBackground(new NativeUI.Scene(AppAppearance.light(c), AppAppearance.reduceTransparency(c), AppAppearance.bw(c)));
  setClickable(true);
  setFocusable(true);

  int ink = NativeUI.INK, muted = NativeUI.MUTED, accent = NativeUI.VIOLET;

  // Stage 1: Apple "hello" + "नमस्ते" stroke writing
  LinearLayout stage1 = new LinearLayout(c);
  stage1.setOrientation(LinearLayout.VERTICAL);
  stage1.setGravity(Gravity.CENTER);
  stage1.setPadding(dp(24), dp(24), dp(24), dp(24));

  StrokeView enView = new StrokeView(c, EN_PATHS, -140f, -60f, 2600f, 840f, 728f, ink, 56f);
  StrokeView hiView = new StrokeView(c, HI_PATHS, -40f, -90f, 2480f, 1120f, 938f, ink, 56f);
  hiView.setAlpha(0f);

  LinearLayout.LayoutParams enLp = new LinearLayout.LayoutParams(dp(290), dp(110));
  enLp.bottomMargin = dp(22);
  LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(220), dp(105));
  stage1.addView(enView, enLp);
  stage1.addView(hiView, hiLp);
  addView(stage1, new LayoutParams(-1, -1));

  // Stage 2: "Made by Dhyan" handwritten reveal + underline stroke
  LinearLayout stage2 = new LinearLayout(c);
  stage2.setOrientation(LinearLayout.VERTICAL);
  stage2.setGravity(Gravity.CENTER);
  stage2.setAlpha(0f);
  stage2.setScaleX(0.92f);
  stage2.setScaleY(0.92f);

  TextView brand = new TextView(c);
  brand.setText("REAURA");
  brand.setTextSize(12);
  brand.setLetterSpacing(0.32f);
  brand.setTextColor(muted);
  brand.setGravity(Gravity.CENTER);

  TextView made = new TextView(c);
  made.setText("");
  made.setTextSize(32);
  made.setTypeface(NativeUI.font(c, true), Typeface.ITALIC);
  made.setTextColor(ink);
  made.setGravity(Gravity.CENTER);
  made.setPadding(0, dp(12), 0, dp(4));

  StrokeView underline = new StrokeView(c, UNDERLINE_PATH, 0f, 0f, 540f, 45f, 45f, accent, 10f);
  TextView tag = new TextView(c);
  tag.setText("Your next good hour");
  tag.setTextSize(14);
  tag.setTextColor(muted);
  tag.setGravity(Gravity.CENTER);
  tag.setPadding(0, dp(8), 0, 0);

  stage2.addView(brand);
  stage2.addView(made);
  stage2.addView(underline, new LinearLayout.LayoutParams(dp(210), dp(18)));
  stage2.addView(tag);
  addView(stage2, new LayoutParams(-1, -1));

  // Stage 3: Small App Tutorial card with Next / Back / Skip Tutorial
  FrameLayout stage3Wrap = new FrameLayout(c);
  stage3Wrap.setAlpha(0f);
  stage3Wrap.setVisibility(GONE);
  stage3Wrap.setPadding(dp(22), dp(22), dp(22), dp(22));

  LinearLayout tutCard = new LinearLayout(c);
  tutCard.setOrientation(LinearLayout.VERTICAL);
  tutCard.setPadding(dp(22), dp(22), dp(22), dp(22));
  tutCard.setBackground(NativeUI.surface(c, 0xffffffff, 24));

  TextView tutEye = new TextView(c);
  tutEye.setTextSize(11);
  tutEye.setLetterSpacing(0.14f);
  tutEye.setTextColor(accent);
  tutEye.setTypeface(NativeUI.font(c, true));

  TextView tutTitle = new TextView(c);
  tutTitle.setTextSize(22);
  tutTitle.setTextColor(ink);
  tutTitle.setTypeface(NativeUI.font(c, true));
  tutTitle.setPadding(0, dp(6), 0, dp(10));

  TextView tutBody = new TextView(c);
  tutBody.setTextSize(15);
  tutBody.setTextColor(muted);
  tutBody.setLineSpacing(dp(4), 1f);
  tutBody.setPadding(0, 0, 0, dp(20));

  LinearLayout btnRow = new LinearLayout(c);
  btnRow.setGravity(Gravity.CENTER_VERTICAL);
  Button btnBack = new Button(c);
  btnBack.setText("Back");
  btnBack.setAllCaps(false);
  btnBack.setTextColor(ink);
  btnBack.setBackground(NativeUI.liquidButton(c, false));
  btnBack.setStateListAnimator(null);

  Button btnNext = new Button(c);
  btnNext.setText("Next");
  btnNext.setAllCaps(false);
  btnNext.setTextColor(NativeUI.buttonInk(c, AppAppearance.bw(c) ? 0xff000000 : AppAppearance.light(c) ? 0xffffffff : 0xff10243c));
  btnNext.setBackground(NativeUI.liquidButton(c, true));
  btnNext.setStateListAnimator(null);

  LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(48), 1f);
  b1.rightMargin = dp(8);
  LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, dp(48), 1.4f);
  btnRow.addView(btnBack, b1);
  btnRow.addView(btnNext, b2);

  Button btnCardSkip = new Button(c);
  btnCardSkip.setText("Skip tutorial");
  btnCardSkip.setAllCaps(false);
  btnCardSkip.setTextColor(muted);
  btnCardSkip.setBackground(NativeUI.flatRipple(c, 0x00ffffff, 12));
  btnCardSkip.setStateListAnimator(null);
  btnCardSkip.setOnClickListener(v -> finishNow());

  tutCard.addView(tutEye);
  tutCard.addView(tutTitle);
  tutCard.addView(tutBody);
  tutCard.addView(btnRow);
  tutCard.addView(btnCardSkip);
  stage3Wrap.addView(tutCard, new LayoutParams(-1, -2, Gravity.CENTER));
  addView(stage3Wrap, new LayoutParams(-1, -1));

  // Top-right Skip button visible during the whole intro
  Button skipTop = new Button(c);
  skipTop.setText("Skip");
  skipTop.setAllCaps(false);
  skipTop.setTextSize(13);
  skipTop.setTextColor(ink);
  skipTop.setBackground(NativeUI.flatRipple(c, 0x22ffffff, 20));
  skipTop.setStateListAnimator(null);
  LayoutParams skipLp = new LayoutParams(-2, dp(38), Gravity.TOP | Gravity.END);
  skipLp.topMargin = dp(42);
  skipLp.rightMargin = dp(18);
  addView(skipTop, skipLp);
  skipTop.setOnClickListener(v -> finishNow());

  Runnable updateTut = () -> {
   String[] s = TUTORIAL[tutIndex];
   tutEye.setText((tutIndex + 1) + " / " + TUTORIAL.length + " · " + s[0]);
   tutTitle.setText(s[1]);
   tutBody.setText(s[2]);
   btnBack.setVisibility(tutIndex == 0 ? INVISIBLE : VISIBLE);
   btnNext.setText(tutIndex == TUTORIAL.length - 1 ? "Start Using ReAura" : "Next");
  };
  updateTut.run();
  btnBack.setOnClickListener(v -> { if (tutIndex > 0) { tutIndex--; updateTut.run(); } });
  btnNext.setOnClickListener(v -> { if (tutIndex + 1 < TUTORIAL.length) { tutIndex++; updateTut.run(); } else finishNow(); });

  // 1) Animate writing "hello" then "नमस्ते"
  animEn = ValueAnimator.ofFloat(0f, 1f);
  animEn.setDuration(1850);
  animEn.setInterpolator(new DecelerateInterpolator(1.1f));
  animEn.addUpdateListener(a -> enView.setProgress((float) a.getAnimatedValue()));
  animEn.start();

  animHi = ValueAnimator.ofFloat(0f, 1f);
  animHi.setStartDelay(1650);
  animHi.setDuration(1650);
  animHi.setInterpolator(new DecelerateInterpolator(1.1f));
  animHi.addListener(new AnimatorListenerAdapter() {
   @Override public void onAnimationStart(Animator animation) {
    hiView.animate().alpha(1f).setDuration(250).start();
   }
  });
  animHi.addUpdateListener(a -> hiView.setProgress((float) a.getAnimatedValue()));
  animHi.start();

  // 2) Smooth transition to writing "Made by Dhyan" + underline stroke
  postDelayed(() -> {
   if (finished) return;
   stage1.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).translationY(-dp(12)).setDuration(520).start();
   stage2.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).setInterpolator(new DecelerateInterpolator()).start();
   final String phrase = "Made by Dhyan";
   for (int i = 0; i <= phrase.length(); i++) {
    final int len = i;
    postDelayed(() -> { if (!finished) made.setText(phrase.substring(0, len)); }, i * 85L);
   }
   animUnder = ValueAnimator.ofFloat(0f, 1f);
   animUnder.setStartDelay(450);
   animUnder.setDuration(750);
   animUnder.addUpdateListener(a -> underline.setProgress((float) a.getAnimatedValue()));
   animUnder.start();
  }, 3550);

  // 3) Smooth transition to Mini Tutorial (user advances or taps Skip)
  postDelayed(() -> {
   if (finished) return;
   stage2.animate().alpha(0f).scaleX(0.95f).scaleY(0.95f).translationY(-dp(10)).setDuration(480).start();
   stage3Wrap.setVisibility(VISIBLE);
   stage3Wrap.setTranslationY(dp(18));
   stage3Wrap.animate().alpha(1f).translationY(0f).setDuration(550).setInterpolator(new DecelerateInterpolator()).start();
  }, 5650);
 }

 void finishNow() {
  if (finished) return;
  finished = true;
  if (animEn != null) animEn.cancel();
  if (animHi != null) animHi.cancel();
  if (animUnder != null) animUnder.cancel();
  animate().alpha(0f).scaleX(1.04f).scaleY(1.04f).setDuration(500).withEndAction(() -> {
   ViewGroup p = (ViewGroup) getParent();
   if (p != null) p.removeView(this);
   if (onDone != null) onDone.run();
  }).start();
 }

 private int dp(float n) { return NativeUI.dp(getContext(), n); }

 /** Draws an array of SVG M/C Bezier paths progressively via PathMeasure. */
 private static final class StrokeView extends View {
  private final List<Path> paths = new ArrayList<>();
  private final List<Float> lengths = new ArrayList<>();
  private float totalLen = 1f, progress = 0f;
  private final float vbX, vbY, vbW, vbH, flipH, rawStroke;
  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path drawPath = new Path();
  private final PathMeasure pm = new PathMeasure();

  StrokeView(Context c, String[] svgPaths, float vbX, float vbY, float vbW, float vbH, float flipH, int color, float rawStroke) {
   super(c);
   this.vbX = vbX; this.vbY = vbY; this.vbW = vbW; this.vbH = vbH; this.flipH = flipH; this.rawStroke = rawStroke;
   paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(Paint.Cap.ROUND);
   paint.setStrokeJoin(Paint.Join.ROUND);
   paint.setColor(color);
   float sum = 0f;
   for (String d : svgPaths) {
    Path p = parseCubic(d);
    paths.add(p);
    PathMeasure m = new PathMeasure(p, false);
    float len = m.getLength();
    lengths.add(len);
    sum += len;
   }
   totalLen = Math.max(1f, sum);
  }

  void setProgress(float p) { progress = Math.max(0f, Math.min(1f, p)); invalidate(); }

  @Override protected void onDraw(Canvas canvas) {
   super.onDraw(canvas);
   int w = getWidth(), h = getHeight();
   if (w <= 0 || h <= 0) return;
   float scale = Math.min(w / vbW, h / vbH);
   float dx = (w - vbW * scale) * 0.5f - vbX * scale;
   float dy = (h - vbH * scale) * 0.5f - vbY * scale;

   canvas.save();
   canvas.translate(dx, dy);
   canvas.scale(scale, -scale);
   canvas.translate(0f, -flipH);
   paint.setStrokeWidth(rawStroke);

   float target = progress * totalLen, acc = 0f;
   for (int i = 0; i < paths.size(); i++) {
    float len = lengths.get(i);
    if (target <= acc) break;
    if (target >= acc + len) {
     canvas.drawPath(paths.get(i), paint);
    } else {
     drawPath.reset();
     pm.setPath(paths.get(i), false);
     pm.getSegment(0f, target - acc, drawPath, true);
     canvas.drawPath(drawPath, paint);
    }
    acc += len;
   }
   canvas.restore();
  }

  private static Path parseCubic(String d) {
   Path p = new Path();
   String clean = d.replace('M', ' ').replace('Q', ' ').replace('C', ' ');
   String[] nums = clean.trim().split("[\\s,]+");
   if (nums.length >= 2) {
    p.moveTo(Float.parseFloat(nums[0]), Float.parseFloat(nums[1]));
    if (d.contains("Q") && nums.length >= 6) {
     p.quadTo(Float.parseFloat(nums[2]), Float.parseFloat(nums[3]), Float.parseFloat(nums[4]), Float.parseFloat(nums[5]));
    } else {
     for (int i = 2; i + 5 < nums.length; i += 6) {
      p.cubicTo(
       Float.parseFloat(nums[i]), Float.parseFloat(nums[i + 1]),
       Float.parseFloat(nums[i + 2]), Float.parseFloat(nums[i + 3]),
       Float.parseFloat(nums[i + 4]), Float.parseFloat(nums[i + 5])
      );
     }
    }
   }
   return p;
  }
 }
}
