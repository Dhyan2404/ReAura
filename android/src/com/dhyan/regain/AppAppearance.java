package com.dhyan.regain.v4;

import android.content.Context;
import android.content.res.Configuration;

/** Appearance is local to the Activity; overlays and blocking services keep their own palette. */
final class AppAppearance {
 static String choice(Context c){return c.getSharedPreferences("appearance",0).getString("theme","light");}
 static boolean bw(Context c){return c instanceof MainActivity&&"bw".equals(choice(c));}
 static boolean light(Context c){
  if(!(c instanceof MainActivity)||bw(c))return false;
  String value=choice(c);
  return "light".equals(value)||("system".equals(value)&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES);
 }
 static boolean reduceTransparency(Context c){return c.getSharedPreferences("appearance",0).getBoolean("reduceTransparency",false);}
 static int blur(Context c){return Math.max(0,Math.min(100,c.getSharedPreferences("appearance",0).getInt("glassBlur",55)));}
 static void setBlur(Context c,int value){c.getSharedPreferences("appearance",0).edit().putInt("glassBlur",Math.max(0,Math.min(100,value))).apply();}
 static String transitionStyle(Context c){return c.getSharedPreferences("appearance",0).getString("pageTransition","spring");}
 static void setTransitionStyle(Context c,String style){c.getSharedPreferences("appearance",0).edit().putString("pageTransition",style).apply();}
 static boolean is24h(Context c){return "24h".equals(c.getSharedPreferences("appearance",0).getString("timeFormat","12h"));}
 static void setTimeFormat24h(Context c,boolean is24){c.getSharedPreferences("appearance",0).edit().putString("timeFormat",is24?"24h":"12h").apply();}

 static int ink(Context c){return bw(c)?0xffffffff:light(c)?0xff132239:0xfff1f6ff;}
 static int muted(Context c){return bw(c)?0xffa3a3a3:light(c)?0xff405671:0xffafbed3;}
 static int accent(Context c){return bw(c)?0xffffffff:light(c)?0xff005fcc:0xff74b8ff;}
 static int ground(Context c){return bw(c)?0xff000000:light(c)?0xffeff5fd:0xff0b1320;}
 static int surface(Context c){return bw(c)?0xff0a0a0a:light(c)?0xfff8fbff:0xff172536;}
 static int hero(Context c){return bw(c)?0xff121212:light(c)?0xffe4efff:0xff1a3352;}
 static int selected(Context c){return bw(c)?0xff262626:light(c)?0xffdbeaff:0xff244365;}
 static int well(Context c){return bw(c)?0xff141414:light(c)?0xffe7effa:0xff111e2e;}
 static int line(Context c){return bw(c)?0xff2a2a2a:light(c)?0xffccdbee:0xff354963;}
}
