package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Stateful Canvas artwork for platform Switch and CheckBox controls. */
final class GlassControl extends Drawable implements Drawable.Callback {
 static final int TRACK=0,THUMB=1,CHECK=2;
 final Context context;final int kind;final Paint paint=new Paint(3);boolean checked,enabled=true;int alpha=255,materialAlpha=-1;Drawable material;
 GlassControl(Context c,int type){context=c;kind=type;rebuild();}
 private void rebuild(){materialAlpha=-1;if(material!=null)material.setCallback(null);int color=kind==THUMB?(checked?0xffeaf4ff:0xffcdd3df):checked?(kind==CHECK?0xffafd1fc:0xff345f91):0xff3c4253;if(AppAppearance.light(context))color=kind==THUMB?0xffffffff:checked?0xff1262af:0xffdce1eb;android.graphics.drawable.GradientDrawable fill=NativeUI.bg(color,kind==CHECK?7:20);fill.setStroke(NativeUI.dp(context,1),AppAppearance.light(context)?0xff9cae9f:0x35ffffff);material=kind==CHECK||AppAppearance.reduceTransparency(context)?fill:
  NativeUI.glass(context,kind==TRACK?(checked?(AppAppearance.light(context)?0xff0068d9:0xff458fda):(AppAppearance.light(context)?0xffd4e4ed:0xff34485c)):color,20,LiquidSurface.CONTROL);
  material.setCallback(this);}
 @Override public boolean isStateful(){return true;}
 @Override protected boolean onStateChange(int[] states){boolean on=false,active=false;for(int state:states){if(state==android.R.attr.state_checked)on=true;if(state==android.R.attr.state_enabled)active=true;}if(on==checked&&active==enabled)return false;checked=on;enabled=active;rebuild();invalidateSelf();return true;}
 @Override public int getIntrinsicWidth(){return NativeUI.dp(context,kind==TRACK?50:kind==THUMB?24:25);}
 @Override public int getIntrinsicHeight(){return NativeUI.dp(context,kind==TRACK?28:kind==THUMB?24:25);}
 @Override public boolean getPadding(Rect out){int p=kind==TRACK?NativeUI.dp(context,2):0;out.set(p,p,p,p);return p>0;}
 @Override public void draw(Canvas canvas){Rect bounds=getBounds();if(bounds.width()<1||bounds.height()<1)return;material.setBounds(bounds);int opacity=enabled?alpha:Math.round(alpha*.45f);if(opacity!=materialAlpha){materialAlpha=opacity;material.setAlpha(opacity);}material.draw(canvas);if(kind==CHECK&&checked){paint.setColor(AppAppearance.light(context)?0xffffffff:0xff24483c);paint.setAlpha(enabled?alpha:Math.round(alpha*.45f));paint.setStrokeWidth(NativeUI.dp(context,2));paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setStyle(Paint.Style.STROKE);Path tick=new Path();tick.moveTo(bounds.left+bounds.width()*.25f,bounds.top+bounds.height()*.51f);tick.lineTo(bounds.left+bounds.width()*.43f,bounds.top+bounds.height()*.68f);tick.lineTo(bounds.left+bounds.width()*.77f,bounds.top+bounds.height()*.32f);canvas.drawPath(tick,paint);}}
 public void setAlpha(int value){alpha=value;invalidateSelf();}public void setColorFilter(ColorFilter f){material.setColorFilter(f);invalidateSelf();}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 public void invalidateDrawable(Drawable d){invalidateSelf();}public void scheduleDrawable(Drawable d,Runnable r,long at){scheduleSelf(r,at);}public void unscheduleDrawable(Drawable d,Runnable r){unscheduleSelf(r);}
}
