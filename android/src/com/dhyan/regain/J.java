package com.dhyan.regain.v4;
import org.json.*;import java.util.*;
final class J {
 static JSONObject obj(String s){try{return new JSONObject(s);}catch(Exception e){return new JSONObject();}}
 static JSONObject o(Object... pairs){JSONObject j=new JSONObject();for(int i=0;i<pairs.length;i+=2)set(j,pairs[i].toString(),pairs[i+1]);return j;}
 static void set(JSONObject j,String k,Object v){try{j.put(k,v==null?JSONObject.NULL:v);}catch(Exception e){throw new IllegalArgumentException(e);}}
 static JSONObject copy(JSONObject j){return obj(j.toString());}
 static JSONArray arr(JSONObject j,String k){JSONArray a=j.optJSONArray(k);return a==null?new JSONArray():a;}
 static String id(){return UUID.randomUUID().toString();}
 static String day(long t){return new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(t));}
 static String duration(long ms){long m=Math.max(0,ms)/60000;return m/60+"h "+m%60+"m";}
 static String clock(long ms){long s=Math.max(0,ms)/1000;return s>=3600?String.format(Locale.US,"%d:%02d:%02d",s/3600,s/60%60,s%60):String.format(Locale.US,"%02d:%02d",s/60,s%60);}
 static boolean newer(JSONObject a,JSONObject b){return b==null||a.optLong("updatedAt")>b.optLong("updatedAt")||(a.optLong("updatedAt")==b.optLong("updatedAt")&&a.optString("rev").compareTo(b.optString("rev"))>0);}
}
