import {onRequest} from 'firebase-functions/v2/https';
import {defineSecret,defineString} from 'firebase-functions/params';
import {initializeApp} from 'firebase-admin/app';
import {getAuth} from 'firebase-admin/auth';
import {getFirestore,Timestamp} from 'firebase-admin/firestore';
import {generate,prepare} from './ai.js';
const adminApp=initializeApp();
const database=defineString('FIRESTORE_DATABASE_ID',{default:'dhyan'});
const key=defineSecret('GEMINI_API_KEY');
// A membership check alone is insufficient: strangers can create their own anonymous spaces.
const allowedSpace=defineString('ALLOWED_SPACE_ID',{description:'Your private space ID from Regain Settings. Only this space can use the paid Gemini key.'});
const model=defineString('GEMINI_MODEL',{default:'gemini-3.5-flash-lite'});
export const regainAI=onRequest({region:'asia-southeast1',secrets:[key],cors:true,maxInstances:2,concurrency:8,timeoutSeconds:40,memory:'256MiB'},async(req,res)=>{
 res.set('Cache-Control','no-store');
 if(req.method!=='POST')return res.status(405).json({error:'Use POST.'});
 if((req.rawBody?.length||0)>24000)return res.status(413).json({error:'Request is too large.'});
 try{
  const match=/^Bearer ([^\s]+)$/.exec(req.get('Authorization')||'');if(!match)return res.status(401).json({error:'Connect your device first.'});
  let user;try{user=await getAuth().verifyIdToken(match[1],true);}catch{return res.status(401).json({error:'Device authentication expired. Reconnect sync.'});}
  const {spaceId,kind,input}=req.body||{};
  if((req.body?.databaseId||'dhyan')!==database.value())return res.status(400).json({error:'Backend database differs from your app. Update FIRESTORE_DATABASE_ID on the backend.'});
  if(!allowedSpace.value()||spaceId!==allowedSpace.value())return res.status(403).json({error:'AI is restricted to the private space configured on your backend.'});
  const db=getFirestore(adminApp,database.value()),member=await db.doc(`spaces/${spaceId}/members/${user.uid}`).get();if(!member.exists||member.data().revoked)return res.status(403).json({error:'Pair this device first.'});
  try{prepare(kind,input);}catch(e){return res.status(400).json({error:e.message});}
  const now=Date.now(),day=new Date(now).toISOString().slice(0,10),ref=db.doc(`aiQuotas/${spaceId}_${day}`);
  await db.runTransaction(async tx=>{const snap=await tx.get(ref),q=snap.data()||{},minute=Math.floor(now/60000),count=q.minute===minute?(q.minuteCount||0):0;if((q.calls||0)>=8640||count>=12){const e=new Error('Your private AI call limit has been reached.');e.status=429;throw e;}tx.set(ref,{calls:(q.calls||0)+1,minute,minuteCount:count+1,expiresAt:Timestamp.fromMillis(now+3*86400000)});});
  const result=await generate({kind,input,key:key.value(),model:model.value()});return res.json({result});
 }catch(e){return res.status(e.status||502).json({error:['Gemini quota reached. Try again later.','Check the backend Gemini secret and API permissions.','The configured Gemini model is unavailable.','Gemini request failed.','Your private AI call limit has been reached.'].includes(e.message)?e.message:'AI is unavailable. Local planning and tracking remain available.'});}
});
