package com.dhyan.regain.v4;
import java.util.*;
/** Actual foreground time is charged; reserving a slice never spends it. All clocks are monotonic. */
final class AccessBudget {
 String day="",active="";long last=0,sliceLeft=0,granted=0;final Map<String,Long> used=new HashMap<>();
 boolean day(String value,long now){if(value.equals(day))return false;day=value;used.clear();active="";sliceLeft=granted=0;last=now;return true;}
 long spent(String app){Long n=used.get(app);return n==null?0:n;}
 long remaining(String app,long limit){return Math.max(0,limit-spent(app));}
 void reconcile(String app,long measured){used.put(app,Math.max(spent(app),Math.max(0,measured)));}
 void tick(long now,boolean foreground){long delta=Math.max(0,now-last);last=Math.max(now,last);if(!active.isEmpty()&&foreground){used.put(active,spent(active)+delta);sliceLeft=Math.max(0,sliceLeft-delta);}}
 long grant(String app,long requested,long limit,long now){active="";sliceLeft=granted=0;last=now;long n=Math.min(Math.max(0,requested),remaining(app,limit));if(n>0){active=app;sliceLeft=granted=n;}return n;}
 void leave(long now,boolean foreground){tick(now,foreground);active="";sliceLeft=granted=0;}
 boolean allowed(String app,long limit){return app.equals(active)&&sliceLeft>0&&remaining(app,limit)>0;}
}
