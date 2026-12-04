// Browser API harness only. It does not claim to exercise Chromium's native MV3 lifecycle.
(()=>{
 const bus=new BroadcastChannel('regain-chrome-harness'),requests=new Map(),messageListeners=[],storageListeners=[];
 const event=()=>({listeners:[],addListener(fn){this.listeners.push(fn);}});
 const origin=location.origin+'/',runtime={id:'regain-test-extension',getURL:p=>origin+p,getManifest:()=>({version:'7.0.0'}),onMessage:{addListener(fn){messageListeners.push(fn);}},onInstalled:event(),onStartup:event(),
  sendMessage(msg){const id=crypto.randomUUID();return new Promise((resolve,reject)=>{requests.set(id,{resolve,reject});bus.postMessage({kind:'message',id,msg,sender:{id:runtime.id,url:location.href}});setTimeout(()=>{if(requests.has(id)){requests.delete(id);reject(new Error('Harness message timed out: '+(msg.type||msg.action)));}},12000);});},
  async getContexts(){const url=localStorage.getItem('test.offscreen');return url?[{contextType:'OFFSCREEN_DOCUMENT',documentUrl:url}]:[];}
 };
 const read=(area)=>JSON.parse(localStorage.getItem('test.storage.'+area)||'{}');
 const area=name=>({async get(keys){const d=read(name);if(keys===null||keys===undefined)return d;if(typeof keys==='string')return {[keys]:d[keys]};if(Array.isArray(keys))return Object.fromEntries(keys.map(k=>[k,d[k]]));return {...keys,...d};},async set(values){const d=read(name),changes={};for(const[k,v]of Object.entries(values)){changes[k]={oldValue:d[k],newValue:v};d[k]=v;}localStorage.setItem('test.storage.'+name,JSON.stringify(d));storageListeners.forEach(fn=>fn(changes,name));bus.postMessage({kind:'storage',changes,area:name});},async remove(keys){const d=read(name),changes={};for(const k of typeof keys==='string'?[keys]:keys){changes[k]={oldValue:d[k]};delete d[k];}localStorage.setItem('test.storage.'+name,JSON.stringify(d));storageListeners.forEach(fn=>fn(changes,name));bus.postMessage({kind:'storage',changes,area:name});},async setAccessLevel(){}});
 const alarmEvents=event(),alarmMap=new Map();
 const chrome={runtime,storage:{local:area('local'),session:area('session'),onChanged:{addListener(fn){storageListeners.push(fn);}}},alarms:{onAlarm:alarmEvents,async create(name,data){alarmMap.set(name,{name,...data});},async clear(name){return alarmMap.delete(name);},async getAll(){return [...alarmMap.values()];}},
  tabs:{onUpdated:event(),onRemoved:event(),onActivated:event(),async query(){return [];},async get(id){return{id,url:'https://example.org'};},async create(opts){window.open(opts.url);return{id:1,...opts};},async update(){},async sendMessage(){},async reload(){}},windows:{onFocusChanged:event(),async getLastFocused(){return {focused:false,tabs:[]};}},idle:{onStateChanged:event(),async queryState(){return 'active';},setDetectionInterval(){}},webNavigation:{onHistoryStateUpdated:event()},action:{onClicked:event(),async setBadgeText(){},async setBadgeBackgroundColor(){}},commands:{onCommand:event()},notifications:{async create(){}},scripting:{async executeScript(){}},declarativeNetRequest:{async getDynamicRules(){return JSON.parse(localStorage.getItem('test.rules')||'[]');},async updateDynamicRules({addRules}){if(new Set(addRules.map(r=>r.id)).size!==addRules.length)throw new Error('Duplicate DNR IDs');localStorage.setItem('test.rules',JSON.stringify(addRules));},async getSessionRules(){return [];},async updateSessionRules(){}},
  offscreen:{async createDocument({url}){const absolute=origin+url;const loaded=new Promise(resolve=>{const listener=e=>{if(e.data.kind==='loaded'&&e.data.url===absolute){bus.removeEventListener('message',listener);resolve();}};bus.addEventListener('message',listener);});localStorage.setItem('test.offscreen',absolute);window.open(absolute,'regain-offscreen');await loaded;}}
 };
 bus.addEventListener('message',e=>{const d=e.data;
  if(d.kind==='storage'){storageListeners.forEach(fn=>fn(d.changes,d.area));return;}
  if(d.kind==='response'){const r=requests.get(d.id);if(r){requests.delete(d.id);r.resolve(d.value);}return;}
  if(d.kind==='message'){let sent=false;const reply=value=>{if(!sent){sent=true;bus.postMessage({kind:'response',id:d.id,value});}};for(const fn of messageListeners)fn(d.msg,d.sender,reply);}
 });
 window.chrome=chrome;
 window.addEventListener('load',()=>bus.postMessage({kind:'loaded',url:location.href}));
})();
