package android.content;
import java.lang.reflect.Proxy;
import android.content.pm.PackageManager;
/** Test-only host adapter. Any foreground inspection fails this test immediately. */
public class Context {
 public static final String USAGE_STATS_SERVICE="usagestats",POWER_SERVICE="power",KEYGUARD_SERVICE="keyguard";
 public int inspections;private final String config;
 public Context(String config){this.config=config;}
 public Context getApplicationContext(){return this;}
 public Object getSystemService(String name){inspections++;throw new AssertionError("Tracking is paused: "+name);}
 public PackageManager getPackageManager(){inspections++;throw new AssertionError("Tracking is paused: package lookup");}
 public SharedPreferences getSharedPreferences(String name,int mode){return (SharedPreferences)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{SharedPreferences.class},(p,m,a)->{if(m.getName().equals("getString"))return "config".equals(a[0])?config:a[1];return null;});}
}
