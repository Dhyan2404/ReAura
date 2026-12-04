package com.dhyan.regain.v4;

import android.content.Context;
import android.graphics.Rect;
import android.widget.ScrollView;

/** Draw behind the dock, but account for its clearance when revealing keyboard focus. */
final class DockScrollView extends ScrollView {
 DockScrollView(Context context){super(context);setClipToPadding(false);}
 @Override protected int computeScrollDeltaToGetChildRectOnScreen(Rect rect){
  int normal=super.computeScrollDeltaToGetChildRectOnScreen(rect);
  if(getChildCount()==0||getPaddingBottom()==0)return normal;
  int top=getScrollY()+getPaddingTop(),bottom=getScrollY()+getHeight()-getPaddingBottom();
  if(rect.top>=top&&rect.bottom>bottom){
   int remaining=Math.max(0,getChildAt(0).getBottom()+getPaddingBottom()-getHeight()-getScrollY());
   int delta=rect.height()>bottom-top?rect.top-top:rect.bottom-bottom;
   return Math.max(normal,Math.min(delta,remaining));
  }
  return normal;
 }
}
