import { dayKey, totals, youtubeHome } from './core.js';

/** Resolve blocking screen copy, safe Back-to-Home target, strict break availability, and progress summary. */
export function resolveBlockContext(searchParams, settings = {}, state = {}, now = Date.now()) {
  const params = searchParams instanceof URLSearchParams ? searchParams : new URLSearchParams(String(searchParams || ''));
  const rawReason = String(params.get('reason') || '').slice(0, 350);
  let source = String(params.get('source') || '').toLowerCase();
  const from = String(params.get('from') || '').toLowerCase();

  if (!source) {
    if (/shorts/i.test(rawReason)) source = 'shorts';
    else if (/reels/i.test(rawReason)) source = 'reels';
    else if (/youtube/i.test(rawReason)) source = 'youtube';
    else if (/instagram/i.test(rawReason)) source = 'instagram';
    else source = 'site';
  }

  let backAction;
  if (source === 'shorts') {
    backAction = settings.hideYTHome
      ? { label: 'Back to YouTube Lectures', url: youtubeHome({ track: settings.track || '', subjects: settings.subjects || ['Study'] }), kind: 'navigate', host: 'youtube.com' }
      : { label: 'Back to YouTube Home', url: 'https://www.youtube.com/', kind: 'navigate', host: 'youtube.com' };
  } else if (source === 'youtube') {
    backAction = { label: 'Back to YouTube Lectures', url: youtubeHome({ track: settings.track || '', subjects: settings.subjects || ['Study'] }), kind: 'navigate', host: 'youtube.com' };
  } else if (source === 'reels' || source === 'instagram') {
    backAction = { label: 'Back to Instagram Messages', url: 'https://www.instagram.com/direct/inbox/', kind: 'navigate', host: 'instagram.com' };
  } else {
    backAction = { label: 'Go back safely', url: '', kind: 'back', host: from || '' };
  }

  const t = state.timer || null;
  const strictTimer = !!(t?.strict && t.phase === 'focus');
  const ruleLock = !!(state.detox?.endsAt > now);
  const canTakeBreak = !strictTimer && !ruleLock;

  const { days } = totals({ sessions: state.sessions || [], timer: t }, now);
  const todayMs = days[dayKey(now)] || 0;
  const todayMinutes = Math.floor(todayMs / 60000);
  const goalMinutes = Math.max(1, Number(settings.goalMinutes) || 120);
  const goalPercent = Math.min(100, Math.round((todayMinutes / goalMinutes) * 100));

  let streak = 0;
  const cursor = new Date(now);
  if (todayMs < goalMinutes * 60000) cursor.setDate(cursor.getDate() - 1);
  for (let i = 0; i < 365; i++) {
    if ((days[dayKey(cursor)] || 0) < goalMinutes * 60000) break;
    streak++;
    cursor.setDate(cursor.getDate() - 1);
  }

  const remainingMs = t
    ? (t.mode === 'stopwatch'
        ? (t.elapsedMs || 0) + (t.paused ? 0 : Math.max(0, now - t.startedAt))
        : (t.paused ? (t.remainingMs || 0) : Math.max(0, (t.endsAt || now) - now)))
    : 0;

  const tasks = (state.tasks || []).filter(x => !x.done).slice(0, 4);
  const exceptionHost = backAction.host || from || '';

  return {
    source,
    host: from,
    exceptionHost,
    reason: rawReason || 'This page is paused by your focus boundary.',
    backAction,
    canTakeBreak,
    sessionSummary: {
      active: !!(t && t.phase === 'focus'),
      paused: !!t?.paused,
      mode: t?.mode || 'countdown',
      subject: t?.subject || '',
      strict: strictTimer,
      endsAt: t?.endsAt || 0,
      remainingMs,
      todayMinutes,
      goalMinutes,
      goalPercent,
      streak
    },
    tasks
  };
}
