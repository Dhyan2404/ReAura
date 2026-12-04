import {askGlass} from './glass-dialog.js';
import {connectionState} from './connection-state.js';
import QRCode from 'qrcode';
import jsQR from 'jsqr';
import {encodePair,pairPayload,databaseID} from './connection.js';
import {escapeHTML as esc} from './core.js';
export async function qrImage(payload){return QRCode.toDataURL(payload,{errorCorrectionLevel:'M',margin:4,width:336,color:{dark:'#101b0eff',light:'#ffffffff'}});}
export function decodeQR(image){const r=jsQR(image.data,image.width,image.height,{inversionAttempts:'attemptBoth'});if(!r)throw new Error('No readable QR found. Use a clear screenshot containing the whole QR.');pairPayload(r.data);return r.data;}
export function deviceLinkUI(api){
 let previousIdentity='',root=null,session=null,qr='',busy=false,stream=null,frame=0,lastFrame=0,review='',error='',notice='',displayedDatabase=null;
 const q=s=>root?.querySelector(s);
 const status=()=>api.status();
 const setNote=(message,failed=false)=>{if(failed)error=message;else{notice=message;error='';}update();};
 function stopCamera(){cancelAnimationFrame(frame);stream?.getTracks().forEach(t=>t.stop());stream=null;if(q('[data-qr-video]'))q('[data-qr-video]').srcObject=null;if(q('[data-qr-camera]'))q('[data-qr-camera]').hidden=true;}
 async function action(fn){if(busy)return;busy=true;error='';update();try{await fn();}catch(e){setNote(e.message,true);}finally{busy=false;update();}}
 function update(){if(!root?.isConnected)return;const s=status();const identity=[s.spaceId,s.signedOut,s.databaseId].join('|');if(previousIdentity&&previousIdentity!==identity){notice='';error='';session=null;qr='';q('[data-link-session]').hidden=true;}previousIdentity=identity;
  q('[data-link-state]').textContent=connectionState(s).title;
  q('[data-link-note]').textContent=error||notice||s.error||connectionState(s).detail;
  q('[data-link-note]').classList.toggle('link-error',!!(error||s.error));
  q('[data-link-database-current]').textContent='Database · '+s.databaseId;
  if(displayedDatabase!==s.databaseId){q('[data-link-database]').value=s.databaseId;displayedDatabase=s.databaseId;}
  for(const b of root.querySelectorAll('[data-link-action],form button'))b.disabled=busy;
  q('[data-link-create]').disabled=busy||!s.ready||s.enabled===false;const nameButton=q('[data-link-action=rename-device]');if(nameButton)nameButton.disabled=busy||!s.paired||s.enabled===false;
  q('[data-link-members]').innerHTML=(s.members||[]).map(m=>`<li><span class="link-device-icon" aria-hidden="true">✓</span><span>${esc(m.label||'Device')}<small>${m.current?'This device':'Approved for this space'}</small></span>${!m.current&&api.remove?`<button class="btn secondary" data-link-action="remove-device" data-device-uid="${esc(m.uid)}">Remove</button>`:''}</li>`).join('')||'<li class="device-empty">Your approved devices will appear here.</li>';
  const remaining=session?Math.max(0,Math.ceil((session.expiresAt-Date.now())/1000)):0;
  if(session&&remaining===0){q('[data-link-qr]').hidden=true;q('[data-link-expiry]').textContent='QR expired. Create another to add devices.';}else if(session){q('[data-link-expiry]').textContent=`Scan with your primary phone · expires in ${Math.floor(remaining/60)}:${String(remaining%60).padStart(2,'0')}`;}
 }
 function preview(payload){stopCamera();pairPayload(payload);review=payload;q('[data-link-input]').value=payload;const info=pairPayload(payload);q('[data-link-review]').textContent='QR read. Database: '+(info.database||status().databaseId)+'. Select Connect this device to join.';q('[data-link-review]').hidden=false;setNote('QR read. Review the database, then connect.');}
 async function camera(){stopCamera();if(!navigator.mediaDevices?.getUserMedia)throw new Error('Camera is unavailable here. Use Read QR image or paste the code.');
  stream=await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:'environment'},width:{ideal:640}},audio:false});
  if(!root?.isConnected||document.hidden){stopCamera();return;}q('[data-qr-camera]').hidden=false;const video=q('[data-qr-video]');video.srcObject=stream;await video.play();
  const canvas=document.createElement('canvas'),ctx=canvas.getContext('2d',{willReadFrequently:true});
  function scan(now){if(!stream)return;if(now-lastFrame>180&&video.readyState>=2){lastFrame=now;const scale=Math.min(1,800/video.videoWidth);canvas.width=Math.round(video.videoWidth*scale);canvas.height=Math.round(video.videoHeight*scale);ctx.drawImage(video,0,0,canvas.width,canvas.height);const r=jsQR(ctx.getImageData(0,0,canvas.width,canvas.height).data,canvas.width,canvas.height);if(r){try{preview(r.data);}catch(e){setNote(e.message,true);}if(!stream)return;}}
   frame=requestAnimationFrame(scan);
  }frame=requestAnimationFrame(scan);
 }
 function mount(target){stopCamera();root=target;displayedDatabase=null;if(!root)return;
  root.classList.add('device-link');root.innerHTML=`<div class="link-heading"><div><span class="link-eyebrow">YOUR DEVICES. ONE SPACE.</span><h2>Connect your devices</h2></div><span data-link-state class="link-status"></span></div><p data-link-note role="status" aria-live="polite"></p><p data-link-database-current class="link-caption"></p><details class="link-database-details" ${status().error?'open':''}><summary>Database connection</summary><form data-link-db-form><label>Firestore Database ID or Data-tab URL<input data-link-database required autocomplete="off" spellcheck="false" placeholder="dhyan"></label><button class="btn primary" type="submit">Save and reconnect</button></form><p class="link-caption">Find the Database ID in the Firestore database selector. A collection name is different. Publish the supplied rules in that same database. Your existing database does not need deleting.</p></details><div class="link-columns"><section><h3>Show a QR</h3><p>Your phone keeps the main data and approves this companion.</p><button class="btn primary" data-link-action="create" data-link-create>Create device QR</button><div data-link-session hidden><img data-link-qr alt="Private Dhyan device-pairing QR" width="280" height="280"><p data-link-expiry class="link-caption"></p><label>Pairing code<input data-link-output readonly></label><div class="link-actions"><button class="btn secondary" data-link-action="copy">Copy link data</button><button class="btn secondary" data-link-action="close">Done linking</button></div><p class="link-caption">Only your primary phone can approve this QR. It expires after ten minutes.</p></div></section><section hidden><h3>Join this space</h3><p>Scan the QR shown on your other device.</p><div class="link-actions"><button class="btn secondary" data-link-action="scan">Scan QR</button><button class="btn secondary" data-link-action="image">Read QR image</button></div><input data-link-file type="file" accept="image/*" hidden><div data-qr-camera hidden><video data-qr-video playsinline muted aria-label="Camera preview for QR scanning"></video><button class="btn secondary" data-link-action="stop">Stop camera</button></div><form data-link-join><label>Or paste a pairing code / link data<textarea data-link-input rows="2" maxlength="1800" required autocomplete="off" spellcheck="false"></textarea></label><p data-link-review class="link-caption" hidden></p><button class="btn primary" type="submit">Connect this device</button></form></section></div><div class="link-devices"><h3>Approved devices</h3>${api.rename?'<button class="btn secondary" data-link-action="rename-device">Name this device</button>':''}<ul data-link-members></ul></div>`;
  if(session){q('[data-link-session]').hidden=false;q('[data-link-qr]').src=qr;q('[data-link-output]').value=session.code;}
  root.addEventListener('click',e=>{const a=e.target.closest('[data-link-action]')?.dataset.linkAction;if(!a)return;e.preventDefault();e.stopPropagation();
   if(a==='stop'){stopCamera();return;}if(a==='image'){q('[data-link-file]').click();return;}
   action(async()=>{
    if(a==='remove-device'){const uid=e.target.closest('[data-device-uid]').dataset.deviceUid;if(await askGlass({title:'Remove this device?',body:'Its access to your shared space will be revoked. Your primary phone can approve it again with a new QR.',confirm:'Remove device',danger:true})){await api.remove(uid);setNote('Device removed. Its invitations no longer grant access.');}}
    if(a==='rename-device'){const label=await askGlass({title:'Name this device',body:'Choose a name you can recognize on your other devices.',label:'Device name',value:status().members?.find(m=>m.current)?.label||'',confirm:'Save name'});if(label){await api.rename(label);setNote('Device name saved.');}}
    if(a==='create'){if(session)await api.close(session.code);session={...await api.create(),database:status().databaseId};const payload=encodePair(session,session.database);qr=await qrImage(payload);q('[data-link-session]').hidden=false;q('[data-link-qr]').hidden=false;q('[data-link-qr]').src=qr;q('[data-link-output]').value=session.code;setNote('Scan this QR with your primary phone, then approve this companion.');}
    if(a==='close'&&session){await api.close(session.code);session=null;qr='';q('[data-link-session]').hidden=true;setNote('QR closed. Already connected devices stay linked.');}
    if(a==='copy'&&session){const payload=encodePair(session,session.database);try{await api.copy(payload);}catch{q('[data-link-output]').value=payload;q('[data-link-output]').select();throw new Error('Clipboard unavailable. Copy the selected link data manually.');}setNote('Pairing link data copied.');}
    if(a==='scan')await camera();
   });
  });
  root.addEventListener('submit',e=>{e.preventDefault();e.stopPropagation();const form=e.target;action(async()=>{
   if(form.hasAttribute('data-link-db-form')){stopCamera();if(session){await api.close(session.code);session=null;qr='';q('[data-link-session]').hidden=true;}const value=databaseID(q('[data-link-database]').value);setNote('Connecting to '+value+'…');await api.database(value);setNote('Database selection saved. '+(status().error||'Connection refreshed.'));}
   else if(form.hasAttribute('data-link-join')){const payload=q('[data-link-input]').value,parsed=pairPayload(payload);stopCamera();if(session&&parsed.code!==session.code){await api.close(session.code);session=null;qr='';q('[data-link-session]').hidden=true;}setNote('Linking this device…');await api.join(payload);q('[data-link-input]').value='';q('[data-link-review]').hidden=true;setNote('Connected. All linked devices now share this space.');}
  });});
  q('[data-link-file]').addEventListener('change',e=>{const file=e.target.files?.[0];e.target.value='';if(!file)return;action(async()=>{if(file.size>12*1024*1024)throw new Error('Choose a QR image smaller than 12 MB.');const bitmap=await createImageBitmap(file);try{const canvas=document.createElement('canvas'),ratio=Math.min(1,1800/Math.max(bitmap.width,bitmap.height));canvas.width=Math.round(bitmap.width*ratio);canvas.height=Math.round(bitmap.height*ratio);const ctx=canvas.getContext('2d',{willReadFrequently:true});ctx.drawImage(bitmap,0,0,canvas.width,canvas.height);preview(decodeQR(ctx.getImageData(0,0,canvas.width,canvas.height)));}finally{bitmap.close();}});});
  update();
 }
 setInterval(update,1000);document.addEventListener('visibilitychange',()=>{if(document.hidden)stopCamera();});window.addEventListener('regain-pause',stopCamera);
 return {mount,update,stop:stopCamera,get active(){return busy||!!stream;}};
}
