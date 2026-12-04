import {exceptionHosts} from './focus-core.js';
export function sharedFeedsOn(settings,state){return settings.shortProtection==='always'||settings.shortProtection==='focus'&&state.timer?.phase==='focus'&&!state.timer.paused;}
export function sharedFeedReason(url,settings,state){
 if(!sharedFeedsOn(settings,state))return '';let u;try{u=new URL(url);}catch{return '';}
 const exempt=exceptionHosts(state);if(exempt.some(d=>u.hostname===d||u.hostname.endsWith('.'+d)))return '';
 if(/(^|\.)youtube\.com$/.test(u.hostname)&&settings.youtube&&/^\/shorts(?:\/|$)/.test(u.pathname))return 'Your shared Shorts boundary is active.';
 if(/(^|\.)instagram\.com$/.test(u.hostname)&&settings.instagram&&/^\/reels?(?:\/|$)/.test(u.pathname))return 'Your shared Reels boundary is active.';
 if(/(^|\.)instagram\.com$/.test(u.hostname)&&settings.sharedInstagramFeed&&u.pathname==='/')return 'Your Instagram feed boundary is active.';
 if(/(^|\.)youtube\.com$/.test(u.hostname)&&settings.hideYTHome&&u.pathname==='/')return 'Your YouTube home-feed boundary is active.';
 return '';
}
export function sharedFeedRules(settings,state){
 if(!sharedFeedsOn(settings,state))return [];
 const rules=[];
 if(settings.youtube)rules.push(['^https?://([a-z0-9-]+\\.)?youtube\\.com/shorts(/|\\?|$)','/blocked.html?source=shorts&from=youtube.com&reason='+encodeURIComponent('Your shared Shorts boundary is active.')]);
 if(settings.instagram)rules.push(['^https?://([a-z0-9-]+\\.)?instagram\\.com/reels?(/|\\?|$)','/blocked.html?source=reels&from=instagram.com&reason='+encodeURIComponent('Your shared Reels boundary is active.')]);
 if(settings.sharedInstagramFeed)rules.push(['^https?://([a-z0-9-]+\\.)?instagram\\.com/?(\\?.*)?$','/blocked.html?source=instagram&from=instagram.com&reason='+encodeURIComponent('Your Instagram feed boundary is active.')]);
 if(settings.hideYTHome)rules.push(['^https?://([a-z0-9-]+\\.)?youtube\\.com/?(\\?.*)?$','/blocked.html?source=youtube&from=youtube.com&reason='+encodeURIComponent('Your YouTube home-feed boundary is active.')]);
 return rules.map(([regexFilter,extensionPath],i)=>({id:9000000+i,priority:220,action:{type:'redirect',redirect:{extensionPath}},condition:{regexFilter,resourceTypes:['main_frame']}}));
}
