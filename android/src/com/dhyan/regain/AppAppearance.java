package com.dhyan.regain.v4;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.media.ExifInterface;
import android.net.Uri;
import java.io.*;
import java.util.HashMap;

/** Appearance is local to the Activity; overlays and blocking services keep their own palette. */
final class AppAppearance {
 private static Bitmap cachedBg;
 private static String cachedBgKey="";
 private static final HashMap<String,Bitmap> thumbCache=new HashMap<>();

 static String choice(Context c){return c.getSharedPreferences("appearance",0).getString("theme","bw");}
 static boolean bw(Context c){return c instanceof MainActivity&&"bw".equals(choice(c));}
 static boolean light(Context c){
  if(!(c instanceof MainActivity)||bw(c))return false;
  String value=choice(c);
  return "light".equals(value)||("system".equals(value)&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES);
 }
 static boolean reduceTransparency(Context c){return c.getSharedPreferences("appearance",0).getBoolean("reduceTransparency",false);}
 static int blur(Context c){return Math.max(0,Math.min(100,c.getSharedPreferences("appearance",0).getInt("glassBlur",55)));}
 static void setBlur(Context c,int value){c.getSharedPreferences("appearance",0).edit().putInt("glassBlur",Math.max(0,Math.min(100,value))).apply();}
 static String transitionStyle(Context c){return c.getSharedPreferences("appearance",0).getString("pageTransition","spring");}
 static void setTransitionStyle(Context c,String style){c.getSharedPreferences("appearance",0).edit().putString("pageTransition",style).apply();}
 static boolean is24h(Context c){return "24h".equals(c.getSharedPreferences("appearance",0).getString("timeFormat","12h"));}
 static void setTimeFormat24h(Context c,boolean is24){c.getSharedPreferences("appearance",0).edit().putString("timeFormat",is24?"24h":"12h").apply();}

 static String bgPreset(Context c){
  String p=c.getSharedPreferences("appearance",0).getString("bgPreset","none");
  return (p==null||p.isEmpty())?"none":p;
 }
 static void setBgPreset(Context c,String preset){
  String clean=(preset==null||preset.isEmpty())?"none":preset;
  c.getSharedPreferences("appearance",0).edit().putString("bgPreset",clean).apply();
 }
 static String bgAssetPath(String preset){
  if("titanium".equals(preset))return "media/intro-bg.jpg";
  if("liquid".equals(preset))return "media/bg-liquid.jpg";
  if("cobalt".equals(preset))return "media/bg-cobalt.jpg";
  if("violet".equals(preset))return "media/bg-violet-silk.jpg";
  if("forest".equals(preset))return "media/bg-forest-glass.jpg";
  if("crimson".equals(preset))return "media/bg-crimson.jpg";
  if("goldsand".equals(preset))return "media/bg-gold-sand.jpg";
  if("cyanice".equals(preset))return "media/bg-cyan-ice.jpg";
  if("rosequartz".equals(preset))return "media/bg-rose-quartz.jpg";
  if("amber".equals(preset))return "media/bg-amber-ember.jpg";
  if("nebula".equals(preset))return "media/bg-nebula-indigo.jpg";
  if("silver".equals(preset))return "media/bg-silver-wave.jpg";
  if("mint".equals(preset))return "media/bg-emerald-mint.jpg";
  return null;
 }
 static boolean isPresetBg(String preset){return bgAssetPath(preset)!=null||"custom".equals(preset);}
 static int bgDim(Context c){return Math.max(0,Math.min(85,c.getSharedPreferences("appearance",0).getInt("bgDim",45)));}
 static void setBgDim(Context c,int dim){c.getSharedPreferences("appearance",0).edit().putInt("bgDim",Math.max(0,Math.min(85,dim))).apply();}
 static int bgOpacity(Context c){return Math.max(0,Math.min(100,c.getSharedPreferences("appearance",0).getInt("bgOpacity",100)));}
 static void setBgOpacity(Context c,int opacity){c.getSharedPreferences("appearance",0).edit().putInt("bgOpacity",Math.max(0,Math.min(100,opacity))).apply();}
 static long bgRev(Context c){return c.getSharedPreferences("appearance",0).getLong("bgRev",0L);}
 static boolean hasCustomBg(Context c){return new File(c.getFilesDir(),"bg_custom.jpg").exists();}

 static synchronized void saveCustomBgFromUri(Context c,Uri uri)throws Exception{
  File tmp=new File(c.getFilesDir(),"bg_tmp.jpg");
  try(InputStream is=c.getContentResolver().openInputStream(uri);FileOutputStream os=new FileOutputStream(tmp)){
   if(is==null)throw new IOException("Could not open selected background image.");
   byte[] buf=new byte[16384];int n;while((n=is.read(buf))>0)os.write(buf,0,n);
  }
  BitmapFactory.Options b=new BitmapFactory.Options();b.inJustDecodeBounds=true;BitmapFactory.decodeFile(tmp.getAbsolutePath(),b);
  int maxSide=Math.max(b.outWidth,b.outHeight),sample=1;while(maxSide/(sample*2)>=1440)sample*=2;
  BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;
  Bitmap bmp=BitmapFactory.decodeFile(tmp.getAbsolutePath(),opts);
  if(bmp==null)throw new IOException("Unsupported image file.");
  int rot=0;
  try{
   ExifInterface ex=new ExifInterface(tmp.getAbsolutePath());
   int ori=ex.getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
   if(ori==ExifInterface.ORIENTATION_ROTATE_90)rot=90;else if(ori==ExifInterface.ORIENTATION_ROTATE_180)rot=180;else if(ori==ExifInterface.ORIENTATION_ROTATE_270)rot=270;
  }catch(Exception ignored){}
  tmp.delete();
  float sc=Math.min(1f,1440f/Math.max(bmp.getWidth(),bmp.getHeight()));
  Matrix m=new Matrix();if(sc<0.99f)m.postScale(sc,sc);if(rot!=0)m.postRotate(rot);
  Bitmap clean=(sc<0.99f||rot!=0)?Bitmap.createBitmap(bmp,0,0,bmp.getWidth(),bmp.getHeight(),m,true):bmp;
  if(clean!=bmp)bmp.recycle();
  File out=new File(c.getFilesDir(),"bg_custom.jpg");
  try(FileOutputStream fos=new FileOutputStream(out)){clean.compress(Bitmap.CompressFormat.JPEG,86,fos);}
  clean.recycle();
  cachedBg=null;cachedBgKey="";
  c.getSharedPreferences("appearance",0).edit().putString("bgPreset","custom").putLong("bgRev",System.currentTimeMillis()).apply();
 }

 static synchronized Bitmap bgBitmap(Context c){
  String preset=bgPreset(c);
  if(!isPresetBg(preset))return null;
  String key=preset+"#"+bgRev(c);
  if(key.equals(cachedBgKey)&&cachedBg!=null&&!cachedBg.isRecycled())return cachedBg;
  Bitmap next=null;
  if("custom".equals(preset)){
   try{File f=new File(c.getFilesDir(),"bg_custom.jpg");if(f.exists())next=BitmapFactory.decodeFile(f.getAbsolutePath());}catch(Exception ignored){}
  }else{
   String assetPath=bgAssetPath(preset);
   if(assetPath!=null){
    try(InputStream is=c.getAssets().open(assetPath)){next=BitmapFactory.decodeStream(is);}catch(Exception ignored){}
    if(next==null&&!"media/bg-liquid.jpg".equals(assetPath)){
     try(InputStream is=c.getAssets().open("media/bg-liquid.jpg")){next=BitmapFactory.decodeStream(is);}catch(Exception ignored){}
    }
   }
  }
  cachedBg=next;cachedBgKey=key;
  return next;
 }

 static synchronized Bitmap bgThumbnail(Context c,String preset,int reqW,int reqH){
  if(!isPresetBg(preset))return null;
  String cacheKey=preset+"#"+("custom".equals(preset)?bgRev(c):0L)+"#"+reqW+"x"+reqH;
  Bitmap cached=thumbCache.get(cacheKey);
  if(cached!=null&&!cached.isRecycled())return cached;
  int w=Math.max(1,reqW),h=Math.max(1,reqH);
  BitmapFactory.Options bounds=new BitmapFactory.Options();
  bounds.inJustDecodeBounds=true;
  Bitmap thumb=null;
  if("custom".equals(preset)){
   try{
    File f=new File(c.getFilesDir(),"bg_custom.jpg");
    if(!f.exists())return null;
    BitmapFactory.decodeFile(f.getAbsolutePath(),bounds);
    BitmapFactory.Options opts=new BitmapFactory.Options();
    opts.inSampleSize=calcInSampleSize(bounds,w,h);
    opts.inPreferredConfig=Bitmap.Config.RGB_565;
    thumb=BitmapFactory.decodeFile(f.getAbsolutePath(),opts);
   }catch(Exception ignored){}
  }else{
   String assetPath=bgAssetPath(preset);
   if(assetPath!=null){
    try(InputStream is=c.getAssets().open(assetPath)){BitmapFactory.decodeStream(is,null,bounds);}catch(Exception ignored){}
    if(bounds.outWidth>0&&bounds.outHeight>0){
     BitmapFactory.Options opts=new BitmapFactory.Options();
     opts.inSampleSize=calcInSampleSize(bounds,w,h);
     opts.inPreferredConfig=Bitmap.Config.RGB_565;
     try(InputStream is=c.getAssets().open(assetPath)){thumb=BitmapFactory.decodeStream(is,null,opts);}catch(Exception ignored){}
    }
   }
  }
  if(thumb!=null){
   if(thumbCache.size()>=24)thumbCache.clear();
   thumbCache.put(cacheKey,thumb);
  }
  return thumb;
 }

 private static int calcInSampleSize(BitmapFactory.Options bounds,int reqW,int reqH){
  int sample=1;
  if(bounds.outHeight>reqH||bounds.outWidth>reqW){
   int halfH=bounds.outHeight/2,halfW=bounds.outWidth/2;
   while((halfH/sample)>=reqH&&(halfW/sample)>=reqW)sample*=2;
  }
  return Math.max(1,sample);
 }

 static int ink(Context c){return bw(c)?0xffffffff:light(c)?0xff132239:0xfff1f6ff;}
 static int muted(Context c){return bw(c)?0xffa3a3a3:light(c)?0xff405671:0xffafbed3;}
 static int accent(Context c){return bw(c)?0xffffffff:light(c)?0xff005fcc:0xff74b8ff;}
 static int ground(Context c){return bw(c)?0xff000000:light(c)?0xffeff5fd:0xff0b1320;}
 static int surface(Context c){return bw(c)?0xff0a0a0a:light(c)?0xfff8fbff:0xff172536;}
 static int hero(Context c){return bw(c)?0xff121212:light(c)?0xffe4efff:0xff1a3352;}
 static int selected(Context c){return bw(c)?0xff262626:light(c)?0xffdbeaff:0xff244365;}
 static int well(Context c){return bw(c)?0xff141414:light(c)?0xffe7effa:0xff111e2e;}
 static int line(Context c){return bw(c)?0xff2a2a2a:light(c)?0xffccdbee:0xff354963;}
}
