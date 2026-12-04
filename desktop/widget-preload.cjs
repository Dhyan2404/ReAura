const {contextBridge,ipcRenderer}=require('electron');
contextBridge.exposeInMainWorld('goalWidget',{state:()=>ipcRenderer.invoke('widget-state'),action:action=>ipcRenderer.send('widget-action',action),onState:fn=>ipcRenderer.on('widget-state',(_,value)=>fn(value))});
