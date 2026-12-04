import test from 'node:test';
import assert from 'node:assert/strict';
import { GEMINI_MODELS, modelSelectHTML } from '../shared/ai-models.js';
import {
  isGoogleUser,
  googleProfile,
  shouldShowStartupLogin,
  countMeaningfulRecords,
  reconcileAccountRecords
} from '../shared/google-auth.js';
import { connectionState } from '../shared/connection-state.js';
import { syncLabel } from '../shared/ui-status.js';

test('4hydrogen is available in Gemini API model options', () => {
  assert.ok(GEMINI_MODELS.some(m => m.id === '4hydrogen'));
  const html = modelSelectHTML('aiModel', '4hydrogen');
  assert.match(html, /value="4hydrogen"\s+selected/);
});

test('isGoogleUser and startup login prompt work as expected', () => {
  const anon = { uid: 'a1', isAnonymous: true, providerData: [] };
  const google = {
    uid: 'g1',
    isAnonymous: false,
    email: 'dhyan@example.com',
    displayName: 'Dhyan',
    providerData: [{ providerId: 'google.com' }]
  };
  assert.equal(isGoogleUser(anon), false);
  assert.equal(isGoogleUser(google), true);
  assert.equal(googleProfile(google).email, 'dhyan@example.com');
  assert.equal(shouldShowStartupLogin({ onboardingSeen: false, user: anon }), true);
  assert.equal(shouldShowStartupLogin({ onboardingSeen: true, user: anon }), false);
  assert.equal(shouldShowStartupLogin({ onboardingSeen: false, user: google }), false);
  assert.equal(shouldShowStartupLogin({ onboardingSeen: true, user: google, force: true }), true);
});

test('reconcileAccountRecords respects merge, cloud, and local modes', () => {
  const local = {
    task_1: { id: 'task_1', type: 'task', title: 'Local task', done: false, date: '2026-12-03', updatedAt: 200, rev: 'dev-200' },
    task_2: { id: 'task_2', type: 'task', title: 'Older local', done: false, date: '2026-12-03', updatedAt: 100, rev: 'dev-100' }
  };
  const cloud = {
    task_2: { id: 'task_2', type: 'task', title: 'Newer cloud', done: true, date: '2026-12-03', updatedAt: 500, rev: 'phone-500' },
    task_3: { id: 'task_3', type: 'task', title: 'Cloud only', done: false, date: '2026-12-03', updatedAt: 300, rev: 'phone-300' }
  };

  assert.equal(countMeaningfulRecords(local), 2);
  assert.equal(countMeaningfulRecords(cloud), 2);

  const merged = reconcileAccountRecords(local, cloud, 'merge', 'pc');
  assert.equal(merged.records.task_1.title, 'Local task');
  assert.equal(merged.records.task_2.title, 'Newer cloud');
  assert.equal(merged.records.task_3.title, 'Cloud only');
  assert.ok(merged.outbox.task_1);
  assert.equal(merged.outbox.task_2, undefined);

  const cloudOnly = reconcileAccountRecords(local, cloud, 'cloud', 'pc');
  assert.equal(cloudOnly.records.task_1, undefined);
  assert.equal(cloudOnly.records.task_2.title, 'Newer cloud');
  assert.deepEqual(cloudOnly.outbox, {});

  const localOnly = reconcileAccountRecords(local, cloud, 'local', 'pc');
  assert.equal(localOnly.records.task_3, undefined);
  assert.equal(localOnly.records.task_1.title, 'Local task');
  assert.ok(localOnly.outbox.task_1 && localOnly.outbox.task_2);
});

test('connectionState and syncLabel show Google sync when signed in', () => {
  const status = {
    ready: true,
    enabled: true,
    paired: true,
    queued: 0,
    googleUser: { email: 'dhyan@example.com', displayName: 'Dhyan' }
  };
  assert.equal(syncLabel(status), 'Google Sync');
  const ui = connectionState(status);
  assert.equal(ui.tone, 'good');
  assert.match(ui.title, /dhyan@example\.com/);
});
