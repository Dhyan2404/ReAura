const {chromium}=require(process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES?process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES+'/playwright':'playwright');
const fs=require('node:fs/promises');const path=require('node:path');const http=require('node:http');
(async()=>{
 const root=path.resolve(__dirname,'..');const checks=[],errors=[];
 const server=http.createServer(async(req,res)=>{try{const name=req.url==='/'?'index.html':req.url.split('?')[0].slice(1);if(!(['index.html','style.css','liquid.css','upgrade.css','app.bundle.js'].includes(name)||/^media\/[a-zA-Z0-9_.-]+$/.test(name))){res.writeHead(404);return res.end();}let body=await fs.readFile(name==='app.bundle.js'?path.join(root,'build/sync-test/app.bundle.js'):path.join(root,'shared',name));if(name==='index.html')body=body.toString().replace("connect-src 'self'","connect-src 'self' http://127.0.0.1:*");res.setHeader('content-type',name.endsWith('.html')?'text/html':name.endsWith('.css')?'text/css':'application/javascript');res.end(body);}catch(e){res.writeHead(500);res.end();}});
 await new Promise(resolve=>server.listen(8770,'127.0.0.1',resolve));
 const browser=await chromium.launch({executablePath:process.env.REGAIN_TEST_CHROME||undefined,headless:true,args:['--no-sandbox']});
 try{
  const c1=await browser.newContext({viewport:{width:393,height:852}}),c2=await browser.newContext({viewport:{width:1280,height:900}});
  const phone=await c1.newPage(),pc=await c2.newPage();for(const p of [phone,pc])p.on('pageerror',e=>errors.push(e.message));
  await Promise.all([phone.goto('http://127.0.0.1:8770'),pc.goto('http://127.0.0.1:8770')]);
  for(const p of [phone,pc])await p.waitForFunction(()=>document.querySelector('#sync-chip span')?.textContent==='Synced',null,{timeout:25000});checks.push('Both fresh installs connect silently through anonymous auth');
  await phone.locator('#bottom-nav a[href="#plan"]').click();await phone.locator('#task-title').fill('Physics from phone');await phone.locator('#quick-task button').click();await phone.locator('#main .task-title').filter({hasText:'Physics from phone'}).waitFor();
  await pc.locator('#side-nav a[href="#plan"]').click();await pc.locator('#task-title').waitFor();if(await pc.locator('#main .task-title').filter({hasText:'Physics from phone'}).count())throw new Error('Unpaired phone data visible');checks.push('Devices start isolated');
  await phone.locator('#bottom-nav a[href="#settings"]').click();await phone.locator('[data-link-create]').click();await phone.waitForFunction(()=>document.querySelector('[data-link-output]')?.value.startsWith('Q'));const code=await phone.locator('[data-link-output]').inputValue();
  await pc.locator('#side-nav a[href="#settings"]').click();await pc.locator('[data-link-input]').fill(code);await pc.locator('[data-link-join] button').click();await pc.locator('[data-link-note]').filter({hasText:'Connected. All linked devices'}).waitFor();
  if(await pc.locator('input[type=password],input[type=email]').count())throw new Error('Login fields remain');checks.push('Pairing succeeds through UI without login fields');
  await pc.locator('#side-nav a[href="#plan"]').click();await pc.locator('#main .task-title').filter({hasText:'Physics from phone'}).waitFor();checks.push('Phone task appears on paired PC');
  await phone.locator('#bottom-nav a[href="#plan"]').click();
  await c2.setOffline(true);await pc.locator('#task-title').fill('Offline PC revision');await pc.locator('#quick-task button').click();await c2.setOffline(false);await phone.locator('#main .task-title').filter({hasText:'Offline PC revision'}).waitFor({timeout:25000});checks.push('Offline PC change reaches phone after reconnection');
  await pc.reload();await pc.locator('#main .task-title').filter({hasText:'Physics from phone'}).waitFor();await pc.waitForFunction(()=>document.querySelector('#sync-chip span')?.textContent==='Synced',null,{timeout:25000});checks.push('Device identity and pairing survive restart');
  await phone.locator('#bottom-nav a[href="#settings"]').click();await phone.locator('#main').getByText('2 devices share this space.',{exact:false}).waitFor();checks.push('Both devices see shared membership');
  if(errors.length)throw new Error(errors.join('\n'));console.log(JSON.stringify({status:'passed',checks,pageErrors:errors},null,2));
 }finally{await browser.close();server.close();}
})().catch(e=>{console.error(e);process.exit(1);});
