package com.dhyan.regain.v4;

import android.app.NotificationManager;
import android.content.*;
import android.media.AudioManager;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Automatically switches phone ringer to Vibrate or Silent during FR05/tuition classes or scheduled focus windows and restores it afterwards. */
final class RingerManager {
 static String mode(Context c) {
  return c.getSharedPreferences("appearance", 0).getString("autoRingerMode", "off");
 }
 static void setMode(Context c, String mode) {
  c.getSharedPreferences("appearance", 0).edit().putString("autoRingerMode", mode == null ? "off" : mode).apply();
 }
 static String scope(Context c) {
  return c.getSharedPreferences("appearance", 0).getString("autoRingerScope", "tuition");
 }
 static void setScope(Context c, String scope) {
  c.getSharedPreferences("appearance", 0).edit().putString("autoRingerScope", scope == null ? "tuition" : scope).apply();
 }
 static boolean hasPolicyAccess(Context c) {
  try {
   NotificationManager nm = c.getSystemService(NotificationManager.class);
   return nm != null && nm.isNotificationPolicyAccessGranted();
  } catch (Exception e) {
   return false;
  }
 }

 static boolean isScheduleWindowActive(Context c, String scope, long now) {
  try {
   NativeStore st = NativeStore.get(c);
   JSONArray schedules = st.all("schedule");
   Calendar nowCal = Calendar.getInstance();
   nowCal.setTimeInMillis(now);
   int nowDay = nowCal.get(Calendar.DAY_OF_WEEK) - 1;
   String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(nowCal.getTime());

   for (int i = 0; i < schedules.length(); i++) {
    JSONObject s = schedules.optJSONObject(i);
    if (s == null || !s.optBoolean("enabled", false) || s.optBoolean("reminderOnly", false)) continue;
    String kind = s.optString("kind", "");
    String title = s.optString("title", "").toLowerCase(Locale.US);
    boolean isTuition = "tuition".equals(kind) || title.contains("class") || title.contains("fr05") || title.contains("tuition");
    if ("tuition".equals(scope) && !isTuition) continue;
    if ("break".equalsIgnoreCase(s.optString("subKind")) || title.contains("break")) continue;

    String[] hm = s.optString("time", "").split(":");
    if (hm.length < 2) continue;
    int hour = Integer.parseInt(hm[0].trim()), min = Integer.parseInt(hm[1].trim());
    if (hour > 23 || min > 59) continue;

    for (int offset = 0; offset >= -1; offset--) {
     Calendar start = Calendar.getInstance();
     start.setTimeInMillis(now);
     start.add(Calendar.DAY_OF_YEAR, offset);
     start.set(Calendar.HOUR_OF_DAY, hour);
     start.set(Calendar.MINUTE, min);
     start.set(Calendar.SECOND, 0);
     start.set(Calendar.MILLISECOND, 0);
     int day = start.get(Calendar.DAY_OF_WEEK) - 1;
     boolean matches = false;
     String date = s.optString("date", "");
     if (!date.isEmpty()) matches = date.equals(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(start.getTime()));
     else {
      JSONArray days = s.optJSONArray("days");
      if (days != null) for (int k = 0; k < days.length(); k++) if (days.optInt(k) == day) matches = true;
     }
     long begin = start.getTimeInMillis();
     long end = begin + Math.min(360, Math.max(1, s.optInt("minutes", 60))) * 60000L;
     if (matches && now >= begin && now < end) return true;
    }
   }
   if ("all".equals(scope)) {
    JSONObject t = st.timer();
    if (t != null && t.optBoolean("running", false) && "focus".equals(t.optString("mode"))) return true;
   }
  } catch (Exception ignored) {}
  return false;
 }

 static synchronized void sync(Context c) {
  try {
   String m = mode(c);
   SharedPreferences p = c.getSharedPreferences("appearance", 0);
   boolean applied = p.getBoolean("ringerApplied", false);
   AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
   if (am == null) return;

   if ("off".equals(m)) {
    if (applied) restore(c, am, p);
    return;
   }

   boolean active = isScheduleWindowActive(c, scope(c), SyncClock.now());
   if (active) {
    if (!applied) {
     p.edit().putInt("prevRingerMode", am.getRingerMode()).putBoolean("ringerApplied", true).apply();
    }
    int want = "silent".equals(m) && hasPolicyAccess(c) ? AudioManager.RINGER_MODE_SILENT : AudioManager.RINGER_MODE_VIBRATE;
    if (am.getRingerMode() != want) am.setRingerMode(want);
   } else if (applied) {
    restore(c, am, p);
   }
  } catch (Exception ignored) {}
 }

 private static void restore(Context c, AudioManager am, SharedPreferences p) {
  int prev = p.getInt("prevRingerMode", AudioManager.RINGER_MODE_NORMAL);
  p.edit().putBoolean("ringerApplied", false).apply();
  try {
   if (prev == AudioManager.RINGER_MODE_SILENT && !hasPolicyAccess(c)) return;
   if (am.getRingerMode() != prev) am.setRingerMode(prev);
  } catch (Exception ignored) {}
 }
}
