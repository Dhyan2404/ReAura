import { escapeHTML as esc, formatMinutes } from './core.js';

export function buildLeaderboardData(records = {}, rangeDays = 7) {
  const cutoff = Date.now() - rangeDays * 86400000;
  const activities = Object.values(records || {}).filter(r => r && !r.deleted && r.type === 'activity' && Number(r.startedAt || 0) >= cutoff);
  const sessions = Object.values(records || {}).filter(r => r && !r.deleted && r.type === 'session' && r.mode === 'focus' && Number(r.endedAt || 0) >= cutoff);

  const studyApps = new Map();
  const distractApps = new Map();
  const devices = new Map();

  let totalStudyMs = 0;
  let totalDistractMs = 0;

  for (const s of sessions) {
    const ms = Math.max(0, Number(s.durationMs) || 0);
    totalStudyMs += ms;
    const dev = String(s.device || 'This device');
    const prev = devices.get(dev) || { name: dev, studyMs: 0, distractMs: 0 };
    prev.studyMs += ms;
    devices.set(dev, prev);
  }

  for (const a of activities) {
    const ms = Math.max(0, Number(a.durationMs) || 0);
    if (!ms) continue;
    const label = String(a.label || a.app || 'Unknown');
    const source = String(a.source || 'device');
    const devEntry = devices.get(source) || { name: source, studyMs: 0, distractMs: 0 };

    if (a.category === 'study' || a.category === 'productive') {
      totalStudyMs += ms;
      devEntry.studyMs += ms;
      studyApps.set(label, (studyApps.get(label) || 0) + ms);
    } else if (a.category === 'distraction') {
      totalDistractMs += ms;
      devEntry.distractMs += ms;
      distractApps.set(label, (distractApps.get(label) || 0) + ms);
    }
    devices.set(source, devEntry);
  }

  const topStudy = [...studyApps.entries()].map(([name, ms]) => ({ name, ms })).sort((a, b) => b.ms - a.ms).slice(0, 8);
  const topDistract = [...distractApps.entries()].map(([name, ms]) => ({ name, ms })).sort((a, b) => b.ms - a.ms).slice(0, 8);
  const deviceRank = [...devices.values()].sort((a, b) => (b.studyMs - b.distractMs) - (a.studyMs - a.distractMs));

  const denom = Math.max(1, totalStudyMs + totalDistractMs);
  const focusScore = Math.round((totalStudyMs / denom) * 100);
  const rankBadge = focusScore >= 85 ? 'Grandmaster Focus' : focusScore >= 65 ? 'Gold Scholar' : focusScore >= 40 ? 'Silver Contender' : 'Needs Guardrails';

  return { totalStudyMs, totalDistractMs, focusScore, rankBadge, topStudy, topDistract, deviceRank };
}

function resolveDistractMinutes(u) {
  if (Number.isFinite(Number(u.distractMinutes))) return Math.max(0, Math.round(Number(u.distractMinutes)));
  const focusMin = Math.max(0, Number(u.totalMinutes) || 0);
  const score = Number.isFinite(Number(u.focusScore)) ? Math.max(1, Math.min(100, Number(u.focusScore))) : 100;
  if (score >= 100 || focusMin <= 0) return 0;
  return Math.round((focusMin * (100 - score)) / score);
}

export function pickSpotlightUsers(globalUsers = [], localData = {}) {
  const normalized = (Array.isArray(globalUsers) ? globalUsers : [])
    .filter(u => u && u.name)
    .map(u => ({
      name: String(u.name || 'Student'),
      isSelf: !!u.isSelf,
      totalMinutes: Math.max(0, Math.round(Number(u.totalMinutes) || 0)),
      distractMinutes: resolveDistractMinutes(u),
      streak: Math.max(0, Math.round(Number(u.streak) || 0)),
      focusScore: Number.isFinite(Number(u.focusScore)) ? Math.max(0, Math.min(100, Math.round(Number(u.focusScore)))) : 0
    }));

  if (!normalized.length) {
    normalized.push({
      name: 'You',
      isSelf: true,
      totalMinutes: Math.round((localData.totalStudyMs || 0) / 60000),
      distractMinutes: Math.round((localData.totalDistractMs || 0) / 60000),
      streak: 0,
      focusScore: localData.focusScore || 0
    });
  }

  const mostFocused = [...normalized].sort((a, b) =>
    (b.totalMinutes - a.totalMinutes) || (b.focusScore - a.focusScore) || (b.streak - a.streak)
  )[0];

  const mostDistracted = [...normalized].sort((a, b) =>
    (b.distractMinutes - a.distractMinutes) || (a.focusScore - b.focusScore) || (a.totalMinutes - b.totalMinutes)
  )[0];

  return { mostFocused, mostDistracted, count: normalized.length };
}

export function leaderboardHTML(records = {}, rangeDays = 7, globalUsers = []) {
  const d = buildLeaderboardData(records, rangeDays);
  const { mostFocused, mostDistracted, count } = pickSpotlightUsers(globalUsers, d);
  const focusBeam = Math.max(12, Math.min(100, mostFocused.focusScore || (mostFocused.totalMinutes > 0 ? 88 : 14)));
  const distractShare = mostDistracted.totalMinutes + mostDistracted.distractMinutes > 0
    ? Math.round((mostDistracted.distractMinutes / Math.max(1, mostDistracted.totalMinutes + mostDistracted.distractMinutes)) * 100)
    : 0;
  const distractBeam = mostDistracted.distractMinutes > 0 ? Math.max(18, Math.min(100, distractShare || 55)) : 8;

  return `
    <section class="card">
      <div class="card-header">
        <div>
          <span class="eyebrow">GLOBAL SPOTLIGHT · LIVE (NTFY + TEXTDB)</span>
          <h2>Focus Champion vs Most Distracted</h2>
        </div>
        <div class="inline-row">
          <span class="pill">${count} ${count === 1 ? 'Person' : 'People'}</span>
          <button type="button" class="btn secondary" data-action="refresh-leaderboard" style="min-height:36px;padding:6px 12px;font-size:12px">↻ Refresh Global</button>
        </div>
      </div>
      <div class="two-col" style="margin-top:8px">
        <article style="padding:22px;border-radius:22px;border:1px solid rgba(92,236,180,0.42);background:linear-gradient(145deg, rgba(38,208,144,0.16), rgba(90,185,255,0.10));box-shadow:inset 0 1px 1px rgba(255,255,255,0.28), 0 14px 36px rgba(10,32,26,0.18);">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
            <span class="pill" style="background:rgba(46,216,148,0.22);border-color:rgba(92,236,180,0.45)">MOST TIME FOCUSED</span>
            <span class="small muted">${mostFocused.streak}d streak</span>
          </div>
          <h3 style="margin:0 0 6px;font-size:21px">${esc(mostFocused.name)}${mostFocused.isSelf ? ' (You)' : ''}</h3>
          <div style="font-size:32px;font-weight:800;letter-spacing:-0.03em;margin:6px 0 8px">${formatMinutes(mostFocused.totalMinutes)}</div>
          <div class="progress-track" style="height:8px;margin-bottom:10px"><span style="width:${focusBeam}%;background:linear-gradient(90deg, #34d399, #60a5fa)"></span></div>
          <div class="small muted">${mostFocused.focusScore}% focus share · Peak deep work</div>
        </article>

        <article style="padding:22px;border-radius:22px;border:1px solid rgba(255,126,142,0.42);background:linear-gradient(145deg, rgba(255,102,118,0.17), rgba(255,178,86,0.10));box-shadow:inset 0 1px 1px rgba(255,255,255,0.25), 0 14px 36px rgba(34,12,18,0.18);">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:10px">
            <span class="pill" style="background:rgba(255,104,122,0.22);border-color:rgba(255,134,148,0.45)">MOST DISTRACTED</span>
            <span class="small muted">${mostDistracted.distractMinutes > 0 ? distractShare + '% distraction' : 'All clear'}</span>
          </div>
          <h3 style="margin:0 0 6px;font-size:21px">${esc(mostDistracted.name)}${mostDistracted.isSelf ? ' (You)' : ''}</h3>
          <div style="font-size:32px;font-weight:800;letter-spacing:-0.03em;margin:6px 0 8px">${formatMinutes(mostDistracted.distractMinutes)}</div>
          <div class="progress-track" style="height:8px;margin-bottom:10px"><span style="width:${distractBeam}%;background:linear-gradient(90deg, #fb7185, #fbbf24)"></span></div>
          <div class="small muted">${mostDistracted.distractMinutes > 0 ? `${mostDistracted.focusScore}% focus share · Needs stronger blocking` : 'Zero distractions logged in this period'}</div>
        </article>
      </div>
    </section>
  `;
}
