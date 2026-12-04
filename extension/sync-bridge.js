import {setClockOffset} from "./sync-clock.js";
import {mergeRemote} from './sync-record-order.js';
import {toShared,applyShared,diffShared,fingerprint} from './sync-adapter.js';
let creating;
export async function syncRequest(action,payload={}){
 const url=chrome.runtime.getURL('sync-offscreen.html');
 const contexts=await chrome.runtime.getContexts({contextTypes:['OFFSCREEN_DOCUMENT'],documentUrls:[url]});
 if(!contexts.length){creating??=chrome.offscreen.createDocument({url:'sync-offscreen.html',reasons:['LOCAL_STORAGE'],justification:'Persist the shared Regain sync cache and offline outbox in localStorage across browser restarts.'}).finally(()=>{creating=null;});await creating;}
 let result;try{result=await chrome.runtime.sendMessage({target:'regain-offscreen',action,...payload});}catch{await new Promise(r=>setTimeout(r,150));result=await chrome.runtime.sendMessage({target:'regain-offscreen',action,...payload});}
 if(result?.error)throw new Error(result.error);return result?.result;
}
export function installSyncBridge({serial,read,afterRemote,onError}){
 let enabled=true;
 async function collect(){
  const d=await chrome.storage.local.get(['activity','suiteBaseline','suiteRecords','suiteDevice','physicalHostId','suiteStatus']);
  if(d.suiteStatus?.signedOut)return;
  let device=d.suiteDevice;if(!device){device=crypto.randomUUID();await chrome.storage.local.set({suiteDevice:device});}
  const current=toShared({...await read(),activity:d.activity,hostId:d.physicalHostId},device,d.suiteRecords||{}),changes=diffShared(current,d.suiteBaseline||{});
  if(changes.length){await syncRequest('write',{records:changes});await chrome.storage.local.set({suiteBaseline:current});}
 }
 async function receive(msg){
  if(msg.status?.signedOut){await chrome.storage.local.set({suiteStatus:msg.status,suiteRecords:{},suiteBaseline:{}});return;}
  if(msg.status?.clock)setClockOffset(msg.status.clock.offsetMs,msg.status.clock.uncertaintyMs);
  const old=await chrome.storage.local.get(['activity','suiteRecords','suiteDevice','suiteStatus']);const moved=!!old.suiteStatus?.spaceId&&!!msg.status?.spaceId&&old.suiteStatus.spaceId!==msg.status.spaceId;const incoming=mergeRemote(moved?{}:old.suiteRecords||{},Object.values(msg.records||{})),delta={};
  for(const [id,r]of Object.entries(incoming))if(fingerprint(r)!==fingerprint(old.suiteRecords?.[id]))delta[id]=r;
  if(moved||Object.keys(delta).length){
   const local=await read();if(moved){local.state={...local.state,timer:null,tasks:[],focusRuns:[],sessions:[]};local.settings={...local.settings,schedules:[]};}
   const data=applyShared({...local,activity:old.activity},delta),device=old.suiteDevice||crypto.randomUUID();
   const baseline=toShared(data,device,incoming);
   await chrome.storage.local.set({settings:data.settings,state:data.state,suiteRecords:incoming,suiteBaseline:baseline,suiteStatus:msg.status,suiteDevice:device});
   await afterRemote(data);
  }else await chrome.storage.local.set({suiteStatus:msg.status,suiteRecords:incoming});
 }
 chrome.runtime.onMessage.addListener((msg,sender,reply)=>{
  if(msg?.type!=='REG_SYNC_EVENT')return;
  if(sender.id!==chrome.runtime.id||sender.url!==chrome.runtime.getURL('sync-offscreen.html'))return;
  serial(()=>receive(msg)).then(()=>reply({ok:true}),e=>{onError(e);reply({error:e.message});});return true;
 });
 chrome.storage.onChanged.addListener((changes,area)=>{
  if(area!=='local'||changes.suiteBaseline||!enabled)return;
  if(changes.state||changes.settings||changes.activity)serial(collect).catch(onError);
 });
 return {collect,request:syncRequest,receive};
}
