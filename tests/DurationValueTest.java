package com.dhyan.regain.v4;
public class DurationValueTest {
 static int checks;
 static void valid(String h,String m,boolean zero,int expected){if(DurationValue.parse(h,m,zero)!=expected)throw new AssertionError(h+":"+m);checks++;}
 static void invalid(String h,String m,boolean zero,int field){try{DurationValue.parse(h,m,zero);throw new AssertionError("Accepted "+h+":"+m);}catch(DurationValue.Invalid e){if(e.field!=field||e.getMessage().isEmpty())throw new AssertionError("Incorrect error field");checks++;}}
 public static void main(String[] args){
  valid("2","30",false,150);valid("0","1",false,1);valid("24","0",false,1440);valid("0","0",true,0);valid(" 1 ","05",false,65);valid("૨","૩૦",false,150);
  invalid("0","0",false,1);invalid("24","1",false,1);invalid("25","0",false,0);invalid("2","60",false,1);invalid("","5",false,0);invalid("1","",false,1);invalid("-1","0",false,0);invalid("2.5","0",false,0);invalid("99999999999999","0",false,0);invalid(null,"5",false,0);invalid("0","abc",true,1);
  System.out.println(checks+" duration boundary checks passed");
 }
}
