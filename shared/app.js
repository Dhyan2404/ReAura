import {clockNow} from "../extension/sync-clock.js";
import {tuitionUI} from './tuition-ui.js';
import {monitorCard} from './activity-monitor-ui.js';
import {localCategory} from './ecosystem.js';
import {updateHero,goalHero,medalView,reportView,medalArt} from './upgrade-ui.js';
import {medals,evaluateActivity,creditElapsed,ROUTINES} from './upgrade-core.js';
import {phaseTransition,pomodoroOptions,timerIntervals} from '../extension/timer-contract.js';
import {desktopUI} from './desktop-ui.js';
import {focusSounds} from './sounds.js';
import {deviceLinkUI} from './device-link-ui.js';
import {databaseID,DEFAULT_DATABASE,connectionError,pairPayload,spaceStorageKey,cacheScope} from './connection.js';
import {createSuite} from './ecosystem-ui.js';
import { initializeApp } from 'firebase/app';
import { getAuth, setPersistence, indexedDBLocalPersistence, browserLocalPersistence, onAuthStateChanged, signInAnonymously, GoogleAuthProvider, signInWithPopup, signInWithCredential, signOut, connectAuthEmulator } from 'firebase/auth';
import { initializeFirestore, persistentLocalCache, persistentMultipleTabManager, collection, doc, getDoc, getDocs, runTransaction, onSnapshot, connectFirestoreEmulator, disableNetwork, enableNetwork } from 'firebase/firestore';
import {commitRecord} from './cloud.js';
import {ensurePersonalSpace,createPairing,redeemPairing,createPairSession,redeemPairSession,closePairSession,revokeDevice,nameDevice} from './pairing.js';
import defaults from './firebase-defaults.json';
import { VERSION, DEFAULT_SETTINGS, uid, escapeHTML as esc, remaining, makeTimer, pauseTimer, resumeTimer, sessionFrom, dayKey, summarize, formatMinutes, formatClock, formatTimeDisplay, validRecord, parseBackup, mergeRemote, newer } from './core.js';
import { timePickerHTML, wireTimePickerEvents } from './time-picker.js';
import { modelSelectHTML, DEFAULT_AI_MODEL, BYOK_GUIDE_HTML } from './ai-models.js';
import { animateViewTransition } from './page-transition.js';
import { createTimetableUI } from './timetable-ui.js';
import { createSyllabusUI } from './syllabus-ui.js';
import { createTodoAIUI } from './todo-ai-ui.js';
import { createTestsUI } from './tests-ui.js';
import { leaderboardHTML, buildLeaderboardData } from './leaderboard-ui.js';
import { publishAndFetchGlobalLeaderboard } from './global-leaderboard-service.js';
import { applyWebBackground, wallpaperPickerHTML, setBgPreset, setBgDim, setCustomBgDataUrl, compressWallpaperFile } from './bg-wallpaper.js';
import { playAshToGoalEffect } from './ash-goal-fx.js';
import { playHelloIntro, shouldShowHelloIntro } from './hello-intro.js';
import { todayStampKey, shiftStampDayKey, addPhotoStamp, removePhotoStamp, totalPhotoStampCount, compressImageFileToDataUrl, photoStampJournalHTML, playStampAnimation } from './stamps-ui.js';
import { ONBOARDING_STORAGE_KEY, GOOGLE_CLIENT_ID_KEY, isGoogleUser, googleProfile, countMeaningfulRecords, reconcileAccountRecords, shouldShowStartupLogin, startupLoginHTML, mergeConflictHTML, googleIconSVG } from './google-auth.js';

const $=s=>document.querySelector(s);
const iconPaths={focus:'<path d="M7 3h10M7 21h10M8 3v4l8 10v4M16 3v4L8 17v4"/>',tests:'<rect x="5" y="4" width="14" height="17" rx="2"/><path d="M9 4h6M8 12l3 3 5-6M8 17h8"/>',plan:'<rect x="3" y="5" width="18" height="16" rx="3"/><path d="M7 3v4m10-4v4M3 11h18m-13 5h2m4 0h2"/>',insights:'<path d="M4 20V10m8 10V4m8 16v-7"/>',blocks:'<path d="M12 3 3 7v6c0 4 9 8 9 8s9-4 9-8V7l-9-4Z"/><path d="m8 12 3 3 5-6"/>',settings:'<path d="M4 7h16M4 17h16"/><circle cx="9" cy="7" r="3"/><circle cx="15" cy="17" r="3"/>',play:'<path d="m8 4 12 8-12 8Z"/>',pause:'<path d="M8 5v14m8-14v14"/>',stop:'<rect x="6" y="6" width="12" height="12" rx="2"/>',plus:'<path d="M12 5v14M5 12h14"/>',check:'<path d="m5 12 4 4L19 6"/>',close:'<path d="m6 6 12 12M18 6 6 18"/>',trash:'<path d="M3 6h18M9 6V3h6v3M6 6l1 15h10l1-15M10 10v7m4-7v7"/>',fire:'<path d="M12 3c2 5 7 6 7 12a7 7 0 0 1-14 0c0-4 3-6 4-8 0 4 3 4 3 4s2-4 0-8Z"/>',arrow:'<path d="M5 12h14m-5-5 5 5-5 5"/>',cloud:'<path d="M6 18a5 5 0 0 1-1-10 7 7 0 0 1 13-1 5.5 5.5 0 0 1 0 11H6Z"/>',clock:'<circle cx="12" cy="12" r="9"/><path d="M12 6v6l4 2"/>',download:'<path d="M12 3v12m-5-5 5 5 5-5M4 17v4h16v-4"/>',leaf:'<path d="M4 20C1 8 9 3 21 3c0 12-5 20-17 17Zm0 0L16 8"/>'};
const icon=n=>`<span class="icon" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.65" stroke-linecap="round" stroke-linejoin="round">${iconPaths[n]||iconPaths.focus}</svg></span>`;
const NAV=[['focus','Today'],['blocks','Blocking'],['plan','Planner'],['insights','Activity'],['medals','Medals'],['settings','Settings']];
const native=window.RegainAndroid;
const platform=native?'Android':window.regainDesktop?'Windows':'Browser';
let device=localStorage.getItem('regain.device');if(!device){device=uid();localStorage.setItem('regain.device',device);}
let account='guest', user=null, cloudApp=null, auth=null, db=null, unsubscribe=null, memberUnsubscribe=null, spaceId=null,ready=false,connecting=false,linkedDevices=[];
let cloudEnabled=localStorage.getItem('regain.cloudEnabled')!=='false';
let onboardingDismissed=localStorage.getItem(ONBOARDING_STORAGE_KEY)==='1',googleAuthInFlight=false,pendingMergeState=null;
let records={},outbox={},syncState='local',syncMessage='',cloudError='',inflight=new Set(),generation=0;
let currentActivity=null,sessionPackages=null,androidCheck=0;
let reportRange='today',reportSource='all',autoDecision={},lastAutoCheck=0,planTab='schedule',activityTab='overview',settingsFolder='';
let view=location.hash.slice(1)||'focus',mode='focus',clockMode='countdown',minutes=25,taskFilter='all',deferredRender=false,finishing=false,appList=[],appSearch='';
const config={...defaults};
let selectedDatabase=localStorage.getItem('regain.databaseId')||DEFAULT_DATABASE;
const databases=new Map();
function databaseInstance(id){if(databases.has(id))return databases.get(id);const instance=initializeFirestore(cloudApp,{localCache:persistentLocalCache({tabManager:persistentMultipleTabManager()}),experimentalAutoDetectLongPolling:true},id);if(typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__)connectFirestoreEmulator(instance,'127.0.0.1',8080);databases.set(id,instance);return instance;}
const linkedSpace=()=>localStorage.getItem(spaceStorageKey(selectedDatabase,user.uid))||user.uid;
async function changeDatabase(value){const next=databaseID(value);if(next===selectedDatabase){await retryCloud(true);return;}++generation;ready=false;unsubscribe?.();memberUnsubscribe?.();persist();selectedDatabase=next;localStorage.setItem('regain.databaseId',next);if(!cloudApp)await initCloud();db=databaseInstance(next);if(user)await connectSpace(linkedSpace(),true);}
async function joinDevice(payload){
 if(!cloudEnabled)throw new Error('Resume sync before connecting a device.');const parsed=pairPayload(payload);if(parsed.database&&parsed.database!==selectedDatabase)await changeDatabase(parsed.database);if(!user){await retryCloud();user=auth?.currentUser;}if(!user||!db)throw new Error('Enable Anonymous sign-in, then reconnect.');const target=parsed.code.startsWith('Q')?await redeemPairSession(db,parsed.code,user.uid,platform):await redeemPairing(db,parsed.code,user.uid,platform);await connectSpace(target,true);if(!ready)throw new Error(cloudError||'The device joined, but the data connection failed. Retry sync.');syncMessage='Devices linked. Your local work is included.';}
const linkUI=deviceLinkUI({status:()=>({ready,enabled:cloudEnabled,error:cloudError,databaseId:selectedDatabase,googleUser:googleProfile(user),paired:!!spaceId&&(isGoogleUser(user)||spaceId!==user?.uid),members:linkedDevices.map(m=>({...m,current:m.uid===user?.uid}))}),create:()=>createPairSession(db,spaceId,user.uid),close:code=>closePairSession(db,code),remove:uid=>revokeDevice(db,spaceId,user.uid,uid),rename:label=>nameDevice(db,spaceId,user.uid,label),join:joinDevice,database:changeDatabase,copy:async value=>{if(native?.copyText)native.copyText(value);else if(window.regainDesktop?.copyText)await window.regainDesktop.copyText(value);else await navigator.clipboard.writeText(value);}});
const getSettings=()=>({...DEFAULT_SETTINGS,...(records.settings_profile?.deleted?{}:records.settings_profile)});
const all=type=>Object.values(records).filter(r=>r.type===type&&!r.deleted);
const timer=()=>records.control_timer?.timer||null;
const setTimeFormat=fmt=>{const next=fmt==='24h'?'24h':'12h';if(getSettings().timeFormat!==next)put('settings_profile',{...getSettings(),type:'settings',timeFormat:next});};
const suite=createSuite({records:()=>records,all,put,timer,native,device,auth:()=>({user,spaceId,databaseId:selectedDatabase}),status:permissionState,getTimeFormat:()=>getSettings().timeFormat||'12h',render:safeRender,toast,modal:showModal,closeModal});
const tuition=tuitionUI({records:()=>records,all,put,getTimeFormat:()=>getSettings().timeFormat||'12h',setTimeFormat,render:safeRender,modal:showModal,close:closeModal,toast});
const timetable=createTimetableUI({
 records:()=>records,
 getBatchCode:()=>getSettings().batchCode||'FR05',
 setBatchCode:code=>put('settings_profile',{...getSettings(),type:'settings',batchCode:code}),
 getTimeFormat:()=>getSettings().timeFormat||'12h',
 getLocalKey:()=>localStorage.getItem('regain.localAiKey')||'',
 getModel:()=>localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL,
 aiCaller:(kind,input)=>suite.ai(kind,input),
 applyPlan:({removeIds,upsert})=>{for(const id of removeIds)if(records[id])put(id,{...records[id],deleted:true});for(const s of upsert)put(s.id,s);},
 goSettings:()=>go('settings'),
 render:safeRender,
 toast
});
const syllabus=createSyllabusUI({
 putRecord:r=>put(r.id,r),
 getTimeFormat:()=>getSettings().timeFormat||'12h',
 getLocalKey:()=>localStorage.getItem('regain.localAiKey')||'',
 getModel:()=>localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL,
 modal:showModal,
 closeModal,
 render:safeRender,
 toast
});
const todoAI=createTodoAIUI({
 all,
 records:()=>records,
 putRecord:r=>put(r.id,r),
 deleteRecord:id=>remove(id),
 toggleTask:id=>{if(records[id]){put(id,{...records[id],done:!records[id].done});}},
 startTaskFocus:id=>{const r=records[id];if(!r)return;if(timer())return toast('A session is already running.');mode='focus';minutes=getSettings().focusMinutes;start(r.title||r.text);go('focus');},
 startTimedTest:(label,mins)=>{if(timer())return toast('Finish the current session first.');mode='focus';minutes=mins;start('[Test] '+label);go('focus');},
 getTimeFormat:()=>getSettings().timeFormat||'12h',
 getLocalKey:()=>localStorage.getItem('regain.localAiKey')||'',
 getModel:()=>localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL,
 modal:showModal,
 closeModal,
 render:safeRender,
 toast
});
const testsUI=createTestsUI({
 getUserEmail:()=>user?.email||'',
 getUserName:()=>getSettings().name||googleProfile(user)?.displayName||'Student',
 getShowChapterTag:()=>getSettings().showTestChapterTag!==false,
 putRecord:r=>put(r.id,r),
 render:safeRender,
 toast
});
wireTimePickerEvents({onFormatChange:setTimeFormat});
const sounds=focusSounds();
const desktop=desktopUI({all,put,records:()=>records,render:safeRender,toast,onAuto:onAutoActivity});
function loadLocal(id){account=id;try{const s=JSON.parse(localStorage.getItem(`regain.data.${id}`)||'{}');records=Object.fromEntries(Object.entries(s.records||{}).filter(([,r])=>validRecord(r)));outbox=Object.fromEntries(Object.entries(s.outbox||{}).filter(([,r])=>validRecord(r)));}catch{records={};outbox={};}minutes=getSettings().focusMinutes;}
function persist(){try{localStorage.setItem(`regain.data.${account}`,JSON.stringify({records,outbox}));}catch{toast('Device storage is full. Export a backup before closing the app.');}}
function put(id,data){const t=timer();if(['block','policy','schedule'].includes(data.type)&&t?.strict&&t.running&&t.endsAt>clockNow())throw new Error('Boundaries are locked until this strict session ends.');const stamp=clockNow();const r={...data,id,updatedAt:stamp,rev:`${device}-${stamp}-${uid()}`};if(!validRecord(r))throw new Error('Invalid record');records[id]=r;outbox[id]=r;persist();if(['control','block','schedule','settings','policy','session'].includes(r.type))syncNative();flush();return r;}
function remove(id){if(records[id]){put(id,{...records[id],deleted:true});render();}}
function syncNative(){try{pushDesktopWidget();const t=timer(),p=suite.policy();native?.syncConfig(JSON.stringify({activeEnds:t?.running&&t?.mode==='focus'?(t.clockMode==='stopwatch'?clockNow()+86400000:t.endsAt):0,timerId:t?.id||'',sessionBoundary:!!t&&t.mode==='focus',autoPaused:!!t?.autoPaused,excludedMs:t?.excludedMs||0,creditPaused:!!t?.creditPaused,creditCheckedAt:t?.creditCheckedAt||0,scheduledActive:!!tuition.active(),goalDay:dayKey(),widgetDescription:formatMinutes(summarize(records).todayMinutes+creditElapsed(t)/60000)+' of '+formatMinutes(getSettings().dailyGoal)+' study today',activeLabel:t?.label||'Focus',displayEnds:t?.running?t.endsAt:0,timerMode:t?.mode||'focus',timerPresent:!!t,timerPaused:!!t&&!t.running,remainingMs:t?.remainingMs||0,strict:!!t?.strict,totalMs:t?.totalMs||0,stopwatch:t?.clockMode==='stopwatch',elapsedMs:t?.elapsedMs||0,runningSince:t?.runningSince||t?.startedAt||0,streak:summarize(records).streak,dailyGoal:getSettings().dailyGoal,goalMinutes:getSettings().dailyGoal,todayMinutes:summarize(records).todayMinutes,blocks:t?.blockedApps||all('block').filter(x=>x.enabled).map(x=>x.packageName),limits:all('block').filter(x=>x.enabled&&x.dailyMinutes>0).map(x=>({packageName:x.packageName,minutes:x.dailyMinutes})),schedules:all('schedule'),policy:p,cloudEnabled,hideStatusBar:getSettings().hideStatusBar}));}catch{}}

function flush(){
  if(!user||!db||!spaceId||!ready||!cloudEnabled||!navigator.onLine)return;const gen=generation,uidNow=spaceId,dbNow=db;
  for(const [id,r] of Object.entries(outbox)){
    const key=`${uidNow}/${id}/${r.rev}`;if(inflight.has(key))continue;inflight.add(key);
    const ref=doc(dbNow,'spaces',uidNow,'entries',id);
    commitRecord(dbNow,ref,r).then(saved=>{
      if(gen!==generation)return;
      if(outbox[id]?.rev===r.rev){delete outbox[id];persist();}
      if(newer(saved,records[id])||(r.type==='control'&&saved.rev!==r.rev)){records[id]=saved;persist();syncNative();safeRender();}
      cloudError='';syncState=Object.keys(outbox).length?'saving':'connected';updateChip();
    }).catch(e=>{if(gen===generation){cloudError=friendlyError(e);syncState='error';updateChip();}}).finally(()=>inflight.delete(key));
  }
  if(Object.keys(outbox).length){syncState=navigator.onLine?'saving':'offline';updateChip();}
}
function friendlyError(e){return connectionError(e,selectedDatabase);}
async function initCloud(){
  if(!cloudEnabled){syncState='local';updateChip();if(shouldShowStartupLogin({onboardingSeen:onboardingDismissed,user}))showStartupLogin();return;}
  if(cloudApp)return retryCloud();
  try{
    cloudApp=initializeApp((typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__)?{...config,projectId:'demo-regain-dhyan',apiKey:'demo-regain-key'}:config,'regain-personal');auth=getAuth(cloudApp);
    if(typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__)connectAuthEmulator(auth,'http://127.0.0.1:9099',{disableWarnings:true});
    try{await setPersistence(auth,indexedDBLocalPersistence);}catch{await setPersistence(auth,browserLocalPersistence);}
    db=databaseInstance(selectedDatabase);
    onAuthStateChanged(auth,u=>{
      user=u;
      if(isGoogleUser(u)&&!onboardingDismissed){onboardingDismissed=true;localStorage.setItem(ONBOARDING_STORAGE_KEY,'1');}
      if(!cloudEnabled||googleAuthInFlight)return;
      if(u)connectSpace(localStorage.getItem(spaceStorageKey(selectedDatabase,u.uid))||u.uid);
      else if(shouldShowStartupLogin({onboardingSeen:onboardingDismissed,user:u}))showStartupLogin();
      else retryCloud();
    });
  }catch(e){cloudError=friendlyError(e);syncState='error';updateChip();}
}
async function ensureAuthReady(){
  if(cloudApp&&auth&&db)return;
  cloudApp=initializeApp((typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__)?{...config,projectId:'demo-regain-dhyan',apiKey:'demo-regain-key'}:config,'regain-personal');
  auth=getAuth(cloudApp);
  if(typeof __EMULATOR_TEST__!=='undefined'&&__EMULATOR_TEST__)connectAuthEmulator(auth,'http://127.0.0.1:9099',{disableWarnings:true});
  try{await setPersistence(auth,indexedDBLocalPersistence);}catch{await setPersistence(auth,browserLocalPersistence);}
  db=databaseInstance(selectedDatabase);
}
function showStartupLogin(error=''){
  showModal('Welcome to Regain',startupLoginHTML({busy:googleAuthInFlight,error}));
}
async function finishGoogleConnect(u,mode='merge',cloudSnapshot={}){
  const target=u.uid;
  const scope=cacheScope(selectedDatabase,target);
  const currentLocal={...records};
  const {records:resolved,outbox:queued}=reconcileAccountRecords(currentLocal,cloudSnapshot,mode,device);
  const gen=++generation;ready=false;unsubscribe?.();memberUnsubscribe?.();unsubscribe=null;memberUnsubscribe=null;
  loadLocal(scope);
  records=resolved;
  outbox={...outbox,...queued};
  spaceId=target;localStorage.setItem(spaceStorageKey(selectedDatabase,u.uid),target);localStorage.setItem('regain.activeScope',scope);
  onboardingDismissed=true;localStorage.setItem(ONBOARDING_STORAGE_KEY,'1');
  if(!cloudEnabled){cloudEnabled=true;localStorage.setItem('regain.cloudEnabled','true');}
  persist();syncNative();
  syncState='connecting';cloudError='';updateChip();safeRender();
  try{
    await ensurePersonalSpace(db,target,googleProfile(u)?.displayName||platform);
    if(gen!==generation)return;
    ready=true;
    unsubscribe=onSnapshot(collection(db,'spaces',target,'entries'),{includeMetadataChanges:true},snap=>{
      if(gen!==generation)return;
      records=mergeRemote(records,snap.docs.map(d=>d.data()),outbox);persist();syncNative();cloudError='';
      syncState=snap.metadata.fromCache?(navigator.onLine?'connecting':'offline'):(Object.keys(outbox).length?'saving':'connected');updateChip();safeRender();
    },e=>{if(gen!==generation)return;cloudError=friendlyError(e);ready=false;syncState='error';updateChip();safeRender();});
    memberUnsubscribe=onSnapshot(collection(db,'spaces',target,'members'),snap=>{if(gen!==generation)return;linkedDevices=snap.docs.map(d=>d.data()).filter(d=>!d.revoked);if(view==='settings')safeRender();},()=>{});
    flush();
  }catch(e){if(gen!==generation)return;cloudError=friendlyError(e);syncState='error';updateChip();safeRender();}
}
async function handleGoogleSignIn(){
  if(googleAuthInFlight)return;
  googleAuthInFlight=true;
  const localSnapshot={...records};
  const localCount=countMeaningfulRecords(localSnapshot);
  try{
    if($('#modal').open&&$('#modal-content .auth-welcome'))showModal('Welcome to Regain',startupLoginHTML({busy:true}));
    await ensureAuthReady();
    let result=null;
    if(native?.signInWithGoogle){
      const nativeResult=JSON.parse(await Promise.resolve(native.signInWithGoogle())||'{}');
      if(nativeResult.error)throw new Error(nativeResult.error);
      if(!nativeResult.idToken)throw new Error('No Google ID token returned.');
      result=await signInWithCredential(auth,GoogleAuthProvider.credential(nativeResult.idToken));
    }else if(window.regainDesktop?.googleAuth){
      const desktopAuth=await window.regainDesktop.googleAuth({clientId:localStorage.getItem(GOOGLE_CLIENT_ID_KEY)||''});
      if(desktopAuth?.idToken)result=await signInWithCredential(auth,GoogleAuthProvider.credential(desktopAuth.idToken));
      else result=await signInWithPopup(auth,new GoogleAuthProvider());
    }else{
      result=await signInWithPopup(auth,new GoogleAuthProvider());
    }
    const u=result?.user||auth.currentUser;
    if(!u)throw new Error('Google sign-in did not complete.');
    user=u;
    await ensurePersonalSpace(db,u.uid,googleProfile(u)?.displayName||platform);
    const snap=await getDocs(collection(db,'spaces',u.uid,'entries'));
    const cloudMap=Object.fromEntries(snap.docs.map(d=>[d.id,d.data()]));
    const cloudCount=countMeaningfulRecords(cloudMap);
    if(localCount>0&&cloudCount>0){
      pendingMergeState={user:u,cloudMap};
      showModal('Sync existing data',mergeConflictHTML(localCount,cloudCount));
      return;
    }
    const autoMode=cloudCount>0?'cloud':'merge';
    await finishGoogleConnect(u,autoMode,cloudMap);
    closeModal();
    toast(`Signed in as ${googleProfile(u)?.email||'Google user'}.`);
  }catch(e){
    const rawMsg=String(e?.code||e?.message||'');
    let friendly=friendlyError(e);
    if(/unauthorized-domain|operation-not-supported/i.test(rawMsg))friendly='Add this domain in Firebase Console → Authentication → Authorized domains, or sign in via the web app / extension.';
    if(/popup-closed-by-user|cancelled/i.test(rawMsg))friendly='Google sign-in was cancelled.';
    if($('#modal').open)showStartupLogin(friendly);
    else toast(friendly);
  }finally{
    googleAuthInFlight=false;
  }
}
async function retryCloud(reset=false){
  if(!cloudEnabled||connecting)return;
  if(!auth)return initCloud();
  if(auth.currentUser){user=auth.currentUser;if(reset&&db){await disableNetwork(db);await enableNetwork(db);}return connectSpace(linkedSpace());}
  connecting=true;syncState='connecting';updateChip();
  try{await signInAnonymously(auth);}catch(e){cloudError=friendlyError(e);syncState='error';updateChip();safeRender();}finally{connecting=false;}
}
async function connectSpace(target,mergeCurrent=false){
  if(!user||!cloudEnabled)return;
  const gen=++generation;ready=false;unsubscribe?.();memberUnsubscribe?.();unsubscribe=null;memberUnsubscribe=null;
  const carry=account==='guest'||mergeCurrent?{...records}:{};
  if(account!==cacheScope(selectedDatabase,target))loadLocal(cacheScope(selectedDatabase,target));
  for(const [id,r] of Object.entries(carry))if(newer(r,records[id])){records[id]=r;outbox[id]=r;}
  spaceId=target;localStorage.setItem(spaceStorageKey(selectedDatabase,user.uid),target);localStorage.setItem('regain.activeScope',account);persist();syncNative();
  syncState='connecting';cloudError='';updateChip();safeRender();
  try{
    if(target===user.uid)await ensurePersonalSpace(db,user.uid,platform);
    else if(!(await getDoc(doc(db,'spaces',target,'members',user.uid))).exists())throw new Error('This device link is missing. Generate a new pairing code on your other connected device.');
    if(gen!==generation||!cloudEnabled)return;
    if(Object.keys(carry).length)localStorage.removeItem('regain.data.guest');ready=true;
    unsubscribe=onSnapshot(collection(db,'spaces',target,'entries'),{includeMetadataChanges:true},snap=>{
      if(gen!==generation)return;
      records=mergeRemote(records,snap.docs.map(d=>d.data()),outbox);persist();syncNative();cloudError='';
      syncState=snap.metadata.fromCache?(navigator.onLine?'connecting':'offline'):(Object.keys(outbox).length?'saving':'connected');updateChip();safeRender();
    },e=>{if(gen!==generation)return;cloudError=friendlyError(e);ready=false;syncState='error';updateChip();safeRender();});
    memberUnsubscribe=onSnapshot(collection(db,'spaces',target,'members'),snap=>{if(gen!==generation)return;linkedDevices=snap.docs.map(d=>d.data()).filter(d=>!d.revoked);if(view==='settings')safeRender();},()=>{});
    flush();
  }catch(e){if(gen!==generation)return;cloudError=friendlyError(e);syncState='error';updateChip();safeRender();}
}
function pushDesktopWidget(){const stats=summarize(records),t=timer(),live=creditElapsed(t)/60000;window.regainDesktop?.widget?.({timer:t,scheduledActive:!!tuition.active(),todayMinutes:stats.todayMinutes+live,goalMinutes:getSettings().dailyGoal,streak:stats.streak,sync:syncState==='connected'?'Synced':syncState==='saving'?'Syncing…':'Local'});}
function updateChip(){pushDesktopWidget();
  const text={local:'On this device',connected:'Synced',saving:navigator.onLine?'Syncing…':'Saved offline',connecting:'Connecting…',offline:'Saved offline',error:'Sync needs attention'}[syncState];
  $('#sync-chip').className=`sync-chip ${syncState}`;$('#sync-chip span').textContent=text;$('#sync-chip').title=cloudError||'Open sync settings';linkUI.update();
}
function toast(message){$('#toast').textContent=message;$('#toast').classList.add('show');clearTimeout(toast.timeout);toast.timeout=setTimeout(()=>$('#toast').classList.remove('show'),3800);}
function heading(title,sub,eyebrow='YOUR PERSONAL SPACE',extra=''){return `<div class="page-heading"><div><div class="eyebrow">${eyebrow}</div><h1>${title}</h1><p>${sub}</p></div>${extra}</div>`;}
function taskRow(t){return `<div class="task-row ${t.parentId?'subtask-row':''}"><button class="check ${t.done?'done':''}" data-action="toggle-task" data-id="${esc(t.id)}" aria-label="${t.done?'Mark incomplete':'Complete task'}" aria-pressed="${t.done}">${t.done?icon('check'):''}</button><div class="task-title ${t.done?'done':''}">${esc(t.title)}${t.priority===3?'<small class="priority-high">HIGH PRIORITY</small>':''}${t.date?`<small>${esc(t.date)}</small>`:''}</div><button class="text-button" data-v4-action="subtask" data-id="${esc(t.id)}" aria-label="Add checklist step">+</button><button class="text-button" data-action="edit-task" data-id="${esc(t.id)}">Edit</button><button class="icon-btn" data-action="focus-task" data-id="${esc(t.id)}" aria-label="Focus on this task">${icon('play')}</button><button class="icon-btn" data-action="delete" data-id="${esc(t.id)}" aria-label="Delete task">${icon('trash')}</button></div>`;}
function renderFocus(){
  const s=getSettings(),stats=summarize(records),t=timer(),currentMode=t?.mode||mode,ms=t?remaining(t):clockMode==='stopwatch'?0:minutes*60000;
  const tasks=all('task').filter(t=>!t.done&&(!t.date||t.date<=dayKey())).sort((a,b)=>a.updatedAt-b.updatedAt).slice(0,3);
  const live=creditElapsed(t)/60000;const goal=Math.min(100,(stats.todayMinutes+live)/s.dailyGoal*100);
  return goalHero(records,s,t,platform)+((native||window.regainDesktop)?'<details class=monitor-details><summary id=monitor-summary>Activity monitor · '+esc(currentActivity?.label||'Waiting for sample')+'</summary><div id=live-monitor>'+monitorCard(currentActivity,t,s,device,native)+'</div></details>':'')+`
  <div class="clock-picker segments" role="group" aria-label="Timer type">${[['countdown','Focus timer'],['pomodoro','Pomodoro'],['stopwatch','Stopwatch']].map(([k,l])=>`<button data-action="clock-mode" data-mode="${k}" class="${(t?.extensionMode||clockMode)===k?'selected':''}" ${t?'disabled':''}>${l}</button>`).join('')}</div><div class="focus-grid"><section class="card timer-card" aria-label="Focus timer"><div class="segments"><button data-action="mode-focus" class="${currentMode==='focus'?'selected':''}" ${t?'disabled':''}>Deep focus</button><button data-action="mode-break" class="${currentMode==='break'?'selected':''}" ${t?'disabled':''}>Take a break</button></div>

  <div class="timer-ring"><svg viewBox="0 0 100 100" aria-hidden="true"><circle class="ring-track" cx="50" cy="50" r="46"/><circle id="ring-progress" class="ring-progress" cx="50" cy="50" r="46" stroke-dasharray="289.026" stroke-dashoffset="${289.026*(1-(t?.clockMode==='stopwatch'?(ms%60000)/60000:ms/(t?.totalMs||minutes*60000)))}"/></svg><div class="timer-face"><div class="eyebrow" style="font-size:9px;margin-bottom:15px">${currentMode==='break'?'BREATHE. RESET.':'JUST THIS MOMENT'}</div><div class="timer-digits" id="timer-digits" role="timer" aria-label="Time remaining">${formatClock(ms,t?.clockMode==='stopwatch')}</div><div class="timer-caption" id="timer-caption">${t?(t.running?'IN PROGRESS':'PAUSED'):'READY WHEN YOU ARE'}</div></div></div>
  <input id="focus-label" class="timer-label" aria-label="What are you focusing on?" maxlength="120" placeholder="What are you working on?" value="${esc(t?.label||'')}" ${t?'disabled':''}>
  ${!t&&clockMode!=='stopwatch'?`<div class="presets">${(currentMode==='break'?[5,10,15]:[25,50,90]).map(n=>`<button data-action="preset" data-minutes="${n}" class="${minutes===n?'selected':''}">${n} min</button>`).join('')}<button data-action="custom-duration" class="${!(currentMode==='break'?[5,10,15]:[25,50,90]).includes(minutes)?'selected':''}">Custom</button></div>`:''}
  <div class="timer-actions"><button class="btn" ${t?.strict&&t?.running?'disabled':''} data-action="${t?(t.running?'pause':'resume'):'start'}">${icon(t?.running?'pause':'play')}${t?(t.running?'Pause session':'Continue session'):'Start '+(currentMode==='break'?'break':'focusing')}</button>${t?`<button class="btn secondary" ${t?.strict&&t?.running?'disabled':''} data-action="end">${icon('stop')} Finish</button>`:''}</div><p class="timer-foot">${t?.extensionMode==='pomodoro'?'Pomodoro · round '+(t.round||1)+' · '+(t.mode==='break'?'Rest and reset':'Build momentum'):t?.strict?'Strict focus · controls unlock at the deadline.':t?'Live across your connected devices.':'Small sessions. Meaningful progress.'}</p></section>
  <div class="right-stack">
  <section class="card"><div class="card-header"><h2>Up next</h2><button class="text-button" data-action="add-task">+ Add task</button></div>${tasks.length?tasks.map(taskRow).join(''):`<div class="empty">${icon('plan')}<br>A clear head starts with a small list.<br>Add your first task for today.</div>`}<button class="text-button" data-action="go-plan">Open planner ${icon('arrow')}</button></section></div></div>
  ${tuition.today()}${sessionBoundaries(t)}${photoStampJournalHTML(minutesOnStampDay(stampDay),stampDay,s.focusMinutes||60,{compact:true})}<div class="metric-row"><div class="card metric"><div class="metric-label">${icon('fire')} Current streak</div><div class="metric-value">${stats.streak} <span class="muted small">days</span></div><div class="metric-sub">A minute counts.</div></div><div class="card metric"><div class="metric-label">${icon('focus')} This week</div><div class="metric-value">${formatMinutes(stats.weekMinutes)}</div><div class="metric-sub">Time well spent.</div></div><div class="card metric"><div class="metric-label">${icon('check')} Sessions</div><div class="metric-value">${stats.sessions.length}</div><div class="metric-sub">Every effort adds up.</div></div></div><section class="card section-space sound-card"><div><span class="eyebrow">YOUR FOCUS SPACE</span><h2>Background sounds</h2></div><select id="sound-scene" aria-label="Sound scene"><option value="rain" ${getSettings().soundScene!=='brown'?'selected':''}>Soft rain</option><option value="brown" ${getSettings().soundScene==='brown'?'selected':''}>Brown noise</option></select><label class="sound-volume">Volume<input id="sound-volume" type="range" min="0" max="100" value="${getSettings().soundVolume??25}"></label><button class="btn secondary" data-action="sound-toggle">${sounds.playing?'Pause sound':'Play sound'}</button></section><section class="card section-space milestone-preview"><div><div class="eyebrow">EVERY SESSION COUNTS</div><h2>Your next milestone</h2><p>${formatMinutes(stats.totalMinutes)} focused · ${stats.streak} day streak</p></div><img src="media/badge-gold.webp" alt="Gold focus milestone" width="82" height="82"></section>`;
}
function renderPlanBase(){
  const schedules=all('schedule').filter(s=>s.kind!=='tuition').sort((a,b)=>a.time.localeCompare(b.time));
  const fmt=getSettings().timeFormat||'12h';
  return `<div class="routine-picker inline-row"><span class="eyebrow">QUICK ROUTINE</span>${Object.keys(ROUTINES).map(k=>`<button class="btn secondary" data-v4-action="routine" data-routine="${k}">${k==='jee'?'JEE':k==='gtu'?'GTU':'School'}</button>`).join('')}</div>`+heading('Schedule your day.','Coaching classes, FR05 timetable, and recurring study blocks.','PLANNER · SCHEDULE')+`<section class="card"><div class="card-header"><h2>Focus schedule</h2><div class="inline-row"><div class="time-format-switch" role="group" aria-label="Schedule time format"><button type="button" class="${fmt==='12h'?'selected':''}" data-action="time-format" data-format="12h">12h</button><button type="button" class="${fmt==='24h'?'selected':''}" data-action="time-format" data-format="24h">24h</button></div><button class="text-button" data-action="add-schedule">+ Schedule</button>${all('schedule').length?'<button class="text-button danger" data-action="delete-all-schedules">Delete all</button>':''}</div></div>${schedules.length?schedules.map(s=>`<div class="schedule-row"><span class="schedule-time">${esc(formatTimeDisplay(s.time,fmt))}</span><div class="schedule-detail"><strong>${esc(s.title)}</strong><small>${s.minutes} min · ${s.days.map(d=>['Sun','Mon','Tue','Wed','Thu','Fri','Sat'][d]).join(', ')}</small></div><button class="text-button" data-action="edit-schedule" data-id="${s.id}">Edit</button><button class="switch ${s.enabled?'on':''}" data-action="toggle-schedule" data-id="${s.id}" aria-label="${s.enabled?'Disable':'Enable'} schedule" aria-pressed="${s.enabled}"></button><button class="icon-btn" data-action="delete" data-id="${s.id}" aria-label="Delete schedule">${icon('trash')}</button></div>`).join(''):'<div class="empty">A regular time makes starting easier.<br>Set a morning or evening focus window.</div>'}<p class="footer-note">Times follow each device’s local timezone. On Android, selected apps are blocked during enabled focus windows when the blocking permission is on.</p></section>`;
}
function renderPlan(){
 const subtabs=`<div class="segments subtab-bar"><button class="${planTab==='schedule'?'selected':''}" data-subtab="plan:schedule">Schedule</button><button class="${planTab==='todo'?'selected':''}" data-subtab="plan:todo">To-Do &amp; AI</button><button class="${planTab==='syllabus'?'selected':''}" data-subtab="plan:syllabus">JEE Syllabus</button></div>`;
 if(planTab==='syllabus')return subtabs+syllabus.cardHTML();
 if(planTab==='todo')return subtabs+todoAI.cardHTML();
 return subtabs+timetable.card()+tuition.today()+tuition.planner()+renderPlanBase();
}
function renderFocusHistory(){
  const s=summarize(records),max=Math.max(30,...s.days.map(d=>d.minutes));
  const sessions=[...s.sessions].sort((a,b)=>b.endedAt-a.endedAt).slice(0,30);
  return heading('Look how far you’re going.','Your effort, recorded one session at a time.','YOUR PROGRESS')+`<div class="metric-row" style="margin:0 0 24px"><div class="card metric"><div class="metric-label">All-time focus</div><div class="metric-value">${formatMinutes(s.totalMinutes)}</div></div><div class="card metric"><div class="metric-label">Current streak</div><div class="metric-value">${s.streak} days</div></div><div class="card metric"><div class="metric-label">Focus sessions</div><div class="metric-value">${s.sessions.length}</div></div></div><div class="two-col"><section class="card"><div class="card-header"><h2>The last seven days</h2><span class="green small">${formatMinutes(s.weekMinutes)}</span></div><div class="chart" aria-label="Daily focus minutes">${s.days.map(d=>`<div class="chart-col"><b>${Math.floor(d.minutes)}m</b><div class="chart-bar" style="height:${d.minutes/max*145}px" title="${d.key}: ${Math.floor(d.minutes)} minutes"></div><span>${d.label}</span></div>`).join('')}</div></section><section class="card"><h2>Milestones</h2><div class="badge-grid">${[1,5,10,25,50,100].map(h=>`<div class="badge ${s.totalMinutes<h*60?'locked':''}"><img src="media/badge-${h>=25?'gold':h>=5?'silver':'bronze'}.webp" width="56" height="56" alt=""><strong>${h}h</strong><span>${s.totalMinutes>=h*60?'EARNED':'OF FOCUS'}</span></div>`).join('')}</div></section></div><section class="card section-space"><div class="card-header"><h2>Your focus history</h2><span class="muted small">Latest 30 sessions</span></div>${sessions.length?sessions.map(r=>`<div class="session-row"><span class="session-icon">${icon('focus')}</span><div class="session-info"><strong>${esc(r.label)}</strong><small>${new Date(r.endedAt).toLocaleString(undefined,{month:'short',day:'numeric',hour:'2-digit',minute:'2-digit'})} · ${r.completed?'Completed':'Finished early'}</small></div><span class="green">${formatMinutes(r.durationMs/60000)}</span><button class="icon-btn" data-action="delete" data-id="${r.id}" aria-label="Delete session">${icon('trash')}</button></div>`).join(''):'<div class="empty">Your first session belongs here. Start small.</div>'}</section>`;
}
let stampDay=todayStampKey();
function minutesOnStampDay(dk){return Math.round(all('session').filter(x=>x.mode==='focus'&&dayKey(new Date(x.endedAt))===dk).reduce((sum,x)=>sum+(x.durationMs||0),0)/60000);}
let globalLeaderboardUsers=[],lastGlobalLbAt=0;
async function refreshGlobalLeaderboard(){
 if(Date.now()-lastGlobalLbAt<10000)return;
 lastGlobalLbAt=Date.now();
 try{
  const s=summarize(records),d=buildLeaderboardData(records,7);
  const res=await publishAndFetchGlobalLeaderboard({
   uid:user?.uid||'',
   name:(getSettings().name||googleProfile(user)?.displayName||'Student').slice(0,60),
   totalMinutes:Math.round(s.totalMinutes),
   distractMinutes:Math.round(d.totalDistractMs/60000),
   weekMinutes:Math.round(s.weekMinutes),
   streak:s.streak,
   focusScore:d.focusScore
  });
  globalLeaderboardUsers=res.users||[];
  if(view==='insights'&&activityTab==='leaderboard')safeRender();
 }catch{}
}
function renderInsights(){
 const subtabs=`<div class="segments subtab-bar"><button class="${activityTab==='overview'?'selected':''}" data-subtab="activity:overview">Activity</button><button class="${activityTab==='leaderboard'?'selected':''}" data-subtab="activity:leaderboard">Leaderboard</button></div>`;
 if(activityTab==='leaderboard'){
  refreshGlobalLeaderboard();
  const s=summarize(records),d=buildLeaderboardData(records,7);
  const fallback=[{name:getSettings().name||'You',totalMinutes:Math.round(s.totalMinutes),distractMinutes:Math.round(d.totalDistractMs/60000),streak:s.streak,focusScore:d.focusScore,isSelf:true}];
  return subtabs+leaderboardHTML(records,7,globalLeaderboardUsers.length?globalLeaderboardUsers:fallback);
 }
 return subtabs+reportView(records,reportRange,reportSource)+desktop.tracking()+`<details class="card section-space"><summary>Device categories and corrections</summary>${suite.tracking()}</details>`;
}
function renderInsightsOld(){return heading('One day. Every device.','Understand your time, then give the next hour a purpose.','SMART TRACKING')+suite.tracking()+desktop.tracking()+renderFocusHistory();}
function permissionState(){try{return JSON.parse(native?.getStatus()||'{}');}catch{return {};}}
function renderBlocksBase(){
  const selected=all('block');const status=permissionState();
  return heading('Let the distractions wait.','Choose the Android apps you want to step away from.','APP BLOCKING',`<span class="platform-chip">${platform}</span>`)+`<div class="two-col"><section class="card"><div class="card-header"><h2>Your block list</h2><button class="text-button" data-action="choose-apps">+ Add apps</button></div>${selected.length?selected.map(b=>`<div class="block-row"><span class="app-letter">${esc(b.title[0].toUpperCase())}</span><div class="block-detail"><strong>${esc(b.title)}</strong><small>${esc(b.packageName)}${b.dailyMinutes?` · ${b.dailyMinutes} min/day`:""}</small><button class="text-button" data-suite="app-limit" data-id="${b.id}">Daily allowance</button></div><button class="switch ${b.enabled?'on':''}" data-action="toggle-block" data-id="${b.id}" aria-label="${b.enabled?'Disable':'Enable'} ${esc(b.title)} blocking" aria-pressed="${b.enabled}"></button><button class="icon-btn" data-action="delete" data-id="${b.id}" aria-label="Remove app">${icon('trash')}</button></div>`).join(''):'<div class="empty">Add distracting apps to your list.<br>They are blocked only during a running focus timer or a scheduled focus window.</div>'}</section><section class="card"><h2>Permission, on your terms.</h2>${native?`<p class="muted small">Blocking checks the active app and, for Shorts/Reels rules, visible view IDs in YouTube and Instagram. No screen content, messages, or passwords are uploaded.</p><div class="note ${status.accessibility?'':'warn'}">${status.accessibility?'App blocking permission is enabled.':'Enable Regain Dhyan in Android Accessibility settings to turn on app blocking.'}</div><button class="btn wide" data-action="accessibility">${icon('blocks')} Open blocking permission</button><p class="footer-note">You can turn it off in Android Settings at any time. Some phones ask you to allow restricted settings for apps you install yourself.</p>`:`<div class="note">This companion syncs your Android block list. Blocking other Windows programs is not included.</div><p class="muted small">Open the Android app to grant the blocking permission. Your focus timer and scheduled windows will use the same selected apps.</p>`}<div class="note">Phone, emergency calling, system settings, and the home screen remain available. Blocking does not prevent uninstalling this app.</div></section></div>`;
}
function renderBlocks(){return renderBlocksBase()+suite.controls();}
function renderSettings(){
 const s=getSettings(),p=suite.policy(),status=permissionState(),fmt=s.timeFormat||'12h',trans=s.pageTransition||'spring',frost=Number.isFinite(Number(s.glassFrost))?Number(s.glassFrost):60;
 let localKey=localStorage.getItem('regain.localAiKey')||'',localModel=localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL;
 if(native){try{const ns=JSON.parse(native.getAIStatus()||'{}');if(ns.model)localModel=ns.model;}catch{}}
 const themeChoices=[['dark','Dark'],['light','Light'],['bw','Black & White'],['system','System']];
 const stats=summarize(records);
 const stampsCount=totalPhotoStampCount();
 const themeLabel=p.theme==='bw'?'Black OLED':p.theme==='dark'?'Dark':p.theme==='light'?'Light':'System';

 if(settingsFolder){
  const backBtn=`<div style="margin-bottom:14px"><button type="button" class="btn secondary" data-action="settings-back">← All Settings Folders</button></div>`;
  let body='';
  if(settingsFolder==='appearance'){
   body=`<section class="card depth-card settings-section settings-folder-panel"><h2>Appearance &amp; Motion</h2><form id="preferences"><div class="form-field"><label>Theme</label><div class="theme-pills" role="group" aria-label="Theme">${themeChoices.map(([k,l])=>`<button type="button" class="theme-pill ${p.theme===k?'selected':''}" data-action="set-theme" data-theme="${k}" aria-pressed="${p.theme===k}">${l}</button>`).join('')}</div><input type="hidden" id="pref-theme" value="${esc(p.theme)}"></div>${wallpaperPickerHTML()}<div class="form-field"><label for="page-transition">Page transition</label><select id="page-transition" name="pageTransition"><option value="spring" ${trans==='spring'?'selected':''}>Spring slide</option><option value="fade" ${trans==='fade'?'selected':''}>Fade scale</option><option value="none" ${trans==='none'?'selected':''}>Instant (off)</option></select></div><div class="form-field"><label for="glass-frost">Hero &amp; dock glass frost (${frost}%)</label><input id="glass-frost" type="range" min="0" max="100" step="5" value="${frost}"></div><div class="setting-line"><div><strong>Hide Android status bar</strong><small>A cleaner screen without the time and battery bar.</small></div><input type="checkbox" id="hide-status" ${s.hideStatusBar?'checked':''} aria-label="Hide Android status bar"></div><input type="hidden" id="profile-name" value="${esc(s.name)}"><input type="hidden" id="batch-code" value="${esc(s.batchCode||'FR05')}"><input type="hidden" id="time-format" value="${esc(fmt)}"><input type="hidden" id="daily-goal" value="${s.dailyGoal}"><input type="hidden" id="default-focus" value="${s.focusMinutes}"><input type="hidden" id="default-break" value="${s.breakMinutes}"><input type="hidden" id="long-break" value="${s.longBreakMinutes||15}"><input type="hidden" id="pomo-rounds" value="${s.rounds||4}"><input type="checkbox" id="auto-round" hidden ${s.autoNextRound?'checked':''}><input type="checkbox" id="show-test-chapter" hidden ${s.showTestChapterTag!==false?'checked':''}><div class="inline-row"><button type="submit" class="btn">Save appearance</button><button type="button" class="btn secondary" data-action="replay-intro">Replay welcome transition</button></div></form></section>`;
  }else if(settingsFolder==='study'){
   body=`<section class="card depth-card settings-section settings-folder-panel"><h2>Study Rhythm &amp; Timers</h2><form id="preferences"><input type="hidden" id="pref-theme" value="${esc(p.theme)}"><input type="hidden" id="page-transition" value="${esc(trans)}"><input type="hidden" id="glass-frost" value="${frost}"><input type="checkbox" id="hide-status" hidden ${s.hideStatusBar?'checked':''}><div class="form-row"><div class="form-field"><label for="profile-name">Your name</label><input id="profile-name" value="${esc(s.name)}" maxlength="60" required></div><div class="form-field"><label for="batch-code">Timetable batch</label><input id="batch-code" value="${esc(s.batchCode||'FR05')}" maxlength="30" placeholder="FR05" required></div></div><div class="form-field"><label for="time-format">Schedule clock</label><select id="time-format" name="timeFormat"><option value="12h" ${fmt==='12h'?'selected':''}>12-hour (AM/PM)</option><option value="24h" ${fmt==='24h'?'selected':''}>24-hour (00:00–23:59)</option></select></div><div class="form-row"><div class="form-field"><label for="daily-goal">Daily goal · minutes</label><input id="daily-goal" type="number" min="1" max="1440" value="${s.dailyGoal}" required></div><div class="form-field"><label for="default-focus">Focus · minutes</label><input id="default-focus" type="number" min="1" max="1440" value="${s.focusMinutes}" required></div><div class="form-field"><label for="default-break">Break · minutes</label><input id="default-break" type="number" min="1" max="1440" value="${s.breakMinutes}" required></div></div><div class="form-row"><label>Long break · min<input id="long-break" type="number" min="1" max="1440" value="${s.longBreakMinutes||15}" required></label><label>Rounds<input id="pomo-rounds" type="number" min="1" max="12" value="${s.rounds||4}" required></label></div><label class="setting-line">Start next focus round automatically<input id="auto-round" type="checkbox" ${s.autoNextRound?'checked':''}></label><label class="setting-line"><span>Show chapter &amp; source during JEE tests<small>Turn off for realistic exam simulation.</small></span><input type="checkbox" id="show-test-chapter" ${s.showTestChapterTag!==false?'checked':''}></label>${native?`<button type="button" class="btn secondary" data-action="notifications">Enable timer notifications</button>`:''}<button type="submit" class="btn">Save study rhythm</button></form></section>`;
  }else if(settingsFolder==='stamps'){
   body=`<div class="settings-folder-panel">${photoStampJournalHTML(minutesOnStampDay(stampDay),stampDay,s.focusMinutes||60)}</div>`;
  }else if(settingsFolder==='blocking'){
   body=`<div class="settings-folder-panel"><section class="card depth-card settings-section"><div class="card-header"><h2>BYOK · Gemini AI &amp; model</h2><span class="platform-chip">${localKey||native?'BYOK Ready':'Free BYOK'}</span></div><p>Use your own free Gemini API key to classify unknown apps &amp; parse coaching PDFs directly on your device.</p>${BYOK_GUIDE_HTML}<form id="local-ai-form"><div class="form-field"><label for="local-ai-key">Gemini API key</label><input id="local-ai-key" name="key" type="password" autocomplete="new-password" maxlength="512" placeholder="${localKey?'Key saved · paste to replace':'Paste your Gemini API key'}"></div><div class="form-field"><label for="local-ai-model">Gemini model</label>${modelSelectHTML('model',localModel,'local-ai-model')}</div><label class="setting-line"><span>Auto-check apps with Gemini AI<small>Automatically classifies entertainment, study &amp; work.</small></span><input type="checkbox" name="aiEnabled" ${p.aiEnabled?'checked':''}></label><div class="inline-row"><button type="submit" class="btn">Save AI &amp; auto-check</button>${localKey?'<button type="button" class="btn ghost" data-action="clear-local-ai">Clear key</button>':''}</div></form></section><section class="card section-space v4-auto-panel"><strong>Activity-aware focus</strong><p>Unknown or distracting activity pauses eligible timers.</p><label class="setting-line">Automatic study timing<input type="checkbox" id="v4-auto-study" ${s.autoStudyEnabled?'checked':''}></label>${(window.regainDesktop||native)?'<button class="btn secondary" data-v4-action="claim-controller">Use this device as controller</button><button class="btn ghost" data-v4-action="auto-override">Manual override · 15 min</button>':''}</section><details class="card section-space" open><summary>App blocking &amp; advanced boundaries</summary>${renderBlocks()}</details></div>`;
  }else if(settingsFolder==='account'){
   body=`<div class="settings-folder-panel"><section class="card depth-card settings-section"><div class="card-header"><h2>${icon('cloud')} Google &amp; device sync</h2><span class="platform-chip">${esc(config.projectId)}</span></div>${isGoogleUser(user)?`<div class="note"><strong>${esc(googleProfile(user)?.displayName)}</strong><br><span class="small">${esc(googleProfile(user)?.email)} · Signed in with Google</span></div><div class="inline-row"><button class="btn secondary" data-action="google-signout">Sign out of Google</button><button class="btn ghost" data-action="retry-cloud">Retry sync</button></div>`:`<p>Sign in with Google or use QR pairing.</p><div class="inline-row"><button class="btn google-btn" data-action="google-signin">${googleIconSVG()}<span>Sign in with Google</span></button><button class="btn secondary" data-action="retry-cloud" ${!cloudEnabled?'disabled':''}>Retry sync</button></div>`}<div class="setting-line"><div><strong>Sync with my devices</strong><small>${isGoogleUser(user)?'Shared Google account space.':'Private device identity.'}</small></div><button class="switch ${cloudEnabled?'on':''}" data-action="toggle-cloud" aria-label="Enable private cloud sync" aria-pressed="${cloudEnabled}"></button></div>${cloudError?`<div class="note warn">${esc(cloudError)}</div>`:''}<label class="mt">Private space ID<input readonly value="${esc(spaceId||'Connect sync first')}"></label><div id="cloud-message" class="inline-status" role="status">${esc(syncMessage)}</div></section><section class="card depth-card settings-section" id="device-link-panel"></section>${desktop.settings()}<section class="card depth-card settings-section"><h2>Keep a copy</h2><div class="inline-row"><button class="btn secondary" data-action="export">${icon('download')} Export backup</button><button class="btn ghost" data-action="import">Import backup</button></div><input id="backup-file" type="file" accept="application/json,.json" class="hidden"></section></div>`;
  }else if(settingsFolder==='about'){
   body=`<div class="settings-folder-panel"><section class="card depth-card settings-section"><h2>On this device</h2><p>${esc(platform)} · ReAura 5.0<br>Android package: <code>com.dhyan.regain.v4</code></p>${status.classic?'<button class="btn secondary" data-suite="original">Open original Regain</button>':''}</section><section class="card depth-card settings-section"><h2>About Me</h2><p class="muted small">Built by Dhyan Patel</p><div class="inline-row"><a class="btn secondary" href="https://instagram.com/dhyan._patel_" target="_blank" rel="noopener">Instagram · @dhyan._patel_</a><a class="btn secondary" href="https://github.com/Dhyan2404/ReAura" target="_blank" rel="noopener">GitHub · Dhyan2404/ReAura</a></div></section></div>`;
  }
  return heading('A space that feels like yours.','No accounts to create. Your devices, quietly connected.','SETTINGS') + backBtn + body;
 }

 const folders=[
  ['settings','Appearance & Motion',`${themeLabel} · Tactile depth · Intro replay`,'appearance'],
  ['clock','Study Rhythm & Timers',`Batch ${esc(s.batchCode||'FR05')} · Goal ${s.dailyGoal}m · ${fmt}`,'study'],
  ['fire','Study Photo Stamps',`${stampsCount} photo stamps · Camera proof`,'stamps'],
  ['blocks','Blocking & AI Privacy',`App guardrails · ${localKey||native?'AI ready':'BYOK AI'}`,'blocking'],
  ['cloud','Account, Sync & Backups',isGoogleUser(user)?(googleProfile(user)?.displayName||'Google connected'):(ready?'Cloud paired':'Local device · QR pair'),'account'],
  ['arrow','About Me & Device Info',`${esc(platform)} · ReAura 5.0 · @dhyan._patel_`,'about']
 ];
 return heading('A space that feels like yours.','Tap a folder to customize your workspace.','SETTINGS · FOLDERS')+`<div class="settings-folder-grid">${folders.map(([ico,title,sub,k])=>`<button type="button" class="card depth-card settings-folder-tile" data-action="settings-folder" data-folder="${k}"><span class="settings-folder-ico">${icon(ico)}</span><div style="flex:1;min-width:0"><strong style="display:block;font-size:16px">${title}</strong><small class="muted">${sub}</small></div><span class="muted" style="font-size:20px">›</span></button>`).join('')}</div>`;
}
let lastRenderedView='';
function render(){
 suite.applyTheme();
 applyWebBackground(suite.policy().theme);
 const frost=Number.isFinite(Number(getSettings().glassFrost))?Number(getSettings().glassFrost):60;
 document.documentElement.style.setProperty('--dh-glass-blur',`${Math.round(frost*0.28)}px`);
 if(!NAV.some(([k])=>k===view)&&view!=='blocks')view='focus';
 const nav=NAV.map(([k,l])=>`<a class="nav-item ${view===k?'active':''}" href="#${k}" ${view===k?'aria-current="page"':''}>${icon(k)}<span>${l}</span></a>`).join('');$('#side-nav').innerHTML=nav;$('#bottom-nav').innerHTML=nav;
 $('#main').innerHTML=({focus:renderFocus,plan:renderPlan,insights:renderInsights,blocks:renderBlocks,settings:renderSettings,medals:()=>{return photoStampJournalHTML(minutesOnStampDay(stampDay),stampDay,getSettings().focusMinutes||60)+medalView(records);}}[view])();if(view==='settings'&&settingsFolder==='account')linkUI.mount($('#device-link-panel'));else linkUI.stop();updateChip();deferredRender=false;
 if(lastRenderedView&&lastRenderedView!==view){
  const prevIdx=NAV.findIndex(([k])=>k===lastRenderedView),nextIdx=NAV.findIndex(([k])=>k===view);
  animateViewTransition($('#main'),{style:getSettings().pageTransition||'spring',direction:nextIdx>=prevIdx?1:-1});
 }
 lastRenderedView=view;
}
function safeRender(){if(linkUI.active||['INPUT','TEXTAREA','SELECT'].includes(document.activeElement?.tagName)||$('#modal').open){deferredRender=true;return;}render();}
function go(v){if(location.hash===`#${v}`){view=v;render();}else location.hash=v;}
function showModal(title,body,footer=''){ $('#modal-content').innerHTML=`<div class="modal-top"><h2>${title}</h2><button class="icon-btn" data-action="close-modal" aria-label="Close">${icon('close')}</button></div>${body}${footer}`;$('#modal').showModal(); }
function closeModal(){ $('#modal').close();if(deferredRender)render(); }
function start(label){if(timer())return toast('Finish the current session before starting another.');const t=makeTimer(minutes,label||$('#focus-label')?.value|| (mode==='break'?'Rest and reset':'Deep focus'),mode,device);t.blockedApps=sessionPackages||all('block').filter(b=>b.enabled).map(b=>b.packageName);t.tag=$('#session-tag')?.value||'Self study';t.extensionMode=clockMode;t.round=1;t.rootId=t.id;t.pomodoro=pomodoroOptions(getSettings());if(clockMode==='stopwatch'){t.clockMode='stopwatch';t.totalMs=86400000;t.remainingMs=0;t.endsAt=0;t.elapsedMs=0;t.runningSince=t.startedAt;}t.strict=clockMode!=='stopwatch'&&mode==='focus'&&suite.policy().strictDefault;sounds.chime('start');put('control_timer',{type:'control',timer:t});render();}
function finish(completed=false){const t=timer();if(!t||finishing)return;if(!completed&&t.strict&&t.running&&t.endsAt>clockNow())return toast('This strict session stays active until the timer ends.');finishing=true;const phase=completed?phaseTransition(t,getSettings()):null,s=phase?.session||sessionFrom(t,completed);if(s.durationMs>1000){put(`session_${t.id}`,s);lastGlobalLbAt=0;refreshGlobalLeaderboard();}put('control_timer',{type:'control',timer:phase?.next||null,...(completed?{transitionFrom:t.id}:{})});finishing=false;render();if(t.mode==='focus'&&s.durationMs>1000){sounds.chime();const st=summarize(records),goalComplete=(st.todayMinutes)>=(getSettings().dailyGoal||120);requestAnimationFrame(()=>playAshToGoalEffect({durationMinutes:Math.max(1,Math.round(s.durationMs/60000)),goalComplete}));}if(completed){toast(phase?.next?(phase.next.mode==='break'?'Focus complete. Your break has started.':'Break complete. Continue your next round when ready.'):'Session complete.');window.regainDesktop?.notify('Session complete',t.label);}}

function exportBackup(){const data=JSON.stringify({version:VERSION,exportedAt:new Date().toISOString(),records:Object.values(records).filter(r=>!r.deleted&&r.type!=='control')},null,2);const name=`Regain-Dhyan-backup-${dayKey()}.json`;if(native){native.exportBackup(name,data);}else if(window.regainDesktop){window.regainDesktop.exportBackup(name,data).then(saved=>{if(saved)toast('Backup saved.');});}else{const u=URL.createObjectURL(new Blob([data],{type:'application/json'}));const a=document.createElement('a');a.href=u;a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(u),3000);}}
function addScheduleModal(existing=null){const fmt=getSettings().timeFormat||'12h';const daysSet=new Set(existing?.days||[1,2,3,4,5]);showModal(existing?'Edit focus window':'Make time for focus',`<form id="schedule-form"><input type="hidden" id="schedule-id" value="${esc(existing?.id||'')}"><div class="form-field"><label for="schedule-title">Session name</label><input id="schedule-title" maxlength="120" placeholder="Evening study" value="${esc(existing?.title||'')}" required></div><div class="form-row"><div class="form-field"><label for="schedule-time">Start time</label>${timePickerHTML({id:'schedule-time',name:'time',value:existing?.time||'18:00',format:fmt,label:'Start time'})}</div><div class="form-field"><label for="schedule-duration">Minutes</label><input id="schedule-duration" type="number" min="1" max="1440" value="${existing?.minutes||50}" required></div></div><label class="mt">Repeat on</label><div class="weekday-picker">${['S','M','T','W','T','F','S'].map((d,i)=>`<button type="button" data-action="weekday" data-day="${i}" class="${daysSet.has(i)?'selected':''}" aria-label="${['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'][i]}" aria-pressed="${daysSet.has(i)}">${d}</button>`).join('')}</div><button type="submit" class="btn wide">Save focus window</button></form>`);}
function appsModal(){
 if(native){try{appList=JSON.parse(native.listApps());}catch{appList=[];}}
 if(!appList.length)appList=[{title:'Instagram',packageName:'com.instagram.android'},{title:'YouTube',packageName:'com.google.android.youtube'},{title:'Facebook',packageName:'com.facebook.katana'},{title:'Snapchat',packageName:'com.snapchat.android'},{title:'Chrome',packageName:'com.android.chrome'}];
 showModal('Choose Android apps',`<input id="app-search" placeholder="Search apps" aria-label="Search apps"><div id="app-options"></div><details><summary>Add by package name</summary><form id="manual-block"><label for="block-name">App name</label><input id="block-name" maxlength="120" required><label class="mt" for="block-package">Android package</label><input id="block-package" placeholder="com.example.app" pattern="[a-zA-Z0-9_.]+" maxlength="200" required><button class="btn mt" type="submit">Add app</button></form></details>`);appSearch='';renderAppOptions();
}
function renderAppOptions(){const selected=new Set(all('block').map(b=>b.packageName));$('#app-options').innerHTML=appList.filter(a=>(a.title+' '+a.packageName).toLowerCase().includes(appSearch)).slice(0,100).map(a=>`<div class="block-row"><span class="app-letter">${esc(a.title[0]?.toUpperCase()||'A')}</span><div class="block-detail"><strong>${esc(a.title)}</strong><small>${esc(a.packageName)}</small></div><button class="btn secondary" data-action="add-block" data-package="${esc(a.packageName)}" data-title="${esc(a.title)}" ${selected.has(a.packageName)?'disabled':''}>${selected.has(a.packageName)?'Added':'Add'}</button></div>`).join('');}
function addBlock(packageName,title){if(packageName==='com.dhyan.regain'||packageName==='com.android.settings')return toast('This app needs to remain available.');const exists=all('block').find(b=>b.packageName===packageName);if(!exists)put('block_'+uid(),{type:'block',packageName,title,enabled:true});toast('Added to your block list.');}
document.addEventListener('click',async e=>{
 const el=e.target.closest('[data-action]');if(!el||el.disabled)return;const a=el.dataset.action,id=el.dataset.id;
 try{
 if(a==='clock-mode'){clockMode=el.dataset.mode||el.dataset.clock;mode='focus';minutes=getSettings().focusMinutes;render();}else if(a==='sound-toggle'){if(sounds.playing)sounds.stop();else await sounds.play($('#sound-scene').value,Number($('#sound-volume').value)/100);render();}else if(a==='start')start();else if(a==='pause'){autoDecision={};put('control_timer',{type:'control',timer:pauseTimer(timer())});render();}else if(a==='resume'){put('control_timer',{type:'control',timer:resumeTimer(timer())});render();}
 else if(a==='end'){showModal('Finish this session?',`<p class="muted small">The time you have focused so far will be saved to your history.</p>`,`<div class="modal-actions"><button class="btn ghost" data-action="close-modal">Keep going</button><button class="btn" data-action="confirm-end">Save & finish</button></div>`);}
 else if(a==='confirm-end'){closeModal();finish();}
 else if(a==='mode-focus'||a==='mode-break'){mode=a==='mode-focus'?'focus':'break';minutes=mode==='focus'?getSettings().focusMinutes:getSettings().breakMinutes;render();}
 else if(a==='preset'){minutes=Number(el.dataset.minutes);render();}
 else if(a==='custom-duration')showModal('Your own pace',`<form id="custom-timer"><label for="custom-minutes">Minutes · 1 to 1440</label><input id="custom-minutes" type="number" min="1" max="1440" value="${minutes}" required><button class="btn wide mt">Set duration</button></form>`);
 else if(a==='close-modal')closeModal();
 else if(a==='toggle-task'){put(id,{...records[id],done:!records[id].done});render();}
 else if(a==='delete'){const r=records[id];showModal('Remove this item?',`<p class="muted small">${esc(r.title||r.label||'This item')} will also be removed from your other connected device.</p>`,`<div class="modal-actions"><button class="btn ghost" data-action="close-modal">Cancel</button><button class="btn danger" data-action="confirm-delete" data-id="${id}">Remove</button></div>`);}
 else if(a==='confirm-delete'){closeModal();remove(id);}
 else if(a==='edit-task')showModal('Edit task',`<form id="edit-task-form"><input type="hidden" name="id" value="${esc(id)}"><label>Task<input name="title" maxlength="200" value="${esc(records[id].title)}" required></label><label class="mt">Date<input name="date" type="date" value="${esc(records[id].date)}"></label><button class="btn mt">Save changes</button></form>`);
 else if(a==='add-task')showModal('One clear intention',`<form id="new-task"><label for="new-task-title">Task</label><input id="new-task-title" maxlength="200" placeholder="What would you like to finish?" required><label class="mt" for="new-task-date">Date</label><input id="new-task-date" type="date" value="${dayKey()}"><button class="btn wide mt">Add to my planner</button></form>`);
 else if(a==='focus-task'){if(timer())return toast('A session is already running.');mode='focus';minutes=getSettings().focusMinutes;start(records[id].title);go('focus');}
 else if(a==='go-plan')go('plan');
 else if(a==='goal')showModal('Set a daily intention',`<form id="goal-form"><label for="goal-value">Minutes of focus per day</label><input id="goal-value" type="number" min="1" max="1440" value="${getSettings().dailyGoal}" required><button class="btn wide mt">Save intention</button></form>`);
 else if(a==='filter-task'){taskFilter=el.dataset.filter;render();}
 else if(a==='add-schedule')addScheduleModal();
 else if(a==='delete-all-schedules'){const list=all('schedule');if(!list.length)return;showModal('Delete all schedules?',`<p class="muted small">Remove all ${list.length} saved schedules and timetable blocks?</p>`,`<div class="modal-actions"><button class="btn ghost" data-action="close-modal">Cancel</button><button class="btn danger" data-action="confirm-delete-all-schedules">Delete all</button></div>`);}
 else if(a==='confirm-delete-all-schedules'){closeModal();for(const s of all('schedule'))put(s.id,{...s,deleted:true});render();toast('All schedules deleted.');}
 else if(a==='edit-schedule')addScheduleModal(records[id]);
 else if(a==='time-format'){setTimeFormat(el.dataset.format);render();}
 else if(a==='set-theme'){suite.setPolicy({theme:el.dataset.theme});toast('Theme updated.');}
 else if(a==='set-bg-preset'){setBgPreset(el.dataset.bg);applyWebBackground(suite.policy().theme);render();toast('Background updated.');}
 else if(a==='pick-custom-bg'){$('#custom-bg-input')?.click();}
 else if(a==='settings-folder'){settingsFolder=el.dataset.folder||'';render();}
 else if(a==='settings-back'){settingsFolder='';render();}
 else if(a==='stamp-prev-day'){stampDay=shiftStampDayKey(stampDay,-1);render();}
 else if(a==='stamp-next-day'){const nxt=shiftStampDayKey(stampDay,1);if(nxt<=todayStampKey()){stampDay=nxt;render();}}
 else if(a==='stamp-take-photo'){$('#stamp-camera-input')?.click();}
 else if(a==='stamp-pick-photo'){$('#stamp-gallery-input')?.click();}
 else if(a==='stamp-delete-photo'){removePhotoStamp(el.dataset.day||stampDay,id);render();toast('Photo stamp removed.');}
 else if(a==='stamp-play-seal'){playStampAnimation(el);}
 else if(a==='refresh-leaderboard'){lastGlobalLbAt=0;await refreshGlobalLeaderboard();toast('Global leaderboard updated via ntfy + textdb.');}
 else if(a==='clear-local-ai'){localStorage.removeItem('regain.localAiKey');if(native?.saveAIKey)native.saveAIKey('',localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL);render();toast('Saved Gemini key removed.');}
 else if(a==='weekday'){el.classList.toggle('selected');el.setAttribute('aria-pressed',el.classList.contains('selected'));}
 else if(a==='toggle-schedule'||a==='toggle-block'){put(id,{...records[id],enabled:!records[id].enabled});render();}
 else if(a==='choose-apps')appsModal();
 else if(a==='add-block'){addBlock(el.dataset.package,el.dataset.title);renderAppOptions();deferredRender=true;}
 else if(a==='accessibility')native?.openAccessibility();else if(a==='notifications')native?.requestNotifications();
 else if(a==='export')exportBackup();else if(a==='import')$('#backup-file').click();
 else if(a==='toggle-cloud'){
   cloudEnabled=!cloudEnabled;localStorage.setItem('regain.cloudEnabled',String(cloudEnabled));syncNative();
   if(!cloudEnabled){generation++;ready=false;unsubscribe?.();memberUnsubscribe?.();unsubscribe=null;memberUnsubscribe=null;cloudError='';syncState='local';render();}
   else{await initCloud();safeRender();}
 }else if(a==='retry-cloud'){await retryCloud(true);safeRender();}
 else if(a==='google-signin'){await handleGoogleSignIn();}
 else if(a==='google-signout'){
  cloudEnabled=false;localStorage.setItem('regain.cloudEnabled','false');
  if(auth)await signOut(auth);
  generation++;spaceId=null;ready=false;unsubscribe?.();memberUnsubscribe?.();unsubscribe=null;memberUnsubscribe=null;linkedDevices=[];syncState='local';cloudError='';loadLocal('guest');syncNative();render();toast('Signed out of Google. Using local device storage.');
 }
 else if(a==='create-pairing'){
   if(!ready||!user)return toast('Finish Firebase setup and tap Retry sync first.');
   el.disabled=true;el.textContent='Creating code…';
   try{const code=await createPairing(db,spaceId,user.uid);showModal('Connect your other device',`<p class="muted small">Paste this code into Settings → Link phone and PC on your other device.</p><label for="generated-pair-code">Your one-time code</label><input id="generated-pair-code" readonly value="${code}" style="font-family:monospace;font-size:13px"><button class="btn wide mt" data-action="copy-pair-code">Copy pairing code</button><p class="footer-note">Valid for 10 minutes. Anyone with this code can link a device, so keep it private.</p>`);}finally{el.disabled=false;el.textContent='Create pairing code';}
 }else if(a==='copy-pair-code'){
   const value=$('#generated-pair-code').value;
   if(native?.copyText)native.copyText(value);else if(window.regainDesktop?.copyText)await window.regainDesktop.copyText(value);else{try{await navigator.clipboard.writeText(value);}catch{$('#generated-pair-code').select();document.execCommand('copy');}}
   toast('Pairing code copied.');
 }
 }catch(err){toast(friendlyError(err));}
});
document.addEventListener('submit',async e=>{
 e.preventDefault();const id=e.target.id;
 try{
 if(await syllabus.submit(e.target))return;
 if(await todoAI.submit(e.target))return;
 if(e.target.id==='edit-task-form'){const f=new FormData(e.target),r=records[f.get('id')];put(r.id,{...r,title:String(f.get('title')).trim(),date:String(f.get('date'))});closeModal();render();return;}
 if(await suite.submit(e.target))return;
 if(id==='quick-task'||id==='new-task'){const title=$(id==='quick-task'?'#task-title':'#new-task-title').value.trim();if(!title)return;put('task_'+uid(),{type:'task',title,done:false,date:id==='quick-task'?dayKey():$('#new-task-date').value});if(id==='new-task')closeModal();render();toast('Added to your planner.');}
 else if(id==='custom-timer'){minutes=Number($('#custom-minutes').value);closeModal();render();}
 else if(id==='goal-form'){put('settings_profile',{...getSettings(),type:'settings',dailyGoal:Number($('#goal-value').value)});closeModal();render();}
 else if(id==='schedule-form'){const days=[...document.querySelectorAll('[data-action=weekday].selected')].map(b=>Number(b.dataset.day));if(!days.length)return toast('Choose at least one day.');const existingId=$('#schedule-id')?.value;const old=existingId?records[existingId]:null;put(existingId||'schedule_'+uid(),{...old,type:'schedule',title:$('#schedule-title').value.trim(),time:$('#schedule-time').value,minutes:Number($('#schedule-duration').value),days,enabled:old?.enabled??true});closeModal();render();toast('Focus window saved.');}
 else if(id==='preferences'){put('settings_profile',{...getSettings(),type:'settings',longBreakMinutes:Number($('#long-break').value),rounds:Number($('#pomo-rounds').value),autoNextRound:$('#auto-round').checked,name:$('#profile-name').value.trim()||'Dhyan',batchCode:($('#batch-code')?.value||'FR05').trim().toUpperCase().slice(0,30)||'FR05',pageTransition:$('#page-transition')?.value||'spring',glassFrost:Number($('#glass-frost')?.value??60),dailyGoal:Number($('#daily-goal').value),focusMinutes:Number($('#default-focus').value),breakMinutes:Number($('#default-break').value),timeFormat:$('#time-format')?.value||'12h',hideStatusBar:$('#hide-status').checked,showTestChapterTag:$('#show-test-chapter')?.checked!==false});const chosenTheme=$('#pref-theme')?.value;if(chosenTheme&&chosenTheme!==suite.policy().theme)suite.setPolicy({theme:chosenTheme});minutes=getSettings().focusMinutes;toast('Preferences saved.');render();}
 else if(id==='local-ai-form'){const f=new FormData(e.target),key=String(f.get('key')||'').trim(),model=String(f.get('model')||DEFAULT_AI_MODEL).trim(),enabled=f.has('aiEnabled');if(key)localStorage.setItem('regain.localAiKey',key);localStorage.setItem('regain.localAiModel',model);if(native?.saveAIKey){const err=native.saveAIKey(key||localStorage.getItem('regain.localAiKey')||'',model);if(err)return toast(err);}suite.setPolicy({aiEnabled:key?true:enabled});suite.resetAI();suite.classifyUnknownApps().catch(()=>{});render();toast('AI settings saved. Auto-checking apps…');}
 else if(id==='manual-block'){addBlock($('#block-package').value.trim(),$('#block-name').value.trim());closeModal();render();}
 else if(id==='pair-device'){
   if(!ready||!user)return toast('Finish Firebase setup and tap Retry sync first.');
   const button=e.submitter;button.disabled=true;button.textContent='Linking…';
   try{const target=await redeemPairing(db,$('#pair-code').value,user.uid,platform);await connectSpace(target,true);syncMessage='Devices linked. Your local work is included.';render();toast('Devices linked.');}finally{if(button.isConnected){button.disabled=false;button.textContent='Link this device';}}
 }
 }catch(err){toast(friendlyError(err));}
});
document.addEventListener('input',e=>{if(todoAI.input(e.target))return;if(e.target.id==='app-search'){appSearch=e.target.value.toLowerCase();renderAppOptions();}if(e.target.id==='bg-dim-range'){const v=setBgDim(e.target.value);const lbl=e.target.previousElementSibling;if(lbl)lbl.textContent=`Background dim (${v}%)`;applyWebBackground(suite.policy().theme);}});
document.addEventListener('change',async e=>{if(testsUI.change(e.target))return;if(todoAI.change(e.target))return;if(syllabus.change(e.target))return;if(e.target.id==='custom-bg-input'&&e.target.files[0]){try{const dataUrl=await compressWallpaperFile(e.target.files[0]);e.target.value='';setCustomBgDataUrl(dataUrl);applyWebBackground(suite.policy().theme);render();toast('Custom background applied!');}catch(err){toast(err.message);}return;}if((e.target.id==='stamp-camera-input'||e.target.id==='stamp-gallery-input')&&e.target.files[0]){try{const dataUrl=await compressImageFileToDataUrl(e.target.files[0]);e.target.value='';const minsRaw=prompt('How many minutes did this photo cover?',String(Math.max(15,minutesOnStampDay(stampDay)||getSettings().focusMinutes||60)));const mins=Math.max(1,Math.min(1440,Number(minsRaw)||60));addPhotoStamp(stampDay,{dataUrl,durationMs:mins*60000});render();playStampAnimation(document.querySelector('.stamp-notebook'));toast('Study photo stamped!');}catch(err){toast(err.message);}return;}if(e.target.id==='timetable-pdf-input'&&e.target.files[0]){await timetable.handleFile(e.target.files[0]);e.target.value='';return;}if(e.target.id==='backup-file'&&e.target.files[0]){try{const file=e.target.files[0];if(file.size>10000000)throw new Error('Backup is too large.');const imported=parseBackup(await file.text());window.pendingImport=imported;showModal('Import this backup?',`<p class="muted small">${imported.length} records will merge into this device and your connected account. Existing records with matching IDs will be replaced.</p>`,`<div class="modal-actions"><button class="btn ghost" data-action="close-modal">Cancel</button><button class="btn" id="confirm-import">Import records</button></div>`);}catch(err){toast(err.message);}}});
document.addEventListener('click',async e=>{const subBtn=e.target.closest('[data-subtab]');if(subBtn){const [tabGroup,tabVal]=subBtn.dataset.subtab.split(':');if(tabGroup==='plan')planTab=tabVal;else if(tabGroup==='activity')activityTab=tabVal;render();return;}const testEl=e.target.closest('[data-test-ui]');if(testEl){try{await testsUI.click(testEl);}catch(err){toast(err.message);}return;}const todoEl=e.target.closest('[data-todo-ai]');if(todoEl){try{await todoAI.click(todoEl);}catch(err){toast(err.message);}return;}const sylEl=e.target.closest('[data-syl]');if(sylEl){try{await syllabus.click(sylEl);}catch(err){toast(err.message);}return;}const authBtn=e.target.closest('[data-auth-action]');if(authBtn){const act=authBtn.dataset.authAction;const enteredName=$('#auth-user-name')?.value?.trim();const prefSub=$('#auth-pref-subject')?.value||'Balanced PCM';if(enteredName||prefSub)put('settings_profile',{...getSettings(),type:'settings',...(enteredName?{name:enteredName}:{}),preferredSubject:prefSub});if(act==='google-signin')await handleGoogleSignIn();if(act==='skip-login'){if(!enteredName&&!getSettings().name){toast('Please enter your name first.');return;}onboardingDismissed=true;localStorage.setItem(ONBOARDING_STORAGE_KEY,'1');closeModal();await retryCloud();}return;}if(e.target.closest('[data-action="replay-intro"]')){view='focus';render();playHelloIntro({force:true});return;}const mergeBtn=e.target.closest('[data-merge-choice]');if(mergeBtn&&pendingMergeState){const choice=mergeBtn.dataset.mergeChoice;const {user:u,cloudMap}=pendingMergeState;pendingMergeState=null;await finishGoogleConnect(u,choice,cloudMap);closeModal();toast(`Signed in as ${googleProfile(u)?.email||'Google user'}.`);return;}const tt=e.target.closest('[data-timetable-action]');if(tt){try{await timetable.click(tt);}catch(err){toast(err.message);}return;}if(e.target.closest('#confirm-import')){for(const r of window.pendingImport||[])if(r.type!=='control')put(r.id,r);window.pendingImport=null;closeModal();render();toast('Backup imported.');}});
$('#modal').addEventListener('close',()=>{window.pendingImport=null;if(deferredRender)render();});
document.addEventListener('focusout',()=>setTimeout(()=>{if(deferredRender&&!linkUI.active&&!['INPUT','TEXTAREA','SELECT'].includes(document.activeElement?.tagName)&&!$('#modal').open)render();},50));
$('#sync-chip').addEventListener('click',()=>go('settings'));
window.addEventListener('hashchange',()=>{view=location.hash.slice(1);render();window.scrollTo(0,0);});
window.addEventListener('online',()=>{if(ready)flush();else retryCloud();updateChip();});window.addEventListener('offline',()=>{if(user)syncState='offline';updateChip();});
window.addEventListener('regain-resume',()=>{tick();suite.readUsage(true).catch(()=>{});if(view==='blocks'||view==='settings')safeRender();});
document.addEventListener('visibilitychange',()=>{if(!document.hidden){tick();flush();suite.readUsage().catch(()=>{});}});
const reminded=new Set();
function tick(){
 if(!native?.canControl||native.canControl())tuition.tick();pollAndroid();pushDesktopWidget();const t=timer();updateHero(records,getSettings(),t);const live=creditElapsed(t)/60000;const total=summarize(records).todayMinutes+live;document.querySelectorAll('[data-v4-goal]').forEach(el=>el.textContent=formatMinutes(total));if($('#live-goal-value'))$('#live-goal-value').textContent=formatMinutes(total);document.querySelectorAll('[data-live-goal]').forEach(el=>el.textContent=formatMinutes(total));if($('#live-goal-progress'))$('#live-goal-progress').style.width=Math.min(100,total/getSettings().dailyGoal*100)+'%';if(t){const r=remaining(t);if(t.clockMode!=='stopwatch'&&t.running&&r<=0){finish(true);return;}if($('#timer-digits'))$('#timer-digits').textContent=formatClock(r,t.clockMode==='stopwatch');if($('#ring-progress'))$('#ring-progress').style.strokeDashoffset=String(289.026*(1-(t.clockMode==='stopwatch'?(r%60000)/60000:r/t.totalMs)));}
 if(window.regainDesktop){const now=new Date(),hhmm=now.toTimeString().slice(0,5);for(const s of all('schedule')){const k=s.id+dayKey();if(s.enabled&&(s.date?s.date===dayKey():s.days.includes(now.getDay()))&&s.time===hhmm&&!reminded.has(k)){reminded.add(k);window.regainDesktop.notify('Time for focus',`${s.title} · ${s.minutes} minutes`);toast(`Time for ${s.title}.`);}}}
}
loadLocal(localStorage.getItem('regain.activeScope')||'guest');$('#today-label').textContent=new Date().toLocaleDateString('en',{weekday:'long',day:'numeric',month:'long'});render();syncNative();initCloud();tick();setInterval(tick,1000);setInterval(()=>{if(user&&Object.keys(outbox).length)flush();},15000);if(shouldShowHelloIntro())playHelloIntro();

document.addEventListener('click',async e=>{const el=e.target.closest('[data-suite]');if(!el)return;try{await suite.click(el);}catch(error){toast(error.message);}});
setTimeout(()=>suite.readUsage(true).catch(()=>{}),1500);setInterval(()=>{if(!document.hidden)suite.readUsage().catch(()=>{});},60000);

window.regainDesktop?.onTimerAction?.(action=>{const t=timer();if(!t)return;try{put('control_timer',{type:'control',timer:action==='pause'?pauseTimer(t):resumeTimer(t)});render();}catch(e){toast(e.message);}});

document.addEventListener('change',async e=>{if(e.target.id==='sound-scene'||e.target.id==='sound-volume'){const soundScene=$('#sound-scene').value,soundVolume=Number($('#sound-volume').value);put('settings_profile',{...getSettings(),type:'settings',soundScene,soundVolume});sounds.setVolume(soundVolume/100);if(sounds.playing)await sounds.play(soundScene,soundVolume/100);}});

window.addEventListener('storage',e=>{if(e.key===`regain.data.${account}`){loadLocal(account);syncNative();safeRender();}});
window.regainBackgroundTick=()=>{tick();if(clockNow()-(window.lastBackgroundUsage||0)>60000){window.lastBackgroundUsage=clockNow();suite.readUsage(true).catch(()=>{});}if(Object.keys(outbox).length)flush();};

async function onAutoActivity(state){
 currentActivity=state.current;updateMonitor();if(native?.canControl&&!native.canControl())return;
 if(!getSettings().autoStudyEnabled||clockNow()-lastAutoCheck<10000||Number(localStorage.getItem('regain.autoOverrideUntil'))>clockNow())return;lastAutoCheck=clockNow();
 if(!getSettings().autoController){await claimController(false);if(getSettings().autoController!==device)return;}
 if(getSettings().autoController!==device)return;
 let sample=state.current;if(sample?.app==='com.dhyan.regain.v4')return;const correction=sample&&all('classification').find(c=>c.app===sample.app&&c.manual);if(correction)sample={...sample,category:correction.category,confidence:1,reason:'Your category correction'};currentActivity=sample;updateMonitor();const decision=evaluateActivity(sample,autoDecision);autoDecision=decision;let t=timer();const lecture=tuition.active();if(lecture){decision.pause=true;decision.stable=false;decision.reason='Scheduled '+lecture.tag+' · credited separately';}
 if(!t&&decision.stable){const started=makeTimer(getSettings().focusMinutes,sample.label||'Detected study','focus',device);Object.assign(started,{clockMode:'stopwatch',extensionMode:'stopwatch',totalMs:86400000,remainingMs:0,endsAt:0,elapsedMs:0,runningSince:clockNow(),autoManaged:true,strict:false,blockedApps:all('block').filter(b=>b.enabled).map(b=>b.packageName),tag:'Detected study'});put('control_timer',{type:'control',timer:started});safeRender();return;}
 if(!t||t.mode!=='focus')return;
 const now=clockNow();if(t.strict&&t.running){const prior=t.creditCheckedAt||now;const gap=Math.max(0,Math.min(now,t.endsAt)-prior),excluded=gap>15000?gap:t.creditPaused?gap:0;put('control_timer',{type:'control',timer:{...t,...(decision.pause!==!!t.creditPaused?{creditIntervals:timerIntervals(t,now),segmentStartedAt:now}:{}),creditCheckedAt:now,excludedMs:(t.excludedMs||0)+excluded,creditPaused:decision.pause,pauseReason:decision.pause?decision.reason:''}});return;}
 if(decision.pause&&t.running){put('control_timer',{type:'control',timer:{...pauseTimer(t),autoPaused:true,pauseReason:decision.reason}});safeRender();}
 else if(decision.stable&&!t.running&&t.autoPaused){put('control_timer',{type:'control',timer:{...resumeTimer(t),autoPaused:false,pauseReason:''}});safeRender();}
}
async function claimController(force=true){
 if(!window.regainDesktop&&!native)return;if(!ready){if(cloudEnabled&&!force)return;if(force||!getSettings().autoController||getSettings().autoController===device)put('settings_profile',{...getSettings(),type:'settings',autoController:device});return;}
 const ref=doc(db,'spaces',spaceId,'entries','settings_profile');
 const saved=await commitController(ref,force);if(saved){records.settings_profile=saved;persist();safeRender();}
}
async function commitController(ref,force){return runTransaction(db,async tx=>{const snap=await tx.get(ref),old=snap.exists()?snap.data():getSettings();if(old.autoController&&old.autoController!==device&&!force)return old;const now=clockNow(),next={...old,id:'settings_profile',type:'settings',autoController:device,updatedAt:now,rev:device+'-'+now+'-'+uid()};tx.set(ref,next);return next;});}
document.addEventListener('click',async e=>{const el=e.target.closest('[data-v4-action]');if(!el)return;try{const a=el.dataset.v4Action;if(a==='goal')showModal('Set a daily intention',`<form id="goal-form"><label for="goal-value">Minutes of focus per day</label><input id="goal-value" type="number" min="1" max="1440" value="${getSettings().dailyGoal}" required><button class="btn wide mt">Save intention</button></form>`);if(a==='range'){reportRange=el.dataset.range;render();}if(a==='subtask'){const title=prompt('Add a checklist step');if(title){put('task_'+uid(),{type:'task',title:title.slice(0,200),date:dayKey(),done:false,parentId:el.dataset.id});render();}}if(a==='routine'){for(const title of ROUTINES[el.dataset.routine]||[])put('task_'+uid(),{type:'task',title,date:dayKey(),done:false,priority:2});render();toast('Routine added to your checklist.');}if(a==='claim-controller')await claimController();if(a==='auto-override'){localStorage.setItem('regain.autoOverrideUntil',String(clockNow()+15*60000));toast('Automatic control paused for 15 minutes. Timer controls remain available.');}if(a==='medal'){const m=medals(records).find(x=>x.hours===Number(el.dataset.hours));showModal(m.hours+' focused hours',medalArt(m.hours,m.tier,!m.earnedAt),`<p>${m.earnedAt?'Earned '+new Date(m.earnedAt).toLocaleDateString():Math.round(m.progress*100)+'% complete. Breaks and excluded distraction time do not earn medals.'}</p>`);}if(a==='export-usage'){const b=new Blob([JSON.stringify(Object.values(records).filter(r=>r.type==='activity'&&!r.deleted),null,2)],{type:'application/json'}),url=URL.createObjectURL(b),link=document.createElement('a');link.href=url;link.download='Regain-usage-'+dayKey()+'.json';link.click();setTimeout(()=>URL.revokeObjectURL(url),3000);}}catch(err){toast(err.message);}});
document.addEventListener('change',e=>{if(e.target.id==='v4-source'){reportSource=e.target.value;render();}if(e.target.id==='v4-auto-study'){put('settings_profile',{...getSettings(),type:'settings',autoStudyEnabled:e.target.checked});toast('Automatic timing preference saved.');}});

function updateMonitor(){if($('#monitor-summary'))$('#monitor-summary').textContent='Activity · '+(currentActivity?.label||'Waiting')+' · '+(timer()?.autoPaused?'Timer auto-paused':currentActivity?.category||'unknown');const el=$('#live-monitor');if(el&&!['SELECT','INPUT'].includes(document.activeElement?.tagName))el.innerHTML=monitorCard(currentActivity,timer(),getSettings(),device,native);}

function pollAndroid(){if(!native?.getForeground||clockNow()-androidCheck<10000)return;androidCheck=clockNow();try{let sample=JSON.parse(native.getForeground());if(!sample.ai&&!sample.isGame){const category=localCategory(sample.app+' '+sample.label);if(category!=='unknown')sample={...sample,category,confidence:.8,reason:'Local app category'};}if((sample.ai||sample.isGame)&&!all('classification').some(c=>c.app===sample.app&&c.manual)){const id='classification_'+sample.app.replace(/[^a-zA-Z0-9_-]/g,'_'),old=records[id];if(!old||old.category!==sample.category)put(id,{type:'classification',app:sample.app,category:sample.category,reason:String(sample.reason||'App estimate').slice(0,200),ai:!!sample.ai,manual:false});}if(sample.category==='unknown'&&!all('classification').some(c=>c.app===sample.app)){suite.classifyUnknownApps().catch(()=>{});}onAutoActivity({current:sample}).catch(e=>toast(e.message));}catch{}}
function sessionBoundaries(t){return `<details class="card session-boundaries"><summary>Session apps & activity tag · ${(t?.blockedApps||sessionPackages||all('block').filter(b=>b.enabled)).length} apps</summary><div class="card-header"><div><span class="eyebrow">FOR THIS SESSION</span><h2>Your focus boundary</h2></div><button class="text-button" data-monitor="blocks" ${t?'disabled':''}>Choose apps</button></div><label>Activity tag<input id="session-tag" maxlength="60" list="session-tags" value="${esc(t?.tag||'Self study')}" ${t?'disabled':''}></label><datalist id="session-tags"><option>Self study</option><option>Online lecture</option><option>Tuition</option><option>Revision</option><option>Practice</option></datalist><p class="small muted">${(t?.blockedApps||sessionPackages||all('block').filter(b=>b.enabled)).length} apps selected · applies to countdown and stopwatch, including automatic pauses.</p><button class="text-button" data-monitor="shorts">Shorts, Reels & feed rules</button></details>`;}
document.addEventListener('click',async e=>{const t=e.target.closest('[data-tuition]');if(t){try{await tuition.click(t);}catch(error){toast(error.message);}return;}const el=e.target.closest('[data-monitor]');if(!el)return;const a=el.dataset.monitor;if(a==='permissions')native?.openUsageAccess();if(a==='shorts'){go('blocks');return;}if(a==='key'){let status={};try{status=JSON.parse(native.getAIStatus());}catch{}showModal('Gemini on this phone',`<form id="native-key-form"><p class="small muted">The key is encrypted with Android Keystore and stays on this phone. Gemini automatically checks unknown apps for entertainment, study, work, and more. ${status.configured?'A key is saved.':''}</p><label>API key<input name="key" type="password" autocomplete="new-password" placeholder="Paste key, or leave blank to remove" maxlength="500"></label><label class="mt">Model${modelSelectHTML('model',status.model||localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL)}</label><button class="btn mt">Save &amp; auto-check</button></form>`);}if(a==='blocks'){if(timer())return toast('Choose apps before starting a session.');let apps=[];try{apps=JSON.parse(native?.listApps()||'[]');}catch{}if(!apps.length)apps=all('block').map(b=>({title:b.title,packageName:b.packageName}));if(!apps.length){appsModal();return;}const selected=new Set(sessionPackages||all('block').filter(b=>b.enabled).map(b=>b.packageName));showModal('Apps blocked for this session',`<form id="session-blocks-form"><p class="small muted">This selection belongs to the next session. Your usual block list stays saved.</p>${apps.map(a=>`<label class="setting-line"><span>${esc(a.title)}<small>${esc(a.packageName)}</small></span><input type="checkbox" name="package" value="${esc(a.packageName)}" ${selected.has(a.packageName)?'checked':''}></label>`).join('')}<button class="btn wide mt">Use selected apps</button></form>`);}});
document.addEventListener('submit',e=>{if(e.target.id==='tuition-form'){e.preventDefault();tuition.submit(e.target);}if(e.target.id==='session-blocks-form'){e.preventDefault();sessionPackages=new FormData(e.target).getAll('package');closeModal();render();}if(e.target.id==='native-key-form'){e.preventDefault();const d=new FormData(e.target),key=String(d.get('key')||'').trim(),model=String(d.get('model')||DEFAULT_AI_MODEL).trim(),error=native.saveAIKey(key,model);if(error)return toast(error);if(key)localStorage.setItem('regain.localAiKey',key);else localStorage.removeItem('regain.localAiKey');localStorage.setItem('regain.localAiModel',model);suite.resetAI();suite.readUsage(true).catch(()=>{});closeModal();toast('AI settings saved. Auto-checking apps…');}});
document.addEventListener('change',e=>{if(e.target.id==='live-category'&&e.target.value&&currentActivity?.app){const category=e.target.value,app=currentActivity.app;put('classification_'+app.replace(/[^a-zA-Z0-9_-]/g,'_'),{type:'classification',app,category,reason:'Your category correction',manual:true,ai:false});currentActivity={...currentActivity,category,confidence:1,reason:'Your category correction'};updateMonitor();toast('Category saved. Auto timing uses it on the next check.');}});
window.regainTimerAction=action=>{const t=timer();if(!t)return;try{localStorage.setItem('regain.autoOverrideUntil',String(clockNow()+15*60000));put('control_timer',{type:'control',timer:{...(t.running?pauseTimer(t):resumeTimer(t)),autoPaused:false,pauseReason:''}});safeRender();}catch(e){toast(e.message);}};
