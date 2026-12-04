package com.dhyan.regain.v4;
/** Scenarios for the daily-budget / foreground-time contract. No Android mocks. */
public class AccessBudgetTest {
 static int n;static void equal(long expected,long actual,String message){n++;if(expected!=actual)throw new AssertionError(message+": "+actual+" != "+expected);}static void yes(boolean value,String message){n++;if(!value)throw new AssertionError(message);}
 public static void main(String[] args){AccessBudget b=new AccessBudget();b.day("2026-10-17",0);long minute=60000,limit=30*minute;
  equal(5*minute,b.grant("instagen",5*minute,limit,0),"choose a five-minute window");equal(limit,b.remaining("instagen",limit),"requesting time does not spend it");
  b.tick(2*minute,true);equal(28*minute,b.remaining("instagen",limit),"two actual minutes spent");b.leave(2*minute,true);equal(28*minute,b.remaining("instagen",limit),"unused three minutes returned");yes(!b.allowed("instagen",limit),"next visit needs a fresh request");
  b.grant("instagen",5*minute,limit,10*minute);b.tick(12*minute,false);equal(28*minute,b.remaining("instagen",limit),"background time is free");b.tick(14*minute,true);equal(26*minute,b.remaining("instagen",limit),"only foreground interval charged");b.tick(13*minute,true);equal(26*minute,b.remaining("instagen",limit),"clock reversal does not add or refund time");
  b.tick(17*minute,true);yes(!b.allowed("instagen",limit),"slice ends after five foreground minutes");equal(23*minute,b.remaining("instagen",limit),"five-minute visit deducted precisely");
  equal(10*minute,b.grant("instagen",10*minute,limit,17*minute),"choose extra ten minutes");b.tick(27*minute,true);equal(13*minute,b.remaining("instagen",limit),"extension uses the same daily budget");
  b.leave(27*minute,true);equal(13*minute,b.grant("instagen",20*minute,limit,27*minute),"request capped at remaining budget");b.tick(40*minute,true);equal(0,b.remaining("instagen",limit),"daily budget exhausted");equal(0,b.grant("instagen",minute,limit,40*minute),"no extra grant past daily cap");yes(!b.allowed("instagen",limit),"exhausted app stays blocked");
  equal(3*minute,b.grant("youtube",3*minute,10*minute,40*minute),"independent app budget");b.tick(40*minute+1234,true);b.leave(40*minute+1234,true);equal(1234,b.spent("youtube"),"partial minutes charged as exact milliseconds");
  b.reconcile("youtube",1000);equal(1234,b.spent("youtube"),"older OS snapshot cannot refund tracked time");b.reconcile("youtube",2*minute);equal(2*minute,b.spent("youtube"),"OS history restores earlier usage");
  b.grant("youtube",minute,10*minute,42*minute);yes(!b.allowed("youtube",minute),"lowering daily allowance blocks immediately");b.day("2026-10-18",43*minute);equal(limit,b.remaining("instagen",limit),"local midnight resets daily allowance");yes(!b.allowed("youtube",10*minute),"midnight cancels old access grant");
  equal(0,b.grant("instagen",minute,0,43*minute),"zero allowance is always blocked");equal(0,b.grant("instagen",-minute,limit,43*minute),"negative requests rejected");System.out.println(n+" access-budget checks passed.");
 }
}
