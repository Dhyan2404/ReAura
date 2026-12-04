const key='glassBlur';
const transparency=matchMedia('(prefers-reduced-transparency: reduce)');
const contrast=matchMedia('(forced-colors: active)');
let level=55;
export const getGlassBlur=()=>level;
export const glassBlurUnavailable=()=>transparency.matches||contrast.matches;
export function setGlassBlur(raw){
 const value=Number(raw);level=raw!=null&&Number.isFinite(value)?Math.min(100,Math.max(0,Math.round(value/5)*5)):55;
 document.documentElement.style.setProperty('--dh-glass-blur',level*.3+'px');
 return level;
}
export function watchGlassBlur(refresh=()=>{}){
 let updated=false;
 chrome.storage.onChanged.addListener((changes,area)=>{
  if(area==='local'&&changes[key]){updated=true;setGlassBlur(changes[key].newValue);refresh();}
 });
 chrome.storage.local.get(key).then(values=>{if(!updated&&values[key]!=null){setGlassBlur(values[key]);refresh();}}).catch(()=>{});
 transparency.addEventListener('change',refresh);contrast.addEventListener('change',refresh);
}
