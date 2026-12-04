// Shared recurrence contract. Calendar times belong to the schedule's timezone.
export const TAGS=['Tuition','Self study','Online lecture','Revision','Practice','Break'];
export const timeMinute=t=>/^(?:[01]\d|2[0-3]):[0-5]\d$/.test(t||'')?Number(t.slice(0,2))*60+Number(t.slice(3)):NaN;
export function validateLessons(blocks){
 if(!Array.isArray(blocks)||!blocks.length||blocks.length>24)throw Error('Add between 1 and 24 lessons or breaks.');
 let end=-1;const ids=new Set();
 for(const b of blocks){const a=timeMinute(b.start),z=timeMinute(b.end);if(!b.id||ids.has(b.id)||!/^[\w-]{1,50}$/.test(b.id))throw Error('Each lesson needs a unique ID.');ids.add(b.id);if(!Number.isFinite(a)||!Number.isFinite(z)||z<=a)throw Error('Each end time must be after its start, on the same day.');if(a<end)throw Error('Lessons and breaks cannot overlap. Put them in time order.');if(typeof b.tag!=='string'||!b.tag.trim()||b.tag.length>60)throw Error('Give each lesson a tag, up to 60 characters.');end=z;}
 if(!blocks.some(b=>!b.isBreak))throw Error('Add at least one study lesson.');return true;
}
export function dateInZone(now,zone){return new Intl.DateTimeFormat('en-CA',{timeZone:zone,year:'numeric',month:'2-digit',day:'2-digit'}).format(now);}
export function zonedTime(date,time,zone){const [y,m,d]=date.split('-').map(Number),[h,n]=time.split(':').map(Number),target=Date.UTC(y,m-1,d,h,n);let value=target;for(let k=0;k<3;k++){const p=Object.fromEntries(new Intl.DateTimeFormat('en-US',{timeZone:zone,year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit',second:'2-digit',hourCycle:'h23'}).formatToParts(value).map(x=>[x.type,x.value]));value+=target-Date.UTC(+p.year,+p.month-1,+p.day,+p.hour,+p.minute,+p.second);}return value;}
export function lessonsToday(records,now=Date.now()){
 const rows=[];
 for(const s of Object.values(records).filter(s=>s.type==='schedule'&&s.kind==='tuition'&&!s.deleted&&s.enabled)){
  const zone=s.timeZone||'Asia/Kolkata',date=dateInZone(now,zone);if(date<(s.startDate||date)||!(s.days||[]).includes(new Date(date+'T12:00:00Z').getUTCDay())||(s.skipDates||[]).includes(date))continue;
  for(const b of s.blocks||[]){const id='session_tuition_'+s.id.replace(/^schedule_/,'')+'_'+date+'_'+b.id,old=records[id];const start=zonedTime(date,b.start,zone),end=zonedTime(date,b.end,zone);rows.push({id,scheduleId:s.id,title:s.title,tag:b.tag,isBreak:!!b.isBreak,start,end,date,autoCredit:s.autoCredit!==false,createdAt:s.createdAt||s.updatedAt||0,attendance:old?.attendance!==false,...(old?.scheduledEnd?{start:old.startedAt,end:old.scheduledEnd,tag:old.tag}:{}),timeZone:zone});}
 }
 return rows.sort((a,b)=>a.start-b.start||a.id.localeCompare(b.id));
}
export function activeLesson(records,now=Date.now()){return lessonsToday(records,now).find(b=>!b.isBreak&&b.autoCredit&&b.attendance&&now>=b.start&&now<b.end&&b.start>=b.createdAt);}
function covered(start,end,intervals){let total=0,cursor=start;for(const [a,b] of intervals.sort((a,b)=>a[0]-b[0])){const left=Math.max(start,a,cursor),right=Math.min(end,b);if(right>left){total+=right-left;cursor=right;}}return total;}
export function tuitionUpdates(records,now=Date.now()){
 const updates=[],reserved=[];const manual=Object.values(records).filter(r=>r.type==='session'&&!r.deleted&&!r.scheduledEnd&&r.mode==='focus'&&r.durationMs>0).flatMap(r=>Array.isArray(r.creditIntervals)?r.creditIntervals.map(x=>Array.isArray(x)?x:[x.start,x.end]):[[Math.max(r.startedAt,r.endedAt-r.durationMs),r.endedAt]]);
 const live=records.control_timer?.timer;if(live?.mode==='focus'){manual.push(...(live.creditIntervals||[]).map(x=>Array.isArray(x)?x:[x.start,x.end]));if(live.running&&!live.creditPaused)manual.push([live.segmentStartedAt||live.runningSince||live.startedAt,live.clockMode==='stopwatch'?now:Math.min(now,live.endsAt)]);}
 for(const b of lessonsToday(records,now)){
  if(b.isBreak||!b.autoCredit||now<=b.start||b.start<b.createdAt)continue;
  const old=records[b.id];if(old?.deleted)continue;
  const end=Math.min(now,b.end),durationMs=b.attendance?Math.max(0,end-b.start-covered(b.start,end,[...manual,...reserved])):0;
  if(b.attendance)reserved.push([b.start,end]);
  if(!old||Math.abs(old.durationMs-durationMs)>=10000||old.completed!==(now>=b.end))updates.push({...old,id:b.id,type:'session',label:(b.title+' · '+b.tag).slice(0,120),mode:'focus',tag:b.tag,startedAt:b.start,endedAt:end,scheduledEnd:b.end,durationMs,completed:now>=b.end,device:'schedule',scheduleId:b.scheduleId,occurrenceDate:b.date,attendance:b.attendance,creditSource:'Scheduled attendance'});
 }
 return updates;
}

export function tuitionTasks(records,now=Date.now()){const result=[],seen=new Set();for(const b of lessonsToday(records,now)){if(b.isBreak||seen.has(b.scheduleId))continue;seen.add(b.scheduleId);const id='task_tuition_'+b.scheduleId.replace(/^schedule_/,'')+'_'+b.date;if(records[id])continue;const s=records[b.scheduleId];result.push({id,type:'task',title:(s.title+' · '+s.minutes+' min planned').slice(0,200),date:b.date,done:false,priority:2,scheduleId:s.id});}return result;}
