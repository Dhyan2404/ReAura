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

export function leaderboardHTML(records = {}, rangeDays = 7, globalUsers = []) {
  const d = buildLeaderboardData(records, rangeDays);
  const maxStudy = Math.max(60000, ...(d.topStudy.map(x => x.ms)));
  const maxDistract = Math.max(60000, ...(d.topDistract.map(x => x.ms)));
  const users = Array.isArray(globalUsers) && globalUsers.length ? globalUsers : [];

  return `
    ${users.length ? `<section class="card">
      <div class="card-header">
        <div>
          <span class="eyebrow">GLOBAL LEADERBOARD (${users.length} ${users.length === 1 ? 'USER' : 'USERS'})</span>
          <h2>Top Focused Students</h2>
        </div>
        <span class="pill">${users.length} ${users.length === 1 ? 'Person' : 'People'}</span>
      </div>
      ${users.map((u, idx) => `
        <div class="lb-row">
          <span class="lb-rank">#${idx + 1}</span>
          <div class="lb-meta">
            <div class="lb-line"><strong>${esc(u.name || 'Student')}${u.isSelf ? ' (You)' : ''}</strong><span>${formatMinutes(u.totalMinutes || 0)} · ${u.streak || 0}d streak · ${u.focusScore || 0}%</span></div>
          </div>
        </div>
      `).join('')}
    </section>` : ''}
    <section class="card">
      <div class="card-header">
        <div>
          <span class="eyebrow">FOCUS &amp; DISTRACTION LEADERBOARD (LAST ${rangeDays} DAYS)</span>
          <h2>${esc(d.rankBadge)} · ${d.focusScore}% focus share</h2>
        </div>
        <div class="inline-row">
          <span class="pill">Study: ${formatMinutes(d.totalStudyMs / 60000)}</span>
          <span class="pill">Distraction: ${formatMinutes(d.totalDistractMs / 60000)}</span>
        </div>
      </div>
      <div class="two-col">
        <div>
          <h3>Study &amp; Productive Leaders</h3>
          ${d.topStudy.length ? d.topStudy.map((x, idx) => `
            <div class="lb-row">
              <span class="lb-rank">#${idx + 1}</span>
              <div class="lb-meta">
                <div class="lb-line"><strong>${esc(x.name)}</strong><span>${formatMinutes(x.ms / 60000)}</span></div>
                <div class="progress-track"><span style="width:${Math.max(4, Math.round(x.ms / maxStudy * 100))}%"></span></div>
              </div>
            </div>
          `).join('') : '<div class="empty">Start study sessions to populate study leaders.</div>'}
        </div>
        <div>
          <h3>Distraction Leaders (Watchlist)</h3>
          ${d.topDistract.length ? d.topDistract.map((x, idx) => `
            <div class="lb-row lb-warn">
              <span class="lb-rank">#${idx + 1}</span>
              <div class="lb-meta">
                <div class="lb-line"><strong>${esc(x.name)}</strong><span>${formatMinutes(x.ms / 60000)}</span></div>
                <div class="progress-track"><span style="width:${Math.max(4, Math.round(x.ms / maxDistract * 100))}%"></span></div>
              </div>
            </div>
          `).join('') : '<div class="empty">Zero distractions tracked in this period!</div>'}
        </div>
      </div>
    </section>

    <section class="card section-space">
      <h3>Device &amp; Platform Leaderboard</h3>
      ${d.deviceRank.length ? d.deviceRank.map((dev, idx) => `
        <div class="schedule-row">
          <strong>#${idx + 1}</strong>
          <div style="flex:1"><strong>${esc(dev.name)}</strong><small>Study ${formatMinutes(dev.studyMs / 60000)} · Distraction ${formatMinutes(dev.distractMs / 60000)}</small></div>
        </div>
      `).join('') : '<div class="empty">Connected devices will rank here by net study time.</div>'}
    </section>
  `;
}
