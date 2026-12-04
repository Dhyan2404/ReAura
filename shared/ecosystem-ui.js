import {POLICY_DEFAULTS,CATEGORIES,CATEGORY_LABELS,activitySummary,localCategory,localPlan,validatePlan,requestAI} from './ecosystem.js';
import {escapeHTML as esc,dayKey,formatMinutes,formatTimeDisplay,uid} from './core.js';
import {timePickerHTML} from './time-picker.js';
import {DEFAULT_AI_MODEL} from './ai-models.js';
import {generate as generateDirectAI} from '../backend/ai.js';

export function createSuite(ctx){
 let draft=null,draftError='',busy=false,lastAIError='',lastUsage=0,aiClassified=new Set();
 const policy=()=>({...POLICY_DEFAULTS,...ctx.records().policy_main});
 const timeFormat=()=>ctx.getTimeFormat?.()||'12h';
 const localKey=()=>localStorage.getItem('regain.localAiKey')||'';
 const localModel=()=>localStorage.getItem('regain.localAiModel')||DEFAULT_AI_MODEL;
 const hasAIAccess=()=>!!(window.regainDesktop||localKey()||(ctx.auth().user&&ctx.auth().spaceId));
 const toggle=(key,label,note='')=>`<label class="setting-line"><div><strong>${label}</strong><small>${note}</small></div><input type="checkbox" name="${key}" ${policy()[key]?'checked':''}></label>`;
 async function ai(kind,input){
  if(window.regainDesktop)return window.regainDesktop.ai(kind,input);
  const key=localKey();
  if(key)return generateDirectAI({kind,input,key,model:localModel()});
  const auth=ctx.auth();
  if(!auth.user||!auth.spaceId)throw new Error('Add a Gemini API key in Settings or connect private sync first.');
  return requestAI({token:await auth.user.getIdToken(),spaceId:auth.spaceId,databaseId:auth.databaseId,kind,input});
 }
 async function classifyUnknownApps(){
  if(!policy().aiEnabled||!hasAIAccess())return 0;
  const rows=Object.values(ctx.records()).filter(r=>r.type==='activity'&&!r.deleted&&r.day===dayKey());
  const seen=new Set();
  const pending=[];
  for(const r of rows){
   const app=r.app;
   if(!app||seen.has(app)||aiClassified.has(app))continue;
   const existing=ctx.all('classification').find(c=>c.app===app);
   if(existing&&(existing.manual||existing.category!=='unknown'))continue;
   if(r.category&&r.category!=='unknown'&&r.manual)continue;
   const localGuess=localCategory(app+' '+(r.label||''));
   if(localGuess!=='unknown'&&!existing){
    ctx.put('classification_'+app.replace(/[^a-zA-Z0-9_-]/g,'_'),{type:'classification',app,category:localGuess,reason:'Local category rule',ai:false,manual:false});
    continue;
   }
   seen.add(app);
   pending.push({app,label:r.label||app});
   if(pending.length>=12)break;
  }
  if(!pending.length)return 0;
  pending.forEach(x=>aiClassified.add(x.app));
  try{
   const result=await ai('classifyApps',{apps:pending});
   let updated=0;
   for(const item of result.items||[]){
    if(pending.some(e=>e.app===item.app)&&CATEGORIES.includes(item.category)){
     ctx.put('classification_'+item.app.replace(/[^a-zA-Z0-9_-]/g,'_'),{type:'classification',app:item.app,category:item.category,reason:String(item.reason||'Gemini estimate').slice(0,200),ai:true,manual:false});
     for(const row of rows.filter(r=>r.app===item.app&&!r.manual)){
      ctx.put(row.id,{...row,category:item.category,ai:true,manual:false});
     }
     updated++;
    }
   }
   lastAIError='';
   if(updated)ctx.render();
   return updated;
  }catch(e){lastAIError=e.message;ctx.render();return 0;}
 }
 function planner(){const fmt=timeFormat();return `<section class="card section-space suite-planner"><div class="card-header"><div><div class="eyebrow">PLAN WITH INTENTION</div><h2>AI planner</h2></div><span class="pill">Review before saving</span></div><p class="muted small">Turn your open tasks into a daily or weekly plan. Gemini suggests priorities; you choose what to keep. A local planner works while AI is unavailable.</p><form id="ai-plan-form"><div class="form-row"><div class="form-field"><label>Plan starts<input name="date" type="date" value="${dayKey()}" required></label></div><div class="form-field"><label>Plan for<select name="period"><option value="day">One day</option><option value="week">One week</option></select></label></div></div><div class="form-row mt"><div class="form-field"><label>Available from</label>${timePickerHTML({name:'start',value:'09:00',format:fmt,label:'Available from'})}</div><div class="form-field"><label>Until</label>${timePickerHTML({name:'end',value:'18:00',format:fmt,label:'Until'})}</div><div class="form-field"><label>Block minutes<input name="minutes" type="number" min="10" max="120" value="25" required></label></div></div><button class="btn mt" ${busy?'disabled':''}>${busy?'Making room for your tasks…':'Build my plan'}</button></form><div id="plan-preview" class="section-space">${draft?`<div class="note">${draft.provider==='gemini'?'Gemini suggestion':'Local planner'} · ${esc(draft.summary)}${draftError?`<br>${esc(draftError)}`:''}</div>${draft.blocks.map(b=>`<div class="schedule-row"><div class="schedule-time">${esc(formatTimeDisplay(b.time,fmt))}</div><div class="schedule-detail"><strong>${esc(b.title)}</strong><small>${b.date} · ${b.minutes} min · ${esc(b.reason)}</small></div></div>`).join('')}<button class="btn mt" data-suite="apply-plan" ${draft.blocks.length?'':'disabled'}>Save these focus blocks</button>`:''}</div></section>`;}
 function tracking(){const summary=activitySummary(ctx.records(),dayKey()),rows=[...summary.rows].sort((a,b)=>b.durationMs-a.durationMs).slice(0,30),status=ctx.status();
  const metric=(label,value,sub)=>`<div class="card metric"><div class="metric-label">${label}</div><div class="metric-value">${value}</div><div class="metric-sub">${sub}</div></div>`;
  return `<section class="section-space"><div class="page-heading"><div><div class="eyebrow">ALL YOUR DEVICES</div><h2>Smart tracking</h2><p>Foreground usage across your paired devices. Automatically checks apps for entertainment, study, work, and more when an API key is provided.</p></div><div class="inline-row"><button class="btn secondary" data-suite="refresh-tracking">Auto-check &amp; refresh</button></div></div><div class="metric-row">${metric('Android today',formatMinutes(summary.bySource.android/60000),'Foreground app usage')}${metric('Browser today',formatMinutes(summary.bySource.browser/60000),'Active tabs; idle time excluded')}${metric('Windows today',formatMinutes(summary.bySource.windows/60000),'Native apps · Steam · games')}${metric('Productive share',summary.efficiency+'%','Study + productive / observed usage')}</div>${ctx.native&&!status.usage?`<div class="note warn">Allow Usage access to include Android screen time.<br><button class="text-button" data-suite="usage-permission">Open Usage access</button></div>`:''}${lastAIError?`<div class="note warn">AI: ${esc(lastAIError)}. Usage recording continues.</div>`:''}<section class="card section-space"><div class="card-header"><h2>Your day by activity</h2><button class="text-button" data-suite="ai-insight" ${busy?'disabled':''}>Ask for an insight</button></div><div class="category-strip">${CATEGORIES.map(k=>`<span><i class="category-dot ${k}"></i>${CATEGORY_LABELS[k]} <b>${formatMinutes(summary.byCategory[k]/60000)}</b></span>`).join('')}</div>${rows.length?rows.map(r=>`<div class="session-row"><span class="app-letter">${r.source==='android'?'A':r.source==='windows'?'W':'B'}</span><div class="session-info"><strong>${esc(r.label||r.app)}</strong><small>${r.source==='android'?'Phone':r.source==='windows'?'Windows':'Browser'} · ${CATEGORY_LABELS[r.category]} · ${r.manual?'Your correction':r.ai?'Gemini estimate':'Local estimate'}</small></div><span class="green">${formatMinutes(r.durationMs/60000)}</span><button class="text-button" data-suite="correct" data-id="${r.id}">Edit</button></div>`).join(''):'<div class="empty">Your activity appears here after tracking is enabled and the devices are paired.</div>'}<p class="footer-note">Categories are estimates, not proof of studying. Android data contains app names and durations. Windows sync contains app names and durations; window titles stay on the PC. Browser domain time overlaps Windows browser time.</p></section>${ctx.all('insight').sort((a,b)=>b.updatedAt-a.updatedAt).slice(0,1).map(r=>`<section class="card section-space"><div class="eyebrow">GEMINI SUGGESTION · ${esc(r.day)}</div><p class="insight-text">${esc(r.text)}</p></section>`).join('')}</section>`;
 }
 function controls(){const p=policy(),status=ctx.status();return `<section class="card section-space"><div class="card-header"><h2>Short feeds & focus boundaries</h2>${status.classic?'<button class="text-button" data-suite="original">Original Regain controls ↗</button>':''}</div><form id="suite-policy-form">${toggle('shorts','Block YouTube Shorts','Regular YouTube videos remain available.')}${toggle('reels','Block Instagram Reels','Messaging remains available.')}${toggle('youtubeFeed','Block YouTube home feed','Optional; app layouts can change.')}${toggle('instagramFeed','Block Instagram feed','Optional feed boundary.')}
 <label>Short-feed rules apply<select name="shortMode"><option value="always" ${p.shortMode==='always'?'selected':''}>Whenever these apps are open</option><option value="focus" ${p.shortMode==='focus'?'selected':''}>During focus only</option></select></label>${toggle('strictDefault','Start strict focus sessions','Pause and early finish stay locked until the deadline.')}${toggle('overlay','Floating timer & block popup','Requires Android Display over other apps permission.')}${toggle('tracking','Smart tracking','Use Android Usage access and browser foreground-tab tracking.')}${toggle('aiEnabled','Auto-check apps with Gemini AI','Automatically identifies entertainment, games, study, and work apps when an API key is provided.')}
 <div class="form-row"><div class="form-field"><label>Theme<select name="theme">${[['dark','Dark'],['light','Light'],['bw','Black & White'],['system','System']].map(([k,l])=>`<option value="${k}" ${p.theme===k?'selected':''}>${l}</option>`).join('')}</select></label></div><div class="form-field"><label>Widget size<input name="overlaySize" type="number" min="56" max="100" value="${p.overlaySize}"></label></div></div><button class="btn mt">Save boundaries</button></form><div class="inline-row mt">${ctx.native?`<button class="btn secondary" data-suite="overlay-permission">${status.overlay?'Widget permission enabled':'Allow floating widget'}</button><button class="btn secondary" data-suite="usage-permission">${status.usage?'Usage access enabled':'Allow Usage access'}</button>`:''}</div><p class="footer-note">Short-feed detection reads visible view IDs locally in YouTube and Instagram. It never uploads screen content. IDs vary across app versions. System settings and emergency calling remain available.</p></section><section class="card section-space"><h2>Shared browser boundaries</h2><form id="site-policy-form"><label>Block these domains<textarea name="blockedSites" rows="4" placeholder="instagram.com&#10;reddit.com">${esc(p.blockedSites.join('\n'))}</textarea></label><label>Website blocking<select name="siteProtection">${['off','focus','always'].map(k=>`<option value="${k}" ${p.siteProtection===k?'selected':''}>${{off:'Off',focus:'During focus',always:'Always'}[k]}</option>`).join('')}</select></label><button class="btn mt">Save browser boundaries</button></form><p class="footer-note">These rules apply in your linked extension. Android app selections stay separate from website domains.</p></section>`;}
 function setPolicy(next){const t=ctx.timer();if(t?.strict&&t.running&&t.endsAt>Date.now())throw new Error('Boundaries are locked during this strict session.');ctx.put('policy_main',{...policy(),...next,type:'policy'});applyTheme();ctx.render();}
 function applyTheme(){let mode=policy().theme;if(mode==='system')mode=matchMedia('(prefers-color-scheme: light)').matches?'light':'dark';document.documentElement.dataset.theme=mode;const meta=document.querySelector('meta[name="theme-color"]');if(meta)meta.content=mode==='bw'?'#000000':mode==='light'?'#f4f6ef':'#0c100e';}
 async function readUsage(force=false){
  if(ctx.native&&policy().tracking&&(force||Date.now()-lastUsage>=60000)){
   lastUsage=Date.now();
   let usage;try{usage=JSON.parse(ctx.native.getUsage());}catch{usage=null;}
   if(usage){
    for(const row of usage){const id='activity_'+ctx.device+'_'+row.day+'_'+row.app.replace(/[^a-zA-Z0-9_-]/g,'_');const before=ctx.records()[id],correction=ctx.all('classification').find(r=>r.app===row.app);
      const record={type:'activity',source:'android',device:ctx.device,app:row.app,label:String(row.label).slice(0,240),day:row.day,durationMs:Math.min(86400000,row.durationMs),startedAt:row.startedAt,endedAt:row.endedAt,category:correction?.category||localCategory(row.app+' '+row.label),manual:!!correction?.manual,ai:!!correction?.ai};
      if(!before||before.durationMs!==record.durationMs||before.category!==record.category)ctx.put(id,record);
    }
    ctx.render();
   }
  }
  await classifyUnknownApps();
 }
 async function click(el){const action=el.dataset.suite;if(!action)return false;
  if(action==='usage-permission')ctx.native?.openUsageAccess();
  if(action==='overlay-permission')ctx.native?.openOverlayPermission();
  if(action==='original')ctx.native?.openOriginal();
  if(action==='refresh-tracking'){aiClassified.clear();await readUsage(true);ctx.toast('Tracking refreshed and apps auto-checked.');}
  if(action==='apply-plan'&&draft){for(const b of draft.blocks){const date=new Date(b.date+'T12:00:00');ctx.put('schedule_'+uid(),{type:'schedule',title:b.title,date:b.date,time:b.time,minutes:b.minutes,days:[date.getDay()],enabled:true,taskId:b.taskId,strict:policy().strictDefault,reminderOnly:false});}draft=null;ctx.render();ctx.toast('Plan saved across your devices.');}
  if(action==='correct'){const r=ctx.records()[el.dataset.id];ctx.modal('Correct this activity',`<form id="category-form"><input name="id" type="hidden" value="${r.id}"><p>${esc(r.label)}</p><label>Category<select name="category">${CATEGORIES.map(k=>`<option value="${k}" ${r.category===k?'selected':''}>${CATEGORY_LABELS[k]}</option>`).join('')}</select></label><button class="btn mt">Save correction</button></form>`);}
  if(action==='app-limit'){const r=ctx.records()[el.dataset.id];ctx.modal('Daily app allowance',`<form id="app-limit-form"><input type="hidden" name="id" value="${r.id}"><p>${esc(r.title)}</p><label>Minutes per day · 0 means no limit<input name="minutes" type="number" min="0" max="1440" value="${r.dailyMinutes||0}" required></label><button class="btn mt">Save allowance</button></form>`);}
  if(action==='ai-insight'){busy=true;ctx.render();try{const s=activitySummary(ctx.records(),dayKey());const result=await ai('insight',{day:dayKey(),byCategory:s.byCategory,bySource:s.bySource,openTasks:ctx.all('task').filter(t=>!t.done).length});ctx.put('insight_'+dayKey(),{type:'insight',day:dayKey(),text:String(result.text).slice(0,3000)});}finally{busy=false;ctx.render();}}
  return true;
 }
 async function submit(form){
  if(form.id==='suite-policy-form'){const f=new FormData(form),next={};for(const k of ['shorts','reels','youtubeFeed','instagramFeed','strictDefault','overlay','tracking','aiEnabled'])next[k]=f.has(k);for(const k of ['shortMode','theme'])next[k]=f.get(k);next.overlaySize=Number(f.get('overlaySize'));setPolicy(next);ctx.toast('Boundaries saved.');return true;}
  if(form.id==='site-policy-form'){const f=new FormData(form),domains=String(f.get('blockedSites')).split(/[\n,]/).map(x=>x.trim().toLowerCase()).filter(Boolean);if(domains.some(d=>!/^([a-z0-9-]+\.)+[a-z]{2,}$/.test(d)))throw new Error('Enter domains such as youtube.com, one per line.');setPolicy({blockedSites:[...new Set(domains)],siteProtection:f.get('siteProtection'),siteMode:'block'});return true;}
  if(form.id==='app-limit-form'){const f=new FormData(form),r=ctx.records()[f.get('id')];if(ctx.timer()?.strict&&ctx.timer()?.endsAt>Date.now())throw new Error('App limits are locked during this strict session.');ctx.put(r.id,{...r,dailyMinutes:Number(f.get('minutes'))});ctx.closeModal();ctx.render();return true;}
  if(form.id==='category-form'){const f=new FormData(form),r=ctx.records()[f.get('id')],category=f.get('category');ctx.put('classification_'+r.app.replace(/[^a-zA-Z0-9_-]/g,'_'),{type:'classification',app:r.app,category,reason:'Corrected by you',manual:true,ai:false});for(const item of ctx.all('activity').filter(x=>x.app===r.app))ctx.put(item.id,{...item,category,manual:true,ai:false});ctx.closeModal();ctx.render();return true;}
  if(form.id==='ai-plan-form'){const f=new FormData(form),input={...Object.fromEntries(f),minutes:Number(f.get('minutes')),tasks:ctx.all('task').filter(t=>!t.done)};draft=localPlan(input);draftError='';busy=true;ctx.render();try{if(policy().aiEnabled)draft=validatePlan(await ai('plan',input),input);}catch(e){draftError=e.message;}finally{busy=false;ctx.render();}return true;}
  return false;
 }
 return {policy,planner,tracking,controls,click,submit,readUsage,applyTheme,setPolicy,ai,classifyUnknownApps,resetAI:()=>{aiClassified.clear();}};
}
