// Executes the production offscreen lifecycle with isolated Firebase/transport adapters.
// No requests reach a real account. This is not a production Firebase test.
import {build} from 'esbuild';
import vm from 'node:vm';
import assert from 'node:assert/strict';
const firebase=`
export const initializeApp=()=>({});export const indexedDBLocalPersistence={};
export const initializeAuth=()=>globalThis.fixture.auth;
export const onAuthStateChanged=(a,f)=>{globalThis.fixture.authChange=f;};
export const signInAnonymously=async a=>{a.currentUser={uid:'new-user',getIdToken:async()=> 'fixture-token'};globalThis.fixture.authChange(a.currentUser);};
export const signOut=async a=>{globalThis.fixture.signOuts++;a.currentUser=null;globalThis.fixture.authChange(null);};
export const connectAuthEmulator=()=>{};
export const initializeFirestore=()=>({});export const connectFirestoreEmulator=()=>{};
export const collection=(...a)=>a;export const doc=(...a)=>a;
export const onSnapshot=(ref,next)=>{const item={ref,next,stopped:false};globalThis.fixture.listeners.push(item);return ()=>item.stopped=true;};
export const disableNetwork=async()=>{globalThis.fixture.network=false;};export const enableNetwork=async()=>{globalThis.fixture.network=true;};
`;
const pairing=`export const ensurePersonalSpace=async()=>{};export const createDeviceRequest=async()=>({code:'R'+'A'.repeat(32)});export const createPairing=async()=>'';export const redeemPairing=async()=>'';export const createPairSession=async()=>({});export const redeemPairSession=async()=>'';export const closePairSession=async()=>{};export const revokeDevice=async()=>{};export const nameDevice=async()=>{};`;
const result=await build({entryPoints:['extension/sync-engine.source.js'],bundle:true,write:false,format:'iife',define:{__EMULATOR_TEST__:'false'},plugins:[{name:'isolated-transport',setup(b){b.onResolve({filter:/^(firebase\/|.*\/pairing\.js$|.*\/cloud\.js$|.*\/ecosystem\.js$|.*sync-clock\.js$)/},args=>({path:args.path,namespace:'fixture'}));b.onLoad({filter:/.*/,namespace:'fixture'},args=>({contents:args.path.startsWith('firebase/')?firebase:args.path.endsWith('pairing.js')?pairing:args.path.endsWith('cloud.js')?'export const commitRecord=async(db,ref,r)=>r;':args.path.endsWith('ecosystem.js')?'export const requestAI=async()=>({});export const CATEGORIES=["study","productive","distraction","communication","neutral","unknown"];':'export const alignClock=async()=>{};export const clockNow=()=>Date.now();export const clockStatus=()=>({offsetMs:0});export const reconcilePaused=()=>null;export const reconcileSession=()=>null;'}));}}]});
function runtime(records={},outbox={}){
 const storage=new Map([['regain.extension.space',JSON.stringify('phone-space')],['regain.extension.cache',JSON.stringify({records,outbox})]]);
 const fixture={auth:{currentUser:{uid:'companion',getIdToken:async()=> 'fixture-token'}},listeners:[],network:true,signOuts:0};let handler;
 const context=vm.createContext({fixture,console,crypto:globalThis.crypto,URL,navigator:{onLine:true},localStorage:{getItem:k=>storage.get(k)??null,setItem:(k,v)=>storage.set(k,v)},window:{addEventListener:()=>{}},setInterval:()=>0,clearTimeout:()=>{},setTimeout:f=>{queueMicrotask(f);return 0;},chrome:{runtime:{id:'fixture',getURL:p=>'chrome-extension://fixture/'+p,onMessage:{addListener:f=>handler=f},sendMessage:async()=>{}},storage:{local:{get:async()=>({})}}}});
 vm.runInContext(result.outputFiles[0].text,context);
 return {fixture,storage,request:action=>new Promise(resolve=>handler({target:'regain-offscreen',...action},{id:'fixture',url:'chrome-extension://fixture/sync-offscreen.html'},resolve))};
}
let checks=0;
const active=runtime({control_timer:{timer:{id:'current',running:true}}});assert.match((await active.request({action:'sign-out'})).error,/Finish/);assert.equal(active.fixture.signOuts,0);checks++;
const paused=runtime({control_timer:{timer:{id:'current',running:false}}});assert.match((await paused.request({action:'sign-out'})).error,/Finish/);checks++;
const queued=runtime({}, {task_one:{id:'task_one'}});assert.match((await queued.request({action:'sign-out'})).error,/syncing/);assert.equal(queued.fixture.auth.currentUser.uid,'companion');checks++;
const r=runtime({task_old:{type:'task',id:'task_old',title:'Old history'}});await r.request({action:'enable',enabled:true});const oldListener=r.fixture.listeners[0];assert(oldListener);checks++;
const response=(await r.request({action:'sign-out'})).result;assert.equal(response.signedOut,true);assert.equal(response.ready,false);assert.equal(response.paired,false);assert.equal(r.fixture.auth.currentUser,null);checks++;
assert(r.fixture.listeners.every(x=>x.stopped));assert.equal(r.fixture.network,false);assert.equal(JSON.parse(r.storage.get('regain.extension.space')),'');assert.deepEqual(JSON.parse(r.storage.get('regain.extension.cache')),{records:{},outbox:{}});checks++;
oldListener.next({docs:[{data:()=>({id:'task_stale',type:'task',title:'Late update',rev:'old',updatedAt:Date.now()})}]});await new Promise(resolve=>setImmediate(resolve));assert.deepEqual(JSON.parse(r.storage.get('regain.extension.cache')),{records:{},outbox:{}});checks++;
await r.request({action:'write',records:[{id:'task_late',type:'task',title:'Late local write'}]});assert.deepEqual(JSON.parse(r.storage.get('regain.extension.cache')),{records:{},outbox:{}});checks++;
assert.match((await r.request({action:'qr-create'})).error,/Resume sync/);checks++;
await r.request({action:'enable',enabled:true});await new Promise(resolve=>setImmediate(resolve));assert.equal(r.fixture.auth.currentUser.uid,'new-user');assert.equal(r.fixture.network,true);assert.equal((await r.request({action:'status'})).result.signedOut,false);checks++;
const pauseFlow=runtime();await pauseFlow.request({action:'enable',enabled:true});await pauseFlow.request({action:'enable',enabled:false});assert.equal((await pauseFlow.request({action:'status'})).result.ready,false);assert(pauseFlow.fixture.listeners.every(x=>x.stopped));checks++;
await pauseFlow.request({action:'write',records:[{id:'task_pause',type:'task',title:'Saved while offline',date:'2026-10-18',done:false,priority:2}]});assert.equal((await pauseFlow.request({action:'status'})).result.queued,1);assert(JSON.parse(pauseFlow.storage.get('regain.extension.cache')).outbox.task_pause);checks++;
await pauseFlow.request({action:'enable',enabled:true});await new Promise(resolve=>setImmediate(resolve));assert.equal((await pauseFlow.request({action:'status'})).result.queued,0);assert.equal(JSON.parse(pauseFlow.storage.get('regain.extension.cache')).records.task_pause.title,'Saved while offline');checks++;
assert.match((await active.request({action:'qr-create'})).error,/Finish/);checks++;
console.log(checks+' production offscreen sign-out checks passed');
