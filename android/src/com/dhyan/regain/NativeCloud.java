package com.dhyan.regain.v4;
import android.content.*;import android.net.Uri;import org.json.*;import java.net.*;import java.io.*;import java.security.*;import java.util.*;import java.time.*;
/** Native HTTPS transport. Supports Google Sign-In, anonymous pairing, and Firestore sync. */
final class NativeCloud {
 private static NativeCloud instance;static synchronized NativeCloud get(NativeStore s){if(instance==null)instance=new NativeCloud(s);return instance;}
 final NativeStore s;private String token="",uid="";private long expires=0;private long alignedAt=0,pulledAt=0;private FirestoreLive live;private String watching="";volatile String status="Sync is off";volatile JSONObject pendingAuthResult=null;volatile String pendingAuthError=null;private final JSONObject config;
 boolean isGoogleSignedIn(){return "google".equals(s.prefs.getString("authProvider",""))&&!s.prefs.getString("googleEmail","").isEmpty();}
 String googleEmail(){return s.prefs.getString("googleEmail","");}
 String googleName(){return s.prefs.getString("googleName",googleEmail());}
 String googleClientId(){
  String saved=s.prefs.getString("googleClientId","").trim();
  String defId=config.optString("googleClientId","").trim();
  String sender=config.optString("messagingSenderId","").trim();
  if(!saved.isEmpty()&&(sender.isEmpty()||saved.startsWith(sender+"-")))return saved;
  return defId;
 }
 void setGoogleClientId(String id){s.prefs.edit().putString("googleClientId",id==null?"":id.trim()).apply();}
 synchronized void signOutGoogle(){if(live!=null){live.close();live=null;}token="";uid="";expires=0;alignedAt=0;pulledAt=0;watching="";status="Signed out · saved locally";s.prefs.edit().putBoolean("cloud",false).remove("authProvider").remove("googleEmail").remove("googleName").remove("nativeRefresh").remove("nativeUid").remove("nativeSpace").remove("confirmedOwnerUid").remove("primaryPhone").remove("primaryMode").putString("syncStatus",status).apply();}
 synchronized int countMeaningful(JSONArray docs){int n=0;for(int i=0;i<docs.length();i++){JSONObject d=docs.optJSONObject(i);JSONObject f=d==null?null:plain(d.optJSONObject("fields"));if(f!=null&&!f.optBoolean("deleted")&&Arrays.asList("task","session","schedule","block").contains(f.optString("type")))n++;}return n;}
 synchronized JSONObject googleSignInWithOAuth(android.app.Activity activity,String clientId)throws Exception{
  String cid=clientId==null||clientId.trim().isEmpty()?googleClientId():clientId.trim();
  if(cid.isEmpty())throw new IOException("Google OAuth Client ID is missing.");
  setGoogleClientId(cid);
  byte[] rnd=new byte[16];new SecureRandom().nextBytes(rnd);
  String nonce=android.util.Base64.encodeToString(rnd,android.util.Base64.URL_SAFE|android.util.Base64.NO_WRAP|android.util.Base64.NO_PADDING);
  String idToken="",accessToken="",oauthErr="";
  String state=J.id();
  String redirectUri="http://localhost:51823/callback";
  try(ServerSocket ss=new ServerSocket()){
   ss.setReuseAddress(true);
   ss.bind(new InetSocketAddress(51823),4);
   ss.setSoTimeout(120000);
   String authUrl="https://accounts.google.com/o/oauth2/v2/auth?client_id="+URLEncoder.encode(cid,"UTF-8")
    +"&redirect_uri="+URLEncoder.encode(redirectUri,"UTF-8")
    +"&response_type="+URLEncoder.encode("id_token token","UTF-8")
    +"&scope="+URLEncoder.encode("openid email profile","UTF-8")
    +"&nonce="+URLEncoder.encode(nonce,"UTF-8")
    +"&state="+state+"&prompt=select_account";
   activity.runOnUiThread(()->activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(authUrl))));
   long deadline=System.currentTimeMillis()+120000;
   while(System.currentTimeMillis()<deadline&&idToken.isEmpty()&&accessToken.isEmpty()&&oauthErr.isEmpty()){
    try(Socket sock=ss.accept();BufferedReader br=new BufferedReader(new InputStreamReader(sock.getInputStream()));OutputStream out=sock.getOutputStream()){
     sock.setSoTimeout(5000);
     String line=br.readLine();
     if(line==null)continue;
     String path=line.split(" ").length>1?line.split(" ")[1]:"/";
     if(path.startsWith("/finish?")){
      if(!state.equals(Uri.parse("http://127.0.0.1"+path).getQueryParameter("state"))){
       out.write("HTTP/1.1 400 Bad Request\r\nConnection: close\r\n\r\n".getBytes("UTF-8"));continue;
      }
      int qi=path.indexOf('?');
      if(qi>=0)for(String pair:path.substring(qi+1).split("&")){
       String[] kv=pair.split("=",2);
       if(kv.length<2)continue;
       String v=URLDecoder.decode(kv[1],"UTF-8");
       if("id_token".equals(kv[0]))idToken=v;
       else if("access_token".equals(kv[0]))accessToken=v;
       else if("error".equals(kv[0]))oauthErr=v;
      }
      out.write("HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\nok".getBytes("UTF-8"));
      out.flush();
     }else{
      String html="HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\n\r\n"
       +"<!doctype html><html><body style='font-family:sans-serif;text-align:center;padding:48px;background:#0e1218;color:#eef3ff'>"
       +"<h2 id='t'>Completing sign-in…</h2><p id='s'>Please wait a second.</p>"
       +"<script>(async()=>{"
       +"const p=location.hash?location.hash.slice(1):location.search.slice(1);"
       +"if(!p){document.getElementById('t').textContent='No token received';return;}"
       +"history.replaceState(null,'','/callback');try{const r=await fetch('/finish?'+p);if(!r.ok)throw Error('Invalid sign-in response');document.getElementById('t').textContent='Signed in to ReAura';document.getElementById('s').textContent='Switch back to the ReAura app now.';window.close();}"
       +"catch(e){document.getElementById('t').textContent='Could not reach ReAura';document.getElementById('s').textContent=e.message;}"
       +"})();</script></body></html>";
      out.write(html.getBytes("UTF-8"));
      out.flush();
     }
    }
   }
  }
  if(!oauthErr.isEmpty())throw new IOException("Google sign-in error: "+oauthErr);
  if(!idToken.isEmpty()||!accessToken.isEmpty()){
   return signInWithGoogleIdToken(idToken,accessToken);
  }
  throw new IOException("Google sign-in timed out or was cancelled.");
 }
 synchronized JSONObject signInWithGoogleIdToken(String idToken,String accessToken)throws Exception{
  String postBody=(idToken!=null&&!idToken.isEmpty()?"id_token="+URLEncoder.encode(idToken,"UTF-8"):"access_token="+URLEncoder.encode(accessToken,"UTF-8"))+"&providerId=google.com";
  JSONObject req=J.o("postBody",postBody,"requestUri","http://localhost","returnIdpCredential",true,"returnSecureToken",true);
  JSONObject res=request("https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key="+config.optString("apiKey"),"POST",req,false);
  token=res.getString("idToken");uid=res.getString("localId");
  String refresh=res.getString("refreshToken");
  if(live!=null){live.close();live=null;}
  expires=System.currentTimeMillis()+3500000;
  String email=res.optString("email",""),name=res.optString("displayName",email);
  s.prefs.edit().putString("nativeRefresh",refresh).putString("nativeUid",uid).putString("authProvider","google").putString("googleEmail",email).putString("googleName",name).putBoolean("onboardingSeen",true).apply();
  // Peek all existing entries in this Google UID's space
  JSONArray cloudEntries=new JSONArray();
  try{
   String pg="";int pages=0;
   do{
    JSONObject r=request(base()+"/spaces/"+uid+"/entries?pageSize=300"+(pg.isEmpty()?"":"&pageToken="+URLEncoder.encode(pg,"UTF-8")),"GET",null,true);
    JSONArray docs=J.arr(r,"documents");
    for(int i=0;i<docs.length();i++)cloudEntries.put(docs.optJSONObject(i));
    pg=r.optString("nextPageToken");
   }while(!pg.isEmpty()&&++pages<15);
  }catch(Exception ignored){}
  return J.o("uid",uid,"email",email,"name",name,"cloudEntries",cloudEntries);
 }
 synchronized void finishGoogleSync(String mode,JSONArray cloudDocs)throws Exception{
  auth();
  String target=uid;
  if("cloud".equals(mode)){
   s.replaceAllFromCloud(cloudDocs);
  }else if("merge".equals(mode)){
   for(int i=0;i<cloudDocs.length();i++){JSONObject r=plain(cloudDocs.optJSONObject(i).optJSONObject("fields"));if(r!=null)s.merge(r);}
   s.markAllDirty();
  }else{
   s.markAllDirty();
  }
  pulledAt=0;
  SharedPreferences.Editor ed=s.prefs.edit().putString("nativeSpace",target).putBoolean("cloud",true).putBoolean("legacyHistory",false).remove("liveStatus").remove("confirmedOwnerUid");
  if(!target.equals(space()))ed.remove("primaryPhone").remove("primaryMode");
  ed.apply();
  ensure();sync(true);
 }
 NativeCloud(NativeStore s){
  this.s=s;
  JSONObject c;
  try{c=J.obj(NativeStore.read(s.context.getAssets().open("firebase-defaults.json")));}catch(Exception e){c=new JSONObject();}
  config=c;
  String activePid=config.optString("projectId","").trim();
  String savedPid=s.prefs.getString("firebaseProjectId","");
  if(!activePid.isEmpty()&&!activePid.equals(savedPid)){
   SharedPreferences.Editor ed=s.prefs.edit().putString("firebaseProjectId",activePid);
   if(!savedPid.isEmpty()){
    ed.putBoolean("cloud",false).remove("authProvider").remove("googleClientId").remove("nativeRefresh").remove("nativeUid").remove("nativeSpace").remove("confirmedOwnerUid").remove("primaryPhone").remove("primaryMode").remove("liveStatus").remove("syncStatus");
   }else{
    String savedCid=s.prefs.getString("googleClientId","");
    String sender=config.optString("messagingSenderId","").trim();
    if(!savedCid.isEmpty()&&!sender.isEmpty()&&!savedCid.startsWith(sender+"-")){
     ed.putBoolean("cloud",false).remove("authProvider").remove("googleClientId").remove("nativeRefresh").remove("nativeUid").remove("nativeSpace").remove("confirmedOwnerUid").remove("primaryPhone").remove("primaryMode").remove("liveStatus").remove("syncStatus");
    }
   }
   ed.apply();
  }
 }
 String database(){return s.prefs.getString("databaseId","dhyan");}
 String root(){return "projects/"+config.optString("projectId")+"/databases/"+database()+"/documents";}
 String base(){return "https://firestore.googleapis.com/v1/"+root();}
 JSONObject request(String url,String method,JSONObject body,boolean auth)throws Exception{return raw(url,method,body==null?null:body.toString(),"application/json",auth);}
 JSONObject raw(String url,String method,String body,String content,boolean auth)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(12000);c.setReadTimeout(15000);c.setRequestMethod(method);if(auth)c.setRequestProperty("Authorization","Bearer "+token);if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type",content);try(OutputStream o=c.getOutputStream()){o.write(body.getBytes("UTF-8"));}}try{int code=c.getResponseCode();String text=NativeStore.read(code<400?c.getInputStream():c.getErrorStream());if(code>=400){if(code==401)expires=0;throw new IOException("Cloud HTTP "+code+": "+(J.obj(text).optJSONObject("error")==null?"Request failed":J.obj(text).optJSONObject("error").optString("message","Request failed")));}return text.trim().startsWith("[")?J.o("results",new JSONArray(text)):J.obj(text);}finally{c.disconnect();}}
 synchronized void auth()throws Exception{if(expires>System.currentTimeMillis()+60000)return;String refresh=s.prefs.getString("nativeRefresh","");JSONObject j;if(refresh.isEmpty()){j=request("https://identitytoolkit.googleapis.com/v1/accounts:signUp?key="+config.optString("apiKey"),"POST",J.o("returnSecureToken",true),false);token=j.getString("idToken");uid=j.getString("localId");refresh=j.getString("refreshToken");}else{j=raw("https://securetoken.googleapis.com/v1/token?key="+config.optString("apiKey"),"POST","grant_type=refresh_token&refresh_token="+URLEncoder.encode(refresh,"UTF-8"),"application/x-www-form-urlencoded",false);token=j.getString("id_token");uid=j.getString("user_id");refresh=j.getString("refresh_token");}if(live!=null){live.close();live=null;}expires=System.currentTimeMillis()+3500000;s.prefs.edit().putString("nativeRefresh",refresh).putString("nativeUid",uid).apply();}
 static JSONObject encode(Object value){if(value==null||value==JSONObject.NULL)return J.o("nullValue",null);if(value instanceof JSONObject)return J.o("mapValue",J.o("fields",fields((JSONObject)value)));if(value instanceof JSONArray){JSONArray a=new JSONArray();JSONArray v=(JSONArray)value;for(int i=0;i<v.length();i++)a.put(encode(v.opt(i)));return J.o("arrayValue",J.o("values",a));}if(value instanceof Boolean)return J.o("booleanValue",value);if(value instanceof Number)return value instanceof Double||value instanceof Float?J.o("doubleValue",value):J.o("integerValue",value.toString());return J.o("stringValue",value.toString());}
 static JSONObject fields(JSONObject j){JSONObject f=new JSONObject();Iterator<String> it=j.keys();while(it.hasNext()){String k=it.next();J.set(f,k,encode(j.opt(k)));}return f;}
 static Object decode(JSONObject v){if(v.has("mapValue"))return plain(v.optJSONObject("mapValue").optJSONObject("fields"));if(v.has("arrayValue")){JSONArray a=J.arr(v.optJSONObject("arrayValue"),"values"),b=new JSONArray();for(int i=0;i<a.length();i++)b.put(decode(a.optJSONObject(i)));return b;}if(v.has("integerValue"))return v.optLong("integerValue");if(v.has("doubleValue"))return v.optDouble("doubleValue");if(v.has("booleanValue"))return v.optBoolean("booleanValue");if(v.has("timestampValue"))return v.optString("timestampValue");if(v.has("stringValue"))return v.optString("stringValue");return JSONObject.NULL;}
 static JSONObject plain(JSONObject f){JSONObject j=new JSONObject();if(f==null)return j;Iterator<String> it=f.keys();while(it.hasNext()){String k=it.next();J.set(j,k,decode(f.optJSONObject(k)));}return j;}
 JSONObject doc(String path)throws Exception{try{return request(base()+"/"+path,"GET",null,true);}catch(IOException e){if(e.getMessage().startsWith("Cloud HTTP 404"))return null;throw e;}}
 JSONObject write(String path,JSONObject data,String... stamps){JSONObject w=J.o("update",J.o("name",root()+"/"+path,"fields",fields(data)));if(stamps.length>0){JSONArray t=new JSONArray();for(String stamp:stamps)t.put(J.o("fieldPath",stamp,"setToServerValue","REQUEST_TIME"));J.set(w,"updateTransforms",t);}return w;}
 void commit(JSONArray writes)throws Exception{request(base()+":commit","POST",J.o("writes",writes),true);}
 String space(){return s.prefs.getString("nativeSpace","");}
 synchronized void ensure()throws Exception{
  auth();
  String sp=space(),confirmed=s.prefs.getString("confirmedOwnerUid","");
  if(sp.isEmpty()||(uid.equals(sp)&&!uid.equals(confirmed))){
   String path="spaces/"+uid+"/members/"+uid;
   JSONObject m=doc(path);
   if(m==null){
    String rawModel=android.os.Build.MODEL;
    String label=(rawModel==null||rawModel.trim().isEmpty())?"Android":rawModel.trim();
    if(label.length()>60)label=label.substring(0,60);
    commit(new JSONArray().put(write(path,J.o("uid",uid,"label",label,"invite",""),"addedAt")));
   }else if(plain(m.optJSONObject("fields")).optBoolean("revoked")){
    s.prefs.edit().remove("confirmedOwnerUid").apply();
    throw new IOException("This device was removed. Join with a new pairing code.");
   }
   s.prefs.edit().putString("nativeSpace",uid).putString("confirmedOwnerUid",uid).apply();
  }
 }
 synchronized void selectPrimary()throws Exception{
  ensure();
  JSONObject authority=null;
  try{
   authority=doc("spaces/"+space()+"/authority/primary");
  }catch(IOException e){
   if(e.getMessage()!=null&&e.getMessage().contains("403")){
    s.prefs.edit().putBoolean("primaryPhone",false).remove("primaryMode").apply();
    throw new IOException("Primary authority check denied (HTTP 403). Confirm this device is an active member and Firestore rules are published to '"+database()+"'.",e);
   }
   throw e;
  }
  if(authority!=null&&!uid.equals(plain(authority.optJSONObject("fields")).optString("uid"))){
   s.prefs.edit().putBoolean("primaryPhone",false).remove("primaryMode").apply();
   throw new IOException("Another phone is primary. It must approve new devices.");
  }
  try{
   commit(new JSONArray().put(write("spaces/"+space()+"/authority/primary",J.o("uid",uid,"deviceId",s.device),"selectedAt")));
  }catch(IOException e){
   if(e.getMessage()!=null&&e.getMessage().contains("403")){
    s.prefs.edit().putBoolean("primaryPhone",false).remove("primaryMode").apply();
    throw new IOException("Primary device authority denied (HTTP 403). Another device may already be primary, or publish the current Firestore rules to '"+database()+"'.",e);
   }
   throw e;
  }
  s.prefs.edit().putBoolean("primaryPhone",true).putBoolean("cloud",true).remove("primaryMode").apply();
 }
 synchronized String approve(String text)throws Exception{ensure();JSONObject payload=J.obj(text);if(!"regain-dhyan".equals(payload.optString("app"))||!config.optString("projectId").equals(payload.optString("project"))||!database().equals(payload.optString("database")))throw new IOException("Use a companion QR for this database.");String code=payload.optString("code");if(code.matches("Q[A-F0-9]{32}")&&payload.optBoolean("compat"))return approveCompatible(code);if(!code.matches("R[A-F0-9]{32}"))throw new IOException("Show the new enrollment QR on Windows or the extension.");if(!s.prefs.getBoolean("primaryPhone",false))selectPrimary();String path="deviceRequests/"+code;JSONObject snap=doc(path);if(snap==null)throw new IOException("QR not found.");JSONObject request=plain(snap.optJSONObject("fields"));if(!"pending".equals(request.optString("state"))||Instant.parse(request.optString("expiresAt")).toEpochMilli()<=SyncClock.now())throw new IOException("QR expired or already approved.");JSONObject update=write(path,J.o("state","approved","spaceId",space(),"approvedBy",uid),"approvedAt");J.set(update,"updateMask",J.o("fieldPaths",new JSONArray().put("state").put("spaceId").put("approvedBy")));J.set(update,"currentDocument",J.o("updateTime",snap.optString("updateTime")));commit(new JSONArray().put(update).put(write("spaces/"+space()+"/members/"+request.optString("uid"),J.o("uid",request.optString("uid"),"label",request.optString("label"),"invite",code),"addedAt")));return request.optString("label","Device")+" connected to your phone's data.";}
 synchronized String approveCompatible(String code)throws Exception{ensure();if(!s.prefs.getBoolean("primaryPhone",false)){try{selectPrimary();}catch(IOException e){if(e.getMessage()==null||!e.getMessage().contains("403"))throw e;String prior=s.settings().optString("primaryUid");if(!prior.isEmpty()&&!prior.equals(uid))throw new IOException("Use the existing primary phone to connect devices.");}}String path="pairingSessions/"+code;JSONObject snap=doc(path);if(snap==null)throw new IOException("QR not found.");JSONObject invitation=plain(snap.optJSONObject("fields"));if(invitation.optBoolean("closed")||Instant.parse(invitation.optString("expiresAt")).toEpochMilli()<=SyncClock.now())throw new IOException("QR expired.");String target=invitation.optString("spaceId"),memberPath="spaces/"+target+"/members/"+uid;JSONObject member=doc(memberPath);if(member==null||plain(member.optJSONObject("fields")).optBoolean("revoked")){JSONObject increment=J.o("transform",J.o("document",root()+"/"+path,"fieldTransforms",new JSONArray().put(J.o("fieldPath","count","increment",J.o("integerValue","1")))));J.set(increment,"currentDocument",J.o("updateTime",snap.optString("updateTime")));commit(new JSONArray().put(increment).put(write(path+"/claims/"+uid,J.o("uid",uid,"spaceId",target),"joinedAt")).put(write(memberPath,J.o("uid",uid,"label",android.os.Build.MODEL,"invite",code),"addedAt")));}String invite=createPair().replace("-","");String id="control_enroll_"+code;commit(new JSONArray().put(write("spaces/"+target+"/entries/"+id,J.o("type","control","id",id,"timer",null,"invite",invite,"primaryUid",uid,"updatedAt",SyncClock.now(),"rev",s.device+"-"+J.id()))));return "Companion approved. Your phone's history stays in its current space.";}
 String liveEndpoint(){return "https://firestore.googleapis.com";}
 void startLive(){String key=database()+"/"+space();if(live!=null&&key.equals(watching))return;if(live!=null)live.close();watching=key;live=new FirestoreLive(liveEndpoint(),"projects/"+config.optString("projectId")+"/databases/"+database(),root()+"/spaces/"+space(),token,new FirestoreLive.Sink(){public void record(JSONObject r){if(key.equals(database()+"/"+space()))s.merge(r);}public void status(String state){NativeCloud.this.status=state;s.prefs.edit().putString("liveStatus",state).putString("syncStatus",state).apply();}});}
 synchronized void align()throws Exception{long before=System.currentTimeMillis();JSONArray response=request(base()+":batchGet","POST",J.o("documents",new JSONArray().put(root()+"/spaces/"+space()+"/entries/control_timer")),true).getJSONArray("results");long after=System.currentTimeMillis();SyncClock.align(Instant.parse(response.getJSONObject(0).getString("readTime")).toEpochMilli(),before,after);alignedAt=after;}
 synchronized void rename(String label)throws Exception{String name=label.trim();if(name.length()<1||name.length()>60)throw new IllegalArgumentException("Use a name between 1 and 60 characters.");ensure();JSONObject w=write("spaces/"+space()+"/members/"+uid,J.o("label",name),"lastSeenAt");J.set(w,"updateMask",J.o("fieldPaths",new JSONArray().put("label")));commit(new JSONArray().put(w));}
 synchronized void sync(){sync(false);}
 synchronized void sync(boolean forcePull){if(!s.prefs.getBoolean("cloud",false)){status="Sync is off · saved on this phone";if(live!=null){live.close();live=null;}return;}try{ensure();if(s.prefs.getString("liveStatus","").contains("access denied"))throw new IOException("Cloud HTTP 403: Device access removed. Pair again from the primary phone.");if(System.currentTimeMillis()-alignedAt>60000)align();startLive();String path="spaces/"+space()+"/entries";String page="";int pages=0;if(forcePull||(System.currentTimeMillis()-pulledAt>60000&&(live==null||!live.connected))){do{JSONObject r=request(base()+"/"+path+"?pageSize=300"+(page.isEmpty()?"":"&pageToken="+URLEncoder.encode(page,"UTF-8")),"GET",null,true);JSONArray docs=J.arr(r,"documents");for(int i=0;i<docs.length();i++)s.merge(plain(docs.optJSONObject(i).optJSONObject("fields")));page=r.optString("nextPageToken");}while(!page.isEmpty()&&++pages<40);pulledAt=System.currentTimeMillis();}
 JSONArray pending=s.pending();for(int i=0;i<pending.length();i++){JSONObject local=pending.optJSONObject(i),remote=doc(path+"/"+local.optString("id"));JSONObject value=remote==null?null:plain(remote.optJSONObject("fields"));if(value!=null&&local.has("transitionFrom")){JSONObject rt=value.optJSONObject("timer"),lt=local.optJSONObject("timer");if(rt!=null&&!rt.optString("id").equals(local.optString("transitionFrom"))&&(lt==null||!rt.optString("id").equals(lt.optString("id")))){s.merge(value);s.ack(local);continue;}}JSONObject reconciled=TimerMath.pausedWinner(local,value);if(reconciled==null)reconciled=TimerMath.sessionWinner(local,value);if(reconciled!=null){J.set(reconciled,"updatedAt",Math.max(local.optLong("updatedAt"),value.optLong("updatedAt"))+1);J.set(reconciled,"rev",s.device+"-merged-"+J.id());s.merge(reconciled);local=reconciled;}if(value!=null&&!J.newer(local,value)){s.merge(value);s.ack(local);continue;}JSONObject w=write(path+"/"+local.optString("id"),local);J.set(w,"currentDocument",remote==null?J.o("exists",false):J.o("updateTime",remote.optString("updateTime")));commit(new JSONArray().put(w));s.ack(local);}status=(live!=null&&live.connected?"Live sync · ":"Sync reconnecting · ")+new java.text.SimpleDateFormat("HH:mm:ss",Locale.US).format(new Date());s.prefs.edit().putLong("lastSync",System.currentTimeMillis()).apply();}catch(Exception e){status=e.getMessage()==null?"Sync unavailable; changes saved on this phone":e.getMessage();}s.prefs.edit().putString("syncStatus",status).apply();}
 synchronized JSONObject createQrPair()throws Exception{
  ensure();
  String code="Q"+J.id().replace("-","").toUpperCase(Locale.US);
  JSONObject w=write("pairingSessions/"+code,J.o("spaceId",space(),"issuer",uid,"closed",false,"count",0,"maxDevices",8),"createdAt");
  J.set(w.optJSONObject("update").optJSONObject("fields"),"expiresAt",J.o("timestampValue",Instant.ofEpochMilli(SyncClock.now()+600000).toString()));
  commit(new JSONArray().put(w));
  s.prefs.edit().putBoolean("cloud",true).apply();
  JSONObject payload=J.o("app","regain-dhyan","v",2,"project",config.optString("projectId"),"database",database(),"code",code,"kind","space-invite");
  return J.o("code",code,"payload",payload.toString());
 }
 String defaultRoot(){return "projects/"+config.optString("projectId")+"/databases/dhyan/documents";}
 String defaultBase(){return "https://firestore.googleapis.com/v1/"+defaultRoot();}
 synchronized boolean isGlobalLeaderboardCompanion(){String sp=space();if(sp.isEmpty())return false;String curUid=(uid!=null&&!uid.isEmpty())?uid:s.prefs.getString("nativeUid","");return !curUid.isEmpty()&&!sp.equals(curUid);}
 synchronized void publishGlobalLeaderboard(String name,long totalMinutes,long weekMinutes,int streak,int focusScore)throws Exception{publishGlobalLeaderboard(name,totalMinutes,weekMinutes,streak,focusScore,0);}
 synchronized void publishGlobalLeaderboard(String name,long totalMinutes,long weekMinutes,int streak,int focusScore,long distractMinutes)throws Exception{
  auth();
  if(isGlobalLeaderboardCompanion())return;
  String clean=(name==null||name.trim().isEmpty())?"Student":name.trim();
  if(clean.length()>60)clean=clean.substring(0,60);
  long tot=Math.max(0L,Math.min(2000000L,totalMinutes));
  long wk=Math.max(0L,Math.min(20000L,weekMinutes));
  long dist=Math.max(0L,Math.min(2000000L,distractMinutes));
  int stk=Math.max(0,Math.min(5000,streak));
  int fs=Math.max(0,Math.min(100,focusScore));
  JSONObject data=J.o("uid",uid,"name",clean,"totalMinutes",tot,"weekMinutes",wk,"distractMinutes",dist,"streak",stk,"focusScore",fs,"updatedAt",SyncClock.now());
  JSONObject write=J.o("update",J.o("name",defaultRoot()+"/globalLeaderboard/"+uid,"fields",fields(data)));
  request(defaultBase()+":commit","POST",J.o("writes",new JSONArray().put(write)),true);
 }
 synchronized JSONArray fetchGlobalLeaderboard()throws Exception{
  auth();
  String ownerUid=isGlobalLeaderboardCompanion()?space():uid;
  Map<String,JSONObject> byUid=new LinkedHashMap<>();
  // Fetch the two indexed standings independently so a distraction leader
  // outside the top focus scores still appears in the spotlight.
  for(String field:new String[]{"totalMinutes","distractMinutes"}){
   JSONObject query=J.o("from",new JSONArray().put(J.o("collectionId","globalLeaderboard")),
    "orderBy",new JSONArray().put(J.o("field",J.o("fieldPath",field),"direction","DESCENDING")),
    "limit",field.equals("totalMinutes")?100:1);
   JSONArray results=J.arr(request(defaultBase()+":runQuery","POST",J.o("structuredQuery",query),true),"results");
   for(int i=0;i<results.length();i++){
    JSONObject result=results.optJSONObject(i);
    JSONObject doc=result==null?null:result.optJSONObject("document");
    if(doc==null)continue;
    JSONObject row=plain(doc.optJSONObject("fields"));
    if(!row.optString("name").trim().isEmpty())byUid.put(row.optString("uid"),row);
   }
  }
  if(isGlobalLeaderboardCompanion()&&ownerUid!=null&&!ownerUid.isEmpty()&&!byUid.containsKey(ownerUid)){
   try{
    JSONObject ownerDoc=request(defaultBase()+"/globalLeaderboard/"+URLEncoder.encode(ownerUid,"UTF-8"),"GET",null,true);
    JSONObject row=plain(ownerDoc.optJSONObject("fields"));
    if(!row.optString("name","").trim().isEmpty()){
     if(row.optString("uid","").isEmpty())J.set(row,"uid",ownerUid);
     byUid.put(ownerUid,row);
    }
   }catch(IOException ignored){
    if(ignored.getMessage()!=null&&!ignored.getMessage().startsWith("Cloud HTTP 404"))throw ignored;
   }
  }
  List<JSONObject> list=new ArrayList<>();
  for(JSONObject p:byUid.values()){
   JSONObject row=new JSONObject(p.toString());
   String rowUid=row.optString("uid","");
   J.set(row,"isSelf",ownerUid!=null&&!ownerUid.isEmpty()&&ownerUid.equals(rowUid));
   list.add(row);
  }
  list.sort((a,b)->{int c=Long.compare(b.optLong("totalMinutes"),a.optLong("totalMinutes"));if(c!=0)return c;c=Integer.compare(b.optInt("focusScore"),a.optInt("focusScore"));if(c!=0)return c;c=Integer.compare(b.optInt("streak"),a.optInt("streak"));return c!=0?c:a.optString("uid").compareTo(b.optString("uid"));});
  JSONArray out=new JSONArray();for(int i=0;i<Math.min(200,list.size());i++)out.put(list.get(i));
  return out;
 }
 synchronized String createPair()throws Exception{ensure();s.prefs.edit().putBoolean("cloud",true).apply();String code=J.id().replace("-","").toUpperCase(Locale.US);JSONObject w=write("pairings/"+code,J.o("spaceId",space(),"issuer",uid,"usedBy",null),"createdAt");J.set(w.optJSONObject("update").optJSONObject("fields"),"expiresAt",J.o("timestampValue",Instant.ofEpochMilli(System.currentTimeMillis()+600000).toString()));commit(new JSONArray().put(w));return code.replaceAll("(.{4})(?!$)","$1-");}
 synchronized void changeDatabase(String db){if(!db.equals(database())){s.changeSpace();s.prefs.edit().putString("databaseId",db).remove("nativeSpace").remove("confirmedOwnerUid").remove("primaryPhone").remove("primaryMode").apply();}}
 synchronized void join(String input)throws Exception{String oldDb=database();try{joinInternal(input);}catch(Exception e){s.prefs.edit().putString("databaseId",oldDb).apply();throw e;}}
 private void joinInternal(String input)throws Exception{String priorDb=database();String code=input.trim();if(code.startsWith("{")){JSONObject j=J.obj(code);if(!"regain-dhyan".equals(j.optString("app"))||!config.optString("projectId").equals(j.optString("project")))throw new IOException("QR is for a different app or project.");String db=j.optString("database",database());if(!db.matches("[a-z][a-z0-9-]{2,62}|\\(default\\)"))throw new IOException("Invalid database.");s.prefs.edit().putString("databaseId",db).apply();code=j.optString("code");}code=code.replaceAll("[\\s-]","").toUpperCase(Locale.US);if(!code.matches("Q?[A-F0-9]{32}"))throw new IOException("Paste the complete pairing code or QR text.");auth();boolean qr=code.startsWith("Q");String path=(qr?"pairingSessions/":"pairings/")+code;JSONObject invite=doc(path);if(invite==null)throw new IOException("Pairing code not found.");JSONObject p=plain(invite.optJSONObject("fields"));if(Instant.parse(p.optString("expiresAt")).toEpochMilli()<=System.currentTimeMillis()||p.optBoolean("closed"))throw new IOException("Pairing code expired.");String target=p.optString("spaceId");if(target.equals(space())&&priorDb.equals(database()))throw new IOException("Already linked to this space.");if(qr&&p.optInt("count")>=p.optInt("maxDevices",8))throw new IOException("QR full. Create a new QR on the other device.");JSONArray writes=new JSONArray();JSONObject w;
 if(qr){w=J.o("transform",J.o("document",root()+"/"+path,"fieldTransforms",new JSONArray().put(J.o("fieldPath","count","increment",J.o("integerValue","1")))));writes.put(write(path+"/claims/"+uid,J.o("uid",uid,"spaceId",target),"joinedAt"));}else{if(!p.isNull("usedBy"))throw new IOException("Pairing code already used.");w=write(path,J.o("usedBy",uid));J.set(w,"updateMask",J.o("fieldPaths",new JSONArray().put("usedBy")));}
 J.set(w,"currentDocument",J.o("updateTime",invite.optString("updateTime")));writes.put(w);writes.put(write("spaces/"+target+"/members/"+uid,J.o("uid",uid,"label",android.os.Build.MODEL,"invite",code),"addedAt"));commit(writes);if(!target.equals(space())||!priorDb.equals(database()))s.changeSpace();s.prefs.edit().putString("nativeSpace",target).putBoolean("cloud",true).putBoolean("legacyHistory",false).remove("liveStatus").remove("confirmedOwnerUid").remove("primaryPhone").remove("primaryMode").apply();sync();}
 synchronized JSONArray devices()throws Exception{ensure();JSONObject j=request(base()+"/spaces/"+space()+"/members?pageSize=100","GET",null,true);JSONArray a=J.arr(j,"documents"),out=new JSONArray();for(int i=0;i<a.length();i++)out.put(plain(a.optJSONObject(i).optJSONObject("fields")));return out;}
 synchronized void revoke(String other)throws Exception{ensure();if(other.equals(uid))throw new IOException("Choose a different device.");JSONObject w=write("spaces/"+space()+"/members/"+other,J.o("revoked",true,"revokedBy",uid),"revokedAt");J.set(w,"updateMask",J.o("fieldPaths",new JSONArray().put("revoked").put("revokedBy")));commit(new JSONArray().put(w));}
}
