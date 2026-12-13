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
 private final FrameLayout orbit;
 private final Progress ring;
 private final LinearLayout row;
 private String pose="";
 private boolean compact;
 private AnimatorSet floatAnim;
 private AnimatorSet absorbAnim;
 GoalHero(Context c){
  super(c);setOrientation(VERTICAL);setPadding(dp(18),dp(17),dp(18),dp(13));setBackground(NativeUI.glass(c,AppAppearance.hero(c),24,LiquidSurface.HERO));setElevation(dp(8));setFocusable(true);setClickable(true);
  row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);addView(row,new LayoutParams(-1,-2));
  LinearLayout values=new LinearLayout(c);values.setOrientation(VERTICAL);
  TextView label=label("Daily goal",12.5f,AppAppearance.muted(c),true);label.setLetterSpacing(0.03f);label.setPadding(0,0,0,dp(7));values.addView(label);
  amount=label("0h 0m",30,AppAppearance.ink(c),true);amount.setLetterSpacing(-0.02f);amount.setMaxLines(1);amount.setAutoSizeTextTypeUniformWithConfiguration(18,30,1,android.util.TypedValue.COMPLEX_UNIT_SP);values.addView(amount,new LayoutParams(-1,-2));
  target=label("of 2h 0m",13,AppAppearance.muted(c),false);target.setPadding(0,dp(5),0,0);values.addView(target);row.addView(values,new LayoutParams(0,-2,1));
  orbit=new FrameLayout(c);orbit.setClipChildren(false);orbit.setClipToPadding(false);ring=new Progress(c);orbit.addView(ring,new FrameLayout.LayoutParams(-1,-1));percentage=label("0%",15,AppAppearance.ink(c),true);percentage.setGravity(Gravity.CENTER);orbit.addView(percentage,new FrameLayout.LayoutParams(-1,-1));LayoutParams orbitLp=new LayoutParams(dp(84),dp(84));orbitLp.setMarginStart(dp(10));row.addView(orbit,orbitLp);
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
 @Override protected void onDetachedFromWindow(){
  if(floatAnim!=null)floatAnim.cancel();
  if(absorbAnim!=null){absorbAnim.cancel();absorbAnim=null;}
  companion.animate().cancel();
  super.onDetachedFromWindow();
 }
 private void hideChildren(android.view.ViewGroup group){for(int i=0;i<group.getChildCount();i++){View child=group.getChildAt(i);child.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);if(child instanceof android.view.ViewGroup)hideChildren((android.view.ViewGroup)child);}}
 private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private TextView label(String value,float size,int color,boolean bold){TextView t=new TextView(getContext());t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setTypeface(NativeUI.font(getContext(),bold));t.setIncludeFontPadding(false);t.setFontFeatureSettings("tnum");t.setLineSpacing(dp(2),1);return t;}
 @Override protected void onMeasure(int widthSpec,int heightSpec){boolean next=getResources().getConfiguration().fontScale>=1.3f||View.MeasureSpec.getSize(widthSpec)<dp(300);if(next!=compact){compact=next;companion.setVisibility(compact?GONE:VISIBLE);row.setMinimumHeight(dp(compact?112:96));}super.onMeasure(widthSpec,heightSpec);}
 private static void updateLabel(TextView view,String text){if(!android.text.TextUtils.equals(view.getText(),text))view.setText(text);}
 boolean getOrbitCenterInWindow(int[] outXY){
  if(outXY==null||outXY.length<2||orbit.getWidth()<=0||orbit.getHeight()<=0)return false;
  orbit.getLocationInWindow(outXY);
  outXY[0]+=orbit.getWidth()/2;
  outXY[1]+=orbit.getHeight()/2;
  return true;
 }
 float getOrbitRingRadiusPx(){
  return ring.ringRadius();
 }
 void triggerAuraAbsorb(boolean goalComplete){
  if(!NativeUI.motion(getContext())||!isAttachedToWindow())return;
  if(absorbAnim!=null){absorbAnim.cancel();absorbAnim=null;}
  ring.pulseAbsorb(goalComplete);
  ObjectAnimator sx=ObjectAnimator.ofFloat(orbit,View.SCALE_X,1f,1.09f,1f);
  ObjectAnimator sy=ObjectAnimator.ofFloat(orbit,View.SCALE_Y,1f,1.09f,1f);
  absorbAnim=new AnimatorSet();
  absorbAnim.playTogether(sx,sy);
  absorbAnim.setDuration(520L);
  absorbAnim.setInterpolator(new android.view.animation.OvershootInterpolator(1.8f));
  absorbAnim.addListener(new AnimatorListenerAdapter(){
   @Override public void onAnimationEnd(Animator animation){orbit.setScaleX(1f);orbit.setScaleY(1f);}
   @Override public void onAnimationCancel(Animator animation){orbit.setScaleX(1f);orbit.setScaleY(1f);}
  });
  absorbAnim.start();
 }
 void update(JSONObject cfg){
  int done=GoalProjection.minutes(cfg,SyncClock.now()),goal=Math.max(1,cfg.optInt("goalMinutes",120));String state=done>=goal?"cheering":cfg.optBoolean("autoPaused")||cfg.optBoolean("creditPaused")?"pleading":"break".equals(cfg.optString("timerMode"))&&cfg.optBoolean("timerPresent")?"sleepy":cfg.optBoolean("timerPresent")&&!cfg.optBoolean("timerPaused")?"focusing":done>0?"fresh":"wave";
  updateLabel(amount,J.duration(done*60000L));updateLabel(target,"of "+J.duration(goal*60000L));updateLabel(remaining,done>=goal?"Daily goal complete":J.duration(Math.max(0,goal-done)*60000L)+" to your goal");updateLabel(percentage,Math.min(100,Math.round(done*100f/goal))+"%");ring.update(Math.min(1,done/(float)goal));
  if(!state.equals(pose)){try{companion.setImageBitmap(GoalWidget.face(getContext(),state));pose=state;if(NativeUI.motion(getContext())){companion.setScaleX(0.84f);companion.setScaleY(0.84f);companion.animate().scaleX(1.02f).scaleY(1.02f).setDuration(360).setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();}}catch(Exception ignored){}}
 }
 static final class Progress extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint trackPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint glowPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint tipPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint bloomPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final RectF arcBounds=new RectF();
  private final Matrix sweepMatrix=new Matrix();
  private SweepGradient sweepShader,glowShader;
  private boolean shaderBuilt,shaderBw,shaderLight;
  private int lastW=-1,lastH=-1;
  float progress,target=-1,absorbGlow=0f;
  boolean absorbGold=false;
  android.animation.ValueAnimator animation,absorbAnimation;
  Progress(Context c){
   super(c);
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
   trackPaint.setStyle(Paint.Style.STROKE);
   trackPaint.setStrokeCap(Paint.Cap.ROUND);
   glowPaint.setStyle(Paint.Style.STROKE);
   glowPaint.setStrokeCap(Paint.Cap.ROUND);
   paint.setStyle(Paint.Style.STROKE);
   paint.setStrokeCap(Paint.Cap.ROUND);
   tipPaint.setStyle(Paint.Style.FILL);
   bloomPaint.setStyle(Paint.Style.STROKE);
  }
  float ringRadius(){
   float stroke=5.5f*getResources().getDisplayMetrics().density;
   return Math.max(0f,Math.min(getWidth(),getHeight())*0.5f-stroke*1.45f);
  }
  void update(float p){
   if(target==p)return;
   boolean first=target<0;
   target=p;
   if(animation!=null)animation.cancel();
   if(first||!isAttachedToWindow()||!NativeUI.motion(getContext())){progress=p;invalidate();return;}
   animation=android.animation.ValueAnimator.ofFloat(progress,p);
   animation.setDuration(320);
   animation.setInterpolator(new android.view.animation.DecelerateInterpolator());
   animation.addUpdateListener(a->{progress=(float)a.getAnimatedValue();invalidate();});
   animation.start();
  }
  void pulseAbsorb(boolean goalComplete){
   if(!NativeUI.motion(getContext())||!isAttachedToWindow())return;
   if(absorbAnimation!=null)absorbAnimation.cancel();
   absorbGold=goalComplete;
   absorbAnimation=android.animation.ValueAnimator.ofFloat(0f,1f,0f);
   absorbAnimation.setDuration(620L);
   absorbAnimation.setInterpolator(new android.view.animation.DecelerateInterpolator());
   absorbAnimation.addUpdateListener(a->{absorbGlow=(float)a.getAnimatedValue();invalidate();});
   absorbAnimation.start();
  }
  @Override protected void onDetachedFromWindow(){
   if(animation!=null)animation.cancel();
   if(absorbAnimation!=null){absorbAnimation.cancel();absorbAnimation=null;}
   absorbGlow=0f;
   super.onDetachedFromWindow();
  }
  private void ensureShaders(int w,int h,boolean bw,boolean light){
   if(shaderBuilt&&w==lastW&&h==lastH&&bw==shaderBw&&light==shaderLight)return;
   lastW=w;lastH=h;shaderBw=bw;shaderLight=light;shaderBuilt=true;
   float cx=w*0.5f,cy=h*0.5f;
   int[] ringColors=bw
    ?new int[]{0xffa1a1aa,0xffe4e4e7,0xffffffff,0xffe4e4e7,0xffa1a1aa}
    :light
     ?new int[]{0xff007aff,0xff0ea5e9,0xff10b981,0xff6366f1,0xff007aff}
     :new int[]{0xff38bdf8,0xff34d399,0xffa78bfa,0xff67e8f9,0xff38bdf8};
   int[] glowColors=new int[ringColors.length];
   for(int i=0;i<ringColors.length;i++)glowColors[i]=(ringColors[i]&0x00ffffff)|0x48000000;
   float[] pos={0f,0.28f,0.58f,0.84f,1f};
   sweepMatrix.setRotate(-90f,cx,cy);
   sweepShader=new SweepGradient(cx,cy,ringColors,pos);
   sweepShader.setLocalMatrix(sweepMatrix);
   glowShader=new SweepGradient(cx,cy,glowColors,pos);
   glowShader.setLocalMatrix(sweepMatrix);
  }
  @Override protected void onDraw(Canvas c){
   int w=getWidth(),h=getHeight();
   if(w<=0||h<=0)return;
   Context ctx=getContext();
   boolean bw=AppAppearance.bw(ctx),light=AppAppearance.light(ctx),reduce=AppAppearance.reduceTransparency(ctx);
   ensureShaders(w,h,bw,light);
   float density=getResources().getDisplayMetrics().density;
   float stroke=5.5f*density;
   float r=Math.max(0f,Math.min(w,h)*0.5f-stroke*1.45f);
   float cx=w*0.5f,cy=h*0.5f;
   arcBounds.set(cx-r,cy-r,cx+r,cy+r);

   trackPaint.setStrokeWidth(stroke);
   int trackColor=AppAppearance.line(ctx);
   trackPaint.setColor(reduce?trackColor:(bw?0x33ffffff:light?0x26005fcc:0x3074b8ff));
   c.drawCircle(cx,cy,r,trackPaint);

   float clamped=Math.max(0f,Math.min(1f,progress));
   if(clamped>0.001f){
    float sweep=360f*clamped;
    if(!reduce){
     glowPaint.setShader(glowShader);
     glowPaint.setStrokeWidth(stroke*(2.15f+0.7f*absorbGlow));
     glowPaint.setAlpha(Math.min(255,Math.round(255f*(0.72f+0.28f*absorbGlow))));
     c.drawArc(arcBounds,-90f,sweep,false,glowPaint);
    }
    paint.setShader(sweepShader);
    paint.setStrokeWidth(stroke);
    c.drawArc(arcBounds,-90f,sweep,false,paint);

    double rad=Math.toRadians(-90.0+sweep);
    float tipX=cx+r*(float)Math.cos(rad),tipY=cy+r*(float)Math.sin(rad);
    if(!reduce){
     tipPaint.setColor(bw?0x66ffffff:light?0x550ea5e9:0x7767e8f9);
     tipPaint.setAlpha(Math.min(255,Math.round((95f+120f*absorbGlow))));
     c.drawCircle(tipX,tipY,stroke*(0.92f+0.2f*absorbGlow),tipPaint);
    }
    tipPaint.setColor(0xffffffff);
    tipPaint.setAlpha(bw?230:205);
    c.drawCircle(tipX,tipY,stroke*0.36f,tipPaint);
   }

   if(absorbGlow>0.005f){
    int bloomRgb=bw?0x00ffffff:(absorbGold?0x00fbbf24:(light?0x000ea5e9:0x0034d399));
    int ba=Math.min(255,Math.round((reduce?220f:175f)*absorbGlow));
    bloomPaint.setColor(bloomRgb|(ba<<24));
    bloomPaint.setStrokeWidth(stroke*(reduce?0.7f:1.15f));
    float br=r+(reduce?0f:(1f-absorbGlow)*3f*density);
    c.drawCircle(cx,cy,br,bloomPaint);
   }
  }
 }
}
