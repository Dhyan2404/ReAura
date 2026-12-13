package com.dhyan.regain.v4;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.view.animation.PathInterpolator;
import android.widget.*;
import java.util.*;

/** Translucent Liquid Glass "hello" + "नमस्ते" -> Optical "Made by Dhyan" -> Interactive Tutorial -> Home. */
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
 interface StepDriver {
  View showStep(int index);
 }

 private static final String[][] COACH_STEPS = {
  {"1 / 5 · FOCUS & TIME", "Track live focus sessions in 12h or 24h mode with Timer, Stopwatch, or Pomodoro. Super Battery Saver keeps background drain at 0%."},
  {"2 / 5 · ON-DEVICE BLOCKING", "Block distracting apps, YouTube Shorts, and Instagram Reels. All blocking checks stay privately on your phone."},
  {"3 / 5 · JEE SYLLABUS & FR05", "Follow your FR05 batch timetable and check off 10+ topics per JEE chapter — backlogs sync straight to To-Dos."},
  {"4 / 5 · SPOTLIGHT LEADERBOARD", "See ONLY the #1 Most Time Focused champion and the Most Distracted person across synced students."},
  {"5 / 5 · SYSTEM THEME & REPLAY", "Switch System, Dark, Light, or Black & White contrast paired with Liquid Glass frost — and replay this tour anytime here."}
 };

 private boolean finished = false;
 private boolean handoffStarted = false;
 private int tutIndex = 0;
 private final Runnable onDone;
 private ValueAnimator animEn, animHi, blurAnim;
 private AnimatorSet bgDrift, glowAnim;

 HelloIntroView(Context c, StepDriver driver, Runnable onDone) {
  super(c);
  this.onDone = onDone;
  setBackgroundColor(Color.TRANSPARENT);
  setClickable(true);
  setFocusable(true);

  PathInterpolator springEase = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
  PathInterpolator fluidEase = new PathInterpolator(0.4f, 0f, 0.2f, 1f);
  PathInterpolator overshootSpring = new PathInterpolator(0.18f, 1.12f, 0.32f, 1f);
  int ink = 0xfff5f8ff;

  // 1) Black Titanium splash layer (fades completely to reveal REAL app for in-app Coachmark)
  FrameLayout splashLayer = new FrameLayout(c);
  splashLayer.setBackgroundColor(0xff050507);

  ImageView bgImg = new ImageView(c);
  bgImg.setImageResource(R.drawable.intro_bg);
  bgImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
  bgImg.setScaleX(1.06f);
  bgImg.setScaleY(1.06f);
  splashLayer.addView(bgImg, new LayoutParams(-1, -1));

  bgDrift = new AnimatorSet();
  ObjectAnimator sx = ObjectAnimator.ofFloat(bgImg, View.SCALE_X, 1.04f, 1.11f);
  ObjectAnimator sy = ObjectAnimator.ofFloat(bgImg, View.SCALE_Y, 1.04f, 1.11f);
  for (ObjectAnimator a : new ObjectAnimator[]{sx, sy}) {
   a.setDuration(14000L);
   a.setRepeatCount(ValueAnimator.INFINITE);
   a.setRepeatMode(ValueAnimator.REVERSE);
   a.setInterpolator(fluidEase);
  }
  bgDrift.playTogether(sx, sy);
  bgDrift.start();

  View splashScrim = new View(c);
  splashScrim.setBackground(new GradientDrawable(
   GradientDrawable.Orientation.TOP_BOTTOM,
   new int[]{0x18000000, 0x10000000, 0x52000000}
  ));
  splashLayer.addView(splashScrim, new LayoutParams(-1, -1));

  // Subtle ambient radial glow behind typography
  View radialGlow = new View(c);
  GradientDrawable glowGrad = new GradientDrawable();
  glowGrad.setGradientType(GradientDrawable.RADIAL_GRADIENT);
  glowGrad.setGradientRadius(dp(240));
  glowGrad.setColors(new int[]{0x34a8c8ff, 0x147096e8, 0x00000000});
  radialGlow.setBackground(glowGrad);
  radialGlow.setAlpha(0.55f);
  splashLayer.addView(radialGlow, new LayoutParams(-1, -1));

  glowAnim = new AnimatorSet();
  ObjectAnimator ga = ObjectAnimator.ofFloat(radialGlow, View.ALPHA, 0.48f, 0.78f);
  ObjectAnimator gsX = ObjectAnimator.ofFloat(radialGlow, View.SCALE_X, 0.94f, 1.06f);
  ObjectAnimator gsY = ObjectAnimator.ofFloat(radialGlow, View.SCALE_Y, 0.94f, 1.06f);
  for (ObjectAnimator a : new ObjectAnimator[]{ga, gsX, gsY}) {
   a.setDuration(4200L);
   a.setRepeatCount(ValueAnimator.INFINITE);
   a.setRepeatMode(ValueAnimator.REVERSE);
   a.setInterpolator(fluidEase);
  }
  glowAnim.playTogether(ga, gsX, gsY);
  glowAnim.start();

  LinearLayout stage1 = new LinearLayout(c);
  stage1.setOrientation(LinearLayout.VERTICAL);
  stage1.setGravity(Gravity.CENTER);
  stage1.setPadding(dp(24), dp(24), dp(24), dp(24));

  StrokeView enView = new StrokeView(c, EN_PATHS, -140f, -60f, 2600f, 840f, 728f, 0x2cffffff, 58f);
  StrokeView hiView = new StrokeView(c, HI_PATHS, -40f, -90f, 2480f, 1120f, 938f, 0x2cffffff, 56f);
  hiView.setAlpha(0f);
  hiView.setScaleX(0.96f);
  hiView.setScaleY(0.96f);

  LinearLayout.LayoutParams enLp = new LinearLayout.LayoutParams(dp(290), dp(108));
  enLp.bottomMargin = dp(18);
  LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(222), dp(102));
  stage1.addView(enView, enLp);
  stage1.addView(hiView, hiLp);
  splashLayer.addView(stage1, new LayoutParams(-1, -1));

  // Image A bottom 3 minimal progress dots
  LinearLayout stage1Dots = new LinearLayout(c);
  stage1Dots.setGravity(Gravity.CENTER);
  final GradientDrawable[] s1DotBgs = new GradientDrawable[3];
  for (int i = 0; i < 3; i++) {
   View d = new View(c);
   GradientDrawable gd = new GradientDrawable();
   gd.setCornerRadius(dp(4));
   gd.setColor(i == 0 ? 0xf2ffffff : 0x55ffffff);
   s1DotBgs[i] = gd;
   d.setBackground(gd);
   LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(6), dp(6));
   if (i > 0) dlp.leftMargin = dp(7);
   stage1Dots.addView(d, dlp);
  }
  LayoutParams s1DotsLp = new LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
  s1DotsLp.bottomMargin = dp(34);
  splashLayer.addView(stage1Dots, s1DotsLp);

  // Stage 2 (Image B): Floating editorial Serif "REAURA / Made by Dhyan / Your next good hour" + Get Started ↗ pill
  FrameLayout stage2 = new FrameLayout(c);
  stage2.setAlpha(0f);
  stage2.setScaleX(1.05f);
  stage2.setScaleY(1.05f);
  stage2.setVisibility(GONE);

  LinearLayout centerHero = new LinearLayout(c);
  centerHero.setOrientation(LinearLayout.VERTICAL);
  centerHero.setGravity(Gravity.CENTER);
  centerHero.setPadding(dp(28), dp(24), dp(28), dp(24));

  TextView brand = new TextView(c);
  brand.setText("REAURA");
  brand.setTextSize(11.5f);
  brand.setLetterSpacing(0.36f);
  brand.setTextColor(0xffd7c6ab);
  brand.setTypeface(NativeUI.font(c, true));
  brand.setGravity(Gravity.CENTER);

  TextView made = new TextView(c);
  made.setText("Made by\nDhyan");
  made.setTextSize(42);
  made.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
  made.setLineSpacing(0f, 0.96f);
  made.setLetterSpacing(-0.02f);
  made.setTextColor(0xf2ffffff);
  made.setShadowLayer(dp(12), 0f, dp(4), 0x8a000000);
  made.setGravity(Gravity.CENTER);
  made.setPadding(0, dp(12), 0, dp(12));
  made.post(() -> {
   int h = Math.max(dp(90), made.getHeight());
   made.getPaint().setShader(new LinearGradient(
    0, 0, 0, h,
    new int[]{0xffffffff, 0xffaab0bc, 0xfff0f2f7},
    new float[]{0f, 0.54f, 1f},
    Shader.TileMode.CLAMP
   ));
   made.invalidate();
  });

  TextView tag = new TextView(c);
  tag.setText("Your next good hour");
  tag.setTextSize(16);
  tag.setTypeface(Typeface.create(Typeface.SERIF, Typeface.ITALIC));
  tag.setTextColor(0xded6dae4);
  tag.setGravity(Gravity.CENTER);

  centerHero.addView(brand);
  centerHero.addView(made);
  centerHero.addView(tag);
  stage2.addView(centerHero, new LayoutParams(-1, -2, Gravity.CENTER));

  // Image B Bottom full-width frosted "Get Started ↗" pill
  FrameLayout ctaBtn = new FrameLayout(c);
  GradientDrawable ctaBg = new GradientDrawable();
  ctaBg.setColor(0x88181a20);
  ctaBg.setCornerRadius(dp(28));
  ctaBg.setStroke(dp(1), 0x42ffffff);
  ctaBtn.setBackground(ctaBg);
  ctaBtn.setElevation(dp(8));

  TextView ctaLabel = new TextView(c);
  ctaLabel.setText("Get Started");
  ctaLabel.setTextSize(15.5f);
  ctaLabel.setTypeface(NativeUI.font(c, true));
  ctaLabel.setTextColor(0xffffffff);
  ctaBtn.addView(ctaLabel, new LayoutParams(-2, -2, Gravity.CENTER));

  TextView ctaArrow = new TextView(c);
  ctaArrow.setText("↗");
  ctaArrow.setTextSize(16.5f);
  ctaArrow.setTextColor(0xddf0f3f8);
  LayoutParams arrLp = new LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL);
  arrLp.rightMargin = dp(22);
  ctaBtn.addView(ctaArrow, arrLp);

  LayoutParams ctaLp = new LayoutParams(-1, dp(54), Gravity.BOTTOM);
  ctaLp.leftMargin = dp(24);
  ctaLp.rightMargin = dp(24);
  ctaLp.bottomMargin = dp(34);
  stage2.addView(ctaBtn, ctaLp);

  splashLayer.addView(stage2, new LayoutParams(-1, -1));

  Button skipSplash = new Button(c);
  skipSplash.setText("Skip tutorial");
  skipSplash.setAllCaps(false);
  skipSplash.setTextSize(12.5f);
  skipSplash.setTextColor(ink);
  skipSplash.setPadding(dp(14), 0, dp(14), 0);
  GradientDrawable skBg = new GradientDrawable();
  skBg.setColor(0x1effffff);
  skBg.setCornerRadius(dp(20));
  skBg.setStroke(dp(1), 0x38ffffff);
  skipSplash.setBackground(skBg);
  skipSplash.setStateListAnimator(null);
  LayoutParams skipLp = new LayoutParams(-2, dp(36), Gravity.TOP | Gravity.END);
  skipLp.topMargin = dp(42);
  skipLp.rightMargin = dp(18);
  splashLayer.addView(skipSplash, skipLp);
  skipSplash.setOnClickListener(v -> finishNow());

  addView(splashLayer, new LayoutParams(-1, -1));

  // 2) Real In-App Coachmark Overlay (hidden until Stage 2 finishes)
  FrameLayout coachLayer = new FrameLayout(c);
  coachLayer.setAlpha(0f);
  coachLayer.setVisibility(GONE);

  SpotlightMaskView maskView = new SpotlightMaskView(c);
  coachLayer.addView(maskView, new LayoutParams(-1, -1));

  LinearLayout coachBubbleWrap = new LinearLayout(c);
  coachBubbleWrap.setOrientation(LinearLayout.VERTICAL);

  ArrowView topArrow = new ArrowView(c, true);
  ArrowView bottomArrow = new ArrowView(c, false);

  LinearLayout coachCard = new LinearLayout(c);
  coachCard.setOrientation(LinearLayout.VERTICAL);
  coachCard.setPadding(dp(18), dp(16), dp(18), dp(15));
  GradientDrawable cardBg = new GradientDrawable();
  cardBg.setColor(0xff151924);
  cardBg.setCornerRadius(dp(18));
  cardBg.setStroke(dp(1), 0x28ffffff);
  coachCard.setBackground(cardBg);
  coachCard.setElevation(dp(16));

  LinearLayout headRow = new LinearLayout(c);
  headRow.setGravity(Gravity.CENTER_VERTICAL);
  TextView cEye = new TextView(c);
  cEye.setTextSize(10.5f);
  cEye.setLetterSpacing(0.11f);
  cEye.setTypeface(NativeUI.font(c, true));
  cEye.setTextColor(0xdcaacaff);
  headRow.addView(cEye, new LinearLayout.LayoutParams(0, -2, 1f));

  TextView cSkip = new TextView(c);
  cSkip.setText("Skip");
  cSkip.setTextSize(12);
  cSkip.setTextColor(0xa6dce4f5);
  cSkip.setPadding(dp(6), dp(2), dp(2), dp(4));
  cSkip.setOnClickListener(v -> finishNow());
  headRow.addView(cSkip);

  TextView cBody = new TextView(c);
  cBody.setTextSize(13.5f);
  cBody.setTextColor(0xfff0f4fc);
  cBody.setLineSpacing(dp(3), 1f);
  cBody.setPadding(0, dp(6), 0, dp(14));

  LinearLayout footRow = new LinearLayout(c);
  footRow.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout dotRow = new LinearLayout(c);
  dotRow.setGravity(Gravity.CENTER_VERTICAL);
  footRow.addView(dotRow, new LinearLayout.LayoutParams(0, -2, 1f));

  TextView nextBtn = new TextView(c);
  nextBtn.setText("→");
  nextBtn.setTextSize(17);
  nextBtn.setGravity(Gravity.CENTER);
  nextBtn.setTypeface(NativeUI.font(c, true));
  nextBtn.setTextColor(0xff141824);
  GradientDrawable nextBg = new GradientDrawable();
  nextBg.setColor(0xffffffff);
  nextBg.setCornerRadius(dp(11));
  nextBtn.setBackground(nextBg);
  footRow.addView(nextBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));

  coachCard.addView(headRow);
  coachCard.addView(cBody);
  coachCard.addView(footRow);

  LinearLayout.LayoutParams upArrowLp = new LinearLayout.LayoutParams(dp(20), dp(10));
  LinearLayout.LayoutParams downArrowLp = new LinearLayout.LayoutParams(dp(20), dp(10));
  coachBubbleWrap.addView(topArrow, upArrowLp);
  coachBubbleWrap.addView(coachCard, new LinearLayout.LayoutParams(-1, -2));
  coachBubbleWrap.addView(bottomArrow, downArrowLp);

  LayoutParams wrapLp = new LayoutParams(dp(336), -2);
  coachLayer.addView(coachBubbleWrap, wrapLp);
  addView(coachLayer, new LayoutParams(-1, -1));

  final Runnable[] showStepRef = new Runnable[1];
  showStepRef[0] = () -> {
   if (finished) return;
   String[] stepData = COACH_STEPS[tutIndex];
   cEye.setText(stepData[0]);
   cBody.setText(stepData[1]);
   nextBtn.setText(tutIndex == COACH_STEPS.length - 1 ? "✓" : "→");

   dotRow.removeAllViews();
   for (int i = 0; i < COACH_STEPS.length; i++) {
    View d = new View(c);
    GradientDrawable gd = new GradientDrawable();
    gd.setCornerRadius(dp(4));
    gd.setColor(i == tutIndex ? 0xf5ffffff : 0x45ffffff);
    d.setBackground(gd);
    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(i == tutIndex ? 20 : 6), dp(6));
    if (i > 0) dlp.leftMargin = dp(5);
    dotRow.addView(d, dlp);
   }

   final View target = driver != null ? driver.showStep(tutIndex) : null;
   postDelayed(() -> {
    if (finished) return;
    int W = Math.max(dp(320), getWidth());
    int H = Math.max(dp(500), getHeight());
    RectF r;
    if (target != null && target.getWidth() > 0 && target.getHeight() > 0) {
     int[] tLoc = new int[2], selfLoc = new int[2];
     target.getLocationInWindow(tLoc);
     getLocationInWindow(selfLoc);
     float pad = dp(6);
     float left = Math.max(dp(8), (tLoc[0] - selfLoc[0]) - pad);
     float top = Math.max(dp(36), (tLoc[1] - selfLoc[1]) - pad);
     float right = Math.min(W - dp(8), left + target.getWidth() + pad * 2);
     float bottom = Math.min(H - dp(24), top + Math.min(target.getHeight(), (int) (H * 0.48f)) + pad * 2);
     r = new RectF(left, top, right, bottom);
    } else {
     r = new RectF(dp(18), H * 0.25f, W - dp(18), H * 0.52f);
    }
    maskView.setSpot(r);

    int cardW = Math.min(dp(336), W - dp(28));
    coachBubbleWrap.measure(
     MeasureSpec.makeMeasureSpec(cardW, MeasureSpec.EXACTLY),
     MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    );
    int bH = Math.max(dp(150), coachBubbleWrap.getMeasuredHeight());
    boolean placeBelow = r.centerY() < (H * 0.52f);
    topArrow.setVisibility(placeBelow ? VISIBLE : INVISIBLE);
    bottomArrow.setVisibility(placeBelow ? INVISIBLE : VISIBLE);

    float bLeft = Math.max(dp(14), Math.min(W - cardW - dp(14), r.centerX() - cardW * 0.5f));
    float bTop = placeBelow
     ? Math.min(H - bH - dp(20), r.bottom + dp(6))
     : Math.max(dp(40), r.top - bH - dp(6));

    int arrowLeft = Math.max(dp(20), Math.min(cardW - dp(40), Math.round(r.centerX() - bLeft - dp(10))));
    upArrowLp.leftMargin = arrowLeft;
    downArrowLp.leftMargin = arrowLeft;
    coachBubbleWrap.requestLayout();

    LayoutParams lp = (LayoutParams) coachBubbleWrap.getLayoutParams();
    lp.width = cardW;
    lp.leftMargin = Math.round(bLeft);
    lp.topMargin = Math.round(bTop);
    coachBubbleWrap.setLayoutParams(lp);
    coachBubbleWrap.setAlpha(0f);
    coachBubbleWrap.setTranslationY(placeBelow ? dp(8) : -dp(8));
    coachBubbleWrap.animate().alpha(1f).translationY(0f).setDuration(260).setInterpolator(springEase).start();
   }, 230);
  };

  nextBtn.setOnClickListener(v -> {
   if (tutIndex + 1 < COACH_STEPS.length) {
    tutIndex++;
    showStepRef[0].run();
   } else {
    finishNow();
   }
  });

  // 1) "hello" -> "नमस्ते"
  animEn = ValueAnimator.ofFloat(0f, 1f);
  animEn.setDuration(1650);
  animEn.setInterpolator(springEase);
  animEn.addUpdateListener(a -> enView.setProgress((float) a.getAnimatedValue()));
  animEn.start();

  animHi = ValueAnimator.ofFloat(0f, 1f);
  animHi.setStartDelay(1450);
  animHi.setDuration(1450);
  animHi.setInterpolator(springEase);
  animHi.addListener(new AnimatorListenerAdapter() {
   @Override public void onAnimationStart(Animator animation) {
    s1DotBgs[0].setColor(0x55ffffff);
    s1DotBgs[1].setColor(0xf2ffffff);
    hiView.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(360).setInterpolator(springEase).withLayer().start();
   }
  });
  animHi.addUpdateListener(a -> hiView.setProgress((float) a.getAnimatedValue()));
  animHi.start();

  // 2) Smooth optical transition from Image A -> Image B (Made by Dhyan + Get Started ↗)
  postDelayed(() -> {
   if (finished || handoffStarted) return;
   s1DotBgs[1].setColor(0x55ffffff);
   s1DotBgs[2].setColor(0xf2ffffff);
   stage1.animate().alpha(0f).scaleX(0.95f).scaleY(0.95f).translationY(-dp(14)).setDuration(480).setInterpolator(fluidEase).withLayer().start();
   stage1Dots.animate().alpha(0f).setDuration(320).setInterpolator(fluidEase).start();

   stage2.setVisibility(VISIBLE);
   stage2.setScaleX(1f);
   stage2.setScaleY(1f);
   stage2.animate().alpha(1f).setDuration(560).setInterpolator(springEase).withLayer().start();

   centerHero.setAlpha(0f);
   centerHero.setScaleX(1.04f);
   centerHero.setScaleY(1.04f);
   centerHero.setTranslationY(dp(10));
   centerHero.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).setDuration(680).setInterpolator(springEase).withLayer().start();

   ctaBtn.setAlpha(0f);
   ctaBtn.setTranslationY(dp(18));
   ctaBtn.setScaleX(0.96f);
   ctaBtn.setScaleY(0.96f);
   ctaBtn.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setStartDelay(140).setDuration(520).setInterpolator(overshootSpring).withLayer().start();

   if (Build.VERSION.SDK_INT >= 31) {
    final float[] lastBlur = {12f};
    blurAnim = ValueAnimator.ofFloat(12f, 0f);
    blurAnim.setDuration(620);
    blurAnim.setInterpolator(springEase);
    blurAnim.addUpdateListener(va -> {
     float r = (float) va.getAnimatedValue();
     if (r <= 0.5f) {
      if (lastBlur[0] > 0f) {
       lastBlur[0] = 0f;
       centerHero.setRenderEffect(null);
      }
     } else if (Math.abs(r - lastBlur[0]) > 0.35f) {
      lastBlur[0] = r;
      centerHero.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
     }
    });
    blurAnim.start();
   }
  }, 3250);

  // Tactile press spring on CTA pill
  ctaBtn.setOnTouchListener((v, ev) -> {
   int act = ev.getActionMasked();
   if (act == MotionEvent.ACTION_DOWN) {
    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(110).setInterpolator(fluidEase).start();
   } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
    v.animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(overshootSpring).start();
   }
   return false;
  });

  // 3) Tapping Get Started ↗ enters REAL app + Spotlight Coachmark Tour
  ctaBtn.setOnClickListener(v -> {
   if (finished || handoffStarted) return;
   handoffStarted = true;
   splashLayer.animate().alpha(0f).scaleX(1.04f).scaleY(1.04f).setDuration(460).setInterpolator(fluidEase).withLayer()
    .withEndAction(() -> splashLayer.setVisibility(GONE)).start();
   coachLayer.setVisibility(VISIBLE);
   coachLayer.animate().alpha(1f).setDuration(420).setInterpolator(springEase).withLayer().start();
   showStepRef[0].run();
  });
 }

 void finishNow() {
  if (finished) return;
  finished = true;
  if (animEn != null) animEn.cancel();
  if (animHi != null) animHi.cancel();
  if (blurAnim != null) blurAnim.cancel();
  if (bgDrift != null) bgDrift.cancel();
  if (glowAnim != null) glowAnim.cancel();
  animate().alpha(0f).scaleX(1.02f).scaleY(1.02f).setDuration(380).setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f)).withLayer()
   .withEndAction(() -> {
    ViewGroup p = (ViewGroup) getParent();
    if (p != null) p.removeView(this);
    if (onDone != null) onDone.run();
   }).start();
 }

 private int dp(float n) { return NativeUI.dp(getContext(), n); }

 /** Draws dark scrim around the real live highlighted UI View using EVEN_ODD hole cutout. */
 private static final class SpotlightMaskView extends View {
  private final RectF spot = new RectF();
  private final Path path = new Path();
  private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

  SpotlightMaskView(Context c) {
   super(c);
   scrimPaint.setColor(0xc2040710);
   scrimPaint.setStyle(Paint.Style.FILL);
   ringPaint.setColor(0x66ffffff);
   ringPaint.setStyle(Paint.Style.STROKE);
   ringPaint.setStrokeWidth(NativeUI.dp(c, 1.5f));
  }

  void setSpot(RectF next) {
   spot.set(next);
   invalidate();
  }

  @Override protected void onDraw(Canvas canvas) {
   super.onDraw(canvas);
   float w = getWidth(), h = getHeight(), rad = NativeUI.dp(getContext(), 20);
   path.reset();
   path.setFillType(Path.FillType.EVEN_ODD);
   path.addRect(0f, 0f, w, h, Path.Direction.CW);
   if (spot.width() > 0 && spot.height() > 0) {
    path.addRoundRect(spot, rad, rad, Path.Direction.CW);
   }
   canvas.drawPath(path, scrimPaint);
   if (spot.width() > 0 && spot.height() > 0) {
    canvas.drawRoundRect(spot, rad, rad, ringPaint);
   }
  }
 }

 /** Draws the sleek triangular pointer connecting CoachCard to the spotlighted element. */
 private static final class ArrowView extends View {
  private final boolean pointUp;
  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path path = new Path();

  ArrowView(Context c, boolean pointUp) {
   super(c);
   this.pointUp = pointUp;
   paint.setColor(0xff151924);
   paint.setStyle(Paint.Style.FILL);
  }

  @Override protected void onDraw(Canvas canvas) {
   super.onDraw(canvas);
   float w = getWidth(), h = getHeight();
   path.reset();
   if (pointUp) {
    path.moveTo(0f, h);
    path.lineTo(w * 0.5f, 0f);
    path.lineTo(w, h);
   } else {
    path.moveTo(0f, 0f);
    path.lineTo(w * 0.5f, h);
    path.lineTo(w, 0f);
   }
   path.close();
   canvas.drawPath(path, paint);
  }
 }

 /** Hardware-accelerated multi-pass translucent Liquid Glass Bezier writer with moving tip gleam. */
 private static final class StrokeView extends View {
  private final List<Path> paths = new ArrayList<>();
  private final List<Float> lengths = new ArrayList<>();
  private float totalLen = 1f, progress = 0f;
  private final float vbX, vbY, vbW, vbH, flipH, rawStroke;
  private final int haloColor;
  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint tipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Path drawPath = new Path();
  private final Path starPath = new Path();
  private final PathMeasure pm = new PathMeasure();
  private final float[] tipPos = new float[2];
  private static final int[] STROKE_COLORS = {0x7e000000, 0xdcffffff, 0xcc16181e, 0xe8ffffff};
  private final float[] passWidths = new float[4];
  private final float[] passOffX = new float[4];
  private final float[] passOffY = new float[4];

  StrokeView(Context c, String[] svgPaths, float vbX, float vbY, float vbW, float vbH, float flipH, int haloColor, float rawStroke) {
   super(c);
   this.vbX = vbX; this.vbY = vbY; this.vbW = vbW; this.vbH = vbH; this.flipH = flipH; this.haloColor = haloColor; this.rawStroke = rawStroke;
   passWidths[0] = rawStroke * 1.24f; passWidths[1] = rawStroke * 1.06f; passWidths[2] = rawStroke * 0.74f; passWidths[3] = rawStroke * 0.22f;
   passOffX[0] = rawStroke * 0.04f; passOffX[1] = 0f; passOffX[2] = 0f; passOffX[3] = -rawStroke * 0.08f;
   passOffY[0] = -rawStroke * 0.16f; passOffY[1] = 0f; passOffY[2] = 0f; passOffY[3] = rawStroke * 0.10f;
   paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(Paint.Cap.ROUND);
   paint.setStrokeJoin(Paint.Join.ROUND);
   tipPaint.setStyle(Paint.Style.FILL);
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

   float target = progress * totalLen;
   boolean hasTip = false;

   // Image A Metallic Chrome-Glass Relief:
   // Pass 0: Deep dark drop relief, Pass 1: Bright outer platinum contour,
   // Pass 2: Dark translucent chrome-mercury body, Pass 3: Sharp top-left silver catchlight + 4-pt star spark
   for (int pass = 0; pass < 4; pass++) {
    canvas.save();
    canvas.translate(passOffX[pass], passOffY[pass]);
    paint.setColor(STROKE_COLORS[pass]);
    paint.setStrokeWidth(passWidths[pass]);
    float acc = 0f;
    for (int i = 0; i < paths.size(); i++) {
     float len = lengths.get(i);
     if (target <= acc) break;
     if (target >= acc + len) {
      canvas.drawPath(paths.get(i), paint);
     } else {
      float seg = target - acc;
      drawPath.reset();
      pm.setPath(paths.get(i), false);
      pm.getSegment(0f, seg, drawPath, true);
      canvas.drawPath(drawPath, paint);
      if (pass == 3 && progress < 0.995f) {
       pm.getPosTan(seg, tipPos, null);
       hasTip = true;
      }
     }
     acc += len;
    }
    canvas.restore();
   }

   if (hasTip) {
    float rGlow = rawStroke * 1.15f;
    tipPaint.setColor(0x44ffffff);
    canvas.drawCircle(tipPos[0], tipPos[1], rGlow, tipPaint);
    tipPaint.setColor(0xaa34d399);
    for (int sp = 0; sp < 5; sp++) {
     float ang = (progress * 18f) + sp * 1.25f;
     float dist = rawStroke * (0.9f + sp * 0.45f);
     canvas.drawCircle(tipPos[0] + (float) Math.cos(ang) * dist, tipPos[1] + (float) Math.sin(ang) * dist, rawStroke * (0.20f - sp * 0.025f), tipPaint);
    }
    tipPaint.setColor(0xe6ffffff);
    canvas.drawCircle(tipPos[0], tipPos[1], rawStroke * 0.36f, tipPaint);
    // Crisp 4-point lens sparkle on nib (reusing starPath for zero-alloc draw)
    starPath.reset();
    float arm = rawStroke * 1.55f, pinch = rawStroke * 0.22f;
    starPath.moveTo(tipPos[0], tipPos[1] - arm);
    starPath.lineTo(tipPos[0] + pinch, tipPos[1] - pinch);
    starPath.lineTo(tipPos[0] + arm, tipPos[1]);
    starPath.lineTo(tipPos[0] + pinch, tipPos[1] + pinch);
    starPath.lineTo(tipPos[0], tipPos[1] + arm);
    starPath.lineTo(tipPos[0] - pinch, tipPos[1] + pinch);
    starPath.lineTo(tipPos[0] - arm, tipPos[1]);
    starPath.lineTo(tipPos[0] - pinch, tipPos[1] - pinch);
    starPath.close();
    canvas.drawPath(starPath, tipPaint);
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
