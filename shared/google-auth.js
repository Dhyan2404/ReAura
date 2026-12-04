import { escapeHTML as esc, mergeRemote, newer, uid, validRecord } from './core.js';

export const ONBOARDING_STORAGE_KEY = 'regain.onboardingSeen';
export const GOOGLE_CLIENT_ID_KEY = 'regain.googleClientId';

const USER_TYPES = new Set(['task', 'session', 'schedule', 'block', 'activity', 'classification', 'tuition']);

export function isGoogleUser(user) {
  if (!user || user.isAnonymous) return false;
  if (Array.isArray(user.providerData) && user.providerData.some(p => p.providerId === 'google.com')) return true;
  return Boolean(user.email);
}

export function googleProfile(user) {
  if (!isGoogleUser(user)) return null;
  return {
    uid: String(user.uid || ''),
    email: String(user.email || ''),
    displayName: String(user.displayName || user.email || 'Google account'),
    photoURL: String(user.photoURL || '')
  };
}

export function countMeaningfulRecords(records = {}) {
  let n = 0;
  for (const r of Object.values(records || {})) {
    if (!r || r.deleted) continue;
    if (USER_TYPES.has(r.type)) n++;
  }
  return n;
}

export function hasMeaningfulRecords(records = {}) {
  return countMeaningfulRecords(records) > 0;
}

/**
 * Reconciles guest/local records against existing Google account cloud records.
 * mode: 'merge' | 'cloud' | 'local'
 */
export function reconcileAccountRecords(localRecords = {}, cloudRecords = {}, mode = 'merge', device = 'device') {
  const validLocal = Object.fromEntries(Object.entries(localRecords || {}).filter(([, r]) => validRecord(r)));
  const validCloud = Object.fromEntries(Object.entries(cloudRecords || {}).filter(([, r]) => validRecord(r)));

  if (mode === 'cloud') {
    return { records: validCloud, outbox: {} };
  }

  if (mode === 'local') {
    const outbox = {};
    for (const [id, r] of Object.entries(validLocal)) {
      outbox[id] = r;
    }
    return { records: validLocal, outbox };
  }

  // Default: 'merge' — keep newest revision of each record and queue local-only/newer edits for upload.
  const merged = mergeRemote(validLocal, Object.values(validCloud), {});
  const outbox = {};
  for (const [id, local] of Object.entries(validLocal)) {
    const cloud = validCloud[id];
    if (!cloud || newer(local, cloud)) {
      outbox[id] = { ...local, updatedAt: Math.max(local.updatedAt || 0, (cloud?.updatedAt || 0) + 1), rev: local.rev || `${device}-${Date.now()}-${uid()}` };
      merged[id] = outbox[id];
    }
  }
  return { records: merged, outbox };
}

export function shouldShowStartupLogin({ onboardingSeen, user, force = false } = {}) {
  if (force) return true;
  if (isGoogleUser(user)) return false;
  return !onboardingSeen;
}

export function googleIconSVG() {
  return `<svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true"><path fill="#4285F4" d="M23.52 12.27c0-.79-.07-1.55-.2-2.27H12v4.51h6.46c-.28 1.5-1.12 2.77-2.39 3.62v3h3.87c2.26-2.08 3.58-5.15 3.58-8.86z"/><path fill="#34A853" d="M12 24c3.24 0 5.95-1.07 7.94-2.91l-3.87-3c-1.07.72-2.45 1.15-4.07 1.15-3.13 0-5.78-2.11-6.73-4.96H1.27v3.11A12 12 0 0 0 12 24z"/><path fill="#FBBC05" d="M5.27 14.28A7.2 7.2 0 0 1 4.9 12c0-.79.14-1.56.37-2.28V6.61H1.27A12 12 0 0 0 0 12c0 1.94.46 3.77 1.27 5.39l4-3.11z"/><path fill="#EA4335" d="M12 4.76c1.76 0 3.34.61 4.58 1.8l3.44-3.44C17.95 1.19 15.24 0 12 0A12 12 0 0 0 1.27 6.61l4 3.11C6.22 6.87 8.87 4.76 12 4.76z"/></svg>`;
}

export function startupLoginHTML({ busy = false, error = '', name = '', preferredSubject = 'Balanced PCM' } = {}) {
  const opts = ['Balanced PCM', 'Physics', 'Chemistry', 'Maths']
    .map(s => `<option value="${esc(s)}"${preferredSubject === s ? ' selected' : ''}>${esc(s)}</option>`)
    .join('');
  return `<div class="auth-welcome">
    <div class="auth-badge">SYNC YOUR FOCUS SPACE</div>
    <h2>Welcome to ReAura</h2>
    <p class="muted">Enter your name and sign in with Google to sync your tasks, weekly timetable, focus timer, and app boundaries across phone, desktop, and browser.</p>
    ${error ? `<div class="note warn">${esc(error)}</div>` : ''}
    <label>Your Name<input id="auth-user-name" type="text" maxlength="60" value="${esc(name)}" placeholder="Enter your name"></label>
    <label>Preferred Subject Focus<select id="auth-pref-subject">${opts}</select></label>
    <div class="auth-actions">
      <button type="button" class="btn wide google-btn" data-auth-action="google-signin" ${busy ? 'disabled' : ''}>${googleIconSVG()}<span>${busy ? 'Signing in with Google…' : 'Sign in with Google'}</span></button>
      <button type="button" class="btn secondary wide" data-auth-action="skip-login" ${busy ? 'disabled' : ''}>Skip for now · Stay on this device</button>
    </div>
    <p class="footer-note">No password needed. You can sign in or connect with a QR code anytime in Settings.</p>
  </div>`;
}

export function mergeConflictHTML(localCount, cloudCount) {
  return `<div class="auth-merge-choice">
    <p class="muted">Both this device (<strong>${localCount}</strong> ${localCount === 1 ? 'item' : 'items'}) and your Google account (<strong>${cloudCount}</strong> ${cloudCount === 1 ? 'item' : 'items'}) have saved data. Choose how to sync:</p>
    <div class="auth-actions">
      <button type="button" class="btn wide" data-merge-choice="merge">Merge both (Recommended)<small>Combine both and keep the newest version of each item</small></button>
      <button type="button" class="btn secondary wide" data-merge-choice="cloud">Use Google cloud data<small>Load your Google account data and discard local guest items</small></button>
      <button type="button" class="btn ghost wide" data-merge-choice="local">Keep this device’s data<small>Keep local items and upload them to your Google account</small></button>
    </div>
  </div>`;
}
