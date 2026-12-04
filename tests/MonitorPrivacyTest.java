package com.dhyan.regain.v4;
import android.content.Context;
import org.json.*;
import java.lang.reflect.Field;
public class MonitorPrivacyTest {
 static int checks;
 static void check(boolean value,String label){if(!value)throw new AssertionError(label);checks++;System.out.println("PASS "+label);}
 static void set(String key,Object value)throws Exception{Field f=ActivityMonitor.class.getDeclaredField(key);f.setAccessible(true);f.set(null,value);}
 public static void main(String[] args)throws Exception{
  Context paused=new Context("{\"policy\":{\"tracking\":false,\"aiEnabled\":true}}");
  set("latest",J.o("app","private.app","label","Previous app","active",true));set("sampled",System.currentTimeMillis());
  JSONObject sample=new JSONObject(ActivityMonitor.sample(paused));
  check(!sample.optBoolean("active")&&sample.optString("app").isEmpty(),"Turning tracking off immediately clears prior app identity");
  check(sample.optString("label").equals("Tracking paused"),"Paused tracking is visible instead of an old app label");
  check(paused.inspections==0,"Paused monitor performs no usage-service or package inspection");
  JSONObject again=new JSONObject(ActivityMonitor.sample(paused));check(again.optString("app").isEmpty()&&paused.inspections==0,"Repeated paused samples never fall through to Android foreground APIs");
  System.out.println(checks+" monitor privacy checks passed");
 }
}
