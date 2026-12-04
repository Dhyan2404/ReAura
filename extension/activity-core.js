import {clockNow} from "./sync-clock.js";
export const CATEGORIES = ['study','productive','distraction','communication','neutral','unknown'];
export const CATEGORY_LABELS = {study:'Study',productive:'Productive',distraction:'Distracted',communication:'Communication',neutral:'Neutral',unknown:'Unclassified'};
export const TRACK_DEFAULTS = {
  trackingEnabled:true, captureTitles:true, idleSeconds:180, retentionDays:30,
  excludedTrackingSites:[], privateTitleSites:['mail.google.com','web.whatsapp.com','instagram.com'],
  studyKeywords:['chapter','lecture','class 11','class 12','std 11','std 12','ncert','jee','neet','gtu','physics','chemistry','maths','biology','dbms','adms','project management','tutorial','syllabus','textbook','exam','course'],
  distractionKeywords:['gaming','gameplay','vlog','prank','entertainment','music video','trailer','comedy','movie','web series','episode','anime','podcast','live stream','shorts','reaction','unboxing'],
  categoryRules:[
    {host:'ncert.nic.in',category:'study',subject:''}, {host:'khanacademy.org',category:'study',subject:''},
    {host:'classroom.google.com',category:'study',subject:''}, {host:'gtu.ac.in',category:'study',subject:''},
    {host:'aakash.ac.in',category:'study',subject:''}, {host:'coursera.org',category:'study',subject:''},
    {host:'udemy.com',category:'study',subject:''}, {host:'geeksforgeeks.org',category:'study',subject:''},
    {host:'leetcode.com',category:'study',subject:''}, {host:'pw.live',category:'study',subject:''},
    {host:'docs.google.com',category:'productive',subject:''}, {host:'drive.google.com',category:'productive',subject:''},
    {host:'github.com',category:'productive',subject:'Project Work'}, {host:'stackoverflow.com',category:'productive',subject:'Project Work'},
    {host:'notion.so',category:'productive',subject:''}, {host:'figma.com',category:'productive',subject:''},
    {host:'mail.google.com',category:'communication',subject:''}, {host:'web.whatsapp.com',category:'communication',subject:''},
    {host:'discord.com',category:'communication',subject:''}, {host:'wikipedia.org',category:'productive',subject:''},
    {host:'netflix.com',category:'distraction',subject:''}, {host:'primevideo.com',category:'distraction',subject:''},
    {host:'hotstar.com',category:'distraction',subject:''}, {host:'jiocinema.com',category:'distraction',subject:''},
    {host:'disneyplus.com',category:'distraction',subject:''}, {host:'crunchyroll.com',category:'distraction',subject:''},
    {host:'spotify.com',category:'distraction',subject:''}, {host:'twitch.tv',category:'distraction',subject:''},
    {host:'reddit.com',category:'distraction',subject:''}, {host:'tiktok.com',category:'distraction',subject:''},
    {host:'pinterest.com',category:'distraction',subject:''}
  ],
  distractionBudget:45, siteLimits:[], limitWarnings:false
  ,aiEnabled:false,aiModel:'gemini-2.5-flash-lite',aiDailyLimit:100
};
export const keyOf = (n=clockNow())=>{const d=new Date(n);return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;};
export const domainMatch=(host,list)=>list.some(d=>host===d||host.endsWith('.'+d));
export function emptyActivity(){return {version:1,segments:[],switches:[],alerts:{},status:'Starting tracker',lastCheckpoint:0};}
export function validateTracking(s,parseDomain){
  for(const k of ['trackingEnabled','captureTitles','limitWarnings','aiEnabled'])s[k]=!!s[k];
  s.aiDailyLimit=Number(s.aiDailyLimit);if(!Number.isInteger(s.aiDailyLimit)||s.aiDailyLimit<1||s.aiDailyLimit>1000)throw new Error('Gemini daily limit must be between 1 and 1000.');
  if(!/^[a-zA-Z0-9._-]{1,100}$/.test(s.aiModel))throw new Error('Use a valid Gemini model name.');
  for(const [k,min,max]of [['idleSeconds',15,3600],['retentionDays',1,90],['distractionBudget',1,1440]]){
    s[k]=Number(s[k]);if(!Number.isInteger(s[k])||s[k]<min||s[k]>max)throw new Error(`${k} must be between ${min} and ${max}.`);
  }
  for(const k of ['excludedTrackingSites','privateTitleSites']){
    if(!Array.isArray(s[k])||s[k].length>200)throw new Error('Invalid privacy domain list.');s[k]=[...new Set(s[k].map(parseDomain))];
  }
  for(const k of ['studyKeywords','distractionKeywords']){
    if(!Array.isArray(s[k])||s[k].length>100)throw new Error('Keep each keyword list under 100 entries.');
    s[k]=s[k].map(x=>String(x).trim().toLowerCase()).filter(Boolean);if(s[k].some(x=>x.length>100))throw new Error('Keep keywords under 100 characters.');
  }
  if(!Array.isArray(s.categoryRules)||s.categoryRules.length>200||!Array.isArray(s.siteLimits)||s.siteLimits.length>100)throw new Error('Invalid category rules or site limits.');
  s.categoryRules=s.categoryRules.map(r=>{if(!CATEGORIES.includes(r.category))throw new Error('Unknown activity category.');return {host:parseDomain(r.host),category:r.category,subject:String(r.subject||'').slice(0,60)};});
  s.siteLimits=s.siteLimits.map(r=>{const minutes=Number(r.minutes);if(!Number.isInteger(minutes)||minutes<1||minutes>1440)throw new Error('Website limits must be between 1 and 1440 minutes.');return {host:parseDomain(r.host),minutes};});
  if(new Set(s.siteLimits.map(r=>r.host)).size!==s.siteLimits.length)throw new Error('Add only one limit per domain.');
  return s;
}
function wordMatch(title,keyword){return new RegExp('(^|[^\\p{L}\\p{N}])'+keyword.replace(/[.*+?^${}()|[\]\\]/g,'\\$&')+'($|[^\\p{L}\\p{N}])','iu').test(title);}
export function inferSubject(title,subjects=[]){
  const t=String(title).toLowerCase();
  for(const s of subjects)if(wordMatch(t,s.toLowerCase()))return s;
  const patterns=[['Physics',/physics|ભૌતિક|भौतिक/i],['Chemistry',/chemistry|રસાયણ|रसायन/i],['Maths',/mathematics|maths|ગણિત|गणित/i],['Biology',/biology|જીવ|जीव/i],['ADMS',/\badms\b|advanced database/i],['Project Management',/project management/i],['DBMS',/\bdbms\b|database management/i]];
  return patterns.find(([,re])=>re.test(t))?.[0]||'';
}
export function classify(host,title,settings,{verified=false,path=''}={}){
  const rule=settings.categoryRules.find(r=>domainMatch(host,[r.host]));
  const subject=inferSubject(title,settings.subjects);
  if(rule)return {category:rule.category,subject:rule.subject||subject,reason:`Custom domain rule: ${rule.host}`};
  if(domainMatch(host,['instagram.com']))return path.startsWith('/direct/')?{category:'communication',subject:'',reason:'Instagram messages route'}:{category:'distraction',subject:'',reason:'Instagram social feed route'};
  if(verified&&domainMatch(host,['youtube.com']))return {category:'study',subject,reason:'YouTube video approved by your study rules'};
  if(settings.distractionKeywords.some(k=>wordMatch(title,k)))return {category:'distraction',subject:'',reason:'Distraction keyword in page title'};
  if(settings.studyKeywords.some(k=>wordMatch(title,k)))return {category:'study',subject,reason:'Study keyword in page title'};
  if(domainMatch(host,settings.blockSites||[]))return {category:'distraction',subject:'',reason:'Domain is on your distraction blocklist'};
  if(domainMatch(host,['google.com','bing.com','duckduckgo.com']))return {category:'neutral',subject:'',reason:'Search engine; results are not automatically educational'};
  return {category:'unknown',subject:'',reason:'No matching category rule'};
}
export function addTime(activity,cursor,until){
  if(!cursor)return;
  let from=cursor.at;const gap=until-from;
  if(gap<=0||gap>90000)return; // Never invent hours of activity after sleep, shutdown or a clock jump.
  while(from<until){
    const midnight=new Date(from);midnight.setHours(24,0,0,0);const end=Math.min(until,midnight.getTime());
    let row=activity.segments.at(-1);
    if(!row||row.visit!==cursor.visit||row.day!==keyOf(from)||row.end!==from||row.category!==cursor.category||row.subject!==cursor.subject||row.manual){
      row={id:crypto.randomUUID(),visit:cursor.visit,hostId:cursor.hostId||"",host:cursor.host,title:cursor.title,category:cursor.category,subject:cursor.subject,reason:cursor.reason,context:cursor.context||'',pageKey:cursor.pageKey||'',aiCacheKey:cursor.aiCacheKey||'',day:keyOf(from),start:from,end:from,ms:0,manual:false,ai:!!cursor.ai,confidence:cursor.confidence||0};activity.segments.push(row);
    }
    row.ms+=end-from;row.end=end;from=end;
  }
}
export function prune(activity,settings,now=clockNow()){
  const cutoff=now-settings.retentionDays*86400000;
  activity.segments=activity.segments.filter(r=>r.end>=cutoff).slice(-10000);
  activity.switches=activity.switches.filter(r=>r.at>=cutoff).slice(-10000);
  while(activity.segments.length>1000&&new TextEncoder().encode(JSON.stringify(activity)).length>6000000)activity.segments.splice(0,500);
  for(const k of Object.keys(activity.alerts))if(k.slice(0,10)<keyOf(cutoff))delete activity.alerts[k];
  return activity;
}
export function capStatus(activity,settings,now=clockNow()){
  const today=activity.segments.filter(r=>r.day===keyOf(now));
  return settings.siteLimits.map(l=>({host:l.host,limitMs:l.minutes*60000,usedMs:today.filter(r=>domainMatch(r.host,[l.host])).reduce((a,r)=>a+r.ms,0)})).map(l=>({...l,remainingMs:Math.max(0,l.limitMs-l.usedMs),blocked:l.usedMs>=l.limitMs}));
}
export function capRules(activity,settings,state){
  const enabled=settings.protection==='always'||settings.protection==='focus'&&state.timer?.phase==='focus'&&!state.timer.paused;
  const hosts=capStatus(activity,settings).filter(l=>l.blocked).map(l=>l.host);if(!enabled||!hosts.length)return [];
  return [
    {id:9001,priority:150,action:{type:'redirect',redirect:{extensionPath:'/blocked.html'}},condition:{requestDomains:hosts,resourceTypes:['main_frame']}},
    {id:9002,priority:160,action:{type:'block'},condition:{requestDomains:hosts,excludedResourceTypes:['main_frame']}}
  ];
}
export function report(activity,{start=keyOf(),end=keyOf(),host='',exactHost='',category='',subject=''}={}){
  const rows=activity.segments.filter(r=>r.day>=start&&r.day<=end&&(!host||r.host.includes(host.toLowerCase()))&&(!exactHost||r.host===exactHost)&&(!category||r.category===category)&&(!subject||r.subject===subject));
  const cats=Object.fromEntries(CATEGORIES.map(k=>[k,0])),sites={},days={},subjects={},hours=Array(24).fill(0);let total=0;
  for(const r of rows){
    total+=r.ms;cats[r.category]=(cats[r.category]||0)+r.ms;days[r.day]=(days[r.day]||0)+r.ms;if(r.subject)subjects[r.subject]=(subjects[r.subject]||0)+r.ms;
    const site=sites[r.host]||={host:r.host,ms:0,visits:new Set(),categoryMs:{},last:r.end};site.ms+=r.ms;site.visits.add(r.visit);site.categoryMs[r.category]=(site.categoryMs[r.category]||0)+r.ms;site.last=Math.max(site.last,r.end);
    let from=r.start;while(from<r.end){const boundary=new Date(from);boundary.setHours(boundary.getHours()+1,0,0,0);const until=Math.min(r.end,boundary.getTime());hours[new Date(from).getHours()]+=until-from;from=until;}
  }
  const productive=cats.study+cats.productive;
  return {rows:rows.sort((a,b)=>b.start-a.start),total,cats,days,subjects,hours,productive,score:total?Math.round(productive/total*100):0,sites:Object.values(sites).map(s=>({...s,visits:s.visits.size,category:Object.entries(s.categoryMs).sort((a,b)=>b[1]-a[1])[0]?.[0]||'unknown'})).sort((a,b)=>b.ms-a.ms),switches:activity.switches.filter(r=>keyOf(r.at)>=start&&keyOf(r.at)<=end).length,first:rows.length?Math.min(...rows.map(r=>r.start)):null,last:rows.length?Math.max(...rows.map(r=>r.end)):null};
}
export function validateActivity(input){
  if(!input||!Array.isArray(input.segments)||input.segments.length>10000||!Array.isArray(input.switches)||input.switches.length>10000)throw new Error('Invalid activity backup.');
  const out=emptyActivity();
  out.segments=input.segments.map(r=>{
    if(!CATEGORIES.includes(r.category)||!Number.isFinite(r.start)||!Number.isFinite(r.end)||!Number.isFinite(r.ms)||r.end<r.start||r.end-r.start>90000000||r.ms<0||r.ms!==r.end-r.start||!/^\d{4}-\d{2}-\d{2}$/.test(r.day)||!/^[a-z0-9.-]+$/i.test(r.host))throw new Error('Invalid activity record.');
    return {id:String(r.id).slice(0,100),visit:String(r.visit).slice(0,100),hostId:String(r.hostId||"").slice(0,100),host:r.host.slice(0,253),title:String(r.title||'').slice(0,240),category:r.category,subject:String(r.subject||'').slice(0,60),reason:String(r.reason||'').slice(0,200),context:r.context==='messages'?'messages':'',pageKey:/^[a-f0-9]{64}$/.test(r.pageKey||'')?r.pageKey:'',start:r.start,end:r.end,ms:r.ms,day:r.day,manual:!!r.manual};
  });
  out.switches=input.switches.filter(r=>Number.isFinite(r.at)).map(r=>({at:r.at}));return out;
}

// Presentation grouping never alters raw intervals or credits the gaps between visits.
export function canonicalTitle(title){return String(title||'').normalize('NFKC').replace(/^\s*\(\d+\)\s*/,'').replace(/\s+-\s+(?:YouTube|Google Search)$/i,'').trim().replace(/\s+/g,' ');}
export function groupActivity(rows,mode='page'){
  if(mode==='raw')return rows.map(r=>({...r,ids:[r.id],parts:[r],visits:1,fragments:1}));
  const groups=new Map();for(const r of rows){const title=canonicalTitle(r.title),key=JSON.stringify([r.day,r.host,mode==='site'?'':title.toLowerCase(),r.category,r.subject]);let g=groups.get(key);if(!g){g={...r,title:mode==='site'?'All pages on this website':title,ids:[],parts:[],visitIds:new Set(),ms:0,fragments:0};groups.set(key,g);}g.start=Math.min(g.start,r.start);g.end=Math.max(g.end,r.end);g.ms+=r.ms;g.fragments++;g.ids.push(r.id);g.parts.push(r);g.visitIds.add(r.visit);g.manual=g.manual||r.manual;}
  return [...groups.values()].map(g=>({...g,visits:g.visitIds.size,parts:g.parts.sort((a,b)=>a.start-b.start)})).sort((a,b)=>b.end-a.end);
}
