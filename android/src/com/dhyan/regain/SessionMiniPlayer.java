package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;

/** One compact session control above the tabs; a separate tabs button when collapsed. */
final class SessionMiniPlayer extends LinearLayout {
 private final TextView title,clock;
 private final Button play,tabs;
 private final TextView icon;
 private final MainActivity app;
 SessionMiniPlayer(MainActivity app,Runnable open,Runnable pause,Runnable expand){
  super(app);this.app=app;setGravity(Gravity.CENTER_VERTICAL);setPadding(dp(5),dp(4),dp(5),dp(4));
  tabs=control("☰","Show navigation tabs");addView(tabs,new LayoutParams(dp(48),dp(48)));tabs.setOnClickListener(v->expand.run());
  icon=new TextView(app);icon.setText("◷");icon.setGravity(Gravity.CENTER);icon.setTextSize(23);icon.setTextColor(AppAppearance.accent(app));
  addView(icon,new LayoutParams(dp(40),dp(44)));
  LinearLayout words=new LinearLayout(app);words.setOrientation(VERTICAL);words.setGravity(Gravity.CENTER_VERTICAL);
  title=text(13,true,AppAppearance.ink(app));clock=text(13,false,AppAppearance.muted(app));clock.setFontFeatureSettings("tnum");
  words.addView(title);words.addView(clock);addView(words,new LayoutParams(0,dp(48),1));
  words.setContentDescription("Open focus session");words.setFocusable(true);words.setOnClickListener(v->open.run());icon.setOnClickListener(v->open.run());
  play=control("Ⅱ","Pause session");addView(play,new LayoutParams(dp(48),dp(48)));play.setOnClickListener(v->pause.run());
  setBackground(NativeUI.glass(app,AppAppearance.surface(app),28,LiquidSurface.DOCK));setElevation(dp(8));setVisibility(GONE);tabs.setVisibility(GONE);
 }
 private int dp(float n){return NativeUI.dp(app,n);}
 private Button control(String value,String label){
  Button b=new Button(app);b.setAllCaps(false);b.setText(value);b.setTextSize(18);b.setTextColor(AppAppearance.accent(app));b.setContentDescription(label);
  b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(0,0,0,0);
  b.setStateListAnimator(null);b.setBackground(NativeUI.flatRipple(app,AppAppearance.selected(app),25));return b;
 }
 private TextView text(int size,boolean bold,int color){
  TextView t=new TextView(app);t.setTextSize(size);t.setTypeface(NativeUI.font(app,bold));t.setTextColor(color);t.setSingleLine();t.setEllipsize(android.text.TextUtils.TruncateAt.END);return t;
 }
 void update(JSONObject t,boolean enabled,boolean collapsed){
  int visibility=t!=null&&enabled?VISIBLE:GONE;if(getVisibility()!=visibility)setVisibility(visibility);
  if(visibility==GONE)return;
  tabs.setVisibility(collapsed?VISIBLE:GONE);icon.setVisibility(collapsed?GONE:VISIBLE);
  boolean running=t.optBoolean("running");long now=SyncClock.now();
  MainActivity.updateLabel(title,"break".equals(t.optString("mode"))?"Break":"stopwatch".equals(t.optString("clockMode"))?"Stopwatch":"Focus timer");
  MainActivity.updateLabel(clock,TimerMath.clock(t,now)+(running?"":" · Paused"));
  MainActivity.updateLabel(play,running?"Ⅱ":"▶");play.setContentDescription(running?"Pause session":"Resume session");play.setEnabled(!GoalProjection.protectedTimer(t,now));
 }
}
