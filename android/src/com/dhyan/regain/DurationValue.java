package com.dhyan.regain.v4;
/** Input rules shared by the duration editor and its JVM boundary checks. */
final class DurationValue {
 static final class Invalid extends IllegalArgumentException {final int field;Invalid(int field,String message){super(message);this.field=field;}}
 static int parse(String hours,String minutes,boolean allowZero){
  int h=number(hours,0,"Enter hours from 0 to 24."),m=number(minutes,1,"Enter minutes from 0 to 59.");
  if(h>24)throw new Invalid(0,"Hours must be between 0 and 24.");
  if(m>59)throw new Invalid(1,"Minutes must be between 0 and 59.");
  int total=h*60+m;
  if(total>1440)throw new Invalid(1,"For 24 hours, set minutes to 0.");
  if(total==0&&!allowZero)throw new Invalid(1,"Choose at least 1 minute.");
  return total;
 }
 private static int number(String value,int field,String message){
  String text=value==null?"":value.trim();if(text.isEmpty())throw new Invalid(field,message);
  for(int i=0;i<text.length();i++)if(Character.digit(text.charAt(i),10)<0)throw new Invalid(field,message);
  try{return Integer.parseInt(text);}catch(NumberFormatException ex){throw new Invalid(field,message);}
 }
}
