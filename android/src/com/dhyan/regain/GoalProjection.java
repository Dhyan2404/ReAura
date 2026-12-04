package com.dhyan.regain.v4;
import org.json.JSONObject;
/** Same credited-time rules for the launcher card and the live native timer. */
final class GoalProjection {
 static long liveCredit(JSONObject config,long now){
  if(!config.optBoolean("timerPresent"))return 0;
  JSONObject timer=J.o("mode",config.optString("timerMode"),"clockMode",config.optBoolean("stopwatch")?"stopwatch":"countdown",
   "running",!config.optBoolean("timerPaused"),"endsAt",config.optLong("displayEnds",now),"totalMs",config.optLong("totalMs"),
   "remainingMs",config.optLong("remainingMs"),"elapsedMs",config.optLong("elapsedMs"),"runningSince",config.optLong("runningSince",now),
   "excludedMs",config.optLong("excludedMs"),"creditPaused",config.optBoolean("creditPaused"),"creditCheckedAt",config.optLong("creditCheckedAt",now));
  return TimerMath.credit(timer,now);
 }
 static int minutes(JSONObject config,long now){return config.optString("goalDay").equals(J.day(now))?Math.max(0,config.optInt("todayMinutes"))+(int)(liveCredit(config,now)/60000):0;}
 static boolean protectedTimer(JSONObject timer,long now){return timer!=null&&timer.optBoolean("strict")&&timer.optBoolean("running")&&timer.optLong("endsAt")>now;}
 static String stateKey(JSONObject timer){if(timer==null)return "";return timer.optString("id")+"|"+timer.optString("mode")+"|"+timer.optString("extensionMode")+"|"+timer.optBoolean("running")+"|"+timer.optBoolean("strict")+"|"+timer.optBoolean("autoPaused")+"|"+timer.optBoolean("creditPaused")+"|"+timer.optString("pauseReason")+"|"+timer.optString("tag");}
}
