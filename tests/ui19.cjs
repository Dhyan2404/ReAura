const fs=require('fs'),path=require('path'),http=require('http'),assert=require('assert/strict');
const {chromium}=require(process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES+'/playwright');
const {setup}=require('./ui-fixture.cjs');
(async()=>{
 const root=path.resolve(__dirname,'..'),out=path.join(root,'build/ui19-browser');fs.mkdirSync(out,{recursive:true});
 const {DEFAULT_SETTINGS,emptyState}=await import('../extension/core.js');
 const fixture={settings:{...DEFAULT_SETTINGS,ecosystemTheme:'dark',goalMinutes:360,focusMinutes:25},state:emptyState(),records:{}};
 const server=http.createServer((req,res)=>{try{const f=path.resolve(root,'extension','.'+new URL(req.url,'http://local').pathname);if(!f.startsWith(path.join(root,'extension')+path.sep))throw Error();res.setHeader('content-type',({'.html':'text/html','.js':'text/javascript','.css':'text/css','.webp':'image/webp','.png':'image/png','.ttf':'font/ttf','.svg':'image/svg+xml'})[path.extname(f)]||'application/octet-stream');res.end(fs.readFileSync(f));}catch{res.writeHead(404);res.end();}});
 await new Promise(r=>server.listen(0,'127.0.0.1',r));const url='http://127.0.0.1:'+server.address().port;
 const browser=await chromium.launch({executablePath:process.env.CHROME_TEST_BINARY||path.resolve(root,'../../tools/chrome131/chrome-headless-shell-linux64/chrome-headless-shell'),headless:true,args:['--no-sandbox','--disable-dev-shm-usage','--use-angle=swiftshader','--enable-unsafe-swiftshader']});let checks=0;
 try{
 const page=await browser.newPage({viewport:{width:420,height:950}});const errors=[];page.on('pageerror',e=>errors.push(e.message));await setup(page,fixture);await page.goto(url+'/home.html');await page.waitForSelector('.goal-orbit');
 for(const theme of ['light','dark']){
  await page.evaluate(t=>{__fixtureData.settings.ecosystemTheme=t;__emit({settings:{newValue:__fixtureData.settings}});},theme);
  for(const width of [320,420,1440]){
   await page.setViewportSize({width,height:1000});
   for(const view of ['today','blocking','planner','activity','settings']){
    await page.evaluate(v=>location.hash=v,view);await page.waitForTimeout(300);
    assert(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1),theme+' '+width+' '+view+' overflow');checks++;if(view==='settings'){assert(await page.locator('#preferences .duration-fields input').evaluateAll(inputs=>inputs.every(input=>{const css=getComputedStyle(input);return input.clientWidth-parseFloat(css.paddingLeft)-parseFloat(css.paddingRight)>=40;})),theme+' '+width+' duration values squeezed');checks++;}if(width===1440||width===320&&view==='settings')await page.screenshot({path:path.join(out,view+'-'+theme+'-'+width+'-qa.png')});
    if(view==='today'&&width<=420){const ring=await page.locator('.goal-orbit').boundingBox(),caption=await page.locator('.goal-caption').boundingBox();assert(ring.y+ring.height+3<=caption.y,theme+' '+width+' goal caption overlaps the ring');checks++;}
    if(view==='today'&&(width===420||width===1440))await page.screenshot({path:path.join(out,'today-'+theme+'-'+width+'-19.png'),fullPage:width===420});
   }
  }
 }
 await page.evaluate(()=>{location.hash='today';});await page.waitForSelector('.goal-orbit');
 assert.equal(await page.locator('.topline').evaluate(el=>getComputedStyle(el).position),'sticky');checks++;
 await page.evaluate(()=>window.scrollTo({top:480,behavior:'instant'}));
 await page.waitForFunction(()=>scrollY>40);
 const header=await page.locator('.topline').boundingBox();assert(header.y>=0&&header.y<30,'Desktop header remains visible during scroll');checks++;
 await page.setViewportSize({width:420,height:900});await page.evaluate(()=>{__fixtureData.settings.ecosystemTheme='light';__emit({settings:{newValue:__fixtureData.settings}});location.hash='today';});await page.waitForSelector('.goal-orbit');await page.click('[data-v4-action=goal]');await page.screenshot({path:path.join(out,'dialog-light-19.png')});assert(await page.locator('#dialog').isVisible());checks++;
 await page.keyboard.press('Escape');await page.goto(url+'/home.html#settings');
 const blur=page.getByRole('slider',{name:/Glass blur/});await blur.waitFor();
 assert.equal(await blur.inputValue(),'55');
 await blur.fill('100');await page.waitForFunction(()=>localStorage.getItem('fixtureGlassBlur')==='100');
 assert.equal(await page.locator('.glass-blur-setting').evaluate(el=>getComputedStyle(el.closest('.card')).backdropFilter),'blur(30px) saturate(1.17)');
 await page.reload();await page.waitForFunction(()=>document.querySelector('#glass-blur')?.value==='100');
 await blur.fill('0');await page.waitForFunction(()=>localStorage.getItem('fixtureGlassBlur')==='0');
 checks+=4;
 await page.goto(url+'/popup.html');await page.waitForFunction(()=>document.documentElement.style.getPropertyValue('--dh-glass-blur')==='0px');
 assert.equal(await page.locator('.popup-surface .goal').evaluate(el=>getComputedStyle(el).backdropFilter),'blur(0px) saturate(1.17)');checks++;
await page.waitForSelector('#start');await page.screenshot({path:path.join(out,'popup-19.png')});assert(await page.locator('#start').isVisible());checks++;
 assert.deepEqual(errors,[]);console.log(checks+' cross-theme layout checks passed');
 }finally{await browser.close();server.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
