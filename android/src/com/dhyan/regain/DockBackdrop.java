package com.dhyan.regain.v4;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

/** Samples only the visible page strip directly under the floating dock.
 * No window capture, full-screen bitmap, or idle frame loop. */
final class DockBackdrop {
 static final int MAX_WIDTH=640,MAX_HEIGHT=140;
 private final GlassDock dock;
 private final View page;
 private final int[] dockAt=new int[2],pageAt=new int[2];
 private final Runnable capture=this::capture;
 private Bitmap bitmap;
 private Canvas canvas;
 private BitmapShader shader;
 private boolean pending,failed;

 DockBackdrop(GlassDock dock,View page){this.dock=dock;this.page=page;}

 void update(){
  if(pending||failed||Build.VERSION.SDK_INT<33||AppAppearance.reduceTransparency(dock.getContext())||!dock.isAttachedToWindow())return;
  pending=true;dock.postOnAnimationDelayed(capture,24);
 }
 void stop(){dock.removeCallbacks(capture);pending=false;dock.setBackdrop(null);bitmap=null;canvas=null;shader=null;}

 private void capture(){
  pending=false;
  int width=dock.getWidth(),height=dock.getHeight();
  if(!dock.isShown()||width<=0||height<=0||page.getWidth()<=0||page.getHeight()<=0)return;
  dock.getLocationInWindow(dockAt);page.getLocationInWindow(pageAt);
  int left=dockAt[0]-pageAt[0],top=dockAt[1]-pageAt[1];
  if(top>=page.getHeight()||top+height<=0){dock.setBackdrop(null);return;}
  int w=Math.min(MAX_WIDTH,Math.max(1,width/2)),h=Math.min(MAX_HEIGHT,Math.max(1,height/2));
  try{
   if(bitmap==null||bitmap.getWidth()!=w||bitmap.getHeight()!=h){
    bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);canvas=new Canvas(bitmap);
    shader=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
    shader.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
   }
   Matrix transform=new Matrix();transform.setScale(width/(float)w,height/(float)h);shader.setLocalMatrix(transform);
   bitmap.eraseColor(Color.TRANSPARENT);
   int restore=canvas.save();
   try{
    canvas.scale(w/(float)width,h/(float)height);
    canvas.translate(-left,-top);
    canvas.clipRect(0,0,page.getWidth(),page.getHeight());
    page.draw(canvas);
   }finally{canvas.restoreToCount(restore);}
   dock.setBackdrop(shader);
  }catch(RuntimeException error){failed=true;stop();}
 }
}
