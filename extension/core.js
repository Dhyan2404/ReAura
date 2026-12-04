import {clockNow} from "./sync-clock.js";
import {validateLessons,dateInZone,zonedTime} from './tuition-core.js';
import {STUDIO_DEFAULTS,validateStudio} from './studio-core.js';
import {LUX_DEFAULTS,validateLux,shelfState} from './lux-core.js';
import {FOCUS_DEFAULTS,validateFocus,focusState,effectiveSettings,exceptionHosts,validDate} from './focus-core.js';
import {TRACK_DEFAULTS,validateTracking} from './activity-core.js';
export const DEFAULT_SETTINGS = {
  ...TRACK_DEFAULTS,...FOCUS_DEFAULTS,...LUX_DEFAULTS,...STUDIO_DEFAULTS,
  ecosystemTheme:'dark',glassRestored9:true,shortProtection:'always',reelsOnly:false,sharedInstagramFeed:false,
  name: 'Dhyan', track: 'Class 11 · JEE', batchCode: 'FR05', goalMinutes: 240, theme: 'regain', webgl: true,
  reducedMotion: false, sounds: true, subjects: ['Physics', 'Chemistry', 'Maths', 'Revision'],
  focusMinutes: 50, breakMinutes: 10, longBreakMinutes: 25, rounds: 4,
  behaviorVersion:3, protection: 'off', websiteMode: 'off', focusWhitelist: false,
  allowSites: ['youtube.com','youtu.be','instagram.com','google.com','docs.google.com','classroom.google.com','drive.google.com','wikipedia.org','khanacademy.org','ncert.nic.in','desmos.com','gtu.ac.in','aakash.ac.in'],
  blockSites: ['tiktok.com','facebook.com','x.com','twitter.com','reddit.com','netflix.com','twitch.tv'],
  youtube: false, hideYTComments: false, hideYTHome: false, channelsOnly: false,
  channels: [],
  titleRules: [
    '\\b(?:std\\.?|standard|class|grade)\\s*[-:]?\\s*(?:[1-9]|1[0-2]|xi|xii)\\b',
    '\\b(?:chapter|chap\\.?|ch\\.?)\\s*[-:#]?\\s*\\d+\\b',
    '\\b(?:jee|neet|ncert|gseb|cbse|gtu)\\b',
    '\\b(?:physics|chemistry|mathematics|maths|biology|dbms|adms)\\b',
    '\\b(?:project management|database management|digital fundamentals)\\b'
  ],
  denyRules: ['\\b(?:shorts|vlog|prank|comedy|reaction|gaming|gameplay|trailer|music video|entertainment)\\b'],
  instagram: false, instagramMode: 'messages', schedules: [],
  links: [
    {label:'Physics lectures', url:'https://www.youtube.com/results?search_query=class+11+physics+chapter'},
    {label:'Chemistry lectures', url:'https://www.youtube.com/results?search_query=class+11+chemistry+chapter'},
    {label:'Maths practice', url:'https://www.youtube.com/results?search_query=class+11+maths+chapter'},
    {label:'NCERT', url:'https://ncert.nic.in/textbook.php'},
    {label:'Google Classroom', url:'https://classroom.google.com/'},
    {label:'Instagram messages', url:'https://www.instagram.com/direct/inbox/'}
  ]
};
export const clone = x => JSON.parse(JSON.stringify(x));
export const normalize = s => String(s || '').normalize('NFKC').trim().replace(/\s+/g,' ').toLowerCase();
export function dayKey(time = clockNow()) { const d = new Date(time); return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`; }
export function domain(raw) {
  let s = String(raw).trim().replace(/^\*\./,'');
  if (!s) throw new Error('A website domain cannot be empty.');
  try {
    const u = new URL(s.includes('://') ? s : 'https://' + s);
    if (!['https:','http:'].includes(u.protocol) || u.username || u.password || u.port || (u.pathname !== '/' && u.pathname !== '') || u.search || u.hash) throw 0;
    s = u.hostname.toLowerCase();
    if (!/^(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\.)+[a-z0-9-]+$/.test(s)) throw 0;
    return s;
  } catch (_) { throw new Error(`Use a domain only, such as youtube.com (received ${raw}).`); }
}
export function matchesDomain(host, list) { return list.some(d => host === d || host.endsWith('.'+d)); }
export function protectionOn(settings, state) { settings=effectiveSettings(settings,state);return settings.protection === 'always' || (settings.protection === 'focus' && state.timer?.phase === 'focus' && !state.timer.paused); }
export function websiteMode(settings, state) { settings=effectiveSettings(settings,state);return settings.focusWhitelist && state.timer?.phase === 'focus' && !state.timer.paused ? 'whitelist' : settings.websiteMode; }
export function siteAllowed(host, settings, state) {
  settings=effectiveSettings(settings,state);if(matchesDomain(host,exceptionHosts(state)))return true;
  if (!protectionOn(settings,state)) return true;
  const mode = websiteMode(settings,state);
  if (mode === 'off') return true;
  if (matchesDomain(host, settings.blockSites)) return false;
  return mode !== 'whitelist' || matchesDomain(host,settings.allowSites);
}
export function approvedVideo(title, channel, handle, settings) {
  if (!title || settings.denyRules.some(s => new RegExp(s,'iu').test(title))) return false;
  const approved = settings.channels.some(s => normalize(s) === normalize(channel) || (s.startsWith('@') && normalize(s) === normalize(handle)));
  return settings.channelsOnly ? approved : approved || settings.titleRules.some(s => new RegExp(s,'iu').test(title));
}
export function validateSettings(input) {
  const s=clone(DEFAULT_SETTINGS);for(const k of Object.keys(s))if(k in (input||{}))s[k]=input[k];
  for (const k of ['goalMinutes','focusMinutes','breakMinutes','longBreakMinutes','rounds']) {
    s[k] = Number(s[k]);
    const max = k === 'rounds' ? 12 : 1440;
    if (!Number.isFinite(s[k]) || s[k] < 1 || s[k] > max) throw new Error(`${k} must be between 1 and ${max}.`);
  }
  if (!['always','focus','off'].includes(s.protection) || !['off','blacklist','whitelist'].includes(s.websiteMode) || !['messages','profiles'].includes(s.instagramMode) || !['regain','aurora','sunset','midnight','nebula','glacier','moonrise','bw'].includes(s.theme)) throw new Error('Invalid protection or theme selection.');
  s.name = String(s.name).trim().slice(0,40) || 'Dhyan'; s.track = String(s.track).slice(0,80); s.batchCode = String(s.batchCode || 'FR05').trim().toUpperCase().slice(0,30) || 'FR05';
  for (const k of ['youtube','hideYTComments','hideYTHome','channelsOnly','instagram','focusWhitelist','webgl','sounds','reducedMotion']) s[k] = !!s[k];
  for (const k of ['allowSites','blockSites']) {
    if (!Array.isArray(s[k]) || s[k].length > 200) throw new Error('Keep each website list under 200 domains.');
    s[k] = [...new Set(s[k].map(domain))];
  }
  for (const k of ['titleRules','denyRules','channels','subjects']) {
    if (!Array.isArray(s[k]) || s[k].length > 100) throw new Error(`Invalid ${k} list.`);
    s[k] = s[k].map(x => String(x).trim()).filter(Boolean);
    if (s[k].some(x => x.length > 300)) throw new Error('Keep each rule under 300 characters.');
  }
  if (!s.subjects.length) throw new Error('Add at least one subject.');
  for (const k of ['titleRules','denyRules']) s[k].forEach(r => { try { new RegExp(r,'iu'); } catch (_) { throw new Error(`Invalid title pattern: ${r}`); } });
  if (s.channelsOnly && !s.channels.length) throw new Error('Add approved channels before selecting channels only.');
  if (!Array.isArray(s.links) || s.links.length > 30) throw new Error('Keep at most 30 study links.');
  s.links = s.links.map(l => { const u = new URL(l.url); if (!['https:','http:'].includes(u.protocol)) throw new Error('Study links must use http or https.'); return {label:String(l.label).slice(0,60),url:u.href}; });
  if (!Array.isArray(s.schedules) || s.schedules.length > 30) throw new Error('Keep at most 30 schedules.');
  s.schedules = s.schedules.map((x,i) => {
    const v = {id:String(x.id || i),subject:String(x.subject).slice(0,80),time:String(x.time),days:x.days,minutes:Number(x.minutes),strict:!!x.strict,enabled:x.enabled !== false,label:String(x.label||'').slice(0,80),date:String(x.date||''),reminderOnly:!!x.reminderOnly};
    if (!/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(v.time) || !Array.isArray(v.days) || (!v.date&&!v.days.length) || v.days.some(d => !Number.isInteger(d) || d<0 || d>6) || !Number.isFinite(v.minutes) || v.minutes<1 || v.minutes>1440) throw new Error('Schedules need a valid time, weekday and duration.');
    if(x.kind==='tuition'){validateLessons(x.blocks);new Intl.DateTimeFormat('en',{timeZone:x.timeZone}).format();Object.assign(v,{kind:x.kind,blocks:x.blocks,timeZone:x.timeZone,autoCredit:!!x.autoCredit,startDate:x.startDate,createdAt:x.createdAt,skipDates:x.skipDates||[]});}
    if(v.date&&!validDate(v.date))throw new Error('Use a valid one-off date.');return v;
  });
  return validateStudio(validateLux(validateFocus(validateTracking(s,domain),domain),domain));
}
export function videoId(raw) {
  try {const u=new URL(raw);if(!/(^|\.)youtube\.com$/.test(u.hostname)||u.pathname!=='/watch')return '';const id=u.searchParams.get('v')||'';return /^[\w-]{11}$/.test(id)?id:'';}catch(_){return '';}
}
export function instagramAllowed(path,settings) {
  if(settings.reelsOnly)return !/^\/reels?(\/|$)/.test(path);
  return /^\/(accounts|challenge|oauth|auth)(\/|$)/.test(path)||path.startsWith('/direct/')||settings.instagramMode==='profiles'&&/^\/(?!reels?\b|explore\b|stories\b|p\b|tv\b)[\w.]+\/?$/.test(path);
}
export function youtubeHome(settings){return 'https://www.youtube.com/results?search_query='+encodeURIComponent(settings.track+' '+settings.subjects[0]+' lecture');}
export function policyKey(settings,state){return JSON.stringify({exceptions:exceptionHosts(state),profile:effectiveSettings(settings,state),enabled:protectionOn(settings,state),mode:websiteMode(settings,state),allow:settings.allowSites,deny:settings.blockSites,youtube:settings.youtube,channels:settings.channels,titles:settings.titleRules,denied:settings.denyRules,only:settings.channelsOnly,instagram:settings.instagram,igMode:settings.instagramMode,home:settings.hideYTHome});}
export function makeRules(settings, state, extensionBase='chrome-extension://study-glass/') {
  settings=effectiveSettings(settings,state);if (!protectionOn(settings,state)) return [];
  const rules = []; let id = 1;
  const redirect = (condition,priority=100) => rules.push({id:id++,priority,action:{type:'redirect',redirect:{extensionPath:'/blocked.html'}},condition:{...condition,resourceTypes:['main_frame']}});
  const mode = websiteMode(settings,state);
  if (mode === 'whitelist') {
    const c = {urlFilter:'|http'}; if (settings.allowSites.length) c.excludedRequestDomains = settings.allowSites;
    redirect(c);
    rules.push({id:id++,priority:10,action:{type:'block'},condition:{...c,resourceTypes:['sub_frame']}});
  }
  if (mode !== 'off' && settings.blockSites.length) {
    redirect({requestDomains:settings.blockSites});
    rules.push({id:id++,priority:110,action:{type:'block'},condition:{requestDomains:settings.blockSites,excludedResourceTypes:['main_frame']}});
  }
  if (settings.youtube) redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?youtube\\.com/shorts(/|\\?|$)'},200);
  if(settings.instagram&&settings.reelsOnly)redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?instagram\\.com/reels?(/|\\?|$)'},200);
  if (settings.instagram&&!settings.reelsOnly) {
    redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?instagram\\.com/(reels?|explore|stories|p|tv)(/|\\?|$)'},200);
    redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?instagram\\.com/?(\\?.*)?$'},200);
  }
  if(settings.feedFacebook)redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?facebook\\.com/reels?(/|\\?|$)'},200);
  if(settings.feedSnapchat)redirect({regexFilter:'^https?://([a-z0-9-]+\\.)?snapchat\\.com/spotlight(/|\\?|$)'},200);
  return rules;
}
export function nextSchedule(schedule, now = clockNow(), skips=[]) {
  if(schedule.kind==='tuition'){const today=dateInZone(now,schedule.timeZone);for(let i=0;i<15;i++){const d=new Date(today+'T12:00:00Z');d.setUTCDate(d.getUTCDate()+i);const date=d.toISOString().slice(0,10);if(date<(schedule.startDate||date)||(schedule.skipDates||[]).includes(date)||!schedule.days.includes(d.getUTCDay()))continue;const time=zonedTime(date,schedule.time,schedule.timeZone);if(time>now&&!skips.some(x=>x.id===schedule.id&&x.at===time))return time;}return null;}

  const [h,m] = schedule.time.split(':').map(Number);
  if(schedule.date){const d=new Date(schedule.date+'T00:00:00');d.setHours(h,m,0,0);return d.getTime()>now&&!skips.some(x=>x.id===schedule.id&&x.at===+d)?+d:null;}
  for (let n=0;n<15;n++) {
    const d = new Date(now); d.setDate(d.getDate()+n); d.setHours(h,m,0,0);
    if (d.getTime()>now && schedule.days.includes(d.getDay())&&!skips.some(x=>x.id===schedule.id&&x.at===+d)) return d.getTime();
  }
  return null;
}
export function emptyState() { return {...focusState(),...shelfState(),timer:null, sessions:[], tasks:[], blockedCount:0, notice:'', readyRound:1}; }
export function credit(state, until) {
  const t = state.timer;
  if (!t || t.phase !== 'focus' || t.paused) return;if(t.creditPaused){t.creditedUntil=until;return;}
  let start = t.creditedUntil || t.startedAt, end = Math.min(until, t.endsAt || until);
  if (end <= start) return;
  // Split at local midnight so daily goals are accurate for overnight study sessions.
  while (start < end) {
    const midnight = new Date(start); midnight.setHours(24,0,0,0);
    const partEnd = Math.min(end,midnight.getTime());
    state.sessions.push({id:`${start}-${partEnd}`,subject:t.subject,day:dayKey(start),start,end:partEnd,ms:partEnd-start,mode:t.mode,runId:t.sharedId||t.runId||''});t.creditedMs=(t.creditedMs||0)+partEnd-start;
    start = partEnd;
  }
  t.creditedUntil = end;
  state.sessions = state.sessions.slice(-2000);
}
export function totals(state, now = clockNow()) {
  const days={}, subjects={};
  for (const row of state.sessions) { days[row.day]=(days[row.day]||0)+row.ms; if(row.day===dayKey(now)) subjects[row.subject]=(subjects[row.subject]||0)+row.ms; }
  const t=state.timer;
  if(t?.phase==='focus' && !t.paused) {
    let start=t.creditedUntil||t.startedAt, end=Math.min(now,t.endsAt||now);
    while(start<end) {const d=new Date(start);d.setHours(24,0,0,0);const e=Math.min(end,d.getTime());const key=dayKey(start);days[key]=(days[key]||0)+e-start;if(key===dayKey(now))subjects[t.subject]=(subjects[t.subject]||0)+e-start;start=e;}
  }
  return {days,subjects};
}
