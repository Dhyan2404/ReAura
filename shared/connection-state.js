/** Pure connection labels shared by pairing cards and logout guards. */
export function connectionState(s={}) {
  if(s.signedOut)return {title:'Signed out on this device',detail:'Sign in with Google or connect with a QR from your primary phone.',tone:'quiet'};
  if(s.enabled===false)return {title:'Sync paused',detail:'Changes stay on this device until you resume.',tone:'quiet'};
  if(s.error)return {title:'Connection needs attention',detail:s.error,tone:'warn'};
  if(s.googleUser){
    if(s.queued>0)return {title:`Syncing as ${s.googleUser.displayName||s.googleUser.email}`,detail:`${s.queued} ${s.queued===1?'change':'changes'} waiting to sync.`,tone:'pending'};
    if(!s.ready)return {title:`Connecting ${s.googleUser.email||'Google account'}`,detail:'Your saved history is available on this device.',tone:'pending'};
    return {title:`Synced · ${s.googleUser.email||s.googleUser.displayName}`,detail:'Signed in with Google. All devices on this Google account sync automatically.',tone:'good'};
  }
  if(!s.paired)return {title:'Ready to pair',detail:'Sign in with Google to sync automatically, or show a QR for your primary phone.',tone:'quiet'};
  if(s.queued>0)return {title:'Saving your changes',detail:`${s.queued} ${s.queued===1?'change':'changes'} waiting to sync.`,tone:'pending'};
  if(!s.ready)return {title:'Reconnecting',detail:'Your saved history is available on this device.',tone:'pending'};
  return {title:'Your devices are in sync',detail:'Goals, timers and edits share the same space.',tone:'good'};
}
export function signOutProblem({timer,queued=0,flushing=false}={}) {
  if(timer)return 'Finish the current timer before signing out. This keeps your focused time intact.';
  if(flushing||queued>0)return 'Some changes are still syncing. Wait for them to finish, then try again.';
  return '';
}
