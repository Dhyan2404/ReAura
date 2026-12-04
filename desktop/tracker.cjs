const crypto=require('node:crypto');
const CATEGORIES=['study','productive','distraction','communication','neutral','unknown'];
const day=at=>{const d=new Date(at);return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;};
const hash=s=>crypto.createHash('sha256').update(s).digest('hex').slice(0,20);
function estimate(s){
 const text=(s.app+' '+s.label+' '+s.title).toLowerCase();
 if(s.isGame||/steam|epicgames|minecraft|roblox|valorant|fortnite|counter.strike|dota|gta|gaming|pubg|bgmi|genshin|riot|netflix|primevideo|prime video|hotstar|jiocinema|disney|crunchyroll|spotify|twitch|kick\.com|tiktok|instagram|reddit|facebook|snapchat|youtube shorts|music video|entertainment|vlc|plex|kodi/.test(text))return 'distraction';
 if(/lecture|classroom|aakash|ncert|khanacademy|vidyakul|anki|physics|chemistry|mathematics|maths|gtu|coursera|udemy|unacademy|physicswallah|byjus|vedantu|geeksforgeeks|leetcode|quizlet|duolingo|textbook/.test(text))return 'study';
 if(/whatsapp|telegram|signal|discord|outlook|thunderbird|slack|teams|zoom|skype|gmail/.test(text))return 'communication';
 if(/code\.exe|visual studio|idea64|pycharm|notion|onenote|winword|excel|powerpnt|photoshop|figma|blender|obs64|obsidian|cursor|windsurf|canva|acrobat|terminal|powershell/.test(text))return 'productive';
 if(/explorer\.exe|applicationframehost|settings|calculator|taskmgr/.test(text))return 'neutral';
 return 'unknown';
}
class Tracker{
 constructor(saved={},device=crypto.randomUUID()){this.device=saved.device||device;this.rows=saved.rows||{};this.timeline=saved.timeline||[];this.previous=null;this.classifications=saved.classifications||{};this.lastError='';this.current=null;this.sequence=Number(saved.sequence)||0;}
 ingest(raw,now=Date.now(),enabled=true){
  const sample={app:String(raw.app||'').slice(0,160),label:String(raw.label||raw.app||'').slice(0,120),title:String(raw.title||'').slice(0,240),isGame:!!raw.isGame,idleSeconds:Math.max(0,Number(raw.idleSeconds)||0),active:enabled&&raw.active!==false&&!!raw.app&&Number(raw.idleSeconds)<300,at:now};
  const previous=this.previous;this.previous=sample;this.current=sample;const changed=[];
  // Credit the preceding foreground interval, never sleep/lock gaps or idle time.
  if(!previous||!previous.active||!sample.active||now<=previous.at||now-previous.at>15000)return changed;
  let cursor=previous.at;
  while(cursor<now){const midnight=new Date(cursor);midnight.setHours(24,0,0,0);const end=Math.min(now,midnight.getTime()),key=day(cursor),classification=this.classifications[this.classKey(previous)];
   const category=classification?.category||estimate(previous),id='activity_win_'+hash(this.device)+'_'+key+'_'+hash(previous.app+'|'+category),old=this.rows[id];
   const row={id,type:'activity',source:'windows',device:this.device,app:previous.app,label:previous.label,day:key,category,ai:!!classification?.ai,manual:!!classification?.manual,browserContainer:/^(chrome|msedge|firefox|brave|opera|vivaldi|arc)\.exe$/i.test(previous.app),durationMs:Math.min(86400000,(old?.durationMs||0)+end-cursor),startedAt:old?.startedAt||cursor,endedAt:end,updatedAt:now,rev:this.device+'-'+now+'-'+(++this.sequence)};
   this.rows[id]=row;changed.push(row);
   const last=this.timeline.at(-1);
   if(last&&last.app===previous.app&&last.title===previous.title&&last.category===category&&last.end===cursor&&day(last.start)===key){last.end=end;last.ms+=end-cursor;}
   else this.timeline.push({id:crypto.randomUUID(),app:previous.app,label:previous.label,title:previous.title,category,ai:!!classification?.ai,start:cursor,end,ms:end-cursor});
   cursor=end;
  }
  const cutoff=now-30*86400000;this.timeline=this.timeline.filter(x=>x.end>=cutoff).slice(-10000);for(const [key,row] of Object.entries(this.rows))if(row.endedAt<cutoff)delete this.rows[key];
  return changed;
 }
 classKey(sample){return hash(sample.app+'|'+String(sample.title||'').toLowerCase().replace(/\d+/g,'#'));}
 setClassification(sample,result){if(!CATEGORIES.includes(result?.category))throw new Error('Invalid activity category');this.classifications[this.classKey(sample)]={category:result.category,confidence:Number(result.confidence)||0,reason:String(result.reason||'').slice(0,160),ai:true,at:Date.now()};const keys=Object.keys(this.classifications);if(keys.length>1500)for(const k of keys.slice(0,keys.length-1500))delete this.classifications[k];}
 reset(){this.previous=null;this.current=null;}
 export(){return {version:1,device:this.device,rows:this.rows,timeline:this.timeline,classifications:this.classifications,sequence:this.sequence};}
 snapshot(){return {device:this.device,rows:Object.values(this.rows),timeline:this.timeline.slice(-100).reverse(),current:this.current,error:this.lastError};}
}
module.exports={Tracker,estimate,day};
