import {clockNow} from "./sync-clock.js";
export function timerIntervals(t,now=clockNow()) {const out=(t.creditIntervals||[]).map(x=>Array.isArray(x)?{start:x[0],end:x[1]}:{start:x.start,end:x.end});if(t.running&&!t.creditPaused){const a=t.segmentStartedAt||t.runningSince||t.startedAt,b=t.clockMode==='stopwatch'?now:Math.min(now,t.endsAt);if(b>a)out.push({start:a,end:b});}return out;}
export function excludedDuration(t,now=clockNow()){return (t.excludedMs||0)+(t.creditPaused&&t.creditCheckedAt?Math.max(0,Math.min(now,t.endsAt||now)-t.creditCheckedAt):0);}
// Both the native companions and the extension use these phase transitions.
export function pomodoroOptions(settings={}){return {focusMinutes:Number(settings.focusMinutes)||25,breakMinutes:Number(settings.breakMinutes)||5,longBreakMinutes:Number(settings.longBreakMinutes)||15,rounds:Number(settings.rounds)||4,autoNextRound:!!settings.autoNextRound};}
export function phaseTransition(timer,settings={},now=clockNow()){
 if(!timer||!timer.running||timer.clockMode==='stopwatch'||timer.endsAt>now)return null;
 const session={type:'session',observedElapsed:timer.totalMs,excludedMs:excludedDuration(timer,timer.endsAt),creditIntervals:timerIntervals(timer,timer.endsAt),tag:timer.tag||'Self study',label:timer.label,mode:timer.mode,startedAt:timer.startedAt,endedAt:timer.endsAt,durationMs:Math.max(0,timer.totalMs-excludedDuration(timer,timer.endsAt)),completed:true,device:timer.device};
 if(timer.extensionMode!=='pomodoro')return {session,next:null};
 const options={...pomodoroOptions(settings),...timer.pomodoro},root=timer.rootId||timer.id,round=timer.round||1,breakPhase=timer.mode==='focus';
 const minutes=breakPhase?(round%options.rounds===0?options.longBreakMinutes:options.breakMinutes):options.focusMinutes,totalMs=minutes*60000;
 const running=breakPhase||options.autoNextRound,strict=breakPhase?false:!!timer.focusStrict;
 const next={...timer,id:root+(breakPhase?'_b'+round:'_f'+(round+1)),rootId:root,round:breakPhase?round:round+1,mode:breakPhase?'break':'focus',totalMs,remainingMs:totalMs,startedAt:timer.endsAt,runningSince:timer.endsAt,endsAt:timer.endsAt+totalMs,running,strict,creditIntervals:[],segmentStartedAt:timer.endsAt,excludedMs:0,creditPaused:false,creditCheckedAt:0,autoPaused:false,pauseReason:'',focusStrict:breakPhase?!!timer.strict:!!timer.focusStrict,pomodoro:options};
 return {session,next};
}
