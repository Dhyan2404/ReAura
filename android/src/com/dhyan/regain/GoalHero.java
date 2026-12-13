package com.dhyan.regain.v4;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;

/** Native version of the approved direction: goal, small ring, animated Regain companion and edit footer. */
final class GoalHero extends LinearLayout {
 private final TextView amount,target,remaining,percentage;
 private final ImageView companion;
 private final Progress ring;
 private final LinearLayout row;
 private String pose="";
 private boolean compact;
 private AnimatorSet floatAnim;
 GoalHero(Context c){
  super(c);setOrientation(VERTICAL);setPadding(dp(18),dp(17),dp(18),dp(13));setBackground(NativeUI.glass(c,AppAppearance.hero(c),24,LiquidSurface.HERO));setElevation(dp(8));setFocusable(true);setClickable(true);
  row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);addView(row,new LayoutParams(-1,-2));
  LinearLayout values=new LinearLayout(c);values.setOrientation(VERTICAL);TextView label=label("Daily goal",13,AppAppearance.ink(c),false);label.setPadding(0,0,0,dp(9));values.addView(label);
  amount=label("0h 0m",29,AppAppearance.ink(c),true);amount.setMaxLines(1);amount.setAutoSizeTextTypeUniformWithConfiguration(18,29,1,android.util.TypedValue.COMPLEX_UNIT_SP);values.addView(amount,new LayoutParams(-1,-2));
  target=label("of 2h 0m",13,AppAppearance.muted(c),false);target.setPadding(0,dp(5),0,0);values.addView(target);row.addView(values,new LayoutParams(0,-2,1));
  FrameLayout orbit=new FrameLayout(c);ring=new Progress(c);orbit.addView(ring,new FrameLayout.LayoutParams(-1,-1));percentage=label("0%",16,AppAppearance.ink(c),true);percentage.setGravity(Gravity.CENTER);orbit.addView(percentage,new FrameLayout.LayoutParams(-1,-1));LayoutParams orbitLp=new LayoutParams(dp(80),dp(80));orbitLp.setMarginStart(dp(8));row.addView(orbit,orbitLp);
  companion=new ImageView(c);companion.setScaleType(ImageView.ScaleType.FIT_CENTER);companion.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LayoutParams art=new LayoutParams(dp(70),dp(96));art.setMarginStart(dp(7));row.addView(companion,art);
  View line=new View(c);line.setBackgroundColor(AppAppearance.line(c));LayoutParams lineLp=new LayoutParams(-1,dp(1));lineLp.topMargin=dp(14);lineLp.bottomMargin=dp(8);addView(line,lineLp);
  LinearLayout footer=new LinearLayout(c);footer.setGravity(Gravity.CENTER_VERTICAL);footer.setMinimumHeight(dp(32));remaining=label("2h 0m to your goal",13,AppAppearance.ink(c),false);footer.addView(remaining,new LayoutParams(0,-2,1));TextView edit=label("Edit",13,AppAppearance.accent(c),true);edit.setPadding(dp(8),0,0,0);footer.addView(edit);addView(footer,new LayoutParams(-1,-2));
  setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(Button.class.getName());}});
  hideChildren(this);
  NativeUI.attachPressDepth(this);
  if(NativeUI.motion(c)){
   ObjectAnimator bob=ObjectAnimator.ofFloat(companion,View.TRANSLATION_Y,-dp(3),dp(2));
   ObjectAnimator sx=ObjectAnimator.ofFloat(companion,View.SCALE_X,0.98f,1.035f);
   ObjectAnimator sy=ObjectAnimator.ofFloat(companion,View.SCALE_Y,0.98f,1.035f);
   for(ObjectAnimator a:new ObjectAnimator[]{bob,sx,sy}){a.setDuration(2400L);a.setRepeatCount(ValueAnimator.INFINITE);a.setRepeatMode(ValueAnimator.REVERSE);}
   floatAnim=new AnimatorSet();floatAnim.playTogether(bob,sx,sy);floatAnim.start();
  }
 }
 @Override protected void onDetachedFromWindow(){if(floatAnim!=null)floatAnim.cancel();super.onDetachedFromWindow();}
 private void hideChildren(android.view.ViewGroup group){for(int i=0;i<group.getChildCount();i++){View child=group.getChildAt(i);child.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);if(child instanceof android.view.ViewGroup)hideChildren((android.view.ViewGroup)child);}}
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(getContext());t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setTypeface(NativeUI.font(getContext(),bold));t.setIncludeFontPadding(false);t.setFontFeatureSettings("tnum");t.setLineSpacing(dp(2),1);return t;}
 @Override protected void onMeasure(int widthSpec,int heightSpec){boolean next=getResources().getConfiguration().fontScale>=1.3f||View.MeasureSpec.getSize(widthSpec)<dp(300);if(next!=compact){compact=next;companion.setVisibility(compact?GONE:VISIBLE);row.setMinimumHeight(dp(compact?112:96));}super.onMeasure(widthSpec,heightSpec);}
 private static void updateLabel(TextView view,String text){if(!android.text.TextUtils.equals(view.getText(),text))view.setText(text);}
 void update(JSONObject cfg){
  int done=GoalProjection.minutes(cfg,SyncClock.now()),goal=Math.max(1,cfg.optInt("goalMinutes",120));String state=done>=goal?"cheering":cfg.optBoolean("autoPaused")||cfg.optBoolean("creditPaused")?"pleading":"break".equals(cfg.optString("timerMode"))&&cfg.optBoolean("timerPresent")?"sleepy":cfg.optBoolean("timerPresent")&&!cfg.optBoolean("timerPaused")?"focusing":done>0?"fresh":"wave";
  updateLabel(amount,J.duration(done*60000L));updateLabel(target,"of "+J.duration(goal*60000L));updateLabel(remaining,done>=goal?"Daily goal complete":J.duration(Math.max(0,goal-done)*60000L)+" to your goal");updateLabel(percentage,Math.min(100,Math.round(done*100f/goal))+"%");ring.update(Math.min(1,done/(float)goal));
  if(!state.equals(pose)){try{companion.setImageBitmap(GoalWidget.face(getContext(),state));pose=state;if(NativeUI.motion(getContext())){companion.setScaleX(0.84f);companion.setScaleY(0.84f);companion.animate().scaleX(1.02f).scaleY(1.02f).setDuration(360).setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();}}catch(Exception ignored){}}
 }
 static final class Progress extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);float progress,target=-1;android.animation.ValueAnimator animation;
  Progress(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void update(float p){if(target==p)return;boolean first=target<0;target=p;if(animation!=null)animation.cancel();if(first||!isAttachedToWindow()||!NativeUI.motion(getContext())){progress=p;invalidate();return;}animation=android.animation.ValueAnimator.ofFloat(progress,p);animation.setDuration(280);animation.setInterpolator(new android.view.animation.DecelerateInterpolator());animation.addUpdateListener(a->{progress=(float)a.getAnimatedValue();invalidate();});animation.start();}
  @Override protected void onDetachedFromWindow(){if(animation!=null)animation.cancel();super.onDetachedFromWindow();}
  protected void onDraw(Canvas c){float stroke=5*getResources().getDisplayMetrics().density,r=Math.max(0,Math.min(getWidth(),getHeight())*.5f-stroke),x=getWidth()*.5f,y=getHeight()*.5f;paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(AppAppearance.line(getContext()));c.drawCircle(x,y,r,paint);paint.setColor(AppAppearance.accent(getContext()));c.drawArc(x-r,y-r,x+r,y+r,-90,360*progress,false,paint);}
 }
}
