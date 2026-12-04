package com.dhyan.regain.v4;
import org.json.*;import android.content.*;import java.util.*;import java.io.*;import java.lang.reflect.*;
/** In-memory storage fixture. NativeCloud HTTP, auth and Firestore serialization remain real. */
final class NativeStore {
 final Context context=null;final String device=J.id();final SharedPreferences prefs;JSONObject records=new JSONObject(),dirty=new JSONObject();
 static NativeStore current;static NativeStore get(Context c){return current;}
 NativeStore(){current=this;Map<String,Object> data=new HashMap<>();final SharedPreferences.Editor[] editor=new SharedPreferences.Editor[1];editor[0]=(SharedPreferences.Editor)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{SharedPreferences.Editor.class},(p,m,a)->{String n=m.getName();if(n.startsWith("put")){data.put((String)a[0],a[1]);return editor[0];}if(n.equals("remove")){data.remove(a[0]);return editor[0];}if(n.equals("clear")){data.clear();return editor[0];}if(n.equals("commit"))return true;return null;});prefs=(SharedPreferences)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{SharedPreferences.class},(p,m,a)->{String n=m.getName();if(n.equals("edit"))return editor[0];if(n.equals("getAll"))return data;if(n.equals("contains"))return data.containsKey(a[0]);if(n.startsWith("get"))return data.getOrDefault(a[0],a[1]);return null;});prefs.edit().putBoolean("cloud",true).putString("databaseId","dhyan").apply();}
 static String read(InputStream in)throws Exception{try(InputStream x=in;ByteArrayOutputStream b=new ByteArrayOutputStream()){byte[] a=new byte[4096];int n;while((n=x.read(a))!=-1)b.write(a,0,n);return b.toString("UTF-8");}}
 synchronized void put(String id,JSONObject j){J.set(j,"id",id);J.set(j,"updatedAt",System.currentTimeMillis());J.set(j,"rev",J.id());J.set(records,id,j);J.set(dirty,id,j);}
 synchronized void merge(JSONObject j){if(J.newer(j,records.optJSONObject(j.optString("id")))){J.set(records,j.optString("id"),j);dirty.remove(j.optString("id"));}}
 synchronized void ack(JSONObject j){JSONObject d=dirty.optJSONObject(j.optString("id"));if(d!=null&&d.optString("rev").equals(j.optString("rev")))dirty.remove(j.optString("id"));}
 synchronized JSONArray pending(){JSONArray a=new JSONArray();Iterator<String> keys=dirty.keys();while(keys.hasNext())a.put(dirty.opt(keys.next()));return a;}
 synchronized JSONObject record(String id){JSONObject j=records.optJSONObject(id);return j==null?null:J.copy(j);}
 synchronized JSONObject timer(){JSONObject j=record("control_timer");return j==null?null:j.optJSONObject("timer");}
 synchronized void timer(JSONObject t){put("control_timer",J.o("type","control","timer",t));}
 synchronized JSONArray all(String type){JSONArray out=new JSONArray();Iterator<String> it=records.keys();while(it.hasNext()){JSONObject j=records.optJSONObject(it.next());if(type.equals(j.optString("type"))&&!j.optBoolean("deleted"))out.put(J.copy(j));}return out;}
 JSONObject settings(){JSONObject j=record("settings_profile");return j==null?J.o("type","settings","name","Dhyan","hideStatusBar",false,"dailyGoal",120,"focusMinutes",25,"breakMinutes",5,"longBreakMinutes",15,"rounds",4,"autoNextRound",false):j;}
 JSONObject policy(){return J.o("tracking",false,"strictDefault",false);}
 long studied(boolean today){long n=0;JSONArray a=all("session");for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if("focus".equals(j.optString("mode"))&&(!today||J.day(j.optLong("endedAt")).equals(J.day(System.currentTimeMillis()))))n+=j.optLong("durationMs");}return n;}
 synchronized void changeSpace(){records=new JSONObject();dirty=new JSONObject();}
}
