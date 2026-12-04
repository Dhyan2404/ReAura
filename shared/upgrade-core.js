import {dedupeUsage} from "../extension/usage-dedupe.js";
import {clockNow} from "../extension/sync-clock.js";
import {dayKey,remaining,excludedDuration} from './core.js';
export const MILESTONES=[1,5,10,25,50,100,150,200,250,300,400,500,600,750,900,1000,1250,1500,1750,2000];
export function medals(records){const sessions=Object.values(records).filter(x=>x.type==='session'&&!x.deleted&&x.mode==='focus').sort((a,b)=>a.endedAt-b.endedAt);let ms=0;const earned={};for(const s of sessions){ms+=Math.max(0,Number(s.durationMs)||0);for(const h of MILESTONES)if(ms>=h*3600000&&!earned[h])earned[h]=s.endedAt;}return MILESTONES.map((h,i)=>({hours:h,earnedAt:earned[h]||null,progress:Math.min(1,ms/(h*3600000)),tier:i<4?'bronze':i<9?'silver':i<14?'gold':i<18?'platinum':'aurora'}));}
export function activityReport(records,{from=dayKey(),to=from,source='all'}={}){const rows=dedupeUsage(Object.values(records).filter(r=>r.type==='activity'&&!r.deleted&&r.day>=from&&r.day<=to),Object.values(records).filter(r=>r.type==='classification')).filter(r=>source==='all'||r.source===source);const byCategory={},bySource={},byApp={};for(const r of rows){byCategory[r.category]=(byCategory[r.category]||0)+r.durationMs;bySource[r.source]=(bySource[r.source]||0)+r.durationMs;const key=r.source+'|'+r.app;byApp[key]??={app:r.app,label:r.label,source:r.source,ms:0};byApp[key].ms+=r.durationMs;}const total=rows.reduce((n,r)=>n+r.durationMs,0),study=(byCategory.study||0)+(byCategory.productive||0),distraction=byCategory.distraction||0;return {rows,total,study,distraction,unknown:byCategory.unknown||0,byCategory,bySource,byApp:Object.values(byApp).sort((a,b)=>b.ms-a.ms),efficiency:total?Math.round(100*study/total):0};}
export function evaluateActivity(sample,previous={},now=clockNow()){
 const active=sample?.active&&sample.idleSeconds<300&&now-(sample.at||now)<25000;
 const game=sample?.isGame||sample?.category==='distraction';
 const study=active&&!game&&['study','productive'].includes(sample.category)&&Number(sample.confidence)>=.7;
 const key=sample?.app+'|'+sample?.category;
 const since=study&&previous.key===key?previous.since:now;
 return {key,since,study,stable:study&&now-since>=10000,pause:!study,reason:!active?'Idle or locked':game?'Gaming or distracting activity':study?'Study activity confirmed':'Activity is unknown',at:now};
}
export function creditElapsed(timer,now=clockNow()){if(!timer||timer.mode!=='focus')return 0;return Math.max(0,(timer.clockMode==='stopwatch'?remaining(timer,now):timer.totalMs-remaining(timer,now))-excludedDuration(timer,now));}
export const ROUTINES={school:['Review today’s notes','Complete priority homework','Revise one weak topic'],jee:['Physics practice','Chemistry revision','Maths problem set','Review mistakes'],gtu:['Read lecture notes','Solve exam questions','Project or lab work']};
