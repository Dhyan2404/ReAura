const fs=require('fs'),path=require('path'),http=require('http'),assert=require('assert/strict');
const {chromium}=require(process.env.CODEX_PRIMARY_RUNTIME_NODE_MODULES+'/playwright');
const {setup}=require('./ui-fixture.cjs');
(async()=>{
 const root=path.resolve(__dirname,'..'),out=path.join(root,'build/ui17-browser');fs.mkdirSync(out,{recursive:true});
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
    if(view==='today'&&(width===420||width===1440))await page.screenshot({path:path.join(out,'today-'+theme+'-'+width+'-17.png'),fullPage:width===420});
   }
  }
 }
 await page.setViewportSize({width:420,height:900});await page.evaluate(()=>{__fixtureData.settings.ecosystemTheme='light';__emit({settings:{newValue:__fixtureData.settings}});location.hash='today';});await page.waitForSelector('.goal-orbit');await page.click('[data-v4-action=goal]');await page.screenshot({path:path.join(out,'dialog-light-17.png')});assert(await page.locator('#dialog').isVisible());checks++;
 await page.keyboard.press('Escape');await page.goto(url+'/popup.html');await page.waitForSelector('#start');await page.screenshot({path:path.join(out,'popup-17.png')});assert(await page.locator('#start').isVisible());checks++;
 assert.deepEqual(errors,[]);console.log(checks+' cross-theme layout checks passed');
 }finally{await browser.close();server.close();}
})().catch(e=>{console.error(e);process.exitCode=1;});
