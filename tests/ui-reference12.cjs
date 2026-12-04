const fs=require('fs'),path=require('path'),http=require('http'),assert=require('assert/strict');
const {chromium}=require(process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES+'/playwright');
const {setup}=require('./ui-fixture.cjs');
(async()=>{
 const root=path.resolve(__dirname,'..'),out=path.join(root,'build/ui-reference12');fs.mkdirSync(out,{recursive:true});
 const {DEFAULT_SETTINGS,emptyState}=await import('../extension/core.js');
 const fixture={settings:{...DEFAULT_SETTINGS,ecosystemTheme:'dark',goalMinutes:360,focusMinutes:25},state:emptyState(),records:{}};
 const server=http.createServer((req,res)=>{try{const f=path.resolve(root,'extension','.'+new URL(req.url,'http://local').pathname);if(!f.startsWith(path.join(root,'extension')+path.sep))throw Error();res.setHeader('content-type',({'.html':'text/html','.js':'text/javascript','.css':'text/css','.webp':'image/webp','.png':'image/png','.ttf':'font/ttf','.svg':'image/svg+xml'})[path.extname(f)]||'application/octet-stream');res.end(fs.readFileSync(f));}catch{res.writeHead(404);res.end();}});
 await new Promise(r=>server.listen(0,'127.0.0.1',r));const url='http://127.0.0.1:'+server.address().port;
 const browser=await chromium.launch({executablePath:path.resolve(root,'../../tools/chrome131/chrome-headless-shell-linux64/chrome-headless-shell'),headless:true,args:['--no-sandbox','--disable-dev-shm-usage','--use-angle=swiftshader','--enable-unsafe-swiftshader']});let checks=0;
 try{
  const page=await browser.newPage({viewport:{width:420,height:950}}),errors=[];page.on('pageerror',e=>errors.push(e.message));await setup(page,fixture);await page.goto(url+'/home.html');await page.waitForSelector('.goal-orbit');await page.waitForFunction(()=>document.documentElement.dataset.glassRenderer==='gpu');
  assert.equal(await page.locator('#mobile-nav a').count(),5);assert.equal(await page.locator('#time').innerText(),'25:00');checks++;
  assert((await page.locator('.home-clock').boundingBox()).y<(await page.locator('.restored-stats').boundingBox()).y);checks++;
  for(const width of [320,360,420]){
   await page.setViewportSize({width,height:950});await page.waitForTimeout(150);
   assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1),'Horizontal overflow at '+width);
   const clipped=await page.locator('.goal-caption').evaluate(el=>{const box=el.getBoundingClientRect(),card=el.closest('.v4-hero').getBoundingClientRect();return box.left<card.left||box.right>card.right||box.bottom>card.bottom;});assert.equal(clipped,false);checks++;
  }
  await page.setViewportSize({width:420,height:950});await page.screenshot({path:path.join(out,'today-mobile-gpu.png')});
  await page.fill('#focus-label','Rotational motion');await page.click('#mobile-nav [href="#planner"]');await page.waitForSelector('[data-tuition=new]');await page.click('#mobile-nav [href="#today"]');await page.waitForSelector('#focus-label');assert.equal(await page.inputValue('#focus-label'),'Rotational motion');checks++;
  await page.click('#primary-timer');await page.waitForSelector('[data-action=end]');assert.equal(await page.evaluate(()=>__calls.find(x=>x.type==='START').subject),'Rotational motion');checks++;
  await page.evaluate(()=>{const t=__fixtureData.state.timer;t.strict=true;t.endsAt=Date.now()+90000;__emit({state:{newValue:__fixtureData.state}});});await page.waitForFunction(()=>document.querySelector('#primary-timer').disabled);assert(await page.locator('[data-action=end]').isDisabled());checks++;
  await page.evaluate(()=>{const t=__fixtureData.state.timer;t.paused=true;t.remainingMs=90000;__emit({state:{newValue:__fixtureData.state}});});await page.waitForFunction(()=>document.querySelector('#primary-timer').textContent==='Continue');assert(await page.locator('#primary-timer').isEnabled());assert(await page.locator('[data-action=end]').isEnabled());checks++;
  await page.evaluate(()=>{const t=__fixtureData.state.timer;t.paused=false;t.endsAt=Date.now()-1;__emit({state:{newValue:__fixtureData.state}});});await page.waitForTimeout(1100);assert(await page.locator('#primary-timer').isEnabled());checks++;
  await page.click('[data-action=end]');await page.click('#mobile-nav [href="#settings"]');await page.waitForSelector('#preferences');await page.fill('[name=goalMinutesH]','4');
  // Keep the input focused: an incoming edit cannot force a form re-render.
  await page.evaluate(()=>{__fixtureData.settings.goalMinutes=390;__fixtureData.settings.focusMinutes=45;__emit({settings:{newValue:__fixtureData.settings}});});await page.click('#preferences .btn');assert.equal(await page.evaluate(()=>__fixtureData.settings.goalMinutes),270);assert.equal(await page.evaluate(()=>__fixtureData.settings.focusMinutes),45);checks++;
  await page.click('#mobile-nav [href="#today"]');await page.waitForSelector('.goal-orbit');await page.click('[data-v4-action=goal]');assert(await page.locator('#dialog').isVisible());await page.keyboard.press('Escape');checks++;
  await page.emulateMedia({reducedMotion:'reduce'});await page.waitForFunction(()=>document.documentElement.dataset.glassRenderer==='css');assert.equal(await page.locator('.regain-face').evaluate(el=>getComputedStyle(el).animationName),'none');checks++;
  await page.setViewportSize({width:1440,height:1000});await page.screenshot({path:path.join(out,'today-desktop.png'),fullPage:true});
  assert.deepEqual(errors,[]);checks++;console.log(checks+' reference UI regression checks passed');
 }finally{await browser.close();server.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
