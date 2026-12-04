export function focusSounds(){
 let context,node,gain,playing=false,scene='rain',volume=.25;
 const stop=()=>{try{node?.stop();}catch{}node=null;playing=false;};
 async function play(next=scene,loudness=volume){stop();scene=next;volume=loudness;if(next==='off')return;context??=new (window.AudioContext||window.webkitAudioContext)();await context.resume();const size=context.sampleRate*8,buffer=context.createBuffer(2,size,context.sampleRate);for(let c=0;c<2;c++){const data=buffer.getChannelData(c);let last=0;for(let i=0;i<size;i++){const white=Math.random()*2-1;last=(last+.02*white)/1.02;data[i]=next==='rain'?white*.2+last*2:last*4;}}node=context.createBufferSource();node.buffer=buffer;node.loop=true;gain=context.createGain();gain.gain.value=volume;const filter=context.createBiquadFilter();filter.type='lowpass';filter.frequency.value=next==='rain'?6000:900;node.connect(filter).connect(gain).connect(context.destination);node.start();playing=true;}
 function setVolume(value){volume=Math.max(0,Math.min(1,Number(value)));if(gain)gain.gain.setTargetAtTime(volume,context.currentTime,.1);}
 function chime(kind='complete'){const audio=new Audio('media/'+(kind==='start'?'start.wav':'complete.mp3'));audio.volume=Math.min(.7,volume+.2);audio.play().catch(()=>{});}
 return {play,stop,setVolume,chime,get playing(){return playing;}};
}
