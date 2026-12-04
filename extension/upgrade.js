import {DEFAULT_SETTINGS,clone,validateSettings,emptyState} from './core.js';
export const SCHEMA_VERSION=6;
export function migrateRecord(raw={}){
 const original={...(raw.settings&&typeof raw.settings==='object'&&!Array.isArray(raw.settings)?raw.settings:{})};
 if(original.behaviorVersion!==3)Object.assign(original,{behaviorVersion:3,protection:'off',websiteMode:'off',focusWhitelist:false,youtube:false,instagram:false,hideYTComments:false,hideYTHome:false,channelsOnly:false});
 let settings={...clone(DEFAULT_SETTINGS),...original},repairs=[];
 if(original.behaviorVersion!==3)Object.assign(settings,{behaviorVersion:3,protection:"off",websiteMode:"off",focusWhitelist:false,youtube:false,instagram:false,hideYTComments:false,hideYTHome:false,channelsOnly:false});
 try{settings=validateSettings(settings);}catch(_){
  // Recover valid individual preferences; preserve the original in the migration snapshot.
  settings=clone(DEFAULT_SETTINGS);
  for(const key of Object.keys(DEFAULT_SETTINGS)){if(!(key in original))continue;try{settings=validateSettings({...settings,[key]:original[key]});}catch(_){repairs.push(key);}}
 }
 const defaults=emptyState(),state={...defaults,...(raw.state&&typeof raw.state==='object'?raw.state:{})};
 for(const [key,value]of Object.entries(defaults)){if(Array.isArray(value)&&!Array.isArray(state[key])){state[key]=[];repairs.push('state.'+key);}else if(value&&typeof value==='object'&&!Array.isArray(value)&&(!state[key]||typeof state[key]!=='object'||Array.isArray(state[key])))state[key]=clone(value);}
 if(state.timer&&(!Number.isFinite(state.timer.startedAt)||!['focus','break'].includes(state.timer.phase))){state.timer=null;repairs.push('timer');}
 return {settings,state,repairs};
}
export async function ensureUpgrade(api){const raw=await api.storage.local.get(['settings','state','upgradeMeta']);if(raw.upgradeMeta?.schema===SCHEMA_VERSION)return;
 const data=migrateRecord(raw),meta={schema:SCHEMA_VERSION,at:Date.now(),from:raw.upgradeMeta?.schema||raw.settings?.uiVersion||0,repairs:data.repairs};
 const snapshot=raw.settings?{version:6,exportedAt:new Date().toISOString(),settings:Object.fromEntries(Object.entries(raw.settings).filter(([key])=>key in DEFAULT_SETTINGS)),state:raw.state||emptyState()}:null;
 // One pre-upgrade snapshot, never API credentials or page activity. Do not silently reset data.
 if(snapshot){try{await api.storage.local.set({upgradeSnapshot:snapshot});}catch(_){meta.snapshotError='Snapshot could not be saved; export a current backup after updating.';}}
 await api.storage.local.set({settings:data.settings,state:data.state,upgradeMeta:meta});
}
export async function seedPersonalKey(api){
 // v7 uses a server secret. Purge the legacy client credential without exporting it.
 await api.storage.local.remove(['geminiCredential','personalDefaultRevision']);
 await api.storage.session.remove('geminiCredential');
 const d=await api.storage.local.get(['ecosystemVersion','settings']);
 if(d.ecosystemVersion!==7){const settings={...d.settings,trackingEnabled:true,aiEnabled:true,theme:'regain',ecosystemTheme:d.settings?.ecosystemTheme||'light',shortProtection:'always',sharedInstagramFeed:!!d.settings?.instagram,accentColor:d.settings?.accentColor==='#b8a0ff'?'#c6f58b':d.settings?.accentColor||'#c6f58b',webgl:false};await api.storage.local.set({settings,ecosystemVersion:7});}
}
