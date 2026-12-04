package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.widget.*;

/** Actual category totals; unclassified time is never presented as study. */
final class UsageSummary extends LinearLayout {
 UsageSummary(MainActivity host,long total,long focus,long distraction){
  super(host);setOrientation(VERTICAL);
  TextView amount=host.text(J.duration(total),32,AppAppearance.ink(host));amount.setTypeface(NativeUI.font(host,true));addView(amount);
  host.note(this,"Recorded foreground time on this phone");
  addView(new Distribution(host,total,focus,distraction),new LayoutParams(-1,host.dp(10)));
  host.note(this,"Focus  "+J.duration(focus)+"\nDistracting  "+J.duration(distraction)+"\nOther / unclassified  "+J.duration(Math.max(0,total-focus-distraction))).setPadding(0,host.dp(12),0,host.dp(6));
 }
 static final class Distribution extends View {
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final long total,focus,distraction;private final Path clip=new Path();
  Distribution(Context context,long total,long focus,long distraction){super(context);this.total=total;this.focus=focus;this.distraction=distraction;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  protected void onSizeChanged(int w,int h,int oldw,int oldh){clip.reset();clip.addRoundRect(new RectF(0,0,w,h),h*.5f,h*.5f,Path.Direction.CW);}
  protected void onDraw(Canvas canvas){canvas.save();canvas.clipPath(clip);paint.setColor(AppAppearance.light(getContext())?0xffd9dce6:0xff444759);canvas.drawRect(0,0,getWidth(),getHeight(),paint);if(total>0){float a=getWidth()*(float)focus/total,b=getWidth()*(float)distraction/total;paint.setColor(AppAppearance.light(getContext())?0xff4f775d:0xffa7dbb6);canvas.drawRect(0,0,a,getHeight(),paint);paint.setColor(AppAppearance.light(getContext())?0xffb45a45:0xffefaa95);canvas.drawRect(a,0,a+b,getHeight(),paint);}canvas.restore();}
 }
}
