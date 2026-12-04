package com.dhyan.regain.v4;

import android.content.Context;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;

/** Recycled native list, with selections retained across searches. */
final class AppPicker extends LinearLayout {
 private final MainActivity host;
 final AppChoiceModel model;
 private final boolean multiple;
 private final TextView count;
 private final Rows adapter=new Rows();
 private List<AppChoiceModel.Entry> shown;
 private final Consumer<AppChoiceModel.Entry> choose;
 AppPicker(MainActivity host,AppChoiceModel model,boolean multiple,Consumer<AppChoiceModel.Entry> choose){
  super(host);this.host=host;this.model=model;this.multiple=multiple;this.choose=choose;shown=model.filter("");
  setOrientation(VERTICAL);setPadding(dp(16),dp(6),dp(16),dp(8));
  EditText search=host.field(this,"Find an app","",false);search.setHint("Name or package, e.g. Instagen");search.setHintTextColor(AppAppearance.muted(host));search.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
  count=host.note(this,"");count.setTextSize(12);count.setPadding(0,dp(10),0,dp(6));
  FrameLayout frame=new FrameLayout(host);addView(frame,new LayoutParams(-1,0,1));
  ListView list=new ListView(host);list.setDivider(null);list.setVerticalScrollBarEnabled(false);list.setAdapter(adapter);list.setSelector(NativeUI.flatRipple(host,0x007357a8,12));frame.addView(list,new FrameLayout.LayoutParams(-1,-1));
  TextView empty=host.text("No matching apps.\nTry another name or package.",14,AppAppearance.muted(host));empty.setGravity(Gravity.CENTER);empty.setPadding(dp(16),dp(12),dp(16),dp(12));frame.addView(empty,new FrameLayout.LayoutParams(-1,-1));list.setEmptyView(empty);
  list.setOnItemClickListener((parent,view,position,id)->{AppChoiceModel.Entry entry=shown.get(position);if(multiple){model.toggle(entry.id);adapter.notifyDataSetChanged();updateCount();performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);}else choose.accept(entry);});
  search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int n,int after){}public void onTextChanged(CharSequence s,int start,int before,int n){shown=model.filter(s.toString());adapter.notifyDataSetChanged();updateCount();list.setSelection(0);}public void afterTextChanged(Editable value){}});
  search.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){((android.view.inputmethod.InputMethodManager)host.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(search.getWindowToken(),0);return true;}return false;});
  setFocusableInTouchMode(true);requestFocus();updateCount();
 }
 private int dp(int value){return host.dp(value);}
 private void updateCount(){count.setText(shown.size()+" apps"+(multiple?" · "+model.selection().size()+" selected":""));}
 @Override protected void onMeasure(int width,int height){int cap=Math.min(dp(520),(int)(getResources().getDisplayMetrics().heightPixels*.65f));if(MeasureSpec.getMode(height)!=MeasureSpec.UNSPECIFIED)cap=Math.min(cap,MeasureSpec.getSize(height));super.onMeasure(width,MeasureSpec.makeMeasureSpec(cap,MeasureSpec.EXACTLY));}
 private final class Rows extends BaseAdapter {
  public int getCount(){return shown.size();}
  public Object getItem(int position){return shown.get(position);}
  public long getItemId(int position){return position;}
  public View getView(int position,View reuse,ViewGroup parent){
   Holder h;
   if(reuse==null){
    LinearLayout row=new LinearLayout(host);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(4),dp(10),dp(4),dp(10));row.setMinimumHeight(dp(68));
    LinearLayout words=host.column();TextView title=host.text("",15,AppAppearance.ink(host));title.setTypeface(NativeUI.font(host,true));TextView detail=host.text("",11,AppAppearance.muted(host));detail.setPadding(0,dp(4),dp(8),0);detail.setMaxLines(2);detail.setEllipsize(TextUtils.TruncateAt.END);words.addView(title);words.addView(detail);row.addView(words,new LayoutParams(0,-2,1));
    CheckBox check=NativeUI.check(host);check.setClickable(false);check.setFocusable(false);check.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);check.setVisibility(multiple?VISIBLE:GONE);row.addView(check,new LayoutParams(dp(40),dp(48)));
    h=new Holder(title,detail,check);row.setTag(h);reuse=row;
   }else h=(Holder)reuse.getTag();
   AppChoiceModel.Entry e=shown.get(position);h.title.setText(e.label);h.detail.setText(e.id);h.check.setChecked(model.checked(e.id));reuse.setContentDescription(e.label+", "+e.id+(multiple?(model.checked(e.id)?", selected":", not selected"):""));return reuse;
  }
 }
 private static final class Holder {final TextView title,detail;final CheckBox check;Holder(TextView t,TextView d,CheckBox c){title=t;detail=d;check=c;}}
}
