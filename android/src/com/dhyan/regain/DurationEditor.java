package com.dhyan.regain.v4;
import android.content.Context;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** Native duration controls: live summary, editable values and semantic presets. */
final class DurationEditor extends LinearLayout {
 final EditText hours,minutes;private final TextView preview,hint;private final boolean allowZero;private final MainActivity host;private final java.util.List<Button> presets=new java.util.ArrayList<>();private boolean choosing;
 DurationEditor(MainActivity activity,String title,int value,boolean zero){super(activity);host=activity;allowZero=zero;setOrientation(VERTICAL);
  LinearLayout summary=host.column();summary.setPadding(dp(16),dp(16),dp(16),dp(16));summary.setBackground(NativeUI.surface(activity,AppAppearance.light(activity)?0x50e9e3fa:0x40463b6e,20));
  preview=host.text("",34,AppAppearance.ink(activity));preview.setTypeface(NativeUI.font(activity,true));preview.setGravity(Gravity.CENTER);summary.addView(preview,new LayoutParams(-1,-2));hint=host.text("",13,AppAppearance.muted(activity));hint.setGravity(Gravity.CENTER);hint.setPadding(0,dp(6),0,0);summary.addView(hint);addView(summary,new LayoutParams(-1,-2));
  LinearLayout row=host.pair(this);LinearLayout left=host.half(row,false),right=host.half(row,true);
  hours=host.field(left,"Hours",String.valueOf(value/60),true);minutes=host.field(right,"Minutes",String.valueOf(value%60),true);
  for(EditText field:new EditText[]{hours,minutes}){field.setTextSize(25);field.setGravity(Gravity.CENTER);field.setMinWidth(0);field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});field.setFontFeatureSettings("tnum");}
  hours.setContentDescription("Hours, 0 to 24");minutes.setContentDescription("Minutes, 0 to 59");hours.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_NEXT);minutes.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
  host.note(this,"Quick choices").setPadding(0,dp(18),0,dp(2));String name=title.toLowerCase(Locale.ROOT);
  int[] choices=zero?new int[]{0,15,30,60}:name.contains("goal")?new int[]{60,120,240,360}:name.contains("break")?new int[]{5,10,15,30}:new int[]{25,45,60,90};
  for(int i=0;i<choices.length;i+=2){LinearLayout pair=host.pair(this);for(int k=i;k<i+2;k++){final int total=choices[k];Button b=host.chip(host.half(pair,k==i+1),total==0?"Block now":J.duration(total*60000L),()->choose(total));b.setTextSize(14);b.setTag(total);presets.add(b);}}
  TextWatcher watcher=new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){if(!choosing){hours.setError(null);minutes.setError(null);refresh();}}public void afterTextChanged(Editable e){}};
  hours.addTextChangedListener(watcher);minutes.addTextChangedListener(watcher);refresh();
 }
 private int dp(int n){return host.dp(n);}
 private void choose(int total){choosing=true;hours.setText(String.valueOf(total/60));minutes.setText(String.valueOf(total%60));hours.setError(null);minutes.setError(null);choosing=false;refresh();performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}
 private void refresh(){int total=-1;try{total=DurationValue.parse(hours.getText().toString(),minutes.getText().toString(),allowZero);}catch(DurationValue.Invalid ignored){}
  preview.setText(total<0?"Set your time":total==0?"Blocked":J.duration(total*60000L));hint.setText(total<0?"Use hours and minutes below":total==0?"No daily access allowance":"Your selected duration");
  for(Button b:presets){boolean selected=(Integer)b.getTag()==total;b.setSelected(selected);b.setTypeface(NativeUI.font(host,selected));b.setBackground(NativeUI.flatRipple(host,selected?(AppAppearance.selected(host)):0x12ffffff,14));}
 }
 int value(){try{return DurationValue.parse(hours.getText().toString(),minutes.getText().toString(),allowZero);}catch(DurationValue.Invalid e){EditText field=e.field==0?hours:minutes;field.setError(e.getMessage());field.requestFocus();throw e;}}
}
