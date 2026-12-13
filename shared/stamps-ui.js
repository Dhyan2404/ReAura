import { escapeHTML as esc, formatMinutes } from './core.js';

const PHOTO_STAMPS_KEY = 'reaura.photoStamps.v2';

export function todayStampKey(now = Date.now()) {
  const d = new Date(now);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

export function shiftStampDayKey(dayKeyStr, deltaDays = 0) {
  const parts = String(dayKeyStr || todayStampKey()).split('-').map(Number);
  const d = parts.length === 3 ? new Date(parts[0], parts[1] - 1, parts[2]) : new Date();
  d.setDate(d.getDate() + deltaDays);
  return todayStampKey(d.getTime());
}

export function formatStampDatePill(dayKeyStr = todayStampKey()) {
  const parts = String(dayKeyStr).split('-').map(Number);
  const d = parts.length === 3 ? new Date(parts[0], parts[1] - 1, parts[2]) : new Date();
  const wd = d.toLocaleDateString('en-US', { weekday: 'short' });
  const day = d.getDate();
  const mon = d.toLocaleDateString('en-US', { month: 'short' });
  return `${wd}, ${day} ${mon}`;
}

export function loadAllPhotoStamps() {
  try {
    const raw = localStorage.getItem(PHOTO_STAMPS_KEY);
    if (!raw) return {};
    const obj = JSON.parse(raw);
    return obj && typeof obj === 'object' ? obj : {};
  } catch {
    return {};
  }
}

function saveAllPhotoStamps(map) {
  try {
    localStorage.setItem(PHOTO_STAMPS_KEY, JSON.stringify(map));
  } catch {}
}

export function getDayPhotoStamps(dayKeyStr = todayStampKey()) {
  const map = loadAllPhotoStamps();
  const list = map[dayKeyStr];
  return Array.isArray(list) ? list : [];
}

export function addPhotoStamp(dayKeyStr = todayStampKey(), { dataUrl, durationMs = 3600000, caption = '' } = {}) {
  if (dayKeyStr !== todayStampKey()) return null;
  if (!dataUrl || typeof dataUrl !== 'string') return null;
  const map = loadAllPhotoStamps();
  const list = Array.isArray(map[dayKeyStr]) ? map[dayKeyStr] : [];
  const tilts = [-3.2, 2.4, -2.1, 3.1, -1.6];
  const item = {
    id: 'ps_' + Date.now().toString(36) + '_' + Math.random().toString(36).slice(2, 6),
    dataUrl,
    durationMs: Math.max(60000, Number(durationMs) || 3600000),
    caption: String(caption || '').trim().slice(0, 48),
    tilt: tilts[list.length % tilts.length],
    createdAt: Date.now(),
  };
  map[dayKeyStr] = [...list, item].slice(-12);
  saveAllPhotoStamps(map);
  return item;
}

export function removePhotoStamp(dayKeyStr, id) {
  const map = loadAllPhotoStamps();
  const list = Array.isArray(map[dayKeyStr]) ? map[dayKeyStr] : [];
  const next = list.filter(x => x.id !== id);
  if (next.length) map[dayKeyStr] = next;
  else delete map[dayKeyStr];
  saveAllPhotoStamps(map);
}

export function totalPhotoStampCount() {
  const map = loadAllPhotoStamps();
  return Object.values(map).reduce((sum, arr) => sum + (Array.isArray(arr) ? arr.length : 0), 0);
}

export function studyDayQuote(totalMs = 0, photoCount = 0) {
  if (totalMs <= 0 && photoCount === 0) return 'Blank page.\nStart a session and snap your desk.';
  const hrs = totalMs / 3600000;
  if (hrs >= 5) return 'A long, deep stretch.\nRare, and you did it.';
  if (hrs >= 2) return 'Steady momentum.\nBuilding real depth today.';
  return 'A quiet start.\nEvery focused block adds up.';
}

export function compressImageFileToDataUrl(file, maxDim = 680) {
  return new Promise((resolve, reject) => {
    if (!file) return reject(new Error('No photo selected.'));
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Could not read photo.'));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error('Unsupported image format.'));
      img.onload = () => {
        const scale = Math.min(1, maxDim / Math.max(img.width || 1, img.height || 1));
        const w = Math.max(120, Math.round(img.width * scale));
        const h = Math.max(120, Math.round(img.height * scale));
        const canvas = document.createElement('canvas');
        canvas.width = w;
        canvas.height = h;
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, w, h);
        resolve(canvas.toDataURL('image/jpeg', 0.78));
      };
      img.src = reader.result;
    };
    reader.readAsDataURL(file);
  });
}

function certifiedSealSVG(active = true) {
  return `
    <svg class="certified-seal-svg" viewBox="0 0 132 132" width="106" height="106" aria-hidden="true">
      <defs>
        <path id="reauraStampRingPath" d="M 66,66 m -46,0 a 46,46 0 1,1 92,0 a 46,46 0 1,1 -92,0" />
      </defs>
      <circle cx="66" cy="66" r="61" fill="none" stroke="#3B8D3E" stroke-width="2.6" />
      <circle cx="66" cy="66" r="56.5" fill="none" stroke="#3B8D3E" stroke-width="1.2" />
      <circle cx="66" cy="66" r="34" fill="none" stroke="#3B8D3E" stroke-width="1.4" />
      <text fill="#3B8D3E" font-size="11.2" font-weight="800" letter-spacing="2.2">
        <textPath href="#reauraStampRingPath" startOffset="2%">· REAURA · CERTIFIED · REAURA · CERTIFIED</textPath>
      </text>
      <g transform="translate(47,47) scale(1.6)">
        <path d="M5 2h14v2.5l-4.6 5.2a2.2 2.2 0 0 0 0 3.6L19 18.5V21H5v-2.5l4.6-5.2a2.2 2.2 0 0 0 0-3.6L5 4.5Z" fill="#3B8D3E"/>
      </g>
      ${active ? '' : '<rect x="18" y="54" width="96" height="24" rx="6" fill="rgba(255,255,255,0.9)" stroke="#9ca3af" stroke-width="1"/><text x="66" y="70" text-anchor="middle" fill="#6b7280" font-size="10" font-weight="700">STUDY TO STAMP</text>'}
    </svg>
  `;
}

export function photoStampJournalHTML(dayStudyMinutes = 0, dayKeyStr = todayStampKey(), defaultDurationMin = 60, { compact = false } = {}) {
  const photos = getDayPhotoStamps(dayKeyStr);
  const totalMs = Math.max(0, Math.round(Number(dayStudyMinutes) || 0) * 60000);
  const displayMinutes = Math.max(
    Math.round(totalMs / 60000),
    photos.reduce((s, p) => s + Math.round((p.durationMs || 0) / 60000), 0)
  );
  const effectiveMs = Math.max(totalMs, displayMinutes * 60000);
  const stamped = effectiveMs > 0 || photos.length > 0;
  const quoteLines = studyDayQuote(effectiveMs, photos.length).split('\n').map(esc).join('<br>');
  const dateLabel = formatStampDatePill(dayKeyStr);
  const isToday = dayKeyStr === todayStampKey();

  return `
    <section class="stamp-notebook ${compact ? 'compact' : ''}" data-stamp-day="${esc(dayKeyStr)}">
      <div class="stamp-notebook-top">
        <div class="stamp-day-nav">
          <button type="button" class="stamp-nav-btn" data-action="stamp-prev-day" aria-label="Previous day">‹</button>
          <span class="stamp-date-pill">${esc(dateLabel)}</span>
          <button type="button" class="stamp-nav-btn" data-action="stamp-next-day" ${isToday ? 'disabled' : ''} aria-label="Next day">›</button>
        </div>
        ${isToday ? `<div class="stamp-photo-actions">
          <button type="button" class="stamp-cam-btn" data-action="stamp-take-photo" data-duration="${Math.max(15, Math.round(defaultDurationMin || 60))}">
            📷 Take Study Photo
          </button>
          <button type="button" class="stamp-gal-btn" data-action="stamp-pick-photo" title="Choose from gallery">
            🖼
          </button>
          <input type="file" id="stamp-camera-input" accept="image/*" capture="environment" class="hidden" aria-label="Take study photo with camera">
          <input type="file" id="stamp-gallery-input" accept="image/*" class="hidden" aria-label="Upload study photo">
        </div>` : `<span class="stamp-date-pill" style="opacity:0.75">Past day · Read-only</span>`}
      </div>

      <div class="stamp-polaroids">
        ${photos.length ? photos.map((p, idx) => `
          <figure class="photo-postage-stamp" style="--stamp-tilt:${Number(p.tilt ?? (idx % 2 === 0 ? -2.2 : 1.9))}deg">
            ${isToday ? `<button type="button" class="photo-stamp-del" data-action="stamp-delete-photo" data-day="${esc(dayKeyStr)}" data-id="${esc(p.id)}" aria-label="Remove photo stamp">×</button>` : ''}
            <div class="photo-stamp-frame">
              <img src="${esc(p.dataUrl)}" alt="Study session proof ${esc(formatMinutes((p.durationMs || 0) / 60000))}">
            </div>
            <figcaption class="photo-stamp-cap">${esc(p.caption || formatMinutes((p.durationMs || 60000) / 60000))}</figcaption>
          </figure>
        `).join('') : (isToday ? `
          <button type="button" class="photo-postage-empty" data-action="stamp-take-photo" data-duration="${Math.max(15, Math.round(defaultDurationMin || 60))}">
            <span class="empty-cam-ico">📷</span>
            <strong>Snap your desk or notes</strong>
            <small>Turns into a perforated study stamp</small>
          </button>
        ` : `<div class="empty" style="padding:12px;color:#64748b">No study photos captured on this day.</div>`)}
      </div>

      <div class="stamp-notebook-bottom">
        <div class="stamp-total-col">
          <div class="stamp-studied-label">Studied that day</div>
          <div class="stamp-studied-val"><span class="stamp-yellow-mark">${esc(formatMinutes(displayMinutes))}</span></div>
          <p class="stamp-reflection">${quoteLines}</p>
        </div>
        <button type="button" class="certified-seal-btn ${stamped ? 'active' : 'ghost'}" data-action="stamp-play-seal" aria-label="Play ReAura Certified stamp animation">
          ${certifiedSealSVG(stamped)}
        </button>
      </div>
    </section>
  `;
}

/** Plays Regain's signature ink slam bounce on the certified seal or latest photo stamp. */
export function playStampAnimation(el) {
  if (!el) return;
  const seal = el.closest?.('.stamp-notebook')?.querySelector('.certified-seal-btn') || el;
  seal.classList.remove('stamp-slamming');
  void seal.offsetWidth;
  seal.classList.add('stamp-slamming');
}
