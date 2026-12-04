import {MOTIONS} from './motion-catalog.js';
export function motionFrames(item,intensity='subtle'){const a=intensity==='full'?1:.55,d=item.distance*a;
 switch(item.recipe){
 case 'rise':return [{opacity:.15,transform:`translateY(${d}px)`},{opacity:1,transform:'translateY(0)'}];
 case 'slide':return [{opacity:.3,transform:`translateX(${-d}px)`},{opacity:1,transform:'translateX(0)'}];
 case 'settle':return [{opacity:.4,transform:`translateY(${-d*.7}px) scale(.985)`},{opacity:1,transform:'translateY(0) scale(1)'}];
 case 'bloom':return [{opacity:.25,transform:`scale(${1-.035*a})`},{opacity:1,transform:'scale(1)'}];
 case 'reveal':return [{opacity:.35,transform:`translateY(${d*.4}px)`},{opacity:1,transform:'translateY(0)'}];
 case 'lift':return [{transform:'translateY(0)'},{transform:`translateY(${-d*.3}px)`}];
 case 'tilt':return [{transform:'rotate(0deg)'},{transform:`rotate(${.7*a}deg)`}];
 case 'breathe':return [{transform:'scale(1)'},{transform:`scale(${1+.022*a})`},{transform:'scale(1)'}];
 case 'tap':return [{transform:'scale(1)'},{transform:`scale(${1-.045*a})`},{transform:'scale(1)'}];
 case 'sink':return [{transform:'translateY(0)'},{transform:`translateY(${d*.25}px)`},{transform:'translateY(0)'}];
 case 'bounce':return [{transform:'translateY(0)'},{transform:`translateY(${-d*.4}px)`},{transform:'translateY(0)'}];
 case 'shine':return [{filter:'brightness(1)'},{filter:`brightness(${1+.22*a})`},{filter:'brightness(1)'}];
 case 'glow':return [{boxShadow:'0 0 0 0 transparent'},{boxShadow:`0 0 ${14*a}px color-mix(in srgb, var(--accent) 30%, transparent)`},{boxShadow:'0 0 0 0 transparent'}];
 case 'spark':return [{opacity:1},{opacity:.65},{opacity:1}];
 default:return [{transform:'scale(1)',opacity:1},{transform:`scale(${1+.025*a})`,opacity:.82},{transform:'scale(1)',opacity:1}];
 }
}
export function createMotion({getSettings}){
 const active=new Map(),stamps=new Map(),lastPlay=new WeakMap();let pending=0,disposed=false;
 const reduced=()=>{const s=getSettings();return !s||s.reducedMotion||s.motionIntensity==='off'||matchMedia('(prefers-reduced-motion: reduce)').matches;};
 function play(element,item,preview=false){const prefs=getSettings();if(!preview&&((item.trigger==='hover'&&prefs?.motionHover===false)||(item.trigger==='press'&&prefs?.motionPress===false)||(item.trigger==='enter'&&prefs?.motionEntrance===false)))return false;if(disposed||reduced()||document.hidden||!element?.animate||element.disabled||(!preview&&element.closest('[hidden]')))return false;const now=Date.now();if(!preview&&item.trigger==='value'&&now-(lastPlay.get(element)||0)<1800)return false;lastPlay.set(element,now);active.get(element)?.cancel();const animation=element.animate(motionFrames(item,getSettings().motionIntensity),{duration:item.duration*(Number(prefs.motionDuration)||100)/100,delay:preview?0:item.delay,easing:'cubic-bezier(.2,.75,.25,1)',fill:'none'});active.set(element,animation);animation.finished?.catch(()=>{}).finally(()=>{if(active.get(element)===animation)active.delete(element);});return true;}
 function enter(){if(reduced())return;for(const item of MOTIONS.filter(m=>m.trigger==='enter'))document.querySelectorAll(item.selector).forEach(e=>play(e,item));}
 function delegated(event,kind){if(reduced())return;for(const item of MOTIONS.filter(m=>m.trigger===kind)){const target=event.target.closest?.(item.selector);if(!target||event.relatedTarget&&target.contains(event.relatedTarget))continue;play(target,item);}}
 const hover=e=>delegated(e,'hover'),press=e=>delegated(e,'press'),focus=e=>delegated(e,'focus'),change=e=>delegated(e,'change');document.addEventListener('focusin',focus);document.addEventListener('change',change);document.addEventListener('pointerover',hover);document.addEventListener('pointerdown',press);
 const fingerprint=e=>e.textContent+'|'+(('value' in e)?e.value:'')+'|'+(e.checked||false)+'|'+e.children.length;
 function scan(initial=false){pending=0;for(const item of MOTIONS.filter(m=>['value','change'].includes(m.trigger))){document.querySelectorAll(item.selector).forEach((element,index)=>{const key=item.id+':'+index,value=fingerprint(element);if(!initial&&stamps.has(key)&&stamps.get(key)!==value)play(element,item);stamps.set(key,value);});}}
 const observer=new MutationObserver(()=>{if(!pending&&!disposed)pending=requestAnimationFrame(()=>scan());});observer.observe(document.getElementById('my-root'),{subtree:true,childList:true,characterData:true,attributes:true,attributeFilter:['value','class','hidden']});scan(true);
 const stop=()=>{for(const animation of active.values())animation.cancel();active.clear();},visibility=()=>{if(document.hidden)stop();else scan(true);};document.addEventListener('visibilitychange',visibility);
 return {enter,preview:(e,id)=>play(e,MOTIONS.find(m=>m.id===id)||MOTIONS[0],true),refresh(){if(reduced())stop();},destroy(){disposed=true;observer.disconnect();if(pending)cancelAnimationFrame(pending);stop();document.removeEventListener('focusin',focus);document.removeEventListener('change',change);document.removeEventListener('pointerover',hover);document.removeEventListener('pointerdown',press);document.removeEventListener('visibilitychange',visibility);}};
}
