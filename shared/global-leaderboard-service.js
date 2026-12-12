// Non-Google Global Leaderboard transport (ntfy.sh append-only stream + textdb.dev persistent snapshot).
// Zero Google/Firebase sign-in or configuration required. Works across Android, Web, Desktop, and Extension.

const LB_ROOM_ID = 'reaura-global-lb-4e92a7b1-2026';
const TEXTDB_URL = `https://textdb.dev/api/data/${LB_ROOM_ID}`;
const NTFY_URL = `https://ntfy.sh/${LB_ROOM_ID}`;
const CLIENT_UID_KEY = 'reaura.lbClientUid.v1';

export function getLeaderboardClientUid(preferredUid = '') {
  if (preferredUid && String(preferredUid).trim()) return String(preferredUid).trim();
  try {
    let stored = localStorage.getItem(CLIENT_UID_KEY);
    if (!stored) {
      stored = 'u_' + Math.random().toString(36).slice(2, 10) + Date.now().toString(36).slice(-5);
      localStorage.setItem(CLIENT_UID_KEY, stored);
    }
    return stored;
  } catch {
    return 'u_local_anon';
  }
}

export function normalizeLeaderboardEntry(raw, selfUid = '') {
  if (!raw || typeof raw !== 'object') return null;
  const name = String(raw.name || '').trim().slice(0, 60);
  if (!name) return null;
  const uid = String(raw.uid || name).trim().slice(0, 80);
  return {
    uid,
    name,
    totalMinutes: Math.max(0, Math.round(Number(raw.totalMinutes) || 0)),
    distractMinutes: Math.max(0, Math.round(Number(raw.distractMinutes) || 0)),
    weekMinutes: Math.max(0, Math.round(Number(raw.weekMinutes) || 0)),
    streak: Math.max(0, Math.round(Number(raw.streak) || 0)),
    focusScore: Number.isFinite(Number(raw.focusScore)) ? Math.max(0, Math.min(100, Math.round(Number(raw.focusScore)))) : 0,
    updatedAt: Math.max(0, Number(raw.updatedAt) || 0),
    isSelf: !!selfUid && uid === selfUid,
  };
}

export function mergeLeaderboardEntries(sources = [], selfUid = '', now = Date.now()) {
  const byUid = new Map();
  const maxAgeMs = 120 * 86400000;
  for (const list of sources) {
    if (!Array.isArray(list)) continue;
    for (const item of list) {
      const e = normalizeLeaderboardEntry(item, selfUid);
      if (!e) continue;
      if (e.updatedAt && now - e.updatedAt > maxAgeMs) continue;
      const prev = byUid.get(e.uid);
      if (!prev || e.updatedAt >= prev.updatedAt) {
        byUid.set(e.uid, e);
      }
    }
  }
  return [...byUid.values()]
    .sort((a, b) => (b.totalMinutes - a.totalMinutes) || (b.updatedAt - a.updatedAt))
    .slice(0, 200);
}

async function fetchTextDbList(fetchImpl = fetch) {
  try {
    const res = await fetchImpl(TEXTDB_URL, { method: 'GET', cache: 'no-store' });
    if (!res.ok) return [];
    const txt = (await res.text()).trim();
    if (!txt) return [];
    const parsed = JSON.parse(txt);
    if (Array.isArray(parsed)) return parsed;
    if (parsed && typeof parsed === 'object') return Object.values(parsed);
  } catch {}
  return [];
}

async function fetchNtfyList(fetchImpl = fetch) {
  try {
    const res = await fetchImpl(`${NTFY_URL}/json?poll=1&since=all`, { method: 'GET', cache: 'no-store' });
    if (!res.ok) return [];
    const txt = await res.text();
    const out = [];
    for (const line of txt.split(/\r?\n/)) {
      const s = line.trim();
      if (!s) continue;
      try {
        const msg = JSON.parse(s);
        if (msg?.event !== 'message' || !msg.message) continue;
        const payload = JSON.parse(msg.message);
        if (Array.isArray(payload)) out.push(...payload);
        else if (payload && typeof payload === 'object') out.push(payload);
      } catch {}
    }
    return out;
  } catch {}
  return [];
}

export async function publishAndFetchGlobalLeaderboard(entryInput, fetchImpl = fetch) {
  const uid = getLeaderboardClientUid(entryInput?.uid);
  const selfEntry = normalizeLeaderboardEntry({ ...entryInput, uid, updatedAt: Date.now() }, uid);

  if (selfEntry) {
    try {
      await fetchImpl(NTFY_URL, {
        method: 'POST',
        body: JSON.stringify(selfEntry),
      });
    } catch {}
  }

  const [snapList, liveList] = await Promise.all([
    fetchTextDbList(fetchImpl),
    fetchNtfyList(fetchImpl),
  ]);

  const merged = mergeLeaderboardEntries([snapList, liveList, selfEntry ? [selfEntry] : []], uid);

  if (selfEntry && merged.length) {
    try {
      const cleanSnapshot = merged.map(({ isSelf, ...rest }) => rest);
      await fetchImpl(TEXTDB_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'text/plain' },
        body: JSON.stringify(cleanSnapshot),
      });
    } catch {}
  }

  return {
    uid,
    users: merged,
    synced: true,
    provider: 'ntfy.sh + textdb.dev',
  };
}
