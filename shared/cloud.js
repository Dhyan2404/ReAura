import {reconcilePaused,reconcileSession} from "../extension/sync-clock.js";
import {runTransaction} from 'firebase/firestore';
import {newer,validRecord} from './core.js';
// Offline changes stay in the local outbox. A transaction prevents an older
// device revision from overwriting a newer cloud revision after reconnection.
export async function commitRecord(db,ref,record){
  return runTransaction(db,async tx=>{
    const snapshot=await tx.get(ref);const remote=snapshot.exists()?snapshot.data():null;
    // An overdue phase on one device must not replace a newer timer on another.
    if(record.type==='control'&&record.transitionFrom&&remote&&remote.timer?.id!==record.transitionFrom&&remote.timer?.id!==record.timer?.id)return remote;
    const reconciled=reconcilePaused(record,remote)||reconcileSession(record,remote);if(reconciled){record={...reconciled,updatedAt:Math.max(record.updatedAt,remote.updatedAt)+1,rev:record.rev+"-merged"};}
    if(remote&&validRecord(remote)&&!newer(record,remote))return remote;
    tx.set(ref,record);return record;
  });
}
