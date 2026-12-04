package com.dhyan.regain.v4;

import android.view.Gravity;
import android.widget.*;
import org.json.JSONArray;

/** Two roomy columns keep full day names usable with large fonts. */
final class WeekdayPicker extends LinearLayout {
 private final CheckBox[] days=new CheckBox[7];
 WeekdayPicker(MainActivity host,JSONArray selected){
  super(host);setOrientation(VERTICAL);
  String[] labels={"Sunday","Monday","Tuesday","Wednesday","Thursday","Friday","Saturday"};
  // Monday first visually; stored day indices remain compatible with existing schedules.
  int[] order={1,2,3,4,5,6,0};int columns=getResources().getConfiguration().fontScale>=1.3f?1:2;
  for(int i=0;i<order.length;i+=columns){
   LinearLayout row=host.pair(this);
   for(int k=i;k<Math.min(i+columns,order.length);k++){
    int day=order[k];LinearLayout cell=host.half(row,columns==2&&k%2==1);CheckBox box=NativeUI.check(host);days[day]=box;
    box.setText(labels[day]);box.setTextSize(13);box.setTypeface(NativeUI.font(host,false));box.setTextColor(AppAppearance.ink(host));box.setGravity(Gravity.CENTER_VERTICAL);box.setPadding(host.dp(4),host.dp(6),host.dp(4),host.dp(6));
    for(int n=0;n<selected.length();n++)if(selected.optInt(n)==day)box.setChecked(true);
    cell.addView(box,new LayoutParams(-1,-2));
   }
  }
 }
 JSONArray value(){JSONArray out=new JSONArray();for(int day=0;day<7;day++)if(days[day].isChecked())out.put(day);return out;}
}
