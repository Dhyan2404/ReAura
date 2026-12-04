package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;

/** Native, static theme previews including Light, Dark, Black & White, and System. */
final class AppearancePicker extends LinearLayout {
 AppearancePicker(MainActivity host,Runnable changed){
  super(host);setBaselineAligned(false);String current=AppAppearance.choice(host);
  String[] keys={"light","dark","bw","system"},labels={"Light","Dark","B&W","System"};
  for(int i=0;i<keys.length;i++){
   final String key=keys[i];boolean selected=key.equals(current);LinearLayout cell=host.column();cell.setGravity(Gravity.CENTER);cell.setPadding(host.dp(5),host.dp(8),host.dp(5),host.dp(8));cell.setBackground(selected?NativeUI.selection(host,AppAppearance.selected(host),16):NativeUI.flatRipple(host,0x00ffffff,16));cell.setSelected(selected);cell.setFocusable(true);cell.setClickable(true);cell.setContentDescription(labels[i]+(selected?", selected":""));
   cell.addView(new Preview(host,i),new LayoutParams(-1,host.dp(74)));TextView label=host.text(labels[i],12,AppAppearance.ink(host));label.setGravity(Gravity.CENTER);label.setTypeface(NativeUI.font(host,selected));label.setPadding(0,host.dp(7),0,0);label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);cell.addView(label,new LayoutParams(-1,-2));
   cell.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View v,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(v,info);info.setClassName(android.widget.RadioButton.class.getName());info.setCheckable(true);info.setChecked(v.isSelected());}});
   LayoutParams lp=new LayoutParams(0,-2,1);lp.setMargins(host.dp(2),0,host.dp(2),0);addView(cell,lp);cell.setOnClickListener(v->{if(key.equals(AppAppearance.choice(host)))return;v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);host.getSharedPreferences("appearance",0).edit().putString("theme",key).apply();changed.run();});
  }
 }
 static final class Preview extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final int mode;
  Preview(Context c,int mode){super(c);this.mode=mode;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
  protected void onDraw(Canvas canvas){float w=Math.min(getWidth(),getHeight()*.86f),h=getHeight();canvas.save();canvas.translate((getWidth()-w)/2,0);if(mode==2){drawPhone(canvas,w,h,false,true);}else{boolean light=mode==0;drawPhone(canvas,w,h,light,false);if(mode==3){canvas.save();canvas.clipRect(0,0,w*.5f,h);drawPhone(canvas,w,h,true,false);canvas.restore();}}canvas.restore();}
  private void drawPhone(Canvas c,float w,float h,boolean light,boolean bw){
   p.setStyle(Paint.Style.FILL);p.setColor(bw?0xff000000:light?0xffeff5fd:0xff0b1320);c.drawRoundRect(0,0,w,h,9,9,p);p.setColor(bw?0xff141414:light?0xffe4efff:0xff1a3352);c.drawRoundRect(w*.1f,h*.17f,w*.9f,h*.59f,6,6,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(bw?0xffffffff:light?0xff005fcc:0xff74b8ff);c.drawArc(w*.18f,h*.25f,w*.54f,h*.51f,-90,255,false,p);p.setStyle(Paint.Style.FILL);p.setColor(bw?0xff9a9a9a:light?0xff506780:0xffafbed3);c.drawRoundRect(w*.1f,h*.69f,w*.9f,h*.77f,3,3,p);p.setColor(bw?0xff2a2a2a:light?0xffdbeaff:0xff244365);c.drawRoundRect(w*.1f,h*.83f,w*.9f,h*.92f,4,4,p);p.setColor(bw?0xffffffff:light?0xff132239:0xfff1f6ff);c.drawRoundRect(w*.1f,h*.08f,w*.58f,h*.11f,2,2,p);
  }
 }
}
