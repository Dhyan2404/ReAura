using System;
using System.Runtime.InteropServices;
using System.Windows.Forms;
using Microsoft.Win32;
namespace RegainDhyan {
// The DWM backdrop selection follows WPF UI's WindowBackdrop implementation (MIT).
// https://github.com/lepoco/wpfui/blob/main/src/Wpf.Ui/Controls/Window/WindowBackdrop.cs
// Copyright (C) Leszek Pomianowski and WPF UI Contributors. See WpfUi-LICENSE.txt.
static class NativeWindowFrame {
 [DllImport("dwmapi.dll")]static extern int DwmSetWindowAttribute(IntPtr hwnd,int attr,ref int value,int size);
 public static bool IsLight(string preference){
  if(preference=="dark")return false;if(preference!="system")return true;
  try{using(var key=Registry.CurrentUser.OpenSubKey(@"Software\Microsoft\Windows\CurrentVersion\Themes\Personalize"))return Convert.ToInt32(key?.GetValue("AppsUseLightTheme",1)??1)!=0;}catch{return true;}
 }
 public static void Apply(Form form){
  if(!form.IsHandleCreated||!OperatingSystem.IsWindowsVersionAtLeast(10,0,22000))return;
  try{
   int dark=Glass.Light?0:1,round=2;
   DwmSetWindowAttribute(form.Handle,20,ref dark,4);DwmSetWindowAttribute(form.Handle,33,ref round,4);
   bool contrast=System.Windows.SystemParameters.HighContrast;
   int caption=contrast?-1:Glass.Light?0x00fff5ef:0x0024140a;
   int text=contrast?-1:Glass.Light?0x00392213:0x00fff6f1;
   DwmSetWindowAttribute(form.Handle,35,ref caption,4);DwmSetWindowAttribute(form.Handle,36,ref text,4);
   if(OperatingSystem.IsWindowsVersionAtLeast(10,0,22621)){int material=contrast||Glass.ReduceTransparency?1:2;DwmSetWindowAttribute(form.Handle,38,ref material,4);}
  }catch(DllNotFoundException){}catch(EntryPointNotFoundException){}
 }
}
partial class MainForm {
 bool appearanceEvents;
 protected override void OnHandleCreated(EventArgs e){base.OnHandleCreated(e);NativeWindowFrame.Apply(this);if(!appearanceEvents){SystemEvents.UserPreferenceChanged+=AppearanceChanged;appearanceEvents=true;}}
 void AppearanceChanged(object sender,UserPreferenceChangedEventArgs e){if(IsDisposed||!IsHandleCreated)return;if(S(Get(prefs,"appearance","light"))!="system"&&e.Category!=UserPreferenceCategory.Accessibility)return;try{BeginInvoke((Action)(()=>{if(!IsDisposed&&nativeStore!=null)RenderNative();}));}catch(InvalidOperationException){}}
 protected override void OnFormClosed(FormClosedEventArgs e){if(appearanceEvents){SystemEvents.UserPreferenceChanged-=AppearanceChanged;appearanceEvents=false;}base.OnFormClosed(e);}
}
}
