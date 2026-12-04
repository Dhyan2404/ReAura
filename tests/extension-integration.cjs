const {chromium}=require(process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES+'/playwright');
const fs=require('node:fs/promises'),path=require('node:path'),http=require('node:http');
(async()=>{
 const root=path.resolve(__dirname,'..'),checks=[],errors=[];
 const server=http.createServer(async(req,res)=>{try{const name=req.url==='/'?'index.html':req.url.split('?')[0].slice(1);if(!['index.html','style.css','app.bundle.js'].includes(name)){res.writeHead(404);return res.end();}let body=await fs.readFile(name==='app.bundle.js'?path.join(root,'build/sync-test/app.bundle.js'):path.join(root,'shared',name));if(name==='index.html')body=body.toString().replace("connect-src 'self'","connect-src 'self' http://127.0.0.1:*");res.setHeader('content-type',name.endsWith('.html')?'text/html':name.endsWith('.css')?'text/css':'application/javascript');res.end(body);}catch{res.writeHead(500);res.end();}});
 await new Promise(r=>server.listen(8771,'127.0.0.1',r));
 const extension=path.join(root,'build/extension-test'),profile=await fs.mkdtemp(path.join(root,'build/chrome-profile-'));
 const context=await chromium.launchPersistentContext(profile,{executablePath:process.env.REGAIN_FULL_CHROME,headless:true,args:['--no-sandbox','--disable-extensions-except='+extension,'--load-extension='+extension,'--host-resolver-rules=MAP *.cloudfunctions.net ~NOTFOUND'],viewport:{width:1280,height:1000}});
 try{
  let worker=context.serviceWorkers()[0]||await context.waitForEvent('serviceworker',{timeout:20000});const id=worker.url().split('/')[2];
  const page=await context.newPage();page.on('pageerror',e=>errors.push(e.message));await page.goto(`chrome-extension://${id}/dashboard.html#settings`);
  await page.waitForFunction(()=>document.querySelector('#suite-state')?.textContent==='Synced',null,{timeout:30000});checks.push('Real MV3 extension installs; offscreen Firebase connects');
  const phone=await context.newPage();phone.on('pageerror',e=>errors.push(e.message));await phone.setViewportSize({width:393,height:852});await phone.goto('http://127.0.0.1:8771');await phone.waitForFunction(()=>document.querySelector('#sync-chip span')?.textContent==='Synced',null,{timeout:25000});
  await phone.locator('#bottom-nav a[href="#plan"]').click();await phone.locator('#task-title').fill('Shared physics revision');await phone.locator('#quick-task button').click();
  await phone.locator('#bottom-nav a[href="#settings"]').click();await phone.locator('[data-link-create]').click();await phone.waitForFunction(()=>document.querySelector('[data-link-output]')?.value.startsWith('Q'));const code=await phone.locator('[data-link-output]').inputValue();
  await page.locator('[data-link-input]').fill(code);await page.locator('[data-link-join] button').click();await page.waitForFunction(()=>document.querySelector('[data-link-note]')?.textContent.includes('Connected. All linked devices'),null,{timeout:25000});
  await page.locator('nav a[href="#dashboard"]').click();await page.locator('#task-list').getByText('Shared physics revision',{exact:false}).waitFor({timeout:20000});checks.push('Phone task reaches paired extension');
  await page.locator('#task-input').fill('Browser maths task');await page.locator('#task-form button').click();await phone.locator('#bottom-nav a[href="#plan"]').click();await phone.locator('#main .task-title').filter({hasText:'Browser maths task'}).waitFor({timeout:20000});checks.push('Extension task reaches phone');
  await page.locator('#minutes').fill('25');await page.locator('#strict').check();await page.locator('#start').click();await phone.locator('#bottom-nav a[href="#focus"]').click();await phone.locator('#timer-caption').filter({hasText:'IN PROGRESS'}).waitFor({timeout:20000});if(!await phone.locator('[data-action=pause]').isDisabled())throw new Error('Strict timer unlocked on phone');checks.push('Strict deadline syncs and phone controls remain locked');
  const response=await page.evaluate(()=>chrome.runtime.sendMessage({type:'PAUSE'}));if(!response.error?.includes('strict'))throw new Error('Extension strict pause not rejected');
  await page.close();
  const remote=await context.newPage();await remote.goto(`chrome-extension://${id}/popup.html`);await remote.locator('#time').waitFor();const offscreen=await worker.evaluate(()=>chrome.runtime.getContexts({contextTypes:['OFFSCREEN_DOCUMENT']}));if(offscreen.length!==1)throw new Error('Realtime connection not retained');checks.push('Popup and sync remain available after dashboard closes');
  await remote.close();const dashboard=await context.newPage();dashboard.on('pageerror',e=>errors.push(e.message));await dashboard.goto(`chrome-extension://${id}/dashboard.html#activity`);await dashboard.locator('#suite-activity').waitFor();await dashboard.screenshot({path:path.join(root,'build/extension-v7.png'),fullPage:true});
  await phone.screenshot({path:path.join(root,'build/phone-v2.png'),fullPage:true});
  const credential=await worker.evaluate(async()=>({local:!!(await chrome.storage.local.get('geminiCredential')).geminiCredential,session:!!(await chrome.storage.session.get('geminiCredential')).geminiCredential}));if(credential.local||credential.session)throw new Error('Client Gemini credential remains');checks.push('No Gemini key stored in extension storage');
  if(errors.length)throw new Error(errors.join('\n'));console.log(JSON.stringify({status:'passed',checks,pageErrors:errors},null,2));
 }finally{await context.close();server.close();}
})().catch(e=>{console.error(e);process.exit(1);});
