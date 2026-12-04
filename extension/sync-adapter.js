import {clockNow} from "./sync-clock.js";
// Stable record IDs let the original extension keep its existing storage layout.
export const cleanID=value=>String(value).replace(/[^a-zA-Z0-9_-]/g,'_').slice(0,135);
const key=(prefix,id)=>String(id).startsWith(prefix+'_')?cleanID(id):prefix+'_'+cleanID(id);
const canonical=value=>Array.isArray(value)?value.map(canonical):value&&typeof value==='object'?Object.fromEntries(Object.entries(value).sort(([a],[b])=>a.localeCompare(b)).map(([k,v])=>[k,canonical(v)])):value;
export const fingerprint=r=>JSON.stringify(canonical(Object.fromEntries(Object.entries(r||{}).filter(([k])=>!['updatedAt','rev'].includes(k)))));

const hash=s=>{let h=2166136261;for(let i=0;i<s.length;i++){h^=s.charCodeAt(i);h=Math.imul(h,16777619);}return (h>>>0).toString(36);};
export function toShared(data,device,known={}){
 const {state={},settings={},activity={}}=data,rows={};
 for(const t of state.tasks||[]){const id=key('task',t.syncId||t.id);rows[id]={...known[id],id,type:'task',title:String(t.text).slice(0,200),done:!!t.done,parentId:t.parentId||known[id]?.parentId||'',date:t.date||known[id]?.date||'',priority:t.priority||known[id]?.priority||2,deleted:false};}
 for(const s of settings.schedules||[]){const id=key('schedule',s.syncId||s.id);rows[id]={...known[id],...(s.kind==='tuition'?{kind:s.kind,blocks:s.blocks,timeZone:s.timeZone,autoCredit:s.autoCredit,startDate:s.startDate,createdAt:s.createdAt,skipDates:s.skipDates||[],...(s.source?{source:s.source}:{}),...(s.batchCode?{batchCode:s.batchCode}:{}),...(s.weekLabel?{weekLabel:s.weekLabel}:{})}:{}),id,type:'schedule',title:String(s.label||s.subject||'Focus').slice(0,120),subject:s.subject||'Focus',time:s.time,date:s.date||'',minutes:s.minutes,days:s.days||[],enabled:!!s.enabled,strict:!!s.strict,reminderOnly:!!s.reminderOnly,deleted:false};}
 const profile=known.settings_profile||{};rows.settings_profile={...profile,id:'settings_profile',type:'settings',name:String(settings.name||profile.name||'Dhyan').slice(0,60),dailyGoal:settings.goalMinutes||profile.dailyGoal||120,focusMinutes:settings.focusMinutes||25,breakMinutes:settings.breakMinutes||5,longBreakMinutes:settings.longBreakMinutes||15,rounds:settings.rounds||4,autoNextRound:!!settings.autoNextRound,hideStatusBar:profile.hideStatusBar??true,timeFormat:settings.clock24?'24h':'12h',batchCode:String(settings.batchCode||profile.batchCode||'FR05').slice(0,30),pageTransition:settings.pageTransition||profile.pageTransition||'spring',glassFrost:Number.isFinite(Number(settings.glassFrost))?Number(settings.glassFrost):(profile.glassFrost??60)};
 const t=state.timer;
 rows.control_timer={id:'control_timer',type:'control',...(state.timerTransitionFrom&&known.control_timer?.timer?.id===state.timerTransitionFrom?{transitionFrom:state.timerTransitionFrom}:{}),timer:t?{
  runEpoch:t.runEpoch||t.startedAt,creditIntervals:t.creditIntervals||[],segmentStartedAt:t.segmentStartedAt||t.startedAt,tag:t.tag||'Self study',...(Array.isArray(t.blockedApps)?{blockedApps:t.blockedApps}:{}),
  id:cleanID(t.sharedId||(t.phase==='break'?t.runId+'_break_'+t.startedAt:t.runId)),label:String(t.subject||'Focus').slice(0,120),mode:t.phase==='break'?'break':'focus',clockMode:t.mode==='stopwatch'?'stopwatch':'countdown',totalMs:t.mode==='stopwatch'?86400000:Math.min(86400000,t.syncTotalMs||((t.endsAt||clockNow()+60000)-t.startedAt)+(t.elapsedMs||0)),remainingMs:t.mode==='stopwatch'?0:t.paused?Math.max(0,t.remainingMs||0):Math.min(86400000,t.syncTotalMs||((t.endsAt||clockNow()+60000)-t.startedAt)+(t.elapsedMs||0)),endsAt:t.endsAt||0,startedAt:t.originStartedAt||t.startedAt,running:!t.paused,device:t.syncDevice||device,strict:!!t.strict,elapsedMs:t.elapsedMs||0,runningSince:t.startedAt,excludedMs:t.excludedMs||0,creditPaused:!!t.creditPaused,creditCheckedAt:t.creditCheckedAt||0,autoPaused:!!t.autoPaused,pauseReason:t.pauseReason||'',autoManaged:!!t.autoManaged,extensionMode:t.mode,round:t.round||1,rootId:t.rootId||t.runId,focusStrict:!!t.focusStrict,pomodoro:t.pomodoro||{focusMinutes:settings.focusMinutes||25,breakMinutes:settings.breakMinutes||5,longBreakMinutes:settings.longBreakMinutes||15,rounds:settings.rounds||4,autoNextRound:!!settings.autoNextRound}
 }:null};
 for(const run of state.focusRuns||[]){const id=key('session',run.id);rows[id]={...known[id],id,type:'session',label:String(run.subject).slice(0,120),mode:'focus',...(run.creditIntervals?{creditIntervals:run.creditIntervals}:{}),startedAt:run.start,endedAt:run.end,durationMs:Math.min(86400000,Math.max(0,run.ms||0)),observedElapsed:run.observedElapsed??(run.ms||0)+(run.excludedMs||0),excludedMs:run.excludedMs||0,completed:run.status==='completed',device:known[id]?.device||device,deleted:false};}

 const common=known.policy_main||{};
 rows.policy_main={...common,id:'policy_main',type:'policy',shorts:!!settings.youtube,reels:!!settings.instagram,youtubeFeed:!!settings.hideYTHome,instagramFeed:!!settings.sharedInstagramFeed,shortMode:settings.shortProtection||common.shortMode||'always',strictDefault:common.strictDefault||false,overlay:common.overlay??true,overlaySize:common.overlaySize||72,tracking:settings.trackingEnabled!==false,aiEnabled:!!settings.aiEnabled,theme:settings.ecosystemTheme||common.theme||'light',siteMode:({blacklist:'block',whitelist:'allow',off:'off'})[settings.websiteMode]||'off',siteProtection:settings.protection||'off',blockedSites:settings.blockSites||[],allowedSites:settings.allowSites||[],siteLimits:settings.siteLimits||[]};
 // Only aggregate domain + category is synced. Titles, full URLs and private-window data are excluded.
 for(const r of activity.segments||[]){const id='activity_'+cleanID(device)+'_'+r.day+'_'+hash(r.host+'|'+r.category+'|'+(r.hostId||data.hostId||''));const row=rows[id]||(rows[id]={id,type:'activity',source:'browser',device,app:r.host,label:r.host,category:r.category,day:r.day,durationMs:0,startedAt:r.start,endedAt:r.end,ai:!!r.ai,manual:!!r.manual});row.hostId=r.hostId||data.hostId||known[id]?.hostId||"";row.intervals??=[];row.intervals.push({start:r.start,end:r.end});row.durationMs+=r.ms;row.startedAt=Math.min(row.startedAt,r.start);row.endedAt=Math.max(row.endedAt,r.end);}
 return rows;
}
export function applyShared(data,records,now=clockNow()){
 const state=structuredClone(data.state),settings=structuredClone(data.settings),rows=Object.values(records);
 const byType=t=>rows.filter(r=>r.type===t&&!r.deleted);
 const ids=new Set(rows.filter(r=>r.type==='task').map(r=>r.id));
 state.tasks=(state.tasks||[]).filter(t=>!ids.has(key('task',t.syncId||t.id)));
 for(const t of byType('task'))state.tasks.push({id:t.id,syncId:t.id,text:t.title,done:t.done,parentId:t.parentId||'',date:t.date,priority:t.priority||2});
 const schedules=new Set(rows.filter(r=>r.type==='schedule').map(r=>r.id));
 settings.schedules=(settings.schedules||[]).filter(s=>!schedules.has(key('schedule',s.syncId||s.id)));
 for(const s of byType('schedule'))settings.schedules.push({...s,id:s.id,syncId:s.id,label:s.title,subject:s.subject||s.title,time:s.time,minutes:s.minutes,days:s.days,date:s.date||'',enabled:s.enabled,strict:!!s.strict,reminderOnly:!!s.reminderOnly});
 if(records.control_timer&&!records.control_timer.deleted){
  const t=records.control_timer.timer,old=state.timer;state.timerTransitionFrom=records.control_timer.transitionFrom||null;
  if(!t)state.timer=null;
  else{const runId=t.rootId||(t.mode==='break'?t.id.split('_break_')[0]:t.id),same=old?.runId===runId&&old?.phase===t.mode;
   state.timer={...(same?old:{}),runEpoch:t.runEpoch||t.startedAt,creditIntervals:t.creditIntervals||[],segmentStartedAt:t.segmentStartedAt||t.startedAt,tag:t.tag||'Self study',...(Array.isArray(t.blockedApps)?{blockedApps:t.blockedApps}:{}),runId,sharedId:t.id,rootId:t.rootId||runId,pomodoro:t.pomodoro,focusStrict:!!t.focusStrict,phase:t.mode,mode:t.clockMode==='stopwatch'?'stopwatch':t.extensionMode||'countdown',excludedMs:t.excludedMs||0,creditPaused:!!t.creditPaused,creditCheckedAt:t.creditCheckedAt||0,autoPaused:!!t.autoPaused,pauseReason:t.pauseReason||'',autoManaged:!!t.autoManaged,subject:t.label,originStartedAt:t.startedAt,startedAt:t.runningSince||t.startedAt,creditedUntil:same?old.creditedUntil:now,creditedMs:same?old.creditedMs||0:Math.max(0,(t.clockMode==='stopwatch'?(t.elapsedMs||0)+(t.running?Math.max(0,now-(t.runningSince||t.startedAt)):0):t.totalMs-(t.running?t.endsAt-now:t.remainingMs))-(t.excludedMs||0)),endsAt:t.clockMode==='stopwatch'?null:t.endsAt,paused:!t.running,remainingMs:t.remainingMs,strict:!!t.strict,round:t.round||1,elapsedMs:t.elapsedMs||0,syncTotalMs:t.totalMs,syncDevice:t.device,notes:old?.notes||'',intention:old?.intention||'',distractions:old?.distractions||0};
  }
 }
 for(const r of rows.filter(x=>x.type==='session')){
  const id=r.id.slice(8);const old=(state.focusRuns||[]).find(x=>x.id===id)||{};
  state.focusRuns=(state.focusRuns||[]).filter(x=>x.id!==id);state.sessions=(state.sessions||[]).filter(x=>x.runId!==id);
  if(!r.deleted&&r.mode==='focus'){
   state.focusRuns.push({...old,creditIntervals:r.creditIntervals,id,observedElapsed:r.observedElapsed,excludedMs:r.excludedMs||0,subject:r.label,mode:old.mode||'countdown',start:r.startedAt,end:r.endedAt,ms:r.durationMs,status:r.completed?'completed':'finished',rating:old.rating||0,review:old.review||'',notes:old.notes||'',intention:old.intention||'',distractions:old.distractions||0});
   const d=new Date(r.endedAt),day=`${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
   state.sessions.push({id:'shared_'+id,runId:id,subject:r.label,day,start:r.startedAt,end:r.endedAt,ms:r.durationMs,mode:'countdown'});
  }
 }
 const profile=records.settings_profile;if(profile&&!profile.deleted)Object.assign(settings,{name:profile.name,goalMinutes:profile.dailyGoal,focusMinutes:profile.focusMinutes,breakMinutes:profile.breakMinutes,longBreakMinutes:profile.longBreakMinutes||15,rounds:profile.rounds||4,autoNextRound:!!profile.autoNextRound,...(profile.timeFormat?{clock24:profile.timeFormat==='24h'}:{}),...(profile.batchCode?{batchCode:profile.batchCode}:{}),...(profile.pageTransition?{pageTransition:profile.pageTransition}:{}),...(profile.glassFrost!==undefined?{glassFrost:profile.glassFrost}:{})});
 const p=records.policy_main;if(p&&!p.deleted)Object.assign(settings,{youtube:p.shorts,instagram:p.reels||p.instagramFeed,reelsOnly:!p.instagramFeed,sharedInstagramFeed:p.instagramFeed,shortProtection:p.shortMode,hideYTHome:p.youtubeFeed,trackingEnabled:p.tracking,aiEnabled:p.aiEnabled,ecosystemTheme:p.theme,websiteMode:({block:'blacklist',allow:'whitelist',off:'off'})[p.siteMode],protection:p.siteProtection,blockSites:p.blockedSites,allowSites:p.allowedSites,siteLimits:p.siteLimits});
 for(const c of byType("classification").filter(r=>r.manual).sort((a,b)=>a.updatedAt-b.updatedAt)){if(/^[a-z0-9.-]+\.[a-z]{2,}$/i.test(c.app)){settings.categoryRules=(settings.categoryRules||[]).filter(r=>r.host!==c.app);settings.categoryRules.push({host:c.app,category:c.category,subject:"",label:c.app});}}
 return {state,settings,activity:data.activity};
}
export function diffShared(current,baseline){
 const changes=[];
 for(const [id,r] of Object.entries(current))if(fingerprint(r)!==fingerprint(baseline[id]))changes.push(r);
 for(const [id,r] of Object.entries(baseline))if(!current[id]&&['task','schedule','session','activity'].includes(r.type))changes.push({...r,deleted:true});
 return changes;
}
