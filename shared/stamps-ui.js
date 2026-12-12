import { escapeHTML as esc, formatMinutes } from './core.js';

export const STAMP_CATALOG = [
  { id: 'spark', hours: 1, title: 'First Spark', tag: 'IGNITED', color: '#34d399', img: 'media/goal-fresh.webp' },
  { id: 'flow', hours: 5, title: 'Deep Flow', tag: 'LOCKED IN', color: '#60a5fa', img: 'media/goal-focusing.webp' },
  { id: 'storm', hours: 15, title: 'Storm Scholar', tag: 'UNSTOPPABLE', color: '#818cf8', img: 'media/goal-rain.webp' },
  { id: 'reader', hours: 30, title: 'Night Reader', tag: 'BOOKWORM', color: '#c084fc', img: 'media/goal-reading.webp' },
  { id: 'wave', hours: 50, title: 'Morning Wave', tag: 'STREAK', color: '#22d3ee', img: 'media/goal-wave.webp' },
  { id: 'triumph', hours: 100, title: 'Triumph Seal', tag: 'CHAMPION', color: '#fbbf24', img: 'media/goal-cheering.webp' },
  { id: 'silver', hours: 250, title: 'Silver Crest', tag: 'ELITE', color: '#cbd5e1', img: 'media/league_silver_badge.webp' },
  { id: 'gold', hours: 500, title: 'Gold Crown', tag: 'LEGEND', color: '#f59e0b', img: 'media/league_gold_badge.webp' }
];

const DAILY_STAMP_KEY = 'reaura.dailyStamp.v1';

export function todayStampKey(now = Date.now()) {
  const d = new Date(now);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

export function isTodayStamped(now = Date.now()) {
  try { return localStorage.getItem(DAILY_STAMP_KEY) === todayStampKey(now); } catch { return false; }
}

export function claimTodayStamp(now = Date.now()) {
  try { localStorage.setItem(DAILY_STAMP_KEY, todayStampKey(now)); } catch {}
}

export function computeStamps(totalMinutes = 0) {
  const hours = totalMinutes / 60;
  return STAMP_CATALOG.map(s => ({
    ...s,
    earned: hours >= s.hours,
    progress: Math.min(1, hours / s.hours),
    remainingHours: Math.max(0, s.hours - hours)
  }));
}

export function stampPassportHTML(totalMinutes = 0, todayMinutes = 0) {
  const list = computeStamps(totalMinutes);
  const earnedCount = list.filter(s => s.earned).length;
  const stampedToday = isTodayStamped() || todayMinutes >= 25;

  return `
    <section class="card depth-card stamp-passport">
      <div class="card-header">
        <div>
          <span class="eyebrow">REGAIN STUDY PASSPORT</span>
          <h2>Focus Stamps (${earnedCount} / ${list.length})</h2>
        </div>
        <button type="button" class="btn ${stampedToday ? 'secondary' : ''}" data-action="stamp-today">
          ${stampedToday ? 'Stamped Today ✓' : 'Stamp Today’s Focus'}
        </button>
      </div>
      <p class="muted small" style="margin-top:0">Tap any earned seal to replay its ink slam animation.</p>
      <div class="stamp-grid">
        ${list.map(s => `
          <button type="button" class="stamp-tile ${s.earned ? 'earned' : 'locked'}" data-action="trigger-stamp" data-stamp="${esc(s.id)}" style="--stamp-ink:${s.color}">
            <div class="stamp-seal">
              <div class="stamp-ring"></div>
              <img class="stamp-art" src="${esc(s.img)}" alt="${esc(s.title)}" width="54" height="54">
              <span class="stamp-ink-tag">${esc(s.tag)}</span>
            </div>
            <strong>${esc(s.title)}</strong>
            <small>${s.earned ? s.hours + 'h · Stamped' : formatMinutes(s.remainingHours * 60) + ' left'}</small>
          </button>
        `).join('')}
      </div>
    </section>
  `;
}

export function todayStampStripHTML(todayMinutes = 0, totalMinutes = 0) {
  const list = computeStamps(totalMinutes);
  const next = list.find(s => !s.earned) || list[list.length - 1];
  const stampedToday = isTodayStamped() || todayMinutes >= 25;
  return `
    <section class="card depth-card stamp-mini-card">
      <div style="display:flex;align-items:center;gap:14px">
        <button type="button" class="stamp-seal mini ${stampedToday ? 'stamped-live' : ''}" data-action="stamp-today" style="--stamp-ink:${next.color}" aria-label="Play today focus stamp">
          <div class="stamp-ring"></div>
          <img class="stamp-art" src="${esc(next.img)}" alt="" width="48" height="48">
        </button>
        <div style="flex:1;min-width:0">
          <div class="eyebrow">DAILY PASSPORT STAMP</div>
          <strong style="display:block;font-size:16px;margin:2px 0">${stampedToday ? 'Stamped for Today ✓' : 'Tap to claim today’s stamp'}</strong>
          <small class="muted">${list.filter(x => x.earned).length}/${list.length} seals unlocked · Next: ${esc(next.title)} (${next.hours}h)</small>
        </div>
        <button type="button" class="btn secondary" data-action="stamp-today">${stampedToday ? 'Replay' : 'Stamp!'}</button>
      </div>
    </section>
  `;
}

/** Plays Regain's signature slam-and-bounce spring animation on the clicked stamp seal element. */
export function playStampAnimation(el) {
  if (!el) return;
  const seal = el.classList.contains('stamp-seal') ? el : el.querySelector('.stamp-seal') || el;
  seal.classList.remove('stamp-slamming');
  void seal.offsetWidth;
  seal.classList.add('stamp-slamming');
}
