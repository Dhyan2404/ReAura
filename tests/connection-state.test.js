import test from 'node:test';
import assert from 'node:assert/strict';
import {connectionState,signOutProblem} from '../shared/connection-state.js';
import {syncLabel} from '../shared/ui-status.js';
test('a signed-out companion never presents its stale ready state as connected',()=>{assert.equal(connectionState({signedOut:true,ready:true,paired:true}).title,'Signed out on this device');assert.equal(syncLabel({signedOut:true,ready:true}),'Signed out');});
test('pause is distinct from network failure and successful pairing',()=>{assert.equal(connectionState({enabled:false,error:'old error',ready:true}).title,'Sync paused');assert.equal(syncLabel({enabled:false,ready:true}),'Sync paused');assert.equal(connectionState({ready:true,paired:false}).title,'Ready to pair');});
test('queued edits remain visible even when a listener is connected',()=>{assert.equal(connectionState({ready:true,paired:true,queued:1}).detail,'1 change waiting to sync.');assert.equal(connectionState({ready:true,paired:true,queued:2}).detail,'2 changes waiting to sync.');});
test('logout refuses running or paused sessions and pending writes',()=>{assert.match(signOutProblem({timer:{running:true}}),/Finish/);assert.match(signOutProblem({timer:{running:false}}),/Finish/);assert.match(signOutProblem({queued:1}),/syncing/);assert.match(signOutProblem({flushing:true}),/syncing/);assert.equal(signOutProblem({queued:0}),'');});
