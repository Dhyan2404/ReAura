package com.dhyan.regain.v4;
import android.app.AppOpsManager;
import android.app.usage.*;
import android.content.*;
import android.os.*;
import java.util.*;
import java.text.SimpleDateFormat;
import org.json.*;

/** Foreground usage only. Never reads messages, keystrokes, URLs or screen text. */
public final class UsageReader {
  public static boolean allowed(Context c){
    AppOpsManager a=(AppOpsManager)c.getSystemService(Context.APP_OPS_SERVICE);
    return a!=null&&a.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;
  }
  private static String day(long n){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(n));}
  private static void add(Context c,Map<String,JSONObject> rows,String pkg,long from,long to){
    if(pkg==null||to<=from||FocusBlockService.isEssential(c,pkg))return;
    while(from<to){
      Calendar next=Calendar.getInstance();next.setTimeInMillis(from);next.add(Calendar.DAY_OF_YEAR,1);next.set(Calendar.HOUR_OF_DAY,0);next.set(Calendar.MINUTE,0);next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
      long end=Math.min(to,next.getTimeInMillis());String key=day(from)+"|"+pkg;
      try{JSONObject r=rows.get(key);if(r==null){r=new JSONObject();r.put("day",day(from));r.put("app",pkg);String label=pkg;try{label=c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}r.put("label",label);r.put("durationMs",0);r.put("startedAt",from);rows.put(key,r);}
        r.put("durationMs",r.optLong("durationMs")+end-from);r.put("endedAt",end);
      }catch(Exception ignored){}from=end;
    }
  }
  public static JSONArray read(Context c,int days){
    JSONArray output=new JSONArray();if(!allowed(c))return output;
    long now=System.currentTimeMillis();Calendar start=Calendar.getInstance();start.add(Calendar.DAY_OF_YEAR,-Math.max(0,days-1));start.set(Calendar.HOUR_OF_DAY,0);start.set(Calendar.MINUTE,0);start.set(Calendar.SECOND,0);start.set(Calendar.MILLISECOND,0);long begin=start.getTimeInMillis();
    try{
      UsageStatsManager manager=(UsageStatsManager)c.getSystemService(Context.USAGE_STATS_SERVICE);
      // Include yesterday's last activity transition to account for midnight crossings.
      UsageEvents events=manager.queryEvents(begin-86400000L,now);if(events==null)return output;
      Map<String,JSONObject> rows=new LinkedHashMap<>();UsageEvents.Event e=new UsageEvents.Event();String foreground=null;long since=begin;
      while(events.hasNextEvent()){
        events.getNextEvent(e);long at=e.getTimeStamp();int kind=e.getEventType();
        if(kind==UsageEvents.Event.ACTIVITY_RESUMED){add(c,rows,foreground,Math.max(begin,since),at);foreground=e.getPackageName();since=at;}
        else if(kind==UsageEvents.Event.ACTIVITY_PAUSED&&Objects.equals(foreground,e.getPackageName())){add(c,rows,foreground,Math.max(begin,since),at);foreground=null;since=at;}
        else if(kind==UsageEvents.Event.SCREEN_NON_INTERACTIVE||kind==UsageEvents.Event.KEYGUARD_SHOWN||kind==UsageEvents.Event.DEVICE_SHUTDOWN){add(c,rows,foreground,Math.max(begin,since),at);foreground=null;since=at;}
      }
      PowerManager power=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
      if(power!=null&&power.isInteractive())add(c,rows,foreground,Math.max(begin,since),now);
      for(JSONObject row:rows.values())if(row.optLong("durationMs")>0)output.put(row);
    }catch(Exception ignored){}return output;
  }
}
