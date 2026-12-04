// Keep controls and optical plates mounted when records or pages change.
// One selection lens moves behind the labels. No idle animation or polling.
const hosts=new Map();
const reduced=()=>matchMedia('(prefers-reduced-motion: reduce)').matches||document.documentElement.dataset.reduced==='true';
function position(state,animate=true){
 const item=state.host.querySelector('.nav-item.active');if(!item||!state.host.getClientRects().length){state.lens.hidden=true;return;}
 state.lens.hidden=false;
 const bounds=state.host.getBoundingClientRect(),to=item.getBoundingClientRect();
 const x=to.left-bounds.left-state.host.clientLeft,y=to.top-bounds.top-state.host.clientTop;
 const next={x,y,w:to.width,h:to.height},previous=state.rect;
 if(previous&&previous.x===x&&previous.y===y&&previous.w===next.w&&previous.h===next.h&&animate)return;
 const current=state.motion?.playState==='running'?state.lens.getBoundingClientRect():null;
 const start=current?{x:current.left-bounds.left-state.host.clientLeft,y:current.top-bounds.top-state.host.clientTop}:previous;
 state.motion?.cancel();state.motion=null;
 Object.assign(state.lens.style,{width:next.w+'px',height:next.h+'px',transform:`translate(${x}px,${y}px)`});
 if(animate&&start&&!reduced()&&(start.x!==x||start.y!==y)){
  const horizontal=state.host.id==='mobile-nav',mx=start.x+(x-start.x)*.63,my=start.y+(y-start.y)*.63;
  state.motion=state.lens.animate([
   {transform:`translate(${start.x}px,${start.y}px)`},
   {transform:`translate(${mx}px,${my}px) scale(${horizontal?'1.10,.95':'.97,1.12'})`,offset:.54},
   {transform:`translate(${x}px,${y}px)`}
  ],{duration:260,easing:'cubic-bezier(.22,.7,.22,1)'});
 }
 state.rect=next;
}
export function updateNavigation(host,tabs,view,icon){
 let state=hosts.get(host);
 if(!state){
  const lens=document.createElement('span');lens.className='navigation-lens';lens.setAttribute('aria-hidden','true');lens.setAttribute('data-liquid-ignore','');host.append(lens);
  for(const [key,label] of tabs){const a=document.createElement('a');a.href='#'+key;a.className='nav-item';const graphic=document.createElement('span');graphic.setAttribute('aria-hidden','true');graphic.innerHTML=icon(key);const text=document.createElement('span');text.textContent=label;a.append(graphic,text);host.append(a);}
  state={host,lens,rect:null,motion:null};hosts.set(host,state);new ResizeObserver(()=>position(state,false)).observe(host);
  host.classList.add('sliding-navigation');
 }
 for(const item of host.querySelectorAll('.nav-item')){const active=item.hash==='#'+view;item.classList.toggle('active',active);if(active)item.setAttribute('aria-current','page');else item.removeAttribute('aria-current');}
 position(state);
}
function stopMotion(){for(const state of hosts.values()){state.motion?.cancel();state.motion=null;position(state,false);}}
matchMedia('(prefers-reduced-motion: reduce)').addEventListener('change',stopMotion);
document.addEventListener('visibilitychange',()=>{if(document.hidden)stopMotion();});
window.addEventListener('pagehide',stopMotion);

new MutationObserver(()=>{if(reduced())stopMotion();}).observe(document.documentElement,{attributes:true,attributeFilter:["data-reduced"]});
