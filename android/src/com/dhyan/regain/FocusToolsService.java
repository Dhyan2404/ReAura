package com.dhyan.regain.v4;
import android.app.*;import android.content.*;import android.content.pm.ServiceInfo;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;import android.graphics.PixelFormat;import org.json.*;import java.util.concurrent.*;
/** Entirely native: no browser renderer or JavaScript background process. */
public class FocusToolsService extends Service {
 private static NativeEngine shared;static synchronized NativeEngine engine(Context c){if(shared==null)shared=new NativeEngine(c.getApplicationContext());return shared;}
 private final Handler h=new Handler(Looper.getMainLooper());private final ExecutorService worker=Executors.newSingleThreadExecutor(),network=Executors.newSingleThreadExecutor();private volatile boolean busy=false,syncing=false;private long lastSync=0,lastWidget=0,lastNotification=0,lastBg=0;private TimerBubble bubble;private String notificationState="";private NativeCloud cloud;
 static boolean superBatterySaver(Context c){return c.getSharedPreferences("regain_native",0).getBoolean("superBatterySaver",false);}
 static void stop(Context c){try{c.stopService(new Intent(c,FocusToolsService.class));}catch(Exception ignored){}}
 public static void ensure(Context c){if(superBatterySaver(c)&&!MainActivity.visible){stop(c);return;}try{c.startForegroundService(new Intent(c,FocusToolsService.class));}catch(Exception e){c.getSharedPreferences("regain_native",0).edit().putString("serviceError","Open ReAura to restart background focus tools.").apply();}}
 @Override public void onCreate(){super.onCreate();bubble=new TimerBubble(this);cloud=NativeCloud.get(NativeStore.get(this));NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("focus-tools","Focus timer and tracking",NotificationManager.IMPORTANCE_LOW));Notification n=notification();if(Build.VERSION.SDK_INT>=34)startForeground(701,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(701,n);h.post(tick);}
 @Override public int onStartCommand(Intent i,int flags,int id){if(i!=null&&i.getAction()!=null)try{if("toggle".equals(i.getAction()))engine(this).toggle();if("finish".equals(i.getAction()))engine(this).finish(false);if("restore_overlay".equals(i.getAction()))bubble.restore();refreshNotification();bubble.update(NativeStore.get(this).timer());GoalWidget.updateAll(this);}catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_SHORT).show();}return START_STICKY;}
 static PendingIntent action(Context c,String action,int id){return PendingIntent.getForegroundService(c,id,new Intent(c,FocusToolsService.class).setAction(action),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 private Notification notification(){JSONObject t=NativeStore.get(this).timer();PendingIntent open=PendingIntent.getActivity(this,701,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification.Builder b=new Notification.Builder(this,"focus-tools").setSmallIcon(R.drawable.notification).setContentTitle(t==null?"ReAura is ready":t.optString("label","Focus")).setContentText(t==null?"Activity detection and your focus controls":(t.optBoolean("running")?"Running · ":"Paused · ")+TimerMath.clock(t,SyncClock.now())).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,t==null?"Start":t.optBoolean("running")?"Pause":"Continue",action(this,"toggle",702)).build());if(t!=null&&bubble.hidden(t)&&NativeStore.get(this).policy().optBoolean("overlay",true)&&Settings.canDrawOverlays(this))b.addAction(new Notification.Action.Builder(null,"Show overlay",action(this,"restore_overlay",704)).build());if(t!=null)b.addAction(new Notification.Action.Builder(null,"Finish",action(this,"finish",703)).build());if(t!=null&&t.optBoolean("running")){boolean sw="stopwatch".equals(t.optString("clockMode"));b.setUsesChronometer(true).setChronometerCountDown(!sw).setWhen(sw?System.currentTimeMillis()-TimerMath.value(t,SyncClock.now()):t.optLong("endsAt")-SyncClock.offset());}return b.build();}
 private final Runnable tick=new Runnable(){public void run(){try{
  if(superBatterySaver(FocusToolsService.this)&&!MainActivity.visible){stopSelf();return;}
  RingerManager.sync(FocusToolsService.this);
  engine(FocusToolsService.this).tick();
  long now=System.currentTimeMillis();
  long bgInterval=MainActivity.visible?1000:5000;
  if(!busy&&now-lastBg>=bgInterval){busy=true;lastBg=now;worker.execute(()->{try{engine(FocusToolsService.this).background();}catch(Exception e){NativeStore.get(FocusToolsService.this).prefs.edit().putString("serviceError",e.getMessage()).apply();}finally{busy=false;}});}
  long syncInterval=MainActivity.visible?5000:60000;
  if(!syncing&&(NativeStore.get(FocusToolsService.this).pending().length()>0||now-lastSync>syncInterval)){syncing=true;lastSync=now;network.execute(()->{try{cloud.sync();}finally{syncing=false;}});}
  long widgetInterval=MainActivity.visible?10000:60000;
  if(now-lastWidget>=widgetInterval){lastWidget=now;GoalWidget.updateAll(FocusToolsService.this);ReminderReceiver.schedule(FocusToolsService.this);}
  JSONObject t=NativeStore.get(FocusToolsService.this).timer();
  String state=t==null?"":t.optString("id")+"|"+t.optBoolean("running")+"|"+t.optLong("endsAt")+"|"+bubble.hidden(t);
  if(!state.equals(notificationState)||now-lastNotification>=15000){notificationState=state;refreshNotification();}
  bubble.update(t);
 }catch(Exception e){NativeStore.get(FocusToolsService.this).prefs.edit().putString("serviceError",String.valueOf(e.getMessage())).apply();}h.postDelayed(this,MainActivity.visible?1000:5000);}};
 void refreshNotification(){lastNotification=System.currentTimeMillis();getSystemService(NotificationManager.class).notify(701,notification());}
 @Override public void onConfigurationChanged(android.content.res.Configuration configuration){super.onConfigurationChanged(configuration);bubble.remove();bubble.update(NativeStore.get(this).timer());}
 @Override public void onDestroy(){h.removeCallbacksAndMessages(null);worker.shutdownNow();network.shutdownNow();bubble.remove();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
