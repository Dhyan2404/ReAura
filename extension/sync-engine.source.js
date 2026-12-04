import {signOutProblem} from '../shared/connection-state.js';
import {alignClock,clockNow,clockStatus,reconcilePaused,reconcileSession} from "./sync-clock.js";
import {databaseID,connectionError,pairPayload} from '../shared/connection.js';
import {initializeApp} from 'firebase/app';
import {initializeAuth,indexedDBLocalPersistence,onAuthStateChanged,signInAnonymously,GoogleAuthProvider,signInWithCredential,signOut,connectAuthEmulator} from 'firebase/auth/web-extension';
import {initializeFirestore,collection,getDocs,onSnapshot,doc,connectFirestoreEmulator,disableNetwork,enableNetwork} from 'firebase/firestore';
import config from '../shared/firebase-defaults.json';
import {ensurePersonalSpace,createDeviceRequest,createPairing,redeemPairing,createPairSession,redeemPairSession,closePairSession,revokeDevice,nameDevice} from '../shared/pairing.js';
import {isGoogleUser,googleProfile,countMeaningfulRecords,reconcileAccountRecords} from '../shared/google-auth.js';
import {validRecord,newer,mergeRemote,uid} from '../shared/core.js';
import {commitRecord} from '../shared/cloud.js';
import {requestAI} from '../shared/ecosystem.js';

// Offscreen LOCAL_STORAGE document owns this durable cache and the live listener.
const test=typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__;
const app=initializeApp(test?{...config,projectId:'demo-regain-dhyan',apiKey:'demo-regain-key'}:config,'regain-extension');
const auth=initializeAuth(app,{persistence:indexedDBLocalPersistence});
const read=(key,fallback)=>{try{return JSON.parse(localStorage.getItem(key))||fallback;}catch{return fallback;}};
let selectedDatabase=read('regain.extension.databaseId','dhyan');const databases=new Map();
function databaseInstance(id){if(databases.has(id))return databases.get(id);const instance=initializeFirestore(app,{experimentalAutoDetectLongPolling:true},id);if(test)connectFirestoreEmulator(instance,'127.0.0.1',8080);databases.set(id,instance);return instance;}
let db=databaseInstance(selectedDatabase);if(test)connectAuthEmulator(auth,'http://127.0.0.1:9099',{disableWarnings:true});
let space=read('regain.extension.space',''),enabled=read('regain.extension.enabled',true),state=read('regain.extension.cache',{records:{},outbox:{}}),device=read('regain.extension.device','');
if(!device){device=uid();localStorage.setItem('regain.extension.device',JSON.stringify(device));}
let signedOut=read('regain.extension.signedOut',false);let requestStop=null;let ready=false,error='',members=[],stop=null,memberStop=null,flushing=false,revision=0,emitTimer,googleAuthBusy=false,pendingGoogle=null;
const persist=()=>{localStorage.setItem('regain.extension.cache',JSON.stringify(state));localStorage.setItem('regain.extension.space',JSON.stringify(space));};
const status=()=>({ready,enabled,signedOut,error,databaseId:selectedDatabase,spaceId:space,device,queued:Object.keys(state.outbox).length,members,clock:clockStatus(),companion:true,googleUser:googleProfile(auth.currentUser),paired:!!space&&(isGoogleUser(auth.currentUser)||space!==auth.currentUser?.uid)});
function emit(){clearTimeout(emitTimer);emitTimer=setTimeout(()=>{chrome.runtime.sendMessage({type:'REG_SYNC_EVENT',status:status(),records:state.records}).catch(()=>{});},120);}
const friendly=e=>connectionError(e,selectedDatabase);
async function changeDatabase(value){const next=databaseID(value);if(next===selectedDatabase)return retry(true);ready=false;++revision;stop?.();memberStop?.();persist();selectedDatabase=next;localStorage.setItem('regain.extension.databaseId',JSON.stringify(next));db=databaseInstance(next);space='';state.outbox={...state.records,...state.outbox};members=[];persist();return retry();}
async function connect(next){
 if(!enabled||signedOut||!auth.currentUser)return;
 stop?.();memberStop?.();ready=false;space=next;persist();const rev=++revision;
 try{
  if(next===auth.currentUser.uid)await ensurePersonalSpace(db,next,'Browser extension');
  await alignClock({project:test?'demo-regain-dhyan':config.projectId,database:selectedDatabase,space,token:await auth.currentUser.getIdToken(),endpoint:test?'http://127.0.0.1:8080':'https://firestore.googleapis.com'});if(rev!==revision)return;ready=true;error='';
  stop=onSnapshot(collection(db,'spaces',space,'entries'),snap=>{if(rev!==revision)return;const incoming=snap.docs.map(d=>d.data());for(const r of incoming){const current=state.records[r.id],resolved=reconcilePaused(r,current)||reconcileSession(r,current);if(resolved&&(JSON.stringify(resolved.timer||[resolved.durationMs,resolved.excludedMs])!==JSON.stringify(r.timer||[r.durationMs,r.excludedMs])||!newer(r,current))){const row={...resolved,updatedAt:Math.max(r.updatedAt,current.updatedAt)+1,rev:device+'-merged-'+uid()};state.records[r.id]=row;state.outbox[r.id]=row;}}state.records=mergeRemote(state.records,incoming,state.outbox);persist();error='';emit();flush();},e=>{if(rev!==revision)return;ready=false;error=friendly(e);emit();});
  memberStop=onSnapshot(collection(db,'spaces',space,'members'),snap=>{if(rev!==revision)return;members=snap.docs.filter(d=>!d.data().revoked).map(d=>({uid:d.id,label:d.data().label,lastSeenAt:d.data().lastSeenAt?.toMillis?.()||0,current:d.id===auth.currentUser.uid}));emit();},()=>{});
  emit();flush();
 }catch(e){error=friendly(e);emit();}
}
async function flush(){
 if(flushing||!ready||!enabled||!navigator.onLine)return;flushing=true;const rev=revision,target=space,dbNow=db;
 try{
  const records=Object.values(state.outbox).slice(0,20);
  await Promise.all(records.map(async r=>{const result=await commitRecord(dbNow,doc(dbNow,'spaces',target,'entries',r.id),r);if(rev!==revision)return;if(state.outbox[r.id]?.rev===r.rev)delete state.outbox[r.id];if(newer(result,state.records[r.id]))state.records[r.id]=result;}));
  if(rev===revision){persist();error='';emit();}
 }catch(e){error=friendly(e);emit();}finally{flushing=false;}
 if(!error&&Object.keys(state.outbox).length)setTimeout(flush,200);
}
async function retry(reset=false){if(!enabled)return status();try{if(!auth.currentUser)await signInAnonymously(auth);else{if(reset){await disableNetwork(db);await enableNetwork(db);}await connect(space||auth.currentUser.uid);}}catch(e){error=friendly(e);emit();}return status();}
async function finishGoogleConnect(targetUid,mode,cloudMap){
 const {records,outbox}=reconcileAccountRecords(state.records,cloudMap,mode,device);
 state={records,outbox};enabled=true;signedOut=false;
 localStorage.setItem('regain.extension.enabled','true');localStorage.setItem('regain.extension.signedOut','false');
 await enableNetwork(db);persist();
 await connect(targetUid);
 return {ok:true,status:status(),records:state.records};
}
async function command(msg){
 if(msg.action==='status')return {...status(),records:state.records};
 if(msg.action==='write'){
  if(signedOut)return status();
  if(!Array.isArray(msg.records)||msg.records.length>5000)throw new Error('Invalid sync batch.');
  const now=clockNow(),validated=msg.records.map(input=>{const r={...input,updatedAt:Math.max(now,(state.records[input.id]?.updatedAt||0)+1),rev:`${device}-${now}-${uid()}`};if(!validRecord(r))throw new Error('Invalid shared '+r.type+' record.');return r;});
  for(const r of validated){state.records[r.id]=r;state.outbox[r.id]=r;}
  persist();emit();flush();return status();
 }
 if(msg.action==='sign-out'){
  const problem=signOutProblem({timer:state.records.control_timer?.timer,queued:Object.keys(state.outbox).length,flushing});if(problem)throw new Error(problem);
  enabled=false;signedOut=true;ready=false;++revision;stop?.();memberStop?.();requestStop?.();stop=memberStop=requestStop=null;
  localStorage.setItem('regain.extension.enabled','false');localStorage.setItem('regain.extension.signedOut','true');
  await signOut(auth);space='';members=[];error='';state={records:{},outbox:{}};persist();await disableNetwork(db);emit();return status();
 }
 if(msg.action==='device-remove'){await revokeDevice(db,space,auth.currentUser.uid,msg.uid);return {ok:true};}
 if(msg.action==='device-name'){await nameDevice(db,space,auth.currentUser.uid,msg.label);return {ok:true};}
 if(msg.action==='retry')return retry(true);
 if(msg.action==='database')return changeDatabase(msg.databaseId);
 if(msg.action==='qr-create'){if(status().paired){const problem=signOutProblem({timer:state.records.control_timer?.timer,queued:Object.keys(state.outbox).length,flushing});if(problem)throw new Error(problem.replace('signing out','reconnecting'));}if(!enabled||signedOut)throw new Error('Resume sync before creating a connection QR.');if(!auth.currentUser)await retry();const host=(await chrome.storage.local.get('physicalHostId')).physicalHostId||'';let request;try{request=await createDeviceRequest(db,auth.currentUser.uid,'Browser extension',device,host);}catch(e){if(!String(e.code||e.message).includes('permission'))throw e;await ensurePersonalSpace(db,auth.currentUser.uid,'Browser extension');request={...await createPairSession(db,auth.currentUser.uid,auth.currentUser.uid),compat:true};}requestStop?.();if(request.compat){requestStop=onSnapshot(doc(db,'spaces',auth.currentUser.uid,'entries','control_enroll_'+request.code),async snap=>{const reply=snap.data();if(!reply?.invite)return;const target=await redeemPairing(db,reply.invite,auth.currentUser.uid,'Browser extension');requestStop?.();state={records:{},outbox:{}};await connect(target);});return request;}requestStop=onSnapshot(doc(db,'deviceRequests',request.code),async snap=>{const r=snap.data();if(r?.state==='approved'){requestStop?.();state={records:{},outbox:{}};await connect(r.spaceId);}});return request;}
 if(msg.action==='qr-close'){if(msg.code.startsWith('R')){requestStop?.();return {ok:true};}await closePairSession(db,msg.code);return {ok:true};}
 if(msg.action==='enable'){enabled=!!msg.enabled;localStorage.setItem('regain.extension.enabled',JSON.stringify(enabled));if(enabled){signedOut=false;localStorage.setItem('regain.extension.signedOut','false');await enableNetwork(db);await retry();}else{++revision;stop?.();memberStop?.();requestStop?.();ready=false;emit();}return status();}
 if(msg.action==='pair-create'){if(!ready)throw new Error(error||'Connect sync first.');return {code:await createPairing(db,space,auth.currentUser.uid)};}
 if(msg.action==='pair-join'){throw new Error('Pair from your primary phone: scan the QR shown on this companion.');}
 if(msg.action==='legacy-pair-join'){
  if(!enabled)throw new Error('Resume sync before connecting a device.');const p=pairPayload(msg.code);
  if(p.database&&p.database!==selectedDatabase)await changeDatabase(p.database);
  if(!auth.currentUser)await retry();if(!auth.currentUser)throw new Error(error||'Enable Anonymous sign-in first.');
  const target=p.code.startsWith('Q')?await redeemPairSession(db,p.code,auth.currentUser.uid,'Browser extension'):await redeemPairing(db,p.code,auth.currentUser.uid,'Browser extension');
  state.outbox={...state.records,...state.outbox};await connect(target);if(!ready)throw new Error(error||'The link was saved. Retry sync to load data.');return status();
 }
 if(msg.action==='ai'){if(!ready||!enabled||signedOut)throw new Error(error||'Connect sync first.');return requestAI({token:await auth.currentUser.getIdToken(),spaceId:space,databaseId:selectedDatabase,kind:msg.kind,input:msg.input});}
 if(msg.action==='google-sign-in'){
  if(!msg.idToken&&!msg.accessToken)throw new Error('Provide a Google sign-in token.');
  googleAuthBusy=true;
  try{
   const cred=GoogleAuthProvider.credential(msg.idToken||null,msg.accessToken||null);
   await enableNetwork(db);
   const res=await signInWithCredential(auth,cred);const u=res.user||auth.currentUser;
   await ensurePersonalSpace(db,u.uid,googleProfile(u)?.displayName||'Browser extension');
   const snap=await getDocs(collection(db,'spaces',u.uid,'entries'));
   const cloudMap=Object.fromEntries(snap.docs.map(d=>[d.id,d.data()]));
   const localCount=countMeaningfulRecords(state.records),cloudCount=countMeaningfulRecords(cloudMap);
   if(!msg.forceMode&&localCount>0&&cloudCount>0){
    pendingGoogle={uid:u.uid,cloudMap};
    return {needsMergeChoice:true,localCount,cloudCount,googleUser:googleProfile(u)};
   }
   return await finishGoogleConnect(u.uid,msg.forceMode||(cloudCount>0?'cloud':'merge'),cloudMap);
  }finally{googleAuthBusy=false;}
 }
 if(msg.action==='google-resolve'){
  if(!pendingGoogle)throw new Error('No pending Google sync choice.');
  const {uid:targetUid,cloudMap}=pendingGoogle;pendingGoogle=null;
  return finishGoogleConnect(targetUid,msg.mode||'merge',cloudMap);
 }
 throw new Error('Unknown sync action.');
}
let commandQueue=Promise.resolve();
chrome.runtime.onMessage.addListener((msg,sender,respond)=>{
 if(msg?.target!=='regain-offscreen')return;
 if(sender.id!==chrome.runtime.id||sender.tab||sender.url&&!sender.url.startsWith(chrome.runtime.getURL(''))){respond({error:'Extension worker required.'});return;}
 const immediate=['status','write'].includes(msg.action);const next=immediate?Promise.resolve().then(()=>command(msg)):commandQueue.then(()=>command(msg));if(!immediate)commandQueue=next.catch(()=>{});next.then(result=>respond({result}),e=>respond({error:friendly(e)}));return true;
});
onAuthStateChanged(auth,u=>{if(enabled&&!googleAuthBusy){if(u)connect(isGoogleUser(u)?u.uid:(space||u.uid));else retry();}});
window.addEventListener('online',()=>{if(ready)flush();else retry();});setInterval(()=>{if(ready)flush();},15000);
