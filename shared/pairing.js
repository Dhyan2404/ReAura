import {doc,runTransaction,setDoc,updateDoc,serverTimestamp,Timestamp,increment} from 'firebase/firestore';
export function normalizePairCode(input){
  const code=String(input||'').replace(/[\s-]/g,'').toUpperCase();
  if(!/^[A-F0-9]{32}$/.test(code))throw new Error('Paste the complete pairing code from your other device.');
  return code;
}
export const formatPairCode=code=>normalizePairCode(code).match(/.{4}/g).join('-');
export function newPairCode(){const bytes=new Uint8Array(16);globalThis.crypto.getRandomValues(bytes);return Array.from(bytes,b=>b.toString(16).padStart(2,'0')).join('').toUpperCase();}
export async function ensurePersonalSpace(db,userId,label){
  const ref=doc(db,'spaces',userId,'members',userId);
  await runTransaction(db,async tx=>{const s=await tx.get(ref);if(s.exists()&&s.data().revoked)throw new Error('This device was removed. Use a new invitation from a connected device.');if(!s.exists())tx.set(ref,{uid:userId,label:String(label).slice(0,60),invite:'',addedAt:serverTimestamp()});});
  return userId;
}
export async function createPairing(db,spaceId,userId){
  const code=newPairCode();await setDoc(doc(db,'pairings',code),{spaceId,issuer:userId,usedBy:null,createdAt:serverTimestamp(),expiresAt:Timestamp.fromMillis(Date.now()+10*60*1000)});return formatPairCode(code);
}
export async function redeemPairing(db,input,userId,label){
  const code=normalizePairCode(input);const ref=doc(db,'pairings',code);
  return runTransaction(db,async tx=>{
    const s=await tx.get(ref);if(!s.exists())throw new Error('That code was not found. Generate a new code on your other device.');
    const invite=s.data();if(invite.usedBy!==null)throw new Error('That code has already been used. Generate a new one.');
    if(invite.expiresAt.toMillis()<=Date.now())throw new Error('That code has expired. Generate a new one.');
    const member=doc(db,'spaces',invite.spaceId,'members',userId);const existing=await tx.get(member);
    if(existing.exists()&&!existing.data().revoked)throw new Error('These devices are already linked to the same data.');
    tx.update(ref,{usedBy:userId});tx.set(member,{uid:userId,label:String(label).slice(0,60),invite:code,addedAt:serverTimestamp()});return invite.spaceId;
  });
}

// A bounded, expiring QR session can enroll several devices concurrently.
export async function createPairSession(db,spaceId,userId){
 const code='Q'+newPairCode(),expiresAt=Date.now()+10*60*1000;
 await setDoc(doc(db,'pairingSessions',code),{spaceId,issuer:userId,createdAt:serverTimestamp(),expiresAt:Timestamp.fromMillis(expiresAt),closed:false,count:0,maxDevices:8});
 return {code,expiresAt,maxDevices:8};
}
export async function closePairSession(db,code){await updateDoc(doc(db,'pairingSessions',code),{closed:true});}
export async function redeemPairSession(db,code,userId,label){
 if(!/^Q[A-F0-9]{32}$/.test(code))throw new Error('Invalid QR code.');
 return runTransaction(db,async tx=>{
  const ref=doc(db,'pairingSessions',code),snap=await tx.get(ref);if(!snap.exists())throw new Error('QR not found in this database. Generate a new QR on your connected device.');
  const invite=snap.data();if(invite.closed||invite.expiresAt.toMillis()<=Date.now())throw new Error('This QR has expired or was closed. Create a new one.');
  const member=doc(db,'spaces',invite.spaceId,'members',userId),existing=await tx.get(member);
  if(existing.exists()&&!existing.data().revoked)return invite.spaceId;
  if(invite.count>=invite.maxDevices)throw new Error('All eight QR places have been used. Create a new QR.');
  // A server-side increment stays valid when rules evaluate a contended commit
  // before its transaction version check. Firestore can then retry stale reads.
  tx.update(ref,{count:increment(1)});
  tx.set(doc(db,'pairingSessions',code,'claims',userId),{uid:userId,spaceId:invite.spaceId,joinedAt:serverTimestamp()});
  tx.set(member,{uid:userId,label:String(label).slice(0,60),invite:code,addedAt:serverTimestamp()});return invite.spaceId;
 });
}

export async function revokeDevice(db,spaceId,actor,uid){if(!uid||uid===actor)throw new Error('Choose a different connected device.');await updateDoc(doc(db,'spaces',spaceId,'members',uid),{revoked:true,revokedAt:serverTimestamp(),revokedBy:actor});}
export async function nameDevice(db,spaceId,uid,label){await updateDoc(doc(db,'spaces',spaceId,'members',uid),{label:String(label||'Device').trim().slice(0,60),lastSeenAt:serverTimestamp()});}

// Only the selected phone approves enrollment; companions never scan or import a space.
export async function createDeviceRequest(db,userId,label,deviceId,hostId=''){
 const code='R'+newPairCode(),expiresAt=Date.now()+10*60*1000;
 await setDoc(doc(db,'deviceRequests',code),{uid:userId,label:String(label).slice(0,60),deviceId,hostId,state:'pending',createdAt:serverTimestamp(),expiresAt:Timestamp.fromMillis(expiresAt)});
 return {code,expiresAt,maxDevices:1};
}
export async function selectPrimary(db,spaceId,userId,deviceId){await setDoc(doc(db,'spaces',spaceId,'authority','primary'),{uid:userId,deviceId,selectedAt:serverTimestamp()});}
export async function approveDeviceRequest(db,spaceId,userId,input){const {code}=JSON.parse(input);if(!/^R[A-F0-9]{32}$/.test(code))throw new Error('Scan a companion enrollment QR.');return runTransaction(db,async tx=>{const ref=doc(db,'deviceRequests',code),snap=await tx.get(ref);if(!snap.exists())throw new Error('QR not found.');const r=snap.data();if(r.state!=='pending'||r.expiresAt.toMillis()<=Date.now())throw new Error('QR expired or already approved.');tx.update(ref,{state:'approved',spaceId,approvedBy:userId,approvedAt:serverTimestamp()});tx.set(doc(db,'spaces',spaceId,'members',r.uid),{uid:r.uid,label:r.label,invite:code,addedAt:serverTimestamp()});return r;});}
