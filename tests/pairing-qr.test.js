import test from 'node:test';import assert from 'node:assert/strict';
import QRCode from 'qrcode';import jsQR from 'jsqr';import {PNG} from 'pngjs';
import {databaseID,connectionError,pairPayload,encodePair,cacheScope,spaceStorageKey} from '../shared/connection.js';
test('database selection accepts exact IDs and Firebase URLs, rejects collection names and wrong projects',()=>{
 assert.equal(databaseID('(default)'),'(default)');assert.equal(databaseID('https://console.firebase.google.com/project/reaura-cloud-dhyan/firestore/databases/-default-/data'),'(default)');assert.equal(databaseID('my-study-db'),'my-study-db');
 assert.equal(databaseID('https://console.firebase.google.com/project/reaura-cloud-dhyan/firestore/databases/my-study-db/data/~2Fd'),'my-study-db');
 assert.throws(()=>databaseID('d'),/Database ID/);assert.throws(()=>databaseID('https://console.firebase.google.com/project/wrong-project/firestore/databases/my-study-db/data'),/reaura-cloud-dhyan/);
 assert.notEqual(cacheScope('my-study-db','phone'),cacheScope('(default)','phone'));assert.equal(spaceStorageKey('(default)','phone'),'regain.space.phone');
});
test('missing database error identifies selection instead of incorrectly demanding another database',()=>{
 const message=connectionError({code:'not-found',message:'The database (default) does not exist'},'(default)');assert.match(message,/exact Database ID/);assert.match(message,/local data is safe/);
});
test('a generated QR round-trips project, named database and multi-device code',async()=>{
 const session={code:'Q'+'ABCDEF0123456789'.repeat(2)},payload=encodePair(session,'study-data');
 const png=PNG.sync.read(await QRCode.toBuffer(payload,{width:420,margin:4,errorCorrectionLevel:'M'}));const decoded=jsQR(new Uint8ClampedArray(png.data),png.width,png.height);assert.equal(decoded.data,payload);assert.deepEqual(pairPayload(decoded.data),{code:session.code,database:'study-data'});
 assert.throws(()=>pairPayload(payload.replace('reaura-cloud-dhyan','other-project')),/different/);assert.throws(()=>pairPayload('https://phishing.example'),/Regain QR/);
});
