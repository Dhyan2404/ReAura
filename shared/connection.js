// Public connection settings, never credentials. Named databases are explicit.
export const DEFAULT_DATABASE='dhyan';
export function databaseID(input,project='reaura-cloud-dhyan'){
 let value=String(input||'').trim();
 if(value.startsWith('https://')){
  const u=new URL(value);if(!['console.firebase.google.com','console.cloud.google.com'].includes(u.hostname))throw new Error('Paste a Firebase console URL or your Firestore database ID.');
  const path=decodeURIComponent(u.pathname),p=path.match(/\/project\/([^/]+)/)?.[1]||u.searchParams.get('project');
  if(p&&p!==project)throw new Error('Choose the Firestore database inside '+project+'.');
  value=path.match(/\/firestore\/(?:databases\/)?([^/]+)\/(?:data|rules|indexes|usage)/)?.[1]||u.searchParams.get('database')||'';
  if(value==='-default-')value='(default)';
  if(!value)throw new Error('Open the database Data tab and copy its complete URL, or enter its Database ID.');
 }
 if(value===DEFAULT_DATABASE||value==='(default)'||value==='dhyan')return value;
 if(!/^[a-z][a-z0-9-]{2,61}[a-z0-9]$/.test(value))throw new Error('Enter the Database ID, not a collection name. Use (default) only if that exact database exists.');
 return value;
}
export const spaceStorageKey=(database,uid)=>database==='(default)'?'regain.space.'+uid:'regain.space.'+database+'.'+uid;
export const cacheScope=(database,space)=>database==='(default)'?'space_'+space:'database_'+database+'_space_'+space;
export function connectionError(e,database=DEFAULT_DATABASE){
 const code=e?.code||'',message=String(e?.message||'');
 if(code.includes('not-found')&&/database/i.test(message)||/database.+does not exist/i.test(message))return `Firebase could not find Firestore database “${database}” in reaura-cloud-dhyan. In Database connection below, enter the exact Database ID or paste its Firebase Data-tab URL. Your local data is safe.`;
 if(code.includes('permission-denied'))return `Database “${database}” denied access. Publish the supplied rules to this exact database, then reconnect.`;
 if(code.includes('operation-not-allowed')||code.includes('configuration-not-found')||code.includes('admin-restricted-operation'))return 'Enable Anonymous and Google sign-in in reaura-cloud-dhyan → Authentication.';
 if(code.includes('unavailable')||code.includes('network-request-failed'))return 'Firebase is unreachable. Changes are saved on this device; reconnect when online.';
 return message.replace(/AIza[\w-]+/g,'[API key]').slice(0,400)||'Could not connect. Check the selected database and its rules.';
}
export function pairPayload(input,project='reaura-cloud-dhyan'){
 let raw=String(input||'').trim(),database=null;
 if(raw.length>1800)throw new Error('That is not a Regain pairing QR.');
 if(raw.startsWith('{')){let p;try{p=JSON.parse(raw);}catch{throw new Error('That QR is not a valid Regain link.');}if(p.app!=='regain-dhyan'||p.v!==2||p.project!==project)throw new Error('That QR belongs to a different app or Firebase project.');database=databaseID(p.database,project);raw=String(p.code||'');}
 const code=raw.replace(/[\s-]/g,'').toUpperCase();if(!/^(?:Q|R)?[A-F0-9]{32}$/.test(code))throw new Error('Scan a Regain QR or paste the complete pairing code.');
 return {code,database};
}
export function encodePair(session,database,project='reaura-cloud-dhyan'){return JSON.stringify({app:'regain-dhyan',v:2,project,database:databaseID(database,project),code:pairPayload(session.code).code,kind:'primary-enroll',compat:!!session.compat});}
