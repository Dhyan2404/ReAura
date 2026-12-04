package com.dhyan.regain.v4;
import android.content.*;
public class BootReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){c.getSharedPreferences("regain_native",0).edit().remove("alarmSignature").apply();ReminderReceiver.schedule(c);GoalWidget.updateAll(c);FocusToolsService.ensure(c);} }
