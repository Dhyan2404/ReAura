import {clockNow} from "./sync-clock.js";
import {validateSettings,domain,clone,dayKey} from './core.js';
import {LUX_DEFAULTS,LUX_STYLE_KEYS,safeBookmarkURL} from './lux-core.js';
export async function luxCommand(msg,data,sender={}){
 if(msg.type==='LUX_PREFS'){const patch={};for(const k of Object.keys(LUX_DEFAULTS))if(k!=='uiVersion'&&k in (msg.patch||{}))patch[k]=msg.patch[k];data.settings=validateSettings({...data.settings,...patch});return true;}
 if(msg.type==='LUX_RESET'){const patch=Object.fromEntries(LUX_STYLE_KEYS.map(k=>[k,clone(LUX_DEFAULTS[k]) ]));data.settings=validateSettings({...data.settings,...patch,theme:'nebula'});return true;}
 if(msg.type==='SHELF_ADD'){const url=safeBookmarkURL(msg.url),title=String(msg.title||'Saved page').slice(0,240);data.state.shelf=data.state.shelf.filter(b=>b.url!==url);if(data.state.shelf.length>=100)throw new Error('Remove a saved page before adding more.');data.state.shelf.push({id:crypto.randomUUID(),url,title,subject:String(msg.subject||'').slice(0,80),addedAt:clockNow()});return true;}
 if(msg.type==='SHELF_DELETE'){data.state.shelf=data.state.shelf.filter(b=>b.id!==msg.id);return true;}
 if(msg.type==='UI_MILESTONE'){const day=dayKey(),stage=Number(msg.stage);if(![25,50,75,100].includes(stage))throw new Error('Invalid goal stage.');data.state.uiMilestones[day]=Math.max(stage,data.state.uiMilestones[day]||0);data.state.uiMilestones=Object.fromEntries(Object.entries(data.state.uiMilestones).slice(-31));return true;}
 return false;
}
