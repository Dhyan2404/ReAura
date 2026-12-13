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
    if (s == null || s.optBoolean("deleted", false) || !s.optBoolean("enabled", false)) continue;
    String kind = s.optString("kind", "");
    String title = s.optString("title", "").toLowerCase(Locale.US);
    boolean isTuition = "tuition".equals(kind) || "pdf-timetable".equals(s.optString("source", "")) || title.contains("class") || title.contains("fr05") || title.contains("tuition");
    if (!isTuition && s.optBoolean("reminderOnly", false)) continue;
    if ("tuition".equals(scope) && !isTuition) continue;
    if ("break".equalsIgnoreCase(s.optString("subKind")) || title.contains("break")) continue;

    String startDate = s.optString("startDate", "");
    JSONArray skipDates = s.optJSONArray("skipDates");
    JSONArray blocks = s.optJSONArray("blocks");

    for (int offset = 0; offset >= -1; offset--) {
     Calendar dayCal = Calendar.getInstance();
     dayCal.setTimeInMillis(now);
     dayCal.add(Calendar.DAY_OF_YEAR, offset);
     int day = dayCal.get(Calendar.DAY_OF_WEEK) - 1;
     String iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(dayCal.getTime());
     if (!startDate.isEmpty() && iso.compareTo(startDate) < 0) continue;
     boolean skipped = false;
     if (skipDates != null) for (int k = 0; k < skipDates.length(); k++) if (iso.equals(skipDates.optString(k))) { skipped = true; break; }
     if (skipped) continue;

     boolean matches = false;
     String date = s.optString("date", "");
     if (!date.isEmpty()) matches = date.equals(iso);
     else {
      JSONArray days = s.optJSONArray("days");
      if (days != null) for (int k = 0; k < days.length(); k++) if (days.optInt(k) == day) matches = true;
     }
     if (!matches) continue;

     if (blocks != null && blocks.length() > 0) {
      for (int bi = 0; bi < blocks.length(); bi++) {
       JSONObject blk = blocks.optJSONObject(bi);
       if (blk == null || blk.optBoolean("isBreak", false)) continue;
       String[] sh = blk.optString("start", "").split(":"), eh = blk.optString("end", "").split(":");
       if (sh.length < 2 || eh.length < 2) continue;
       int sH = Integer.parseInt(sh[0].trim()), sM = Integer.parseInt(sh[1].trim());
       int eH = Integer.parseInt(eh[0].trim()), eM = Integer.parseInt(eh[1].trim());
       if (sH < 0 || sH > 23 || sM < 0 || sM > 59 || eH < 0 || eH > 23 || eM < 0 || eM > 59) continue;
       Calendar stCal = (Calendar) dayCal.clone();
       stCal.set(Calendar.HOUR_OF_DAY, sH); stCal.set(Calendar.MINUTE, sM); stCal.set(Calendar.SECOND, 0); stCal.set(Calendar.MILLISECOND, 0);
       long begin = stCal.getTimeInMillis();
       int durMin = (eH * 60 + eM) - (sH * 60 + sM);
       if (durMin <= 0) durMin += 1440;
       long end = begin + Math.min(720, Math.max(1, durMin)) * 60000L;
       if (now >= begin && now < end) return true;
      }
     } else {
      String[] hm = s.optString("time", "").split(":");
      if (hm.length < 2) continue;
      int hour = Integer.parseInt(hm[0].trim()), min = Integer.parseInt(hm[1].trim());
      if (hour < 0 || hour > 23 || min < 0 || min > 59) continue;
      Calendar stCal = (Calendar) dayCal.clone();
      stCal.set(Calendar.HOUR_OF_DAY, hour); stCal.set(Calendar.MINUTE, min); stCal.set(Calendar.SECOND, 0); stCal.set(Calendar.MILLISECOND, 0);
      long begin = stCal.getTimeInMillis();
      long end = begin + Math.min(720, Math.max(1, s.optInt("minutes", 60))) * 60000L;
      if (now >= begin && now < end) return true;
     }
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
