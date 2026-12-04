import {clockNow} from "../extension/sync-clock.js";
import {validateLessons} from '../extension/tuition-core.js';
import {excludedDuration,timerIntervals} from '../extension/timer-contract.js';
export {excludedDuration} from '../extension/timer-contract.js';
import {CATEGORIES} from './ecosystem.js';
export const VERSION = 1;
export const DEFAULT_SETTINGS = { name: 'Dhyan', autoStudyEnabled:true, autoController:'', weeklyGoal:840, dailyGoal: 120, focusMinutes: 25, breakMinutes: 5, longBreakMinutes:15, rounds:4, autoNextRound:false, hideStatusBar: true, timeFormat: '12h', batchCode: 'FR05', pageTransition: 'spring', glassFrost: 60 };
export const uid = () => globalThis.crypto?.randomUUID?.() || `${clockNow().toString(36)}-${Math.random().toString(36).slice(2)}`;
export const escapeHTML = (s = '') => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
export function remaining(timer, now = clockNow()) {
  if (!timer) return 0;
  if(timer.clockMode==='stopwatch') return Math.max(0,(timer.elapsedMs||0)+(timer.running?now-(timer.runningSince||timer.startedAt):0));
  return Math.max(0, Math.min(timer.totalMs, timer.running ? timer.endsAt - now : timer.remainingMs));
}
export function makeTimer(minutes, label, mode, device, now = clockNow()+1000) {
  const totalMs = Math.max(1, Math.min(1440, Number(minutes) || 25)) * 60000;
  return { id: uid(), label: String(label || 'Focus').slice(0, 120), mode: mode === 'break' ? 'break' : 'focus', totalMs, remainingMs: totalMs, endsAt: now + totalMs, startedAt: now, running: true, device,runEpoch:now,creditIntervals:[],segmentStartedAt:now };
}
export function pauseTimer(timer, now = clockNow()) {
  if(timer?.strict&&timer.running&&timer.endsAt>now)throw new Error('This strict session remains active until its timer ends.');
  if(timer.clockMode==='stopwatch')return {...timer,creditIntervals:timerIntervals(timer,now),running:false,elapsedMs:remaining(timer,now)};
  return { ...timer,creditIntervals:timerIntervals(timer,now),running: false, remainingMs: remaining(timer, now) };
}
export function resumeTimer(timer, now = clockNow()) {
  if(timer.clockMode==='stopwatch')return {...timer,running:true,runningSince:now,runEpoch:now,segmentStartedAt:now};
  return { ...timer,runEpoch:now,segmentStartedAt:now,running: true, endsAt: now + timer.remainingMs };
}

export function sessionFrom(timer, completed = false, now = clockNow()) {
  return { type: 'session',observedElapsed:timer.clockMode==='stopwatch'?remaining(timer,now):timer.totalMs-remaining(timer,completed?timer.endsAt:now),excludedMs:excludedDuration(timer,completed?timer.endsAt:now),creditIntervals:timerIntervals(timer,completed?timer.endsAt:now),tag: timer.tag||'Self study', label: timer.label, mode: timer.mode, startedAt: timer.startedAt, endedAt: completed ? timer.endsAt : now, durationMs: Math.max(0,(timer.clockMode==='stopwatch'?Math.min(86400000,remaining(timer,now)):(completed ? timer.totalMs : timer.totalMs - remaining(timer, now)))-excludedDuration(timer,completed?timer.endsAt:now)), completed, device: timer.device };
}
export function dayKey(time = clockNow()) {
  const d = new Date(time); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
}
export function recentDays(count = 7, now = clockNow()) {
  return Array.from({length:count}, (_, i) => { const d = new Date(now); d.setDate(d.getDate() - count + 1 + i); return {key:dayKey(d), label:d.toLocaleDateString('en', {weekday:'short'})}; });
}
export function summarize(records, now = clockNow()) {
  const sessions = Object.values(records).filter(r => r.type === 'session' && !r.deleted && r.mode === 'focus');
  const days = recentDays(7, now).map(d => ({...d, minutes:sessions.filter(s => dayKey(s.endedAt) === d.key).reduce((a,s)=>a+s.durationMs/60000,0)}));
  const totalMinutes = sessions.reduce((a,s)=>a+s.durationMs/60000,0);
  let streak=0; const date=new Date(now); const active=new Set(sessions.filter(s=>s.durationMs>=60000).map(s=>dayKey(s.endedAt)));
  if (!active.has(dayKey(date))) date.setDate(date.getDate()-1);
  while(active.has(dayKey(date))){streak++;date.setDate(date.getDate()-1);}
  return {sessions,days,totalMinutes,todayMinutes:days[6].minutes,streak,weekMinutes:days.reduce((a,d)=>a+d.minutes,0)};
}
export const formatMinutes = n => n >= 60 ? `${Math.floor(n/60)}h ${Math.floor(n%60)}m` : `${Math.floor(n)}m`;
export function parseTime24(hhmm = '18:00') {
  const m = /^(\d{1,2}):(\d{2})$/.exec(String(hhmm || '').trim());
  const h24 = m ? Math.min(23, Math.max(0, Number(m[1]))) : 18;
  const minute = m ? Math.min(59, Math.max(0, Number(m[2]))) : 0;
  const period = h24 >= 12 ? 'PM' : 'AM';
  const hour12 = h24 % 12 || 12;
  return { h24, hour12, minute, period, value: `${String(h24).padStart(2,'0')}:${String(minute).padStart(2,'0')}` };
}
export function toTime24(hour, minute, period = 'AM', format = '12h') {
  let h = Number(hour) || 0;
  const min = Math.min(59, Math.max(0, Number(minute) || 0));
  if (format === '12h') {
    h = Math.min(12, Math.max(1, h));
    if (period === 'PM' && h < 12) h += 12;
    if (period === 'AM' && h === 12) h = 0;
  } else {
    h = Math.min(23, Math.max(0, h));
  }
  return `${String(h).padStart(2,'0')}:${String(min).padStart(2,'0')}`;
}
export function formatTimeDisplay(hhmm, format = '12h') {
  if (!/^(?:[01]?\d|2[0-3]):[0-5]\d$/.test(String(hhmm || ''))) return String(hhmm || '');
  const p = parseTime24(hhmm);
  if (format === '24h') return p.value;
  return `${p.hour12}:${String(p.minute).padStart(2,'0')} ${p.period}`;
}
export function formatClock(ms,elapsed=false) { ms=Math.max(0,Number(ms)||0);const s=elapsed?Math.floor(ms/1000):Math.ceil(ms/1000);return `${String(Math.floor(s/60)).padStart(2,'0')}:${String(s%60).padStart(2,'0')}`; }
const boundedString = (x, n) => typeof x === 'string' && x.length <= n;
const finite = n => typeof n === 'number' && Number.isFinite(n);
export function validRecord(r) {
  if (!r || typeof r !== 'object' || !boundedString(r.id,160) || !/^[a-zA-Z0-9_-]+$/.test(r.id) || !finite(r.updatedAt) || !boundedString(r.rev,200)) return false;
  if (!['task','session','schedule','block','settings','control','activity','policy','classification','insight'].includes(r.type)) return false;
  if (!r.id.startsWith(r.type+'_')) return false;
  if (r.deleted) return true;
  if(r.type==='task') return boundedString(r.title,200) && typeof r.done==='boolean' && boundedString(r.date,10);
  if(r.type==='session') return boundedString(r.label,120) && ['focus','break'].includes(r.mode) && finite(r.durationMs) && r.durationMs>=0 && r.durationMs<=86400000 && finite(r.startedAt) && finite(r.endedAt);
  if(r.type==='schedule'&&r.kind==='tuition'){try{validateLessons(r.blocks);new Intl.DateTimeFormat('en',{timeZone:r.timeZone}).format();}catch{return false;}if(typeof r.autoCredit!=='boolean')return false;}
  if(r.type==='schedule') return boundedString(r.title,120) && /^(?:[01]\d|2[0-3]):[0-5]\d$/.test(r.time) && finite(r.minutes) && r.minutes>=1 && r.minutes<=1440 && Array.isArray(r.days) && (r.days.length>0||/^\d{4}-\d{2}-\d{2}$/.test(r.date||'')) && r.days.length<=7 && r.days.every(d=>Number.isInteger(d)&&d>=0&&d<=6) && typeof r.enabled==='boolean';
  if(r.type==='block') return boundedString(r.packageName,200) && /^[a-zA-Z0-9_.]+$/.test(r.packageName) && boundedString(r.title,120) && typeof r.enabled==='boolean' && (r.dailyMinutes===undefined||(finite(r.dailyMinutes)&&r.dailyMinutes>=0&&r.dailyMinutes<=1440));
  if(r.type==='settings') return boundedString(r.name,60) && finite(r.dailyGoal) && r.dailyGoal>=1 && r.dailyGoal<=1440 && finite(r.focusMinutes) && r.focusMinutes>=1 && r.focusMinutes<=1440 && finite(r.breakMinutes) && r.breakMinutes>=1 && r.breakMinutes<=1440 && typeof r.hideStatusBar==='boolean' && (r.rounds===undefined||(Number.isInteger(r.rounds)&&r.rounds>=1&&r.rounds<=12)) && (r.longBreakMinutes===undefined||(finite(r.longBreakMinutes)&&r.longBreakMinutes>=1&&r.longBreakMinutes<=1440)) && (r.timeFormat===undefined||['12h','24h'].includes(r.timeFormat)) && (r.batchCode===undefined||boundedString(r.batchCode,30)) && (r.pageTransition===undefined||['spring','fade','none'].includes(r.pageTransition)) && (r.glassFrost===undefined||(finite(r.glassFrost)&&r.glassFrost>=0&&r.glassFrost<=100));
  if(r.type==='activity')return boundedString(r.device,100)&&['android','browser','windows'].includes(r.source)&&/^\d{4}-\d{2}-\d{2}$/.test(r.day)&&boundedString(r.label,240)&&boundedString(r.app,200)&&CATEGORIES.includes(r.category)&&finite(r.durationMs)&&r.durationMs>=0&&r.durationMs<=86400000&&finite(r.startedAt)&&finite(r.endedAt);
  if(r.type==='classification')return boundedString(r.app,200)&&CATEGORIES.includes(r.category)&&boundedString(r.reason,200);
  if(r.type==='insight')return boundedString(r.text,3000)&&boundedString(r.day,10);
  if(r.type==='policy')return ['always','focus'].includes(r.shortMode)&&['dark','light','system','bw'].includes(r.theme)&&['off','block','allow'].includes(r.siteMode)&&['off','focus','always'].includes(r.siteProtection)&&['shorts','reels','youtubeFeed','instagramFeed','strictDefault','overlay','tracking','aiEnabled'].every(k=>typeof r[k]==='boolean')&&['blockedSites','allowedSites','siteLimits'].every(k=>Array.isArray(r[k])&&r[k].length<=200);
  if(r.type==='control') {
    if(r.timer===null)return true;
    const t=r.timer;
    return !!t && (t.clockMode===undefined||['countdown','stopwatch'].includes(t.clockMode)) && (t.clockMode!=='stopwatch'||(finite(t.elapsedMs)&&t.elapsedMs>=0&&finite(t.runningSince))) && boundedString(t.id,100) && /^[a-zA-Z0-9_-]+$/.test(t.id) && boundedString(t.label,120) && ['focus','break'].includes(t.mode) && finite(t.totalMs) && t.totalMs>=60000 && t.totalMs<=86400000 && finite(t.remainingMs) && t.remainingMs>=0 && t.remainingMs<=t.totalMs && finite(t.endsAt) && finite(t.startedAt) && typeof t.running==='boolean' && boundedString(t.device,100);
  }
  return false;
}
export function parseBackup(text) {
  const b=JSON.parse(text);if(b.version!==VERSION||!Array.isArray(b.records)||b.records.length>10000)throw new Error('This is not a supported Regain Dhyan backup.');
  if(!b.records.every(validRecord))throw new Error('The backup has an invalid record. Nothing was imported.');
  return b.records;
}
export function newer(a,b) {return !b || a.updatedAt>b.updatedAt || (a.updatedAt===b.updatedAt&&a.rev>b.rev);}
export function mergeRemote(records, incoming, outbox={}) {
  const merged={...records};
  for(const r of incoming) if(validRecord(r) && (!outbox[r.id] || newer(r,outbox[r.id])) && newer(r,merged[r.id])) merged[r.id]=r;
  return merged;
}
