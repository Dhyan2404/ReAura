import {clockNow} from "./sync-clock.js";
import {emptyActivity,classify,addTime,prune,capStatus,domainMatch,canonicalTitle} from './activity-core.js';
import {safePageURL} from './gemini.js';
export function createTracker(api,{readSettings,onCapsChange,onAlert,enrich,onSample}){
  async function stored(){const d=await api.storage.local.get('activity');return {...emptyActivity(),...d.activity};}
  async function target(settings,old){
    if(!settings.trackingEnabled)return {status:'Tracking paused'};
    const idle=await api.idle.queryState(settings.idleSeconds);if(idle!=='active')return {status:idle==='locked'?'Computer locked':'Idle — timing paused'};
    const win=await api.windows.getLastFocused({populate:true});if(!win?.focused)return {status:'Browser is not in focus'};
    const tab=win.tabs?.find(t=>t.active);if(!tab||tab.incognito)return {status:tab?.incognito?'Private window excluded':'No active tab'};
    let u;try{u=new URL(tab.url);}catch(_){return {status:'Browser page excluded'};}
    if(!['http:','https:'].includes(u.protocol))return {status:'Dashboard / browser page excluded'};
    if(domainMatch(u.hostname,settings.excludedTrackingSites))return {status:'This website is excluded'};
    const hiddenTitle=domainMatch(u.hostname,settings.privateTitleSites),vid=u.searchParams.get('v');const identityURL=u.origin+u.pathname+(domainMatch(u.hostname,['youtube.com'])&&u.pathname==='/watch'&&/^[\w-]{11}$/.test(vid||'')?'?v='+vid:'');const digest=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(identityURL)),pageKey=[...new Uint8Array(digest)].map(n=>n.toString(16).padStart(2,'0')).join('');const title=settings.captureTitles&&!hiddenTitle?(tab.status==='loading'?(old?.pageKey===pageKey?old.title||'':''):String(tab.title||'').slice(0,240)):'';
    const approved=await api.storage.session.get('approvals');
    let classification=classify(u.hostname,title,settings,{path:u.pathname,verified:approved.approvals?.[tab.id]?.id===vid&&!!vid});
    if(enrich&&!settings.categoryRules.some(r=>domainMatch(u.hostname,[r.host])))classification=await enrich({url:safePageURL(tab.url),title,private:hiddenTitle},settings,classification);
    return {status:'Tracking the active tab',tabId:tab.id,host:u.hostname,title,pageKey,context:domainMatch(u.hostname,['instagram.com'])&&u.pathname.startsWith('/direct/')?'messages':'',...classification};
  }
  async function pulse(reason='tick'){
    const settings=await readSettings(),now=clockNow(),activity=await stored();
    const session=await api.storage.session.get('activityCursor'),old=session.activityCursor;
    const before=capStatus(activity,settings,now).filter(l=>l.blocked).map(l=>l.host).join('|');
    if(old&&settings.trackingEnabled)addTime(activity,old,now);
    let next;try{next=await target(settings,old);}catch(_){next={status:'Waiting for the browser'};}
    const identity=t=>t?[t.tabId,t.host,t.pageKey,canonicalTitle(t.title).toLowerCase(),t.context].join('|'):'';
    let cursor=null;
    if(next.host){const same=identity(old)===identity(next);cursor={...next,hostId:(await api.storage.local.get("physicalHostId")).physicalHostId||"",at:now,visit:same?old.visit:crypto.randomUUID()};if(reason==='tab'&&old?.tabId!==next.tabId)activity.switches.push({at:now});}
    activity.status=next.status;activity.lastCheckpoint=now;prune(activity,settings,now);
    await api.storage.session.set({activityCursor:cursor});
    const caps=capStatus(activity,settings,now),after=caps.filter(l=>l.blocked).map(l=>l.host).join('|');
    if(settings.limitWarnings){
      for(const cap of caps){const key=keyFor(now)+':limit:'+cap.host;if(cap.usedMs>=cap.limitMs*.8&&!activity.alerts[key]){activity.alerts[key]=true;await onAlert('Website allowance nearly used',`${cap.host}: ${Math.ceil(cap.remainingMs/60000)} minutes remain today.`);}}
      const distraction=activity.segments.filter(r=>r.day===keyFor(now)&&r.category==='distraction').reduce((a,r)=>a+r.ms,0),key=keyFor(now)+':budget';
      if(distraction>=settings.distractionBudget*60000&&!activity.alerts[key]){activity.alerts[key]=true;await onAlert('Distraction budget reached',`You’ve used your ${settings.distractionBudget}-minute distraction budget today.`);}
    }
    await api.storage.local.set({activity});if(onSample)await onSample(next);if(before!==after)await onCapsChange();return activity;
  }
  return {pulse,stored,reset:async()=>{await api.storage.session.set({activityCursor:null});}};
}
function keyFor(n){const d=new Date(n);return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;}
