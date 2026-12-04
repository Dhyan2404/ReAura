import test from 'node:test';
import assert from 'node:assert/strict';
import { resolveBlockContext } from '../extension/blocked-model.js';

const baseSettings = {
  youtube: true,
  hideYTHome: false,
  instagram: true,
  goalMinutes: 120,
  subjects: ['Physics', 'Chemistry']
};

test('resolveBlockContext provides Back to YouTube Home when YouTube Shorts is blocked', () => {
  const ctx = resolveBlockContext(
    new URLSearchParams('source=shorts&reason=Your%20shared%20Shorts%20boundary%20is%20active.'),
    baseSettings,
    { timer: null, tasks: [{ id: '1', text: 'Solve Rotational Motion', done: false }], sessions: [], focusRuns: [] },
    Date.now()
  );
  assert.equal(ctx.source, 'shorts');
  assert.equal(ctx.backAction.label, 'Back to YouTube Home');
  assert.equal(ctx.backAction.url, 'https://www.youtube.com/');
  assert.equal(ctx.canTakeBreak, true);
  assert.equal(ctx.tasks.length, 1);
});

test('resolveBlockContext avoids looping to YouTube Home if hideYTHome is enabled', () => {
  const ctx = resolveBlockContext(
    new URLSearchParams('source=shorts'),
    { ...baseSettings, hideYTHome: true },
    { timer: null, tasks: [], sessions: [], focusRuns: [] },
    Date.now()
  );
  assert.equal(ctx.backAction.label, 'Back to YouTube Lectures');
  assert.match(ctx.backAction.url, /youtube\.com\/results\?search_query=/);
});

test('resolveBlockContext disables 5-minute break pass during strict focus sessions', () => {
  const now = 1_000_000;
  const ctx = resolveBlockContext(
    new URLSearchParams('source=reels&from=instagram.com'),
    baseSettings,
    { timer: { phase: 'focus', subject: 'Physics', strict: true, endsAt: now + 600000, paused: false }, tasks: [], sessions: [], focusRuns: [] },
    now
  );
  assert.equal(ctx.source, 'reels');
  assert.equal(ctx.backAction.label, 'Back to Instagram Messages');
  assert.equal(ctx.backAction.url, 'https://www.instagram.com/direct/inbox/');
  assert.equal(ctx.canTakeBreak, false);
  assert.equal(ctx.sessionSummary.strict, true);
});
