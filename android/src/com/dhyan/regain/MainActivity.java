package com.dhyan.regain.v4;
import android.app.*;import android.appwidget.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.*;import android.net.*;import android.os.*;import android.provider.Settings;import android.text.*;import android.view.*;import android.widget.*;import org.json.*;import java.util.*;import java.io.*;import java.util.concurrent.*;
/** Native Android Views throughout. No HTML, WebView, JS bridge or embedded browser. */
public class MainActivity extends Activity {
 public static volatile boolean visible=false;private NativeStore s;private NativeEngine engine;private NativeCloud cloud;private LinearLayout root,content,timerCard;private FrameLayout stage;private GlassDock nav;private LinearLayout dockStack;private SessionMiniPlayer miniPlayer;private boolean compactDock;private int dockTravel;private TextView shellTitle;private String shellAppearance="";private ScrollView scroll;private String page="Today",mode="countdown",planTab="schedule",todoFilter="all",todoSearch="",activityTab="overview",settingsFolder="",sylClassFilter="all",sylSubjectFilter="all",sylStatusFilter="all",expandedChapterId="",testSubTab="lab",testMode="main",testClass="all",testDiff="main",testLang="en",runSub="Physics",runSec="all";
 private int testCount=30,testDur=60,pctPyq=25,pctRef=30,pctConcept=15,pctNew=30,runQIdx=0,testSwitchWarnings=0;
 private String stampDayKey="",pendingStampDay="",pendingStampCaption="";private long pendingStampDurationMs=3600000L;
 private long testEndMs=0;
 private final Set<String> testSubs=new LinkedHashSet<>(Arrays.asList("Physics","Chemistry","Maths")),testBranches=new LinkedHashSet<>(),testChapterIds=new LinkedHashSet<>(),testSubtopicIds=new LinkedHashSet<>(),runVisited=new HashSet<>(),runMarked=new HashSet<>();
 private final Map<String,String> runAnswers=new HashMap<>();
 private JSONObject activePaper=null,lastTestAttempt=null;private TextView allUsageTotal;private long usageRevision=-1;private final Map<String,TextView> usageLabels=new HashMap<>();private TextView timerText,activityText,syncText,timerCaption,updateBadge;private LinearLayout updatePill;private String updateTag="",updateUrl="",updateNotes="";private volatile boolean updateChecked=false,updateInFlight=false;private Button toggle,finish;private GoalHero hero;private JSONObject shownTimer;private AlertDialog dialog;private final Handler h=new Handler(Looper.getMainLooper());private final ExecutorService io=Executors.newSingleThreadExecutor(),netPool=Executors.newCachedThreadPool();private long lastHero=0;private String uiSignature="";private long signatureRevision=-1;private String signatureScope="",cachedSignature="";private boolean returningToApp=false;private android.media.MediaPlayer sound;private final AmbientSound ambience=new AmbientSound();
 int INK=NativeUI.INK,MUTED=NativeUI.MUTED,GREEN=NativeUI.VIOLET,BG=NativeUI.GROUND;private LinearLayout sharedUsageList;private String usageKeys="";private long renderGeneration=0;private TextView checklistSummary;private ProgressBar checklistProgress;private String renderedPage="";private final Map<String,Integer> pageScroll=new HashMap<>();
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}interface Work{void run()throws Exception;}void act(Work w){try{w.run();}catch(Exception e){toast(e.getMessage());}}void toast(String text){Toast.makeText(this,text==null?"Please try again.":text,Toast.LENGTH_LONG).show();}
 @Override public void onCreate(Bundle b){super.onCreate(b);s=NativeStore.get(this);engine=FocusToolsService.engine(this);cloud=NativeCloud.get(s);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);getWindow().getDecorView().setSystemUiVisibility(0);page=getIntent().getStringExtra("page");if("Tests".equals(page))page="Blocking";if(page==null||!Arrays.asList("Today","Blocking","Planner","Activity","Settings").contains(page))page="Today";render();engine.publish();FocusToolsService.ensure(this);Runnable afterIntro=()->{if(!handleIncomingPdfIntent(getIntent())&&!s.prefs.getBoolean("onboardingSeen",false)&&!cloud.isGoogleSignedIn())h.post(this::googleLoginDialog);else if(!s.prefs.getBoolean("permPromptSeen",false)&&(!blockingEnabled()||!UsageReader.allowed(this)||!Settings.canDrawOverlays(this)||(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)))h.post(this::startupPermissionsDialog);};if(!s.prefs.getBoolean("helloIntroSeen",false)){s.prefs.edit().putBoolean("helloIntroSeen",true).apply();h.post(()->showHelloIntro(afterIntro));}else afterIntro.run();checkAppUpdate();}
 @Override public void onConfigurationChanged(android.content.res.Configuration configuration){super.onConfigurationChanged(configuration);render();}
 @Override public void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(handleIncomingPdfIntent(i))return;page=i.getStringExtra("page")==null?"Today":i.getStringExtra("page");render();}
 private boolean handleIncomingPdfIntent(Intent i){
  if(i==null)return false;
  String action=i.getAction();
  Uri uri=null;
  if(Intent.ACTION_VIEW.equals(action))uri=i.getData();
  else if(Intent.ACTION_SEND.equals(action))uri=i.getParcelableExtra(Intent.EXTRA_STREAM);
  if(uri==null)return false;
  String mime=i.getType();
  String sUri=uri.toString().toLowerCase(Locale.US);
  if(!"application/pdf".equalsIgnoreCase(mime)&&!sUri.contains(".pdf")){
   try{String resolved=getContentResolver().getType(uri);if(!"application/pdf".equalsIgnoreCase(resolved))return false;}catch(Exception e){return false;}
  }
  page="Planner";render();importPdfFromUri(uri);return true;
 }
 private void importPdfFromUri(Uri uri){
  if(uri==null)return;
  toast("Reading PDF timetable…");
  io.execute(()->{try{byte[] bytes;try(InputStream in=getContentResolver().openInputStream(uri);ByteArrayOutputStream bos=new ByteArrayOutputStream()){if(in==null)throw new IOException("Cannot read PDF file.");byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){bos.write(buf,0,n);if(bos.size()>10*1024*1024)throw new IOException("PDF must be under 10 MB.");}bytes=bos.toByteArray();}
   if(TimetableImporter.needsBatchSetup(this)){
    List<String> found=TimetableImporter.detectBatches(this,bytes);
    if(!found.isEmpty()){
     runOnUiThread(()->chooseDefaultBatchAndImport(found,bytes));
     return;
    }
   }
   runPdfImportWithBatch(bytes,TimetableImporter.batchCode(this));
  }catch(Exception e){runOnUiThread(()->toast("PDF import: "+e.getMessage()));}});
 }
 private void chooseDefaultBatchAndImport(List<String> batches,byte[] bytes){
  String[] arr=batches.toArray(new String[0]);
  int defIdx=Math.max(0,batches.indexOf(TimetableImporter.batchCode(this)));
  final int[] picked={defIdx};
  builder().setTitle("Choose your default batch")
   .setSingleChoiceItems(arr,defIdx,(d,n)->picked[0]=n)
   .setNegativeButton("Cancel",null)
   .setPositiveButton("Set Default & Import",(d,n)->{
    String chosen=arr[picked[0]];
    TimetableImporter.setBatchCode(this,chosen);
    io.execute(()->{try{runPdfImportWithBatch(bytes,chosen);}catch(Exception e){runOnUiThread(()->toast("PDF import: "+e.getMessage()));}});
   }).show();
 }
 private void runPdfImportWithBatch(byte[] bytes,String batch)throws Exception{
  int count=TimetableImporter.importPdf(this,s,bytes,batch);
  runOnUiThread(()->{engine.publish();ReminderReceiver.schedule(this);render();toast("Imported ONLY batch "+batch+" ("+count+" days).");});
 }
 @Override public void onResume(){super.onResume();visible=true;h.removeCallbacks(pulse);if(s!=null){engine.tick();RingerManager.sync(this);netPool.execute(this::publishGlobalStatsSync);if(s.prefs.getBoolean("cloud",false))io.execute(()->{try{cloud.sync(true);runOnUiThread(()->{if(visible){engine.tick();render();}});}catch(Exception ignored){}});}if(returningToApp&&activePaper!=null){if(testSwitchWarnings>=3){toast("Test auto-submitted due to 3 app switches (Proctor Lock).");submitNtaPaper();returningToApp=false;return;}toast("Proctor Warning "+testSwitchWarnings+"/3: Do not switch apps during an active NTA test!");}if(returningToApp&&s!=null&&!(dialog!=null&&dialog.isShowing()))render();returningToApp=false;h.post(pulse);consumePendingGoogleAuth();if(!updateChecked)checkAppUpdate();}
 @Override protected void onUserLeaveHint(){super.onUserLeaveHint();if(activePaper!=null)testSwitchWarnings++;}
 @Override public void onMultiWindowModeChanged(boolean isInMultiWindowMode){super.onMultiWindowModeChanged(isInMultiWindowMode);if(activePaper!=null&&isInMultiWindowMode){toast("Split-screen is disabled during NTA tests!");render();}}
 @Override public void onPause(){returningToApp=true;visible=false;h.removeCallbacks(pulse);if(FocusToolsService.superBatterySaver(this)){ReminderReceiver.schedule(this);GoalWidget.updateAll(this);if(cloud!=null&&s!=null&&s.prefs.getBoolean("cloud",false)){CountDownLatch latch=new CountDownLatch(1);io.execute(()->{try{cloud.sync(false);}catch(Exception ignored){}finally{latch.countDown();}});try{latch.await(1200,TimeUnit.MILLISECONDS);}catch(InterruptedException ignored){}}FocusToolsService.stop(this);}super.onPause();}
 void syncCloudNow(){if(cloud!=null&&s!=null&&s.prefs.getBoolean("cloud",false))io.execute(()->{try{cloud.sync(false);}catch(Exception ignored){}});}
 @Override public void onDestroy(){h.removeCallbacks(pulse);io.shutdownNow();netPool.shutdownNow();if(sound!=null)sound.release();ambience.stop();super.onDestroy();}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 TextView text(String label,int size,int color){TextView t=new TextView(this);t.setText(label);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("tnum");t.setIncludeFontPadding(false);t.setTypeface(NativeUI.font(this,false));return t;}
 TextView heading(LinearLayout parent,String title){TextView t=text(title,20,INK);t.setTypeface(NativeUI.font(this,true));if(Build.VERSION.SDK_INT>=28)t.setAccessibilityHeading(true);t.setPadding(0,dp(2),0,dp(12));parent.addView(t);return t;}
 TextView note(LinearLayout parent,String label){TextView t=text(label,14,MUTED);t.setLineSpacing(dp(3),1);t.setPadding(0,dp(4),0,dp(10));parent.addView(t);return t;}
 LinearLayout card(){LinearLayout l=column();l.setPadding(dp(16),dp(16),dp(16),dp(16));l.setBackground(NativeUI.surface(this,0xffffffff,22));l.setElevation(dp(6));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(16);content.addView(l,lp);return l;}
 Button button(LinearLayout parent,String label,Work action,boolean primary){
  Button b=new Button(this);b.setAllCaps(false);b.setSingleLine(false);b.setMaxLines(4);b.setText(label);b.setTextSize(primary?16:14);b.setTypeface(NativeUI.font(this,primary));
  boolean destructive=label.startsWith("Delete")||label.startsWith("Remove")||label.startsWith("Sign out");b.setTextColor(NativeUI.buttonInk(this,destructive?(AppAppearance.light(this)?0xffad2445:0xffffa6bc):primary?(AppAppearance.bw(this)?0xff000000:AppAppearance.light(this)?0xffffffff:0xff10243c):INK));b.setGravity(primary?17:android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.LEFT);
  b.setMinHeight(dp(50));b.setMinimumHeight(dp(50));b.setPadding(dp(16),dp(10),dp(16),dp(10));b.setBackground(NativeUI.liquidButton(this,primary&&!destructive));b.setStateListAnimator(null);
  NativeUI.attachPressDepth(b);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(primary?12:6);parent.addView(b,lp);b.setOnClickListener(v->{v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);act(action);});return b;
 }
 Button chip(LinearLayout parent,String label,Work action){Button b=button(parent,label,action,false);b.setGravity(17);b.setTextSize(12);return b;}
 LinearLayout pair(LinearLayout parent){LinearLayout row=new LinearLayout(this);row.setBaselineAligned(false);parent.addView(row,new LinearLayout.LayoutParams(-1,-2));return row;}
 LinearLayout half(LinearLayout row,boolean last){LinearLayout l=column();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(dp(last?4:0));lp.setMarginEnd(dp(last?0:4));row.addView(l,lp);return l;}
 EditText field(LinearLayout parent,String label,String value,boolean number){TextView l=text(label,12,MUTED);l.setPadding(0,dp(12),0,dp(7));parent.addView(l);EditText e=new EditText(this);e.setId(View.generateViewId());l.setLabelFor(e.getId());e.setText(value);e.setTextColor(INK);e.setTextSize(16);e.setTypeface(NativeUI.font(this,false));e.setSingleLine(true);e.setSelectAllOnFocus(true);e.setPadding(dp(15),dp(12),dp(15),dp(12));e.setBackground(NativeUI.flatRipple(this,AppAppearance.well(this),14));e.setBackgroundTintList(null);if(number)e.setInputType(2);e.setMinHeight(dp(54));parent.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
 void switcher(LinearLayout parent,String label,boolean checked,java.util.function.Consumer<Boolean> save){Switch sw=new Switch(this);sw.setText(label);sw.setTextSize(14);sw.setTypeface(NativeUI.font(this,false));sw.setTextColor(INK);sw.setSwitchMinWidth(dp(44));sw.setSwitchPadding(dp(12));sw.setPadding(0,dp(15),0,dp(15));sw.setChecked(checked);NativeUI.glassSwitch(sw);parent.addView(sw,new LinearLayout.LayoutParams(-1,-2));sw.setOnCheckedChangeListener((v,on)->{if(Boolean.TRUE.equals(v.getTag()))return;try{save.accept(on);engine.publish();GoalWidget.updateAll(this);}catch(Exception e){v.setTag(Boolean.TRUE);v.setChecked(!on);v.setTag(null);toast(e.getMessage());}});}
 AlertDialog.Builder builder(){return new AlertDialog.Builder(this,AppAppearance.light(this)?android.R.style.Theme_Material_Light_Dialog_Alert:R.style.RegainDialog){@Override public AlertDialog show(){AlertDialog d=super.show();dialog=d;finishDialogStyle(d);return d;}};}
 void finishDialogStyle(AlertDialog d){if(d==null||d.getWindow()==null)return;d.getWindow().setBackgroundDrawable(NativeUI.glass(this,AppAppearance.surface(this),24,LiquidSurface.SHEET));d.getWindow().setDimAmount(.32f);d.getWindow().setLayout(Math.min(dp(560),getResources().getDisplayMetrics().widthPixels-dp(24)),-2);for(int n:new int[]{-1,-2,-3})if(d.getButton(n)!=null){d.getButton(n).setAllCaps(false);d.getButton(n).setTextColor(GREEN);d.getButton(n).setTypeface(NativeUI.font(this,true));d.getButton(n).setMinHeight(dp(48));d.getButton(n).setBackground(NativeUI.flatRipple(this,0x00ffffff,14));d.getButton(n).setPadding(dp(16),dp(8),dp(16),dp(8));}}

 void policySwitch(LinearLayout p,String title,String key){switcher(p,title,s.policy().optBoolean(key),on->{JSONObject j=s.policy();J.set(j,key,on);s.put("policy_main",j);});}
 void render(){
  int slide=GlassDock.direction(renderedPage,page);
  renderGeneration++;checklistSummary=null;checklistProgress=null;sharedUsageList=null;usageKeys="";
  INK=AppAppearance.ink(this);MUTED=AppAppearance.muted(this);GREEN=AppAppearance.accent(this);BG=AppAppearance.ground(this);
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  getWindow().getDecorView().setSystemUiVisibility(AppAppearance.light(this)?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  if(scroll!=null&&!renderedPage.isEmpty())pageScroll.put(renderedPage,scroll.getScrollY());
  allUsageTotal=null;usageLabels.clear();usageRevision=-1;timerText=null;timerCaption=null;focusRing=null;dialEnd=null;dialPhase=null;lastEndMinute=Long.MIN_VALUE;timerCard=null;hero=null;finish=null;activityText=null;syncText=null;toggle=null;
  String appearance=AppAppearance.choice(this)+"|"+AppAppearance.light(this)+"|"+getSharedPreferences("appearance",0).getBoolean("reduceTransparency",false)+"|"+AppAppearance.is24h(this)+"|"+AppAppearance.bgPreset(this)+"|"+AppAppearance.bgOpacity(this)+"|"+AppAppearance.bgDim(this)+"|"+AppAppearance.bgRev(this)+"|"+getResources().getConfiguration().fontScale+"|"+getResources().getConfiguration().screenWidthDp;
  if(root==null||!shellAppearance.equals(appearance)){shellAppearance=appearance;
  root=column();root.setBackground(new NativeUI.Scene(this));root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;});setContentView(root);
  LinearLayout top=new LinearLayout(this);top.setGravity(android.view.Gravity.CENTER_VERTICAL);top.setPadding(dp(20),dp(12),dp(20),dp(12));
  LinearLayout titles=column();TextView title=text(page.equals("Today")?getString(R.string.app_name):page,26,INK);title.setTypeface(NativeUI.font(this,true));shellTitle=title;titles.addView(title);top.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
  updatePill=new LinearLayout(this);updatePill.setOrientation(LinearLayout.HORIZONTAL);updatePill.setGravity(Gravity.CENTER_VERTICAL);updatePill.setPadding(dp(10),dp(6),dp(12),dp(6));
  GradientDrawable upBg=new GradientDrawable();upBg.setColor(AppAppearance.light(this)?0xff065f46:0xff0f291e);upBg.setCornerRadius(dp(18));upBg.setStroke(dp(1),AppAppearance.light(this)?0xff10b981:0xff34d399);updatePill.setBackground(upBg);updatePill.setElevation(dp(4));
  NativeUI.Icon upIco=new NativeUI.Icon(this,"update",0xff6ee7b7);updatePill.addView(upIco,new LinearLayout.LayoutParams(dp(15),dp(15)));
  updateBadge=text("Update",12,0xffffffff);updateBadge.setTypeface(NativeUI.font(this,true));updateBadge.setPadding(dp(5),0,0,0);updatePill.addView(updateBadge);
  if(!updateTag.isEmpty())updateBadge.setText(updateTag);
  updatePill.setContentDescription("App update available");updatePill.setFocusable(true);updatePill.setClickable(true);updatePill.setOnClickListener(v->showUpdateDialog());updatePill.setVisibility(updateTag.isEmpty()?View.GONE:View.VISIBLE);
  NativeUI.attachPressDepth(updatePill);
  LinearLayout.LayoutParams upLp=new LinearLayout.LayoutParams(-2,-2);upLp.rightMargin=dp(10);top.addView(updatePill,upLp);
  ImageView avatar=new ImageView(this);avatar.setImageResource(R.drawable.stillpoint_mark);avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);avatar.setPadding(dp(6),dp(6),dp(6),dp(6));avatar.setBackground(NativeUI.wellCard(this,16));avatar.setContentDescription("Open settings and connected devices");avatar.setFocusable(true);avatar.setOnClickListener(v->{page="Settings";render();});NativeUI.attachPressDepth(avatar);top.addView(avatar,new LinearLayout.LayoutParams(dp(44),dp(44)));
  int width=getResources().getConfiguration().screenWidthDp;
  LinearLayout.LayoutParams topLp=new LinearLayout.LayoutParams(width>=680?dp(Math.min(width,1040)):-1,-2);topLp.gravity=Gravity.CENTER_HORIZONTAL;root.addView(top,topLp);
  scroll=new DockScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{refreshTileOptics();nav.refreshBackdrop();onDockScroll(y,oy);});
  content=column();content.setPadding(dp(20),dp(4),dp(20),dp(20));scroll.addView(content);
  stage=new FrameLayout(this);stage.addView(scroll,new FrameLayout.LayoutParams(width>=680?dp(Math.min(width,1040)):-1,-1,Gravity.TOP|Gravity.CENTER_HORIZONTAL));root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
  nav=new GlassDock(this,name->{compactDock=false;dockTravel=0;if("Settings".equals(name)&&"Settings".equals(page))settingsFolder="";page=name;render();});nav.sample(content);
  dockStack=column();
  miniPlayer=new SessionMiniPlayer(this,()->{compactDock=false;dockTravel=0;page="Today";pageScroll.put("Today",0);if("Today".equals(renderedPage))scroll.scrollTo(0,0);render();},()->act(()->{engine.toggle();updateDockTimer(s.timer());}),()->setCompactDock(false));
  LinearLayout.LayoutParams miniLp=new LinearLayout.LayoutParams(-1,-2);miniLp.bottomMargin=dp(7);dockStack.addView(miniPlayer,miniLp);dockStack.addView(nav,new LinearLayout.LayoutParams(-1,-2));
  FrameLayout.LayoutParams navLp=new FrameLayout.LayoutParams(width>=590?dp(540):-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);navLp.setMargins(dp(12),0,dp(12),dp(10));stage.addView(dockStack,navLp);
  dockStack.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{int bottom=b-t+dp(22);if(!compactDock&&scroll.getPaddingBottom()!=bottom)scroll.setPadding(0,0,0,bottom);});
  }else{content.animate().cancel();content.setAlpha(1);content.setTranslationX(0);content.removeAllViews();}
  String nextTitle=page.equals("Today")?getString(R.string.app_name):page;
  if(!android.text.TextUtils.equals(shellTitle.getText(),nextTitle)&&NativeUI.motion(this)){
   shellTitle.setAlpha(0.35f);shellTitle.setTranslationY(dp(5));shellTitle.setText(nextTitle);
   shellTitle.animate().alpha(1f).translationY(0f).setDuration(220).start();
  }else shellTitle.setText(nextTitle);
  nav.select(page);updateDockTimer(s.timer());
  if("Blocking".equals(page))blocking();else if("Planner".equals(page))planner();else if("Activity".equals(page))activity();else if("Settings".equals(page))settings();else today();root.requestApplyInsets();final int restore=pageScroll.containsKey(page)?pageScroll.get(page):0;final long generation=renderGeneration;scroll.post(()->{if(generation==renderGeneration){scroll.scrollTo(0,restore);refreshTileOptics();nav.refreshBackdrop();}});renderedPage=page;uiSignature=signature();NativeUI.slideTab(content,slide,()->{refreshTileOptics();nav.refreshBackdrop();});
 }
 void animateCardCascade(){}

 private boolean musicDock(){return getSharedPreferences("appearance",0).getBoolean("musicDock",true);}
 private void updateDockTimer(JSONObject timer){
  if(miniPlayer==null)return;
  if(timer==null||!musicDock())compactDock=false;
  nav.setVisibility(compactDock?View.GONE:View.VISIBLE);
  miniPlayer.update(timer,musicDock(),compactDock);
 }
 private void setCompactDock(boolean compact){
  if(compactDock==compact)return;
  compactDock=compact;dockTravel=0;updateDockTimer(s.timer());
  if(NativeUI.motion(this)){miniPlayer.animate().cancel();miniPlayer.setTranslationY(dp(8));miniPlayer.animate().translationY(0).setDuration(180).start();}
 }
 private void onDockScroll(int y,int oldY){
  if(!musicDock()||miniPlayer==null||miniPlayer.getVisibility()!=View.VISIBLE||y==oldY)return;
  int dy=y-oldY;if((dy>0)!=(dockTravel>0))dockTravel=0;dockTravel+=dy;
  if(!compactDock&&dockTravel>=dp(36)&&y>=dp(64))setCompactDock(true);
  else if(compactDock&&(dockTravel<=-dp(24)||y<=dp(8)))setCompactDock(false);
 }
 // A tile's shader samples app-scene coordinates. Refresh only the tiles in view.
 void refreshTileOptics(){
  if(AppAppearance.reduceTransparency(this)||content==null||scroll==null)return;
  int top=scroll.getScrollY(),bottom=top+scroll.getHeight();
  for(int i=0;i<content.getChildCount();i++){
   View tile=content.getChildAt(i);
   if(tile.getBottom()>=top&&tile.getTop()<=bottom&&tile.getBackground() instanceof LiquidSurface)tile.invalidate();
   else if(tile.getBottom()>=top&&tile.getTop()<=bottom&&tile instanceof LinearLayout&&((LinearLayout)tile).getOrientation()==LinearLayout.HORIZONTAL)invalidateGlass(tile);
  }
 }

 void glassBlurSetting(LinearLayout parent){
  int level=AppAppearance.blur(this);boolean enabled=!AppAppearance.reduceTransparency(this);
  TextView label=text("Glass blur · "+level+"%",14,INK);label.setTypeface(NativeUI.font(this,true));label.setPadding(0,dp(10),0,dp(2));parent.addView(label);
  SeekBar slider=new SeekBar(this);slider.setId(View.generateViewId());label.setLabelFor(slider.getId());
  slider.setContentDescription("Glass blur");slider.setMax(20);slider.setKeyProgressIncrement(1);slider.setProgress(level/5);
  slider.setMinimumHeight(dp(48));slider.setPadding(dp(10),0,dp(10),0);slider.setEnabled(enabled);
  slider.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
  slider.setThumbTintList(android.content.res.ColorStateList.valueOf(GREEN));
  parent.addView(slider,new LinearLayout.LayoutParams(-1,-2));
  note(parent,enabled?"Clear at 0%, softest at 100%. Applies on this device.":"Turn off Reduce transparency to adjust blur.");
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
   public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
    if(!fromUser)return;
    int next=progress*5;AppAppearance.setBlur(MainActivity.this,next);label.setText("Glass blur · "+next+"%");
    refreshTileOptics();invalidateGlass(dockStack);nav.refreshBackdrop();
   }
  });
 }
 void bgOpacitySetting(LinearLayout parent){
  int level=AppAppearance.bgOpacity(this);
  TextView label=text("Background opacity · "+level+"%",14,INK);label.setTypeface(NativeUI.font(this,true));label.setPadding(0,dp(10),0,dp(2));parent.addView(label);
  SeekBar slider=new SeekBar(this);slider.setId(View.generateViewId());label.setLabelFor(slider.getId());
  slider.setMax(20);slider.setProgress(level/5);slider.setMinimumHeight(dp(48));slider.setPadding(dp(10),0,dp(10),0);
  slider.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
  slider.setThumbTintList(android.content.res.ColorStateList.valueOf(GREEN));
  parent.addView(slider,new LinearLayout.LayoutParams(-1,-2));
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){render();}
   public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
    if(!fromUser)return;
    int next=progress*5;AppAppearance.setBgOpacity(MainActivity.this,next);label.setText("Background opacity · "+next+"%");
   }
  });
 }
 void bgDimSetting(LinearLayout parent){
  int level=AppAppearance.bgDim(this);
  TextView label=text("Background dim · "+level+"%",14,INK);label.setTypeface(NativeUI.font(this,true));label.setPadding(0,dp(10),0,dp(2));parent.addView(label);
  SeekBar slider=new SeekBar(this);slider.setId(View.generateViewId());label.setLabelFor(slider.getId());
  slider.setMax(17);slider.setProgress(level/5);slider.setMinimumHeight(dp(48));slider.setPadding(dp(10),0,dp(10),0);
  slider.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
  slider.setThumbTintList(android.content.res.ColorStateList.valueOf(GREEN));
  parent.addView(slider,new LinearLayout.LayoutParams(-1,-2));
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){render();}
   public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
    if(!fromUser)return;
    int next=progress*5;AppAppearance.setBgDim(MainActivity.this,next);label.setText("Background dim · "+next+"%");
   }
  });
 }
 void bgPickerDialog(){
  String[] keys={"none","titanium","liquid","cobalt","violet","forest","crimson","goldsand","cyanice","rosequartz","amber","nebula","silver","mint","aurora","sunset","custom"};
  String[] names={"Pure Theme (Solid OLED)","Black Titanium","Obsidian Liquid","Cobalt","Violet Silk","Forest Glass","Crimson","Gold Sand","Cyan Ice","Rose Quartz","Amber Ember","Nebula Indigo","Silver Wave","Emerald Mint","Emerald Aurora","Warm Sunset","Choose Custom Photo from Gallery…"};
  String cur=AppAppearance.bgPreset(this);
  int sel=Math.max(0,Arrays.asList(keys).indexOf(cur));
  builder().setTitle("App Background").setSingleChoiceItems(names,sel,(d,n)->{
   d.dismiss();
   String k=keys[n];
   if("custom".equals(k)){
    Intent pick=new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
    startActivityForResult(Intent.createChooser(pick,"Choose background photo"),90);
   }else{
    AppAppearance.setBgPreset(this,k);
    render();
    toast("Background updated.");
   }
  }).setNegativeButton("Close",null).show();
 }
 void playAssetSfx(String assetPath){
  try{
   if(sound!=null){sound.release();sound=null;}
   android.content.res.AssetFileDescriptor afd=getAssets().openFd(assetPath);
   sound=new android.media.MediaPlayer();
   sound.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());
   afd.close();
   sound.setOnCompletionListener(mp->{mp.release();if(sound==mp)sound=null;});
   sound.prepare();sound.start();
  }catch(Exception ignored){}
 }
 void triggerAshToGoal(long sessionMs,RectF srcRect){
  triggerAshToGoal(sessionMs,srcRect,1f);
 }
 void triggerAshToGoal(long sessionMs,RectF srcRect,float fillFraction){
  playAssetSfx("media/complete.mp3");
  long goalMs=s.settings().optInt("dailyGoal",120)*60000L;
  boolean goalComplete=s.studied(true)>=goalMs;
  if(scroll!=null)scroll.smoothScrollTo(0,0);
  h.postDelayed(()->AshToGoalOverlay.play(this,srcRect,timerCard,hero,Math.max(1000L,sessionMs),goalComplete,fillFraction),110);
 }
 RectF captureTimerWindowRect(){
  View target=(focusRing!=null&&focusRing.getWidth()>0&&focusRing.getHeight()>0)?focusRing:(timerText!=null&&timerText.getWidth()>0&&timerText.getHeight()>0)?timerText:timerCard;
  if(target==null||target.getWidth()<=0)return null;
  int[] dLoc=new int[2],tLoc=new int[2];
  getWindow().getDecorView().getLocationInWindow(dLoc);
  target.getLocationInWindow(tLoc);
  if(target==focusRing){
   float x=tLoc[0]-dLoc[0],y=tLoc[1]-dLoc[1];
   return new RectF(x,y,x+target.getWidth(),y+target.getHeight());
  }
  float cx=(tLoc[0]-dLoc[0])+target.getWidth()/2f;
  float cy=(tLoc[1]-dLoc[1])+target.getHeight()/2f;
  float half=Math.max(target.getHeight(),dp(140))/2f;
  return new RectF(cx-half,cy-half,cx+half,cy+half);
 }
 private void invalidateGlass(View view){
  if(view.getBackground() instanceof LiquidSurface)view.invalidate();
  if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)invalidateGlass(group.getChildAt(i));}
 }

 private NativeUI.FocusRing focusRing;
 private TextView dialPhase,dialEnd;
 private long lastEndMinute=Long.MIN_VALUE;
  private void updateDial(JSONObject timer){
  if(focusRing==null)return;
  if(timer==null){focusRing.update(0f);return;}
  boolean elapsed="stopwatch".equals(timer.optString("clockMode"));
  long value=TimerMath.value(timer,SyncClock.now());
  if(elapsed){
   float target=Math.max(60000L,s.settings().optInt("focusMinutes",25)*60000L);
   focusRing.update(value/target);
  }else{
   long total=Math.max(1L,timer.optLong("totalMs"));
   focusRing.update((total-value)/(float)total);
  }
 }
 private void updateDialPhase(JSONObject timer){
  if(dialPhase==null)return;
  updateLabel(dialPhase,timer==null?"READY":!timer.optBoolean("running")?"PAUSED":"break".equals(timer.optString("mode"))?"BREAK":"FOCUS");
 }
 private void updateEndLabel(JSONObject timer){
  if(dialEnd==null)return;
  boolean elapsed=timer==null?"stopwatch".equals(mode):"stopwatch".equals(timer.optString("clockMode"));
  long end=elapsed?-1:timer==null?SyncClock.now()+s.settings().optInt("focusMinutes",25)*60000L:
    timer.optBoolean("running")?timer.optLong("endsAt"):-2;
  long minute=end<0?end:end/60000;
  if(lastEndMinute==minute)return;
  lastEndMinute=minute;
  String time=end<0?"":new java.text.SimpleDateFormat("HH:mm",Locale.US).format(new Date(end));
  updateLabel(dialEnd,elapsed?"Stopwatch":end<0?"Time left":"Ends "+NativeUI.formatTime(this,time));
 }
 private static final String[] HOME_SECTION_IDS={"goal","timer","awareness","checklist","stamps","tuition","extras"};
 private static final String[] HOME_SECTION_NAMES={"Daily Goal Ring","Focus Session Dial","Focus Awareness","Today’s Checklist","Study Photo Stamps","Today’s Classes","Find Your Rhythm & Widget"};
 private String homeSectionTitle(String id){
  for(int i=0;i<HOME_SECTION_IDS.length;i++)if(HOME_SECTION_IDS[i].equals(id))return HOME_SECTION_NAMES[i];
  return id;
 }
 private JSONObject loadHomeLayout(){
  JSONObject raw=J.obj(s.prefs.getString("homeLayout","{}"));
  JSONArray rawOrder=raw.optJSONArray("order");
  List<String> validIds=Arrays.asList(HOME_SECTION_IDS);
  List<String> order=new ArrayList<>();
  if(rawOrder!=null){
   for(int i=0;i<rawOrder.length();i++){
    String id=rawOrder.optString(i);
    if(validIds.contains(id)&&!order.contains(id))order.add(id);
   }
  }
  for(String id:HOME_SECTION_IDS)if(!order.contains(id))order.add(id);
  JSONArray rawHidden=raw.optJSONArray("hidden");
  JSONArray hidden=new JSONArray();
  Set<String> seenHidden=new LinkedHashSet<>();
  if(rawHidden!=null){
   for(int i=0;i<rawHidden.length();i++){
    String id=rawHidden.optString(i);
    if(validIds.contains(id)&&seenHidden.add(id))hidden.put(id);
   }
  }
  if(seenHidden.size()>=order.size())hidden=new JSONArray();
  JSONObject out=new JSONObject();
  JSONArray oArr=new JSONArray();for(String id:order)oArr.put(id);
  J.set(out,"order",oArr);
  J.set(out,"hidden",hidden);
  J.set(out,"greeting",raw.optString("greeting","").trim());
  J.set(out,"subtitle",raw.optString("subtitle","").trim());
  return out;
 }
 private void saveHomeLayout(JSONObject cfg){
  s.prefs.edit().putString("homeLayout",cfg.toString()).apply();
 }
 void showCustomizeTodayDialog(){
  JSONObject initial=loadHomeLayout();
  List<String> order=new ArrayList<>();
  JSONArray oArr=initial.optJSONArray("order");
  for(int i=0;i<oArr.length();i++)order.add(oArr.optString(i));
  Set<String> hidden=new LinkedHashSet<>();
  JSONArray hArr=initial.optJSONArray("hidden");
  for(int i=0;i<hArr.length();i++)hidden.add(hArr.optString(i));

  LinearLayout box=column();
  EditText greetEdit=field(box,"Custom Today greeting (leave blank for default)",initial.optString("greeting",""),false);
  greetEdit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
  EditText subEdit=field(box,"Custom Today subtitle / banner (optional)",initial.optString("subtitle",""),false);
  subEdit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(140)});
  button(box,"Customize Home Widget (Size & Glass)",()->GoalWidget.showCustomizeDialog(this),false);
  divider(box);
  TextView secHeader=text("Home sections & order",15,INK);secHeader.setTypeface(NativeUI.font(this,true));secHeader.setPadding(0,dp(8),0,dp(4));box.addView(secHeader);
  note(box,"Move sections Up or Down, or toggle Visible / Hidden. At least one section stays visible.");
  LinearLayout listBox=column();box.addView(listBox);

  final Runnable[] rebuild=new Runnable[1];
  rebuild[0]=()->{
   listBox.removeAllViews();
   for(int i=0;i<order.size();i++){
    final int idx=i;
    final String id=order.get(i);
    final boolean vis=!hidden.contains(id);
    LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
    row.setPadding(dp(10),dp(6),dp(6),dp(6));row.setBackground(NativeUI.wellCard(this,14));
    LinearLayout.LayoutParams rLp=new LinearLayout.LayoutParams(-1,-2);rLp.bottomMargin=dp(8);listBox.addView(row,rLp);

    CheckBox cb=NativeUI.check(this);cb.setText(homeSectionTitle(id));cb.setTextSize(14);
    cb.setTextColor(vis?INK:MUTED);cb.setChecked(vis);
    cb.setOnCheckedChangeListener((v,checked)->{
     if(!checked&&order.size()-hidden.size()<=1){v.setChecked(true);toast("Keep at least one section visible.");return;}
     if(checked)hidden.remove(id);else hidden.add(id);
     cb.setTextColor(checked?INK:MUTED);
    });
    row.addView(cb,new LinearLayout.LayoutParams(0,-2,1));

    Button up=new Button(this);up.setText("↑");up.setTextSize(16);up.setAllCaps(false);
    up.setTextColor(idx>0?INK:MUTED);up.setEnabled(idx>0);up.setAlpha(idx>0?1f:0.35f);
    up.setMinWidth(0);up.setMinimumWidth(0);up.setPadding(0,0,0,0);up.setStateListAnimator(null);
    up.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));up.setContentDescription("Move "+homeSectionTitle(id)+" up");
    up.setOnClickListener(v->{if(idx>0){Collections.swap(order,idx,idx-1);rebuild[0].run();}});
    row.addView(up,new LinearLayout.LayoutParams(dp(40),dp(44)));

    Button down=new Button(this);down.setText("↓");down.setTextSize(16);down.setAllCaps(false);
    down.setTextColor(idx<order.size()-1?INK:MUTED);down.setEnabled(idx<order.size()-1);down.setAlpha(idx<order.size()-1?1f:0.35f);
    down.setMinWidth(0);down.setMinimumWidth(0);down.setPadding(0,0,0,0);down.setStateListAnimator(null);
    down.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));down.setContentDescription("Move "+homeSectionTitle(id)+" down");
    down.setOnClickListener(v->{if(idx<order.size()-1){Collections.swap(order,idx,idx+1);rebuild[0].run();}});
    row.addView(down,new LinearLayout.LayoutParams(dp(40),dp(44)));
   }
  };
  rebuild[0].run();

  button(box,"Reset to Default",()->{
   order.clear();Collections.addAll(order,HOME_SECTION_IDS);
   hidden.clear();greetEdit.setText("");subEdit.setText("");
   rebuild[0].run();
  },false);

  showForm("Customize Today",box,()->{
   if(order.size()-hidden.size()<1)throw new IllegalStateException("Keep at least one section visible.");
   JSONObject out=new JSONObject();
   JSONArray nextOrder=new JSONArray();for(String id:order)nextOrder.put(id);
   JSONArray nextHidden=new JSONArray();for(String id:hidden)nextHidden.put(id);
   J.set(out,"order",nextOrder);J.set(out,"hidden",nextHidden);
   J.set(out,"greeting",greetEdit.getText().toString().trim());
   J.set(out,"subtitle",subEdit.getText().toString().trim());
   saveHomeLayout(out);
   render();
  });
 }
 void todayClassesCard(){
  LinearLayout classes=card();heading(classes,"Today’s classes");
  JSONArray schedules=s.all("schedule");
  long now=SyncClock.now();
  int shown=0;
  for(int i=0;i<schedules.length();i++){
   JSONObject sc=schedules.optJSONObject(i);if(sc==null||!sc.optBoolean("enabled"))continue;
   java.time.ZoneId zone;
   try{zone=java.time.ZoneId.of(sc.optString("timeZone",java.time.ZoneId.systemDefault().getId()));}catch(Exception e){zone=java.time.ZoneId.systemDefault();}
   java.time.LocalDate date=java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
   String day=date.toString();
   String startDate=sc.optString("startDate","");
   if(!startDate.isEmpty()&&day.compareTo(startDate)<0)continue;
   int dow=date.getDayOfWeek().getValue()%7;
   JSONArray days=J.arr(sc,"days");
   boolean match=false;
   for(int k=0;k<days.length();k++)if(days.optInt(k)==dow){match=true;break;}
   if(!match)continue;
   shown++;
   boolean skipped=false;
   JSONArray skip=J.arr(sc,"skipDates");
   for(int k=0;k<skip.length();k++)if(day.equals(skip.optString(k))){skipped=true;break;}
   TextView st=text(sc.optString("title","Class")+(skipped?" · Skipped today":""),15,skipped?MUTED:INK);
   st.setTypeface(NativeUI.font(this,true));st.setPadding(0,shown>1?dp(10):0,0,dp(8));classes.addView(st);
   if(!skipped){
    JSONArray blocks=J.arr(sc,"blocks");
    if(blocks.length()>0)for(int k=0;k<blocks.length();k++)scheduleBlock(classes,blocks.optJSONObject(k));
    else if(!sc.optString("time").isEmpty())note(classes,NativeUI.formatTime(this,sc.optString("time"))+" · "+J.duration(sc.optInt("minutes",60)*60000L));
   }
  }
  if(shown==0)note(classes,"No classes scheduled for today.");
  button(classes,shown==0?"Add weekly schedule":"Manage schedule",()->{page="Planner";planTab="schedule";render();},false);
 }
 void today(){
  JSONObject homeCfg=loadHomeLayout();
  String userName=s.settings().optString("name","").trim();
  String customGreeting=homeCfg.optString("greeting","").trim();
  String customSubtitle=homeCfg.optString("subtitle","").trim();
  LinearLayout headerRow=pair(content);headerRow.setGravity(Gravity.CENTER_VERTICAL);
  ((LinearLayout.LayoutParams)headerRow.getLayoutParams()).bottomMargin=dp(16);
  LinearLayout headerLeft=column();
  TextView day=note(headerLeft,new java.text.SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(new Date()));day.setTextSize(13);day.setPadding(0,dp(4),0,dp(6));
  TextView greeting=text(customGreeting.isEmpty()?(userName.isEmpty()?"Today":"Hello, "+userName):customGreeting,27,INK);greeting.setTypeface(NativeUI.font(this,true));greeting.setPadding(0,0,dp(8),customSubtitle.isEmpty()?0:dp(4));headerLeft.addView(greeting);
  if(!customSubtitle.isEmpty()){TextView sub=text(customSubtitle,13,MUTED);sub.setLineSpacing(dp(2),1);sub.setPadding(0,0,dp(8),0);headerLeft.addView(sub);}
  headerRow.addView(headerLeft,new LinearLayout.LayoutParams(0,-2,1));
  Button customizeBtn=new Button(this);customizeBtn.setAllCaps(false);customizeBtn.setText("Customize");customizeBtn.setTextSize(12);customizeBtn.setTypeface(NativeUI.font(this,true));
  customizeBtn.setTextColor(NativeUI.buttonInk(this,INK));customizeBtn.setMinWidth(0);customizeBtn.setMinimumWidth(0);customizeBtn.setMinHeight(dp(40));customizeBtn.setMinimumHeight(dp(40));
  customizeBtn.setPadding(dp(14),dp(8),dp(14),dp(8));customizeBtn.setBackground(NativeUI.liquidButton(this,false));customizeBtn.setStateListAnimator(null);
  NativeUI.attachPressDepth(customizeBtn);customizeBtn.setContentDescription("Customize Today layout and widget");
  customizeBtn.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);showCustomizeTodayDialog();});
  LinearLayout.LayoutParams cLp=new LinearLayout.LayoutParams(-2,-2);cLp.leftMargin=dp(8);headerRow.addView(customizeBtn,cLp);

  JSONArray order=homeCfg.optJSONArray("order");
  Set<String> hidden=new HashSet<>();
  JSONArray hArr=homeCfg.optJSONArray("hidden");
  for(int i=0;i<hArr.length();i++)hidden.add(hArr.optString(i));
  View checklistCard=null;

  for(int i=0;i<order.length();i++){
   String sec=order.optString(i);
   if(hidden.contains(sec))continue;
   if("goal".equals(sec)){
    hero=new GoalHero(this);LinearLayout.LayoutParams artLp=new LinearLayout.LayoutParams(-1,-2);artLp.bottomMargin=dp(16);
    hero.setOnClickListener(v->durationDialog("Daily study goal",s.settings().optInt("dailyGoal",120),false,n->{JSONObject j=s.settings();J.set(j,"dailyGoal",n);s.put("settings_profile",j);refreshHero();}));refreshHero();
    content.addView(hero,artLp);
   }else if("timer".equals(sec)){
    timerCard=card();timerCard.setTag("coach_timer");timerCard.setBackground(NativeUI.glass(this,AppAppearance.surface(this),28,LiquidSurface.HERO));LinearLayout timerHeading=pair(timerCard);timerHeading.setGravity(Gravity.CENTER_VERTICAL);TextView studio=text("Focus session",20,INK);studio.setTypeface(NativeUI.font(this,true));timerHeading.addView(studio,new LinearLayout.LayoutParams(0,-2,1));Button options=new Button(this);options.setText("⋯");options.setTextSize(24);options.setTextColor(MUTED);options.setMinWidth(0);options.setMinimumWidth(0);options.setPadding(0,0,0,0);options.setStateListAnimator(null);options.setContentDescription("Focus session options");options.setBackground(NativeUI.flatRipple(this,0x00ffffff,12));timerHeading.addView(options,new LinearLayout.LayoutParams(dp(48),dp(44)));options.setOnClickListener(v->focusOptions());JSONObject t=s.timer();shownTimer=t;
    if("pomodoro".equals(mode))mode="countdown";
    boolean largeType=getResources().getConfiguration().fontScale>=1.3f;LinearLayout choices=new LinearLayout(this);choices.setOrientation(largeType?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);choices.setPadding(dp(4),dp(4),dp(4),dp(4));choices.setBackground(NativeUI.bg(AppAppearance.well(this),16));
    for(String m:new String[]{"countdown","stopwatch"}){boolean selected=(t==null?mode:("pomodoro".equals(t.optString("extensionMode"))?"countdown":t.optString("extensionMode"))).equals(m);Button b=new Button(this);b.setAllCaps(false);b.setText(m.equals("countdown")?"Timer":"Stopwatch");b.setTextSize(12);b.setPadding(dp(4),dp(10),dp(4),dp(10));b.setMinHeight(dp(48));b.setSingleLine(false);b.setMaxLines(2);b.setMinWidth(0);b.setMinimumWidth(0);b.setTypeface(NativeUI.font(this,selected));b.setTextColor(NativeUI.buttonInk(this,selected?INK:MUTED));b.setSelected(selected);b.setStateListAnimator(null);b.setBackground(selected?NativeUI.selection(this,AppAppearance.surface(this),12):NativeUI.flatRipple(this,0x00ffffff,12));LinearLayout.LayoutParams choiceLp=new LinearLayout.LayoutParams(largeType?-1:0,-2,largeType?0:1);choiceLp.setMargins(dp(2),0,dp(2),0);choices.addView(b,choiceLp);b.setEnabled(t==null);b.setOnClickListener(v->{mode=m;render();});}timerCard.addView(choices);
    FrameLayout dial=new FrameLayout(this);
    LinearLayout.LayoutParams faceLp=new LinearLayout.LayoutParams(-1,-2);
    faceLp.setMargins(0,dp(10),0,dp(8));
    timerCard.addView(dial,faceLp);
    if(!largeType){
     focusRing=new NativeUI.FocusRing(this);
     dial.addView(focusRing,new FrameLayout.LayoutParams(dp(236),dp(236),Gravity.CENTER));
     updateDial(t);
    }
    LinearLayout face=column();
    face.setGravity(Gravity.CENTER);
    if(!largeType){
     TextView phase=text("",11,MUTED);
     phase.setLetterSpacing(.14f);phase.setGravity(Gravity.CENTER);
     phase.setTypeface(NativeUI.font(this,true));
     dialPhase=phase;face.addView(phase);
     updateDialPhase(t);
    }
    timerText=text(t==null?J.clock("stopwatch".equals(mode)?0:s.settings().optInt("focusMinutes",25)*60000L):TimerMath.clock(t,SyncClock.now()),52,INK);
    timerText.setGravity(Gravity.CENTER);timerText.setTypeface(NativeUI.font(this,false));
    timerText.setLetterSpacing(-.04f);timerText.setFontFeatureSettings("tnum");
    timerText.setIncludeFontPadding(false);timerText.setMaxLines(1);
    timerText.setAutoSizeTextTypeUniformWithConfiguration(19,54,1,android.util.TypedValue.COMPLEX_UNIT_SP);
    face.addView(timerText,new LinearLayout.LayoutParams(-1,largeType?dp(96):dp(68)));
    if(!largeType){
     dialEnd=text("",12,MUTED);dialEnd.setGravity(Gravity.CENTER);dialEnd.setMaxLines(1);
     face.addView(dialEnd);updateEndLabel(t);
    }
    dial.addView(face,new FrameLayout.LayoutParams(largeType?-1:dp(192),-2,Gravity.CENTER));
    timerCaption=note(timerCard,t==null?s.prefs.getString("sessionTag","Self study"):t.optString("pauseReason",t.optString("tag","Self study")));timerCaption.setGravity(17);timerCaption.setTextSize(13);timerCaption.setPadding(0,dp(2),0,dp(4));if(t==null){if(!"stopwatch".equals(mode)){timerText.setContentDescription(timerText.getText()+". Tap to change duration");timerText.setOnClickListener(v->editFocusDuration());}timerCaption.setContentDescription("Session tag. Tap to change");timerCaption.setOnClickListener(v->editSessionTag());}
    toggle=button(timerCard,t==null?"Start focusing":t.optBoolean("running")?"Pause session":"Continue session",()->{if(s.timer()==null){engine.start(mode,s.settings().optInt("focusMinutes",25),"Focus",s.prefs.getString("sessionTag","Self study"));playAssetSfx("media/start.wav");}else engine.toggle();GoalWidget.updateAll(this);syncCloudNow();render();},true);toggle.setCompoundDrawablePadding(dp(8));toggle.setEnabled(!GoalProjection.protectedTimer(t,SyncClock.now()));
    if(t!=null){finish=button(timerCard,"Finish & save",()->{final long rawDone=TimerMath.credit(t,SyncClock.now());final long doneMs=rawDone>0?rawDone:Math.max(1000L,t.optLong("elapsedMs"));final boolean wasFocus="focus".equals(t.optString("mode"));final RectF srcRect=captureTimerWindowRect();final float fillFrac=focusRing!=null?focusRing.getProgress():1f;engine.finish(false);GoalWidget.updateAll(this);syncCloudNow();netPool.execute(this::publishGlobalStatsSync);render();if(wasFocus)triggerAshToGoal(doneMs,srcRect,fillFrac);},false);finish.setEnabled(!GoalProjection.protectedTimer(t,SyncClock.now()));}
    if(t!=null&&!Settings.canDrawOverlays(this))button(timerCard,"Enable floating timer",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))),false);
   }else if("awareness".equals(sec)){
    LinearLayout monitor=card();heading(monitor,"Focus awareness");activityText=note(monitor,"");if(!UsageReader.allowed(this))button(monitor,"Enable Usage access",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),true);actionRow(monitor,"Activity & daily usage","See app categories and time spent",()->{page="Activity";render();});updateActivity();
   }else if("checklist".equals(sec)){
    checklistCard=checklist();
   }else if("stamps".equals(sec)){
    String sDay=stampDayKey.isEmpty()?J.day(SyncClock.now()):stampDayKey;
    LinearLayout stampCard=FocusStamps.journalCard(this,s,sDay,nextDay->{stampDayKey=nextDay;render();});
    LinearLayout.LayoutParams stLp=new LinearLayout.LayoutParams(-1,-2);stLp.bottomMargin=dp(16);content.addView(stampCard,stLp);
   }else if("tuition".equals(sec)){
    todayClassesCard();
   }else if("extras".equals(sec)){
    LinearLayout extras=card();heading(extras,"Find your rhythm");LinearLayout extraRow=pair(extras);chip(half(extraRow,false),"Take photo stamp",()->promptAddPhotoStamp(J.day(SyncClock.now()),true));chip(half(extraRow,true),"Ambient sounds",this::sounds);LinearLayout extraRow2=pair(extras);chip(half(extraRow2,false),"Focus medals",this::medals);chip(half(extraRow2,true),"Leaderboard",()->{activityTab="leaderboard";page="Activity";render();});
    button(extras,"Customize Today",this::showCustomizeTodayDialog,false);
    button(extras,"Widget style & glass",()->GoalWidget.showCustomizeDialog(this),false);
    button(extras,"Add your home-screen widget",this::pinWidget,false);
   }
  }
  if(timerCard!=null&&checklistCard!=null&&getResources().getConfiguration().screenWidthDp>=600&&getResources().getConfiguration().fontScale<1.3f){
   pairTodayCards(timerCard,checklistCard);
  }
  if(s.prefs.getBoolean("legacyHistory",false)){LinearLayout migration=card();heading(migration,"Bring your history");note(migration,"Pair a connected device or import your previous backup.");button(migration,"Backup & device controls",()->{page="Settings";render();},true);}
 }
 void testsTab(){
  if(activePaper!=null){ntaRunnerView();return;}
  subTabSwitcher(new String[]{"lab","global","analytics"},new String[]{"Test Lab","Global & Rank","Analytics & AIR"},testSubTab,k->{testSubTab=k;render();});
  if("global".equals(testSubTab)){globalTestsView();return;}
  if("analytics".equals(testSubTab)){testAnalyticsView();return;}

  List<JeeSyllabusCatalog.Chapter> allCh=JeeSyllabusCatalog.chapters(this);
  List<String> activeSubs=testSubs.isEmpty()?Arrays.asList("Physics","Chemistry","Maths"):new ArrayList<>(testSubs);
  List<JeeSyllabusCatalog.Chapter> filteredCh=new ArrayList<>();
  for(JeeSyllabusCatalog.Chapter ch:allCh){
   if(!activeSubs.contains(ch.subject))continue;
   if(!"all".equals(testClass)&&!String.valueOf(ch.classLevel).equals(testClass))continue;
   if(!testBranches.isEmpty()&&!testBranches.contains(JeeQuestionBank.branchOf(ch)))continue;
   filteredCh.add(ch);
  }

  LinearLayout labCard=card();heading(labCard,"JEE Test Lab · 20,000+ Questions");
  note(labCard,"Multi-select any Subjects (e.g. Physics + Maths), any Branches (e.g. Algebra + Trigonometry), and 20+ syllabus topics per chapter.");
  actionRow(labCard,"Exam Mode","advanced".equals(testMode)?"JEE Advanced (+4 / -2)":"JEE Main (+4 / -1)",()->{testMode="main".equals(testMode)?"advanced":"main";render();});
  actionRow(labCard,"Class Scope","all".equals(testClass)?"Class 11 + 12":"Class "+testClass,()->{
   String[] opts={"Class 11 + 12","Class 11","Class 12"},vals={"all","11","12"};
   builder().setTitle("Class").setItems(opts,(d,n)->{testClass=vals[n];testChapterIds.clear();testSubtopicIds.clear();render();}).show();
  });

  // Multi-select Subject Menus (All PCM, Physics, Chemistry, Maths)
  LinearLayout subRow=pair(labCard);
  boolean all3=testSubs.size()==3;
  chip(half(subRow,false),(all3?"✓ ":"")+"All (PCM)",()->{testSubs.clear();testSubs.addAll(Arrays.asList("Physics","Chemistry","Maths"));testBranches.clear();testChapterIds.clear();testSubtopicIds.clear();render();});
  String[] subs={"Physics","Chemistry","Maths"};
  for(int i=0;i<3;i++){
   final String sb=subs[i];
   boolean on=testSubs.contains(sb);
   chip(half(subRow,i==2),(on?"✓ ":"")+sb,()->{
    if(testSubs.contains(sb)&&testSubs.size()>1)testSubs.remove(sb);else testSubs.add(sb);
    testBranches.clear();testChapterIds.clear();testSubtopicIds.clear();render();
   });
  }

  // Multi-select Branch selector (Algebra + Trigonometry, etc.)
  List<String> availBranches=new ArrayList<>();
  if(activeSubs.contains("Physics"))availBranches.addAll(Arrays.asList("Mechanics","Electrodynamics","Thermal & Waves","Optics & Modern"));
  if(activeSubs.contains("Chemistry"))availBranches.addAll(Arrays.asList("Physical","Organic","Inorganic"));
  if(activeSubs.contains("Maths"))availBranches.addAll(Arrays.asList("Algebra","Trigonometry","Calculus","Coordinate Geometry","Vectors & 3D"));
  actionRow(labCard,"Subject Branches (Multi-Select)",testBranches.isEmpty()?"All Branches":TextUtils.join(" + ",testBranches),()->chooseTestBranchesDialog(availBranches));

  actionRow(labCard,"Chapters & 10+ Syllabus Topics",testChapterIds.isEmpty()?"All "+filteredCh.size()+" chapters · All topics (Default)":testChapterIds.size()+" chapters selected",()->chooseTestChaptersDialog(filteredCh));
  actionRow(labCard,"Difficulty & Language",testDiff.toUpperCase(Locale.US)+" · "+("hi".equals(testLang)?"हिन्दी":"gu".equals(testLang)?"ગુજરાતી":"English"),()->{
   LinearLayout box=column();
   Spinner ds=new Spinner(this);ds.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"main","advanced","easy","mixed"}));box.addView(ds);
   Spinner ls=new Spinner(this);ls.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"en (English)","hi (हिन्दी)","gu (ગુજરાતી)"}));box.addView(ls);
   showForm("Difficulty & Language",box,()->{testDiff=ds.getSelectedItem().toString();testLang=ls.getSelectedItemPosition()==1?"hi":ls.getSelectedItemPosition()==2?"gu":"en";render();});
  });
  actionRow(labCard,"Questions, Timer & Source Mix",testCount+" Q · "+testDur+" min · "+pctPyq+"% PYQ / "+pctRef+"% Ref / "+pctConcept+"% Concept / "+pctNew+"% New",this::testMixDialog);

  button(labCard,"Start NTA Test ("+testCount+" Q · "+testDur+" min)",()->startCustomNtaTest(false),true);
  if(JeeQuestionBank.OWNER_EMAIL.equalsIgnoreCase(cloud.googleEmail())){
   button(labCard,"Publish Weekly Global Test (Owner)",()->startCustomNtaTest(true),false);
  }
 }
 void chooseTestBranchesDialog(List<String> avail){
  LinearLayout box=column();
  button(box,"All Branches (Default)",()->{testBranches.clear();testChapterIds.clear();testSubtopicIds.clear();if(dialog!=null)dialog.dismiss();render();},true);
  for(String br:avail){
   CheckBox cb=NativeUI.check(this);cb.setText(br);cb.setTextColor(INK);
   cb.setChecked(testBranches.contains(br));
   cb.setOnCheckedChangeListener((v,on)->{if(on)testBranches.add(br);else testBranches.remove(br);testChapterIds.clear();testSubtopicIds.clear();});
   box.addView(cb);
  }
  showForm("Select Branches (e.g. Algebra + Trigonometry)",box,this::render);
 }
 void chooseTestChaptersDialog(List<JeeSyllabusCatalog.Chapter> list){
  LinearLayout box=column();
  button(box,"Select All Topics & Chapters (Default)",()->{testChapterIds.clear();testSubtopicIds.clear();if(dialog!=null)dialog.dismiss();render();toast("All topics selected by default.");},true);
  for(JeeSyllabusCatalog.Chapter ch:list){
   int subCount=0;for(JeeSyllabusCatalog.Topic t:ch.topics)subCount+=t.subtopics.size();
   CheckBox cb=NativeUI.check(this);
   cb.setText("Cl "+ch.classLevel+" "+ch.subject+" · "+ch.title+" ("+subCount+" topics)");cb.setTextColor(INK);
   cb.setChecked(testChapterIds.contains(ch.id));
   cb.setOnCheckedChangeListener((v,on)->{if(on)testChapterIds.add(ch.id);else testChapterIds.remove(ch.id);});
   box.addView(cb);
   Button tBtn=new Button(this);tBtn.setText("Pick "+subCount+" syllabus topics in "+ch.title+" (Default: All)");tBtn.setAllCaps(false);tBtn.setTextSize(12);tBtn.setTextColor(GREEN);tBtn.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));tBtn.setStateListAnimator(null);
   tBtn.setOnClickListener(v->chooseChapterTopicsDialog(ch));
   box.addView(tBtn);
  }
  showInfo("Choose Chapters & Topics",box);
 }
 void chooseChapterTopicsDialog(JeeSyllabusCatalog.Chapter ch){
  LinearLayout box=column();
  button(box,"Default: All Syllabus Topics Selected",()->{for(JeeSyllabusCatalog.Topic t:ch.topics)for(JeeSyllabusCatalog.Subtopic st:t.subtopics)testSubtopicIds.remove(st.id);toast("All topics in "+ch.title+" enabled.");if(dialog!=null)dialog.dismiss();},true);
  for(JeeSyllabusCatalog.Topic t:ch.topics){
   note(box,t.title);
   for(JeeSyllabusCatalog.Subtopic st:t.subtopics){
    CheckBox cb=NativeUI.check(this);cb.setText(st.title);cb.setTextColor(INK);
    cb.setChecked(testSubtopicIds.isEmpty()||testSubtopicIds.contains(st.id));
    cb.setOnCheckedChangeListener((v,on)->{if(on)testSubtopicIds.add(st.id);else testSubtopicIds.remove(st.id);});
    box.addView(cb);
   }
  }
  showInfo(ch.title+" · Syllabus Topics",box);
 }
 void testMixDialog(){
  LinearLayout box=column();
  EditText qIn=field(box,"Total Questions (3–90)",String.valueOf(testCount),true);
  EditText dIn=field(box,"Duration minutes (e.g. 180 for 3h)",String.valueOf(testDur),true);
  EditText pIn=field(box,"PYQ %",String.valueOf(pctPyq),true);
  EditText rIn=field(box,"Reference Books %",String.valueOf(pctRef),true);
  EditText cIn=field(box,"Concept-Based %",String.valueOf(pctConcept),true);
  EditText nIn=field(box,"New Questions %",String.valueOf(pctNew),true);
  showForm("Test Generator Mix & Timer",box,()->{
   testCount=Math.max(3,Math.min(90,Integer.parseInt(qIn.getText().toString().trim())));
   testDur=Math.max(5,Math.min(360,Integer.parseInt(dIn.getText().toString().trim())));
   pctPyq=Math.max(0,Math.min(100,Integer.parseInt(pIn.getText().toString().trim())));
   pctRef=Math.max(0,Math.min(100,Integer.parseInt(rIn.getText().toString().trim())));
   pctConcept=Math.max(0,Math.min(100,Integer.parseInt(cIn.getText().toString().trim())));
   pctNew=Math.max(0,Math.min(100,Integer.parseInt(nIn.getText().toString().trim())));
   render();
  });
 }
 void startCustomNtaTest(boolean publishGlobal){
  List<String> subs=testSubs.isEmpty()?Arrays.asList("Physics","Chemistry","Maths"):new ArrayList<>(testSubs);
  String subLabel=subs.size()==3?"PCM":TextUtils.join(" + ",subs);
  String title=("advanced".equals(testMode)?"JEE Adv":"JEE Main")+" · "+subLabel+" ("+testCount+"Q)";
  Set<String> effCh=new LinkedHashSet<>(testChapterIds);
  if(effCh.isEmpty()&&!testBranches.isEmpty()){
   for(JeeSyllabusCatalog.Chapter ch:JeeSyllabusCatalog.chapters(this)){
    if(subs.contains(ch.subject)&&("all".equals(testClass)||String.valueOf(ch.classLevel).equals(testClass))&&testBranches.contains(JeeQuestionBank.branchOf(ch)))effCh.add(ch.id);
   }
  }
  JSONObject paper=JeeQuestionBank.generatePaper(this,title,testMode,subs,testClass,effCh,testSubtopicIds,testCount,testDur,testDiff,pctPyq,pctRef,pctConcept,pctNew,testLang);
  if(publishGlobal){ownerCurateDialog(paper);return;}
  launchNtaPaper(paper);
 }
 void ownerCurateDialog(JSONObject paper){
  JSONArray qs=paper.optJSONArray("questions");if(qs==null)return;
  LinearLayout box=column();
  EditText titleIn=field(box,"Global Exam Title","Weekly Global Test ("+J.day(SyncClock.now())+")",false);
  Set<String> picked=new LinkedHashSet<>();
  for(int i=0;i<qs.length();i++)picked.add(qs.optJSONObject(i).optString("id"));
  for(int i=0;i<qs.length();i++){
   JSONObject q=qs.optJSONObject(i);String qid=q.optString("id");
   CheckBox cb=NativeUI.check(this);
   cb.setText("Q"+(i+1)+" · "+q.optString("subject")+" · "+q.optString("chapterTitle")+(q.has("diagram")?" [Diagram]":"")+"\n"+q.optString("stem"));
   cb.setTextColor(INK);cb.setChecked(true);
   cb.setOnCheckedChangeListener((v,on)->{if(on)picked.add(qid);else picked.remove(qid);});
   box.addView(cb);
  }
  showForm("Owner: Select Exam Questions",box,()->{
   JSONArray selQs=new JSONArray();
   for(int i=0;i<qs.length();i++){JSONObject q=qs.optJSONObject(i);if(picked.contains(q.optString("id")))selQs.put(q);}
   if(selQs.length()==0){toast("Select at least 1 question.");return;}
   J.set(paper,"isGlobal",true);J.set(paper,"questions",selQs);
   String t=titleIn.getText().toString().trim();if(!t.isEmpty())J.set(paper,"title",t);
   JSONObject lab=JeeQuestionBank.loadLab(this);
   JSONArray gt=lab.optJSONArray("globalTests"),next=new JSONArray();next.put(paper);
   if(gt!=null)for(int i=0;i<Math.min(19,gt.length());i++)next.put(gt.optJSONObject(i));
   J.set(lab,"globalTests",next);JeeQuestionBank.saveLab(this,lab);
   testSubTab="global";render();toast("Published Global Exam ("+selQs.length()+"Q)!");
  });
 }
 void launchNtaPaper(JSONObject paper){
  activePaper=paper;runAnswers.clear();runVisited.clear();runMarked.clear();
  runQIdx=0;runSec="all";testSwitchWarnings=0;
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  JSONArray subs=paper.optJSONArray("subjects");
  runSub=(subs!=null&&subs.length()>0)?subs.optString(0,"Chemistry"):"Chemistry";
  testEndMs=System.currentTimeMillis()+paper.optInt("durationMinutes",60)*60000L;
  JSONArray qs=paper.optJSONArray("questions");
  if(qs!=null&&qs.length()>0)runVisited.add(qs.optJSONObject(0).optString("id"));
  render();
 }
 void ntaRunnerView(){
  if(Build.VERSION.SDK_INT>=24&&isInMultiWindowMode()){
   LinearLayout lock=card();heading(lock,"Split-Screen Disabled");
   note(lock,"Split-screen and multi-window mode are blocked during an active NTA test. Please exit split-screen to resume your exam.");
   button(lock,"Submit Test Now",this::submitNtaPaper,true);
   return;
  }
  JSONArray qs=activePaper.optJSONArray("questions");if(qs==null||qs.length()==0){activePaper=null;render();return;}
  if(runQIdx>=qs.length())runQIdx=0;
  JSONObject q=qs.optJSONObject(runQIdx);String qId=q.optString("id");
  long remSec=Math.max(0,(testEndMs-System.currentTimeMillis())/1000L);
  LinearLayout topCard=card();
  heading(topCard,activePaper.optString("title")+" · "+String.format(Locale.US,"%02d:%02d:%02d",remSec/3600,(remSec%3600)/60,remSec%60));
  button(topCard,"Submit Test",this::submitNtaPaper,true);

  // 3 Subject Buttons
  JSONArray subs=activePaper.optJSONArray("subjects");
  if(subs!=null&&subs.length()>0){
   LinearLayout sRow=pair(topCard);
   for(int i=0;i<subs.length();i++){final String sb=subs.optString(i);Button b=chip(half(sRow,i==subs.length()-1),(sb.equals(runSub)?"✓ ":"")+sb,()->{
    runSub=sb;for(int k=0;k<qs.length();k++)if(sb.equals(qs.optJSONObject(k).optString("subject"))){runQIdx=k;runVisited.add(qs.optJSONObject(k).optString("id"));break;}render();
   });b.setEnabled(!sb.equals(runSub));}
  }
  // 2 Sections: MCQ & Integer
  LinearLayout secRow=pair(topCard);
  String[] sk={"all","mcq","integer"},sn={"All","Sec A · MCQ","Sec B · Integer"};
  for(int i=0;i<3;i++){final String k=sk[i];Button b=chip(half(secRow,i==2),(k.equals(runSec)?"✓ ":"")+sn[i],()->{runSec=k;render();});b.setEnabled(!k.equals(runSec));}

  LinearLayout qCard=card();
  boolean showMeta=s.settings().optBoolean("showTestChapterTag",true);
  heading(qCard,"Q"+(runQIdx+1)+"/"+qs.length()+" · "+("integer".equals(q.optString("qType"))?"Integer":"MCQ")+" (+"+q.optInt("marks")+"/-"+q.optInt("negative")+")");
  if(showMeta)note(qCard,q.optString("chapterTitle")+" · "+q.optString("sourceLabel"));
  TextView stem=text(q.optString("stem"),16,INK);stem.setPadding(0,dp(4),0,dp(8));qCard.addView(stem);
  if(q.has("diagram"))qCard.addView(diagramView(q.optJSONObject("diagram")));

  EditText intInput=null;
  String curAns=runAnswers.getOrDefault(qId,"");
  if("integer".equals(q.optString("qType"))){
   intInput=field(qCard,"Enter Numerical / Integer Answer",curAns,true);
  }else{
   JSONArray opts=q.optJSONArray("options");
   if(opts!=null)for(int oi=0;oi<opts.length();oi++){
    final int idx=oi;boolean picked=String.valueOf(oi).equals(curAns);
    button(qCard,"("+((char)('A'+oi))+")  "+opts.optString(oi),()->{runAnswers.put(qId,String.valueOf(idx));runVisited.add(qId);render();},picked);
   }
  }
  final EditText fInt=intInput;
  // 3 Classic NTA Action Buttons
  LinearLayout act1=pair(qCard);
  button(half(act1,false),"Save & Next",()->{
   if(fInt!=null)runAnswers.put(qId,fInt.getText().toString().trim());
   runVisited.add(qId);if(runQIdx+1<qs.length())runQIdx++;
   runVisited.add(qs.optJSONObject(runQIdx).optString("id"));render();
  },true);
  button(half(act1,true),"Mark for Review",()->{
   if(fInt!=null)runAnswers.put(qId,fInt.getText().toString().trim());
   runVisited.add(qId);runMarked.add(qId);if(runQIdx+1<qs.length())runQIdx++;
   runVisited.add(qs.optJSONObject(runQIdx).optString("id"));render();
  },false);
  button(qCard,"Clear Response",()->{runAnswers.remove(qId);runMarked.remove(qId);render();},false);

  // Classic NTA Question Palette
  LinearLayout palCard=card();heading(palCard,"Question Palette");
  note(palCard,"Green = Answered · Red = Not Answered · Purple = Marked · Gray = Not Visited");
  LinearLayout grid=null;int col=0;
  for(int i=0;i<qs.length();i++){
   JSONObject pq=qs.optJSONObject(i);
   if(!"All".equals(runSub)&&!runSub.equals(pq.optString("subject")))continue;
   if(!"all".equals(runSec)&&!runSec.equals(pq.optString("qType")))continue;
   if(col%5==0){grid=pair(palCard);}
   final int jumpIdx=i;String pid=pq.optString("id");
   boolean hasAns=!runAnswers.getOrDefault(pid,"").trim().isEmpty(),mk=runMarked.contains(pid),vis=runVisited.contains(pid);
   int bg=mk?0xff6d4aa6:hasAns?0xff2d7a47:vis?0xffb94238:AppAppearance.well(this);
   Button pb=new Button(this);pb.setText(String.valueOf(i+1));pb.setTextSize(12);pb.setTextColor((mk||hasAns||vis)?0xffffffff:INK);
   pb.setBackground(NativeUI.bg(bg,10));pb.setStateListAnimator(null);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(40),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));
   grid.addView(pb,lp);pb.setOnClickListener(v->{runQIdx=jumpIdx;runVisited.add(pid);render();});
   col++;
  }
 }
 View diagramView(JSONObject diag){
  View v=new View(this){
   @Override protected void onDraw(Canvas c){
    super.onDraw(c);
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(INK);
    Paint acc=new Paint(p);acc.setColor(GREEN);
    Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);tp.setColor(INK);tp.setTextSize(dp(11));tp.setTextAlign(Paint.Align.CENTER);
    int w=getWidth(),h=getHeight();
    String k=diag==null?"":diag.optString("kind");
    if("circuit".equals(k)){
     c.drawRect(w*0.15f,h*0.2f,w*0.85f,h*0.75f,p);
     c.drawRect(w*0.32f,h*0.12f,w*0.62f,h*0.28f,acc);
    }else if("lens".equals(k)){
     c.drawLine(w*0.1f,h*0.5f,w*0.9f,h*0.5f,p);
     c.drawOval(new RectF(w*0.47f,h*0.15f,w*0.53f,h*0.85f),acc);
     c.drawLine(w*0.2f,h*0.25f,w*0.5f,h*0.25f,acc);c.drawLine(w*0.5f,h*0.25f,w*0.8f,h*0.7f,acc);
    }else if("pulley".equals(k)){
     Path tri=new Path();tri.moveTo(w*0.15f,h*0.78f);tri.lineTo(w*0.68f,h*0.78f);tri.lineTo(w*0.68f,h*0.24f);tri.close();c.drawPath(tri,p);
     c.drawCircle(w*0.68f,h*0.2f,dp(9),acc);
    }else if("ring".equals(k)){
     Path hex=new Path();float cx=w*0.5f,cy=h*0.46f,r=dp(26);
     for(int i=0;i<6;i++){float x=(float)(cx+r*Math.cos(i*Math.PI/3)),y=(float)(cy+r*Math.sin(i*Math.PI/3));if(i==0)hex.moveTo(x,y);else hex.lineTo(x,y);}
     hex.close();c.drawPath(hex,p);c.drawCircle(cx,cy,dp(14),acc);
    }else{
     c.drawLine(w*0.15f,h*0.75f,w*0.85f,h*0.75f,p);c.drawLine(w*0.15f,h*0.15f,w*0.15f,h*0.75f,p);
     Path curve=new Path();curve.moveTo(w*0.2f,h*0.25f);curve.quadTo(w*0.48f,h*0.7f,w*0.82f,h*0.65f);c.drawPath(curve,acc);
    }
    if(diag!=null)c.drawText(diag.optString("label1")+" · "+diag.optString("label2")+" · "+diag.optString("label3"),w*0.5f,h*0.93f,tp);
   }
  };
  v.setBackground(NativeUI.surface(this,AppAppearance.well(this),12));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(120));lp.bottomMargin=dp(10);v.setLayoutParams(lp);
  return v;
 }
 void submitNtaPaper(){
  if(activePaper==null)return;
  getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
  JSONObject res=JeeQuestionBank.evaluate(activePaper,runAnswers);
  J.set(res,"title",activePaper.optString("title"));J.set(res,"date",J.day(SyncClock.now()));
  JSONObject lab=JeeQuestionBank.loadLab(this);
  JSONArray atts=lab.optJSONArray("attempts"),next=new JSONArray();next.put(res);
  if(atts!=null)for(int i=0;i<Math.min(49,atts.length());i++)next.put(atts.optJSONObject(i));
  J.set(lab,"attempts",next);
  if(activePaper.optBoolean("isGlobal")){
   JSONObject lbs=lab.optJSONObject("leaderboards");if(lbs==null)lbs=new JSONObject();
   String tid=activePaper.optString("id");JSONArray b=lbs.optJSONArray(tid);if(b==null)b=new JSONArray();
   b.put(J.o("name",s.settings().optString("name",cloud.googleName()),"score",res.optInt("score"),"maxScore",res.optInt("maxScore"),"accuracy",res.optInt("accuracy")));
   J.set(lbs,tid,b);J.set(lab,"leaderboards",lbs);
  }
  JeeQuestionBank.saveLab(this,lab);
  lastTestAttempt=res;activePaper=null;testSubTab="analytics";render();
  toast("Submitted! Score: "+res.optInt("score")+"/"+res.optInt("maxScore"));
 }
 void globalTestsView(){
  JSONObject lab=JeeQuestionBank.loadLab(this);
  JSONArray gt=lab.optJSONArray("globalTests");
  LinearLayout card=card();heading(card,"Owner Global Tests & Weekly Rank");
  if(gt==null||gt.length()==0){note(card,"No global weekly tests published yet."+(JeeQuestionBank.OWNER_EMAIL.equalsIgnoreCase(cloud.googleEmail())?" Create one from Test Lab!":""));return;}
  JSONObject lbs=lab.optJSONObject("leaderboards");
  for(int i=0;i<gt.length();i++){
   JSONObject t=gt.optJSONObject(i);if(t==null)continue;
   LinearLayout row=card();heading(row,t.optString("title"));
   note(row,t.optJSONArray("questions").length()+" Questions · "+t.optInt("durationMinutes")+" min");
   button(row,"Attempt Test",()->launchNtaPaper(t),true);
   JSONArray b=lbs==null?null:lbs.optJSONArray(t.optString("id"));
   if(b!=null&&b.length()>0)for(int r=0;r<Math.min(10,b.length());r++){JSONObject e=b.optJSONObject(r);note(row,"#"+(r+1)+" "+e.optString("name")+" — "+e.optInt("score")+"/"+e.optInt("maxScore")+" ("+e.optInt("accuracy")+"%)");}
  }
 }
 void testAnalyticsView(){
  JSONObject lab=JeeQuestionBank.loadLab(this);
  JSONObject att=lastTestAttempt!=null?lastTestAttempt:(lab.optJSONArray("attempts").length()>0?lab.optJSONArray("attempts").optJSONObject(0):null);
  LinearLayout card=card();
  if(att==null){heading(card,"Performance Analytics");note(card,"Complete a test in Test Lab to view AIR estimate, subject breakdown, and AI weak-area suggestions.");return;}
  heading(card,att.optString("title")+" · Est. AIR #"+att.optInt("estAir"));
  note(card,"Score: "+att.optInt("score")+"/"+att.optInt("maxScore")+" ("+att.optString("percentile")+"%ile)\nAccuracy: "+att.optInt("accuracy")+"% · Correct: "+att.optInt("correct")+" · Wrong: "+att.optInt("wrong")+" · Skipped: "+att.optInt("skipped"));
  JSONObject bySub=att.optJSONObject("bySubject");
  if(bySub!=null){
   Iterator<String> it=bySub.keys();
   while(it.hasNext()){String k=it.next();JSONObject d=bySub.optJSONObject(k);note(card,k+": "+d.optInt("score")+"/"+d.optInt("max")+" ("+d.optInt("correct")+"✓ "+d.optInt("wrong")+"✗)");}
  }
  JSONArray weak=att.optJSONArray("weakChapters");
  if(weak!=null&&weak.length()>0){
   LinearLayout wc=card();heading(wc,"AI Weak-Area Recommendations");
   for(int i=0;i<weak.length();i++){JSONObject w=weak.optJSONObject(i);note(wc,"• Revise "+w.optString("chapterTitle")+" ("+w.optString("subject")+") — "+w.optInt("wrong")+" wrong");}
   button(wc,"Add Weak Chapters to To-Do",()->{for(int i=0;i<weak.length();i++){JSONObject w=weak.optJSONObject(i);s.put("task_weak_"+w.optString("chapterId"),J.o("type","task","title","[Weak · "+w.optString("subject")+"] "+w.optString("chapterTitle"),"done",false,"priority",3,"date",J.day(SyncClock.now())));}toast("Weak chapters added to To-Do!");},true);
  }
  JSONArray det=att.optJSONArray("detailed");
  if(det!=null&&det.length()>0){
   LinearLayout rev=card();heading(rev,"Solutions Review");
   for(int i=0;i<Math.min(30,det.length());i++){JSONObject d=det.optJSONObject(i);note(rev,"Q"+d.optInt("index")+" ("+(d.optInt("delta")>=0?"+":"")+d.optInt("delta")+"): "+d.optString("stem")+"\nYour: "+d.optString("userAns")+" · Right: "+d.optString("rightAns")+"\n"+d.optString("solution"));}
  }
 }

 private void pairTodayCards(View timer,View checklist){
  int idxTimer=content.indexOfChild(timer),idxCheck=content.indexOfChild(checklist);
  if(idxTimer<0||idxCheck<0)return;
  int index=Math.min(idxTimer,idxCheck);
  content.removeView(timer);content.removeView(checklist);
  LinearLayout columns=new LinearLayout(this);columns.setBaselineAligned(false);content.addView(columns,index,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,-2,1);left.setMargins(0,0,dp(8),dp(16));columns.addView(timer,left);
  LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-2,1);right.setMargins(dp(8),0,0,dp(16));columns.addView(checklist,right);
 }
 void editFocusDuration(){if(s.timer()!=null){toast("Finish this session before changing its duration.");return;}durationDialog("Session duration",s.settings().optInt("focusMinutes",25),false,n->{JSONObject settings=s.settings();J.set(settings,"focusMinutes",n);s.put("settings_profile",settings);render();});}
 void editSessionTag(){textDialog("Session tag",s.prefs.getString("sessionTag","Self study"),120,value->{s.prefs.edit().putString("sessionTag",value).apply();render();});}
 void focusOptions(){LinearLayout box=column();if(s.timer()==null){actionRow(box,"Duration",J.duration(s.settings().optInt("focusMinutes",25)*60000L),()->{dialog.dismiss();editFocusDuration();});actionRow(box,"Activity tag",s.prefs.getString("sessionTag","Self study"),()->{dialog.dismiss();editSessionTag();});actionRow(box,"Session app boundaries","Choose apps blocked while focusing",()->{dialog.dismiss();chooseApps(true);});}else note(box,"Finish the current session to change its duration, tag or app boundaries.");actionRow(box,"Ambient sounds","Choose a background sound",()->{dialog.dismiss();sounds();});showInfo("Focus session options",box);}
 void divider(LinearLayout parent){View line=new View(this);line.setBackgroundColor(AppAppearance.line(this));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.topMargin=dp(6);lp.bottomMargin=dp(6);parent.addView(line,lp);}
 LinearLayout actionRow(LinearLayout parent,String title,String detail,Work action){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(13),dp(10),dp(13));row.setMinimumHeight(dp(60));row.setBackground(NativeUI.flatRipple(this,0x00ffffff,12));row.setFocusable(true);row.setClickable(true);
  LinearLayout words=column();TextView label=text(title,15,INK);label.setTypeface(NativeUI.font(this,true));words.addView(label);
  if(detail!=null&&!detail.isEmpty()){TextView sub=text(detail,13,MUTED);sub.setPadding(0,dp(5),dp(8),0);sub.setLineSpacing(dp(2),1);words.addView(sub);}
  row.addView(words,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text("›",24,MUTED);arrow.setGravity(Gravity.CENTER);arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);row.addView(arrow,new LinearLayout.LayoutParams(dp(24),dp(32)));
  row.setContentDescription(title+(detail==null||detail.isEmpty()?"":", "+detail));row.setAccessibilityDelegate(new View.AccessibilityDelegate(){@Override public void onInitializeAccessibilityNodeInfo(View host,android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(host,info);info.setClassName(Button.class.getName());}});
  for(int i=0;i<words.getChildCount();i++)words.getChildAt(i).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  parent.addView(row,new LinearLayout.LayoutParams(-1,-2));row.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);act(action);});return row;
 }
 LinearLayout checklist(){
  LinearLayout goals=card();LinearLayout checklistHeading=pair(goals);checklistHeading.setGravity(Gravity.CENTER_VERTICAL);TextView checklistTitle=text("Today’s checklist",18,INK);checklistTitle.setTypeface(NativeUI.font(this,true));checklistTitle.setPadding(0,0,dp(8),0);checklistHeading.addView(checklistTitle,new LinearLayout.LayoutParams(0,-2,1));checklistSummary=text("",12,MUTED);checklistSummary.setGravity(Gravity.RIGHT);checklistSummary.setMaxLines(2);checklistHeading.addView(checklistSummary,new LinearLayout.LayoutParams(dp(92),-2));checklistHeading.setPadding(0,0,0,dp(12));
  checklistProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);checklistProgress.setMax(100);checklistProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));checklistProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(AppAppearance.line(this)));checklistProgress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);goals.addView(checklistProgress,new LinearLayout.LayoutParams(-1,dp(4)));
  JSONArray tasks=s.all("task");List<JSONObject> today=new ArrayList<>();
  for(int i=0;i<tasks.length();i++){JSONObject task=tasks.optJSONObject(i);if(task.optString("date").isEmpty()||J.day(SyncClock.now()).equals(task.optString("date")))today.add(task);}
  today.sort(Comparator.comparing((JSONObject task)->task.optBoolean("done")).thenComparingLong(task->task.optLong("createdAt",task.optLong("updatedAt"))));
  for(JSONObject task:today){
   LinearLayout row=pair(goals);row.setGravity(Gravity.CENTER_VERTICAL);CheckBox check=NativeUI.check(this);check.setText(task.optString("title"));check.setTextSize(15);check.setTypeface(NativeUI.font(this,false));check.setTextColor(task.optBoolean("done")?MUTED:INK);check.setChecked(task.optBoolean("done"));check.setPadding(0,dp(12),dp(4),dp(12));
   if(task.optBoolean("done"))check.setPaintFlags(check.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);row.addView(check,new LinearLayout.LayoutParams(0,-2,1));
   Button more=new Button(this);more.setText("⋯");more.setTextSize(24);more.setTextColor(MUTED);more.setMinWidth(0);more.setMinimumWidth(0);more.setPadding(0,0,0,0);more.setStateListAnimator(null);more.setBackground(NativeUI.flatRipple(this,0x00ffffff,12));more.setContentDescription("Edit or delete "+task.optString("title"));row.addView(more,new LinearLayout.LayoutParams(dp(48),dp(48)));more.setOnClickListener(v->taskOptions(task.optString("id")));
   check.setOnCheckedChangeListener((button,on)->{try{JSONObject latest=s.record(task.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This goal was removed on another device.");J.set(latest,"done",on);s.put(latest.optString("id"),latest);button.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);check.setTextColor(on?MUTED:INK);check.setPaintFlags(on?check.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG:check.getPaintFlags()&~Paint.STRIKE_THRU_TEXT_FLAG);refreshChecklist();}catch(Exception e){toast(e.getMessage());render();}});
   check.setOnLongClickListener(v->{taskOptions(task.optString("id"));return true;});
  }
  if(today.isEmpty())note(goals,"Add one clear task for today. Your scheduled lessons appear here too.");
  button(goals,"Add a goal",()->textDialog("New daily goal","",200,title->{s.put("task_"+J.id(),J.o("type","task","title",title,"date",J.day(SyncClock.now()),"createdAt",SyncClock.now(),"done",false,"priority",2));render();}),false);refreshChecklist();
  return goals;
 }
 void refreshChecklist(){if(checklistSummary==null)return;int total=0,done=0;JSONArray a=s.all("task");for(int i=0;i<a.length();i++){JSONObject t=a.optJSONObject(i);if(!t.optString("date").isEmpty()&&!J.day(SyncClock.now()).equals(t.optString("date")))continue;total++;if(t.optBoolean("done"))done++;}updateLabel(checklistSummary,total==0?"No goals yet":done+" of "+total+" complete");checklistProgress.setProgress(total==0?0:100*done/total,NativeUI.motion(this));}
 void taskOptions(String id){JSONObject task=s.record(id);if(task==null||task.optBoolean("deleted")){toast("This goal is no longer available.");return;}builder().setTitle(task.optString("title")).setItems(new String[]{"Edit goal","Delete goal"},(d,n)->{if(n==0)textDialog("Edit goal",task.optString("title"),200,title->{JSONObject latest=s.record(id);if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This goal was removed on another device.");J.set(latest,"title",title);s.put(id,latest);render();});else builder().setTitle("Delete this goal?").setMessage(task.optString("title")).setNegativeButton("Keep goal",null).setPositiveButton("Delete",(x,y)->act(()->{JSONObject latest=s.record(id);if(latest!=null){J.set(latest,"deleted",true);s.put(id,latest);}render();})).show();}).show();}

 void refreshHero(){if(hero==null)return;engine.publish();JSONObject cfg=J.obj(s.prefs.getString("config","{}"));hero.setContentDescription("Daily goal: "+J.duration(GoalProjection.minutes(cfg,SyncClock.now())*60000L)+" of "+J.duration(cfg.optInt("goalMinutes",120)*60000L)+". Tap to edit.");hero.update(cfg);lastHero=SyncClock.now();}
 String signature(){
  String scope=J.day(SyncClock.now())+"|"+page+"|"+planTab+"|"+todoFilter+"|"+todoSearch+"|"+activityTab+"|"+("Blocking".equals(page)?s.prefs.getString("accessBudgetUsed",""):"")+("Today".equals(page)?s.prefs.getString("homeLayout",""):"");long revision=s.revision;
  if(revision==signatureRevision&&scope.equals(signatureScope))return cachedSignature;
  JSONObject t=s.timer();String value=scope+"|"+s.all("task")+s.all("schedule")+s.all("block")+s.settings()+s.policy()+("Activity".equals(page)?s.all("classification").toString():"")+GoalProjection.stateKey(t);
  signatureRevision=revision;signatureScope=scope;cachedSignature=value;return value;
 }
 static void updateLabel(TextView view,String value){if(view!=null&&!android.text.TextUtils.equals(view.getText(),value))view.setText(value);}

 final Runnable pulse=new Runnable(){public void run(){try{if(!signature().equals(uiSignature)&&!(dialog!=null&&dialog.isShowing())){int y=scroll.getScrollY();render();scroll.post(()->scroll.scrollTo(0,y));}JSONObject t=s.timer();updateDockTimer(t);RingerManager.sync(MainActivity.this);if(timerText!=null){updateDial(t);updateDialPhase(t);updateEndLabel(t);if((t==null)!=(shownTimer==null)&&!(dialog!=null&&dialog.isShowing())){final long doneMs=(shownTimer!=null&&"focus".equals(shownTimer.optString("mode")))?Math.max(1000L,TimerMath.credit(shownTimer,SyncClock.now())):0L;final RectF srcRect=captureTimerWindowRect();render();if(doneMs>0)triggerAshToGoal(doneMs,srcRect);}else if(t!=null){updateLabel(timerText,TimerMath.clock(t,SyncClock.now()));updateLabel(toggle,t.optBoolean("running")?"Pause session":"Continue session");updateLabel(timerCaption,t.optBoolean("autoPaused")?t.optString("pauseReason"):t.optString("tag","Self study")+" · "+(t.optBoolean("running")?"in progress":"paused"));}}if(toggle!=null)toggle.setEnabled(!GoalProjection.protectedTimer(t,SyncClock.now()));if(finish!=null)finish.setEnabled(!GoalProjection.protectedTimer(t,SyncClock.now()));if(SyncClock.now()-lastHero>10000)refreshHero();if(FocusToolsService.superBatterySaver(MainActivity.this)){engine.tick();}updateActivity();if(syncText!=null)updateLabel(syncText,s.prefs.getString("syncStatus","Sync is off · saved on this phone"));}catch(Exception ignored){}h.postDelayed(this,1000);}};
 static String categoryLabel(String value){return "study".equals(value)?"Study":"productive".equals(value)?"Productive":"distraction".equals(value)?"Distracting":"communication".equals(value)?"Communication":"neutral".equals(value)?"Neutral":"Unclassified";}
 void updateActivity(){
  if(allUsageTotal!=null&&usageRevision!=s.revision){
   usageRevision=s.revision;long total=0;JSONArray a=UsageMath.dedupe(s.all("activity"));List<JSONObject> rows=new ArrayList<>();
   for(int i=0;i<a.length();i++){JSONObject row=a.optJSONObject(i);if(J.day(SyncClock.now()).equals(row.optString("day"))&&row.optLong("durationMs")>0){total+=row.optLong("durationMs");rows.add(row);}}
   rows.sort(Comparator.comparing((JSONObject row)->row.optString("id")));StringBuilder keys=new StringBuilder();for(JSONObject row:rows)keys.append(row.optString("id")).append('|').append(row.optString("app")).append('|').append(row.optString("label")).append('|');
   if(!keys.toString().equals(usageKeys)||sharedUsageList.getChildCount()==0){
    usageKeys=keys.toString();sharedUsageList.removeAllViews();usageLabels.clear();
    if(rows.isEmpty())note(sharedUsageList,"No shared usage today. Connect a companion in Settings to see it here.");
    for(JSONObject row:rows){String app=row.optString("app"),label=row.optString("label",app);LinearLayout line=actionRow(sharedUsageList,label,"",()->classify(app,label));LinearLayout words=(LinearLayout)line.getChildAt(0);TextView detail=text("",13,MUTED);detail.setPadding(0,dp(5),0,0);words.addView(detail);usageLabels.put(row.optString("id"),detail);}
   }
   for(JSONObject row:rows){TextView detail=usageLabels.get(row.optString("id"));String value=J.duration(row.optLong("durationMs"))+" · "+row.optString("source")+" · "+categoryLabel(engine.category(row.optString("app"),row.optString("category","unknown")));updateLabel(detail,value);if(detail!=null){View parent=(View)detail.getParent().getParent();parent.setContentDescription(row.optString("label",row.optString("app"))+", "+value+". Change category");}}
   updateLabel(allUsageTotal,J.duration(total)+" unique usage today");
  }
  if(activityText==null)return;
  boolean compact="Today".equals(page);
  if(!s.policy().optBoolean("tracking",true)){updateLabel(activityText,"Activity tracking is paused. Turn it on in Settings.");return;}
  if(!UsageReader.allowed(this)){updateLabel(activityText,"Usage access is off. Enable it to detect your active app.");return;}
  JSONObject sample=J.obj(s.prefs.getString("activitySample","{}"));String app=sample.optString("app"),label=sample.optString("label");long at=sample.optLong("at");
  if(at==0||label.isEmpty()){updateLabel(activityText,"Waiting for an activity sample. Open an app, then return here.");return;}
  boolean stale=System.currentTimeMillis()-at>30000;
  String value=(stale?"Last seen: ":"")+label+" · "+categoryLabel(engine.category(app,sample.optString("category","unknown")));
  if(compact)value+="\n"+(stale?"Open Activity to check detection.":"Activity checks every 10 seconds");
  else value+="\n"+(stale?"This sample is older than 30 seconds. Check background permissions.":"Activity checks every 10 seconds")+"\n"+sample.optString("reason","")+(sample.optString("aiError").isEmpty()?"":"\n"+sample.optString("aiError"));
  updateLabel(activityText,value);
 }
 void blocking(){
  JSONArray blocks=s.all("block");int enabled=0;for(int i=0;i<blocks.length();i++)if(blocks.optJSONObject(i).optBoolean("enabled"))enabled++;
  LinearLayout intro=card();intro.setTag("coach_blocking");heading(intro,"Protect your attention");note(intro,enabled+" apps selected for blocking"+(blockingEnabled()?" · permission ready":" · Accessibility permission needed to block apps"));
  note(intro,"Privacy: We don’t keep your data — your data stays on your mobile. No screen content, messages, or passwords are ever read or uploaded.");
  button(intro,"Choose apps",this::chooseApps,true);
  actionRow(intro,"Today’s app usage","See time spent on this device",()->{page="Activity";render();});
  if(!blockingEnabled())button(intro,"Enable blocking permission (How-to & Restricted setting fix)",this::openAccessibilityWithGuide,false);
  if(!UsageReader.allowed(this))button(intro,"Enable Usage access for budgets",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),false);
  actionRow(intro,"How allowances work","Block immediately or set a daily budget",()->{LinearLayout info=column();note(info,"New apps start with a 0h 0m allowance and are blocked immediately. Set a daily allowance to choose a time window for each visit. Only actual app time is deducted; leaving early keeps the unused budget.");note(info,"Installed modified clients, including Instagen, are listed by their own package identity. Search for the app name or package in Choose apps.");showInfo("App allowances",info);});
  if(blocks.length()==0)note(content,"No apps selected yet. Start with the one that interrupts you most.");
  List<JSONObject> ordered=new ArrayList<>();for(int i=0;i<blocks.length();i++)ordered.add(blocks.optJSONObject(i));ordered.sort(Comparator.comparing(b->b.optString("title",b.optString("packageName")),String.CASE_INSENSITIVE_ORDER));
  for(JSONObject b:ordered){LinearLayout row=card();heading(row,b.optString("title",b.optString("packageName")));switcher(row,"Block this app",b.optBoolean("enabled"),on->{JSONObject latest=s.record(b.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This app rule was removed.");J.set(latest,"enabled",on);s.put(latest.optString("id"),latest);if(on&&!blockingEnabled())openAccessibilityWithGuide();});
   long spent=J.day(System.currentTimeMillis()).equals(s.prefs.getString("accessBudgetDay",""))?J.obj(s.prefs.getString("accessBudgetUsed","{}")).optLong(b.optString("packageName")):0;long allowance=b.optInt("dailyMinutes",0)*60000L;
   note(row,allowance==0?"No access allowed":(allowance-spent>0&&allowance-spent<60000?"Less than 1m":J.duration(Math.max(0,allowance-spent)))+" left today · "+J.duration(Math.min(spent,allowance))+" used");
   if(allowance>0){ProgressBar budget=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);budget.setMax(1000);budget.setProgress((int)Math.min(1000,1000d*spent/allowance));budget.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));budget.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(AppAppearance.line(this)));budget.setContentDescription(J.duration(spent)+" of "+J.duration(allowance)+" used");row.addView(budget,new LinearLayout.LayoutParams(-1,dp(5)));}
   actionRow(row,"Daily allowance",J.duration(allowance)+" · change",()->durationDialog("Daily app allowance",b.optInt("dailyMinutes"),true,m->saveAllowance(b,m)));
   button(row,"Remove app",()->builder().setTitle("Remove this app rule?").setMessage(b.optString("title",b.optString("packageName"))+" will no longer be blocked by this rule.").setNegativeButton("Keep rule",null).setPositiveButton("Remove",(d,n)->act(()->{JSONObject latest=s.record(b.optString("id"));if(latest!=null){J.set(latest,"deleted",true);s.put(latest.optString("id"),latest);}engine.publish();render();})).show(),false);
  }
  LinearLayout feeds=card();heading(feeds,"Keep the useful parts");policySwitch(feeds,"Block YouTube Shorts","shorts");policySwitch(feeds,"Block Instagram Reels","reels");policySwitch(feeds,"Hide YouTube home feed","youtubeFeed");policySwitch(feeds,"Hide Instagram home feed","instagramFeed");note(feeds,"Detection uses visible app view IDs. App updates can affect support.");
  LinearLayout web=card();heading(web,"Internet protection");note(web,s.prefs.getString("vpnStatus","DNS protection is off"));policySwitch(web,"Filter adult & malware domains","adultFilter");
  button(web,s.prefs.getBoolean("vpnEnabled",false)?"Stop internet protection":"Enable internet protection",()->{if(s.prefs.getBoolean("vpnEnabled",false)){s.prefs.edit().putBoolean("vpnEnabled",false).apply();stopService(new Intent(this,SafeDnsService.class));render();}else{Intent i=android.net.VpnService.prepare(this);if(i!=null)startActivityForResult(i,44);else enableVpn();}},true);
  actionRow(web,"Blocked websites",J.arr(s.policy(),"blockedSites").length()+" domains",this::editSites);
  actionRow(web,"Protection details","How local DNS filtering works",()->{LinearLayout info=column();note(info,"A local DNS VPN checks your blocked domains and uses Cloudflare Families over encrypted DNS. It replaces another active VPN. Supported browsers also show the native block window for blocked address-bar domains.");note(info,"Apps using their own DNS, cached IP addresses or direct IP connections can bypass DNS filtering. Page contents are not inspected.");showInfo("Internet protection",info);});
 }
 boolean blockingEnabled(){String value=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);return value!=null&&value.contains(getPackageName()+"/");}
 void allowance(JSONObject b){String[] choices={"0h 0m · block immediately","0h 45m per day","1h 0m per day","Custom hours & minutes"};builder().setTitle("Daily allowance").setItems(choices,(d,n)->{if(n==3)durationDialog("Daily app allowance",b.optInt("dailyMinutes"),true,m->saveAllowance(b,m));else act(()->saveAllowance(b,new int[]{0,45,60}[n]));}).show();}
 void saveAllowance(JSONObject b,int m){JSONObject latest=s.record(b.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This app rule was removed.");J.set(latest,"dailyMinutes",m);J.set(latest,"enabled",true);s.put(latest.optString("id"),latest);engine.publish();render();}
 void chooseApps(){chooseApps(false);}
 void chooseApps(boolean sessionOnly){
  Set<String> initial=new LinkedHashSet<>();
  if(sessionOnly){JSONArray a=new JSONArray();try{a=new JSONArray(s.prefs.getString("sessionApps","[]"));}catch(Exception ignored){}for(int i=0;i<a.length();i++)initial.add(a.optString(i));}
  else {JSONArray a=s.all("block");for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optBoolean("enabled"))initial.add(a.optJSONObject(i).optString("packageName"));}
  loadAppPicker(true,true,initial,sessionOnly?"Session app boundaries":"Choose apps to block",model->{
   Set<String> selected=model.selection();
   if(sessionOnly){JSONArray a=new JSONArray();for(String id:selected)a.put(id);s.prefs.edit().putString("sessionApps",a.toString()).apply();render();return;}
   JSONArray current=s.all("block");
   for(AppChoiceModel.Entry entry:model.all){boolean checked=selected.contains(entry.id);if(checked==initial.contains(entry.id))continue;
    JSONObject old=null;for(int i=0;i<current.length();i++)if(entry.id.equals(current.optJSONObject(i).optString("packageName")))old=current.optJSONObject(i);
    if(old!=null){J.set(old,"enabled",checked);s.put(old.optString("id"),old);}
    else if(checked)s.put("block_"+J.id(),J.o("type","block","packageName",entry.id,"title",entry.label,"enabled",true,"dailyMinutes",0));
   }
   engine.publish();render();
  },null);
 }
 interface PickerSave{void save(AppChoiceModel model)throws Exception;}
 void loadAppPicker(boolean boundary,boolean multiple,Set<String> initial,String title,PickerSave save,java.util.function.Consumer<AppChoiceModel.Entry> choose){
  final AlertDialog loading=builder().setTitle(title).setMessage("Loading installed apps…").setNegativeButton("Cancel",null).show();
  io.execute(()->{try{
   List<AppChoiceModel.Entry> entries=new ArrayList<>();
   for(ResolveInfo r:getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    String id=r.activityInfo.packageName;if(boundary&&FocusBlockService.isEssential(this,id))continue;
    entries.add(new AppChoiceModel.Entry(id,r.loadLabel(getPackageManager()).toString()));
   }
   AppChoiceModel model=new AppChoiceModel(entries,initial);
   runOnUiThread(()->{if(isFinishing()||isDestroyed()||!loading.isShowing())return;loading.dismiss();
    final AlertDialog[] sheet=new AlertDialog[1];
    AppPicker picker=new AppPicker(this,model,multiple,entry->{sheet[0].dismiss();choose.accept(entry);});
    AlertDialog.Builder b=builder().setTitle(title).setView(picker).setNegativeButton(multiple?"Cancel":"Done",null);
    if(multiple)b.setPositiveButton("Save apps",null);
    sheet[0]=b.create();dialog=sheet[0];sheet[0].show();finishDialogStyle(sheet[0]);sheet[0].getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    if(multiple)sheet[0].getButton(-1).setOnClickListener(v->{try{save.save(model);sheet[0].dismiss();}catch(Exception error){toast(error.getMessage());}});
   });
  }catch(Exception e){runOnUiThread(()->{if(isFinishing()||isDestroyed()||!loading.isShowing())return;loading.dismiss();toast("Could not load apps. Please try again.");});}});
 }
 void editSites(){LinearLayout box=column();EditText input=field(box,"One domain per line",join(J.arr(s.policy(),"blockedSites"),"\n"),false);input.setSingleLine(false);input.setMinLines(5);input.setInputType(1|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);showForm("Blocked websites",box,()->{JSONArray a=new JSONArray();for(String line:input.getText().toString().split("[\\n,]+")){String host=line.trim().toLowerCase(Locale.US).replaceFirst("^https?://","").split("/")[0];if(host.isEmpty())continue;if(!host.matches("[a-z0-9.-]+\\.[a-z]{2,63}"))throw new IllegalArgumentException("Enter domains such as example.com.");a.put(host);}JSONObject p=s.policy();J.set(p,"blockedSites",a);s.put("policy_main",p);engine.publish();render();});}
 static String join(JSONArray a,String sep){StringBuilder out=new StringBuilder();for(int i=0;i<a.length();i++){if(i>0)out.append(sep);out.append(a.optString(i));}return out.toString();}
 void enableVpn(){s.prefs.edit().putBoolean("vpnEnabled",true).apply();startForegroundService(new Intent(this,SafeDnsService.class));render();}
 void subTabSwitcher(String[] keys,String[] labels,String current,java.util.function.Consumer<String> onPick){
  LinearLayout bar=new LinearLayout(this);bar.setPadding(dp(4),dp(4),dp(4),dp(4));bar.setBackground(NativeUI.bg(AppAppearance.well(this),16));
  LinearLayout.LayoutParams barLp=new LinearLayout.LayoutParams(-1,-2);barLp.bottomMargin=dp(16);content.addView(bar,barLp);
  for(int i=0;i<keys.length;i++){
   final String k=keys[i];boolean sel=k.equals(current);
   Button b=new Button(this);b.setAllCaps(false);b.setText(labels[i]);b.setTextSize(13);b.setMinHeight(dp(44));
   b.setTypeface(NativeUI.font(this,sel));b.setTextColor(NativeUI.buttonInk(this,sel?INK:MUTED));b.setStateListAnimator(null);
   b.setBackground(sel?NativeUI.selection(this,AppAppearance.surface(this),12):NativeUI.flatRipple(this,0x00ffffff,12));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);bar.addView(b,lp);
   b.setOnClickListener(v->{if(!sel)onPick.accept(k);});
  }
 }
 void planner(){
  subTabSwitcher(new String[]{"schedule","todo","syllabus"},new String[]{"Schedule","To-Do & AI","JEE Syllabus"},planTab,k->{planTab=k;render();});
  if("todo".equals(planTab)){todoTab();return;}
  if("syllabus".equals(planTab)){syllabusTab();return;}
  LinearLayout pdfCard=card();heading(pdfCard,"Auto-set weekly timetable");
  String batch=TimetableImporter.batchCode(this);
  note(pdfCard,"Upload your weekly PDF schedule to show ONLY batch "+batch+" (other rows stay hidden). First upload lets you pick your default batch from the PDF.");
  LinearLayout pdfRow=pair(pdfCard);
  button(half(pdfRow,false),"Upload Timetable PDF",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE),47),true);
  button(half(pdfRow,true),"Batch: "+batch,()->textDialog("Timetable batch code",batch,30,code->{TimetableImporter.setBatchCode(this,code);render();toast("Batch updated to "+TimetableImporter.batchCode(this));}),false);
  String rMode=RingerManager.mode(this),rScope=RingerManager.scope(this);
  actionRow(pdfCard,"Auto Silent / Vibrate during "+batch+" / classes",("silent".equals(rMode)?"Silent (DND)":"vibrate".equals(rMode)?"Vibrate":"Off")+" · "+("all".equals(rScope)?"All schedules & focus":"Classes only"),()->{page="Settings";settingsFolder="study";render();});
  LinearLayout top=card();heading(top,"A week with room to breathe");note(top,"Repeat tuition and study blocks. Keep breaks between lectures.");
  LinearLayout topBtns=pair(top);
  button(half(topBtns,false),"Create a schedule",()->scheduleEditor(null),true);
  button(half(topBtns,true),"Clock: "+(AppAppearance.is24h(this)?"24-hour":"12-hour"),()->{AppAppearance.setTimeFormat24h(this,!AppAppearance.is24h(this));render();},false);
  JSONArray schedules=s.all("schedule");if(schedules.length()==0)note(content,"Your first schedule can repeat every Tuesday and Friday. Adjust the lesson times before saving.");
  else button(top,"Delete all schedules ("+schedules.length()+")",()->builder().setTitle("Delete all schedules?").setMessage("Remove all "+schedules.length()+" saved schedules & AI/timetable blocks? Saved study history remains.").setNegativeButton("Cancel",null).setPositiveButton("Delete all",(d,n)->act(()->{JSONArray all=s.all("schedule");for(int i=0;i<all.length();i++){JSONObject item=all.optJSONObject(i);if(item!=null){J.set(item,"deleted",true);s.put(item.optString("id"),item);}}engine.publish();ReminderReceiver.schedule(this);render();toast("All schedules deleted.");})).show(),false);
  for(int i=0;i<schedules.length();i++){JSONObject sc=schedules.optJSONObject(i);LinearLayout row=card();heading(row,sc.optString("title","Schedule"));JSONArray days=J.arr(sc,"days");String[] labels={"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};StringBuilder week=new StringBuilder();for(int k=0;k<days.length();k++){if(k>0)week.append(", ");week.append(labels[Math.max(0,Math.min(6,days.optInt(k)))]);}note(row,week.toString()+"\n"+sc.optString("timeZone",java.time.ZoneId.systemDefault().getId()));
   JSONArray blocks=J.arr(sc,"blocks");for(int k=0;k<blocks.length();k++)scheduleBlock(row,blocks.optJSONObject(k));
   switcher(row,"Schedule enabled",sc.optBoolean("enabled"),on->{JSONObject latest=s.record(sc.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This schedule was removed.");J.set(latest,"enabled",on);s.put(latest.optString("id"),latest);});
   actionRow(row,"Edit schedule","Change days, times and tags",()->scheduleEditor(sc));
   String day=java.time.LocalDate.now(java.time.ZoneId.of(sc.optString("timeZone",java.time.ZoneId.systemDefault().getId()))).toString();boolean skipped=false;JSONArray skip=J.arr(sc,"skipDates");for(int k=0;k<skip.length();k++)if(day.equals(skip.optString(k)))skipped=true;final boolean resume=skipped;
   actionRow(row,resume?"Resume today's schedule":"Skip the rest of today",resume?"Allow remaining lessons to count again":"Future lessons today will not add study credit",()->{JSONObject latest=s.record(sc.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This schedule was removed.");JSONArray previous=J.arr(latest,"skipDates"),next=new JSONArray();for(int k=0;k<previous.length();k++)if(!day.equals(previous.optString(k)))next.put(previous.optString(k));if(!resume)next.put(day);J.set(latest,"skipDates",next);s.put(latest.optString("id"),latest);engine.publish();render();});
   button(row,"Delete schedule",()->builder().setTitle("Delete this schedule?").setMessage(sc.optString("title")+" will stop adding future lessons. Saved study history remains.").setNegativeButton("Keep schedule",null).setPositiveButton("Delete",(d,n)->act(()->{JSONObject latest=s.record(sc.optString("id"));if(latest!=null){J.set(latest,"deleted",true);s.put(latest.optString("id"),latest);}engine.publish();render();})).show(),false);
  }
  note(content,"Scheduled credit assumes attendance. Disable it in the schedule editor if you prefer manual timing; breaks never count as study.");
 }
 void todoTab(){
  String todayStr=J.day(SyncClock.now());
  JSONArray rawTasks=s.all("task");
  List<JSONObject> visible=new ArrayList<>();
  int overdueCount=0,doneCount=0;
  for(int i=0;i<rawTasks.length();i++){
   JSONObject tk=rawTasks.optJSONObject(i);if(tk==null)continue;
   boolean done=tk.optBoolean("done");
   String d=tk.optString("date");
   String ttl=tk.optString("title");
   if(done)doneCount++;
   if(!done&&!d.isEmpty()&&d.compareTo(todayStr)<0)overdueCount++;
   if(!todoSearch.isEmpty()&&!ttl.toLowerCase(Locale.US).contains(todoSearch.toLowerCase(Locale.US)))continue;
   if("done".equals(todoFilter)&&!done)continue;
   if("today".equals(todoFilter)&&(done||(!d.isEmpty()&&!todayStr.equals(d))))continue;
   if("overdue".equals(todoFilter)&&(done||d.isEmpty()||d.compareTo(todayStr)>=0))continue;
   if("backlog".equals(todoFilter)&&(done||!ttl.toLowerCase(Locale.US).contains("backlog")))continue;
   visible.add(tk);
  }
  visible.sort((a,b)->{
   int c=Boolean.compare(a.optBoolean("done"),b.optBoolean("done"));if(c!=0)return c;
   c=Integer.compare(b.optInt("priority",2),a.optInt("priority",2));if(c!=0)return c;
   return a.optString("date").compareTo(b.optString("date"));
  });

  LinearLayout todoCard=card();heading(todoCard,"Smart To-Do & Workload");
  LinearLayout addRow=pair(todoCard);
  button(half(addRow,false),"+ Add Task",this::smartTaskDialog,true);
  button(half(addRow,true),todoSearch.isEmpty()?"Search":"Search: "+todoSearch,()->textDialog("Search tasks (blank clears)",todoSearch,100,q->{todoSearch=q;render();}),false);
  if(!todoSearch.isEmpty())button(todoCard,"Clear search filter",()->{todoSearch="";render();},false);

  String[] fKeys={"all","today","overdue","backlog","done"},fNames={"All","Today","Overdue","Backlog","Done"};
  LinearLayout fRow1=pair(todoCard);
  for(int i=0;i<3;i++){final String k=fKeys[i];Button b=chip(half(fRow1,i==2),(k.equals(todoFilter)?"✓ ":"")+fNames[i],()->{todoFilter=k;render();});b.setEnabled(!k.equals(todoFilter));}
  LinearLayout fRow2=pair(todoCard);
  for(int i=3;i<5;i++){final String k=fKeys[i];Button b=chip(half(fRow2,i==4),(k.equals(todoFilter)?"✓ ":"")+fNames[i],()->{todoFilter=k;render();});b.setEnabled(!k.equals(todoFilter));}

  if(overdueCount>0||doneCount>0){
   LinearLayout bulk=pair(todoCard);
   if(overdueCount>0)chip(half(bulk,doneCount==0),"Move "+overdueCount+" overdue → Today",()->{
    JSONArray arr=s.all("task");
    for(int i=0;i<arr.length();i++){JSONObject tk=arr.optJSONObject(i);if(tk!=null&&!tk.optBoolean("done")&&!tk.optString("date").isEmpty()&&tk.optString("date").compareTo(todayStr)<0){J.set(tk,"date",todayStr);s.put(tk.optString("id"),tk);}}
    render();toast("Moved overdue tasks to Today.");
   });
   if(doneCount>0)chip(half(bulk,overdueCount>0),"Clear done ("+doneCount+")",()->{
    JSONArray arr=s.all("task");
    for(int i=0;i<arr.length();i++){JSONObject tk=arr.optJSONObject(i);if(tk!=null&&tk.optBoolean("done")){J.set(tk,"deleted",true);s.put(tk.optString("id"),tk);}}
    render();toast("Cleared completed tasks.");
   });
  }

  if(visible.isEmpty())note(todoCard,"No matching tasks. Add one above or mark a Backlog chapter in JEE Syllabus.");
  for(JSONObject tk:visible){
   divider(todoCard);
   LinearLayout row=pair(todoCard);row.setGravity(Gravity.CENTER_VERTICAL);
   CheckBox cb=NativeUI.check(this);cb.setChecked(tk.optBoolean("done"));
   String ttl=tk.optString("title");
   cb.setText(ttl+(tk.optInt("priority",2)==3?" [HIGH]":""));
   cb.setTextColor(tk.optBoolean("done")?MUTED:INK);
   if(tk.optBoolean("done"))cb.setPaintFlags(cb.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
   cb.setOnCheckedChangeListener((v,on)->act(()->{JSONObject latest=s.record(tk.optString("id"));if(latest!=null){J.set(latest,"done",on);s.put(latest.optString("id"),latest);render();}}));
   row.addView(cb,new LinearLayout.LayoutParams(0,-2,1));
   Button focusBtn=new Button(this);focusBtn.setText("Focus");focusBtn.setAllCaps(false);focusBtn.setTextSize(12);focusBtn.setTextColor(GREEN);focusBtn.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));focusBtn.setStateListAnimator(null);
   focusBtn.setOnClickListener(v->{
    if(s.timer()!=null){toast("Finish current session before starting another.");return;}
    engine.start("countdown",s.settings().optInt("focusMinutes",25),"Focus",ttl);
    page="Today";render();
   });
   row.addView(focusBtn);
   Button more=new Button(this);more.setText("⋯");more.setTextSize(20);more.setTextColor(MUTED);more.setMinWidth(0);more.setMinimumWidth(0);more.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));more.setStateListAnimator(null);
   more.setOnClickListener(v->taskOptions(tk.optString("id")));
   row.addView(more);
   if(!tk.optString("date").isEmpty()){
    boolean over=!tk.optBoolean("done")&&tk.optString("date").compareTo(todayStr)<0;
    note(todoCard,"Due: "+tk.optString("date")+(over?" · Overdue":""));
   }
  }

  LinearLayout aiCard=card();heading(aiCard,"AI Study Architect");
  note(aiCard,"Builds a personalized 7-day JEE schedule & To-Do plan avoiding clashes with your saved FR05/coaching slots using "+(ActivityMonitor.configured(this)?ActivityMonitor.model(this):"smart priority scheduling")+".");
  LinearLayout aiRow=pair(aiCard);
  button(half(aiRow,false),"Create AI Weekly Plan",this::aiWeeklyPlanDialog,true);
  button(half(aiRow,true),"Backlog Crash Blitz",()->{
   toast("Building Backlog Crash Blitz…");
   io.execute(()->{int n=JeeSyllabusCatalog.generateWeeklyPlan(this,s,"backlog",4,"18:00","Backlog crash plan");runOnUiThread(()->{render();toast("Added "+n+" backlog study blocks & To-Dos!");});});
  },false);

  JSONObject tools=JeeToolsStore.load(this);
  Integer daysLeft=JeeToolsStore.daysUntil(tools.optString("examDate"));
  LinearLayout examCard=card();heading(examCard,tools.optString("examName","JEE Main")+" · "+(daysLeft==null?"Set target":daysLeft>=0?daysLeft+" days left":"Exam passed"));
  actionRow(examCard,"Edit target exam & date",tools.optString("examDate"),this::examCountdownDialog);
  divider(examCard);
  note(examCard,"Today's Problem Practice · DPP Solved: "+tools.optInt("dppSolved")+" · JEE PYQs Solved: "+tools.optInt("pyqSolved"));
  LinearLayout dppRow=pair(examCard);
  chip(half(dppRow,false),"+5 DPP",()->{J.set(tools,"dppSolved",tools.optInt("dppSolved")+5);JeeToolsStore.save(this,tools);render();});
  chip(half(dppRow,true),"+15 DPP",()->{J.set(tools,"dppSolved",tools.optInt("dppSolved")+15);JeeToolsStore.save(this,tools);render();});
  LinearLayout pyqRow=pair(examCard);
  chip(half(pyqRow,false),"+5 PYQ",()->{J.set(tools,"pyqSolved",tools.optInt("pyqSolved")+5);JeeToolsStore.save(this,tools);render();});
  chip(half(pyqRow,true),"+15 PYQ",()->{J.set(tools,"pyqSolved",tools.optInt("pyqSolved")+15);JeeToolsStore.save(this,tools);render();});

  List<JeeSyllabusCatalog.Chapter> revQueue=JeeToolsStore.dueRevisions(this,tools);
  LinearLayout revCard=card();heading(revCard,"Spaced Revision Queue (3+ days)");
  if(revQueue.isEmpty())note(revCard,"No running or completed chapters overdue for revision.");
  else for(JeeSyllabusCatalog.Chapter ch:revQueue){
   actionRow(revCard,"Cl "+ch.classLevel+" "+ch.subject+" · "+ch.title,"Tap to mark Revised ✓",()->{
    JSONObject r=tools.optJSONObject("revised");if(r==null)r=new JSONObject();
    J.set(r,ch.id,System.currentTimeMillis());J.set(tools,"revised",r);
    JeeToolsStore.save(this,tools);render();toast("Revision logged for "+ch.title);
   });
  }

  LinearLayout mockCard=card();heading(mockCard,"Mock Test Scores & Mistake Log");
  button(mockCard,"+ Log Mock Test",()->mockLogDialog(tools),true);
  JSONArray mocks=tools.optJSONArray("mocks");
  if(mocks==null||mocks.length()==0)note(mockCard,"Log your mock scores (/300) and main leak (Concept Gap, Silly Mistake, Calculation, Time Pressure).");
  else for(int i=0;i<Math.min(8,mocks.length());i++){
   JSONObject m=mocks.optJSONObject(i);if(m==null)continue;
   final int idx=i;
   actionRow(mockCard,m.optString("title")+" · "+m.optInt("score")+"/"+m.optInt("outOf"),m.optString("date")+" · "+m.optString("mistake")+(m.optString("note").isEmpty()?"":" · "+m.optString("note")),()->{
    builder().setTitle("Remove mock entry?").setMessage(m.optString("title")).setNegativeButton("Keep",null).setPositiveButton("Remove",(d,n)->{
     JSONArray next=new JSONArray();for(int k=0;k<mocks.length();k++)if(k!=idx)next.put(mocks.optJSONObject(k));
     J.set(tools,"mocks",next);JeeToolsStore.save(this,tools);render();
    }).show();
   });
  }
 }
 void smartTaskDialog(){
  LinearLayout box=column();
  EditText title=field(box,"Task title","",false);
  Spinner prio=new Spinner(this);prio.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Normal Priority","High / Urgent Priority","Low Priority"}));box.addView(prio);
  Spinner tag=new Spinner(this);tag.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"No tag","#DPP","#PYQ","#NCERT","#Revision","#MockTest","#Backlog"}));box.addView(tag);
  EditText date=field(box,"Due date (YYYY-MM-DD)",J.day(SyncClock.now()),false);
  showForm("Add Smart Task",box,()->{
   String t=title.getText().toString().trim();if(t.isEmpty())throw new IllegalArgumentException("Enter a task title.");
   String tg=tag.getSelectedItemPosition()>0?tag.getSelectedItem()+" ":"";
   int p=prio.getSelectedItemPosition()==1?3:prio.getSelectedItemPosition()==2?1:2;
   String d=date.getText().toString().trim();if(!d.matches("\\d{4}-\\d{2}-\\d{2}"))d=J.day(SyncClock.now());
   s.put("task_"+J.id(),J.o("type","task","title",tg+t,"date",d,"createdAt",SyncClock.now(),"done",false,"priority",p));
   render();toast("Task added.");
  });
 }
 void examCountdownDialog(){
  JSONObject tools=JeeToolsStore.load(this);
  LinearLayout box=column();
  EditText name=field(box,"Exam name",tools.optString("examName","JEE Main"),false);
  EditText date=field(box,"Target date (YYYY-MM-DD)",tools.optString("examDate","2027-01-22"),false);
  showForm("Target Exam Countdown",box,()->{
   String d=date.getText().toString().trim();
   if(!d.matches("\\d{4}-\\d{2}-\\d{2}"))throw new IllegalArgumentException("Use YYYY-MM-DD format.");
   J.set(tools,"examName",name.getText().toString().trim().isEmpty()?"JEE Main":name.getText().toString().trim());
   J.set(tools,"examDate",d);
   JeeToolsStore.save(this,tools);render();toast("Countdown updated.");
  });
 }
 void mockLogDialog(JSONObject tools){
  LinearLayout box=column();
  EditText title=field(box,"Mock test name","Mock Test",false);
  EditText score=field(box,"Marks scored","180",true);
  EditText outOf=field(box,"Max marks","300",true);
  Spinner mistake=new Spinner(this);mistake.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Concept Gap","Silly Mistake","Calculation Error","Time Pressure"}));box.addView(mistake);
  EditText noteIn=field(box,"Action note (optional)","",false);
  showForm("Log Mock Test",box,()->{
   int sc=Integer.parseInt(score.getText().toString().trim()),mx=Math.max(10,Integer.parseInt(outOf.getText().toString().trim()));
   JSONArray old=tools.optJSONArray("mocks"),next=new JSONArray();
   next.put(J.o("id","mk_"+J.id().substring(0,6),"date",J.day(SyncClock.now()),"title",title.getText().toString().trim(),"score",sc,"outOf",mx,"mistake",mistake.getSelectedItem().toString(),"note",noteIn.getText().toString().trim()));
   if(old!=null)for(int i=0;i<Math.min(39,old.length());i++)next.put(old.optJSONObject(i));
   J.set(tools,"mocks",next);JeeToolsStore.save(this,tools);render();toast("Mock test logged.");
  });
 }
 void syllabusTab(){
  JSONObject st=JeeSyllabusCatalog.loadState(this);
  List<JeeSyllabusCatalog.Chapter> allChapters=JeeSyllabusCatalog.chapters(this);
  int c11Done=0,c11Tot=0,c12Done=0,c12Tot=0,runningCnt=0,backlogCnt=0;
  int phySum=0,phyCnt=0,chemSum=0,chemCnt=0,mathSum=0,mathCnt=0;
  for(JeeSyllabusCatalog.Chapter ch:allChapters){
   int[] p=JeeSyllabusCatalog.progress(ch,st);
   if(p[3]==1)runningCnt++;if(p[3]==2)backlogCnt++;
   if(ch.classLevel==11){c11Tot++;if(p[3]==3)c11Done++;}else{c12Tot++;if(p[3]==3)c12Done++;}
   if("Physics".equals(ch.subject)){phySum+=p[2];phyCnt++;}
   else if("Chemistry".equals(ch.subject)){chemSum+=p[2];chemCnt++;}
   else{mathSum+=p[2];mathCnt++;}
  }
  LinearLayout sum=card();sum.setTag("coach_syllabus");heading(sum,"Class 11 & 12 JEE Syllabus");
  note(sum,"Class 11: "+c11Done+"/"+c11Tot+" completed · Class 12: "+c12Done+"/"+c12Tot+" completed\n"
   +"Physics: "+(phyCnt==0?0:phySum/phyCnt)+"% · Chemistry: "+(chemCnt==0?0:chemSum/chemCnt)+"% · Maths: "+(mathCnt==0?0:mathSum/mathCnt)+"%\n"
   +"Running now: "+runningCnt+" · Backlog (in To-Do): "+backlogCnt);
  LinearLayout acts=pair(sum);
  button(half(acts,false),"Log Lecture ✓",()->lectureLogDialog(null),true);
  button(half(acts,true),"AI Weekly Plan",this::aiWeeklyPlanDialog,false);
  JSONArray logs=st.optJSONArray("lectureLogs");
  if(logs!=null&&logs.length()>0){
   JSONObject last=logs.optJSONObject(0);
   if(last!=null)note(sum,"Last lecture: "+last.optString("subject")+" · "+last.optString("chapterTitle")+" ("+last.optInt("coveredCount")+" topics)"+(last.optString("note").isEmpty()?"":" · "+last.optString("note")));
  }
  LinearLayout filters=card();heading(filters,"Filter & customize");
  String[] cKeys={"all","11","12"},cNames={"All","Cl 11","Cl 12"};
  LinearLayout crow=pair(filters);
  for(int i=0;i<3;i++){final String k=cKeys[i];Button b=chip(half(crow,i==2),(k.equals(sylClassFilter)?"✓ ":"")+cNames[i],()->{sylClassFilter=k;render();});b.setEnabled(!k.equals(sylClassFilter));}
  String[] sKeys={"all","Physics","Chemistry","Maths"},sNames={"All","Phy","Chem","Math"};
  LinearLayout srow=pair(filters);
  for(int i=0;i<4;i++){final String k=sKeys[i];Button b=chip(half(srow,i==3),(k.equals(sylSubjectFilter)?"✓ ":"")+sNames[i],()->{sylSubjectFilter=k;render();});b.setEnabled(!k.equals(sylSubjectFilter));}
  String[] stKeys={"all","running","backlog","completed"},stNames={"All","Running","Backlog","Done"};
  LinearLayout strow=pair(filters);
  for(int i=0;i<4;i++){final String k=stKeys[i];Button b=chip(half(strow,i==3),(k.equals(sylStatusFilter)?"✓ ":"")+stNames[i],()->{sylStatusFilter=k;render();});b.setEnabled(!k.equals(sylStatusFilter));}
  button(filters,"+ Add Custom Chapter",this::addChapterDialog,false);

  for(JeeSyllabusCatalog.Chapter ch:allChapters){
   if(!"all".equals(sylClassFilter)&&!String.valueOf(ch.classLevel).equals(sylClassFilter))continue;
   if(!"all".equals(sylSubjectFilter)&&!ch.subject.equals(sylSubjectFilter))continue;
   int[] p=JeeSyllabusCatalog.progress(ch,st);
   String statusStr=JeeSyllabusCatalog.statusString(p[3]);
   if(!"all".equals(sylStatusFilter)&&!statusStr.equals(sylStatusFilter))continue;
   LinearLayout row=card();
   LinearLayout top=pair(row);top.setGravity(Gravity.CENTER_VERTICAL);
   CheckBox doneBox=NativeUI.check(this);doneBox.setChecked(p[3]==3);
   doneBox.setOnCheckedChangeListener((v,on)->{JeeSyllabusCatalog.setChapterStatus(this,s,ch,on?"completed":"running");render();toast(on?ch.title+" completed!":ch.title+" reopened.");});
   top.addView(doneBox,new LinearLayout.LayoutParams(-2,-2));
   LinearLayout titleBox=column();
   TextView ct=text(ch.title,16,INK);ct.setTypeface(NativeUI.font(this,true));titleBox.addView(ct);
   String tag="Cl "+ch.classLevel+" "+ch.subject+" · "+p[0]+"/"+p[1]+" topics ("+p[2]+"%) · "+(p[3]==3?"Completed":p[3]==2?"Backlog":p[3]==1?"Running":"Not started");
   titleBox.addView(text(tag,12,p[3]==2?0xffffa6bc:MUTED));
   top.addView(titleBox,new LinearLayout.LayoutParams(0,-2,1));
   boolean expanded=ch.id.equals(expandedChapterId);
   titleBox.setOnClickListener(v->{expandedChapterId=expanded?"":ch.id;render();});

   LinearLayout r1=pair(row);
   chip(half(r1,false),p[3]==1?"✓ Running":"Set Running",()->{JeeSyllabusCatalog.setChapterStatus(this,s,ch,"running");render();toast(ch.title+" set as Running.");});
   chip(half(r1,true),p[3]==2?"Clear Backlog":"Backlog → To-Do",()->{boolean make=p[3]!=2;JeeSyllabusCatalog.setChapterStatus(this,s,ch,make?"backlog":"not_started");render();toast(make?"Backlog added to To-Do list!":"Backlog cleared.");});
   LinearLayout r2=pair(row);
   chip(half(r2,false),"Lecture Done ✓",()->lectureLogDialog(ch));
   chip(half(r2,true),expanded?"Hide Topics ▲":"Topics & Subtopics ▼",()->{expandedChapterId=expanded?"":ch.id;render();});

   if(expanded){
    divider(row);
    for(JeeSyllabusCatalog.Topic t:ch.topics){
     LinearLayout th=pair(row);th.setGravity(Gravity.CENTER_VERTICAL);
     TextView tt=text(t.title,14,INK);tt.setTypeface(NativeUI.font(this,true));
     th.addView(tt,new LinearLayout.LayoutParams(0,-2,1));
     Button addSub=new Button(this);addSub.setText("+ Subtopic");addSub.setAllCaps(false);addSub.setTextSize(12);addSub.setTextColor(GREEN);addSub.setBackground(NativeUI.flatRipple(this,0x00ffffff,10));addSub.setStateListAnimator(null);
     addSub.setOnClickListener(v->textDialog("New Subtopic in "+t.title,"",120,subTitle->{JeeSyllabusCatalog.addCustomSubtopic(this,ch,t.id,subTitle);render();toast("Subtopic added.");}));
     th.addView(addSub);
     if(t.subtopics.isEmpty()){
      CheckBox cb=NativeUI.check(this);cb.setText("Topic completed");cb.setTextColor(INK);cb.setChecked(st.optJSONObject("checked")!=null&&st.optJSONObject("checked").optBoolean(t.id));
      cb.setOnCheckedChangeListener((v,on)->{JeeSyllabusCatalog.toggleLeaf(this,ch,t.id);render();});row.addView(cb);
     }else{
      for(JeeSyllabusCatalog.Subtopic sub:t.subtopics){
       CheckBox cb=NativeUI.check(this);cb.setText(sub.title);cb.setTextSize(13);cb.setTextColor(MUTED);cb.setChecked(st.optJSONObject("checked")!=null&&st.optJSONObject("checked").optBoolean(sub.id));
       cb.setOnCheckedChangeListener((v,on)->{JeeSyllabusCatalog.toggleLeaf(this,ch,sub.id);render();});row.addView(cb);
      }
     }
    }
    button(row,"+ Add Topic to "+ch.title,()->textDialog("New Topic in "+ch.title,"",120,topTitle->{JeeSyllabusCatalog.addCustomTopic(this,ch.id,topTitle);render();toast("Topic added.");}),false);
   }
  }
 }
 void lectureLogDialog(JeeSyllabusCatalog.Chapter preselected){
  List<JeeSyllabusCatalog.Chapter> all=JeeSyllabusCatalog.chapters(this);
  JSONObject st=JeeSyllabusCatalog.loadState(this);
  if(preselected==null){
   for(JeeSyllabusCatalog.Chapter c:all)if(JeeSyllabusCatalog.progress(c,st)[3]==1){preselected=c;break;}
   if(preselected==null&&!all.isEmpty())preselected=all.get(0);
  }
  if(preselected==null)return;
  LinearLayout box=column();
  note(box,"Tick all topics covered after your lecture ends:");
  Spinner spin=new Spinner(this);
  List<String> names=new ArrayList<>();int sel=0;
  for(int i=0;i<all.size();i++){JeeSyllabusCatalog.Chapter c=all.get(i);names.add("Cl "+c.classLevel+" "+c.subject+" · "+c.title);if(c.id.equals(preselected.id))sel=i;}
  spin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
  spin.setSelection(sel);box.addView(spin);
  LinearLayout topicBox=column();box.addView(topicBox);
  final List<String> checkedIds=new ArrayList<>();
  Runnable fillTopics=()->{
   topicBox.removeAllViews();checkedIds.clear();
   JeeSyllabusCatalog.Chapter picked=all.get(spin.getSelectedItemPosition());
   JSONObject chk=JeeSyllabusCatalog.loadState(this).optJSONObject("checked");
   for(JeeSyllabusCatalog.Topic t:picked.topics){
    topicBox.addView(text(t.title,14,INK));
    if(t.subtopics.isEmpty()){
     CheckBox cb=NativeUI.check(this);cb.setText(t.title);cb.setTextColor(MUTED);
     boolean was=chk!=null&&chk.optBoolean(t.id);cb.setChecked(was);if(was)checkedIds.add(t.id);
     cb.setOnCheckedChangeListener((v,on)->{if(on){if(!checkedIds.contains(t.id))checkedIds.add(t.id);}else checkedIds.remove(t.id);});
     topicBox.addView(cb);
    }else for(JeeSyllabusCatalog.Subtopic sub:t.subtopics){
     CheckBox cb=NativeUI.check(this);cb.setText(sub.title);cb.setTextSize(13);cb.setTextColor(MUTED);
     boolean was=chk!=null&&chk.optBoolean(sub.id);cb.setChecked(was);if(was)checkedIds.add(sub.id);
     cb.setOnCheckedChangeListener((v,on)->{if(on){if(!checkedIds.contains(sub.id))checkedIds.add(sub.id);}else checkedIds.remove(sub.id);});
     topicBox.addView(cb);
    }
   }
  };
  spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){fillTopics.run();}public void onNothingSelected(AdapterView<?> p){}});
  fillTopics.run();
  EditText noteIn=field(box,"Lecture summary / homework","",false);
  showForm("What happened in lecture?",box,()->{
   JeeSyllabusCatalog.Chapter chosen=all.get(spin.getSelectedItemPosition());
   JeeSyllabusCatalog.logLecture(this,chosen,checkedIds,noteIn.getText().toString());
   render();toast("Lecture progress saved!");
  });
 }
 void addChapterDialog(){
  LinearLayout box=column();
  Spinner cls=new Spinner(this);cls.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Class 11","Class 12"}));box.addView(cls);
  Spinner sub=new Spinner(this);sub.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Physics","Chemistry","Maths"}));box.addView(sub);
  EditText title=field(box,"Chapter name","",false);
  showForm("Add Chapter",box,()->{
   String t=title.getText().toString().trim();if(t.isEmpty())throw new IllegalArgumentException("Enter a chapter name.");
   JeeSyllabusCatalog.addCustomChapter(this,cls.getSelectedItemPosition()==1?12:11,sub.getSelectedItem().toString(),t);
   render();toast("Chapter added to syllabus.");
  });
 }
 void aiWeeklyPlanDialog(){
  LinearLayout box=column();
  note(box,"Pick Class, Subject, Chapter & Topic. Automatically lowers load on heavy FR05/coaching class days and adds Spaced Revision suggestions.");
  List<JeeSyllabusCatalog.Chapter> allCh=JeeSyllabusCatalog.chapters(this);
  String[] clsKeys={"all","11","12"},clsLabels={"All Classes (11 + 12)","Class 11","Class 12"};
  String[] subKeys={"all","Physics","Chemistry","Maths"},subLabels={"All Subjects (PCM)","Physics","Chemistry","Maths"};
  Spinner clsSpin=new Spinner(this);clsSpin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,clsLabels));box.addView(clsSpin);
  Spinner subSpin=new Spinner(this);subSpin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,subLabels));box.addView(subSpin);
  Spinner chSpin=new Spinner(this);box.addView(chSpin);
  Spinner topSpin=new Spinner(this);box.addView(topSpin);

  final List<JeeSyllabusCatalog.Chapter> filteredCh=new ArrayList<>();
  final List<JeeSyllabusCatalog.Topic> filteredTop=new ArrayList<>();

  Runnable refreshTopics=()->{
   filteredTop.clear();
   List<String> tNames=new ArrayList<>();tNames.add("Topic: Auto (Next Unchecked)");
   int cp=chSpin.getSelectedItemPosition();
   if(cp>0&&cp-1<filteredCh.size()){
    for(JeeSyllabusCatalog.Topic t:filteredCh.get(cp-1).topics){filteredTop.add(t);tNames.add(t.title);}
   }
   topSpin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,tNames));
  };
  Runnable refreshChapters=()->{
   filteredCh.clear();
   String ck=clsKeys[clsSpin.getSelectedItemPosition()],sk=subKeys[subSpin.getSelectedItemPosition()];
   List<String> cNames=new ArrayList<>();cNames.add("Chapter: Auto (Smart Mix)");
   for(JeeSyllabusCatalog.Chapter ch:allCh){
    if(!"all".equals(ck)&&!String.valueOf(ch.classLevel).equals(ck))continue;
    if(!"all".equals(sk)&&!ch.subject.equals(sk))continue;
    filteredCh.add(ch);cNames.add("Cl "+ch.classLevel+" "+ch.subject+" · "+ch.title);
   }
   chSpin.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,cNames));
   refreshTopics.run();
  };
  AdapterView.OnItemSelectedListener relist=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){refreshChapters.run();}public void onNothingSelected(AdapterView<?> p){}};
  clsSpin.setOnItemSelectedListener(relist);subSpin.setOnItemSelectedListener(relist);
  chSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){refreshTopics.run();}public void onNothingSelected(AdapterView<?> p){}});
  refreshChapters.run();

  Spinner focus=new Spinner(this);focus.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Balanced PCM","Clear Backlog Chapters First","Deepen Running Chapters First","Revision & PYQ Sprint"}));box.addView(focus);
  EditText hours=field(box,"Self-study blocks per day (1–5)","3",true);
  EditText start=field(box,"Start hour (HH:MM)","18:00",false);
  CheckBox revBox=NativeUI.check(this);revBox.setText("Include Spaced Revision & light class-day load");revBox.setTextColor(INK);revBox.setChecked(true);box.addView(revBox);
  EditText pref=field(box,"Preference note (optional)","",false);
  showForm("Precise AI Weekly Plan",box,()->{
   int h=Math.max(1,Math.min(5,Integer.parseInt(hours.getText().toString().trim())));
   int fp=focus.getSelectedItemPosition();
   String modeStr=fp==1?"backlog":fp==2?"running":fp==3?"revision":"balanced";
   String ck=clsKeys[clsSpin.getSelectedItemPosition()],sk=subKeys[subSpin.getSelectedItemPosition()];
   int cp=chSpin.getSelectedItemPosition(),tp=topSpin.getSelectedItemPosition();
   String chId=(cp>0&&cp-1<filteredCh.size())?filteredCh.get(cp-1).id:"";
   String topId=(tp>0&&tp-1<filteredTop.size())?filteredTop.get(tp-1).id:"";
   boolean incRev=revBox.isChecked();
   String st=start.getText().toString().trim(),pr=pref.getText().toString().trim();
   toast("Generating 7-day clash-free study plan…");
   io.execute(()->{
    int count=JeeSyllabusCatalog.generateWeeklyPlan(this,s,ck,sk,chId,topId,modeStr,h,st,incRev,pr);
    runOnUiThread(()->{engine.publish();ReminderReceiver.schedule(this);render();toast("Added "+count+" study blocks & To-Dos!");});
   });
  });
 }
 void scheduleBlock(LinearLayout parent,JSONObject block){
  LinearLayout row=pair(parent);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),dp(12),dp(10),dp(12));boolean rest=block.optBoolean("isBreak");row.setBackground(NativeUI.bg(rest?(AppAppearance.light(this)?0x087357a8:0x06ffffff):(AppAppearance.light(this)?0x126956a2:0x14c9baff),12));
  TextView time=text(NativeUI.formatTime(this,block.optString("start"))+"\n"+NativeUI.formatTime(this,block.optString("end")),12,MUTED);time.setLineSpacing(dp(4),1);row.addView(time,new LinearLayout.LayoutParams(dp(76),-2));TextView tag=text(block.optString("tag",rest?"Break":"Lecture"),14,rest?MUTED:INK);tag.setTypeface(NativeUI.font(this,!rest));row.addView(tag,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)row.getLayoutParams();lp.bottomMargin=dp(6);row.setLayoutParams(lp);
 }
 class LessonRow {LinearLayout box;Button startBtn,endBtn;EditText tag;CheckBox rest;String id,startVal,endVal;LessonRow(LinearLayout parent,JSONObject b,List<LessonRow> rows){id=b.optString("id",J.id());startVal=b.optString("start","15:45");endVal=b.optString("end","17:00");box=column();box.setPadding(dp(10),dp(4),dp(10),dp(12));box.setBackground(NativeUI.surface(MainActivity.this,0x18ffffff,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(14);parent.addView(box,lp);LinearLayout times=new LinearLayout(MainActivity.this);LinearLayout left=column(),right=column();times.addView(left,new LinearLayout.LayoutParams(0,-2,1));times.addView(right,new LinearLayout.LayoutParams(0,-2,1));box.addView(times);startBtn=button(left,"Start: "+NativeUI.formatTime(MainActivity.this,startVal),()->pickTime(startVal,v->{startVal=v;startBtn.setText("Start: "+NativeUI.formatTime(MainActivity.this,v));}),false);endBtn=button(right,"End: "+NativeUI.formatTime(MainActivity.this,endVal),()->pickTime(endVal,v->{endVal=v;endBtn.setText("End: "+NativeUI.formatTime(MainActivity.this,v));}),false);tag=field(box,"Activity tag",b.optString("tag","Online lecture"),false);rest=NativeUI.check(MainActivity.this);rest.setText("This is a break");rest.setTextColor(INK);rest.setChecked(b.optBoolean("isBreak"));box.addView(rest);button(box,"Remove block",()->{rows.remove(this);parent.removeView(box);},false);}JSONObject value(){return J.o("id",id,"start",startVal,"end",endVal,"tag",tag.getText().toString().trim(),"isBreak",rest.isChecked());}}
 void pickTime(String current,TextSave onPick){
  int h=15,m=45;try{String[] p=current.split(":");h=Integer.parseInt(p[0]);m=Integer.parseInt(p[1]);}catch(Exception ignored){}
  new android.app.TimePickerDialog(this,(view,hourOfDay,minute)->{try{onPick.save(String.format(Locale.US,"%02d:%02d",hourOfDay,minute));}catch(Exception ignored){}},h,m,AppAppearance.is24h(this)).show();
 }
 JSONObject latestSchedule(JSONObject prior){JSONObject latest=s.record(prior.optString("id"));if(latest==null||latest.optBoolean("deleted"))throw new IllegalStateException("This schedule was removed on another device.");return latest;}
 void scheduleEditor(JSONObject prior){LinearLayout box=column();EditText title=field(box,"Schedule name",prior==null?"Tuition":prior.optString("title"),false);note(box,"Repeat on these days");WeekdayPicker days=new WeekdayPicker(this,prior==null?new JSONArray().put(2).put(5):J.arr(prior,"days"));box.addView(days);CheckBox auto=NativeUI.check(this);auto.setText("Count scheduled attendance toward daily study");auto.setTextColor(INK);auto.setChecked(prior==null||prior.optBoolean("autoCredit"));box.addView(auto);note(box,"Times use "+(prior==null?java.time.ZoneId.systemDefault().getId():prior.optString("timeZone"))+". Credit starts from the next complete lesson after creation.");LinearLayout lessons=column();box.addView(lessons);List<LessonRow> rows=new ArrayList<>();JSONArray blocks=prior==null?new JSONArray().put(J.o("start","15:45","end","17:00","tag","Lecture 1")).put(J.o("start","17:00","end","17:15","isBreak",true,"tag","Break")).put(J.o("start","17:15","end","18:30","tag","Lecture 2")).put(J.o("start","18:30","end","18:45","isBreak",true,"tag","Break")).put(J.o("start","18:45","end","20:00","tag","Lecture 3")):J.arr(prior,"blocks");for(int i=0;i<blocks.length();i++)rows.add(new LessonRow(lessons,blocks.optJSONObject(i),rows));button(box,"Add lesson or break",()->{LessonRow added=new LessonRow(lessons,J.o("start","20:00","end","20:15"),rows);rows.add(added);if(box.getTag() instanceof TextView)clearErrorWhenEdited(added.box,(TextView)box.getTag());},false);
 showForm("Weekly schedule",box,()->{JSONArray b=new JSONArray(),d=days.value();for(LessonRow row:rows)b.put(row.value());int minutes=Tuition.validate(b);if(d.length()==0)throw new IllegalArgumentException("Choose at least one day.");String name=title.getText().toString().trim();if(name.isEmpty()||name.length()>120)throw new IllegalArgumentException("Use a schedule name up to 120 characters.");JSONObject sc=prior==null?J.o("createdAt",SyncClock.now(),"startDate",J.day(SyncClock.now()),"skipDates",new JSONArray(),"timeZone",java.time.ZoneId.systemDefault().getId()):latestSchedule(prior);NativeStore.combine(sc,J.o("type","schedule","kind","tuition","title",name,"time",b.optJSONObject(0).optString("start"),"minutes",minutes,"days",d,"blocks",b,"enabled",prior==null||sc.optBoolean("enabled"),"autoCredit",auto.isChecked()));s.put(prior==null?"schedule_"+J.id():prior.optString("id"),sc);engine.publish();ReminderReceiver.schedule(this);render();});}
 void activity(){
  subTabSwitcher(new String[]{"overview","leaderboard"},new String[]{"Overview","Leaderboard"},activityTab,k->{activityTab=k;render();});
  if("leaderboard".equals(activityTab)){leaderboardView();return;}
  note(content,"Your time, clearly accounted for.");
  LinearLayout phone=card();heading(phone,"On this device");LinearLayout phoneBody=column();phone.addView(phoneBody);note(phoneBody,"Reading today's usage…");
  Button refresh=button(phone,"Refresh usage",()->refreshPhoneUsage(phoneBody),false);refreshPhoneUsage(phoneBody);
  actionRow(phone,"App categories","Choose how each installed app counts",this::appCategories);
  LinearLayout shared=card();heading(shared,"Across your devices");allUsageTotal=note(shared,"");sharedUsageList=column();shared.addView(sharedUsageList);note(shared,"Browser and Windows time on the same PC is reconciled before this total. Tap an app to change its category.");usageRevision=-1;
  LinearLayout status=card();heading(status,"Focus awareness");activityText=note(status,"");
  switcher(status,"Pause focus for distractions",s.settings().optBoolean("autoStudyEnabled",true),on->{JSONObject j=s.settings();J.set(j,"autoStudyEnabled",on);J.set(j,"autoController",s.device);s.put("settings_profile",j);});
  note(status,"Two study detections resume focus. A browser’s app name cannot identify its current page; use a category correction when needed.");
  actionRow(status,"Timing controller",s.device.equals(s.settings().optString("autoController"))?"This phone controls automatic timing":"Use this phone for automatic timing",()->{JSONObject j=s.settings();J.set(j,"autoController",s.device);s.put("settings_profile",j);toast("This phone now controls automatic timing.");render();});
  actionRow(status,"Correct the detected app","Your choice overrides AI",()->{JSONObject j=J.obj(s.prefs.getString("activitySample","{}"));if(j.optString("app").isEmpty())throw new IllegalArgumentException("Open an app first, then return here.");classify(j.optString("app"),j.optString("label"));});
  actionRow(status,"AI configuration",ActivityMonitor.configured(this)?"Key saved on this phone":"Add your API key",this::aiDialog);
  if(!UsageReader.allowed(this))button(status,"Enable Usage access",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),true);updateActivity();
 }
 private JSONObject leaderboardStats(){
  long now=SyncClock.now(),cutoff=now-7*86400000L;
  long study=0,distraction=0,week=0;
  Set<String> active=new HashSet<>(),weekDays=new HashSet<>();
  Calendar day=Calendar.getInstance();day.setTimeInMillis(now);
  for(int i=0;i<7;i++){weekDays.add(J.day(day.getTimeInMillis()));day.add(Calendar.DATE,-1);}
  JSONArray sessions=s.all("session"),activities=UsageMath.dedupe(s.all("activity"));
  for(int i=0;i<sessions.length();i++){
   JSONObject row=sessions.optJSONObject(i);
   if(row==null||!"focus".equals(row.optString("mode")))continue;
   long ms=Math.max(0,row.optLong("durationMs")),end=row.optLong("endedAt");
   String date=J.day(end);
   if(end>=cutoff)study+=ms;
   if(weekDays.contains(date))week+=ms;
   if(ms>=60000L)active.add(date);
  }
  for(int i=0;i<activities.length();i++){
   JSONObject row=activities.optJSONObject(i);
   if(row==null||row.optLong("startedAt")<cutoff)continue;
   long ms=Math.max(0,row.optLong("durationMs"));
   String category=engine.category(row.optString("app"),row.optString("category","unknown"));
   if("study".equals(category)||"productive".equals(category))study+=ms;
   else if("distraction".equals(category))distraction+=ms;
  }
  int streak=0;
  day.setTimeInMillis(now);
  if(!active.contains(J.day(now)))day.add(Calendar.DATE,-1);
  while(active.contains(J.day(day.getTimeInMillis()))){streak++;day.add(Calendar.DATE,-1);}
  String name=s.settings().optString("name","").trim();
  if(name.isEmpty()&&cloud.isGoogleSignedIn())name=cloud.googleName().trim();
  return J.o("name",name.isEmpty()?"Student":name,"totalMinutes",Math.round(s.studied(false)/60000.0),
   "weekMinutes",Math.round(week/60000.0),"streak",streak,"focusScore",Math.round(100.0*study/Math.max(1,study+distraction)),
   "distractMinutes",Math.round(distraction/60000.0),"isSelf",true);
 }
 private void publishScore(JSONObject score)throws Exception{
  cloud.publishGlobalLeaderboard(score.optString("name"),score.optLong("totalMinutes"),score.optLong("weekMinutes"),
   score.optInt("streak"),score.optInt("focusScore"),score.optLong("distractMinutes"));
 }
 void publishGlobalStatsSync(){
  if(s==null||cloud==null||!s.prefs.getBoolean("cloud",false)||cloud.isGlobalLeaderboardCompanion())return;
  try{publishScore(leaderboardStats());}catch(Exception ignored){ /* The next foreground refresh retries. */ }
 }
 private static String classifyLeaderboardError(String err){
  String msg=(err==null||err.trim().isEmpty())?"Network unreachable":err.trim();
  String up=msg.toUpperCase(Locale.US);
  if(up.contains("403")||up.contains("401")||up.contains("PERMISSION")||up.contains("UNAUTHENTICATED")||up.contains("MISSING OR INSUFFICIENT"))return "Permission denied ("+msg+")";
  return "Offline ("+msg+")";
 }
 void leaderboardView(){
  LinearLayout spotCard=card();spotCard.setTag("coach_leaderboard");heading(spotCard,"Global Leaderboard");
  if(!s.prefs.getBoolean("cloud",false)){
   note(spotCard,"Enable sync to join the leaderboard. Other participants can see your display name, totals, streak and focus score.");
   button(spotCard,"Account & sync",()->{page="Settings";settingsFolder="account";render();},true);
   return;
  }
  TextView spotNote=note(spotCard,"Updating global standings…");
  LinearLayout spotHost=new LinearLayout(this);spotHost.setOrientation(LinearLayout.VERTICAL);spotCard.addView(spotHost);
  LinearLayout lbBtns=pair(spotCard);
  chip(half(lbBtns,false),"↻ Refresh Global",()->render());
  String rawSetName=s.settings().optString("name","").trim();
  final String curSetName=(rawSetName.isEmpty()&&cloud.isGoogleSignedIn())?cloud.googleName().trim():rawSetName;
  chip(half(lbBtns,true),"Edit Display Name",()->textDialog("Leaderboard display name",curSetName,60,nm->{JSONObject st=s.settings();J.set(st,"name",nm);s.put("settings_profile",st);render();}));
  final long gen=renderGeneration;
  netPool.execute(()->{
   JSONObject localScore=leaderboardStats();
   JSONArray globalList=new JSONArray();
   boolean companion=cloud.isGlobalLeaderboardCompanion(),readOk=false,ownerFound=false;
   String pubErr="",fetchErr="";
   if(!companion){
    try{publishScore(localScore);}
    catch(Exception ex){pubErr=ex.getMessage()==null?"Publish failed":ex.getMessage();}
   }
   try{
    globalList=cloud.fetchGlobalLeaderboard();
    companion=cloud.isGlobalLeaderboardCompanion();
    readOk=true;
   }catch(Exception ex){
    fetchErr=ex.getMessage()==null?"Offline":ex.getMessage();
   }
   int remoteCount=globalList.length();
   for(int i=0;i<remoteCount;i++){JSONObject u=globalList.optJSONObject(i);if(u!=null&&u.optBoolean("isSelf")){ownerFound=true;break;}}
   if(globalList.length()==0){
    globalList.put(localScore);
   }
   JSONObject bestFocus=null,worstDist=null;long bestD=-1;
   for(int i=0;i<globalList.length();i++){
    JSONObject u=globalList.optJSONObject(i);if(u==null)continue;
    if(bestFocus==null||u.optLong("totalMinutes")>bestFocus.optLong("totalMinutes"))bestFocus=u;
    long dm=u.has("distractMinutes")?u.optLong("distractMinutes"):Math.round(u.optLong("totalMinutes")*(100.0-Math.max(1,u.optInt("focusScore",100)))/Math.max(1,u.optInt("focusScore",100)));
    if(worstDist==null||dm>bestD||(dm==bestD&&u.optInt("focusScore",100)<worstDist.optInt("focusScore",100))){bestD=dm;worstDist=u;}
   }
   final JSONObject fFocus=bestFocus,fDist=worstDist;final JSONArray fAll=globalList;final long fDistMin=Math.max(0,bestD);
   final int fCnt=globalList.length(),fRemoteCnt=remoteCount;
   final boolean fReadOk=readOk,fCompanion=companion,fOwnerFound=ownerFound;
   final String fPubErr=pubErr,fFetchErr=fetchErr;
   runOnUiThread(()->{
    if(isFinishing()||isDestroyed()||gen!=renderGeneration)return;
    spotHost.removeAllViews();
    String people=fCnt+" "+(fCnt==1?"person":"people");
    String selfSuffix=fCompanion?" (Your space)":" (You)";
    if(!fReadOk){
     spotNote.setText(classifyLeaderboardError(fFetchErr)+" · Private local stats retained");
    }else if(!fPubErr.isEmpty()){
     spotNote.setText("Global Firestore ("+people+") · Publish "+classifyLeaderboardError(fPubErr));
    }else if(fCompanion){
     spotNote.setText("Global Firestore · Paired companion ("+(fOwnerFound?"reading space owner score":"space owner has not published yet")+") · "+people);
    }else if(fRemoteCnt==0){
     spotNote.setText("Global Firestore · No remote scores yet · Local preview");
    }else{
     spotNote.setText("Global Firestore · Synced · "+people);
    }
    if(fFocus!=null){
     String fName=fFocus.optString("name","Student")+(fFocus.optBoolean("isSelf")?selfSuffix:"");
     long fMin=fFocus.optLong("totalMinutes");
     LinearLayout heroF=new LinearLayout(this);heroF.setOrientation(LinearLayout.VERTICAL);heroF.setPadding(dp(18),dp(16),dp(18),dp(16));
     GradientDrawable bgF=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff0a2e22,0xff0f1822});bgF.setCornerRadius(dp(20));bgF.setStroke(dp(1.2f),0xff34d399);heroF.setBackground(bgF);
     TextView eF=new TextView(this);eF.setText("MOST TIME FOCUSED");eF.setTextSize(10.5f);eF.setLetterSpacing(0.14f);eF.setTextColor(0xff34d399);eF.setTypeface(NativeUI.font(this,true));
     TextView nF=new TextView(this);nF.setText(fName);nF.setTextSize(20);nF.setTextColor(0xffffffff);nF.setTypeface(NativeUI.font(this,true));nF.setPadding(0,dp(4),0,dp(2));
     TextView tF=new TextView(this);tF.setText(J.duration(fMin*60000L));tF.setTextSize(30);tF.setTextColor(0xffffffff);tF.setTypeface(NativeUI.font(this,true));
     TextView mF=new TextView(this);mF.setText(fFocus.optInt("focusScore")+"% focus share · "+fFocus.optInt("streak")+"d streak");mF.setTextSize(12.5f);mF.setTextColor(0xffcbd5e1);mF.setPadding(0,dp(4),0,0);
     heroF.addView(eF);heroF.addView(nF);heroF.addView(tF);heroF.addView(mF);
     LinearLayout.LayoutParams lpF=new LinearLayout.LayoutParams(-1,-2);lpF.bottomMargin=dp(12);spotHost.addView(heroF,lpF);
    }
    if(fDist!=null){
     String dName=fDist.optString("name","Student")+(fDist.optBoolean("isSelf")?selfSuffix:"");
     LinearLayout heroD=new LinearLayout(this);heroD.setOrientation(LinearLayout.VERTICAL);heroD.setPadding(dp(18),dp(16),dp(18),dp(16));
     GradientDrawable bgD=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff34111c,0xff16121b});bgD.setCornerRadius(dp(20));bgD.setStroke(dp(1.2f),0xfffb7185);heroD.setBackground(bgD);
     TextView eD=new TextView(this);eD.setText("MOST DISTRACTED PERSON");eD.setTextSize(10.5f);eD.setLetterSpacing(0.14f);eD.setTextColor(0xfffb7185);eD.setTypeface(NativeUI.font(this,true));
     TextView nD=new TextView(this);nD.setText(dName);nD.setTextSize(20);nD.setTextColor(0xffffffff);nD.setTypeface(NativeUI.font(this,true));nD.setPadding(0,dp(4),0,dp(2));
     TextView tD=new TextView(this);tD.setText(J.duration(fDistMin*60000L));tD.setTextSize(30);tD.setTextColor(0xffffffff);tD.setTypeface(NativeUI.font(this,true));
     TextView mD=new TextView(this);mD.setText(fDistMin>0?(fDist.optInt("focusScore")+"% focus share · Needs stronger blocking"):"Zero distractions recorded yet");mD.setTextSize(12.5f);mD.setTextColor(0xffcbd5e1);mD.setPadding(0,dp(4),0,0);
     heroD.addView(eD);heroD.addView(nD);heroD.addView(tD);heroD.addView(mD);
     LinearLayout.LayoutParams lpD=new LinearLayout.LayoutParams(-1,-2);lpD.bottomMargin=dp(12);spotHost.addView(heroD,lpD);
    }
    if(fRemoteCnt>0){
     TextView rh=note(spotHost,"Global rankings · Top "+Math.min(25,fRemoteCnt));rh.setTypeface(NativeUI.font(this,true));rh.setTextColor(INK);
     for(int i=0;i<Math.min(25,fAll.length());i++){
      JSONObject u=fAll.optJSONObject(i);if(u==null)continue;
      LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
      row.setPadding(dp(12),dp(10),dp(12),dp(10));row.setBackground(NativeUI.wellCard(this,12));
      TextView rk=text("#"+(i+1),13,0xff34d399);rk.setTypeface(NativeUI.font(this,true));row.addView(rk,new LinearLayout.LayoutParams(dp(34),-2));
      TextView nm=text(u.optString("name","Student")+(u.optBoolean("isSelf")?selfSuffix:""),14,INK);nm.setTypeface(NativeUI.font(this,u.optBoolean("isSelf")));row.addView(nm,new LinearLayout.LayoutParams(0,-2,1f));
      TextView tm=text(J.duration(u.optLong("totalMinutes")*60000L)+" · "+u.optInt("focusScore")+"%",13,MUTED);row.addView(tm);
      LinearLayout.LayoutParams rLp=new LinearLayout.LayoutParams(-1,-2);rLp.bottomMargin=dp(6);spotHost.addView(row,rLp);
     }
    }
   });
  });
 }
 void refreshPhoneUsage(LinearLayout target){
  if(Boolean.TRUE.equals(target.getTag()))return;target.setTag(Boolean.TRUE);final long generation=renderGeneration;
  io.execute(()->{JSONArray rows=UsageReader.read(this,1);runOnUiThread(()->{if(isFinishing()||isDestroyed()||generation!=renderGeneration)return;target.setTag(null);drawPhoneUsage(target,rows,false);});});
 }
 void drawPhoneUsage(LinearLayout target,JSONArray data,boolean expanded){
  target.removeAllViews();List<JSONObject> rows=new ArrayList<>();long total=0,focus=0,distraction=0;
  for(int i=0;i<data.length();i++){JSONObject row=data.optJSONObject(i);long ms=Math.max(0,row.optLong("durationMs"));if(ms==0)continue;rows.add(row);total+=ms;String category=engine.category(row.optString("app"),row.optString("category","unknown"));if("study".equals(category)||"productive".equals(category))focus+=ms;else if("distraction".equals(category))distraction+=ms;}
  if(!UsageReader.allowed(this)){note(target,"Allow Usage access to see app time and distraction totals.");button(target,"Enable Usage access",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),true);return;}
  if(rows.isEmpty()){note(target,"No app usage recorded today yet. Use your phone, then refresh this view.");return;}
  target.addView(new UsageSummary(this,total,focus,distraction));divider(target);rows.sort((a,b)->Long.compare(b.optLong("durationMs"),a.optLong("durationMs")));
  int limit=expanded?rows.size():Math.min(10,rows.size());
  for(int i=0;i<limit;i++){JSONObject row=rows.get(i);String app=row.optString("app"),label=row.optString("label",app),category=engine.category(app,row.optString("category","unknown"));actionRow(target,label,J.duration(row.optLong("durationMs"))+" · "+categoryLabel(category),()->classify(app,label));}
  if(rows.size()>10)button(target,expanded?"Show top 10 apps":"Show all "+rows.size()+" apps",()->drawPhoneUsage(target,data,!expanded),false);
  TextView stamp=note(target,"Updated "+new java.text.SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()));stamp.setTextSize(11);
 }
 void reviewEnrollment(String value){
  JSONObject qr=J.obj(value);
  boolean invite="space-invite".equals(qr.optString("kind"))&&qr.optString("code").startsWith("Q");
  String details="Project: "+qr.optString("project")+"\nDatabase: "+qr.optString("database")+"\n\n";
  String message=invite?"Join the other device’s space? This phone will back up its current data locally and switch to the shared workspace.":"Approve only a QR shown on your own computer. It will gain access to this phone’s shared goals, timers and usage.";
  builder().setTitle(invite?"Join shared space?":"Connect this companion?").setMessage(details+message)
   .setNegativeButton("Cancel",null).setPositiveButton("Connect",(d,n)->network(()->{
    if(!invite)return cloud.approve(value);
    cloud.join(value);return "Connected. Your data is syncing.";
   })).show();
 }
 void appCategories(){loadAppPicker(false,false,Collections.emptySet(),"App categories",null,entry->classify(entry.id,entry.label));}
 void classify(String app,String label){String[] categories={"study","productive","distraction","communication","neutral","unknown"};String[] names={"Study","Productive","Distracting","Communication","Neutral","Unclassified"};String current=engine.category(app,"unknown");int selected=5;for(int i=0;i<categories.length;i++)if(categories[i].equals(current))selected=i;final int[] choice={selected};builder().setTitle(label).setSingleChoiceItems(names,selected,(d,n)->choice[0]=n).setNegativeButton("Cancel",null).setPositiveButton("Save category",(d,n)->act(()->{s.put("classification_"+Integer.toHexString(app.hashCode()),J.o("type","classification","app",app,"category",categories[choice[0]],"reason","Your manual correction","manual",true,"ai",false));render();})).show();}
 void settings(){
  if(!settingsFolder.isEmpty()){
   Button back=button(content,"← All Settings Folders",()->{settingsFolder="";render();},false);
   LinearLayout.LayoutParams bLp=(LinearLayout.LayoutParams)back.getLayoutParams();bLp.topMargin=0;bLp.bottomMargin=dp(12);
   if("appearance".equals(settingsFolder)){
    LinearLayout appearance=card();appearance.setTag("coach_theme");heading(appearance,"Appearance & Motion");appearance.addView(new AppearancePicker(this,this::render));note(appearance,"Black & White OLED (Default), Dark, Light, or System theme.");
    TextView bgHdr=text("Wallpaper & Surface",15,INK);bgHdr.setTypeface(NativeUI.font(this,true));bgHdr.setPadding(0,dp(12),0,dp(6));appearance.addView(bgHdr);
    String bg=AppAppearance.bgPreset(this);
    String[] bgKeys={"none","titanium","liquid","cobalt","violet","forest","crimson","goldsand","cyanice","rosequartz","amber","nebula","silver","mint","aurora","sunset"};
    String[] bgNames={"Pure OLED","Titanium","Liquid","Cobalt","Violet Silk","Forest Glass","Crimson","Gold Sand","Cyan Ice","Rose Quartz","Amber Ember","Nebula Indigo","Silver Wave","Emerald Mint","Aurora","Sunset"};
    for(int i=0;i<bgKeys.length;i+=2){
     LinearLayout row=pair(appearance);
     for(int j=0;j<2&&i+j<bgKeys.length;j++){
      final String k=bgKeys[i+j];final String lbl=bgNames[i+j];
      boolean active=k.equals(bg);
      LinearLayout cell=half(row,j==1);
      LinearLayout chipBox=new LinearLayout(this);chipBox.setOrientation(LinearLayout.VERTICAL);
      chipBox.setPadding(dp(8),dp(8),dp(8),dp(9));
      GradientDrawable bgDraw=new GradientDrawable();
      bgDraw.setColor(active?(AppAppearance.light(this)?0x18000000:0x22ffffff):AppAppearance.well(this));
      bgDraw.setCornerRadius(dp(14));
      bgDraw.setStroke(dp(active?2:1),active?GREEN:(AppAppearance.light(this)?0x24000000:0x28ffffff));
      chipBox.setBackground(bgDraw);
      FrameLayout preview=new FrameLayout(this);
      GradientDrawable prevBg;
      if("aurora".equals(k))prevBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff042f2e,0xff0d9488,0xff1e1b4b});
      else if("sunset".equals(k))prevBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff431407,0xffc2410c,0xff311042});
      else if("none".equals(k))prevBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff050507,0xff121216});
      else{prevBg=new GradientDrawable();prevBg.setColor(0xff141418);}
      prevBg.setCornerRadius(dp(12));
      prevBg.setStroke(dp(1),active?GREEN:0x22ffffff);
      preview.setBackground(prevBg);
      preview.setClipToOutline(true);
      if(AppAppearance.isPresetBg(k)){
       Bitmap thumb=AppAppearance.bgThumbnail(this,k,dp(160),dp(110));
       if(thumb!=null){
        ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setImageBitmap(thumb);
        preview.addView(iv,new FrameLayout.LayoutParams(-1,-1));
       }
      }
      if(active){
       TextView chk=text("✓",11,0xff09090b);chk.setTypeface(NativeUI.font(this,true));chk.setGravity(Gravity.CENTER);
       GradientDrawable chkBg=new GradientDrawable();chkBg.setShape(GradientDrawable.OVAL);chkBg.setColor(GREEN);chk.setBackground(chkBg);
       FrameLayout.LayoutParams chkLp=new FrameLayout.LayoutParams(dp(20),dp(20),Gravity.TOP|Gravity.END);chkLp.setMargins(0,dp(6),dp(6),0);
       preview.addView(chk,chkLp);
      }
      LinearLayout.LayoutParams pLp=new LinearLayout.LayoutParams(-1,dp(74));pLp.bottomMargin=dp(6);
      chipBox.addView(preview,pLp);
      TextView tv=text(lbl,13,active?INK:(AppAppearance.light(this)?0xff27272a:0xffe4e4e7));
      tv.setTypeface(NativeUI.font(this,active));tv.setSingleLine(true);tv.setGravity(Gravity.CENTER);
      chipBox.addView(tv,new LinearLayout.LayoutParams(-1,-2));
      NativeUI.attachPressDepth(chipBox);
      chipBox.setOnClickListener(v->{AppAppearance.setBgPreset(this,k);render();toast("Background set to "+lbl+".");});
      LinearLayout.LayoutParams cLp=new LinearLayout.LayoutParams(-1,-2);cLp.bottomMargin=dp(8);cell.addView(chipBox,cLp);
     }
    }
    Bitmap customThumb="custom".equals(bg)?AppAppearance.bgThumbnail(this,"custom",dp(64),dp(64)):null;
    Work pickCustom=()->{
     Intent pick=new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
     startActivityForResult(Intent.createChooser(pick,"Choose background photo"),90);
    };
    if(customThumb!=null){
     LinearLayout customRow=new LinearLayout(this);customRow.setOrientation(LinearLayout.HORIZONTAL);customRow.setGravity(Gravity.CENTER_VERTICAL);
     FrameLayout thumbBox=new FrameLayout(this);
     GradientDrawable tBg=new GradientDrawable();tBg.setColor(0xff141418);tBg.setCornerRadius(dp(10));tBg.setStroke(dp(2),GREEN);
     thumbBox.setBackground(tBg);thumbBox.setClipToOutline(true);
     ImageView cIv=new ImageView(this);cIv.setScaleType(ImageView.ScaleType.CENTER_CROP);cIv.setImageBitmap(customThumb);
     thumbBox.addView(cIv,new FrameLayout.LayoutParams(-1,-1));
     LinearLayout.LayoutParams tLp=new LinearLayout.LayoutParams(dp(44),dp(44));tLp.rightMargin=dp(10);
     customRow.addView(thumbBox,tLp);
     Button cBtn=button(customRow,"Change Custom Photo (Active)",pickCustom,true);
     LinearLayout.LayoutParams cbLp=(LinearLayout.LayoutParams)cBtn.getLayoutParams();cbLp.width=0;cbLp.weight=1f;cbLp.topMargin=0;cbLp.bottomMargin=0;
     LinearLayout.LayoutParams rLp=new LinearLayout.LayoutParams(-1,-2);rLp.topMargin=dp(6);appearance.addView(customRow,rLp);
    }else{
     button(appearance,"custom".equals(bg)?"Change Custom Photo (Active)":"Choose Custom Photo",pickCustom,"custom".equals(bg));
    }
    bgOpacitySetting(appearance);
    bgDimSetting(appearance);
    glassBlurSetting(appearance);
    String tr=AppAppearance.transitionStyle(this);
    actionRow(appearance,"Page transition","spring".equals(tr)?"Spring slide":"fade".equals(tr)?"Fade scale":"Instant (off)",()->{String[] opts={"Spring slide","Fade scale","Instant (off)"},vals={"spring","fade","none"};int cur=Arrays.asList(vals).indexOf(tr);if(cur<0)cur=0;builder().setTitle("Page transition").setSingleChoiceItems(opts,cur,(d,n)->{AppAppearance.setTransitionStyle(this,vals[n]);d.dismiss();render();}).show();});
    switcher(appearance,"Animations",getSharedPreferences("appearance",0).getBoolean("animations",true),on->{getSharedPreferences("appearance",0).edit().putBoolean("animations",on).apply();if(!on)nav.finishMotion();render();});switcher(appearance,"Reduce transparency",AppAppearance.reduceTransparency(this),on->{getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",on).apply();render();});switcher(appearance,"Apple-style timer dock",musicDock(),on->{getSharedPreferences("appearance",0).edit().putBoolean("musicDock",on).apply();setCompactDock(false);updateDockTimer(s.timer());});
    button(appearance,"Widget style & glass",()->GoalWidget.showCustomizeDialog(this),false);
    button(appearance,"Replay welcome transition (Hello · नमस्ते)",()->{page="Today";settingsFolder="";render();showHelloIntro(null);},false);
   }else if("study".equals(settingsFolder)){
    LinearLayout rhythm=card();heading(rhythm,"Study Rhythm & Timers");JSONObject settings=s.settings();
    actionRow(rhythm,"Schedule clock",AppAppearance.is24h(this)?"24-hour (00:00–23:59)":"12-hour (AM/PM)",()->{AppAppearance.setTimeFormat24h(this,!AppAppearance.is24h(this));render();});
    actionRow(rhythm,"Timetable batch",TimetableImporter.batchCode(this),()->textDialog("Timetable batch code",TimetableImporter.batchCode(this),30,code->{TimetableImporter.setBatchCode(this,code);render();}));
    String[] keys={"dailyGoal","focusMinutes"},labels={"Daily goal","Focus duration"};
    for(int i=0;i<keys.length;i++){String key=keys[i],label=labels[i];actionRow(rhythm,label,J.duration(settings.optInt(key)*60000L),()->durationDialog(label,s.settings().optInt(key),false,n->{JSONObject latest=s.settings();J.set(latest,key,n);s.put("settings_profile",latest);render();}));}
    divider(rhythm);
    String rm=RingerManager.mode(this),rs=RingerManager.scope(this);
    String rmLabel="silent".equals(rm)?"Silent (DND)":"vibrate".equals(rm)?"Vibrate":"Off";
    actionRow(rhythm,"Auto Phone Silent / Vibrate",rmLabel,()->{
     String[] opts={"Off","Vibrate during class","Silent (Do Not Disturb)"},vals={"off","vibrate","silent"};
     int cur=Arrays.asList(vals).indexOf(rm);if(cur<0)cur=0;
     builder().setTitle("Auto Silent / Vibrate").setSingleChoiceItems(opts,cur,(d,n)->{
      String chosen=vals[n];d.dismiss();
      RingerManager.setMode(this,chosen);
      if("silent".equals(chosen)&&!RingerManager.hasPolicyAccess(this)){
       toast("Grant Do Not Disturb access so ReAura can silence your phone.");
       startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
      }else{
       RingerManager.sync(this);
       toast("Auto ringer set to "+opts[n]);
      }
      render();
     }).show();
    });
    actionRow(rhythm,"Silent / Vibrate Applies To","all".equals(rs)?"FR05 + All schedules & focus timer":"FR05 & Tuition classes only",()->{
     RingerManager.setScope(this,"all".equals(rs)?"tuition":"all");
     RingerManager.sync(this);render();
    });
    if("silent".equals(rm)&&!RingerManager.hasPolicyAccess(this)){
     button(rhythm,"Grant Do Not Disturb permission",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)),true);
    }
    divider(rhythm);switcher(rhythm,"Show chapter & source during JEE tests",settings.optBoolean("showTestChapterTag",true),on->{JSONObject latest=s.settings();J.set(latest,"showTestChapterTag",on);s.put("settings_profile",latest);});policySwitch(rhythm,"Strict focus · no early finish","strictDefault");policySwitch(rhythm,"Show floating timer","overlay");
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)actionRow(rhythm,"Enable timer notifications","Keep timer controls after hiding the overlay",()->requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},81));
   }else if("stamps".equals(settingsFolder)){
    String sDay=stampDayKey.isEmpty()?J.day(SyncClock.now()):stampDayKey;
    LinearLayout stampWrap=FocusStamps.journalCard(this,s,sDay,nextDay->{stampDayKey=nextDay;render();});
    LinearLayout.LayoutParams swLp=new LinearLayout.LayoutParams(-1,-2);swLp.bottomMargin=dp(14);content.addView(stampWrap,swLp);
    LinearLayout stampCard=card();heading(stampCard,"Milestones");
    button(stampCard,"Open Focus Medals (20 milestones)",this::medals,false);
   }else if("blocking".equals(settingsFolder)){
    LinearLayout awareness=card();heading(awareness,"Blocking, Battery Saver & AI");
    switcher(awareness,"Super Battery Saver",FocusToolsService.superBatterySaver(this),on->{s.prefs.edit().putBoolean("superBatterySaver",on).apply();if(on){ReminderReceiver.schedule(this);FocusToolsService.stop(this);toast("Super Battery Saver on · 0% background drain.");}else{FocusToolsService.ensure(this);toast("Background tracking & sync resumed.");}render();});
    note(awareness,"Stops background services & polling when closed. Running timers stay accurate via cloud + system alarm.");
    policySwitch(awareness,"Activity tracking","tracking");policySwitch(awareness,"AI app classification","aiEnabled");
    actionRow(awareness,"BYOK · Gemini AI key",ActivityMonitor.configured(this)?"Personal key saved (0 billing)":"Tap to add free key (BYOK)",this::aiDialog);
    actionRow(awareness,"Phone permissions",(blockingEnabled()?"Blocking ready":"Blocking needs permission")+" · "+(UsageReader.allowed(this)?"Usage ready":"Usage needs permission"),this::permissionSheet);
   }else if("account".equals(settingsFolder)){
    accountCard();
    LinearLayout backup=card();heading(backup,"Backup & Privacy");
    actionRow(backup,"Export backup","Save goals, history and preferences",()->startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"ReAura-"+J.day(SyncClock.now())+".json"),41));
    actionRow(backup,"Import backup","Restore a previous ReAura export",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE),42));
    note(backup,"Your AI key is encrypted on this phone and excluded from backups.");
   }else if("about".equals(settingsFolder)){
    LinearLayout aboutMe=card();heading(aboutMe,"Updates & About Me");
    if(!updateTag.isEmpty())button(aboutMe,"Install Update "+updateTag,this::showUpdateDialog,true);
    button(aboutMe,"Check for updates",()->{toast("Checking GitHub releases…");checkAppUpdate(true);},updateTag.isEmpty());
    note(aboutMe,"Built by Dhyan Patel");
    actionRow(aboutMe,"Instagram","@dhyan._patel_",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://instagram.com/dhyan._patel_"))));
    actionRow(aboutMe,"GitHub","github.com/Dhyan2404/ReAura",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Dhyan2404/ReAura"))));
   }
   return;
  }

  note(content,"Organize your workspace by folder.");
  String thLabel="bw".equals(AppAppearance.choice(this))?"Black OLED":"dark".equals(AppAppearance.choice(this))?"Dark":"light".equals(AppAppearance.choice(this))?"Light":"System";
  View firstFolder=settingsFolderTile("appearance","Appearance & Motion",thLabel+" · Tactile depth · Intro replay","appearance");
  firstFolder.setTag("coach_theme");
  settingsFolderTile("study","Study Rhythm & Timers","Batch "+TimetableImporter.batchCode(this)+" · Goal "+J.duration(s.settings().optInt("dailyGoal")*60000L),"study");
  settingsFolderTile("stamps","Study Photo Stamps",FocusStamps.totalPhotoCount(this)+" study photos · Camera journal","stamps");
  settingsFolderTile("Blocking","Blocking, Battery & AI",FocusToolsService.superBatterySaver(this)?"Battery Saver ON":"Live tracking"+" · Guardrails & BYOK","blocking");
  settingsFolderTile("cloud","Account, Sync & Backups",cloud.isGoogleSignedIn()?cloud.googleName():(s.prefs.getBoolean("cloud",false)?"Cloud paired":"Local device · QR pair"),"account");
  settingsFolderTile("about","Updates & About Me",updateTag.isEmpty()?"ReAura 5.67.1 · Built by Dhyan Patel":"Update "+updateTag+" ready!","about");
  TextView about=note(content,"ReAura 5.67.1 · Built by Dhyan Patel");about.setTextSize(11);about.setGravity(Gravity.CENTER);
 }
 View settingsFolderTile(String iconKind,String title,String subtitle,String key){
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
  row.setPadding(dp(16),dp(16),dp(16),dp(16));row.setBackground(NativeUI.surface(this,0xffffffff,20));row.setElevation(dp(6));
  LinearLayout.LayoutParams rLp=new LinearLayout.LayoutParams(-1,-2);rLp.bottomMargin=dp(12);content.addView(row,rLp);
  NativeUI.attachPressDepth(row);
  FrameLayout icoBox=new FrameLayout(this);icoBox.setBackground(NativeUI.wellCard(this,14));
  icoBox.addView(new NativeUI.Icon(this,iconKind,INK),new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));
  row.addView(icoBox,new LinearLayout.LayoutParams(dp(44),dp(44)));
  LinearLayout mid=column();LinearLayout.LayoutParams mLp=new LinearLayout.LayoutParams(0,-2,1f);mLp.leftMargin=dp(14);mLp.rightMargin=dp(8);
  TextView tTitle=text(title,16,INK);tTitle.setTypeface(NativeUI.font(this,true));
  TextView tSub=text(subtitle,13,MUTED);tSub.setPadding(0,dp(3),0,0);
  mid.addView(tTitle);mid.addView(tSub);row.addView(mid,mLp);
  TextView chev=text("›",22,MUTED);row.addView(chev);
  row.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);settingsFolder=key;render();});
  return row;
 }
 void promptAddPhotoStamp(String dayKey,boolean useCamera){
  pendingStampDay=(dayKey==null||dayKey.isEmpty())?J.day(SyncClock.now()):dayKey;
  long defaultMin=Math.max(15L,s.studied(true)/60000L>0?Math.min(240L,s.studied(true)/60000L):60L);
  LinearLayout box=column();
  note(box,"Attach your focus duration caption (shown right below your photo stamp):");
  EditText durIn=field(box,"Minutes studied (e.g. 60 or 225)",String.valueOf(defaultMin),true);
  EditText capIn=field(box,"Optional caption (blank uses duration)", "",false);
  LinearLayout quick=pair(box);
  int[] presets={25,60,120,225};
  for(int i=0;i<presets.length;i++){
   final int pm=presets[i];
   chip(half(quick,i==presets.length-1),J.duration(pm*60000L),()->durIn.setText(String.valueOf(pm)));
  }
  showForm(useCamera?"Take Study Photo Stamp":"Add Photo from Gallery",box,()->{
   int mins=60;
   try{mins=Math.max(1,Math.min(1440,Integer.parseInt(durIn.getText().toString().trim())));}catch(Exception ignored){}
   pendingStampDurationMs=mins*60000L;
   pendingStampCaption=capIn.getText().toString().trim();
   launchStampCapture(useCamera);
  });
 }
 void launchStampCapture(boolean useCamera){
  if(useCamera){
   if(checkSelfPermission(android.Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){
    requestPermissions(new String[]{android.Manifest.permission.CAMERA},88);
    return;
   }
   try{
    File dir=new File(getFilesDir(),"stamps");if(!dir.exists())dir.mkdirs();
    File f=new File(dir,"pending_capture.jpg");
    Uri uri=PhotoProvider.uriForFile(this,"pending_capture.jpg");
    Intent cam=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
    cam.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,uri);
    cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
    startActivityForResult(cam,88);
   }catch(Exception e){toast("Camera unavailable: "+e.getMessage());}
  }else{
   Intent pick=new Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
   startActivityForResult(Intent.createChooser(pick,"Choose study photo"),89);
  }
 }
 @Override public void onRequestPermissionsResult(int req,String[] perms,int[] grants){
  super.onRequestPermissionsResult(req,perms,grants);
  if(req==88){
   if(grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED)launchStampCapture(true);
   else toast("Camera permission needed to take study photo stamps.");
  }
 }
 void accountCard(){
 LinearLayout account=card();heading(account,"Your ReAura space");
 if(cloud.isGoogleSignedIn()){
  note(account,"Signed in with Google · "+cloud.googleName()+" ("+cloud.googleEmail()+")");
  syncText=note(account,s.prefs.getString("syncStatus","Syncing with Google account"));
  button(account,"Sign out",()->builder().setTitle("Sign out of Google?").setMessage("Local data stays on this phone, and Google cloud sync pauses.").setNegativeButton("Cancel",null).setPositiveButton("Sign out",(d,n)->{cloud.signOutGoogle();s.prefs.edit().putBoolean("onboardingSeen",false).apply();render();toast("Signed out of Google.");}).show(),false);
 }else{
  note(account,s.prefs.getBoolean("primaryPhone",false)?"Primary phone · approves your devices":"Sign in with Google to sync automatically, or pair with QR.");
  syncText=note(account,s.prefs.getString("syncStatus","Sync is off · saved on this phone"));
  button(account,"Sign in with Google",this::googleLoginDialog,true);
  if(s.prefs.getBoolean("onboardingSeen",false)||s.prefs.getBoolean("cloud",false)){
   button(account,"Sign out / Switch account",()->builder().setTitle("Sign out & switch account?").setMessage("Local study history stays on this phone. Sync pauses until you sign in again.").setNegativeButton("Cancel",null).setPositiveButton("Sign out",(d,n)->{cloud.signOutGoogle();s.prefs.edit().putBoolean("onboardingSeen",false).apply();render();googleLoginDialog();}).show(),false);
  }
 }
 switcher(account,"Keep devices in sync",s.prefs.getBoolean("cloud",false),on->{s.prefs.edit().putBoolean("cloud",on).apply();FocusToolsService.ensure(this);});
 button(account,"Show QR to connect another phone",this::showAndroidQrDialog,false);
 button(account,"Scan companion QR",()->startActivityForResult(new Intent(this,ScanActivity.class),46),!cloud.isGoogleSignedIn());
 actionRow(account,"Connected devices","Rename this phone or remove a companion",this::devices);actionRow(account,"Connection options","Primary phone, database and recovery",this::connectionOptions);
 note(account,"All devices signed into the same Google account sync automatically. Or scan companion QR codes to link devices manually.");
 }
 void openAccessibilityWithGuide(){
  LinearLayout box=column();
  note(box,"To turn on App Blocking, you need to enable ReAura in Android Accessibility Settings.");
  note(box,"If Android shows \"Restricted setting\":\n1. Tap \"Open App Info\" below (Settings → Apps → ReAura).\n2. Tap the ⋮ menu (top-right) → \"Allow restricted settings\".\n3. Return and turn on ReAura in Accessibility.");
  note(box,"Privacy guarantee: We don’t keep your data — your data is in your mobile. ReAura only checks the active app name and Shorts/Reels view IDs on-device; no screen content, messages, or passwords are stored or uploaded.");
  button(box,"Open Accessibility Settings",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),true);
  button(box,"Open App Info (Fix Restricted setting)",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))),false);
  showInfo("Permission Needed for Blocking",box);
 }
 void checkAppUpdate(){checkAppUpdate(false);}
 void checkAppUpdate(boolean manual){
  if(updateInFlight)return;
  if(!manual&&updateChecked)return;
  updateInFlight=true;
  io.execute(()->{
   java.net.HttpURLConnection c=null;
   try{
    c=(java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/Dhyan2404/ReAura/releases/latest").openConnection();
    c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","ReAura-Android");
    if(c.getResponseCode()==200){
     updateChecked=true;
     JSONObject rel=J.obj(NativeStore.read(c.getInputStream()));
     String tag=rel.optString("tag_name","").trim();
     String cur=getPackageManager().getPackageInfo(getPackageName(),0).versionName;
     if(!tag.isEmpty()&&isNewerVersion(tag,cur)){
      String apkUrl=rel.optString("html_url","https://github.com/Dhyan2404/ReAura/releases/latest");
      JSONArray assets=rel.optJSONArray("assets");
      if(assets!=null)for(int i=0;i<assets.length();i++){JSONObject a=assets.optJSONObject(i);if(a!=null&&a.optString("name","").endsWith(".apk")){apkUrl=a.optString("browser_download_url",apkUrl);break;}}
      final String fTag=tag,fUrl=apkUrl,fNotes=rel.optString("body","");
      runOnUiThread(()->{
       if(isFinishing()||isDestroyed())return;
       updateTag=fTag;updateUrl=fUrl;updateNotes=fNotes;
       render();
       if(updateBadge!=null)updateBadge.setText(fTag);
       if(updatePill!=null){
        updatePill.setVisibility(View.VISIBLE);
        if(NativeUI.motion(this)){
         updatePill.setScaleX(0.78f);updatePill.setScaleY(0.78f);
         updatePill.animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();
        }
       }
       if(manual)showUpdateDialog();
      });
     }else if(manual){
      runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())toast("ReAura "+cur+" is up to date.");});
     }
    }else if(manual){
     runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())toast("Could not check updates right now.");});
    }
   }catch(Exception ignored){
    if(manual)runOnUiThread(()->{if(!isFinishing()&&!isDestroyed())toast("Could not check updates right now.");});
   }finally{
    if(c!=null)c.disconnect();
    updateInFlight=false;
   }
  });
 }
 static boolean isNewerVersion(String remote,String local){
  String[] a=remote.replaceAll("^[^0-9]+","").split("\\."),b=String.valueOf(local).replaceAll("^[^0-9]+","").split("\\.");
  int len=Math.max(a.length,b.length);
  for(int i=0;i<len;i++){
   int av=i<a.length?parseIntSafe(a[i]):0,bv=i<b.length?parseIntSafe(b[i]):0;
   if(av!=bv)return av>bv;
  }
  return false;
 }
 static int parseIntSafe(String s){try{return Integer.parseInt(s.replaceAll("[^0-9]",""));}catch(Exception e){return 0;}}
 void showHelloIntro(Runnable after){
  ViewGroup decor=(ViewGroup)getWindow().getDecorView().findViewById(android.R.id.content);
  if(decor==null){if(after!=null)after.run();return;}
  HelloIntroView intro=new HelloIntroView(this,step->{
   String tag="coach_timer";
   if(step==0){page="Today";tag="coach_timer";}
   else if(step==1){page="Blocking";tag="coach_blocking";}
   else if(step==2){page="Planner";planTab="syllabus";tag="coach_syllabus";}
   else if(step==3){page="Activity";activityTab="leaderboard";tag="coach_leaderboard";}
   else if(step==4){page="Settings";settingsFolder="";tag="coach_theme";}
   render();
   View target=content.findViewWithTag(tag);
   if(target!=null&&scroll!=null){
    final View fTarget=target;
    scroll.post(()->scroll.smoothScrollTo(0,Math.max(0,fTarget.getTop()-dp(28))));
   }
   return target;
  },()->{
   page="Today";render();
   if(after!=null)after.run();
  });
  decor.addView(intro,new FrameLayout.LayoutParams(-1,-1));
 }
 void showUpdateDialog(){
  LinearLayout box=column();
  note(box,"A new version of ReAura ("+updateTag+") is available on GitHub.");
  if(!updateNotes.trim().isEmpty())note(box,updateNotes.trim());
  button(box,"Download & Install "+updateTag,()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(updateUrl))),true);
  showInfo("Update Available",box);
 }
 void startupPermissionsDialog(){
  LinearLayout box=column();
  note(box,"Enable these permissions so timers, app blocking, floating overlay, and usage analytics all work smoothly:");
  boolean notifOk=Build.VERSION.SDK_INT<33||checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED;
  button(box,"1. Timer notifications · "+(notifOk?"Ready ✓":"Enable"),()->{if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},45);else startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));},!notifOk);
  boolean usageOk=UsageReader.allowed(this);
  button(box,"2. Usage access · "+(usageOk?"Ready ✓":"Enable"),()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),!usageOk);
  boolean blockOk=blockingEnabled();
  button(box,"3. App blocking (Accessibility) · "+(blockOk?"Ready ✓":"Enable"),this::openAccessibilityWithGuide,!blockOk);
  boolean overOk=Settings.canDrawOverlays(this);
  button(box,"4. Floating timer overlay · "+(overOk?"Ready ✓":"Enable"),()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))),!overOk);
  button(box,"Done · Continue to ReAura",()->{s.prefs.edit().putBoolean("permPromptSeen",true).apply();if(dialog!=null)dialog.dismiss();render();},true);
  showInfo("Enable All Features",box);
 }
 void showAndroidQrDialog(){
  toast("Generating pairing QR…");
  netPool.execute(()->{
   try{
    JSONObject qr=cloud.createQrPair();
    String payload=qr.getString("payload"),code=qr.getString("code");
    com.google.zxing.common.BitMatrix bm=new com.google.zxing.qrcode.QRCodeWriter().encode(payload,com.google.zxing.BarcodeFormat.QR_CODE,520,520);
    int w=bm.getWidth(),h=bm.getHeight();
    Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    for(int x=0;x<w;x++)for(int y=0;y<h;y++)bmp.setPixel(x,y,bm.get(x,y)?0xff000000:0xffffffff);
    runOnUiThread(()->{
     LinearLayout box=column();
     note(box,"Scan this QR on your other phone or browser. It expires in 10 minutes and can link up to eight devices.");
     ImageView iv=new ImageView(this);iv.setImageBitmap(bmp);iv.setAdjustViewBounds(true);iv.setPadding(dp(12),dp(12),dp(12),dp(12));iv.setBackground(NativeUI.bg(0xffffffff,16));
     box.addView(iv,new LinearLayout.LayoutParams(-1,dp(240)));
     note(box,"Code: "+code);
     button(box,"Copy pairing data",()->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("ReAura QR",payload));toast("Pairing data copied.");},false);
     showInfo("Pair Another Device",box);
    });
   }catch(Exception e){runOnUiThread(()->toast("QR error: "+e.getMessage()));}
  });
 }
 void permissionSheet(){LinearLayout permissions=column();note(permissions,"Allow these once so widgets, blocking and tracking work when Dhyan is closed.");button(permissions,"Blocking · Accessibility",()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)),false);button(permissions,"Usage access · "+(UsageReader.allowed(this)?"enabled":"needed"),()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)),false);button(permissions,"Floating timer · "+(Settings.canDrawOverlays(this)?"enabled":"needed"),()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))),false);button(permissions,"Timer notifications",()->{if(Build.VERSION.SDK_INT>=33)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},45);else startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName()));},false);button(permissions,"Battery & background settings",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))),false);showInfo("Phone permissions",permissions);}
 void connectionOptions(){LinearLayout box=column();note(box,"Show a QR on your PC or extension, then scan it with this phone.");
 button(box,s.prefs.getBoolean("primaryPhone",false)?"This is your primary phone":"Make this phone primary",()->network(()->{cloud.selectPrimary();return "This phone now approves your companions.";}),false);
 button(box,"Paste companion QR data",()->textDialog("Companion QR data","",this::reviewEnrollment),false);
 button(box,"Database · "+cloud.database(),()->textDialog("Database ID",cloud.database(),db->{if(!db.matches("[a-z][a-z0-9-]{2,62}|\\(default\\)"))throw new IllegalArgumentException("Invalid database ID.");if(!db.equals(cloud.database()))network(()->{cloud.changeDatabase(db);return "Database changed. Pair to restore that space.";});}),false);
 button(box,"Recover a previous pairing",()->textDialog("Pairing code or QR text","",value->network(()->{cloud.join(value);return "Connected. Your data is syncing.";})),false);showInfo("Connection options",box);}
 @Override public void onBackPressed(){if("Settings".equals(page)&&!settingsFolder.isEmpty()){settingsFolder="";render();}else if(!"Today".equals(page)){page="Today";render();}else super.onBackPressed();}
 interface Result{String run()throws Exception;}
 void network(Result task){toast("Connecting…");io.execute(()->{try{String value=task.run();runOnUiThread(()->{EditText result=new EditText(this);result.setText(value);result.setTextColor(INK);result.setTextIsSelectable(true);builder().setTitle("Device connection").setView(result).setPositiveButton("Done",(d,n)->render()).setNeutralButton("Copy",(d,n)->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Dhyan",value))).show();});}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});}
 void devices(){io.execute(()->{try{JSONArray devices=cloud.devices();runOnUiThread(()->{LinearLayout box=column();for(int i=0;i<devices.length();i++){JSONObject d=devices.optJSONObject(i);String uid=d.optString("uid");boolean current=uid.equals(s.prefs.getString("nativeUid",""));note(box,d.optString("label","Device")+(current?" · this phone":"")+(d.optBoolean("revoked")?" · removed":""));if(current)button(box,"Name this phone",()->textDialog("Device name",d.optString("label","My phone"),name->network(()->{cloud.rename(name);return "Phone name updated.";})),false);if(!current&&!d.optBoolean("revoked"))button(box,"Remove "+d.optString("label","device"),()->builder().setTitle("Remove this device?").setMessage("It will lose access to this shared space. A new invitation can reconnect it.").setNegativeButton("Cancel",null).setPositiveButton("Remove",(a,b)->network(()->{cloud.revoke(uid);return "Device removed.";})).show(),false);}showInfo("Connected devices",box);});}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});}
 void googleLoginDialog(){
  LinearLayout box=column();
  note(box,"Enter your name, preferred subject focus, and sign in with Google to sync your tasks, weekly timetable, focus sessions, and JEE tests.");
  EditText nameField=field(box,"Your Name (required)",s.settings().optString("name",""),false);
  nameField.setHint("e.g. Aarav, Priya…");
  nameField.setHintTextColor(MUTED);
  TextView nameError=text("",12,AppAppearance.light(this)?0xffdc2626:0xfff87171);
  nameError.setPadding(dp(2),dp(4),0,dp(2));
  nameError.setVisibility(View.GONE);
  box.addView(nameError);
  nameField.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence c,int s,int cnt,int a){}
   public void onTextChanged(CharSequence c,int s,int b,int cnt){if(c.toString().trim().length()>0)nameError.setVisibility(View.GONE);}
   public void afterTextChanged(android.text.Editable e){}
  });
  note(box,"Preferred Subject Focus");
  String[] focusOpts={"Balanced PCM","Physics","Chemistry","Maths"};
  Spinner focusSpin=new Spinner(this);
  ArrayAdapter<String> focusAd=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,focusOpts);
  focusSpin.setAdapter(focusAd);
  String curFocus=s.settings().optString("preferredSubject","Balanced PCM");
  for(int i=0;i<focusOpts.length;i++)if(focusOpts[i].equals(curFocus))focusSpin.setSelection(i);
  box.addView(focusSpin);
  button(box,"Sign in with Google",()->{
   String enteredName=nameField.getText().toString().trim();
   if(enteredName.isEmpty()){
    nameError.setText("Please enter your name to continue.");
    nameError.setVisibility(View.VISIBLE);
    nameField.requestFocus();
    if(NativeUI.motion(this))nameField.animate().translationX(dp(6)).setDuration(55).withEndAction(()->nameField.animate().translationX(0).setDuration(120).start()).start();
    return;
   }
   String selFocus=focusOpts[Math.max(0,focusSpin.getSelectedItemPosition())];
   JSONObject st=s.settings();
   J.set(st,"name",enteredName);
   J.set(st,"preferredSubject",selFocus);
   s.put("settings_profile",st);
   String cid=cloud.googleClientId();
   if(cid.isEmpty()){toast("Google Sign-In is not configured yet. Use QR pairing in Settings.");return;}
   if(dialog!=null)dialog.dismiss();
   toast("Opening Google Sign-In in browser…");
   cloud.pendingAuthResult=null;cloud.pendingAuthError=null;
   io.execute(()->{
    try{
     JSONObject res=cloud.googleSignInWithOAuth(this,cid);
     cloud.pendingAuthResult=res;
     runOnUiThread(()->{if(visible)consumePendingGoogleAuth();});
    }catch(Exception e){
     cloud.pendingAuthError=e.getMessage()==null?"Sign-in failed.":e.getMessage();
     runOnUiThread(()->{if(visible)consumePendingGoogleAuth();});
    }
   });
  },true);
  button(box,"Skip for now · Stay on this phone",()->{
   String enteredName=nameField.getText().toString().trim();
   if(enteredName.isEmpty()){
    nameError.setText("Please enter your name to continue.");
    nameError.setVisibility(View.VISIBLE);
    nameField.requestFocus();
    if(NativeUI.motion(this))nameField.animate().translationX(dp(6)).setDuration(55).withEndAction(()->nameField.animate().translationX(0).setDuration(120).start()).start();
    return;
   }
   String selFocus=focusOpts[Math.max(0,focusSpin.getSelectedItemPosition())];
   JSONObject st=s.settings();J.set(st,"name",enteredName);J.set(st,"preferredSubject",selFocus);s.put("settings_profile",st);
   s.prefs.edit().putBoolean("onboardingSeen",true).apply();
   if(dialog!=null)dialog.dismiss();
   render();
  },false);
  showInfo("Welcome to ReAura",box);
  if(dialog!=null&&dialog.getWindow()!=null&&NativeUI.motion(this)){
   View dv=dialog.getWindow().getDecorView();
   dv.setAlpha(0f);dv.setTranslationY(dp(28));dv.setScaleX(0.94f);dv.setScaleY(0.94f);
   dv.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(1.05f)).start();
  }
 }
 void consumePendingGoogleAuth(){
  if(cloud==null)return;
  if(cloud.pendingAuthError!=null){
   String err=cloud.pendingAuthError;cloud.pendingAuthError=null;
   builder().setTitle("Google Sign-In").setMessage(err).setPositiveButton("OK",null).show();
   return;
  }
  JSONObject res=cloud.pendingAuthResult;
  if(res==null)return;
  cloud.pendingAuthResult=null;
  String curName=s.settings().optString("name","").trim();
  if(curName.isEmpty()&&!res.optString("name","").trim().isEmpty()){
   JSONObject st=s.settings();J.set(st,"name",res.optString("name").trim());s.put("settings_profile",st);
  }
  JSONArray cloudDocs=res.optJSONArray("cloudEntries");if(cloudDocs==null)cloudDocs=new JSONArray();
  int localCount=s.countMeaningful(),cloudCount=cloud.countMeaningful(cloudDocs);
  final JSONArray finalDocs=cloudDocs;final String email=res.optString("email","");
  if(localCount>0&&cloudCount>0){
   askGoogleMergeChoice(localCount,cloudCount,finalDocs,email);
  }else{
   String mode=cloudCount>0?"cloud":"merge";
   toast("Syncing Google data…");
   io.execute(()->{try{cloud.finishGoogleSync(mode,finalDocs);runOnUiThread(()->{render();toast("Signed in & synced as "+email);});}catch(Exception ex){runOnUiThread(()->toast(ex.getMessage()));}});
  }
 }
 void askGoogleMergeChoice(int localCount,int cloudCount,JSONArray cloudDocs,String email){
  LinearLayout box=column();
  note(box,"Both this phone ("+localCount+" items) and your Google account ("+cloudCount+" items) have saved data. Choose how to sync:");
  String[] modes={"merge","cloud","local"},titles={"Merge both (Recommended)","Use Google cloud data","Keep this phone's data"};
  for(int i=0;i<3;i++){
   final String m=modes[i];
   button(box,titles[i],()->{
    if(dialog!=null)dialog.dismiss();
    toast("Syncing data…");
    io.execute(()->{try{cloud.finishGoogleSync(m,cloudDocs);runOnUiThread(()->{render();toast("Synced with "+email);});}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});
   },i==0);
  }
  showInfo("Sync existing data",box);
 }
 void aiDialog(){
  LinearLayout box=column();
  note(box,"BYOK (Bring Your Own Key) — calls Gemini directly from this phone with zero Firebase Blaze billing. No screenshots or passwords leave your phone.");
  LinearLayout guide=column();
  guide.setPadding(dp(12),dp(10),dp(12),dp(10));
  guide.setBackground(NativeUI.panel(this,AppAppearance.well(this),14));
  TextView gt=text("How to get a free Gemini API key",12,INK);gt.setTypeface(NativeUI.font(this,true));guide.addView(gt);
  TextView gs=text("1. Open aistudio.google.com/apikey & sign in with Gmail.\n2. Tap Create API key (free tier — no billing card needed).\n3. Copy the AIza… key and paste it below.",12,MUTED);
  gs.setPadding(0,dp(4),0,dp(8));guide.addView(gs);
  button(guide,"Get Free Gemini API Key ↗",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://aistudio.google.com/apikey"))),false);
  box.addView(guide);
  EditText key=field(box,ActivityMonitor.configured(this)?"New API key (blank keeps current key)":"Paste free Gemini API key (AIza…)","",false);
  key.setInputType(129);
  TextView ml=text("Model",12,MUTED);ml.setPadding(0,dp(12),0,dp(7));box.addView(ml);
  Spinner modelSpin=new Spinner(this);
  List<String> labels=new ArrayList<>(Arrays.asList(ActivityMonitor.MODEL_LABELS));
  List<String> ids=new ArrayList<>(Arrays.asList(ActivityMonitor.MODEL_IDS));
  labels.add("Custom model ID…");ids.add("__custom__");
  ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels);
  modelSpin.setAdapter(adapter);
  String curModel=ActivityMonitor.model(this);
  int idx=ids.indexOf(curModel);
  modelSpin.setSelection(idx>=0?idx:ids.size()-1);
  box.addView(modelSpin,new LinearLayout.LayoutParams(-1,dp(52)));
  EditText customModel=field(box,"Custom model ID",idx>=0?"":curModel,false);
  customModel.setVisibility(idx>=0?View.GONE:View.VISIBLE);
  modelSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onItemSelected(AdapterView<?> p,View v,int pos,long id){customModel.setVisibility(pos==ids.size()-1?View.VISIBLE:View.GONE);}
   public void onNothingSelected(AdapterView<?> p){}
  });
  button(box,"Remove saved AI key",()->{String error=ActivityMonitor.saveKey(this,"",ActivityMonitor.DEFAULT_MODEL);if(!error.isEmpty())throw new IllegalStateException(error);toast("AI key removed.");},false);
  showForm("BYOK · Gemini & 4Hydrogen AI",box,()->{
   int pos=modelSpin.getSelectedItemPosition();
   String chosen=pos==ids.size()-1?customModel.getText().toString().trim():ids.get(pos);
   if(chosen.isEmpty()||!chosen.matches("[a-zA-Z0-9._-]{1,100}"))throw new IllegalArgumentException("Choose or enter a valid model name.");
   if(key.getText().length()>0){String error=ActivityMonitor.saveKey(this,key.getText().toString(),chosen);if(!error.isEmpty())throw new IllegalStateException(error);}
   else s.prefs.edit().putString("aiModel",chosen).apply();
   toast("AI settings saved ("+chosen+").");
  });
 }
 void medals(){LinearLayout box=column();note(box,"3D metallic focus coins. Tap any medal to spin in 3D!");long studied=s.studied(false);int[] targets={1,5,10,25,50,100,150,200,250,300,400,500,600,750,900,1000,1250,1500,1750,2000};for(int i=0;i<targets.length;i+=2){LinearLayout row=pair(box);for(int k=i;k<Math.min(i+2,targets.length);k++){int target=targets[k];LinearLayout cell=half(row,k%2==1);cell.setPadding(dp(6),dp(10),dp(6),dp(12));cell.setBackground(NativeUI.surface(this,0x22ffffff,20));NativeUI.Medal m=new NativeUI.Medal(this,target,studied>=target*3600000L);NativeUI.attach3DCoinSpin(m);cell.addView(m,new LinearLayout.LayoutParams(-1,dp(150)));TextView caption=note(cell,target+"h · "+(studied>=target*3600000L?"Earned":J.duration(Math.max(0,target*3600000L-studied))+" left"));caption.setGravity(17);caption.setTextSize(11);}}showInfo("3D Focus Medals",box);}
 void sounds(){String[] names={"Sound off","White noise","Pink noise","Brown noise","Soft rain","Ocean wash"},types={"off","white","pink","brown","rain","ocean"};builder().setTitle("Set the atmosphere").setItems(names,(d,n)->act(()->{if(n==0){ambience.stop();toast("Sound off");}else{ambience.play(this,types[n]);toast(names[n]+" · playing");}})).setNegativeButton("Close",null).show();}

 void pinWidget(){AppWidgetManager m=getSystemService(AppWidgetManager.class);if(m.isRequestPinAppWidgetSupported())m.requestPinAppWidget(new ComponentName(this,GoalWidget.class),null,null);else toast("Long-press your home screen → Widgets → Dhyan.");}
 interface IntSave{void save(int n)throws Exception;}interface TextSave{void save(String value)throws Exception;}
 void durationDialog(String title,int value,boolean zero,IntSave save){
  DurationEditor editor=new DurationEditor(this,title,value,zero);
  AlertDialog sheet=showForm(title,editor,()->{save.save(editor.value());engine.publish();GoalWidget.updateAll(this);});
  sheet.getButton(AlertDialog.BUTTON_POSITIVE).setText("Save duration");
  editor.minutes.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_DONE){sheet.getButton(AlertDialog.BUTTON_POSITIVE).performClick();return true;}return false;});
 }

 void textDialog(String title,String value,TextSave save){textDialog(title,value,1500,save);}
 void textDialog(String title,String value,int max,TextSave save){LinearLayout box=column();EditText e=field(box,title,value,false);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});showForm(title,box,()->{String v=e.getText().toString().trim();if(v.isEmpty()||v.length()>max)throw new IllegalArgumentException("Enter a value up to "+max+" characters.");save.save(v);});}
 void clearErrorWhenEdited(View view,TextView error){
  if(view instanceof EditText)((EditText)view).addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){error.setVisibility(View.GONE);}public void afterTextChanged(Editable e){}});
  else if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)clearErrorWhenEdited(group.getChildAt(i),error);}
 }
 AlertDialog showForm(String title,LinearLayout box,Work save){
  box.setPadding(dp(20),dp(8),dp(20),dp(18));
  TextView error=text("",13,AppAppearance.light(this)?0xffad2445:0xffffa6bc);error.setPadding(0,dp(12),0,0);error.setVisibility(View.GONE);error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);box.addView(error);box.setTag(error);clearErrorWhenEdited(box,error);
  ScrollView sc=new ScrollView(this){@Override protected void onMeasure(int w,int h){int cap=(int)(getResources().getDisplayMetrics().heightPixels*.65f);int mode=View.MeasureSpec.getMode(h);if(mode!=View.MeasureSpec.UNSPECIFIED)cap=Math.min(cap,View.MeasureSpec.getSize(h));super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(cap,View.MeasureSpec.AT_MOST));}};sc.setFillViewport(false);sc.addView(box);
  final AlertDialog sheet=builder().setTitle(title).setView(sc).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();dialog=sheet;
  sheet.show();finishDialogStyle(sheet);sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);sheet.getButton(-1).setOnClickListener(v->{try{error.setVisibility(View.GONE);save.run();sheet.dismiss();}catch(Exception e){error.setText(e.getMessage()==null?"Could not save. Please try again.":e.getMessage());error.setVisibility(View.VISIBLE);sc.post(()->error.requestRectangleOnScreen(new android.graphics.Rect(0,0,error.getWidth(),error.getHeight()),false));}});return sheet;
 }

 void showInfo(String title,LinearLayout box){box.setPadding(dp(20),dp(8),dp(20),dp(18));ScrollView sc=new ScrollView(this);sc.addView(box);dialog=builder().setTitle(title).setView(sc).setPositiveButton("Done",null).show();finishDialogStyle(dialog);}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==90&&result==RESULT_OK&&data!=null&&data.getData()!=null){final Uri uri=data.getData();io.execute(()->{try{AppAppearance.saveCustomBgFromUri(this,uri);runOnUiThread(()->{toast("Custom background applied!");render();});}catch(Exception e){runOnUiThread(()->toast("Could not set background: "+e.getMessage()));}});return;}if(req==88&&result==RESULT_OK){io.execute(()->{try{Uri uri=PhotoProvider.uriForFile(this,"pending_capture.jpg");FocusStamps.savePhotoFromUri(this,uri,pendingStampDay.isEmpty()?J.day(SyncClock.now()):pendingStampDay,pendingStampDurationMs,pendingStampCaption);runOnUiThread(()->{toast("Study photo stamped!");render();});}catch(Exception e){runOnUiThread(()->toast("Could not save photo: "+e.getMessage()));}});return;}if(req==89&&result==RESULT_OK&&data!=null&&data.getData()!=null){final Uri uri=data.getData();io.execute(()->{try{FocusStamps.savePhotoFromUri(this,uri,pendingStampDay.isEmpty()?J.day(SyncClock.now()):pendingStampDay,pendingStampDurationMs,pendingStampCaption);runOnUiThread(()->{toast("Study photo stamped!");render();});}catch(Exception e){runOnUiThread(()->toast("Could not save photo: "+e.getMessage()));}});return;}if(req==46){if(result==RESULT_OK&&data!=null)reviewEnrollment(data.getStringExtra("qr"));return;}if(req==44){if(result==RESULT_OK)enableVpn();else toast("Internet protection needs Android VPN permission.");return;}if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();if(req==47){importPdfFromUri(uri);return;}io.execute(()->{try{if(req==41){try(OutputStream o=getContentResolver().openOutputStream(uri)){o.write(s.backup().getBytes("UTF-8"));}}else if(req==42){s.importBackup(NativeStore.read(getContentResolver().openInputStream(uri)));s.prefs.edit().putBoolean("legacyHistory",false).apply();}runOnUiThread(()->{toast(req==41?"Backup saved.":"Backup imported.");render();});}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});}
}
