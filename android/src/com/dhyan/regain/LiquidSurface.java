/* Refraction profile adapted from Kyant0/AndroidLiquidGlass, Shaders.kt.
 * Copyright 2025 Kyant. Apache-2.0; see assets/licenses/Kyant-LICENSE.txt.
 * Modified for native Views: app-owned scene, uniform corners, restrained dispersion,
 * bounded circular lens profile and opaque text rendered separately above the material.
 */
package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

/** Native glass over the app's own scene. No WebView, screen capture or frame loop.
 * Android 13+ uses an AGSL lens; older/software canvases use cached Canvas materials.
 * Switch tracks and thumbs use the inexpensive Canvas material on every device.
 */
final class LiquidSurface extends Drawable {
 static final int CARD=0,HERO=1,DOCK=2,CONTROL=3,SHEET=4,CAPSULE=5,BUTTON=6,ACTION=7;
 private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),rim=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Path clip=new Path();
 private final Context context;
 private final RectF box=new RectF(),inner=new RectF();
 private final float radius,density;
 private final int tint,kind;
 private final boolean light,bw;
 private final int[] location=new int[2],rootLocation=new int[2];
 private int alpha=255;
 private float corner,sampleX,sampleY;
 private Shader fallbackFill,edgeLight,backdrop;
 private Object shader;
 private boolean shaderFailed;

 LiquidSurface(Context c,int tint,float radius,int kind){
  context=c;density=c.getResources().getDisplayMetrics().density;
  this.radius=radius*density;this.tint=tint;this.kind=kind;light=AppAppearance.light(c);bw=AppAppearance.bw(c);
  rim.setStyle(Paint.Style.STROKE);
 }
 @Override protected void onBoundsChange(Rect bounds){
  float inset=.75f*density,w=bounds.width(),h=bounds.height();
  box.set(inset,inset,Math.max(inset,w-inset),Math.max(inset,h-inset));
  inner.set(box);inner.inset(density,density);
  corner=Math.min(radius,Math.min(w,h)*.5f);
  clip.rewind();clip.addRoundRect(box,corner,corner,Path.Direction.CW);
  // All geometry and fallback shaders are cached until size changes.
  float strength=kind==ACTION?.055f:.22f;
  int top=blend(tint,Color.WHITE,light?strength:strength*1.05f);
  int tintFallback=tint;
  int bottom=blend(tint,light?0xffa6b8ce:Color.BLACK,light?.025f:.08f);
  if(kind==DOCK||kind==BUTTON||kind==SHEET){top=(top&0xffffff)|0xcc000000;tintFallback=(tint&0xffffff)|0xd4000000;bottom=(bottom&0xffffff)|0xbb000000;}
  if(kind==DOCK){top=(top&0xffffff)|0xa4000000;tintFallback=(tint&0xffffff)|0x9d000000;bottom=(bottom&0xffffff)|0xac000000;}
  if(kind==CARD||kind==HERO){
   top=(top&0xffffff)|0xac000000;
   tintFallback=(tint&0xffffff)|(kind==HERO?0x7d000000:0x82000000);
   bottom=(bottom&0xffffff)|0x70000000;
  }
  fallbackFill=new LinearGradient(0,0,w*.2f,Math.max(1,h),new int[]{top,tintFallback,bottom},new float[]{0,.48f,1},Shader.TileMode.CLAMP);
  edgeLight=new LinearGradient(0,0,w,h,new int[]{light?0xffffffff:0xadffffff,light?0x38ffffff:0x16ffffff,light?0x3091a9c8:0x22161b22,light?0xf3ffffff:0x61bdeeff},new float[]{0,.32f,.69f,1},Shader.TileMode.CLAMP);
 }
 void setBackdrop(Shader value){if(backdrop==null&&value==null)return;backdrop=value;invalidateSelf();}
 void sampleBackdrop(Shader value,float x,float y){backdrop=value;sampleX=x;sampleY=y;}
 @Override public void draw(Canvas canvas){
  Rect bounds=getBounds();if(bounds.isEmpty())return;
  canvas.save();canvas.translate(bounds.left,bounds.top);
  boolean refracted=false;
  float blur=(kind==CARD||kind==HERO||kind==DOCK||kind==CAPSULE||kind==SHEET)?AppAppearance.blur(context)*.30f*density:0;
  float ox=0,oy=0,sw=bounds.width(),sh=bounds.height();NativeUI.Scene scene=null;
  Drawable.Callback callback=getCallback();for(int i=0;i<8&&callback instanceof Drawable;i++)callback=((Drawable)callback).getCallback();
  if(callback instanceof View&&(blur>0||canvas.isHardwareAccelerated())){
   View owner=(View)callback,root=owner.getRootView();
   for(View ancestor=owner;ancestor!=null;ancestor=ancestor.getParent() instanceof View?(View)ancestor.getParent():null){
    if(ancestor.getBackground() instanceof NativeUI.Scene){root=ancestor;scene=(NativeUI.Scene)ancestor.getBackground();break;}
   }
   owner.getLocationInWindow(location);root.getLocationInWindow(rootLocation);
   ox=location[0]-rootLocation[0]+bounds.left;oy=location[1]-rootLocation[1]+bounds.top;
   sw=Math.max(1,root.getWidth());sh=Math.max(1,root.getHeight());
  }
  if(kind!=CONTROL&&"none".equals(AppAppearance.bgPreset(context))&&Build.VERSION.SDK_INT>=33&&canvas.isHardwareAccelerated()&&!shaderFailed){
   try{
    if(shader==null)shader=Api33.create();
    Api33.draw(shader,canvas,fill,box,corner,ox,oy,sw,sh,tint,alpha,light,bw,density,kind,backdrop,sampleX,sampleY,blur);
    refracted=true;
   }catch(RuntimeException failure){shaderFailed=true;shader=null;}
  }
  if(!refracted){
   if(scene!=null&&blur>0&&alpha==255){canvas.save();canvas.clipPath(clip);canvas.translate(-ox,-oy);scene.paint(canvas,sw,sh,blur);canvas.restore();}
   fill.setShader(fallbackFill);fill.setAlpha(alpha);canvas.drawRoundRect(box,corner,corner,fill);fill.setShader(null);
  }
  // One optical rim, not a stack of outlined cards. Text is always an opaque View above it.
  rim.setShader(edgeLight);rim.setAlpha(alpha);rim.setStrokeWidth(density);
  canvas.drawRoundRect(box,corner,corner,rim);rim.setShader(null);
  if(kind==CARD||kind==HERO||kind==DOCK||kind==CONTROL||kind==CAPSULE){rim.setColor(light?0x50ffffff:0x17ffffff);rim.setAlpha(Color.alpha(rim.getColor())*alpha/255);rim.setStrokeWidth(.6f*density);canvas.drawRoundRect(inner,Math.max(0,corner-density),Math.max(0,corner-density),rim);}
  canvas.restore();
 }
 static int blend(int a,int b,float f){return Color.rgb(Math.round(Color.red(a)*(1-f)+Color.red(b)*f),Math.round(Color.green(a)*(1-f)+Color.green(b)*f),Math.round(Color.blue(a)*(1-f)+Color.blue(b)*f));}
 @Override public void setAlpha(int value){int next=Math.max(0,Math.min(255,value));if(alpha!=next){alpha=next;invalidateSelf();}}
 @Override public void setColorFilter(ColorFilter filter){fill.setColorFilter(filter);rim.setColorFilter(filter);invalidateSelf();}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 @Override public void getOutline(Outline outline){outline.setRoundRect(getBounds(),radius);outline.setAlpha(light?.10f:.24f);}

 static final class Api33 {
  static final Shader EMPTY=new LinearGradient(0,0,0,1,Color.TRANSPARENT,Color.TRANSPARENT,Shader.TileMode.CLAMP);
  static Object create(){return new RuntimeShader(SOURCE);}
  static void draw(Object value,Canvas canvas,Paint paint,RectF box,float radius,float ox,float oy,float sw,float sh,int tint,int alpha,boolean light,boolean bw,float density,int kind,Shader backdrop,float sampleX,float sampleY,float blur){
   RuntimeShader shader=(RuntimeShader)value;
   shader.setInputShader("backdrop",backdrop==null?EMPTY:backdrop);
   shader.setFloatUniform("hasBackdrop",backdrop==null?0:kind==CAPSULE?.32f:.62f);shader.setFloatUniform("sampleOffset",sampleX,sampleY);
   shader.setFloatUniform("lightMode",light?1:0);shader.setFloatUniform("bwMode",bw?1:0);shader.setFloatUniform("size",box.right+.75f*density,box.bottom+.75f*density);
   shader.setFloatUniform("origin",ox,oy);shader.setFloatUniform("sceneSize",sw,sh);shader.setFloatUniform("radius",radius);shader.setFloatUniform("density",density);
   shader.setFloatUniform("tint",Color.red(tint)/255f,Color.green(tint)/255f,Color.blue(tint)/255f);
   shader.setFloatUniform("blurRadius",blur);
   shader.setFloatUniform("frost",kind==DOCK?.19f:kind==CAPSULE?.61f:kind==BUTTON?.65f:kind==ACTION?.94f:kind==SHEET?.89f:kind==CARD?.48f:kind==HERO?.46f:.9f);
   paint.setShader(shader);paint.setAlpha(alpha);canvas.drawRoundRect(box,radius,radius,paint);paint.setShader(null);
  }
 }

 // Calm, static shapes in world coordinates. Canvas Scene uses the same geometry.
 // Only these app-owned shapes are sampled: never other app content or wallpaper.
 static final String SCENE=
  "uniform float lightMode;uniform float bwMode;float3 scene(float2 p,float2 dim,float blur){float spread=max(1.,blur);float w=max(dim.x,1.);float h=max(dim.y,1.);"+
  "float3 base=mix(float3(.039,.078,.141),float3(.937,.961,1.),lightMode);"+
  "float a=1.-smoothstep(-spread,spread,length(p-float2(w*.99,h*.19))-w*.68);"+
  "float b=1.-smoothstep(-spread,spread,length(p-float2(w*.11,h*.91))-w*.72);"+
  "float c=1.-smoothstep(-spread,spread,length(p-float2(w*1.16,h*.97))-w*.49);"+
  "base=mix(base,mix(float3(.094,.239,.408),float3(.663,.816,1.),lightMode),a);"+
  "base=mix(base,mix(float3(.090,.188,.322),float3(.761,.867,1.),lightMode),b);"+
  "float3 colored=mix(base,mix(float3(.114,.255,.408),float3(.831,.906,1.),lightMode),c);"+
  "float3 mono=mix(float3(0.,0.,0.),float3(.085,.085,.085),clamp(a*.45+b*.35+c*.2,0.,1.));"+
  "return mix(colored,mono,bwMode);}";

 static final String SOURCE="uniform shader backdrop;uniform float hasBackdrop;uniform float2 sampleOffset;uniform float2 size;uniform float2 origin;uniform float2 sceneSize;uniform float radius;uniform float density;uniform float3 tint;uniform float frost;uniform float blurRadius;"+SCENE+
  "half4 main(float2 p){float2 halfSize=size*.5;float2 v=p-halfSize;float2 q=abs(v)-(halfSize-radius);"+
  "float distance=length(max(q,0.))+min(max(q.x,q.y),0.)-radius;"+
  "float edge=1.-smoothstep(0.,min(16.*density,radius*.65),-distance);float2 corner=max(q,0.);"+
  "float2 normal=length(corner)>.001?normalize(corner)*sign(v):(q.x>q.y?float2(sign(v.x),0.):float2(0.,sign(v.y)));"+
  "float depth=clamp(1.-max(-distance,0.)/max(1.,min(16.*density,radius*.65)),0.,1.);"+
  "float circleMap=1.-sqrt(max(0.,1.-depth*depth));"+
  "float2 bend=-normal*circleMap*18.*density;float2 sampleAt=origin+p+bend;"+
  "float3 refracted=scene(sampleAt,sceneSize,blurRadius);float aberration=.80*density*edge*(1.-bwMode);"+
  "refracted.r=scene(sampleAt+normal*aberration,sceneSize,blurRadius).r;refracted.b=scene(sampleAt-normal*aberration,sceneSize,blurRadius).b;"+
  "float3 color=mix(refracted,tint,frost);"+
  "if(hasBackdrop>0.){float2 at=p+bend+sampleOffset;float k=blurRadius*.66;"+
  "half4 content=backdrop.eval(at)*.28+(backdrop.eval(at+float2(k,0.))+backdrop.eval(at-float2(k,0.))+backdrop.eval(at+float2(0.,k))+backdrop.eval(at-float2(0.,k)))*.18;"+
  "color=mix(color,float3(content.rgb)/max(.001,float(content.a)),float(content.a)*hasBackdrop);}"+
  "float highlight=pow(max(0.,dot(normal,normalize(float2(-.6,-1.)))),3.);"+
  "float reverse=pow(max(0.,dot(normal,normalize(float2(.7,1.)))),4.);"+
  "color+=edge*(highlight*.22+reverse*.075)*mix(.55,.8,lightMode);"+
  "color-=edge*pow(max(0.,dot(normal,normalize(float2(1.,-.4)))),3.)*.035;"+
  "return half4(clamp(color,0.,1.),1.);}";
}
