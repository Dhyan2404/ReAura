import {readFile,writeFile} from 'node:fs/promises';
const css=await readFile(new URL('shared/device-link.css',import.meta.url),'utf8');
for(const name of ['shared/style.css','extension/regain-theme.css']){const file=new URL(name,import.meta.url);const before=(await readFile(file,'utf8')).split('/* Device linking component */')[0];await writeFile(file,before.trimEnd()+'\n\n/* Device linking component */\n'+css);}
