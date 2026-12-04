import {syncRequest} from './sync-bridge.js';
import {CATEGORIES,keyOf} from './activity-core.js';
import {generate as generateDirectAI} from './ai-direct.js';
export function safePageURL(raw){try{const u=new URL(raw);if(!['http:','https:'].includes(u.protocol))return '';const path=u.pathname.split('/').slice(0,7).map(s=>/^[\w-]{20,}$/.test(s)||/^\d{7,}$/.test(s)?':id':s.slice(0,80)).join('/');return u.origin+path;}catch(_){return '';}}
export function createGemini(api,{onResult,fetcher=fetch}){
  let busy=false,credentialVersion=0;
  async function credential(){const d=await api.storage.local.get('geminiPersonalKey');return String(d.geminiPersonalKey||'').trim()||true;}
  async function saveKey(key,remember=true){credentialVersion++;const clean=String(key||'').trim();if(clean&&remember){await api.storage.local.set({geminiPersonalKey:clean});}else{await api.storage.local.remove('geminiPersonalKey');}await api.storage.local.remove('geminiCredential');await api.storage.session.remove('geminiCredential');return {configured:!!clean,remembered:!!clean};}
  async function status(){const d=await api.storage.local.get(['geminiUsage','suiteStatus','settings','geminiPersonalKey']);const hasPersonal=!!String(d.geminiPersonalKey||'').trim();return {configured:hasPersonal||(!!d.suiteStatus?.ready&&!!d.settings?.aiEnabled&&!!d.geminiUsage?.lastSuccessAt&&!d.geminiUsage?.error),personalKey:hasPersonal,model:d.settings?.aiModel||'gemini-2.5-flash-lite',remembered:hasPersonal,backend:!hasPersonal,usage:d.geminiUsage?.day===keyOf()?d.geminiUsage:{day:keyOf(),calls:0,lastAt:0,error:''}};}
  async function cacheKey(metadata,settings){const raw=JSON.stringify([settings.aiModel,settings.subjects,metadata.url,metadata.title]);const buffer=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(raw));return [...new Uint8Array(buffer)].map(b=>b.toString(16).padStart(2,'0')).join('');}
  async function generate(metadata,settings){
    let host='';try{host=new URL(metadata.url).hostname;}catch{}
    const d=await api.storage.local.get('geminiPersonalKey');const personalKey=String(d.geminiPersonalKey||'').trim();
    const r=personalKey
      ? await generateDirectAI({kind:'classify',input:{host,title:metadata.title||'',subjects:settings.subjects},key:personalKey,model:settings.aiModel||'gemini-2.5-flash-lite',fetcher})
      : await syncRequest('ai',{kind:'classify',input:{host,title:metadata.title||'',subjects:settings.subjects}});
    if(!CATEGORIES.includes(r.category)||!Number.isFinite(r.confidence)||r.confidence<0||r.confidence>1)throw new Error('Invalid classification.');
    return {category:r.category,subject:String(r.subject||'').slice(0,60),reason:'Gemini estimate ('+Math.round(r.confidence*100)+'%): '+String(r.reason||'Metadata-based estimate').slice(0,160),ai:true,confidence:r.confidence};
  }
  async function test(settings){const key=await credential();const result=await generate({url:'https://example.org/lecture',title:'Class 11 Physics Chapter 3 lecture'},settings,key);return {ok:true,category:result.category};}
  async function enrich(metadata,settings,fallback){
    if(!settings.aiEnabled||metadata.private)return fallback;
    const hash=await cacheKey(metadata,settings),stored=await api.storage.local.get(['geminiCache','geminiUsage']),cache=stored.geminiCache||{};
    if(cache[hash]&&Date.now()-cache[hash].at<86400000)return {...cache[hash].result,aiCacheKey:hash};
    const key=await credential();if(!key||busy)return {...fallback,aiCacheKey:hash};
    const usage=stored.geminiUsage?.day===keyOf()?stored.geminiUsage:{day:keyOf(),calls:0,lastAt:0,error:''};
    if(usage.calls>=settings.aiDailyLimit||Date.now()-usage.lastAt<6000)return {...fallback,aiCacheKey:hash};
    const version=credentialVersion;busy=true;usage.calls++;usage.lastAt=Date.now();usage.error='';await api.storage.local.set({geminiUsage:usage});
    // Classification never holds up browsing or the tracker. A cached result updates the timeline later.
    (async()=>{try{const result=await generate(metadata,settings,key);if(version!==credentialVersion)return;usage.lastSuccessAt=Date.now();usage.error='';await api.storage.local.set({geminiUsage:usage});cache[hash]={at:Date.now(),result};const entries=Object.entries(cache).sort((a,b)=>b[1].at-a[1].at).slice(0,500);await api.storage.local.set({geminiCache:Object.fromEntries(entries)});await onResult(hash,result);}catch(e){if(version!==credentialVersion)return;const error=String(e.message).slice(0,180);await api.storage.local.set({geminiUsage:{...usage,error}});}finally{busy=false;}})();
    return {...fallback,aiCacheKey:hash};
  }
  return {enrich,saveKey,status,test};
}
