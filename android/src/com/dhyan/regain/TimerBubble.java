package com.dhyan.regain.v4;

import android.content.*;
import android.graphics.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;

/** A local presentation of the session. Hiding the window never writes timer state. */
final class TimerBubble {
 static final String HIDDEN="hiddenFloatingSession";
 private final FocusToolsService service;
 private final WindowManager windows;
 private final NativeStore store;
 private LinearLayout bubble;
 private View target;
 private TextView clock,caption;
 private Button play;
 private WindowManager.LayoutParams position;
 private boolean overTarget;private String shownId="";
 TimerBubble(FocusToolsService service){
  this.service=service;windows=(WindowManager)service.getSystemService(Context.WINDOW_SERVICE);store=NativeStore.get(service);
 }
 private int dp(float value){return NativeUI.dp(service,value);}
 static boolean hidden(String id,String dismissed){return id!=null&&!id.isEmpty()&&id.equals(dismissed);}
 static boolean hitsTarget(float x,float y,float centerX,float centerY,float radius){
  float dx=x-centerX,dy=y-centerY;return dx*dx+dy*dy<=radius*radius;
 }
 boolean hidden(JSONObject timer){return timer!=null&&hidden(timer.optString("id"),store.prefs.getString(HIDDEN,""));}
 void restore(){store.prefs.edit().remove(HIDDEN).apply();}
 void dismiss(){
  JSONObject timer=store.timer();
  if(timer!=null&&hidden(timer.optString("id"),shownId))store.prefs.edit().putString(HIDDEN,shownId).apply();
  remove();service.refreshNotification();
  Toast.makeText(service,"Timer is still available in notifications.",Toast.LENGTH_SHORT).show();
 }
 void update(JSONObject timer){
  if(timer==null){remove();if(store.prefs.contains(HIDDEN))restore();return;}
  if(MainActivity.visible||hidden(timer)||!store.policy().optBoolean("overlay",true)||!android.provider.Settings.canDrawOverlays(service)){remove();return;}
  shownId=timer.optString("id");
  if(bubble==null)create();
  if(bubble==null)return;
  boolean running=timer.optBoolean("running");
  clock.setText(TimerMath.clock(timer,SyncClock.now()));
  caption.setText(!running?"Paused":"stopwatch".equals(timer.optString("clockMode"))?"Stopwatch":"Time remaining");
  play.setText(running?"Ⅱ":"▶");play.setContentDescription(running?"Pause session":"Resume session");
  play.setEnabled(!GoalProjection.protectedTimer(timer,SyncClock.now()));
 }
 private Rect area(){
  if(Build.VERSION.SDK_INT>=30){
   WindowMetrics m=windows.getCurrentWindowMetrics();Rect r=new Rect(m.getBounds());
   Insets i=m.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   r.inset(i.left,i.top,i.right,i.bottom);return r;
  }
  android.util.DisplayMetrics dm=new android.util.DisplayMetrics();windows.getDefaultDisplay().getMetrics(dm);
  return new Rect(0,0,dm.widthPixels,dm.heightPixels);
 }
 private WindowManager.LayoutParams params(int w,int h,int flags){
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    flags|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.TOP|Gravity.LEFT;return lp;
 }
 private Button button(String glyph,int color,int fill){
  Button b=new Button(service);b.setText(glyph);b.setAllCaps(false);b.setTextColor(color);b.setTextSize(18);b.setPadding(0,0,0,0);
  b.setMinimumWidth(0);b.setMinWidth(0);b.setMinimumHeight(0);b.setMinHeight(0);b.setStateListAnimator(null);
  b.setBackground(NativeUI.flatRipple(service,fill,26));return b;
 }
 private void create(){
  Rect screen=area();
  bubble=new LinearLayout(service);bubble.setGravity(Gravity.CENTER_VERTICAL);bubble.setPadding(dp(8),dp(5),dp(8),dp(5));
  bubble.setBackground(NativeUI.materialPanel(service,0xff17263c,28,247));
  play=button("Ⅱ",0xff0c2442,0xff9dccff);bubble.addView(play,new LinearLayout.LayoutParams(dp(48),dp(48)));
  play.setOnClickListener(v->{try{FocusToolsService.engine(service).toggle();service.refreshNotification();}catch(Exception e){Toast.makeText(service,e.getMessage(),Toast.LENGTH_SHORT).show();}});
  LinearLayout handle=new LinearLayout(service);handle.setGravity(Gravity.CENTER_VERTICAL);handle.setOrientation(1);handle.setPadding(dp(12),0,dp(6),0);
  clock=new TextView(service);clock.setTextColor(0xfff4f8ff);clock.setTypeface(NativeUI.font(service,true));clock.setTextSize(22);
  clock.setFontFeatureSettings("tnum");clock.setSingleLine(true);clock.setAutoSizeTextTypeUniformWithConfiguration(12,22,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  handle.addView(clock,new LinearLayout.LayoutParams(-1,dp(30)));
  caption=new TextView(service);caption.setTextColor(0xffc0d0e6);caption.setTextSize(11);caption.setSingleLine(true);handle.addView(caption);
  bubble.addView(handle,new LinearLayout.LayoutParams(0,-1,1));
  Button close=button("×",0xfff1f6ff,0xff2b3e58);close.setContentDescription("Hide floating timer without ending the session");close.setOnClickListener(v->dismiss());
  bubble.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));
  position=params(Math.max(dp(160),Math.min(dp(290),screen.width()-dp(16))),dp(65),0);
  position.x=store.prefs.getInt("ringX",screen.left+dp(12));position.y=store.prefs.getInt("ringY",screen.top+dp(72));clamp(screen);
  handle.setContentDescription("Open focus session. Drag to the bottom to hide the overlay.");
  handle.setOnClickListener(v->service.startActivity(new Intent(service,MainActivity.class).putExtra("page","Today").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP)));
  handle.setOnTouchListener(new View.OnTouchListener(){
   float x,y;int ox,oy;boolean moved;
   public boolean onTouch(View v,MotionEvent e){
    switch(e.getActionMasked()){
     case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();ox=position.x;oy=position.y;moved=false;return true;
     case MotionEvent.ACTION_MOVE:
      float dx=e.getRawX()-x,dy=e.getRawY()-y;
      if(!moved&&Math.hypot(dx,dy)<ViewConfiguration.get(service).getScaledTouchSlop())return true;
      moved=true;Rect screen=area();position.x=ox+Math.round(dx);position.y=oy+Math.round(dy);clamp(screen);
      try{windows.updateViewLayout(bubble,position);}catch(IllegalArgumentException ignored){}
      showTarget(screen);overTarget=isOverTarget(screen,e);
      if(target!=null){target.setScaleX(overTarget?1.16f:1f);target.setScaleY(overTarget?1.16f:1f);}
      bubble.setAlpha(overTarget?.72f:1f);return true;
     case MotionEvent.ACTION_UP:
      boolean drop=moved&&target!=null&&isOverTarget(area(),e);removeTarget();
      if(drop){dismiss();return true;}
      bubble.setAlpha(1);
      if(moved)store.prefs.edit().putInt("ringX",position.x).putInt("ringY",position.y).apply();else v.performClick();
      return true;
     case MotionEvent.ACTION_CANCEL:removeTarget();if(bubble!=null)bubble.setAlpha(1);return true;
     default:return true;
    }
   }
  });
  try{windows.addView(bubble,position);}catch(RuntimeException failure){bubble=null;}
 }
 private boolean isOverTarget(Rect screen,MotionEvent event){
  float cx=screen.exactCenterX(),cy=screen.bottom-dp(52);
  return hitsTarget(event.getRawX(),event.getRawY(),cx,cy,dp(50))
      || hitsTarget(position.x+position.width*.5f,position.y+position.height*.5f,cx,cy,dp(52));
 }
 private void clamp(Rect r){
  position.x=Math.max(r.left,Math.min(r.right-position.width,position.x));
  position.y=Math.max(r.top,Math.min(r.bottom-position.height,position.y));
 }
 private void showTarget(Rect screen){
  if(target!=null)return;
  TextView cross=new TextView(service);cross.setText("×");cross.setGravity(Gravity.CENTER);cross.setTextSize(29);
  cross.setTextColor(0xffffd9e3);cross.setBackground(NativeUI.panel(service,0xff55273a,32));
  cross.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  WindowManager.LayoutParams lp=params(dp(60),dp(60),WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
  lp.x=screen.centerX()-dp(30);lp.y=screen.bottom-dp(82);
  try{windows.addView(cross,lp);target=cross;}catch(RuntimeException ignored){}
 }
 private void removeTarget(){if(target!=null){try{windows.removeView(target);}catch(IllegalArgumentException ignored){}target=null;}overTarget=false;}
 void remove(){
  removeTarget();if(bubble!=null){try{windows.removeView(bubble);}catch(IllegalArgumentException ignored){}bubble=null;}
 }
}
