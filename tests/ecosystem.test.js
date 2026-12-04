import test from 'node:test';
import assert from 'node:assert/strict';
import {localPlan,validatePlan,activitySummary,localCategory} from '../shared/ecosystem.js';
import {validRecord,pauseTimer,makeTimer} from '../shared/core.js';
import {toShared,applyShared,diffShared,fingerprint} from '../extension/sync-adapter.js';
import {DEFAULT_SETTINGS,emptyState,makeRules} from '../extension/core.js';
import {sharedFeedRules,sharedFeedReason} from '../extension/shared-feeds.js';
import {prepare,validateResult} from '../backend/ai.js';
const stamp=record=>({...record,updatedAt:1000,rev:'test-revision'});
const data=()=>({settings:structuredClone(DEFAULT_SETTINGS),state:emptyState(),activity:{segments:[]}});
test('daily and weekly fallback plans respect availability, dates, breaks and priorities',()=>{
 const input={date:'2026-10-15',period:'week',start:'09:00',end:'10:00',minutes:25,tasks:[{id:'task_a',title:'A',priority:1},{id:'task_b',title:'B',priority:3},{id:'task_c',title:'C'}]};
 const plan=localPlan(input);assert.equal(plan.blocks[0].taskId,'task_b');assert.equal(plan.blocks[1].time,'09:30');assert.equal(plan.blocks[2].date,'2026-10-16');assert.doesNotThrow(()=>validatePlan(plan,input));
 assert.throws(()=>validatePlan({...plan,blocks:plan.blocks.map((b,i)=>i===1?{...b,time:'09:10'}:b)},input),/overlapping/);
 assert.throws(()=>validatePlan({...plan,blocks:[{...plan.blocks[0],date:'2026-11-01'}]},input),/outside/);
});
test('extension schema retains tasks and schedules without emitting invalid records',()=>{
 const d=data();d.state.tasks=[{id:'a',text:'Maths',done:false}];d.settings.schedules=[{id:'b',label:'Revision',subject:'Maths',time:'19:00',date:'2026-10-15',days:[],minutes:50,enabled:true}];
 const records=toShared(d,'pc');for(const r of Object.values(records))assert.ok(validRecord(stamp(r)),r.type);
 const changed=applyShared(d,{task_a:stamp({...records.task_a,title:'Physics'})});assert.equal(changed.state.tasks.length,1);assert.equal(changed.state.tasks[0].text,'Physics');
 const next=toShared(changed,'pc',records);assert.equal(next.task_a.title,'Physics');
 assert.ok(diffShared({},records).some(r=>r.id==='task_a'&&r.deleted));
});
test('timer adapter preserves deadlines, pause state and strict rules across devices',()=>{
 const d=data();const now=Date.now();d.state.timer={runId:'test',phase:'focus',mode:'countdown',subject:'Maths',startedAt:now,originStartedAt:now,endsAt:now+1500000,syncTotalMs:1500000,paused:false,strict:true,round:1};
 const r=toShared(d,'pc').control_timer;assert.ok(validRecord(stamp(r)));const back=applyShared(data(),{control_timer:r},now);
 assert.equal(back.state.timer.endsAt,d.state.timer.endsAt);assert.equal(back.state.timer.strict,true);assert.equal(fingerprint(toShared(back,'pc').control_timer),fingerprint(r));
 assert.throws(()=>pauseTimer({...makeTimer(25,'Maths','focus','pc',now),strict:true},now+1000),/strict/);
});
test('stopwatch adapter does not generate a new clock revision on every heartbeat',()=>{
 const d=data();d.state.timer={runId:'watch',phase:'focus',mode:'stopwatch',subject:'Reading',startedAt:1000,originStartedAt:1000,endsAt:null,paused:false,strict:false};const a=toShared(d,'pc').control_timer,b=toShared(d,'pc').control_timer;assert.equal(fingerprint(a),fingerprint(b));assert.ok(validRecord(stamp(a)));
});
test('tracking sync excludes page titles and URLs and aggregates stable domain totals',()=>{
 const d=data();d.activity.segments=[{id:'1',host:'example.org',title:'Private title not for sync',url:'https://example.org/private?token=secret',category:'study',day:'2026-10-15',start:100,end:60100,ms:60000},{id:'2',host:'example.org',category:'study',day:'2026-10-15',start:90000,end:120000,ms:30000}];
 const rows=Object.values(toShared(d,'pc')).filter(r=>r.type==='activity');assert.equal(rows.length,1);assert.equal(rows[0].durationMs,90000);assert.ok(validRecord(stamp(rows[0])));assert.ok(!JSON.stringify(rows).includes('Private'));assert.ok(!JSON.stringify(rows).includes('token='));
 const summary=activitySummary(Object.fromEntries(rows.map(r=>[r.id,r])),'2026-10-15');assert.equal(summary.efficiency,100);
});
test('shared Shorts rules work independently of whole-site focus policy',()=>{
 const s={...DEFAULT_SETTINGS,youtube:true,instagram:true,reelsOnly:true,shortProtection:'always',protection:'off'};const rules=sharedFeedRules(s,emptyState());assert.equal(rules.length,2);assert.match(sharedFeedReason('https://www.youtube.com/shorts/123',s,emptyState()),/Shorts/);assert.equal(sharedFeedReason('https://www.youtube.com/watch?v=123',s,emptyState()),'');assert.equal(sharedFeedReason('https://www.instagram.com/direct/inbox/',s,emptyState()),'');
 assert.equal(new Set([...makeRules(s,emptyState()),...rules].map(r=>r.id)).size,rules.length);
});
test('backend accepts bounded task data and rejects unknown categories',()=>{
 assert.throws(()=>prepare('plan',{tasks:[]}),/Invalid/);assert.throws(()=>prepare('deleteEverything',{}),/Unknown/);assert.throws(()=>validateResult('classify',{category:'certainly studying',confidence:1},{}),/Invalid/);assert.equal(prepare('classify',{host:'example.org',title:'a'.repeat(5000)}).input.title.length,240);
});
test('localCategory classifies entertainment, study, productive and communication apps',()=>{
 assert.equal(localCategory('com.netflix.mediaclient Netflix'),'distraction');
 assert.equal(localCategory('Spotify Music'),'distraction');
 assert.equal(localCategory('org.khanacademy.android Khan Academy'),'study');
 assert.equal(localCategory('Code.exe Visual Studio Code'),'productive');
 assert.equal(localCategory('com.discord Discord'),'communication');
});
