async function setup(page,fixture){await page.addInitScript(({settings,state,records})=>{
 const listeners=[];let data={settings,state,activity:{rows:[]}};let status={ready:true,enabled:true,paired:true,queued:0,device:'ui-fixture',databaseId:'dhyan',devices:[],members:[{uid:'self',current:true,label:'Study browser'},{uid:'phone',current:false,label:'My primary phone'}],records,clock:{offsetMs:0,uncertaintyMs:10},spaceId:'fixture',config:{projectId:'fixture'}};
 const copy=x=>JSON.parse(JSON.stringify(x));window.__calls=[];window.__fixtureData=data;window.__fixtureStatus=status;
 const api=async msg=>{window.__calls.push(copy(msg));let t=data.state.timer;
  if(msg.type==='GET')return copy(data);if(msg.type==='SUITE_STATUS')return copy(status);
  if(msg.type==='SETTINGS'){data.settings={...data.settings,...msg.settings};return copy(data);}
  if(msg.type==='TASK_ADD')data.state.tasks.push({id:'task'+Date.now(),text:msg.text,done:false,priority:msg.priority||2,parentId:msg.parentId||'',date:msg.date||''});
  if(msg.type==='TASK_TOGGLE'){let r=data.state.tasks.find(t=>t.id===msg.id);r.done=!r.done;}
  if(msg.type==='TASK_RENAME')data.state.tasks.find(t=>t.id===msg.id).text=msg.text;
  if(msg.type==='TASK_DELETE')data.state.tasks=data.state.tasks.filter(t=>t.id!==msg.id);
  if(msg.type==='START')data.state.timer={runId:'timer-fixture',mode:msg.mode,phase:'focus',subject:msg.subject||'Physics',startedAt:Date.now(),endsAt:Date.now()+msg.minutes*60000,elapsedMs:0,remainingMs:msg.minutes*60000,paused:false,strict:false,round:1};
  if(msg.type==='PAUSE'&&t){if(!t.paused){t.elapsedMs+=(Date.now()-t.startedAt);t.remainingMs=Math.max(0,t.endsAt-Date.now());t.paused=true;}else{t.startedAt=Date.now();t.endsAt=Date.now()+t.remainingMs;t.paused=false;}}
  if(msg.type==='END')data.state.timer=null;
  if(msg.type==='SUITE_EDIT'){status.records[msg.record.id]=msg.record;return copy(data);}
  if(msg.type==='SIGN_OUT'){status={...status,signedOut:true,ready:false,enabled:false,paired:false,spaceId:'',members:[],records:{}};data.state={...data.state,timer:null,tasks:[]};return copy(status);}
  if(msg.type==='SUITE_COMMAND'){if(msg.action==='enable')status.enabled=msg.payload.enabled;if(msg.action==='device-name')status.members[0].label=msg.payload.label;return {ok:true};}return copy(data);
 };
 window.chrome={runtime:{sendMessage:api,getURL:p=>location.origin+'/'+p},storage:{local:{get:async()=>({suiteStatus:status,glassBlur:localStorage.getItem('fixtureGlassBlur')}),set:async values=>{for(const [key,value] of Object.entries(values))if(key==='glassBlur')localStorage.setItem('fixtureGlassBlur',value);window.__emit(Object.fromEntries(Object.entries(values).map(([key,newValue])=>[key,{newValue}])));}},onChanged:{addListener:f=>listeners.push(f)}},tabs:{create:async o=>{window.__opened=o.url;}}};
 window.__emit=(changes)=>listeners.forEach(f=>f(changes,'local'));
},fixture);}

module.exports={setup};
