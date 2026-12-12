package com.dhyan.regain.v4;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;

/** Drag behavior adapted from Kyant0/AndroidLiquidGlass LiquidBottomTabs,
 * Apache-2.0 (see bundled license). Reimplemented for Android Views.
 * Persistent native navigation. Only the selection lens moves; text and hit targets stay fixed. */
final class GlassDock extends LinearLayout {
 interface Listener { void select(String page); }
 static final String[] PAGES={"Today","Blocking","Planner","Activity","Settings"};
 static int direction(String previous,String next){
  int a=-1,b=-1;
  for(int i=0;i<PAGES.length;i++){if(PAGES[i].equals(previous))a=i;if(PAGES[i].equals(next))b=i;}
  return a<0||b<0?0:Integer.compare(b,a);
 }
 private final Drawable lens;
 private DockBackdrop backdrop;
 private Shader sample;
 private final Listener listener;
 private final int slop;
 private boolean candidate,dragging;
 private float startX,startY;
 private final TextView[] labels=new TextView[5];
 private final NativeUI.Icon[] icons=new NativeUI.Icon[5];
 private ValueAnimator animator;
 private int selected=-1;
 private float position,stretch;
 GlassDock(Context c,Listener listener){
  super(c);this.listener=listener;slop=ViewConfiguration.get(c).getScaledTouchSlop();setBaselineAligned(false);setPadding(dp(5),dp(5),dp(5),dp(5));setWillNotDraw(false);
  setBackground(NativeUI.glass(c,AppAppearance.bw(c)?0xff0c0c0c:AppAppearance.light(c)?0xffe9f2fe:0xff253b55,29,LiquidSurface.DOCK));setElevation(dp(5));
  lens=NativeUI.glass(c,AppAppearance.bw(c)?0xffffffff:AppAppearance.selected(c),28,LiquidSurface.CAPSULE);lens.setCallback(this);
  float scale=c.getResources().getConfiguration().fontScale;
  for(int i=0;i<PAGES.length;i++){
   final String page=PAGES[i];LinearLayout tab=new LinearLayout(c);tab.setOrientation(VERTICAL);tab.setGravity(17);tab.setPadding(dp(2),dp(5),dp(2),dp(4));
   tab.setBackground(NativeUI.flatRipple(c,0x00ffffff,23));tab.setContentDescription(page);tab.setFocusable(true);tab.setClickable(true);tab.setMinimumHeight(dp(56));
   tab.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(Button.class.getName());info.setSelected(host.isSelected());}});
   icons[i]=new NativeUI.Icon(c,page,AppAppearance.muted(c));tab.addView(icons[i],new LayoutParams(dp(23),dp(23)));
   labels[i]=new TextView(c);labels[i].setText(scale>=1.3f?new String[]{scale>=1.8f?"Now":"Today","Block","Plan","Usage","More"}[i]:page);labels[i].setTextSize(scale>=1.3f?10:11);labels[i].setPadding(0,dp(4),0,0);labels[i].setGravity(17);labels[i].setMaxLines(1);labels[i].setEllipsize(android.text.TextUtils.TruncateAt.END);labels[i].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);tab.addView(labels[i],new LayoutParams(-1,-2));
   addView(tab,new LayoutParams(0,-2,1));tab.setOnClickListener(v->{if(v.isSelected())return;v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);listener.select(page);});
  }
 }
 void sample(View page){backdrop=new DockBackdrop(this,page);addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->refreshBackdrop());}
 void finishMotion(){if(animator!=null)animator.cancel();position=Math.max(0,selected);stretch=0;invalidate();}
 void refreshBackdrop(){if(backdrop!=null)backdrop.update();}
 void setBackdrop(Shader shader){sample=shader;if(getBackground() instanceof LiquidSurface)((LiquidSurface)getBackground()).setBackdrop(shader);}
 private int dp(float n){return NativeUI.dp(getContext(),n);}
 void select(String page){
  int next=0;for(int i=0;i<PAGES.length;i++)if(PAGES[i].equals(page))next=i;
  if(selected==next)return;
  boolean animate=selected>=0;selected=next;
  for(int i=0;i<5;i++){boolean active=i==next;int color=AppAppearance.bw(getContext())?(active?0xff000000:0xffffffff):(active?AppAppearance.accent(getContext()):AppAppearance.ink(getContext()));getChildAt(i).setSelected(active);labels[i].setTextColor(color);labels[i].setTypeface(NativeUI.font(getContext(),active));icons[i].setColor(color);if(active&&animate&&NativeUI.motion(getContext())){icons[i].setScaleX(0.78f);icons[i].setScaleY(0.78f);icons[i].animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();}}
  settle(next,animate);
 }
 private void settle(int next,boolean animate){
  if(animator!=null)animator.cancel();
  if(animate&&isLaidOut()&&NativeUI.motion(getContext())){animator=ValueAnimator.ofFloat(position,next);animator.setDuration(240);animator.setInterpolator(new android.view.animation.PathInterpolator(.2f,.8f,.2f,1));animator.addUpdateListener(a->{position=(float)a.getAnimatedValue();stretch=(float)Math.sin(Math.PI*a.getAnimatedFraction());invalidate();});animator.start();}else{position=next;stretch=0;invalidate();}
 }
 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    candidate=false;dragging=false;startX=e.getX();startY=e.getY();
    if(selected>=0){View tab=getChildAt(selected);candidate=startX>=tab.getLeft()&&startX<tab.getRight();}
    break;
   case MotionEvent.ACTION_MOVE:
    if(candidate){
     float dx=Math.abs(e.getX()-startX),dy=Math.abs(e.getY()-startY);
     if(dy>slop&&dy>dx)candidate=false;
     else if(dx>slop&&dx>dy){if(animator!=null)animator.cancel();dragging=true;dragTo(e.getX());return true;}
    }
    break;
   case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_UP:case MotionEvent.ACTION_POINTER_DOWN:candidate=false;break;
  }
  return super.onInterceptTouchEvent(e);
 }
 private void dragTo(float x){
  View first=getChildAt(0),last=getChildAt(PAGES.length-1);
  float left=(first.getLeft()+first.getRight())*.5f,end=(last.getLeft()+last.getRight())*.5f;
  if(left==end)return;
  position=Math.max(0,Math.min(PAGES.length-1,(PAGES.length-1)*(x-left)/(end-left)));
  stretch=NativeUI.motion(getContext())?.7f:0;invalidate();
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  if(!dragging)return super.onTouchEvent(e);
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_MOVE:dragTo(e.getX());break;
   case MotionEvent.ACTION_UP:
    dragTo(e.getX());int next=Math.round(position);dragging=false;candidate=false;
    if(next!=selected){performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);listener.select(PAGES[next]);}else settle(selected,true);
    break;
   case MotionEvent.ACTION_CANCEL:case MotionEvent.ACTION_POINTER_DOWN:
    dragging=false;candidate=false;settle(selected,true);break;
  }
  return true;
 }
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(selected<0||getChildCount()<5)return;float at=Math.max(0,Math.min(4,position));int left=(int)at,right=Math.min(4,left+1);View a=getChildAt(left),b=getChildAt(right);float f=at-left;int x=Math.round(a.getLeft()+(b.getLeft()-a.getLeft())*f),w=Math.round(a.getWidth()+(b.getWidth()-a.getWidth())*f);int spread=Math.round(w*.075f*stretch),inset=Math.round(dp(2)*stretch);lens.setBounds(Math.max(getPaddingLeft(),x-spread),getPaddingTop()+inset,Math.min(getWidth()-getPaddingRight(),x+w+spread),getHeight()-getPaddingBottom()-inset);if(lens instanceof LiquidSurface)((LiquidSurface)lens).sampleBackdrop(sample,lens.getBounds().left,lens.getBounds().top);lens.draw(canvas);}
 @Override protected boolean verifyDrawable(Drawable d){return d==lens||super.verifyDrawable(d);}
 @Override protected void onDetachedFromWindow(){if(animator!=null)animator.cancel();position=Math.max(0,selected);stretch=0;if(backdrop!=null)backdrop.stop();super.onDetachedFromWindow();}
}
