package com.dhyan.regain.v4;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.content.*;
import android.content.pm.*;
import android.telecom.TelecomManager;
import android.widget.Toast;
import java.util.*;
import org.json.*;

public class FocusBlockService extends AccessibilityService {
  private long lastBlock=0,lastUsage=0,tempPassUntil=0;private String tempPassPkg="";
  private String foreground="",launching="";private long launchUntil=0,lastBudgetSave=0;private final AccessBudget budget=new AccessBudget();private final Map<String,Boolean> instagramClients=new HashMap<>();
  private android.view.View blockPanel;
  private final java.util.concurrent.ExecutorService usageWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
  private android.view.WindowManager windows;
  private JSONArray usage=new JSONArray();
  private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
  public static boolean isEssential(Context c,String p){
    if(p==null||p.equals(c.getPackageName())||p.equals("android")||p.equals("com.android.settings")||p.equals("com.android.systemui")||p.equals("com.android.phone")||p.equals("com.android.server.telecom")||p.contains("emergency")||p.contains("dialer")||p.contains("incallui")||p.contains("permissioncontroller")||p.contains("packageinstaller"))return true;
    try{TelecomManager t=(TelecomManager)c.getSystemService(TELECOM_SERVICE);if(t!=null&&p.equals(t.getDefaultDialerPackage()))return true;
      Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_HOME);for(ResolveInfo r:c.getPackageManager().queryIntentActivities(i,PackageManager.MATCH_DEFAULT_ONLY))if(p.equals(r.activityInfo.packageName))return true;
    }catch(Exception ignored){}return false;
  }
  static boolean active(JSONObject config,long now){
    if(config.optBoolean("sessionBoundary")||config.optLong("activeEnds",0)>now)return true;
    JSONArray a=config.optJSONArray("schedules");if(a==null)return false;
    for(int i=0;i<a.length();i++)try{
      JSONObject s=a.getJSONObject(i);if(!s.optBoolean("enabled",false))continue;String[] time=s.getString("time").split(":");int hour=Integer.parseInt(time[0]),minute=Integer.parseInt(time[1]);if(hour>23||minute>59)continue;
      // Include the previous day for windows that cross midnight.
      for(int offset=0;offset>=-1;offset--){Calendar start=Calendar.getInstance();start.setTimeInMillis(now);start.add(Calendar.DAY_OF_YEAR,offset);start.set(Calendar.HOUR_OF_DAY,hour);start.set(Calendar.MINUTE,minute);start.set(Calendar.SECOND,0);start.set(Calendar.MILLISECOND,0);int day=start.get(Calendar.DAY_OF_WEEK)-1;JSONArray days=s.optJSONArray("days");boolean matches=false;if(days!=null)for(int n=0;n<days.length();n++)if(days.optInt(n)==day)matches=true;long begin=start.getTimeInMillis(),end=begin+Math.min(240,Math.max(1,s.optInt("minutes",25)))*60000L;String date=s.optString("date","");if(!date.isEmpty())matches=date.equals(new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).format(start.getTime()));if(matches&&!s.optBoolean("reminderOnly",false)&&now>=begin&&now<end)return true;}
    }catch(Exception ignored){}return false;
  }
  private long monotonic(){return android.os.SystemClock.elapsedRealtime();}
  private boolean interactive(){android.os.PowerManager p=(android.os.PowerManager)getSystemService(POWER_SERVICE);android.app.KeyguardManager k=(android.app.KeyguardManager)getSystemService(KEYGUARD_SERVICE);return p!=null&&p.isInteractive()&&(k==null||!k.isKeyguardLocked());}
  private void account(){long now=monotonic();budget.tick(now,blockPanel==null&&interactive()&&foreground.equals(budget.active));if(budget.day(J.day(System.currentTimeMillis()),now))saveBudget();}
  private void saveBudget(){try{JSONObject used=new JSONObject();for(Map.Entry<String,Long> e:budget.used.entrySet())used.put(e.getKey(),e.getValue());getSharedPreferences("regain_native",0).edit().putString("accessBudgetDay",budget.day).putString("accessBudgetUsed",used.toString()).apply();lastBudgetSave=monotonic();}catch(Exception ignored){}}
  @Override protected void onServiceConnected(){super.onServiceConnected();budget.day(J.day(System.currentTimeMillis()),monotonic());android.content.SharedPreferences p=getSharedPreferences("regain_native",0);if(budget.day.equals(p.getString("accessBudgetDay",""))){JSONObject old=J.obj(p.getString("accessBudgetUsed","{}"));Iterator<String> keys=old.keys();while(keys.hasNext()){String key=keys.next();budget.reconcile(key,old.optLong(key));}}handler.post(checkLoop);}
  private boolean pausedByBatterySaver(){return FocusToolsService.superBatterySaver(this)&&!MainActivity.visible;}
  private final Runnable checkLoop=new Runnable(){public void run(){if(pausedByBatterySaver()){if(blockPanel!=null)closePanel();handler.postDelayed(this,15000);return;}account();if(!interactive()){budget.leave(monotonic(),false);foreground="";saveBudget();}else if(blockPanel==null){android.view.accessibility.AccessibilityNodeInfo node=getRootInActiveWindow();try{if(node!=null&&node.getPackageName()!=null){String p=node.getPackageName().toString();if(!isKeyboard(p))transition(p);}}finally{if(node!=null)node.recycle();}enforce(foreground,false);}if(monotonic()-lastBudgetSave>10000)saveBudget();getSharedPreferences("regain_native",0).edit().putString("foreground",foreground).putLong("foregroundAt",System.currentTimeMillis()).apply();handler.postDelayed(this,1000);}};
  private boolean isKeyboard(String p){String ime=android.provider.Settings.Secure.getString(getContentResolver(),android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);return ime!=null&&ime.startsWith(p+"/");}
  private void transition(String p){account();if(p.equals(getPackageName())&&(blockPanel!=null||!MainActivity.visible))return;if(p.equals(launching)){launching="";launchUntil=0;}if(!p.equals(foreground)){if(!budget.active.isEmpty()&&!p.equals(budget.active)&&!(monotonic()<launchUntil)){budget.leave(monotonic(),false);saveBudget();}foreground=p;}}
  @Override public void onAccessibilityEvent(AccessibilityEvent event){
    if(pausedByBatterySaver())return;
    if(event.getPackageName()==null)return;int type=event.getEventType();String p=event.getPackageName().toString();if(isKeyboard(p))return;
    if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){transition(p);if(blockPanel!=null&&(p.equals("com.android.settings")||p.contains("dialer")||p.contains("incallui")))closePanel();}
    if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED||type==AccessibilityEvent.TYPE_VIEW_SCROLLED)enforce(p,true);
  }
  private boolean instagram(String pkg){Boolean known=instagramClients.get(pkg);if(known!=null)return known;String label=pkg;try{label=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}boolean result=pkg.equals("com.instagram.android")||pkg.toLowerCase(Locale.US).contains("instagen")||label.toLowerCase(Locale.US).matches(".*\\b(instagen|instagram)\\b.*");instagramClients.put(pkg,result);return result;}
  private void enforce(String p,boolean inspect){
    if(isEssential(this,p)||blockPanel!=null||!interactive())return;
    if(p.equals(tempPassPkg)&&monotonic()<tempPassUntil)return;
    try{
      account();JSONObject config=new JSONObject(getSharedPreferences("regain_native",MODE_PRIVATE).getString("config","{}"));long now=System.currentTimeMillis();if(now-lastBlock<500)return;JSONObject policy=config.optJSONObject("policy");if(policy==null)policy=new JSONObject();boolean focus=active(config,now);String reason="";JSONObject allowance=null;
      JSONArray session=config.optJSONArray("sessionBlocks");if(focus&&session!=null)for(int k=0;k<session.length();k++)if(p.equals(session.optString(k)))reason="Blocked for this focus session";
      JSONArray limits=config.optJSONArray("limits");if(limits!=null)for(int i=0;i<limits.length();i++){JSONObject limit=limits.optJSONObject(i);if(limit!=null&&p.equals(limit.optString("packageName"))){if(limit.optInt("minutes",0)==0)reason="No access today · daily allowance is 0h 0m";else if(!UsageReader.allowed(this))reason="Enable Usage access to measure your allowance";else allowance=limit;}}
      if(reason.isEmpty()&&allowance!=null){if(now-lastUsage>15000||!p.equals(budget.active)){usage=UsageReader.read(this,1);lastUsage=now;long measured=0;for(int j=0;j<usage.length();j++){JSONObject row=usage.optJSONObject(j);if(p.equals(row.optString("app")))measured+=row.optLong("durationMs");}budget.reconcile(p,measured);}long limit=allowance.optInt("minutes")*60000L;if(budget.remaining(p,limit)==0)reason="Your daily budget is complete · "+J.duration(limit);else if(!budget.allowed(p,limit)){boolean expired=p.equals(budget.active);long prior=budget.granted;budget.leave(monotonic(),false);saveBudget();lastBlock=now;performGlobalAction(GLOBAL_ACTION_HOME);showAccess(p,limit,expired,prior);return;}}
      if(reason.isEmpty()&&inspect&&(focus||"always".equals(policy.optString("shortMode","always")))&&(p.equals("com.google.android.youtube")||instagram(p))){android.view.accessibility.AccessibilityNodeInfo node=getRootInActiveWindow();try{reason=ShortFormDetector.reason(p,node,policy,instagram(p));}finally{if(node!=null)node.recycle();}}
      if(reason.isEmpty()&&inspect){android.view.accessibility.AccessibilityNodeInfo node=getRootInActiveWindow();try{reason=BrowserBoundary.reason(p,node,policy,getSharedPreferences("regain_native",0));}finally{if(node!=null)node.recycle();}}
      if(!reason.isEmpty()){budget.leave(monotonic(),false);saveBudget();lastBlock=now;boolean isShortFeed=reason.toLowerCase(Locale.US).contains("shorts")||reason.toLowerCase(Locale.US).contains("reels");if(!isShortFeed)performGlobalAction(GLOBAL_ACTION_HOME);showBlocked(p,reason);}
    }catch(Exception ignored){}
  }
  private android.widget.TextView budgetText(String text,int size,int color){android.widget.TextView t=new android.widget.TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);t.setTypeface(NativeUI.font(this,size>=25));t.setGravity(17);t.setPadding(0,NativeUI.dp(this,8),0,NativeUI.dp(this,12));return t;}
  private android.widget.Button accessButton(String label,boolean primary,Runnable run){android.widget.Button b=new android.widget.Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(NativeUI.font(this,primary));b.setTextColor(primary?0xff102845:0xffc4ddff);b.setBackground(NativeUI.flatRipple(this,primary?0xff9ccbff:0xff263c5a,18));b.setMinHeight(NativeUI.dp(this,52));b.setOnClickListener(v->run.run());return b;}
  private void showAccess(String pkg,long limit,boolean expired,long prior){
    if(blockPanel!=null)return;windows=(android.view.WindowManager)getSystemService(WINDOW_SERVICE);android.widget.ScrollView sc=new android.widget.ScrollView(this);sc.setFillViewport(true);sc.setBackground(new NativeUI.Scene());android.widget.LinearLayout box=new android.widget.LinearLayout(this);box.setOrientation(1);box.setGravity(17);int pad=NativeUI.dp(this,26);box.setPadding(pad,pad,pad,pad);android.widget.FrameLayout frame=new android.widget.FrameLayout(this);sc.addView(frame);android.widget.FrameLayout.LayoutParams pane=new android.widget.FrameLayout.LayoutParams(Math.min(getResources().getDisplayMetrics().widthPixels,NativeUI.dp(this,500)),-2,android.view.Gravity.CENTER);frame.addView(box,pane);
    String label=pkg;try{label=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}final String appLabel=label;
    
    box.addView(budgetText(expired?"Your time is up.":"How long this time?",32,NativeUI.INK));box.addView(budgetText(appLabel+" · "+budgetDuration(budget.remaining(pkg,limit))+" left today",16,NativeUI.VIOLET));if(expired)box.addView(budgetText("Your "+budgetDuration(prior)+" window is complete. Return to focus or choose a little more time.",14,NativeUI.MUTED));
    android.widget.EditText minutes=new android.widget.EditText(this);minutes.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);minutes.setText(String.valueOf(Math.max(1,Math.min(expired?10:5,(budget.remaining(pkg,limit)+59999)/60000))));minutes.setSelectAllOnFocus(true);minutes.setGravity(17);minutes.setTextSize(28);minutes.setTextColor(NativeUI.INK);minutes.setTypeface(NativeUI.font(this,true));minutes.setBackground(NativeUI.surface(this,0xffffffff,20));box.addView(minutes,new android.widget.LinearLayout.LayoutParams(-1,NativeUI.dp(this,64)));box.addView(budgetText("MINUTES FOR THIS VISIT",10,NativeUI.MUTED));
    android.widget.LinearLayout quick=new android.widget.LinearLayout(this);for(int n:new int[]{5,10,15}){android.widget.Button b=accessButton(n+" min",false,()->minutes.setText(String.valueOf(n)));android.widget.LinearLayout.LayoutParams lp=new android.widget.LinearLayout.LayoutParams(0,NativeUI.dp(this,48),1);lp.setMargins(3,0,3,0);quick.addView(b,lp);}box.addView(quick);
    android.widget.Button use=accessButton(expired?"Use extra time":"Open "+appLabel,true,()->{try{long requested=Long.parseLong(minutes.getText().toString());if(requested<1||requested>1440)throw new IllegalArgumentException();Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch==null){Toast.makeText(this,"This app has no launch screen.",0).show();return;}account();if(budget.grant(pkg,requested*60000L,limit,monotonic())==0){closePanel();showBlocked(pkg,"Your daily budget is complete.");return;}launching=pkg;launchUntil=monotonic()+6000;foreground="";closePanel();startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception e){Toast.makeText(this,"Choose 1 to 1,440 minutes.",0).show();}});android.widget.LinearLayout.LayoutParams action=new android.widget.LinearLayout.LayoutParams(-1,NativeUI.dp(this,56));action.topMargin=NativeUI.dp(this,18);box.addView(use,action);
    android.widget.Button focusButton=accessButton("Continue my focus",false,()->{closePanel();performGlobalAction(GLOBAL_ACTION_HOME);});android.widget.LinearLayout.LayoutParams fp=new android.widget.LinearLayout.LayoutParams(-1,NativeUI.dp(this,52));fp.topMargin=NativeUI.dp(this,10);box.addView(focusButton,fp);box.addView(budgetText("Only time actually spent in the app is deducted. Unused minutes stay in today’s budget.",12,NativeUI.MUTED));
    android.view.WindowManager.LayoutParams lp=new android.view.WindowManager.LayoutParams(-1,-1,android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,android.graphics.PixelFormat.OPAQUE);lp.softInputMode=android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;try{windows.addView(sc,lp);blockPanel=sc;NativeUI.enter(box);}catch(Exception e){Toast.makeText(this,"Enable accessibility blocking to choose app time.",0).show();}
  }
  private String budgetDuration(long ms){long sec=(Math.max(0,ms)+999)/1000;return sec<60?sec+"s":sec/3600>0?sec/3600+"h "+sec/60%60+"m":sec/60+"m";}
  private void closePanel(){if(blockPanel!=null){try{windows.removeView(blockPanel);}catch(Exception ignored){}blockPanel=null;}}
  private void showBlocked(String pkg,String reason){
    if(blockPanel!=null)return;windows=(android.view.WindowManager)getSystemService(WINDOW_SERVICE);
    android.widget.ScrollView sc=new android.widget.ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(0xff06070c);
    android.widget.FrameLayout frame=new android.widget.FrameLayout(this);sc.addView(frame,new android.widget.ScrollView.LayoutParams(-1,-1));
    ShieldPulseBg radarBg=new ShieldPulseBg(this);frame.addView(radarBg,new android.widget.FrameLayout.LayoutParams(-1,-1));
    android.widget.LinearLayout panel=new android.widget.LinearLayout(this);panel.setOrientation(1);panel.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
    int pad=NativeUI.dp(this,24);panel.setPadding(pad,pad,pad,pad);
    android.graphics.drawable.GradientDrawable shieldBg=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff220c16,0xff0f1018,0xff090a0f});
    shieldBg.setCornerRadius(NativeUI.dp(this,28));shieldBg.setStroke(NativeUI.dp(this,1.5f),0x99fb7185);
    panel.setBackground(shieldBg);panel.setElevation(NativeUI.dp(this,16));
    int max=NativeUI.dp(this,460),width=Math.max(NativeUI.dp(this,240),getResources().getDisplayMetrics().widthPixels-pad*2);
    android.widget.FrameLayout.LayoutParams card=new android.widget.FrameLayout.LayoutParams(Math.min(width,max),-2,android.view.Gravity.CENTER);card.setMargins(0,pad,0,pad);frame.addView(panel,card);
    android.widget.ImageView icon=new android.widget.ImageView(this);icon.setImageResource(R.drawable.stillpoint_mark);icon.setPadding(NativeUI.dp(this,10),NativeUI.dp(this,10),NativeUI.dp(this,10),NativeUI.dp(this,10));icon.setBackground(NativeUI.bg(0xff3b1021,22));panel.addView(icon,new android.widget.LinearLayout.LayoutParams(NativeUI.dp(this,62),NativeUI.dp(this,62)));
    String label=pkg;try{label=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}
    JSONObject config=J.obj(getSharedPreferences("regain_native",MODE_PRIVATE).getString("config","{}"));
    boolean isYt="com.google.android.youtube".equals(pkg),isIg=instagram(pkg),strict=config.optBoolean("strict",false);
    boolean isShorts=reason.toLowerCase(Locale.US).contains("shorts"),isReels=reason.toLowerCase(Locale.US).contains("reels");
    String title=isShorts?"YouTube Shorts paused":isReels?"Reels paused":label+" is blocked";
    panel.addView(budgetText(title,24,0xfff5f9ff));panel.addView(budgetText(reason,14,0xffbfd1e9));
    String activeLabel=config.optString("activeLabel",""),widgetDesc=config.optString("widgetDescription","");
    if(!activeLabel.isEmpty()||!widgetDesc.isEmpty()){
      panel.addView(budgetText((activeLabel.isEmpty()?"Focus session":activeLabel)+(widgetDesc.isEmpty()?"":" · "+widgetDesc),12,0xff7dd3fc));
    }
    boolean permission=UsageReader.allowed(this);
    android.widget.TextView usageLabel=budgetText(permission?"Reading usage…":"Usage access is off",13,0xffa8cdff);panel.addView(usageLabel);

    if(isYt){
      android.widget.Button ytHome=accessButton("Back to YouTube Home",true,()->{
        tempPassPkg=pkg;tempPassUntil=monotonic()+3500;
        closePanel();
        performGlobalAction(GLOBAL_ACTION_BACK);
        handler.postDelayed(()->{try{
          Intent yt=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com/"));
          yt.setPackage("com.google.android.youtube");yt.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
          startActivity(yt);
        }catch(Exception ignored){}},150);
      });
      addBtn(panel,ytHome,10);
    }else if(isIg){
      android.widget.Button igInbox=accessButton("Back to Instagram Messages",true,()->{
        tempPassPkg=pkg;tempPassUntil=monotonic()+3500;
        closePanel();
        performGlobalAction(GLOBAL_ACTION_BACK);
        handler.postDelayed(()->{try{
          Intent ig=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.instagram.com/direct/inbox/"));
          ig.setPackage(pkg);ig.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
          startActivity(ig);
        }catch(Exception ignored){}},150);
      });
      addBtn(panel,igInbox,10);
    }

    android.widget.Button backToReAura=accessButton("Open ReAura · Focus Timer",!(isYt||isIg),()->{
      closePanel();
      startActivity(new Intent(this,MainActivity.class).putExtra("page","Today").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));
    });
    addBtn(panel,backToReAura,8);

    android.widget.Button home=accessButton("Go to Phone Home",false,()->{closePanel();performGlobalAction(GLOBAL_ACTION_HOME);});
    addBtn(panel,home,8);

    if(!strict){
      android.widget.Button breakBtn=accessButton("Take a 5 min break",false,()->{
        tempPassPkg=pkg;tempPassUntil=monotonic()+300000L;
        closePanel();
        Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
        if(launch!=null)try{startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception ignored){}
      });
      addBtn(panel,breakBtn,8);
    }else{
      panel.addView(budgetText("Strict focus is active · break pass disabled",11,0xff94a3b8));
    }

    android.widget.Button usageButton=accessButton("See app usage",false,()->{closePanel();startActivity(new Intent(this,MainActivity.class).putExtra("page","Activity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));});
    addBtn(panel,usageButton,8);

    android.view.WindowManager.LayoutParams lp=new android.view.WindowManager.LayoutParams(-1,-1,android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,android.graphics.PixelFormat.OPAQUE);
    try{windows.addView(sc,lp);blockPanel=sc;
      panel.setScaleX(0.84f);panel.setScaleY(0.84f);panel.setAlpha(0f);
      panel.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();
      icon.setScaleX(1.6f);icon.setScaleY(1.6f);icon.setRotation(-12f);
      icon.animate().scaleX(1f).scaleY(1f).rotation(0f).setStartDelay(120).setDuration(420).setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start();
      if(permission)usageWorker.execute(()->{long total=0;try{JSONArray all=UsageReader.read(this,1);for(int i=0;i<all.length();i++){JSONObject row=all.optJSONObject(i);if(row!=null&&pkg.equals(row.optString("app")))total+=row.optLong("durationMs");}
       String value=total==0?"No recorded use today":budgetDuration(total)+" used today";handler.post(()->{if(blockPanel==sc)usageLabel.setText(value);});
      }catch(Exception e){handler.post(()->{if(blockPanel==sc)usageLabel.setText("Today’s usage is unavailable");});}});
    }catch(Exception e){Toast.makeText(this,reason,Toast.LENGTH_LONG).show();}
  }
  private void addBtn(android.widget.LinearLayout panel,android.widget.Button b,int topDp){
    android.widget.LinearLayout.LayoutParams lp=new android.widget.LinearLayout.LayoutParams(-1,-2);
    lp.topMargin=NativeUI.dp(this,topDp);panel.addView(b,lp);
  }
  @Override public void onDestroy(){account();budget.leave(monotonic(),false);saveBudget();closePanel();usageWorker.shutdownNow();handler.removeCallbacksAndMessages(null);super.onDestroy();}
  @Override public void onInterrupt(){}

  /** Live animated crimson/indigo radar shockwaves behind blocking shield overlay. */
  static final class ShieldPulseBg extends android.view.View {
   private final android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
   private final android.animation.ValueAnimator pulse;
   private float phase=0f;
   ShieldPulseBg(Context c){
    super(c);
    p.setStyle(android.graphics.Paint.Style.STROKE);
    pulse=android.animation.ValueAnimator.ofFloat(0f,1f);
    pulse.setDuration(2200L);
    pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
    pulse.addUpdateListener(a->{phase=(float)a.getAnimatedValue();invalidate();});
    pulse.start();
   }
   @Override protected void onDetachedFromWindow(){pulse.cancel();super.onDetachedFromWindow();}
   @Override protected void onDraw(android.graphics.Canvas canvas){
    float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
    float cx=w*.5f,cy=h*.45f,maxR=Math.max(w,h)*.65f;
    for(int i=0;i<3;i++){
     float t=(phase+(i/3f))%1f;
     int alpha=Math.max(0,Math.min(255,Math.round(95f*(1f-t))));
     p.setColor((0xfffb7185&0xffffff)|(alpha<<24));
     p.setStrokeWidth(NativeUI.dp(getContext(),2.2f)*(1.2f-0.6f*t));
     canvas.drawCircle(cx,cy,NativeUI.dp(getContext(),50)+maxR*t,p);
    }
   }
  }
}
