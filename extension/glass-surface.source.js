import {scheduleGlass} from './liquid-glass.js';
let timer;new MutationObserver(()=>{clearTimeout(timer);timer=setTimeout(scheduleGlass,180);}).observe(document.querySelector('main')||document.body,{childList:true,subtree:true});
