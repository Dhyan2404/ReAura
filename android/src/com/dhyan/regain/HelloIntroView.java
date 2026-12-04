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
 private static final String[][] TUTORIAL = {
  {"TIME & FOCUS TIMER", "Track study time effortlessly", "See live 12h or 24h session time across Pomodoro, Deep Focus, and Stopwatch. With Super Battery Saver ON, drain stays at 0%."},
  {"ON-DEVICE BLOCKING", "Block Shorts, Reels & distractions", "Block chosen apps, YouTube Shorts, and Instagram Reels when a timer runs. Your data stays in your mobile with zero screen content uploaded."},
  {"JEE SYLLABUS & FR05 SCHEDULE", "Your entire JEE syllabus mapped", "Import coaching PDFs matched strictly to your FR05 batch row, tick off 10+ topics per chapter, and turn backlogs into daily To-Dos."},
  {"SYSTEM THEME & LIQUID GLASS", "Adapts to your look", "Switch seamlessly between System, Dark, Light, or Black & White OLED contrast paired with frosted Liquid Glass frost."},
  {"SPOTLIGHT LEADERBOARD", "Most Focused vs Most Distracted", "Our Spotlight Leaderboard highlights ONLY the #1 Most Time Focused champion and the Most Distracted person across synced users."}
 };

 private boolean finished = false;
 private int tutIndex = 0;
 private final Runnable onDone;
 private ValueAnimator animEn, animHi, blurAnim;
 private AnimatorSet bgDrift;

 // Interactive tutorial state
 private String demoMode = "25m Focus";
 private boolean demoClock24 = false;
 private boolean demoBatterySaver = true;
 private boolean demoShorts = true, demoReels = true, demoApps = true;
 private int demoSubject = 0;
 private final boolean[] demoTopics = {true, true, false};
 private String demoTheme = "System";
 private int demoFocusHours = 14;

 HelloIntroView(Context c, Runnable onDone) {
  super(c);
  this.onDone = onDone;
  setBackgroundColor(0xff060b18);
  setClickable(true);
  setFocusable(true);

  PathInterpolator springEase = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
  int ink = 0xfff5f8ff, muted = 0xc8d8e6ff, cyanAccent = 0xff9ed6ff;

  // 0) Nano Banana Liquid Glass wallpaper + Ken Burns slow ambient drift
  ImageView bgImg = new ImageView(c);
  bgImg.setImageResource(R.drawable.intro_bg);
  bgImg.setScaleType(ImageView.ScaleType.CENTER_CROP);
  bgImg.setScaleX(1.10f);
  bgImg.setScaleY(1.10f);
  addView(bgImg, new LayoutParams(-1, -1));

  bgDrift = new AnimatorSet();
  ObjectAnimator sx = ObjectAnimator.ofFloat(bgImg, View.SCALE_X, 1.07f, 1.16f);
  ObjectAnimator sy = ObjectAnimator.ofFloat(bgImg, View.SCALE_Y, 1.07f, 1.16f);
  ObjectAnimator tx = ObjectAnimator.ofFloat(bgImg, View.TRANSLATION_X, -dp(8), dp(8));
  ObjectAnimator ty = ObjectAnimator.ofFloat(bgImg, View.TRANSLATION_Y, -dp(6), dp(8));
  for (ObjectAnimator a : new ObjectAnimator[]{sx, sy, tx, ty}) {
   a.setDuration(14000L);
   a.setRepeatCount(ValueAnimator.INFINITE);
   a.setRepeatMode(ValueAnimator.REVERSE);
   a.setInterpolator(springEase);
  }
  bgDrift.playTogether(sx, sy, tx, ty);
  bgDrift.start();

  View scrim = new View(c);
  scrim.setBackground(new GradientDrawable(
   GradientDrawable.Orientation.TOP_BOTTOM,
   new int[]{0x42050a18, 0x26060d20, 0x82040814}
  ));
  addView(scrim, new LayoutParams(-1, -1));

  // Stage 1: Translucent Liquid Glass "hello" + "नमस्ते"
  LinearLayout stage1 = new LinearLayout(c);
  stage1.setOrientation(LinearLayout.VERTICAL);
  stage1.setGravity(Gravity.CENTER);
  stage1.setPadding(dp(24), dp(24), dp(24), dp(24));

  StrokeView enView = new StrokeView(c, EN_PATHS, -140f, -60f, 2600f, 840f, 728f, 0x3888cbff, 58f);
  StrokeView hiView = new StrokeView(c, HI_PATHS, -40f, -90f, 2480f, 1120f, 938f, 0x38b39cff, 56f);
  hiView.setAlpha(0f);
  hiView.setScaleX(0.96f);
  hiView.setScaleY(0.96f);

  LinearLayout.LayoutParams enLp = new LinearLayout.LayoutParams(dp(300), dp(112));
  enLp.bottomMargin = dp(20);
  LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(dp(230), dp(108));
  stage1.addView(enView, enLp);
  stage1.addView(hiView, hiLp);
  addView(stage1, new LayoutParams(-1, -1));

  // Stage 2: Translucent Liquid Glass Optical Reveal for "Made by Dhyan" (no typing animation)
  FrameLayout stage2 = new FrameLayout(c);
  stage2.setAlpha(0f);
  stage2.setScaleX(1.08f);
  stage2.setScaleY(1.08f);
  stage2.setPadding(dp(26), dp(24), dp(26), dp(24));

  FrameLayout capsuleWrap = new FrameLayout(c);
  capsuleWrap.setClipToOutline(true);
  capsuleWrap.setOutlineProvider(new ViewOutlineProvider() {
   @Override public void getOutline(View v, Outline o) {
    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(30));
   }
  });
  GradientDrawable capBg = new GradientDrawable(
   GradientDrawable.Orientation.TL_BR,
   new int[]{0x32ffffff, 0x16a8d2ff, 0x10ffffff}
  );
  capBg.setCornerRadius(dp(30));
  capBg.setStroke(dp(1), 0x62ffffff);
  capsuleWrap.setBackground(capBg);

  LinearLayout capsule = new LinearLayout(c);
  capsule.setOrientation(LinearLayout.VERTICAL);
  capsule.setGravity(Gravity.CENTER);
  capsule.setPadding(dp(26), dp(32), dp(26), dp(32));

  TextView brand = new TextView(c);
  brand.setText("REAURA · V4.1");
  brand.setTextSize(11);
  brand.setLetterSpacing(0.34f);
  brand.setTextColor(0xb8dbe8ff);
  brand.setGravity(Gravity.CENTER);

  TextView made = new TextView(c);
  made.setText("Made by Dhyan");
  made.setTextSize(32);
  made.setTypeface(NativeUI.font(c, true));
  made.setLetterSpacing(-0.025f);
  made.setTextColor(0xecffffff);
  made.setShadowLayer(dp(12), 0f, dp(2), 0x558cc8ff);
  made.setGravity(Gravity.CENTER);
  made.setPadding(0, dp(12), 0, dp(8));
  made.post(() -> {
   int w = Math.max(dp(180), made.getWidth());
   made.getPaint().setShader(new LinearGradient(
    0, 0, w, dp(36),
    new int[]{0xf2ffffff, 0xa8c6e6ff, 0xf2ffffff},
    new float[]{0f, 0.52f, 1f},
    Shader.TileMode.CLAMP
   ));
   made.invalidate();
  });

  TextView tag = new TextView(c);
  tag.setText("Your next good hour");
  tag.setTextSize(14);
  tag.setTextColor(muted);
  tag.setGravity(Gravity.CENTER);

  capsule.addView(brand);
  capsule.addView(made);
  capsule.addView(tag);
  capsuleWrap.addView(capsule, new LayoutParams(-1, -2));

  View sheenView = new View(c);
  sheenView.setBackground(new GradientDrawable(
   GradientDrawable.Orientation.LEFT_RIGHT,
   new int[]{0x00ffffff, 0x38ffffff, 0x00ffffff}
  ));
  sheenView.setRotation(18f);
  sheenView.setAlpha(0f);
  capsuleWrap.addView(sheenView, new LayoutParams(dp(110), dp(260)));

  stage2.addView(capsuleWrap, new LayoutParams(-1, -2, Gravity.CENTER));
  addView(stage2, new LayoutParams(-1, -1));

  // Stage 3: Interactive Liquid Glass App Tutorial with Skip + Live controls
  FrameLayout stage3Wrap = new FrameLayout(c);
  stage3Wrap.setAlpha(0f);
  stage3Wrap.setVisibility(GONE);
  stage3Wrap.setPadding(dp(20), dp(20), dp(20), dp(20));

  LinearLayout tutCard = new LinearLayout(c);
  tutCard.setOrientation(LinearLayout.VERTICAL);
  tutCard.setPadding(dp(22), dp(22), dp(22), dp(20));
  GradientDrawable cardGlass = new GradientDrawable(
   GradientDrawable.Orientation.TL_BR,
   new int[]{0x4a0f1936, 0x3c0b132b, 0x42141b38}
  );
  cardGlass.setCornerRadius(dp(28));
  cardGlass.setStroke(dp(1), 0x58ffffff);
  tutCard.setBackground(cardGlass);

  LinearLayout topMeta = new LinearLayout(c);
  topMeta.setGravity(Gravity.CENTER_VERTICAL);
  TextView tutEye = new TextView(c);
  tutEye.setTextSize(11);
  tutEye.setLetterSpacing(0.12f);
  tutEye.setTextColor(cyanAccent);
  tutEye.setTypeface(NativeUI.font(c, true));
  LinearLayout.LayoutParams eyeLp = new LinearLayout.LayoutParams(0, -2, 1f);
  topMeta.addView(tutEye, eyeLp);

  LinearLayout dotRow = new LinearLayout(c);
  dotRow.setGravity(Gravity.CENTER_VERTICAL);
  topMeta.addView(dotRow);

  LinearLayout slideBody = new LinearLayout(c);
  slideBody.setOrientation(LinearLayout.VERTICAL);

  TextView tutTitle = new TextView(c);
  tutTitle.setTextSize(21);
  tutTitle.setTextColor(ink);
  tutTitle.setTypeface(NativeUI.font(c, true));
  tutTitle.setPadding(0, dp(8), 0, dp(6));

  TextView tutBody = new TextView(c);
  tutBody.setTextSize(13.5f);
  tutBody.setTextColor(muted);
  tutBody.setLineSpacing(dp(3), 1f);
  tutBody.setPadding(0, 0, 0, dp(14));

  LinearLayout interactiveBox = new LinearLayout(c);
  interactiveBox.setOrientation(LinearLayout.VERTICAL);
  interactiveBox.setPadding(dp(14), dp(14), dp(14), dp(14));
  GradientDrawable wellBg = new GradientDrawable();
  wellBg.setColor(0x52060b1c);
  wellBg.setCornerRadius(dp(18));
  wellBg.setStroke(dp(1), 0x34ffffff);
  interactiveBox.setBackground(wellBg);
  LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(-1, -2);
  boxLp.bottomMargin = dp(18);

  slideBody.addView(tutTitle);
  slideBody.addView(tutBody);
  slideBody.addView(interactiveBox, boxLp);

  LinearLayout btnRow = new LinearLayout(c);
  btnRow.setGravity(Gravity.CENTER_VERTICAL);

  Button btnCardSkip = new Button(c);
  btnCardSkip.setText("Skip tutorial");
  btnCardSkip.setAllCaps(false);
  btnCardSkip.setTextSize(13);
  btnCardSkip.setTextColor(0xb8dce6ff);
  btnCardSkip.setBackground(null);
  btnCardSkip.setStateListAnimator(null);
  btnCardSkip.setOnClickListener(v -> finishNow());

  Button btnBack = new Button(c);
  btnBack.setText("Back");
  btnBack.setAllCaps(false);
  btnBack.setTextColor(ink);
  btnBack.setBackground(glassPill(0x22ffffff, 0x45ffffff, 20));
  btnBack.setStateListAnimator(null);

  Button btnNext = new Button(c);
  btnNext.setText("Next");
  btnNext.setAllCaps(false);
  btnNext.setTypeface(NativeUI.font(c, true));
  btnNext.setTextColor(0xffffffff);
  btnNext.setBackground(glassPill(0x5a7bc0ff, 0x82ffffff, 20));
  btnNext.setStateListAnimator(null);

  LinearLayout.LayoutParams bSkip = new LinearLayout.LayoutParams(-2, dp(42));
  LinearLayout.LayoutParams bSpace = new LinearLayout.LayoutParams(0, 1, 1f);
  LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(-2, dp(42));
  b1.rightMargin = dp(8);
  LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(-2, dp(42));
  btnBack.setPadding(dp(16), 0, dp(16), 0);
  btnNext.setPadding(dp(18), 0, dp(18), 0);
  btnRow.addView(btnCardSkip, bSkip);
  btnRow.addView(new View(c), bSpace);
  btnRow.addView(btnBack, b1);
  btnRow.addView(btnNext, b2);

  tutCard.addView(topMeta);
  tutCard.addView(slideBody);
  tutCard.addView(btnRow);
  stage3Wrap.addView(tutCard, new LayoutParams(-1, -2, Gravity.CENTER));
  addView(stage3Wrap, new LayoutParams(-1, -1));

  // Top-right Liquid Glass Skip pill visible throughout
  Button skipTop = new Button(c);
  skipTop.setText("Skip tutorial");
  skipTop.setAllCaps(false);
  skipTop.setTextSize(12.5f);
  skipTop.setTextColor(ink);
  skipTop.setPadding(dp(14), 0, dp(14), 0);
  skipTop.setBackground(glassPill(0x24ffffff, 0x48ffffff, 22));
  skipTop.setStateListAnimator(null);
  LayoutParams skipLp = new LayoutParams(-2, dp(36), Gravity.TOP | Gravity.END);
  skipLp.topMargin = dp(42);
  skipLp.rightMargin = dp(18);
  addView(skipTop, skipLp);
  skipTop.setOnClickListener(v -> finishNow());

  Runnable renderInteractive = new Runnable() {
   @Override public void run() {
    interactiveBox.removeAllViews();
    TextView hint = new TextView(c);
    hint.setTextSize(10.5f);
    hint.setLetterSpacing(0.11f);
    hint.setTextColor(0xa6c4dcff);
    LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(-1, -2);
    hLp.bottomMargin = dp(8);
    interactiveBox.addView(hint, hLp);

    if (tutIndex == 0) {
     hint.setText("LIVE TIME · 12H/24H & BATTERY SAVER");
     LinearLayout topTime = new LinearLayout(c);
     topTime.setGravity(Gravity.CENTER_VERTICAL);
     topTime.setPadding(0, 0, 0, dp(6));
     TextView bigTimer = new TextView(c);
     bigTimer.setText(demoMode.equals("25m Focus") ? "25:00" : demoMode.equals("50m Deep") ? "50:00" : "01:14:22");
     bigTimer.setTextSize(26);
     bigTimer.setTypeface(NativeUI.font(c, true));
     bigTimer.setTextColor(ink);
     topTime.addView(bigTimer, new LinearLayout.LayoutParams(0, -2, 1f));
     String clockLbl = new java.text.SimpleDateFormat(demoClock24 ? "HH:mm" : "h:mm a", Locale.getDefault()).format(new Date());
     topTime.addView(chipView(c, clockLbl + " · " + (demoClock24 ? "24h" : "12h"), true, () -> { demoClock24 = !demoClock24; run(); }));
     interactiveBox.addView(topTime);

     LinearLayout row = chipRow(c);
     for (String m : new String[]{"25m Focus", "50m Deep", "Stopwatch"}) {
      row.addView(chipView(c, m, demoMode.equals(m), () -> { demoMode = m; run(); }));
     }
     interactiveBox.addView(row);
     interactiveBox.addView(chipView(c,
      "Super Battery Saver: " + (demoBatterySaver ? "ON · 0% drain" : "OFF · live tick"),
      demoBatterySaver,
      () -> { demoBatterySaver = !demoBatterySaver; run(); }
     ));
    } else if (tutIndex == 1) {
     hint.setText("TRY LIVE · ON-DEVICE BLOCKING SHIELDS");
     LinearLayout row = chipRow(c);
     row.addView(chipView(c, (demoShorts ? "✓ " : "") + "YT Shorts", demoShorts, () -> { demoShorts = !demoShorts; run(); }));
     row.addView(chipView(c, (demoReels ? "✓ " : "") + "IG Reels", demoReels, () -> { demoReels = !demoReels; run(); }));
     row.addView(chipView(c, (demoApps ? "✓ " : "") + "Apps", demoApps, () -> { demoApps = !demoApps; run(); }));
     interactiveBox.addView(row);
     int active = (demoShorts ? 1 : 0) + (demoReels ? 1 : 0) + (demoApps ? 1 : 0);
     TextView status = new TextView(c);
     status.setTextSize(12);
     status.setTextColor(active > 0 ? 0xffa8f5cb : muted);
     status.setText(active + "/3 shields active · Zero screen data uploaded");
     status.setPadding(0, dp(8), 0, 0);
     interactiveBox.addView(status);
    } else if (tutIndex == 2) {
     int done = (demoTopics[0] ? 1 : 0) + (demoTopics[1] ? 1 : 0) + (demoTopics[2] ? 1 : 0);
     hint.setText("JEE SYLLABUS (" + Math.round(done * 100f / 3f) + "% DONE) · FR05");
     String[] subs = {"Physics", "Chemistry", "Maths"};
     String[] desc = {"4:15 PM · FR05 · Kinematics", "6:00 PM · FR05 · Organic", "7:45 PM · FR05 · Integrals"};
     LinearLayout subRow = chipRow(c);
     for (int i = 0; i < subs.length; i++) {
      final int idx = i;
      subRow.addView(chipView(c, subs[i], demoSubject == idx, () -> { demoSubject = idx; run(); }));
     }
     interactiveBox.addView(subRow);
     TextView slot = new TextView(c);
     slot.setTextSize(12);
     slot.setTextColor(0xe6cbe4ff);
     slot.setText(desc[demoSubject]);
     slot.setPadding(0, dp(4), 0, dp(8));
     interactiveBox.addView(slot);

     LinearLayout topRow = chipRow(c);
     String[] tNames = {"Electrostatics", "Rotation", "Optics"};
     for (int i = 0; i < tNames.length; i++) {
      final int idx = i;
      topRow.addView(chipView(c, (demoTopics[idx] ? "☑ " : "☐ ") + tNames[idx], demoTopics[idx], () -> { demoTopics[idx] = !demoTopics[idx]; run(); }));
     }
     interactiveBox.addView(topRow);
    } else if (tutIndex == 3) {
     hint.setText("TRY LIVE · SYSTEM THEME & LIQUID GLASS");
     LinearLayout thRow = chipRow(c);
     for (String th : new String[]{"System", "Dark", "Light", "B&W"}) {
      thRow.addView(chipView(c, th, demoTheme.equals(th), () -> {
       demoTheme = th;
       if ("Light".equals(th)) {
        GradientDrawable lg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xdce8f2ff, 0xd4d0e4ff});
        lg.setCornerRadius(dp(28)); lg.setStroke(dp(1), 0xeaffffff); tutCard.setBackground(lg);
        tutTitle.setTextColor(0xff0d1c36); tutBody.setTextColor(0xff2c4268); tutEye.setTextColor(0xff005ac1);
       } else if ("B&W".equals(th)) {
        GradientDrawable bw = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xe6101010, 0xee060606});
        bw.setCornerRadius(dp(28)); bw.setStroke(dp(1), 0x88ffffff); tutCard.setBackground(bw);
        tutTitle.setTextColor(0xffffffff); tutBody.setTextColor(0xffcccccc); tutEye.setTextColor(0xffffffff);
       } else {
        GradientDrawable dg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0x4a0f1936, 0x3c0b132b, 0x42141b38});
        dg.setCornerRadius(dp(28)); dg.setStroke(dp(1), 0x58ffffff); tutCard.setBackground(dg);
        tutTitle.setTextColor(ink); tutBody.setTextColor(muted); tutEye.setTextColor(cyanAccent);
       }
       run();
      }));
     }
     interactiveBox.addView(thRow);
     TextView tNote = new TextView(c);
     tNote.setText("Previewing " + demoTheme + " theme with frosted Liquid Glass sheen.");
     tNote.setTextSize(12);
     tNote.setTextColor(0xdcd0e6ff);
     tNote.setPadding(0, dp(4), 0, 0);
     interactiveBox.addView(tNote);
    } else {
     hint.setText("ONLY 2 SPOTLIGHT HEROES · GLOBAL SYNC");
     LinearLayout spotGrid = new LinearLayout(c);
     spotGrid.setOrientation(LinearLayout.HORIZONTAL);
     LinearLayout fBox = new LinearLayout(c);
     fBox.setOrientation(LinearLayout.VERTICAL);
     fBox.setPadding(dp(10), dp(10), dp(10), dp(10));
     fBox.setBackground(glassPill(0x2e28d190, 0x7062f0bc, 14));
     TextView fe = new TextView(c); fe.setText("MOST FOCUSED"); fe.setTextSize(9.5f); fe.setTextColor(0xff84f6ca); fe.setTypeface(NativeUI.font(c, true));
     TextView fn = new TextView(c); fn.setText(demoFocusHours >= 18 ? "You" : "Aarav"); fn.setTextSize(13); fn.setTextColor(ink); fn.setTypeface(NativeUI.font(c, true));
     TextView ft = new TextView(c); ft.setText(Math.max(18, demoFocusHours) + "h 40m"); ft.setTextSize(16); ft.setTextColor(0xffffffff); ft.setTypeface(NativeUI.font(c, true));
     fBox.addView(fe); fBox.addView(fn); fBox.addView(ft);

     LinearLayout dBox = new LinearLayout(c);
     dBox.setOrientation(LinearLayout.VERTICAL);
     dBox.setPadding(dp(10), dp(10), dp(10), dp(10));
     dBox.setBackground(glassPill(0x2eff6478, 0x70ff8896, 14));
     TextView de = new TextView(c); de.setText("MOST DISTRACTED"); de.setTextSize(9.5f); de.setTextColor(0xffff9ea8); de.setTypeface(NativeUI.font(c, true));
     TextView dn = new TextView(c); dn.setText("Rohan"); dn.setTextSize(13); dn.setTextColor(ink); dn.setTypeface(NativeUI.font(c, true));
     TextView dt = new TextView(c); dt.setText("3h 25m"); dt.setTextSize(16); dt.setTextColor(0xffffffff); dt.setTypeface(NativeUI.font(c, true));
     dBox.addView(de); dBox.addView(dn); dBox.addView(dt);

     LinearLayout.LayoutParams lpA = new LinearLayout.LayoutParams(0, -2, 1f); lpA.rightMargin = dp(6);
     LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(0, -2, 1f);
     spotGrid.addView(fBox, lpA);
     spotGrid.addView(dBox, lpB);
     interactiveBox.addView(spotGrid);
     LinearLayout boostRow = new LinearLayout(c);
     boostRow.setPadding(0, dp(8), 0, 0);
     boostRow.addView(chipView(c, "+2h Focus Sim", true, () -> { demoFocusHours += 2; run(); }));
     interactiveBox.addView(boostRow);
    }
   }
  };

  Runnable updateDots = () -> {
   dotRow.removeAllViews();
   for (int i = 0; i < TUTORIAL.length; i++) {
    View d = new View(c);
    GradientDrawable gd = new GradientDrawable();
    gd.setCornerRadius(dp(4));
    gd.setColor(i == tutIndex ? 0xf0ffffff : 0x45ffffff);
    d.setBackground(gd);
    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(i == tutIndex ? 20 : 6), dp(6));
    if (i > 0) dlp.leftMargin = dp(4);
    dotRow.addView(d, dlp);
   }
  };

  Runnable updateTut = () -> {
   String[] s = TUTORIAL[tutIndex];
   tutEye.setText((tutIndex + 1) + " / " + TUTORIAL.length + " · " + s[0]);
   tutTitle.setText(s[1]);
   tutBody.setText(s[2]);
   updateDots.run();
   renderInteractive.run();
   btnBack.setVisibility(tutIndex == 0 ? INVISIBLE : VISIBLE);
   btnNext.setText(tutIndex == TUTORIAL.length - 1 ? "Start Using ReAura" : "Next");
  };
  updateTut.run();

  Runnable slideTransition = () -> {
   slideBody.setAlpha(0f);
   slideBody.setTranslationX(dp(18));
   updateTut.run();
   slideBody.animate().alpha(1f).translationX(0f).setDuration(280).setInterpolator(springEase).start();
  };
  btnBack.setOnClickListener(v -> {
   if (tutIndex > 0) {
    tutIndex--;
    slideBody.setAlpha(0f);
    slideBody.setTranslationX(-dp(18));
    updateTut.run();
    slideBody.animate().alpha(1f).translationX(0f).setDuration(280).setInterpolator(springEase).start();
   }
  });
  btnNext.setOnClickListener(v -> {
   if (tutIndex + 1 < TUTORIAL.length) { tutIndex++; slideTransition.run(); }
   else finishNow();
  });

  // 1) Animate translucent Liquid Glass "hello" then "नमस्ते"
  animEn = ValueAnimator.ofFloat(0f, 1f);
  animEn.setDuration(1800);
  animEn.setInterpolator(springEase);
  animEn.addUpdateListener(a -> enView.setProgress((float) a.getAnimatedValue()));
  animEn.start();

  animHi = ValueAnimator.ofFloat(0f, 1f);
  animHi.setStartDelay(1620);
  animHi.setDuration(1550);
  animHi.setInterpolator(springEase);
  animHi.addListener(new AnimatorListenerAdapter() {
   @Override public void onAnimationStart(Animator animation) {
    hiView.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320).setInterpolator(springEase).start();
   }
  });
  animHi.addUpdateListener(a -> hiView.setProgress((float) a.getAnimatedValue()));
  animHi.start();

  // 2) Optical blur-to-sharp Liquid Glass reveal for "Made by Dhyan" (no character typing)
  postDelayed(() -> {
   if (finished) return;
   stage1.animate().alpha(0f).scaleX(0.92f).scaleY(0.92f).translationY(-dp(14)).setDuration(560).setInterpolator(springEase).start();
   stage2.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).setInterpolator(springEase).start();
   if (Build.VERSION.SDK_INT >= 31) {
    blurAnim = ValueAnimator.ofFloat(22f, 0f);
    blurAnim.setDuration(820);
    blurAnim.setInterpolator(springEase);
    blurAnim.addUpdateListener(va -> {
     float r = (float) va.getAnimatedValue();
     capsule.setRenderEffect(r > 0.6f ? RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP) : null);
    });
    blurAnim.start();
   }
   sheenView.setTranslationX(-dp(160));
   sheenView.setAlpha(1f);
   sheenView.animate().translationX(dp(420)).alpha(0f).setStartDelay(200).setDuration(1150).setInterpolator(springEase).start();
  }, 3450);

  // 3) Smooth transition to Interactive Liquid Glass Tutorial
  postDelayed(() -> {
   if (finished) return;
   stage2.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f).translationY(-dp(12)).setDuration(520).setInterpolator(springEase).start();
   stage3Wrap.setVisibility(VISIBLE);
   stage3Wrap.setTranslationY(dp(20));
   stage3Wrap.animate().alpha(1f).translationY(0f).setDuration(580).setInterpolator(springEase).start();
  }, 5650);
 }

 private GradientDrawable glassPill(int fill, int stroke, float rDp) {
  GradientDrawable gd = new GradientDrawable();
  gd.setColor(fill);
  gd.setCornerRadius(dp(rDp));
  gd.setStroke(dp(1), stroke);
  return gd;
 }

 private LinearLayout chipRow(Context c) {
  LinearLayout r = new LinearLayout(c);
  r.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
  lp.bottomMargin = dp(6);
  r.setLayoutParams(lp);
  return r;
 }

 private TextView chipView(Context c, String label, boolean active, Runnable onClick) {
  TextView tv = new TextView(c);
  tv.setText(label);
  tv.setTextSize(12);
  tv.setTypeface(NativeUI.font(c, active));
  tv.setTextColor(active ? 0xffffffff : 0xcce0ecff);
  tv.setPadding(dp(11), dp(7), dp(11), dp(7));
  tv.setBackground(glassPill(active ? 0x528cc8ff : 0x18ffffff, active ? 0xa8ffffff : 0x36ffffff, 13));
  LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
  lp.rightMargin = dp(6);
  lp.bottomMargin = dp(4);
  tv.setLayoutParams(lp);
  tv.setOnClickListener(v -> {
   v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(75).withEndAction(() ->
    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
   ).start();
   onClick.run();
  });
  return tv;
 }

 void finishNow() {
  if (finished) return;
  finished = true;
  if (animEn != null) animEn.cancel();
  if (animHi != null) animHi.cancel();
  if (blurAnim != null) blurAnim.cancel();
  if (bgDrift != null) bgDrift.cancel();
  animate().alpha(0f).scaleX(1.04f).scaleY(1.04f).setDuration(540).withEndAction(() -> {
   ViewGroup p = (ViewGroup) getParent();
   if (p != null) p.removeView(this);
   if (onDone != null) onDone.run();
  }).start();
 }

 private int dp(float n) { return NativeUI.dp(getContext(), n); }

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
  private final PathMeasure pm = new PathMeasure();
  private final float[] tipPos = new float[2];

  StrokeView(Context c, String[] svgPaths, float vbX, float vbY, float vbW, float vbH, float flipH, int haloColor, float rawStroke) {
   super(c);
   this.vbX = vbX; this.vbY = vbY; this.vbW = vbW; this.vbH = vbH; this.flipH = flipH; this.haloColor = haloColor; this.rawStroke = rawStroke;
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

   // Pass 1: Chromatic aura, Pass 2: Translucent frosted body, Pass 3: Crisp specular core
   int[] colors = {haloColor, 0x7affffff, 0xf2ffffff};
   float[] widths = {rawStroke * 1.90f, rawStroke * 1.05f, rawStroke * 0.34f};
   for (int pass = 0; pass < 3; pass++) {
    paint.setColor(colors[pass]);
    paint.setStrokeWidth(widths[pass]);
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
      if (pass == 2 && progress < 0.995f) {
       pm.getPosTan(seg, tipPos, null);
       hasTip = true;
      }
     }
     acc += len;
    }
   }

   if (hasTip) {
    tipPaint.setColor(0x469cd8ff);
    canvas.drawCircle(tipPos[0], tipPos[1], rawStroke * 1.25f, tipPaint);
    tipPaint.setColor(0xb8ffffff);
    canvas.drawCircle(tipPos[0], tipPos[1], rawStroke * 0.55f, tipPaint);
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
