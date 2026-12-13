import {dedupeUsage} from "../extension/usage-dedupe.js";
// Shared, platform-independent contracts. No credentials belong in this module.
export const CATEGORIES=['study','productive','distraction','communication','neutral','unknown'];
export const CATEGORY_LABELS={study:'Study',productive:'Productive',distraction:'Distracted',communication:'Communication',neutral:'Neutral',unknown:'Unclassified'};
export const AI_ENDPOINT='https://asia-southeast1-reaura-cloud-dhyan.cloudfunctions.net/regainAI';
export const POLICY_DEFAULTS={type:'policy',shorts:true,reels:true,youtubeFeed:false,instagramFeed:false,shortMode:'always',strictDefault:false,overlay:true,overlaySize:72,tracking:true,aiEnabled:true,theme:'bw',siteMode:'block',siteProtection:'focus',blockedSites:[],allowedSites:[],siteLimits:[]};
export function localCategory(name=''){
 const s=String(name).toLowerCase();
 if(/classroom|aakash|ncert|khanacademy|vidyakul|anki|lecture|physics|chemistry|maths|gtu|coursera|udemy|edx|unacademy|physicswallah|pw\.live|byjus|vedantu|toppr|doubtnut|allen|duolingo|quizlet|brilliant|geeksforgeeks|leetcode|hackerrank|w3schools|scholar|studocu|brainly|textbook/.test(s))return 'study';
 if(/whatsapp|telegram|signal|messag|gmail|outlook|mail\.|discord|slack|teams|zoom|meet\.google|skype|facetime|truecaller/.test(s))return 'communication';
 if(/instagram|facebook|tiktok|snapchat|netflix|twitch|gaming|reddit|hotstar|jiocinema|primevideo|prime video|disney|sonyliv|zee5|mxplayer|crunchyroll|spotify|youtube music|wynk|gaana|jiosaavn|soundcloud|pinterest|threads|twitter|x\.com|roblox|minecraft|valorant|pubg|bgmi|freefire|genshin|steam|epicgames|riot|vlc|plex|kodi|9gag|entertainment|anime|movie|comedy|vlog/.test(s))return 'distraction';
 if(/docs|sheets|notion|github|vscode|code\.exe|office|calendar|keep|onenote|figma|canva|obsidian|evernote|todoist|trello|linear|jira|word|excel|powerpoint|powerpnt|acrobat|pycharm|intellij|android studio|cursor|terminal|powershell/.test(s))return 'productive';
 if(/settings|explorer|finder|calculator|clock|files|gallery|photos|camera|weather/.test(s))return 'neutral';
 return 'unknown';
}
export function activitySummary(records,day){
 const rows=dedupeUsage(Object.values(records).filter(r=>r.type==='activity'&&!r.deleted&&(!day||r.day===day)),Object.values(records).filter(r=>r.type==='classification'));
 const byCategory=Object.fromEntries(CATEGORIES.map(k=>[k,0])),bySource={android:0,browser:0,windows:0};
 for(const r of rows){byCategory[r.category]=(byCategory[r.category]||0)+r.durationMs;bySource[r.source]=(bySource[r.source]||0)+r.durationMs;}
 const total=rows.reduce((s,r)=>s+r.durationMs,0),productive=byCategory.study+byCategory.productive;
 return {rows,total,byCategory,bySource,productive,efficiency:total?Math.round(productive/total*100):0};
}
export function validDay(value){return typeof value==='string'&&/^\d{4}-\d{2}-\d{2}$/.test(value)&&!Number.isNaN(Date.parse(value+'T12:00:00'));}
export function plannerInput(raw){
 if(!raw||!validDay(raw.date)||!['day','week'].includes(raw.period))throw new Error('Choose a date and day/week plan.');
 const start=String(raw.start||'09:00'),end=String(raw.end||'18:00');
 const minute=v=>/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(v)?Number(v.slice(0,2))*60+Number(v.slice(3)):NaN;
 if(!Number.isFinite(minute(start))||!Number.isFinite(minute(end))||minute(end)<=minute(start))throw new Error('End time must be later than start time.');
 const minutes=Math.round(Number(raw.minutes)||25);if(minutes<10||minutes>120)throw new Error('Choose focus blocks between 10 and 120 minutes.');
 const tasks=(raw.tasks||[]).slice(0,40).map(t=>({id:String(t.id||'').slice(0,160),title:String(t.title||'').trim().slice(0,200),priority:Math.min(3,Math.max(1,Number(t.priority)||2))})).filter(t=>t.title);
 if(!tasks.length)throw new Error('Add at least one task to your planner.');
 return {date:raw.date,period:raw.period,start,end,minutes,tasks};
}
export function localPlan(raw){
 const input=plannerInput(raw),blocks=[],days=input.period==='week'?7:1;
 let index=0;const tasks=[...input.tasks].sort((a,b)=>b.priority-a.priority);
 for(let day=0;day<days&&index<tasks.length;day++){
  const date=new Date(input.date+'T12:00:00');date.setDate(date.getDate()+day);const d=`${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}`;
  let at=+input.start.slice(0,2)*60+(+input.start.slice(3)),end=+input.end.slice(0,2)*60+(+input.end.slice(3));
  while(index<tasks.length&&at+input.minutes<=end){const t=tasks[index++];blocks.push({taskId:t.id,title:t.title,date:d,time:`${String(Math.floor(at/60)).padStart(2,'0')}:${String(at%60).padStart(2,'0')}`,minutes:input.minutes,reason:'Priority order with a five-minute break between focus blocks.'});at+=input.minutes+5;}
 }
 return {blocks,summary:blocks.length<input.tasks.length?'Some tasks did not fit. Widen your study window or choose a week.':'A practical starting plan. Review before saving.',provider:'local'};
}
export function validatePlan(result,raw){
 const input=plannerInput(raw);if(!result||!Array.isArray(result.blocks)||result.blocks.length>60)throw new Error('Planner returned an invalid schedule.');
 const first=new Date(input.date+'T00:00:00').getTime(),last=first+(input.period==='week'?7:1)*86400000,ids=new Set(input.tasks.map(t=>t.id));
 const windowStart=+input.start.slice(0,2)*60+(+input.start.slice(3)),windowEnd=+input.end.slice(0,2)*60+(+input.end.slice(3));
 const blocks=result.blocks.map(b=>{
  const start=+String(b.time).slice(0,2)*60+(+String(b.time).slice(3));
  if(!ids.has(b.taskId)||!validDay(b.date)||!/^([01]\d|2[0-3]):[0-5]\d$/.test(b.time)||!Number.isInteger(b.minutes)||b.minutes<5||b.minutes>120||start<windowStart||start+b.minutes>windowEnd)throw new Error('Planner returned a block outside your available time.');
  const at=new Date(b.date+'T00:00:00').getTime();if(at<first||at>=last)throw new Error('Planner returned a date outside this plan.');
  return {taskId:b.taskId,title:String(b.title||input.tasks.find(t=>t.id===b.taskId)?.title||'Focus').slice(0,120),date:b.date,time:b.time,minutes:b.minutes,reason:String(b.reason||'').slice(0,200)};
 }).sort((a,b)=>(a.date+a.time).localeCompare(b.date+b.time));
 for(let i=1;i<blocks.length;i++){const a=blocks[i-1],b=blocks[i];if(a.date===b.date&&+a.time.slice(0,2)*60+(+a.time.slice(3))+a.minutes>+b.time.slice(0,2)*60+(+b.time.slice(3)))throw new Error('Planner returned overlapping blocks.');}
 return {blocks,summary:String(result.summary||'Review your plan before saving.').slice(0,500),provider:'gemini'};
}
export async function requestAI({token,spaceId,databaseId='(default)',kind,input,endpoint=AI_ENDPOINT,fetcher=fetch}){
 if(!token||!spaceId)throw new Error('Connect private sync before using Gemini.');
 const res=await fetcher(endpoint,{method:'POST',headers:{'Content-Type':'application/json',Authorization:'Bearer '+token},body:JSON.stringify({spaceId,databaseId,kind,input}),signal:AbortSignal.timeout(35000)});
 let body;try{body=await res.json();}catch{throw new Error('Deploy the included Gemini backend first. Local planning and tracking still work.');}
 if(!res.ok)throw new Error(body.error||'Gemini is temporarily unavailable.');return body.result;
}
