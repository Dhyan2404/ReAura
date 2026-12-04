package com.dhyan.regain.v4;

import android.content.Context;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

final class JeeToolsStore {
 private static final String PREF = "regain_native";
 private static final String KEY = "jeeToolsJson";

 static JSONObject load(Context c) {
  JSONObject st = new JSONObject();
  try {
   String raw = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, "{}");
   st = new JSONObject(raw);
  } catch (Exception ignored) {}
  String today = J.day(SyncClock.now());
  if (!today.equals(st.optString("dppDay"))) {
   J.set(st, "dppDay", today);
   J.set(st, "dppSolved", 0);
   J.set(st, "pyqSolved", 0);
  }
  if (st.optString("examName").isEmpty()) J.set(st, "examName", "JEE Main");
  if (st.optString("examDate").isEmpty()) J.set(st, "examDate", "2027-01-22");
  if (st.optJSONArray("mocks") == null) J.set(st, "mocks", new JSONArray());
  if (st.optJSONObject("revised") == null) J.set(st, "revised", new JSONObject());
  return st;
 }

 static void save(Context c, JSONObject st) {
  c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, st.toString()).apply();
 }

 static Integer daysUntil(String isoDate) {
  try {
   if (isoDate == null || !isoDate.matches("\\d{4}-\\d{2}-\\d{2}")) return null;
   SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
   Date target = sdf.parse(isoDate);
   if (target == null) return null;
   long targetMs = target.getTime() + 9L * 3600000L;
   return (int) Math.ceil((targetMs - System.currentTimeMillis()) / 86400000.0);
  } catch (Exception e) {
   return null;
  }
 }

 static List<JeeSyllabusCatalog.Chapter> dueRevisions(Context c, JSONObject tools) {
  JSONObject syl = JeeSyllabusCatalog.loadState(c);
  JSONObject rev = tools.optJSONObject("revised");
  long now = System.currentTimeMillis();
  List<JeeSyllabusCatalog.Chapter> out = new ArrayList<>();
  for (JeeSyllabusCatalog.Chapter ch : JeeSyllabusCatalog.chapters(c)) {
   int st = JeeSyllabusCatalog.progress(ch, syl)[3];
   if (st != 1 && st != 3) continue;
   long last = rev == null ? 0L : rev.optLong(ch.id, 0L);
   if (last == 0L || (now - last) >= 3L * 86400000L) {
    out.add(ch);
    if (out.size() >= 6) break;
   }
  }
  return out;
 }
}
