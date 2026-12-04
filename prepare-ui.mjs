import {copyFile,cp} from 'node:fs/promises';await copyFile('shared/style.css','extension/home-base.css');await copyFile('shared/liquid.css','extension/home-glass.css');await copyFile('shared/upgrade.css','extension/upgrade.css');await cp('shared/media','extension/media',{recursive:true});

await copyFile('shared/silk.css','extension/silk.css');

await copyFile('shared/device-link.css','extension/device-link.css');

await copyFile('shared/glass-9.css','extension/glass-9.css');

await copyFile('shared/liquid-10.css','extension/liquid-10.css');

await copyFile('shared/reference-12.css','extension/reference-12.css');
