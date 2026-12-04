$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
Add-Type -TypeDefinition @'
using System;
using System.Text;
using System.Runtime.InteropServices;
public static class RegainForeground {
 [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
 [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr window, StringBuilder text, int count);
 [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr window, out uint process);
 [DllImport("kernel32.dll")] public static extern IntPtr OpenProcess(uint access, bool inherit, uint process);
 [DllImport("kernel32.dll", CharSet=CharSet.Unicode)] public static extern bool QueryFullProcessImageName(IntPtr process, uint flags, StringBuilder path, ref uint length);
 [DllImport("kernel32.dll")] public static extern bool CloseHandle(IntPtr handle);
 [StructLayout(LayoutKind.Sequential)] public struct LastInput {public uint cbSize; public uint dwTime;}
 [DllImport("user32.dll")] public static extern bool GetLastInputInfo(ref LastInput input);
 [StructLayout(LayoutKind.Sequential)] public struct Gamepad {public ushort buttons;public byte leftTrigger,rightTrigger;public short lx,ly,rx,ry;}
 [StructLayout(LayoutKind.Sequential)] public struct Controller {public uint packet;public Gamepad gamepad;}
 [DllImport("xinput1_4.dll")] public static extern uint XInputGetState(uint index,out Controller state);
 static uint[] packets = new uint[4]; static uint lastController = 0;
 public static double IdleSeconds() {
  uint now=unchecked((uint)Environment.TickCount); LastInput input=new LastInput();input.cbSize=(uint)Marshal.SizeOf(input);GetLastInputInfo(ref input);
  for(uint i=0;i<4;i++){try{Controller state;if(XInputGetState(i,out state)==0){if(packets[i]!=state.packet)lastController=now;packets[i]=state.packet;}}catch{}}
  uint mouseKeyboard=unchecked(now-input.dwTime);uint controller=lastController==0?uint.MaxValue:unchecked(now-lastController);return Math.Min(mouseKeyboard,controller)/1000.0;
 }
}
'@
while ($true) {
 try {
  $window=[RegainForeground]::GetForegroundWindow();[uint32]$foregroundProcessId=0
  [void][RegainForeground]::GetWindowThreadProcessId($window,[ref]$foregroundProcessId)
  $title=New-Object System.Text.StringBuilder 1024;[void][RegainForeground]::GetWindowText($window,$title,1024)
  $image=New-Object System.Text.StringBuilder 4096;[uint32]$length=4096
  $handle=[RegainForeground]::OpenProcess(0x1000,$false,$foregroundProcessId)
  $imagePath='';if($handle -ne [IntPtr]::Zero){try{if([RegainForeground]::QueryFullProcessImageName($handle,0,$image,[ref]$length)){$imagePath=$image.ToString()}}finally{[void][RegainForeground]::CloseHandle($handle)}}
  $process=Get-Process -Id $foregroundProcessId -ErrorAction SilentlyContinue
  $app=if($imagePath){[IO.Path]::GetFileName($imagePath)}elseif($process){$process.ProcessName+'.exe'}else{''}
  $label=if($process -and $process.Description){$process.Description}else{$app -replace '\.exe$',''}
  $game=[bool]($imagePath -match '\\(steamapps\\common|Epic Games|EpicGames|GOG Galaxy\\Games|Riot Games|XboxGames)\\')
  $sample=@{app=$app;label=$label;title=$title.ToString();isGame=$game;idleSeconds=[RegainForeground]::IdleSeconds();active=($foregroundProcessId -ne 0)}
  [Console]::WriteLine(($sample | ConvertTo-Json -Compress));[Console]::Out.Flush()
 } catch {[Console]::WriteLine('{"active":false,"app":"","error":"Foreground app is temporarily unavailable"}')}
 Start-Sleep -Milliseconds 2000
}
