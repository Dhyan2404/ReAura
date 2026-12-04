// Keep one renderer alive, preserve readable fallback surfaces, and refresh fixed
// wallpaper sampling when the document scrolls. No extension settings are changed.
export function createGlassController({root,wallpaper,renderer,getSettings,onStatus}){
 let instance=null,generation=0,queue=Promise.resolve(),scrollFrame=0,disposed=false,lastScrollMark=0;
 const elements=()=>[...root.querySelectorAll(':scope > .glass')].filter(el=>!el.hidden);
 function clear(){instance?.destroy();instance=null;root.querySelectorAll('.webgl-on').forEach(el=>el.classList.remove('webgl-on'));}
 function suspend(){generation++;clear();if(scrollFrame)cancelAnimationFrame(scrollFrame);scrollFrame=0;}
 function refresh(){const ticket=++generation;
  const job=queue.then(async()=>{
   if(disposed||ticket!==generation)return;clear();const s=getSettings();
   if(!s||!s.webgl||s.solidPanels||s.reducedMotion||matchMedia('(prefers-reduced-motion: reduce)').matches||document.hidden){onStatus('Lightweight frosted glass');return;}
   try{
    onStatus('Preparing glass…');await document.fonts.ready;await wallpaper.decode();if(disposed||ticket!==generation||document.hidden)return;
    const panels=elements();for(const el of panels)el.dataset.config=JSON.stringify({cornerRadius:s.cornerRadius,zRadius:13,blurAmount:.13,refraction:.65,chromAberration:.025,edgeHighlight:.04,specular:.02,fresnel:.3,shadowOpacity:.1,tintStrength:.02});
    const next=await renderer.init({root,glassElements:panels,defaults:{cornerRadius:s.cornerRadius,blurAmount:.13,refraction:.65,sceneBackground:'#0d1729'}});
    if(disposed||ticket!==generation||document.hidden){next.destroy();return;}
    instance=next;panels.forEach(el=>el.classList.add('webgl-on'));onStatus('WebGL liquid glass · on');
   }catch(_){clear();onStatus('Frosted glass · WebGL unavailable');}
  });queue=job.catch(()=>{});return job;
 }
 function scroll(){if(disposed||!instance||document.hidden||scrollFrame)return;scrollFrame=requestAnimationFrame(()=>{scrollFrame=0;const now=performance.now();if(now-lastScrollMark<100)return;lastScrollMark=now;for(const el of elements()){const rect=el.getBoundingClientRect();if(rect.bottom>0&&rect.top<innerHeight)instance.markChanged(el);}});}
 // A trailing refresh also catches the end of very short/fast scrolls.
 let scrollEnd;const onScroll=()=>{scroll();clearTimeout(scrollEnd);scrollEnd=setTimeout(()=>{if(!disposed&&!document.hidden)instance?.markChanged();},120);};
 window.addEventListener('scroll',onScroll,{passive:true});
 return {refresh,suspend,markChanged:element=>instance?.markChanged(element),destroy(){disposed=true;suspend();clearTimeout(scrollEnd);window.removeEventListener('scroll',onScroll);}};
}
