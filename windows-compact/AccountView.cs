using System;
using System.IO;
using System.Threading.Tasks;
using C=System.Windows.Controls;
namespace RegainDhyan {
partial class MainForm {
 C.TextBlock accountState,accountDetail;
 void UpdateAccountState(){
  if(accountState==null||accountDetail==null)return;
  accountState.Text=cloud.SignedOut?"Signed out on this device":cloud.Space==""?"Ready to pair with your phone":cloud.Paused?"Sync paused":nativeStore.PendingCount>0?"Saving your changes":cloud.Connected?"Your devices are in sync":"Reconnecting to your space";
  accountState.Foreground=cloud.SignedOut||cloud.Paused?Glass.Soft:Glass.Mint;
  accountDetail.Text=cloud.SignedOut?"Your phone and other devices keep their history. Approve a new QR to reconnect.":cloud.Space!=""&&!cloud.Paused&&!cloud.Connected?cloud.Status:"This PC is a companion. Your primary phone approves device access.";
 }
 void GlassAccount(){
  var content=Glass.Stack(Glass.Kicker("DHYAN · THIS COMPUTER"),Glass.Text(Environment.MachineName,24,null,true));
  accountState=Glass.Text("",14,Glass.Mint);accountDetail=Glass.Text("",13,Glass.Soft);
  content.Children.Add(accountState);content.Children.Add(accountDetail);UpdateAccountState();
  if(nativePage!="Devices")content.Children.Add(Glass.Button(cloud.Space==""?"Connect with my phone":"Manage this connection",()=>Go("Devices")));
  if(cloud.Space!=""){
   content.Children.Add(Glass.Button(cloud.Paused?"Resume sync":"Pause sync",()=>{cloud.SetPaused(!cloud.Paused);RenderNative();}));
   content.Children.Add(Glass.Button("Retry sync",()=>{cloud.Retry();RenderNative();}));
   content.Children.Add(Glass.Button("Sign out of this PC",()=>SignOutCompanion()));
  }
  glassPage.Children.Add(Glass.Card(content));
 }
 void SignOutCompanion(){
  string problem=cloud.SignOutProblem();if(problem!=""){GlassDialog.Message(this,"Before you sign out",problem);return;}
  if(!GlassDialog.Confirm(this,"Sign out of this PC?","Your phone and other devices keep their history. This PC clears its current study data, saved connection and AI key, and stops tracking. Existing exported backups remain. Remove this PC from the approved-device list on your phone if needed. You will need a new QR to reconnect.","Sign out"))return;
  try{
   cloud.SignOut();trackingEpoch++;prefs["tracking"]=false;prefs["aiEnabled"]=false;prefs["widget"]=false;
   sampler.Stop();ambientSound.Stop();widget.Hide();current=null;previousAt=0;rows.Clear();timeline.Clear();classifications.Clear();researchCache.Clear();key="";aiError="";
   var keyFile=Path.Combine(store,"gemini.bin");if(File.Exists(keyFile))File.Delete(keyFile);Save();waitingEnrollment=true;nativePage="Devices";glassPositions.Clear();RenderNative();
  }catch(Exception e){GlassDialog.Message(this,"Sign out",e.Message);}
 }
}
}
