package com.dhyan.regain.v4;
import android.app.*;import android.appwidget.*;import android.content.*;import android.graphics.*;import android.os.Bundle;import android.widget.*;import org.json.*;
/** Responsive goal card using the user's original character assets. */
public class GoalWidget extends AppWidgetProvider {
 public static void updateAll(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);new GoalWidget().onUpdate(c,m,m.getAppWidgetIds(new ComponentName(c,GoalWidget.class)));}
 @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options){onUpdate(c,m,new int[]{id});}
 private static final android.util.LruCache<String,Bitmap> faces=new android.util.LruCache<>(6);
 static synchronized Bitmap face(Context c,String state)throws java.io.IOException {Bitmap cached=faces.get(state);if(cached!=null)return cached;try(java.io.InputStream stream=c.getAssets().open("media/goal-"+state+".webp")){Bitmap result=BitmapFactory.decodeStream(stream);if(result!=null)faces.put(state,result);return result;}}
 private static String duration(int n){return (n/60)+"h "+(n%60)+"m";}
 private static RemoteViews view(Context c,JSONObject j,int w,int h){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.goal_widget);v.setImageViewBitmap(R.id.widget_art,draw(c,j,Math.min(720,Math.max(100,w)*2),Math.min(480,Math.max(80,h)*2)));v.setContentDescription(R.id.widget_art,"Daily study goal: "+duration(GoalProjection.minutes(j,SyncClock.now()))+" of "+duration(Math.max(1,j.optInt("goalMinutes",120)))+". Tap to open ReAura.");v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(c,800,new Intent(c,MainActivity.class).putExtra("page","Today"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));return v;}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){try{JSONObject j=new JSONObject(c.getSharedPreferences("regain_native",0).getString("config","{}"));for(int id:ids){Bundle o=m.getAppWidgetOptions(id);RemoteViews views=null;if(android.os.Build.VERSION.SDK_INT>=31){java.util.ArrayList<android.util.SizeF> sizes=o.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES);if(sizes!=null&&!sizes.isEmpty()){java.util.Map<android.util.SizeF,RemoteViews> layout=new java.util.LinkedHashMap<>();for(android.util.SizeF size:sizes)if(layout.size()<5)layout.put(size,view(c,j,(int)size.getWidth(),(int)size.getHeight()));views=new RemoteViews(layout);}}if(views==null){boolean landscape=c.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;int w=o.getInt(landscape?AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH:AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,280),h=o.getInt(landscape?AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT:AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,160);views=view(c,j,w,h);}m.updateAppWidget(id,views);}}catch(Exception ignored){}}
 static Bitmap draw(Context c,JSONObject j,int width,int height){
  Bitmap image=Bitmap.createBitmap(Math.max(1,width),Math.max(1,height),Bitmap.Config.ARGB_8888);
  Canvas cv=new Canvas(image);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  float scale=Math.min(width/306f,height/168f),w=width/scale,h=height/scale;cv.scale(scale,scale);
  RectF frame=new RectF(0,0,w,h);Path shape=new Path();shape.addRoundRect(frame,25,25,Path.Direction.CW);cv.clipPath(shape);
  String theme=AppAppearance.choice(c);
  boolean light="light".equals(theme)||("system".equals(theme)&&(c.getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)!=android.content.res.Configuration.UI_MODE_NIGHT_YES);
  int ink=light?0xff102a4e:0xfff5f9ff,soft=light?0xff345271:0xffbed5f1,blue=light?0xff075ec8:0xff83c9ff;
  p.setShader(new LinearGradient(0,0,w,h,light?new int[]{0xfff4faff,0xffd0e6ff,0xff91c3fb}:new int[]{0xff294e85,0xff152d53,0xff091728},null,Shader.TileMode.CLAMP));cv.drawRect(frame,p);
  p.setShader(new RadialGradient(w*.82f,h*.22f,Math.max(w,h)*.53f,light?0xccffffff:0x696bb8ff,0x00ffffff,Shader.TileMode.CLAMP));cv.drawRect(frame,p);p.setShader(null);
  float seam=h*.67f;p.setShader(new LinearGradient(0,seam,0,h,light?0x006f9bce:0x0077b4f3,light?0x4d5988c3:0x452a507c,Shader.TileMode.CLAMP));cv.drawRect(0,seam,w,h,p);p.setShader(null);
  p.setStrokeWidth(1.4f);p.setStyle(Paint.Style.STROKE);p.setShader(new LinearGradient(0,0,w,h,new int[]{0xfaffffff,0x337bb7f9,0x99c6e9ff},null,Shader.TileMode.CLAMP));cv.drawRoundRect(1,1,w-1,h-1,24,24,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
  long now=SyncClock.now();int done=GoalProjection.minutes(j,now),goal=Math.max(1,j.optInt("goalMinutes",120));
  String state=done>=goal?"cheering":j.optBoolean("autoPaused")||j.optBoolean("creditPaused")?"pleading":"break".equals(j.optString("timerMode"))&&j.optBoolean("timerPresent")?"sleepy":j.optBoolean("timerPresent")&&!j.optBoolean("timerPaused")?"focusing":done>0?"fresh":"wave";
  float cx=w*.26f,cy=h*.44f,r=Math.min(46,h*.26f);
  p.setColor(light?0x6cffffff:0x7f102844);cv.drawCircle(cx,cy,r+8,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(light?0x334476ad:0x456ea6dd);cv.drawCircle(cx,cy,r,p);
  p.setAlpha(255);p.setShader(new LinearGradient(cx-r,cy+r,cx+r,cy-r,blue,light?0xff2487ef:0xffbcf0ff,Shader.TileMode.CLAMP));cv.drawArc(cx-r,cy-r,cx+r,cy+r,-90,360*Math.min(1,done/(float)goal),false,p);p.setShader(null);p.setStyle(Paint.Style.FILL);
  p.setTextAlign(Paint.Align.CENTER);p.setTypeface(NativeUI.font(c,true));p.setTextSize(22);p.setColor(ink);String value=duration(done);
  while(p.measureText(value)>r*1.7f&&p.getTextSize()>12)p.setTextSize(p.getTextSize()-.5f);
  cv.drawText(value,cx,cy+1,p);p.setTextSize(10);p.setColor(soft);p.setTypeface(NativeUI.font(c,false));cv.drawText("of "+duration(goal),cx,cy+17,p);
  p.setTextAlign(Paint.Align.LEFT);p.setTypeface(NativeUI.font(c,true));p.setTextSize(10);cv.drawText("DAILY GOAL",18,18,p);
  try{Bitmap art=face(c,state);if(art!=null){
    float maxH=Math.min(h-25,174),maxW=Math.min(w*.42f,166),fs=Math.min(maxW/art.getWidth(),maxH/art.getHeight()),fw=art.getWidth()*fs,fh=art.getHeight()*fs;
    float right=w-13,bottom=h-14,x=right-fw/2;
    cv.save();cv.translate(x,bottom-3);cv.scale(Math.max(1,fw*.39f),7);
    p.setShader(new RadialGradient(0,0,1,light?0x75416895:0x98000d20,0x00152c49,Shader.TileMode.CLAMP));cv.drawCircle(0,0,1,p);p.setShader(null);cv.restore();
    p.setColor(Color.WHITE);cv.drawBitmap(art,null,new RectF(right-fw,bottom-fh,right,bottom),p);
  }}catch(Exception ignored){}
  String title=state.equals("cheering")?"Goal complete":state.equals("sleepy")?"On a break":state.equals("focusing")?"In focus":state.equals("pleading")?"Ready to refocus":"Your next good hour";
  p.setTypeface(NativeUI.font(c,true));p.setTextSize(15);while(p.measureText(title)>w*.53f&&p.getTextSize()>10)p.setTextSize(p.getTextSize()-.5f);
  p.setColor(ink);cv.drawText(title,18,h-27,p);p.setTypeface(NativeUI.font(c,false));p.setTextSize(10);p.setColor(soft);cv.drawText(done>=goal?"You reached today’s target":duration(Math.max(0,goal-done))+" to go",18,h-12,p);
  return image;
 }
}
