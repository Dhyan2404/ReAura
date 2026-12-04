package com.dhyan.regain.v4;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import org.json.JSONArray;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class NativeUiRuntimeTest {
 private ActivityController<MainActivity> controller;
 private MainActivity app;
 @Before public void setUp()throws Exception{
  for(Class<?> type:new Class[]{NativeStore.class,NativeCloud.class}){Field f=type.getDeclaredField("instance");f.setAccessible(true);f.set(null,null);}
  Field shared=FocusToolsService.class.getDeclaredField("shared");shared.setAccessible(true);shared.set(null,null);
  RuntimeEnvironment.setQualifiers("w360dp-h800dp-mdpi");
  RuntimeEnvironment.getApplication().getSharedPreferences("appearance",0).edit().putString("theme","light").commit();
  controller=Robolectric.buildActivity(MainActivity.class);app=controller.setup().get();
 }
 @After public void clean(){if(controller!=null)controller.pause().stop().destroy();}
 private View root(){return ((ViewGroup)app.findViewById(android.R.id.content)).getChildAt(0);}
 private void layout(View view,int width,int height){view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));view.layout(0,0,width,height);Shadows.shadowOf(Looper.getMainLooper()).idle();view.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));view.layout(0,0,width,height);}
 private void capture(String name,View view,int width,int height)throws Exception{
  Field io=MainActivity.class.getDeclaredField("io");io.setAccessible(true);((java.util.concurrent.ExecutorService)io.get(app)).submit(()->{}).get();layout(view,width,height);Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);view.draw(new Canvas(bitmap));File file=new File(System.getProperty("dhyan.ui.output","build/ui16"),name+".png");file.getParentFile().mkdirs();try(FileOutputStream out=new FileOutputStream(file)){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}bitmap.recycle();
 }
 private TextView findText(View view,String label){if(view instanceof TextView&&label.equals(((TextView)view).getText().toString()))return (TextView)view;if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){TextView found=findText(group.getChildAt(i),label);if(found!=null)return found;}}return null;}
 private void assertTextFits(View view){if(view.getVisibility()!=View.VISIBLE)return;if(view instanceof TextView&&!(view instanceof EditText)){TextView t=(TextView)view;android.text.Layout l=t.getLayout();if(l!=null&&t.getWidth()>0){int available=t.getWidth()-t.getTotalPaddingLeft()-t.getTotalPaddingRight();for(int i=0;i<l.getLineCount();i++)assertTrue("Text wider than view: "+t.getText()+" width="+available+" line="+l.getLineMax(i),l.getLineMax(i)<=available+2);}}if(view instanceof ViewGroup){ViewGroup g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++)assertTextFits(g.getChildAt(i));}}
 @Test public void stillpointTimerDockCompactsAndRestoresWithoutChangingTimer()throws Exception{
  NativeStore store=NativeStore.get(app);
  NativeEngine engine=FocusToolsService.engine(app);engine.start("stopwatch",25,"Focus","Self study");
  String id=store.timer().getString("id");
  app.render();capture("stillpoint-phone-active",root(),390,844);
  Field mini=MainActivity.class.getDeclaredField("miniPlayer");mini.setAccessible(true);
  View player=(View)mini.get(app);assertEquals(View.VISIBLE,player.getVisibility());assertNotNull(findText(player,"Stopwatch"));
  Field navField=MainActivity.class.getDeclaredField("nav");navField.setAccessible(true);
  Field scrollField=MainActivity.class.getDeclaredField("scroll");scrollField.setAccessible(true);
  ScrollView scroll=(ScrollView)scrollField.get(app);scroll.scrollTo(0,180);layout(root(),390,844);
  assertEquals(View.GONE,((View)navField.get(app)).getVisibility());
  assertEquals(id,store.timer().getString("id"));assertTrue(store.timer().getBoolean("running"));
  scroll.scrollTo(0,0);layout(root(),390,844);assertEquals(View.VISIBLE,((View)navField.get(app)).getVisibility());
  app.getSharedPreferences("appearance",0).edit().putBoolean("musicDock",false).commit();app.render();
  assertEquals(View.GONE,((View)mini.get(app)).getVisibility());
 }
 @Test public void stillpointTabletUsesTwoColumnsAndBoundedDock()throws Exception{
  RuntimeEnvironment.setQualifiers("w1024dp-h768dp-land-mdpi");app.render();
  capture("stillpoint-tablet",root(),1024,768);assertTextFits(root());
  View focus=findText(root(),"Focus session"),tasks=findText(root(),"Today’s checklist");assertNotNull(focus);assertNotNull(tasks);
  int[] left=new int[2],right=new int[2];focus.getLocationOnScreen(left);tasks.getLocationOnScreen(right);
  assertTrue(right[0]-left[0]>340);assertTrue(Math.abs(right[1]-left[1])<18);
  Field nav=MainActivity.class.getDeclaredField("nav");nav.setAccessible(true);assertTrue(((View)nav.get(app)).getWidth()<=540);
 }
 @Test public void timerDismissalKeyAndDropZoneAreSessionScoped(){
  assertTrue(TimerBubble.hidden("session-a","session-a"));assertFalse(TimerBubble.hidden("session-b","session-a"));assertFalse(TimerBubble.hidden("",""));
  assertTrue(TimerBubble.hitsTarget(312,701,300,700,40));assertFalse(TimerBubble.hitsTarget(335,735,300,700,40));
 }
 @Test public void hidingOverlayKeepsTheActiveTimerInNotification()throws Exception{
  NativeStore store=NativeStore.get(app);
  FocusToolsService.engine(app).start("stopwatch",25,"Focus","Self study");
  String id=store.timer().getString("id");String before=store.timer().toString();
  org.robolectric.android.controller.ServiceController<FocusToolsService> controller=Robolectric.buildService(FocusToolsService.class).create();
  try{
   FocusToolsService service=controller.get();
   Field bubbleField=FocusToolsService.class.getDeclaredField("bubble");bubbleField.setAccessible(true);
   TimerBubble bubble=(TimerBubble)bubbleField.get(service);
   Field shown=TimerBubble.class.getDeclaredField("shownId");shown.setAccessible(true);shown.set(bubble,id);
   bubble.dismiss();
   assertEquals(before,store.timer().toString());assertTrue(bubble.hidden(store.timer()));
   Notification notification=Shadows.shadowOf(service.getSystemService(NotificationManager.class)).getNotification(701);
   assertNotNull(notification);assertTrue(notification.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER));
   service.onStartCommand(new Intent().setAction("restore_overlay"),0,1);
   assertFalse(bubble.hidden(store.timer()));assertEquals(before,store.timer().toString());
  }finally{controller.destroy();}
 }
 @Test public void allPagesRenderInBothThemes()throws Exception{
  for(String theme:new String[]{"light","dark"}){app.getSharedPreferences("appearance",0).edit().putString("theme",theme).commit();for(String page:new String[]{"Today","Blocking","Planner","Activity","Settings"}){app.onNewIntent(new Intent().putExtra("page",page));capture(theme+"-"+page.toLowerCase(Locale.ROOT),root(),360,800);assertTextFits(root());assertNotNull(findText(root(),"Today"));assertNotNull(findText(root(),"Settings"));}}
 }
 @Test public void populatedHomeMatchesConceptAndStartIsVisible()throws Exception{
  NativeStore store=NativeStore.get(app);long now=SyncClock.now();org.json.JSONObject settings=store.settings();J.set(settings,"dailyGoal",240);store.put("settings_profile",settings);
  store.put("session_example",J.o("type","session","mode","focus","label","Self study","durationMs",8100000L,"startedAt",now-8100000L,"endedAt",now));
  store.put("task_example1",J.o("type","task","title","Revise physics","done",true,"date",J.day(now)));
  store.put("task_example2",J.o("type","task","title","Practice mathematics","done",false,"date",J.day(now)));
  store.put("task_example3",J.o("type","task","title","Review lecture notes","done",false,"date",J.day(now)));
  app.render();capture("concept-native-today",root(),390,844);
  assertNotNull(findText(root(),"2h 15m"));assertNotNull(findText(root(),"56%"));
  TextView start=findText(root(),"Start focusing");assertNotNull(start);Rect visible=new Rect();assertTrue(start.getGlobalVisibleRect(visible));assertEquals("Start action fits without scrolling",start.getHeight(),visible.height());
  Field navField=MainActivity.class.getDeclaredField("nav");navField.setAccessible(true);View nav=(View)navField.get(app);int[] navAt=new int[2];nav.getLocationInWindow(navAt);assertTrue("Start is above navigation",visible.bottom<=navAt[1]);
 }
 @Test public void newSharedUsageAppearsWithoutReopeningPage(){
  app.onNewIntent(new Intent().putExtra("page","Activity"));NativeStore store=NativeStore.get(app);store.put("activity_new",J.o("type","activity","app","example.physics","label","Physics lesson","day",J.day(SyncClock.now()),"durationMs",120000L,"source","browser"));app.updateActivity();assertNotNull(findText(root(),"Physics lesson"));
 }
 @Test public void navigationSurvivesPageAndDataRefreshes()throws Exception{
  layout(root(),360,800);View shell=root();Field f=MainActivity.class.getDeclaredField("nav");f.setAccessible(true);GlassDock dock=(GlassDock)f.get(app);View settings=dock.getChildAt(4);Shadows.shadowOf(Looper.getMainLooper()).idle();app.getWindow().getDecorView().setFocusableInTouchMode(true);settings.setFocusableInTouchMode(true);assertTrue("Focus established before navigation",settings.requestFocus());settings.performClick();layout(root(),360,800);
  assertSame("Keep the native shell mounted",shell,root());assertSame("Keep navigation controls mounted",settings,((GlassDock)f.get(app)).getChildAt(4));assertTrue(settings.isSelected());assertTrue("Keyboard focus survives navigation",settings.hasFocus());
  app.render();layout(root(),360,800);assertSame(dock,f.get(app));assertTrue(settings.isSelected());
  dock.getChildAt(0).performClick();layout(root(),360,800);assertTrue(dock.getChildAt(0).isSelected());assertFalse(settings.isSelected());
  app.getSharedPreferences("appearance",0).edit().putString("theme","dark").commit();app.render();layout(root(),360,800);assertNotSame("Theme rebuilds materials once",shell,root());assertTrue(((GlassDock)f.get(app)).getChildAt(0).isSelected());
 }
 @Test public void navigationFitsLargestTextAtCompactWidth()throws Exception{
  RuntimeEnvironment.setQualifiers("w320dp-h720dp-mdpi");RuntimeEnvironment.setFontScale(2f);app.render();layout(root(),320,720);Field f=MainActivity.class.getDeclaredField("nav");f.setAccessible(true);GlassDock dock=(GlassDock)f.get(app);assertTextFits(dock);for(int i=0;i<5;i++){assertTrue(dock.getChildAt(i).getWidth()>=48);assertTrue(dock.getChildAt(i).getHeight()>=48);}
  RuntimeEnvironment.setFontScale(1f);
 }
 @Test public void rapidNavigationKeepsOnlyCurrentPageScrollRestore()throws Exception{
  layout(root(),360,800);app.onNewIntent(new Intent().putExtra("page","Settings"));app.onNewIntent(new Intent().putExtra("page","Planner"));app.onNewIntent(new Intent().putExtra("page","Today"));layout(root(),360,800);
  assertNotNull(findText(root(),"Your next good hour."));Field f=MainActivity.class.getDeclaredField("nav");f.setAccessible(true);GlassDock dock=(GlassDock)f.get(app);assertTrue(dock.getChildAt(0).isSelected());for(int i=1;i<5;i++)assertFalse(dock.getChildAt(i).isSelected());
 }
 @Test public void glassDockCommitsDragOnlyOnRelease()throws Exception{
  layout(root(),390,844);
  Field f=MainActivity.class.getDeclaredField("nav");f.setAccessible(true);GlassDock dock=(GlassDock)f.get(app);
  View from=dock.getChildAt(0),to=dock.getChildAt(2);float x=(from.getLeft()+from.getRight())*.5f,target=(to.getLeft()+to.getRight())*.5f,y=dock.getHeight()*.5f;
  dragEvent(dock,MotionEvent.ACTION_DOWN,x,y);dragEvent(dock,MotionEvent.ACTION_MOVE,target,y);
  assertTrue(from.isSelected());dragEvent(dock,MotionEvent.ACTION_CANCEL,target,y);assertTrue(from.isSelected());
  dragEvent(dock,MotionEvent.ACTION_DOWN,x,y);dragEvent(dock,MotionEvent.ACTION_MOVE,target,y);assertTrue(from.isSelected());
  dragEvent(dock,MotionEvent.ACTION_UP,target,y);assertTrue(to.isSelected());
 }
 private void dragEvent(View v,int action,float x,float y){
  long now=android.os.SystemClock.uptimeMillis();
  MotionEvent event=MotionEvent.obtain(now,now,action,x,y,0);try{v.dispatchTouchEvent(event);}finally{event.recycle();}
 }
 @Test public void scrollStripIsBoundedAndLastControlCanClearDock()throws Exception{
  layout(root(),390,844);
  Field f=MainActivity.class.getDeclaredField("nav");f.setAccessible(true);GlassDock dock=(GlassDock)f.get(app);
  Field sf=MainActivity.class.getDeclaredField("scroll");sf.setAccessible(true);ScrollView sc=(ScrollView)sf.get(app);
  sc.scrollTo(0,80);dock.refreshBackdrop();Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(180));
  Field source=GlassDock.class.getDeclaredField("backdrop");source.setAccessible(true);Object capture=source.get(dock);
  Field buffer=DockBackdrop.class.getDeclaredField("bitmap");buffer.setAccessible(true);Bitmap bitmap=(Bitmap)buffer.get(capture);
  assertNotNull("Page content is sampled in the native lens",bitmap);
  assertTrue(bitmap.getWidth()<=DockBackdrop.MAX_WIDTH&&bitmap.getHeight()<=DockBackdrop.MAX_HEIGHT);
  assertTrue("The sample contains the app page",bitmap.getPixel(bitmap.getWidth()/2,bitmap.getHeight()/2)!=Color.TRANSPARENT);
  Rect navBounds=new Rect(),scrollBounds=new Rect();dock.getGlobalVisibleRect(navBounds);sc.getGlobalVisibleRect(scrollBounds);
  assertTrue("The page draws behind the dock",scrollBounds.bottom>navBounds.top);
  assertTrue("Bottom padding lets the last controls clear the dock",sc.getPaddingBottom()>=dock.getHeight()+12);
  sc.scrollTo(0,100000);int[] last=new int[2];View content=sc.getChildAt(0);content.getLocationOnScreen(last);
  assertTrue("At the end the page clears the dock",last[1]+content.getHeight()<=navBounds.top);
  app.getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",true).commit();app.render();layout(root(),390,844);
  GlassDock reduced=(GlassDock)f.get(app);reduced.refreshBackdrop();Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100));assertNull(buffer.get(source.get(reduced)));
 }
 @Test public void glassShaderCompilesAndThemesKeepReadableMaterials(){
  Object shader=LiquidSurface.Api33.create();assertNotNull(shader);
  RenderNode node=new RenderNode("Native glass verification");node.setPosition(0,0,320,72);RecordingCanvas hardware=node.beginRecording();
  LiquidSurface.Api33.draw(shader,hardware,new Paint(3),new RectF(0,0,320,72),29,12,650,360,800,0xffe9efed,255,true,1,LiquidSurface.DOCK,null,0,0,16.5f);node.endRecording();assertTrue(node.hasDisplayList());
  Bitmap material=Bitmap.createBitmap(320,72,Bitmap.Config.ARGB_8888);LiquidSurface fallback=new LiquidSurface(app,0xffe9efed,29,LiquidSurface.DOCK);fallback.setBounds(0,0,320,72);fallback.draw(new Canvas(material));int alpha=Color.alpha(material.getPixel(160,36));assertTrue("Software canvas uses a translucent but bounded veil",alpha>=145&&alpha<=185);material.recycle();
  for(String theme:new String[]{"light","dark"}){
   app.getSharedPreferences("appearance",0).edit().putString("theme",theme).putBoolean("reduceTransparency",false).commit();
   assertTrue(NativeUI.glass(app,AppAppearance.surface(app),24,LiquidSurface.DOCK) instanceof LiquidSurface);
   assertTrue(NativeUI.glass(app,AppAppearance.surface(app),24,LiquidSurface.CARD) instanceof LiquidSurface);
   Bitmap tile=Bitmap.createBitmap(250,120,Bitmap.Config.ARGB_8888);
   LiquidSurface tileGlass=(LiquidSurface)NativeUI.glass(app,AppAppearance.surface(app),24,LiquidSurface.CARD);
   tileGlass.setBounds(0,0,250,120);tileGlass.draw(new Canvas(tile));
   int veil=Color.alpha(tile.getPixel(125,60));assertTrue("Tiles transmit the app backdrop",veil>=110&&veil<=175);tile.recycle();
   int ink=AppAppearance.ink(app),surface=AppAppearance.surface(app),muted=AppAppearance.muted(app);
   assertTrue("Primary text contrast",contrast(ink,surface)>=7);assertTrue("Secondary text contrast",contrast(muted,surface)>=4.5);
   app.getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",true).commit();
   assertTrue(NativeUI.glass(app,AppAppearance.surface(app),24,LiquidSurface.CARD) instanceof android.graphics.drawable.GradientDrawable);
  }
  app.getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",false).commit();
 }
 @Test public void glassBlurSliderAppliesAndRespectsSolidMode(){
  app.getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",false).remove("glassBlur").commit();
  app.onNewIntent(new Intent().putExtra("page","Settings"));
  android.widget.SeekBar blur=findBlur(root());assertNotNull(blur);assertEquals(11,blur.getProgress());
  for(int i=0;i<9;i++)blur.onKeyDown(android.view.KeyEvent.KEYCODE_DPAD_RIGHT,new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_DPAD_RIGHT));
  assertEquals(100,AppAppearance.blur(app));
  app.render();assertEquals(20,findBlur(root()).getProgress());
  app.getSharedPreferences("appearance",0).edit().putBoolean("reduceTransparency",true).commit();app.render();
  assertFalse(findBlur(root()).isEnabled());assertEquals(100,AppAppearance.blur(app));
 }
 private android.widget.SeekBar findBlur(View view){
  if(view instanceof android.widget.SeekBar&&"Glass blur".contentEquals(view.getContentDescription()))return (android.widget.SeekBar)view;
  if(view instanceof ViewGroup)for(int i=0;i<((ViewGroup)view).getChildCount();i++){android.widget.SeekBar match=findBlur(((ViewGroup)view).getChildAt(i));if(match!=null)return match;}
  return null;
 }
 private double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 private double luminance(int color){double value=0;int[] channels={Color.red(color),Color.green(color),Color.blue(color)};double[] weights={.2126,.7152,.0722};for(int i=0;i<3;i++){double c=channels[i]/255d;value+=weights[i]*(c<=.04045?c/12.92:Math.pow((c+.055)/1.055,2.4));}return value;}
 @Test public void populatedPlannerAndBudgetFitCompactLargeText()throws Exception{
  NativeStore store=NativeStore.get(app);JSONArray lessons=new JSONArray().put(J.o("start","15:45","end","17:00","tag","Mathematics lecture")).put(J.o("start","17:00","end","17:15","tag","Break","isBreak",true)).put(J.o("start","17:15","end","18:30","tag","Physics lecture"));
  store.put("schedule_example",J.o("type","schedule","kind","tuition","title","Tuition","time","15:45","minutes",150,"days",new JSONArray().put(2).put(5),"blocks",lessons,"timeZone","Asia/Kolkata","enabled",true,"autoCredit",false,"createdAt",SyncClock.now()));
  store.put("block_example",J.o("type","block","packageName","mod.instagen","title","Instagen","enabled",true,"dailyMinutes",30));
  RuntimeEnvironment.setQualifiers("w320dp-h720dp-mdpi");RuntimeEnvironment.setFontScale(1.5f);
  for(String page:new String[]{"Planner","Blocking"}){app.onNewIntent(new Intent().putExtra("page",page));capture("compact-populated-"+page.toLowerCase(Locale.ROOT),root(),320,720);assertTextFits(root());}
 }
 @Test public void layeredWidgetUsesSavedTheme()throws Exception{
  org.json.JSONObject cfg=J.o("goalDay",J.day(SyncClock.now()),"todayMinutes",135,"goalMinutes",240);
  for(String theme:new String[]{"light","dark"}){app.getSharedPreferences("appearance",0).edit().putString("theme",theme).commit();Bitmap image=GoalWidget.draw(app,cfg,640,360);int glass=image.getPixel(320,12);assertTrue("Theme sets the widget brightness", "light".equals(theme)?luminance(glass)>.60:luminance(glass)<.30);assertNotEquals("Glass lighting has depth",glass,image.getPixel(320,335));File out=new File(System.getProperty("dhyan.ui.output","build/ui16"),"widget-"+theme+".png");try(FileOutputStream stream=new FileOutputStream(out)){image.compress(Bitmap.CompressFormat.PNG,100,stream);}image.recycle();}
 }
 @Test public void compactLargeTextKeepsNavigationAndFormsUsable()throws Exception{
  RuntimeEnvironment.setQualifiers("w320dp-h720dp-mdpi");RuntimeEnvironment.setFontScale(1.5f);app.render();capture("compact-large-today",root(),320,720);assertTextFits(root());
  app.durationDialog("Daily study goal",120,false,n->{});AlertDialog sheet=ShadowAlertDialog.getLatestAlertDialog();capture("compact-large-duration",sheet.getWindow().getDecorView(),296,580);assertTrue(sheet.getButton(-1).isShown());assertTextFits(sheet.getWindow().getDecorView());
 }
 @Test public void invalidDurationStaysOpenAndValidDurationSaves(){
  int[] saved={-1};app.durationDialog("Session duration",25,false,n->saved[0]=n);AlertDialog sheet=ShadowAlertDialog.getLatestAlertDialog();DurationEditor editor=find(sheet.getWindow().getDecorView(),DurationEditor.class);assertNotNull(editor);
  editor.hours.setText("24");editor.minutes.setText("1");sheet.getButton(-1).performClick();assertTrue(sheet.isShowing());assertEquals(-1,saved[0]);assertNotNull(editor.minutes.getError());
  editor.minutes.setText("0");sheet.getButton(-1).performClick();assertFalse(sheet.isShowing());assertEquals(1440,saved[0]);
 }
 @Test public void scheduleDaysRoundTripAndAppSearchPreservesSelection()throws Exception{
  WeekdayPicker days=new WeekdayPicker(app,new JSONArray().put(2).put(5));assertEquals("[2,5]",days.value().toString());capture("weekday-picker",days,280,240);assertTextFits(days);
  AppChoiceModel model=new AppChoiceModel(Arrays.asList(new AppChoiceModel.Entry("mod.instagen","Instagen"),new AppChoiceModel.Entry("app.game","Game")),Collections.singleton("app.game"));AppPicker picker=new AppPicker(app,model,true,e->{});capture("app-picker",picker,320,520);EditText search=find(picker,EditText.class);search.setText("instagen");ListView list=find(picker,ListView.class);assertEquals(1,list.getAdapter().getCount());list.performItemClick(list.getAdapter().getView(0,null,list),0,0);assertEquals(2,model.selection().size());search.setText("");assertEquals(2,list.getAdapter().getCount());
 }
 private <T> T find(View view,Class<T> type){if(type.isInstance(view))return type.cast(view);if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){T found=find(group.getChildAt(i),type);if(found!=null)return found;}}return null;}
}
