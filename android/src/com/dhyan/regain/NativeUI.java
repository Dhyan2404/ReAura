package com.dhyan.regain.v4;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.view.*;
import android.provider.Settings;

/** Native drawing system shared by the app, blocking surface and floating timer. */
final class NativeUI {
 static final int INK=0xfff4f6fb, MUTED=0xffb5bfd0, VIOLET=0xffd8d4f3,
   LIME=0xffbaf587, GROUND=0xff10131c, LINE=0x33ffffff;
 private static Typeface regular,semibold;
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static Typeface font(Context c,boolean bold){
  if(regular==null)try{regular=Typeface.createFromAsset(c.getAssets(),"media/Inter-Regular.ttf");semibold=Typeface.createFromAsset(c.getAssets(),"media/Inter-SemiBold.ttf");}catch(Exception e){regular=Typeface.create("sans-serif",Typeface.NORMAL);semibold=Typeface.create("sans-serif-medium",Typeface.NORMAL);}
  return bold?semibold:regular;
 }
 static GradientDrawable bg(int color,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius*android.content.res.Resources.getSystem().getDisplayMetrics().density);return d;}
 static Drawable surface(Context c,int color,float radius){return tactileCard(c,radius);}
 /** Elevated tactile satin surface with physical 3D rim depth and top edge catchlight (distinct from glass dock/hero). */
 static Drawable tactileCard(Context c,float radius){
  boolean light=AppAppearance.light(c),bw=AppAppearance.bw(c);
  float r=radius*c.getResources().getDisplayMetrics().density;
  int lipColor=bw?0xff030305:light?0xffc6d4ea:0xff070d16;
  int top=bw?0xff1a1c26:light?0xffffffff:0xff212f46;
  int bot=bw?0xff0c0e13:light?0xfff0f5fd:0xff121b2b;
  int rim=bw?0xff323644:light?0xffdfe8f8:0xff334866;
  GradientDrawable lip=new GradientDrawable();lip.setColor(lipColor);lip.setCornerRadius(r);
  GradientDrawable face=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bot});
  face.setCornerRadius(r);face.setStroke(dp(c,1),rim);
  LayerDrawable layers=new LayerDrawable(new Drawable[]{lip,face});
  layers.setLayerInset(1,0,0,0,dp(c,3));
  return layers;
 }
 /** Subtle nested elevated/well container inside cards (e.g., stamp tiles & sub-panels). */
 static Drawable wellCard(Context c,float radius){
  boolean light=AppAppearance.light(c),bw=AppAppearance.bw(c);
  GradientDrawable d=bg(bw?0xff121318:light?0xffeef4fc:0xff142235,radius);
  d.setStroke(dp(c,1),bw?0xff2a2d36:light?0xffd3e1f4:0xff2c405c);
  return d;
 }
 /** Attaches tactile press recoil (scale 0.968 + 1.5dp drop, Overshoot rebound) without blocking OnClickListener. */
 static void attachPressDepth(View v){
  if(v==null)return;
  v.setOnTouchListener((view,ev)->{
   if(!motion(view.getContext()))return false;
   int a=ev.getActionMasked();
   if(a==MotionEvent.ACTION_DOWN){
    view.animate().cancel();
    view.animate().scaleX(0.968f).scaleY(0.968f).translationY(dp(view.getContext(),1.5f)).setDuration(85).start();
   }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
    view.animate().cancel();
    view.animate().scaleX(1f).scaleY(1f).translationY(0f).setDuration(190).setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();
   }
   return false;
  });
 }
 static Drawable solidHeroGradient(Context c){
  boolean light=AppAppearance.light(c),bw=AppAppearance.bw(c);
  float r=24*c.getResources().getDisplayMetrics().density;
  GradientDrawable lip=new GradientDrawable();lip.setColor(bw?0xff030907:light?0xffbad8cb:0xff06120f);lip.setCornerRadius(r);
  GradientDrawable face=new GradientDrawable(GradientDrawable.Orientation.TL_BR,bw?new int[]{0xff0e2920,0xff0e131b,0xff090b10}:light?new int[]{0xffe1f6ec,0xffedf6ff}:new int[]{0xff12362b,0xff14253d,0xff0f1826});
  face.setCornerRadius(r);face.setStroke(dp(c,1.2f),bw?0xff235241:light?0xffb5decb:0xff2b5c4d);
  LayerDrawable layers=new LayerDrawable(new Drawable[]{lip,face});
  layers.setLayerInset(1,0,0,0,dp(c,3));
  return layers;
 }
 static Drawable solidDockGradient(Context c,float radius){
  boolean light=AppAppearance.light(c),bw=AppAppearance.bw(c);
  float r=radius*c.getResources().getDisplayMetrics().density;
  GradientDrawable gd=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,bw?new int[]{0xff181a22,0xff0b0c10}:light?new int[]{0xffffffff,0xffeaf1fb}:new int[]{0xff1d2c42,0xff111b2a});
  gd.setCornerRadius(r);gd.setStroke(dp(c,1),bw?0xff343846:light?0xffd0deef:0xff344a68);
  return gd;
 }
 static Drawable glass(Context c,int color,float radius,int kind){
  if((kind==LiquidSurface.CARD||kind==LiquidSurface.HERO)&&!(c instanceof MainActivity))return materialPanel(c,color,radius,kind==LiquidSurface.HERO?223:234);
  if(kind==LiquidSurface.CARD)return tactileCard(c,radius);
  return AppAppearance.reduceTransparency(c)?panel(c,color,radius):new LiquidSurface(c,color,radius,kind);
 }
 static Drawable materialPanel(Context c,int color,float radius,int opacity){return panel(c,AppAppearance.reduceTransparency(c)?color:(color&0xffffff)|(opacity<<24),radius);}
 /** Raised 3D tactile push-button with physical bottom lip & focus states. */
 static Drawable liquidButton(Context c,boolean primary){
  boolean light=AppAppearance.light(c),bw=AppAppearance.bw(c);
  int tint=bw?(primary?0xffffffff:0xff181a20):primary?(light?0xff0058bd:0xff83c3ff):(light?0xffe9f3ff:0xff223650);
  int lipColor=bw?(primary?0xffa8aeb8:0xff07080a):primary?(light?0xff003e88:0xff4488d1):(light?0xffbfd0e6:0xff111e2f);
  float r=22*c.getResources().getDisplayMetrics().density;
  StateListDrawable layers=new StateListDrawable();
  Drawable off=panel(c,AppAppearance.well(c),22);
  layers.addState(new int[]{-android.R.attr.state_enabled},off);
  GradientDrawable focus=bg(tint,22);focus.setStroke(dp(c,2),bw?Color.WHITE:primary?(light?Color.WHITE:0xff112747):AppAppearance.accent(c));
  layers.addState(new int[]{android.R.attr.state_focused},focus);
  GradientDrawable lip=new GradientDrawable();lip.setColor(lipColor);lip.setCornerRadius(r);
  GradientDrawable top=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{tint,bw&&!primary?0xff121318:tint});
  top.setCornerRadius(r);top.setStroke(dp(c,1),bw?(primary?0xffffffff:0xff303440):(primary?0x55ffffff:0x28ffffff));
  LayerDrawable raised=new LayerDrawable(new Drawable[]{lip,top});
  raised.setLayerInset(1,0,0,0,dp(c,3));
  layers.addState(new int[]{},raised);
  return new RippleDrawable(ColorStateList.valueOf(light?0x1fffffff:0x28ffffff),layers,bg(Color.WHITE,22));
 }
 static String formatTime(Context c,String hhmm){
  if(hhmm==null||!hhmm.matches("\\d{1,2}:\\d{2}"))return hhmm==null?"":hhmm;
  String[] p=hhmm.split(":");int h=Math.min(23,Math.max(0,Integer.parseInt(p[0]))),m=Math.min(59,Math.max(0,Integer.parseInt(p[1])));
  if(AppAppearance.is24h(c))return String.format(java.util.Locale.US,"%02d:%02d",h,m);
  String ampm=h>=12?"PM":"AM";int h12=h%12==0?12:h%12;
  return String.format(java.util.Locale.US,"%d:%02d %s",h12,m,ampm);
 }
 static Drawable selection(Context c,int color,float radius){
  StateListDrawable states=new StateListDrawable();GradientDrawable focused=bg(color,radius);focused.setStroke(dp(c,2),AppAppearance.accent(c));states.addState(new int[]{android.R.attr.state_focused},focused);states.addState(new int[]{},glass(c,color,radius,LiquidSurface.CONTROL));
  return new RippleDrawable(ColorStateList.valueOf(AppAppearance.light(c)?0x22005fcc:0x3074b8ff),states,bg(-1,radius));
 }
 static Drawable panel(Context c,int color,float radius){GradientDrawable d=bg(color,radius);d.setStroke(dp(c,1),AppAppearance.line(c));return d;}

 static Drawable ripple(Context c,int color,float radius){return new RippleDrawable(ColorStateList.valueOf(color==VIOLET?0x35ffffff:0x146d53d7),surface(c,color,radius),bg(-1,radius));}
 /** Small controls sit above the glass; no additional runtime shader per button. */
 static Drawable flatRipple(Context c,int color,float radius){
  boolean light=AppAppearance.light(c);StateListDrawable states=new StateListDrawable();
  GradientDrawable focus=bg(AppAppearance.selected(c),radius);focus.setStroke(dp(c,2),AppAppearance.accent(c));
  states.addState(new int[]{android.R.attr.state_focused},focus);
  GradientDrawable base=bg(color,radius);
  states.addState(new int[]{},base);
  return new RippleDrawable(ColorStateList.valueOf(light?0x221262af:0x30afd1fc),states,bg(-1,radius));
 }
 static ColorStateList buttonInk(Context c,int color){return new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{AppAppearance.light(c)?0xff858899:0xff7d8393,color});}
 static android.widget.CheckBox check(Context c){android.widget.CheckBox box=new android.widget.CheckBox(c);box.setButtonTintList(null);box.setButtonDrawable(new InsetDrawable(new GlassControl(c,GlassControl.CHECK),0,0,dp(c,8),0));box.setMinHeight(dp(c,48));box.setCompoundDrawablePadding(dp(c,10));return box;}
 static void glassSwitch(android.widget.Switch sw){sw.setThumbTintList(null);sw.setTrackTintList(null);sw.setSplitTrack(false);sw.setShowText(false);sw.setThumbDrawable(new GlassControl(sw.getContext(),GlassControl.THUMB));sw.setTrackDrawable(new GlassControl(sw.getContext(),GlassControl.TRACK));sw.setSwitchMinWidth(dp(sw.getContext(),50));sw.setMinHeight(dp(sw.getContext(),48));}
 static boolean motion(Context c){return c.getSharedPreferences("appearance",0).getBoolean("animations",true)&&Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)>0;}
 static void enter(View v){if(!motion(v.getContext()))return;v.setAlpha(0);v.setTranslationY(dp(v.getContext(),10));v.animate().alpha(1).translationY(0).setDuration(220).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
 /** Match the page arrival to the selected transition style ("spring", "fade", or "none"). */
 static void slideTab(View view,int direction,Runnable settled){
  String style=AppAppearance.transitionStyle(view.getContext());
  if(direction==0||"none".equals(style)||!motion(view.getContext()))return;
  if("fade".equals(style)){
   view.setTranslationX(0);view.setAlpha(0f);view.setScaleX(.98f);view.setScaleY(.98f);
   view.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200)
    .setInterpolator(new android.view.animation.DecelerateInterpolator())
    .withEndAction(settled).start();
   return;
  }
  int rtl=view.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL?-1:1;
  view.setTranslationX(direction*rtl*dp(view.getContext(),16));view.setAlpha(.92f);
  view.animate().translationX(0).alpha(1).setDuration(145)
   .setInterpolator(new android.view.animation.DecelerateInterpolator(1.3f))
   .withEndAction(settled).start();
 }
 static class Scene extends Drawable {
  final Paint p=new Paint(3);final boolean light,solid,bw;private final Shader[] orbs=new Shader[3];
  private Context hostCtx;
  private static final int[] LIGHT={0xffa9d0ff,0xffc2ddff,0xffd4e7ff},DARK={0xff183d68,0xff173052,0xff1d4168},BW={0xff141414,0xff0f0f0f,0xff181818},AURORA={0xff0f5242,0xff13405c,0xff18634a},SUNSET={0xff5e2818,0xff471e38,0xff703f19};
  private float cachedW=-1,cachedH,cachedBlur;
  Scene(){this(false,false,false);}Scene(boolean light){this(light,false,false);}Scene(boolean light,boolean solid){this(light,solid,false);}Scene(boolean light,boolean solid,boolean bw){this.light=light;this.solid=solid;this.bw=bw;}
  Scene(Context c){this(AppAppearance.light(c),AppAppearance.reduceTransparency(c),AppAppearance.bw(c));this.hostCtx=c;}
  public void draw(Canvas c){Rect b=getBounds();c.save();c.translate(b.left,b.top);paint(c,b.width(),b.height(),0);c.restore();}
  void paint(Canvas c,float w,float h,float blur){
   String preset=hostCtx==null?"none":AppAppearance.bgPreset(hostCtx);
   int bgOp=hostCtx==null?100:AppAppearance.bgOpacity(hostCtx);
   Bitmap bmp=hostCtx==null?null:AppAppearance.bgBitmap(hostCtx);
   if(bmp!=null&&w>0&&h>0){
    p.setAlpha(255);
    p.setColor(bw?0xff000000:light?0xffeff5ff:0xff0a1424);c.drawRect(0,0,w,h,p);
    if(bgOp>0){
     float sc=Math.max(w/bmp.getWidth(),h/bmp.getHeight());
     float dx=(w-bmp.getWidth()*sc)*.5f,dy=(h-bmp.getHeight()*sc)*.5f;
     Matrix m=new Matrix();m.setScale(sc,sc);m.postTranslate(dx,dy);
     p.setAlpha(Math.round((bgOp/100f)*255f));
     c.drawBitmap(bmp,m,p);
     p.setAlpha(255);
    }
    int dimAlpha=Math.round((AppAppearance.bgDim(hostCtx)/100f)*255f);
    p.setColor(Color.argb(dimAlpha,light?245:0,light?247:0,light?252:0));
    c.drawRect(0,0,w,h,p);
    return;
   }
   boolean aurora="aurora".equals(preset),sunset="sunset".equals(preset);
   int[] colors=aurora?AURORA:sunset?SUNSET:bw?BW:light?LIGHT:DARK;
   p.setAlpha(255);
   p.setColor(aurora?0xff020d0b:sunset?0xff0f0908:bw?0xff000000:light?0xffeff5ff:0xff0a1424);c.drawRect(0,0,w,h,p);
   if(solid||(bw&&!aurora&&!sunset)||w<=0||h<=0)return;
   if((aurora||sunset)&&bgOp<100)p.setAlpha(Math.round((bgOp/100f)*255f));
   boolean update=blur>0&&(w!=cachedW||h!=cachedH||blur!=cachedBlur);
   orb(c,0,w*.99f,h*.19f,w*.68f,blur,colors[0],update);
   orb(c,1,w*.11f,h*.91f,w*.72f,blur,colors[1],update);
   orb(c,2,w*1.16f,h*.97f,w*.49f,blur,colors[2],update);
   if(update){cachedW=w;cachedH=h;cachedBlur=blur;}
  }
  private void orb(Canvas c,int i,float x,float y,float r,float blur,int color,boolean update){
   if(blur<=0){p.setColor(color);c.drawCircle(x,y,r,p);return;}
   float extent=r+blur;
   if(update)orbs[i]=new RadialGradient(x,y,extent,new int[]{color,color,(color&0xffffff)|0x80000000,color&0xffffff},new float[]{0,Math.max(0,(r-blur)/extent),r/extent,1},Shader.TileMode.CLAMP);
   p.setColor(Color.WHITE);p.setShader(orbs[i]);c.drawCircle(x,y,extent,p);p.setShader(null);
  }
  public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.OPAQUE;}
 }
 static class Scene33 {
  static Object create(){return new RuntimeShader("uniform float2 sceneSize;"+LiquidSurface.SCENE+"half4 main(float2 p){return half4(scene(p,sceneSize,0.),1.);}");}
  static void draw(Object value,Canvas c,Paint p,Rect b,boolean light){RuntimeShader shader=(RuntimeShader)value;shader.setFloatUniform("lightMode",light?1f:0f);shader.setFloatUniform("sceneSize",Math.max(1,b.width()),Math.max(1,b.height()));p.setShader(shader);c.drawRect(b,p);p.setShader(null);}
 }
 static final class FocusRing extends View {
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final boolean light;
  private final float[] ticks=new float[60*4];
  private Shader lens,sweep,rim;
  private float progress=1f;
  FocusRing(Context c){
   super(c);
   light=AppAppearance.light(c);
   setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
  }
  void update(float value){
   float next=Math.max(0,Math.min(1,value));
   if(Math.abs(next-progress)<.00001f)return;
   progress=next;
   invalidate();
  }
  float getProgress(){return progress;}
  @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
   float x=w*.5f,y=h*.5f,r=Math.min(x,y);
   if(r<=0)return;
   lens=new RadialGradient(x-r*.45f,y-r*.85f,r*1.85f,
     light?new int[]{0xddffffff,0x226a97f0,0x08ffffff}:new int[]{0x44cceaff,0x137386c0,0x07111222},null,Shader.TileMode.CLAMP);
   rim=new LinearGradient(x-r,y-r,x+r,y+r,new int[]{0xdaffffff,0x14ffffff,0x70addfff},null,Shader.TileMode.CLAMP);
   sweep=new SweepGradient(x,y,light?new int[]{0xff5440bb,0xff1f65c5,0xff00808b,0xff5440bb}
     :new int[]{0xffbca9ff,0xffa6ceff,0xff76edfb,0xffbca9ff},null);
   for(int i=0;i<60;i++){
    double angle=i*Math.PI/30;
    float dx=(float)Math.cos(angle)*r,dy=(float)Math.sin(angle)*r;
    float inner=i%5==0?.775f:.81f;
    ticks[i*4]=x+dx*inner;ticks[i*4+1]=y+dy*inner;
    ticks[i*4+2]=x+dx*.835f;ticks[i*4+3]=y+dy*.835f;
   }
  }
  @Override protected void onDraw(Canvas canvas){
   float x=getWidth()*.5f,y=getHeight()*.5f,r=Math.min(x,y);
   float track=r*.902f;
   paint.setStyle(Paint.Style.FILL);paint.setShader(lens);
   canvas.drawCircle(x,y,r*.975f,paint);
   paint.setStyle(Paint.Style.STROKE);paint.setStrokeCap(Paint.Cap.ROUND);
   paint.setStrokeWidth(r*.009f);paint.setShader(rim);
   canvas.drawCircle(x,y,r*.975f,paint);
   paint.setShader(null);paint.setColor(light?0x8535517e:0x94e5f6ff);
   canvas.drawLines(ticks,paint);
   paint.setStrokeWidth(r*.033f);paint.setColor(light?0x24214178:0x2effffff);
   canvas.drawCircle(x,y,track,paint);
   paint.setShader(sweep);
   canvas.drawArc(x-track,y-track,x+track,y+track,-90,360*progress,false,paint);
   paint.setShader(null);paint.setStyle(Paint.Style.FILL);
   double angle=progress*2*Math.PI;
   float px=x+track*(float)Math.sin(angle),py=y-track*(float)Math.cos(angle);
   paint.setColor(0x4b7adaff);canvas.drawCircle(px,py,r*.073f,paint);
   paint.setColor(light?0xff2169d2:0xff72ecff);canvas.drawCircle(px,py,r*.045f,paint);
   paint.setColor(Color.WHITE);canvas.drawCircle(px,py,r*.031f,paint);
  }
 }
 static class Icon extends View {
  final Paint p=new Paint(3);final String kind;int color;
  Icon(Context c,String kind,int color){super(c);this.kind=kind;this.color=color;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  void setColor(int value){if(color!=value){color=value;invalidate();}}
  protected void onDraw(Canvas c){super.onDraw(c);c.save();float size=Math.min(getWidth(),getHeight());c.translate((getWidth()-size)/2,(getHeight()-size)/2);c.scale(size/24,size/24);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);Path a=new Path();
   if(kind.equals("Today")){a.moveTo(3,11);a.lineTo(12,3);a.lineTo(21,11);a.moveTo(5,10);a.lineTo(5,21);a.lineTo(10,21);a.lineTo(10,15);a.lineTo(14,15);a.lineTo(14,21);a.lineTo(19,21);a.lineTo(19,10);c.drawPath(a,p);}
   else if(kind.equals("Tests")){c.drawRoundRect(5,4,19,21,3,3,p);c.drawLine(9,4,15,4,p);a.moveTo(8,12);a.lineTo(11,15);a.lineTo(16,9);c.drawPath(a,p);c.drawLine(8,17,16,17,p);}
   else if(kind.equals("Blocking")){a.moveTo(12,3);a.lineTo(20,6);a.lineTo(19,14);a.quadTo(17,19,12,22);a.quadTo(6,19,5,14);a.lineTo(4,6);a.close();c.drawPath(a,p);a.reset();a.moveTo(8,12);a.lineTo(11,15);a.lineTo(16,9);c.drawPath(a,p);}
   else if(kind.equals("Planner")){c.drawRoundRect(3,5,21,21,4,4,p);c.drawLine(3,10,21,10,p);c.drawLine(8,3,8,7,p);c.drawLine(16,3,16,7,p);c.drawLine(8,14,10,14,p);c.drawLine(14,14,16,14,p);c.drawLine(8,18,10,18,p);}
   else if(kind.equals("Activity")){c.drawLine(5,20,5,13,p);c.drawLine(12,20,12,5,p);c.drawLine(19,20,19,9,p);c.drawCircle(5,8,1,p);}
   else if(kind.equals("Settings")){c.drawLine(4,7,20,7,p);c.drawLine(4,17,20,17,p);p.setStyle(Paint.Style.FILL);p.setColor(AppAppearance.ground(getContext()));c.drawCircle(9,7,3,p);c.drawCircle(16,17,3,p);p.setColor(color);p.setStyle(Paint.Style.STROKE);c.drawCircle(9,7,3,p);c.drawCircle(16,17,3,p);}
   else if(kind.equals("appearance")){c.drawCircle(12,12,8.5f,p);p.setStyle(Paint.Style.FILL);c.drawCircle(9,10,1.3f,p);c.drawCircle(14.5f,9.5f,1.3f,p);c.drawCircle(9.5f,14.5f,1.3f,p);p.setStyle(Paint.Style.STROKE);c.drawCircle(15,15,2.2f,p);}
   else if(kind.equals("study")){c.drawCircle(12,12,8.5f,p);a.moveTo(12,7.5f);a.lineTo(12,12);a.lineTo(15.2f,14);c.drawPath(a,p);}
   else if(kind.equals("stamps")){c.drawCircle(12,11,6.5f,p);a.moveTo(9,16.5f);a.lineTo(8,21.5f);a.lineTo(12,19.5f);a.lineTo(16,21.5f);a.lineTo(15,16.5f);c.drawPath(a,p);}
   else if(kind.equals("cloud")){a.moveTo(6.5f,18);a.lineTo(17.5f,18);a.quadTo(21,18,21,14.5f);a.quadTo(21,11.2f,17.8f,10.8f);a.quadTo(16.8f,6,12,6);a.quadTo(7.5f,6,6.8f,10.2f);a.quadTo(3.5f,10.8f,3.5f,14.2f);a.quadTo(3.5f,18,6.5f,18);c.drawPath(a,p);}
   else if(kind.equals("about")){c.drawCircle(12,12,8.5f,p);c.drawLine(12,11.2f,12,16.2f,p);p.setStyle(Paint.Style.FILL);c.drawCircle(12,8.2f,1.1f,p);p.setStyle(Paint.Style.STROKE);}
   else if(kind.equals("update")){a.moveTo(12,4);a.lineTo(12,14.5f);a.moveTo(8,10.5f);a.lineTo(12,14.8f);a.lineTo(16,10.5f);a.moveTo(5,18.5f);a.lineTo(19,18.5f);c.drawPath(a,p);}
   else if(kind.equals("play")){a.moveTo(9,5);a.lineTo(19,12);a.lineTo(9,19);a.close();c.drawPath(a,p);}
   else {c.drawCircle(12,12,8,p);c.drawLine(12,8,12,16,p);c.drawLine(8,12,16,12,p);}c.restore();
  }
 }
 static void attach3DCoinSpin(View v){
  if(v==null)return;
  v.setCameraDistance(8000f);
  v.setOnClickListener(view->{
   view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
   view.animate().cancel();
   view.animate().rotationYBy(360f).scaleX(1.07f).scaleY(1.07f).setDuration(460).withEndAction(()->
    view.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
   ).start();
  });
 }
 static class Medal extends View {
  final Paint p=new Paint(3);final int hours;final boolean earned;
  Medal(Context c,int h,boolean e){super(c);hours=h;earned=e;setContentDescription(h+" focused hours · "+(e?"earned":"locked"));setCameraDistance(8000f);}
  protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),r=Math.min(w,h)*.33f,x=w/2,y=h*.43f;
   float depth=dp(getContext(),4.5f);
   // Soft contact shadow + 3D extruded metallic coin side thickness
   p.setColor(0x3a000000);c.drawOval(x-r*1.04f,y+r*.88f,x+r*1.04f,y+r*1.18f,p);
   Path ribbon=new Path();ribbon.moveTo(x-r*.62f,y);ribbon.lineTo(x-r*.86f,y+r*1.20f);ribbon.lineTo(x-r*.32f,y+r*.96f);ribbon.lineTo(x,y+r*1.30f);ribbon.lineTo(x+r*.22f,y);ribbon.close();p.setColor(earned?(hours>=100?0xff10b981:hours>=25?0xff6366f1:0xffd97706):0xff333846);c.drawPath(ribbon,p);
   p.setColor(earned?(hours>=100?0xff6d4412:hours>=25?0xff525866:0xff5c3317):0xff222630);
   c.drawCircle(x+depth*.45f,y+depth,r,p);

   // Outer beveled metallic rim
   int[] rimColors=earned?(hours>=100?new int[]{0xfffff7d6,0xffd99b32,0xffffe49e,0xff9e6518,0xfffff7d6}:hours>=25?new int[]{0xffffffff,0xff9ca3af,0xffe5e7eb,0xff64748b,0xffffffff}:new int[]{0xfffecba1,0xffb45309,0xfffdba74,0xff78350f,0xfffecba1}):new int[]{0xff4b5563,0xff27272a,0xff3f3f46,0xff18181b,0xff4b5563};
   p.setShader(new SweepGradient(x,y,rimColors,null));c.drawCircle(x,y,r,p);p.setShader(null);

   // Recessed inner metallic coin basin with diagonal studio light
   p.setShader(new RadialGradient(x-r*.28f,y-r*.30f,r*1.2f,earned?(hours>=100?new int[]{0xfffff7cf,0xfff5c451,0xffb87821}:hours>=25?new int[]{0xfff8fafc,0xffcbd5e1,0xff64748b}:new int[]{0xfffef0d6,0xffe08e45,0xff8c4819}):new int[]{0xff374151,0xff1f2937,0xff111827},null,Shader.TileMode.CLAMP));
   c.drawCircle(x,y,r*.84f,p);p.setShader(null);

   // Embossed 3D inner catchlight ring
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(getContext(),1.2f));p.setColor(earned?0xbaffffff:0x30ffffff);c.drawCircle(x,y,r*.84f,p);
   p.setColor(earned?0x66451a03:0x44000000);c.drawCircle(x,y,r*.71f,p);

   p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(font(getContext(),true));
   p.setTextSize(r*.44f);
   p.setColor(0x55000000);c.drawText(String.valueOf(hours),x,y+r*.09f+dp(getContext(),1.2f),p);
   p.setColor(earned?(hours>=25&&hours<100?0xff0f172a:0xff451a03):0xff9ca3af);c.drawText(String.valueOf(hours),x,y+r*.09f,p);
   p.setTextSize(r*.16f);c.drawText("FOCUSED HOURS",x,y+r*.36f,p);
   p.setColor(earned?0xff34d399:MUTED);p.setTextSize(Math.min(14,r*.22f));c.drawText(earned?"Unlocked · Tap 3D spin":"Your next chapter",x,h*.97f,p);
  }
 }
}
