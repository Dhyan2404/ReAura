import {clockNow,setClockOffset} from "./sync-clock.js";
import {tuitionUpdates,tuitionTasks} from './tuition-core.js';
import {phaseTransition,timerIntervals} from './timer-contract.js';
import {toShared,applyShared} from './sync-adapter.js';
import {installSyncBridge,syncRequest} from './sync-bridge.js';
import {sharedFeedRules,sharedFeedReason} from './shared-feeds.js';
import {STUDIO_DEFAULTS} from './studio-core.js';
import {ensureUpgrade,seedPersonalKey} from './upgrade.js';
import {widgetView,validateShelf,LUX_DEFAULTS} from './lux-core.js';
import {luxCommand} from './lux-actions.js';
import {effectiveSettings,exceptionHosts,exceptionRules,routeBlocked,closeRun,validateFocusState} from './focus-core.js';
import {focusCommand} from './focus-actions.js';
import {DEFAULT_SETTINGS,clone,validateSettings,makeRules,nextSchedule,emptyState,credit,protectionOn,siteAllowed,domain,videoId,instagramAllowed,approvedVideo,youtubeHome,policyKey} from './core.js';
import {createTracker} from './activity-tracker.js';
import {emptyActivity,capRules,capStatus,domainMatch,keyOf,classify,validateActivity,prune,CATEGORIES} from './activity-core.js';
import {createGemini} from './gemini.js';
// Register all listeners synchronously. Service workers reject top-level await.
const ready=(async()=>{
 if(chrome.storage.local.setAccessLevel)await chrome.storage.local.setAccessLevel({accessLevel:'TRUSTED_CONTEXTS'});
 if(chrome.storage.session.setAccessLevel)await chrome.storage.session.setAccessLevel({accessLevel:'TRUSTED_CONTEXTS'});
 await ensureUpgrade(chrome);const clock=(await chrome.storage.local.get("suiteStatus")).suiteStatus?.clock;setClockOffset(clock?.offsetMs,clock?.uncertaintyMs);
 try{await seedPersonalKey(chrome);}catch(_){/* Local analysis remains available; Diagnostics shows connection status. */}
})();
let queue = ready;
const serial = fn => {const job=queue.then(()=>ready).then(fn);queue=job.catch(()=>{});return job;};
async function read(){const d=await chrome.storage.local.get(['settings','state']);const settings={...clone(DEFAULT_SETTINGS),...d.settings};if(d.settings?.behaviorVersion!==3)Object.assign(settings,{behaviorVersion:3,protection:'off',websiteMode:'off',focusWhitelist:false,youtube:false,instagram:false,hideYTComments:false,hideYTHome:false,channelsOnly:false});return {settings,state:{...emptyState(),...d.state}};}

async function persist(data) { await chrome.storage.local.set(data);await broadcastWidget(data); }
async function broadcastWidget(data){if(!chrome.tabs.sendMessage)return;const tabs=await chrome.tabs.query({});await Promise.allSettled(tabs.filter(t=>/^https?:/.test(t.url||'')&&!t.incognito).map(t=>chrome.tabs.sendMessage(t.id,{type:'WIDGET_STATE',data:widgetView(data,new URL(t.url).hostname)},{frameId:0})));}
const gemini=createGemini(chrome,{onResult:(hash,result)=>serial(async()=>{await tracker.pulse('ai');const activity=await tracker.stored();for(const row of activity.segments)if(!row.manual&&row.aiCacheKey===hash)Object.assign(row,result);await chrome.storage.local.set({activity});})});
const tracker=createTracker(chrome,{readSettings:async()=>(await read()).settings,onAlert:notify,enrich:gemini.enrich,onSample:async target=>{const data=await read();if(data.settings.focusGuard&&data.state.timer?.phase==='focus'&&!data.state.timer.paused&&target.category==='distraction'&&clockNow()-(data.state.nudgeAt||0)>=300000){data.state.nudgeAt=clockNow();await persist(data);await notify('A little focus check',data.state.timer.subject+': return to your intention when you are ready.');}},onCapsChange:async()=>{const data=await read();await rules(data);await enforceOpenTabs(data);}});
async function capped(host,settings){return capStatus(await tracker.stored(),settings).some(c=>c.blocked&&domainMatch(host,[c.host]));}
async function rules(data) {
  const expiredLock=data.state.detox?.endsAt<=clockNow(),priorExceptions=data.state.exceptions.length;if(expiredLock)data.state.detox=null;data.state.exceptions=data.state.exceptions.filter(e=>e.endsAt>clockNow());if(expiredLock||priorExceptions!==data.state.exceptions.length)await persist(data);
  const policySettings=effectiveSettings(data.settings,data.state);
  const old=await chrome.declarativeNetRequest.getDynamicRules();
  await chrome.declarativeNetRequest.updateDynamicRules({removeRuleIds:old.map(r=>r.id),addRules:[...makeRules(data.settings,data.state,chrome.runtime.getURL('')),...capRules(await tracker.stored(),policySettings,data.state),...exceptionRules(data.state),...sharedFeedRules(data.settings,data.state)]});
  const stored=await chrome.storage.session.get(['policy','approvals']);
  const policy=policyKey(data.settings,data.state);
  if(stored.policy!==policy) {
    const session=await chrome.declarativeNetRequest.getSessionRules();
    await chrome.declarativeNetRequest.updateSessionRules({removeRuleIds:session.map(r=>r.id),addRules:[]});
    await chrome.storage.session.set({policy,approvals:{}});
    await enforceOpenTabs(data);
  }
  const active=data.state.timer?.phase==='focus'&&!data.state.timer.paused;
  await chrome.action.setBadgeText({text:active?'FOCUS':''});
  await chrome.action.setBadgeBackgroundColor({color:'#7469ef'});
}
async function revoke(tabId) {
  const stored=await chrome.storage.session.get('approvals'),approvals=stored.approvals||{};
  if(!approvals[tabId])return;
  await chrome.declarativeNetRequest.updateSessionRules({removeRuleIds:[10000+tabId,10000000+tabId],addRules:[]});
  delete approvals[tabId];await chrome.storage.session.set({approvals});
}
async function enforceTab(tab,data) {
  if(!tab?.url?.startsWith('http'))return;const sharedReason=sharedFeedReason(tab.url,data.settings,data.state);if(sharedReason){await chrome.tabs.update(tab.id,{url:chrome.runtime.getURL('blocked.html')+'?reason='+encodeURIComponent(sharedReason)});return;}if(!protectionOn(data.settings,data.state))return;
  const u=new URL(tab.url),settings=effectiveSettings(data.settings,data.state);if(domainMatch(u.hostname,exceptionHosts(data.state)))return;
  let destination='',reason='';
  if(await capped(u.hostname,settings)){destination='blocked.html';reason='Your daily time allowance for this website has been used.';}
  else if(!siteAllowed(u.hostname,settings,data.state)){destination='blocked.html';reason='This website is not approved for your study session.';}
  else if(/(^|\.)instagram\.com$/.test(u.hostname)&&settings.instagram&&!instagramAllowed(u.pathname,settings)){destination='blocked.html';reason='Instagram feeds, Reels and Explore are blocked. Messages remain available.';}
  else if(routeBlocked(u.hostname,u.pathname,settings)){destination='blocked.html';reason='Your optional short-feed rule is active.';}
  else if(/(^|\.)youtube\.com$/.test(u.hostname)&&settings.youtube&&/^\/shorts(\/|$)/.test(u.pathname)){destination='blocked.html';reason='Your optional Shorts rule is active.';}

  if(destination) {
    await revoke(tab.id);
    const sourceTag=/shorts/i.test(reason)?'shorts':/reels/i.test(reason)?'reels':/youtube/i.test(reason)?'youtube':/instagram/i.test(reason)?'instagram':'site';
    await chrome.tabs.update(tab.id,{url:chrome.runtime.getURL(destination)+'?source='+sourceTag+'&from='+encodeURIComponent(u.hostname)+(reason?'&reason='+encodeURIComponent(reason):'')});
  }
}
async function enforceOpenTabs(data) {
  const tabs=await chrome.tabs.query({});
  for(const tab of tabs)try{await enforceTab(tab,data);}catch(_){/* A tab can close while rules update. */}
}

async function armTimer(state) {
  await chrome.alarms.clear('timer');
  if(state.timer?.endsAt&&!state.timer.paused) await chrome.alarms.create('timer',{when:state.timer.endsAt});
}
async function armSchedules(settings,state={}) {
  const alarms=await chrome.alarms.getAll();
  for(const a of alarms.filter(a=>a.name.startsWith('schedule:'))) await chrome.alarms.clear(a.name);
  for(const s of settings.schedules.filter(s=>s.enabled)) {const when=nextSchedule(s,clockNow(),state.scheduleSkips||[]);if(when)await chrome.alarms.create('schedule:'+s.id,{when});}
}
async function armExtras(state){const alarms=await chrome.alarms.getAll();for(const a of alarms.filter(a=>a.name.startsWith('snooze:')||a.name==='policy-expiry'))await chrome.alarms.clear(a.name);for(const item of state.snoozes)if(item.at>clockNow())await chrome.alarms.create(item.name,{when:item.at});const expires=[state.detox?.endsAt,...state.exceptions.map(e=>e.endsAt)].filter(n=>n>clockNow());if(expires.length)await chrome.alarms.create('policy-expiry',{when:Math.min(...expires)});}
async function notify(title,message) {try {await chrome.notifications.create({type:'basic',iconUrl:'icon128.png',title,message});} catch(_) {}}
function start(data, request, now=clockNow()+1000) {
  if(data.state.timer) throw new Error('Finish the current session first.');
  const mode=['countdown','pomodoro','stopwatch'].includes(request.mode)?request.mode:'countdown';
  if(mode==='stopwatch'&&request.strict)throw new Error('Strict mode needs an end time. Choose Countdown or Pomodoro.');
  const minutes=Number(request.minutes||data.settings.focusMinutes);
  if(!Number.isFinite(minutes)||minutes<1||minutes>1440)throw new Error('Choose a duration between 1 and 1440 minutes.');
  if(request.strict)data.state.exceptions=[];const profile=data.settings.focusProfiles.find(p=>p.id===request.profileId);data.state.lastSubject=String(request.subject||data.settings.subjects[0]).slice(0,80);
  data.state.timer={runId:crypto.randomUUID(),syncTotalMs:minutes*60000,runEpoch:now,originStartedAt:now,creditedMs:0,creditIntervals:[],segmentStartedAt:now,intention:String(request.intention||'').slice(0,240),notes:'',distractions:0,profileId:profile?.id||'',profilePolicy:profile?clone(profile):null,phase:'focus',mode,subject:String(request.subject||data.settings.subjects[0]).slice(0,80),strict:!!request.strict,round:request.round||data.state.readyRound||1,startedAt:now,creditedUntil:now,endsAt:mode==='stopwatch'?null:now+minutes*60000,paused:false,remainingMs:0};
  data.state.timerTransitionFrom=null;data.state.notice='';
}
async function settle(data, now=clockNow()) {
  const t=data.state.timer;
  if(!t||t.paused||!t.endsAt||t.endsAt>now)return false;
  credit(data.state,t.endsAt);closeRun(data.state,t.endsAt,'completed');
  const current=toShared(data,t.syncDevice||'browser').control_timer.timer,transition=phaseTransition(current,data.settings,now);
  if(transition){const result=applyShared(data,{control_timer:{type:'control',id:'control_timer',timer:transition.next}},now);data.state=result.state;data.state.timerTransitionFrom=current.id;data.state.notice=transition.next?(transition.next.mode==='break'?'Focus complete. Your break has started.':transition.next.running?'Next focus round started.':'Break complete. Continue when ready.'):'Session complete.';await notify(t.phase==='break'?'Break complete':'Focus complete',data.state.notice);}
  await persist(data); await armTimer(data.state); await rules(data); return true;
}
function protectedSession(state) {return state.timer?.strict&&state.timer.phase==='focus';}
async function command(msg,sender={}) {
  if(msg.type==='SUITE_STATUS')return syncRequest('status');
  if(msg.type==='SUITE_COMMAND'){if(msg.action==='sign-out')throw new Error('Use the Sign out action in Settings.');return syncRequest(msg.action,msg.payload||{});}
  if(msg.type==='SIGN_OUT'){
    const local=await read();if(local.state.timer)throw new Error('Finish the current timer before signing out.');
    await syncBridge.collect();const status=await syncRequest('sign-out');
    const clean={settings:{...clone(DEFAULT_SETTINGS),ecosystemTheme:local.settings.ecosystemTheme,trackingEnabled:false,aiEnabled:false,widgetEnabled:false},state:emptyState(),activity:emptyActivity()};
    await gemini.saveKey('',false);await tracker.reset();await chrome.storage.local.set({...clean,suiteRecords:{},suiteBaseline:{},suiteStatus:status,geminiCache:{},geminiUsage:{}});
    await armTimer(clean.state);await armSchedules(clean.settings,clean.state);await armExtras(clean.state);await rules(clean);await broadcastWidget(clean);return status;
  }
  if(msg.type==='OPEN'){await chrome.tabs.create({url:'home.html'});return {ok:true};}
  if(msg.type==='START'){const connection=await syncRequest('status');if(connection.signedOut||connection.enabled&&!connection.paired)throw new Error('Sign in with Google or scan this companion’s QR with your primary phone to continue.');}
  const connectionState=(await chrome.storage.local.get('suiteStatus')).suiteStatus;
  if(connectionState?.signedOut&&['START','PAUSE','END','SUITE_EDIT','TASK_ADD','TASK_RENAME','TASK_TOGGLE','TASK_DELETE','TASK_CLEAR_DONE','WIDGET_ACTION','START_BREAK','EXTEND','RESTORE','ACTIVITY_PAUSE','AI_SET_KEY','AI_USE_DEFAULT','AI_TEST'].includes(msg.type))throw new Error('Connect this device with your primary phone before changing study data.');
  const data=await read(); await settle(data);
  const {settings,state}=data;
  if(msg.type==='GET')return data;
  if(msg.type==='SUITE_EDIT'){if(protectedSession(state)&&msg.record?.type==='schedule')throw Error('Finish strict focus before changing your schedule.');const r={...msg.record,updatedAt:clockNow(),rev:'extension-'+crypto.randomUUID()};if(!['schedule','task','session'].includes(r.type))throw Error('Unsupported planner record');await syncRequest('write',{records:[r]});await syncBridge.receive({records:{[r.id]:r},status:(await chrome.storage.local.get('suiteStatus')).suiteStatus||{}});return read();}

  if(msg.type==='HEALTH'){const local=await chrome.storage.local.get(['upgradeMeta','backupAt','upgradeSnapshot','runtimeHealth']);const alarms=await chrome.alarms.getAll(),dynamic=await chrome.declarativeNetRequest.getDynamicRules();return {version:chrome.runtime.getManifest?.().version||'6.0.0',worker:'Connected',lastBackgroundError:local.runtimeHealth||null,schema:local.upgradeMeta?.schema||6,migrationAt:local.upgradeMeta?.at||0,repaired:local.upgradeMeta?.repairs||[],snapshotError:local.upgradeMeta?.snapshotError||'',snapshot:!!local.upgradeSnapshot,backupAt:local.backupAt||0,timer:state.timer?{phase:state.timer.phase,paused:state.timer.paused}:null,alarms:alarms.map(a=>a.name),rules:dynamic.length,tracking:settings.trackingEnabled,ai:await gemini.status()};}
  if(msg.type==='UPGRADE_SNAPSHOT')return (await chrome.storage.local.get('upgradeSnapshot')).upgradeSnapshot||null;
  if(msg.type==='BACKUP_MARK'){await chrome.storage.local.set({backupAt:clockNow()});return {ok:true};}
  if(msg.type==='REPAIR_RUNTIME'){await armTimer(state);await armSchedules(settings,state);await armExtras(state);await rules(data);await chrome.alarms.create('activity',{periodInMinutes:.5});await chrome.alarms.create('heartbeat',{periodInMinutes:1});return data;}
  if(msg.type==='STUDIO_PREFS'){const patch={};for(const key of Object.keys(STUDIO_DEFAULTS))if(key in (msg.patch||{}))patch[key]=msg.patch[key];data.settings=validateSettings({...settings,...patch});await persist(data);return data;}
  if(msg.type==='TASK_RENAME'){const task=state.tasks.find(t=>t.id===msg.id),text=String(msg.text||'').trim().slice(0,160);if(!task||!text)throw new Error('Enter a task name.');task.text=text;await persist(data);return data;}
  if(msg.type==='TASK_CLEAR_DONE'){state.tasks=state.tasks.filter(t=>!t.done);await persist(data);return data;}
  if(msg.type==='WIDGET_GET')return widgetView(data,new URL(sender.tab.url||sender.url).hostname);
  if(msg.type==='WIDGET_ACTION'){
    const host=new URL(sender.tab.url||sender.url).hostname;if(!widgetView(data,host).enabled)throw new Error('The page widget is disabled here.');let request;
    if(['START','PAUSE','END','EXTEND','FOCUS_NOTE','FOCUS_DISTRACTION','TASK_ADD','TASK_TOGGLE','OPEN','START_BREAK'].includes(msg.action))request={type:msg.action,mode:msg.mode,subject:msg.subject,minutes:msg.minutes,strict:!!msg.strict,intention:msg.intention,notes:msg.notes,text:msg.text,id:msg.id};
    else if(msg.action==='POSITION')request={type:'LUX_PREFS',patch:{widgetCorner:msg.corner,widgetPosition:msg.position||null}};
    else if(msg.action==='HIDE_SITE')request={type:'LUX_PREFS',patch:{widgetHiddenSites:[...settings.widgetHiddenSites,domain(host)]}};
    else if(msg.action==='DISABLE')request={type:'LUX_PREFS',patch:{widgetEnabled:false}};
    else if(msg.action==='SAVE_PAGE'){const tab=await chrome.tabs.get(sender.tab.id);request={type:'SHELF_ADD',url:tab.url,title:tab.title,subject:state.timer?.subject||msg.subject||settings.subjects[0]};}
    else if(msg.action==='OPEN_LINK'){const link=settings.links[Number(msg.index)];if(!link)throw new Error('Study link not found.');await chrome.tabs.create({url:link.url});return widgetView(data,host);}
    else throw new Error('This page action is unavailable.');
    await command(request,sender);return widgetView(await read(),host);
  }
  if(await luxCommand(msg,data,sender)){await persist(data);return data;}
  if(msg.type==='START_BREAK'){if(state.timer)throw new Error('Finish the current session first.');const minutes=Number(msg.minutes||5);if(!Number.isInteger(minutes)||minutes<1||minutes>30)throw new Error('Breaks can be 1–30 minutes.');state.timer={runId:crypto.randomUUID(),phase:'break',mode:'countdown',subject:'Rest',strict:false,round:1,startedAt:clockNow(),creditedUntil:clockNow(),endsAt:clockNow()+minutes*60000,paused:false,remainingMs:0};await persist(data);await armTimer(state);await rules(data);return data;}
  if(await focusCommand(msg,data)){await persist(data);await armTimer(state);await armSchedules(data.settings,state);await armExtras(state);await rules(data);await enforceOpenTabs(data);return data;}
  if(msg.type==='AI_USE_DEFAULT'){data.settings.aiEnabled=true;await persist(data);return data;}
  if(msg.type==='AI_STATUS')return gemini.status();
  if(msg.type==='AI_SET_KEY'){const key=String(msg.key||'').trim();const updated=validateSettings({...settings,aiEnabled:key?true:!!msg.enabled,aiModel:msg.model||settings.aiModel,aiDailyLimit:msg.limit||settings.aiDailyLimit});const status=await gemini.saveKey(key,msg.remember!==false);data.settings=updated;await persist(data);if(updated.aiEnabled){const activity=await tracker.stored();const firstUnknown=activity.segments.find(r=>r.day===keyOf()&&r.category==='unknown'&&!r.manual);if(firstUnknown){await gemini.enrich({url:'https://'+firstUnknown.host,title:firstUnknown.title||'',private:false},updated,firstUnknown);}}return {...data,keyStatus:status};}
  if(msg.type==='AI_TEST')return gemini.test(settings);
  if(msg.type==='TIMETABLE_EXTRACT'){
    const d=await chrome.storage.local.get('geminiPersonalKey');
    const personalKey=String(d.geminiPersonalKey||'').trim();
    if(personalKey){
      const {generate}=await import('./ai-direct.js');
      return generate({kind:'extractTimetable',input:msg.input,key:personalKey,model:settings.aiModel||'gemini-2.5-flash-lite'});
    }
    return syncRequest('ai',{kind:'extractTimetable',input:msg.input});
  }
  if(msg.type==='GET_ACTIVITY'){const activity=await tracker.pulse('report');return {...data,activity,caps:capStatus(activity,settings)};}
  if(msg.type==='ACTIVITY_PAUSE'){await tracker.pulse('pause');data.settings.trackingEnabled=!settings.trackingEnabled;await persist(data);await tracker.reset();const activity=await tracker.pulse('pause');return {...data,activity,caps:capStatus(activity,data.settings)};}
  if(['ACTIVITY_GROUP_DELETE','ACTIVITY_GROUP_CORRECT'].includes(msg.type)){
    if(!Array.isArray(msg.ids)||!msg.ids.length||msg.ids.length>10000)throw new Error('Choose an activity group.');
    if(msg.type==='ACTIVITY_GROUP_CORRECT'&&!CATEGORIES.includes(msg.category))throw new Error('Choose a valid category.');
    await tracker.pulse('edit');const activity=await tracker.stored(),ids=new Set(msg.ids.map(String));
    if(msg.type==='ACTIVITY_GROUP_DELETE')activity.segments=activity.segments.filter(r=>!ids.has(r.id));
    else for(const r of activity.segments)if(ids.has(r.id))Object.assign(r,{category:msg.category,subject:String(msg.subject||'').slice(0,60),manual:true,reason:'Manually corrected by you'});
    await tracker.reset();await chrome.storage.local.set({activity});await rules(data);return {...data,activity,caps:capStatus(activity,settings)};
  }
  if(msg.type==='ACTIVITY_DELETE'){
    await tracker.pulse('edit');const activity=await tracker.stored();activity.segments=activity.segments.filter(r=>r.id!==String(msg.id));await tracker.reset();await chrome.storage.local.set({activity});await rules(data);return {...data,activity,caps:capStatus(activity,settings)};
  }
  if(msg.type==='ACTIVITY_CLEAR'){
    if(!/^\d{4}-\d{2}-\d{2}$/.test(msg.start)||!/^\d{4}-\d{2}-\d{2}$/.test(msg.end)||msg.start>msg.end)throw new Error('Choose a valid date range.');
    await tracker.pulse('edit');const activity=await tracker.stored();activity.segments=activity.segments.filter(r=>r.day<msg.start||r.day>msg.end);activity.switches=activity.switches.filter(r=>{const day=keyOf(r.at);return day<msg.start||day>msg.end;});await tracker.reset();await chrome.storage.local.set({activity});await rules(data);return {...data,activity,caps:capStatus(activity,settings)};
  }
  if(msg.type==='ACTIVITY_CORRECT'){
    if(!CATEGORIES.includes(msg.category))throw new Error('Choose a valid category.');await tracker.pulse('edit');const activity=await tracker.stored(),row=activity.segments.find(r=>r.id===msg.id);if(!row)throw new Error('Activity record not found.');row.category=msg.category;row.subject=String(msg.subject||'').slice(0,60);row.manual=true;row.reason='Manually corrected by you';await tracker.reset();await chrome.storage.local.set({activity});await rules(data);await enforceOpenTabs(data);return {...data,activity,caps:capStatus(activity,settings)};
  }
  if(msg.type==='ACTIVITY_RECLASSIFY'){
    await tracker.pulse('edit');const activity=await tracker.stored();for(const row of activity.segments)if(!row.manual)Object.assign(row,classify(row.host,row.title,settings,{verified:row.reason==='YouTube video approved by your study rules',path:row.context==='messages'?'/direct/':''}));await tracker.reset();await chrome.storage.local.set({activity});await rules(data);return {...data,activity,caps:capStatus(activity,settings)};
  }
  if(msg.type==='GET_PAGE') {
    const stored=await chrome.storage.session.get('approvals');
    return {...data,approvedVideoId:stored.approvals?.[sender.tab?.id]?.id||''};
  }
  if(msg.type==='VERIFY_VIDEO'){const id=String(msg.id||'');if(!/^[\w-]{11}$/.test(id))throw new Error('Invalid video link.');return {allowed:true,url:'https://www.youtube.com/watch?v='+id};}
  if(msg.type==='ENFORCE_PAGE'){if(sender.tab?.id!==undefined)await enforceTab(await chrome.tabs.get(sender.tab.id),data);return {ok:true};}
  if(msg.type==='BLOCK_LOG') {state.blockedCount=(state.blockedCount||0)+1;await persist(data);return {ok:true};}
  if(msg.type==='START')start(data,msg);
  else if(msg.type==='PAUSE') {state.timerTransitionFrom=null;
    if(protectedSession(state))throw new Error('This strict session stays active until the timer ends.');
    if(!state.timer)throw new Error('No running session.');
    const t=state.timer;
    if(!t.paused) {t.creditIntervals=timerIntervals(toShared(data,t.syncDevice||'browser').control_timer.timer);credit(state,clockNow());t.remainingMs=t.endsAt?Math.min(t.syncTotalMs||t.endsAt-t.startedAt,Math.max(0,t.endsAt-clockNow())):0;t.elapsedMs=(t.elapsedMs||0)+Math.max(0,clockNow()-t.startedAt);t.paused=true;}
    else {t.runEpoch=clockNow();t.segmentStartedAt=clockNow();t.startedAt=clockNow();t.creditedUntil=clockNow();t.endsAt=t.mode==='stopwatch'?null:clockNow()+t.remainingMs;t.paused=false;}
  }
  else if(msg.type==='END') {state.timerTransitionFrom=null;
    if(protectedSession(state))throw new Error('A strict session cannot be ended early.');
    credit(state,clockNow());closeRun(state,clockNow(),'finished');state.timer=null;state.readyRound=1;state.notice='Session saved. Every minute counts.';
  }
  else if(msg.type==='EXTEND') {state.timerTransitionFrom=null;if(!state.timer?.endsAt)throw new Error('Start a countdown first.');if(state.timer.paused)state.timer.remainingMs+=5*60000;else state.timer.endsAt+=5*60000;state.timer.syncTotalMs=(state.timer.syncTotalMs||state.timer.remainingMs||300000)+300000;}
  else if(msg.type==='SETTINGS') {
    const updated=validateSettings({...settings,...msg.settings});if(connectionState?.signedOut){updated.trackingEnabled=false;updated.aiEnabled=false;updated.widgetEnabled=false;}if(protectedSession(state)||state.detox?.endsAt>clockNow()){const before=validateSettings(settings),cosmetic=new Set([...Object.keys(LUX_DEFAULTS),...Object.keys(STUDIO_DEFAULTS),'theme','webgl','reducedMotion','sounds']),changed=Object.keys(updated).filter(k=>JSON.stringify(updated[k])!==JSON.stringify(before[k]));if(!changed.length||changed.some(k=>!cosmetic.has(k)))throw new Error('Study rules are locked until this strict session ends.');}
    await tracker.pulse('settings');
    data.settings=updated;await armSchedules(data.settings,data.state);
    chrome.idle.setDetectionInterval(data.settings.idleSeconds);await tracker.reset();
  }
  else if(msg.type==='TASK_ADD') {const text=String(msg.text||'').trim().slice(0,160);if(!text)throw new Error('Type a task.');if(state.tasks.length>=100)throw new Error('Remove some tasks before adding more.');state.tasks.push({id:crypto.randomUUID(),text,done:false,parentId:String(msg.parentId||'').slice(0,160),priority:[1,2,3].includes(Number(msg.priority))?Number(msg.priority):2,date:msg.date||keyOf()});}
  else if(msg.type==='TASK_TOGGLE') {const t=state.tasks.find(t=>t.id===msg.id);if(t)t.done=!t.done;}
  else if(msg.type==='TASK_DELETE')state.tasks=state.tasks.filter(t=>t.id!==msg.id);
  else if(msg.type==='RESTORE') {
    if(protectedSession(state)||state.detox?.endsAt>clockNow())throw new Error('Restore is locked during a strict session.');
    const s=validateSettings(msg.data?.settings);
    const st=msg.data?.state;
    if(!st||!Array.isArray(st.tasks)||st.tasks.length>100||!Array.isArray(st.sessions)||st.sessions.length>2000)throw new Error('Invalid backup.');
    if(st.sessions.some(r=>!Number.isFinite(r.ms)||r.ms<0||r.ms>86400000||!/^\d{4}-\d{2}-\d{2}$/.test(r.day)))throw new Error('Invalid session history.');
    data.settings=s;data.state={...emptyState(),...validateFocusState(st,domain),...validateShelf(st),tasks:st.tasks.map(t=>({id:String(t.id),text:String(t.text).slice(0,160),done:!!t.done})),sessions:st.sessions.map(r=>({...r,subject:String(r.subject).slice(0,80)})),blockedCount:Math.max(0,Number(st.blockedCount)||0)};await armSchedules(s,data.state);
    const activity=msg.data.activity?validateActivity(msg.data.activity):emptyActivity();prune(activity,s);chrome.idle.setDetectionInterval(s.idleSeconds);await tracker.reset();await chrome.storage.local.set({activity});
  }
  else throw new Error('Unknown command.');
  await persist(data);await armTimer(data.state);await armExtras(data.state);await rules(data);return data;
}
chrome.runtime.onMessage.addListener((msg,sender,respond)=> {
  if(msg?.target==='regain-offscreen'||msg?.type==='REG_SYNC_EVENT')return;
  if(!msg||typeof msg.type!=='string'){respond({error:'Invalid request.'});return;}
  const trusted=sender.url?.startsWith(chrome.runtime.getURL(''));
  const widget=['WIDGET_GET','WIDGET_ACTION'].includes(msg.type)&&sender.id===chrome.runtime.id&&Number.isInteger(sender.tab?.id)&&sender.frameId===0&&/^https?:/.test(sender.url||'')&&!sender.tab.incognito;
  if(!trusted&&!widget&&!['ENFORCE_PAGE','BLOCK_LOG','OPEN'].includes(msg.type)){respond({error:'Dashboard access required.'});return;}
  const job=['SUITE_STATUS','SUITE_COMMAND'].includes(msg.type)?ready.then(()=>command(msg,sender)):serial(()=>command(msg,sender));job.then(respond,e=>respond({error:e.message}));return true;
});
function reportBackgroundError(error){chrome.storage.local.set({runtimeHealth:{at:clockNow(),message:String(error?.message||'Background task failed').replace(/AQ\.[A-Za-z0-9_-]+|AIza[A-Za-z0-9_-]+/g,'[redacted]').slice(0,240)}}).catch(()=>{});}
chrome.alarms.onAlarm.addListener(alarm=>serial(async()=> {
  if(alarm.name==='activity'){await settleTuition();await tracker.pulse('tick');return;}
  const data=await read();await settle(data);
  if(alarm.name.startsWith('snooze:')){const item=data.state.snoozes.find(x=>x.name===alarm.name);data.state.snoozes=data.state.snoozes.filter(x=>x.name!==alarm.name);if(item){if(item.schedule.reminderOnly)await notify(item.schedule.label||'Study reminder',item.schedule.subject+' · '+item.schedule.minutes+' minutes');else if(!data.state.timer&&clockNow()-item.at<300000)start(data,{...item.schedule,mode:'countdown'});}}
  if(alarm.name.startsWith('schedule:')) {
    const s=data.settings.schedules.find(s=>'schedule:'+s.id===alarm.name&&s.enabled);
    if(s&&!data.state.scheduleSkips.some(x=>x.id===s.id&&x.at===alarm.scheduledTime)) {
      const late=clockNow()-alarm.scheduledTime;
      if(s.reminderOnly&&late<5*60000){await notify(s.label||'Study reminder',s.subject+' · '+s.minutes+' minutes');}
      else if(!data.state.timer&&late<5*60000) {start(data,{...s,mode:'countdown'});await notify('Scheduled study started',`${s.subject} · ${s.minutes} minutes`);}
      else {data.state.notice=late>=5*60000?'A scheduled session was missed while the browser was closed.':'A scheduled session was skipped because another timer is active.';}
      const when=nextSchedule(s,clockNow(),data.state.scheduleSkips||[]);if(when)await chrome.alarms.create(alarm.name,{when});
    }
  }
  data.state.scheduleSkips=data.state.scheduleSkips.filter(x=>x.at>clockNow());await persist(data);await armTimer(data.state);await armExtras(data.state);await rules(data);
}).catch(reportBackgroundError));
async function initialize() {const data=await read();if(!(await chrome.storage.local.get("settings")).settings?.glassRestored9){data.settings.ecosystemTheme="dark";data.settings.glassRestored9=true;}await settle(data);await persist(data);chrome.idle.setDetectionInterval(data.settings.idleSeconds);await tracker.reset();await tracker.pulse('startup');await rules(data);await armTimer(data.state);await armSchedules(data.settings,data.state);await armExtras(data.state);await chrome.alarms.create('heartbeat',{periodInMinutes:1});await chrome.alarms.create('activity',{periodInMinutes:.5});}
async function installWidgetInOpenTabs(){const tabs=await chrome.tabs.query({});for(const tab of tabs){if(!/^https?:/.test(tab.url||'')||tab.incognito)continue;try{await chrome.scripting.executeScript({target:{tabId:tab.id},files:['widget.js']});}catch(_){}}}
async function removeOldPageEffects(){const tabs=await chrome.tabs.query({});for(const tab of tabs){if(!tab.url?.startsWith('http'))continue;try{await chrome.scripting.executeScript({target:{tabId:tab.id},func:()=>{document.querySelectorAll('#dsg-filter-style,#dsg-study-intervention,#dhyan-study-gate,#dhyan-study-button,#dhyan-study-dialog').forEach(n=>n.remove());document.documentElement.classList.remove('dsg-yt','dsg-ig','dsg-hide-comments','dsg-checking','dhyan-study-checking');document.querySelectorAll('.dsg-filter-hidden,.dhyan-study-hidden').forEach(n=>n.classList.remove('dsg-filter-hidden','dhyan-study-hidden'));}});if(/(^|\.)youtube\.com$|(^|\.)instagram\.com$/.test(new URL(tab.url).hostname))await chrome.tabs.reload(tab.id);}catch(_){}}}
chrome.runtime.onInstalled.addListener(()=>serial(async()=>{await initialize();await removeOldPageEffects();await installWidgetInOpenTabs();}).catch(reportBackgroundError));
chrome.runtime.onStartup.addListener(()=>serial(initialize).catch(reportBackgroundError));
chrome.action.onClicked.addListener(()=>chrome.tabs.create({url:'home.html'}));
chrome.commands.onCommand.addListener(()=>chrome.tabs.create({url:'home.html'}));
// Browser events observe page changes; optional DNR rules enforce enabled limits.
chrome.tabs.onUpdated.addListener((id,change)=> {
  if(change.url||change.title||change.status==='complete')serial(()=>tracker.pulse('page')).catch(()=>{});
  if(!change.url?.startsWith('http'))return;
  serial(async()=> {const data=await read();await settle(data);await enforceTab(await chrome.tabs.get(id),data);}).catch(()=>{});
});
chrome.webNavigation.onHistoryStateUpdated.addListener(details=>{if(details.frameId!==0)return;serial(async()=>{const data=await read();await settle(data);await enforceTab(await chrome.tabs.get(details.tabId),data);}).catch(()=>{});});
chrome.tabs.onRemoved.addListener(id=>serial(async()=>{await revoke(id);await tracker.pulse('close');}).catch(()=>{}));
chrome.tabs.onActivated.addListener(()=>serial(()=>tracker.pulse('tab')).catch(()=>{}));
chrome.windows.onFocusChanged.addListener(()=>serial(()=>tracker.pulse('window')).catch(()=>{}));
chrome.idle.onStateChanged.addListener(()=>serial(()=>tracker.pulse('idle')).catch(()=>{}));

const syncBridge=installSyncBridge({serial,read,afterRemote:async data=>{await armTimer(data.state);await armSchedules(data.settings,data.state);await rules(data);await enforceOpenTabs(data);await broadcastWidget(data);},onError:reportBackgroundError});
serial(()=>syncBridge.collect()).catch(reportBackgroundError);

async function settleTuition(){const saved=await chrome.storage.local.get(['suiteRecords','suiteDevice','suiteStatus']);const data=await read(),records={...saved.suiteRecords,...toShared(data,saved.suiteDevice||'browser',saved.suiteRecords||{})};const updates=[...tuitionUpdates(records),...tuitionTasks(records)].map(r=>({...r,updatedAt:clockNow(),rev:'tuition-'+crypto.randomUUID()}));if(!updates.length)return;await syncRequest('write',{records:updates});await syncBridge.receive({records:Object.fromEntries(updates.map(r=>[r.id,r])),status:saved.suiteStatus||{}});}

async function discoverPhysicalHost(){try{const r=await fetch('http://127.0.0.1:42319/regain/host',{signal:AbortSignal.timeout(1500)});if(!r.ok)return;const j=await r.json();if(j.hostId&&/^[a-zA-Z0-9_-]{8,100}$/.test(j.hostId))await chrome.storage.local.set({physicalHostId:j.hostId});}catch{}}
setInterval(discoverPhysicalHost,10000);discoverPhysicalHost();
