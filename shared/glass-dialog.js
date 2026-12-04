import {escapeHTML as esc} from './core.js';

/** Keyboard-safe, promise-based dialog for device actions. No browser prompts. */
export function askGlass({title,body='',label='',value='',confirm='Continue',danger=false}) {
  return new Promise(resolve=>{
    const origin=document.activeElement,dialog=document.createElement('dialog');
    dialog.className='device-sheet';
    const id='sheet-'+crypto.randomUUID();
    dialog.setAttribute('aria-labelledby',id);
    dialog.innerHTML=`<form method="dialog"><span class="eyebrow">DHYAN · YOUR SPACE</span><h2 id="${id}">${esc(title)}</h2><p class="muted">${esc(body)}</p>${label?`<label class="stack-label">${esc(label)}<input name="answer" maxlength="60" value="${esc(value)}" required autocomplete="off"></label>`:''}<div class="sheet-actions"><button class="btn secondary" type="button" value="cancel">Cancel</button><button class="btn ${danger?'danger-action':''}" value="confirm">${esc(confirm)}</button></div></form>`;
    document.body.append(dialog);
    const done=()=>{const answer=dialog.returnValue==='confirm'?(label?dialog.querySelector('input').value.trim():true):null;dialog.remove();if(origin?.isConnected)origin.focus({preventScroll:true});resolve(answer);};
    dialog.addEventListener('close',done,{once:true});dialog.querySelector('button[value=cancel]').onclick=()=>dialog.close('cancel');
    dialog.addEventListener('click',event=>{if(event.target===dialog){const r=dialog.getBoundingClientRect();if(event.clientX<r.left||event.clientX>r.right||event.clientY<r.top||event.clientY>r.bottom)dialog.close('cancel');}});
    dialog.showModal();
    (dialog.querySelector('input')||dialog.querySelector('button[value=cancel]')).focus();
  });
}
