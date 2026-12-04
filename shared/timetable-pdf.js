import { dayKey, uid } from './core.js';
import { timeMinute, validateLessons } from '../extension/tuition-core.js';
import { generate as generateDirectAI } from '../backend/ai.js';
import { DEFAULT_AI_MODEL } from './ai-models.js';

const SUBJECT_PREFIX = { P: 'Physics', C: 'Chemistry', M: 'Maths', B: 'Biology' };
const DAY_NAMES = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
const EVENING_WEEKDAY_SLOTS = [
  ['15:45', '17:00'],
  ['17:15', '18:30'],
  ['18:45', '20:00']
];
const MORNING_WEEKDAY_SLOTS = [
  ['09:30', '11:00'],
  ['11:20', '13:00'],
  ['13:30', '15:00']
];

function titleCase(str = '') {
  return String(str)
    .trim()
    .toLowerCase()
    .replace(/\b[a-z]/g, ch => ch.toUpperCase());
}

/** Normalize timetable slot strings (e.g. "3:45", "9:30") into 24-hour HH:MM. */
export function normalizePdfSlotTime(raw, isEvening = false) {
  const s = String(raw || '').replace(/\s+/g, ' ').trim();
  const explicit = /(\d{1,2})\s*:\s*(\d{2})\s*(am|pm)?/i.exec(s);
  if (!explicit) return '';
  let h = Number(explicit[1]);
  const m = Math.min(59, Math.max(0, Number(explicit[2])));
  const mer = explicit[3]?.toUpperCase();
  if (mer === 'PM' && h < 12) h += 12;
  else if (mer === 'AM' && h === 12) h = 0;
  else if (!mer) {
    if (isEvening) {
      if (h >= 1 && h <= 11) h += 12;
    } else {
      if (h >= 1 && h <= 7) h += 12;
    }
  }
  return `${String(Math.min(23, Math.max(0, h))).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
}

/** Expand faculty codes like P3/C3/M2 into "Physics · Hitesh Sir". */
export function expandFacultyLabel(code, facultyMap = {}) {
  const clean = String(code || '').trim();
  if (!clean) return 'Class';
  const upper = clean.toUpperCase();
  const m = /^([PCMB])(\d{1,2})$/.exec(upper);
  if (m) {
    const subject = SUBJECT_PREFIX[m[1]] || 'Class';
    const teacher = facultyMap[upper];
    if (teacher) return `${subject} · ${titleCase(teacher)}`.slice(0, 60);
    return `${subject} (${upper})`.slice(0, 60);
  }
  return clean.slice(0, 60);
}

function normalizeFacultyMap(faculty) {
  const map = {};
  if (Array.isArray(faculty)) {
    for (const item of faculty) {
      if (item?.code && item?.name) map[String(item.code).trim().toUpperCase()] = String(item.name).trim();
    }
  } else if (faculty && typeof faculty === 'object') {
    for (const [k, v] of Object.entries(faculty)) {
      if (k && v) map[String(k).trim().toUpperCase()] = String(v).trim();
    }
  }
  return map;
}

/** Convert structured timetable JSON into validated recurring Tuition schedule records. */
export function parseTimetableJSON(raw, { batchCode = 'FR05', timeZone = 'Asia/Kolkata' } = {}) {
  if (!raw || !Array.isArray(raw.days)) throw new Error('Timetable did not contain daily slots.');
  const cleanBatch = String(raw.batchCode || batchCode || 'FR05').trim().toUpperCase().slice(0, 30) || 'FR05';
  const facultyMap = normalizeFacultyMap(raw.faculty);
  const weekLabel = String(raw.weekLabel || '').trim().slice(0, 60);
  const schedules = [];
  const usedDays = new Set();

  for (const dayEntry of raw.days) {
    const dow = Number(dayEntry.dayOfWeek);
    if (!Number.isInteger(dow) || dow < 0 || dow > 6 || usedDays.has(dow)) continue;
    const rawSlots = Array.isArray(dayEntry.slots) ? dayEntry.slots : [];
    const cleaned = [];
    for (const s of rawSlots) {
      const start = normalizePdfSlotTime(s.start, false);
      let end = normalizePdfSlotTime(s.end, false);
      const a = timeMinute(start);
      let z = timeMinute(end);
      if (Number.isFinite(a) && Number.isFinite(z) && z <= a && !/[ap]m/i.test(String(s.end || '')) && z + 720 < 1440) {
        z += 720;
        end = `${String(Math.floor(z / 60)).padStart(2, '0')}:${String(z % 60).padStart(2, '0')}`;
      }
      if (!Number.isFinite(a) || !Number.isFinite(z) || z <= a) continue;
      const tag = s.label ? String(s.label).trim().slice(0, 60) : expandFacultyLabel(s.code, facultyMap);
      cleaned.push({ start, end, a, z, tag });
    }
    if (!cleaned.length) continue;
    cleaned.sort((x, y) => x.a - y.a);

    const blocks = [];
    let cursorEnd = -1;
    for (const item of cleaned) {
      if (item.a < cursorEnd) continue; // skip overlapping duplicate
      if (cursorEnd > 0 && item.a > cursorEnd && blocks.length < 23) {
        blocks.push({
          id: uid().slice(0, 24),
          start: blocks[blocks.length - 1].end,
          end: item.start,
          tag: 'Break',
          isBreak: true
        });
      }
      if (blocks.length >= 24) break;
      blocks.push({
        id: uid().slice(0, 24),
        start: item.start,
        end: item.end,
        tag: item.tag,
        isBreak: false
      });
      cursorEnd = item.z;
    }

    if (!blocks.some(b => !b.isBreak)) continue;
    validateLessons(blocks);
    usedDays.add(dow);
    const dayName = dayEntry.dayName || DAY_NAMES[dow];
    const studyMinutes = blocks.filter(b => !b.isBreak).reduce((sum, b) => sum + (timeMinute(b.end) - timeMinute(b.start)), 0);
    const todayIso = dayKey();
    const validIsoDate = /^\d{4}-\d{2}-\d{2}$/.test(dayEntry.date || '') && dayEntry.date >= todayIso ? dayEntry.date : todayIso;

    schedules.push({
      id: `schedule_pdf_${cleanBatch.replace(/[^a-zA-Z0-9_-]/g, '_')}_${dow}`,
      type: 'schedule',
      kind: 'tuition',
      source: 'pdf-timetable',
      batchCode: cleanBatch,
      weekLabel,
      title: `Tuition · ${dayName}`.slice(0, 120),
      time: blocks[0].start,
      minutes: studyMinutes,
      days: [dow],
      blocks,
      autoCredit: true,
      timeZone,
      enabled: true,
      reminderOnly: true,
      startDate: validIsoDate,
      createdAt: Date.now()
    });
  }

  if (!schedules.length) throw new Error(`No valid classes found for batch ${cleanBatch}.`);
  return schedules;
}

export function extractBatchesFromText(text = '') {
  const found = new Set();
  const matches = String(text || '').match(/\b(?:[FMEA][RSN]\d{2}[A-Z]?|BATCH[-_\s]?\d{1,2})\b/gi) || [];
  for (const m of matches) found.add(m.toUpperCase().replace(/\s+/g, ''));
  return [...found];
}

/** Offline OCR/text-stream fallback parser for Allen-style weekly timetables. */
export function parseOfflineTimetableText(text, { batchCode = 'FR05', timeZone = 'Asia/Kolkata' } = {}) {
  const cleanText = String(text || '').replace(/\r/g, '\n');
  const cleanBatch = String(batchCode || 'FR05').trim().toUpperCase().slice(0, 30) || 'FR05';
  const availableBatches = extractBatchesFromText(cleanText);
  const branchMatch = /Branch\s*Name\s*[:\-]\s*([A-Za-z0-9\s]+?)(?=\s+W\.e\.f|\n|$)/i.exec(cleanText);
  const weekMatch = /W\.e\.f\s*[:\-]\s*([0-9\/\-]+\s*to\s*[0-9\/\-]+)/i.exec(cleanText);

  const faculty = {};
  const legendRe = /\b([PCMB]\d{1,2})\s*[-:]\s*([A-Z][A-Z\s.]{2,36}?)(?=\s+F-\d+|\s+[PCMB]\d{1,2}\s*[-:]|\n|$)/gi;
  let m;
  while ((m = legendRe.exec(cleanText)) !== null) {
    faculty[m[1].toUpperCase()] = m[2].trim();
  }

  const batchRe = new RegExp(`\\b${cleanBatch.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\b([^\\n]*)`, 'i');
  const batchIdx = cleanText.search(batchRe);
  if (batchIdx < 0) {
    throw new Error(`Batch ${cleanBatch} was not found in the PDF text. Add a Gemini API key in Settings for scanned/complex PDFs.`);
  }
  const eveningIdx = cleanText.search(/Evening\s+Batches/i);
  const isEvening = eveningIdx >= 0 && batchIdx > eveningIdx;
  const afterBatch = cleanText.slice(batchIdx + cleanBatch.length).split(/\n|Faculty\s+Name|\b[FMEA][RSN]\d{2}[A-Z]?\b|\b[PCMB]\d{1,2}\s*[-:]/i)[0] || '';
  const codes = afterBatch.match(/\b([PCMB]\d{1,2}|AIATS[-\w\s()]*)\b/gi) || [];

  // Map extracted class codes across Mon-Sat slots strictly for cleanBatch row only
  const slotsTemplate = isEvening ? EVENING_WEEKDAY_SLOTS : MORNING_WEEKDAY_SLOTS;
  const days = [];
  const filteredCodes = codes.filter(c => c.toUpperCase() !== cleanBatch);
  if (filteredCodes.length) {
    const perDay = filteredCodes.length % 3 === 0 ? 3 : Math.max(1, Math.min(slotsTemplate.length, Math.ceil(filteredCodes.length / 6)));
    let cursor = 0;
    for (let dow = 1; dow <= 6 && cursor < filteredCodes.length; dow++) {
      const slots = [];
      for (let i = 0; i < perDay && i < slotsTemplate.length && cursor < filteredCodes.length; i++) {
        slots.push({
          start: slotsTemplate[i][0],
          end: slotsTemplate[i][1],
          code: filteredCodes[cursor++].trim()
        });
      }
      if (slots.length) days.push({ dayOfWeek: dow, dayName: DAY_NAMES[dow], slots });
    }
  }

  return {
    weekLabel: weekMatch ? weekMatch[1].trim() : '',
    branch: branchMatch ? branchMatch[1].trim() : '',
    batchCode: cleanBatch,
    availableBatches: availableBatches.length ? availableBatches : [cleanBatch],
    faculty,
    days,
    schedules: days.length ? parseTimetableJSON({ weekLabel: weekMatch?.[1] || '', branch: branchMatch?.[1] || '', batchCode: cleanBatch, faculty, days }, { batchCode: cleanBatch, timeZone }) : []
  };
}

function arrayBufferToBase64(buf) {
  const bytes = new Uint8Array(buf);
  let binary = '';
  const chunk = 0x8000;
  for (let i = 0; i < bytes.length; i += chunk) {
    binary += String.fromCharCode(...bytes.subarray(i, i + chunk));
  }
  return btoa(binary);
}

/** Extract printable text runs from uncompressed PDF streams as an offline fallback. */
export function extractRoughPdfText(buf) {
  const raw = new TextDecoder('latin1').decode(new Uint8Array(buf));
  const matches = raw.match(/\(([^()\\]{2,120})\)/g) || [];
  return matches.map(s => s.slice(1, -1)).join(' ');
}

async function inflatePdfStream(bytes) {
  if (typeof DecompressionStream !== 'undefined') {
    const ds = new DecompressionStream('deflate');
    const w = ds.writable.getWriter();
    const readP = new Response(ds.readable).arrayBuffer();
    const writeP = w.write(bytes).then(() => w.close()).catch(() => {});
    const [, out] = await Promise.all([writeP, readP]);
    return new TextDecoder('latin1').decode(new Uint8Array(out));
  }
  return '';
}

async function decodePdfStreams(buf) {
  const bytes = new Uint8Array(buf);
  const raw = new TextDecoder('latin1').decode(bytes);
  const out = [];
  const re = /stream\r?\n/g;
  let m;
  while ((m = re.exec(raw)) !== null) {
    const start = m.index + m[0].length;
    const endIdx = raw.indexOf('endstream', start);
    if (endIdx < 0) break;
    let end = endIdx;
    if (bytes[end - 1] === 10) end--;
    if (bytes[end - 1] === 13) end--;
    const slice = bytes.subarray(start, end);
    try {
      const dec = await inflatePdfStream(slice);
      out.push(dec || raw.slice(start, end));
    } catch {
      out.push(raw.slice(start, end));
    }
  }
  return out;
}

function parseToUnicodeCMap(streams) {
  const cmap = {};
  for (const st of streams) {
    if (!st.includes('begincmap')) continue;
    for (const b of st.matchAll(/beginbfchar([\s\S]*?)endbfchar/g)) {
      for (const l of b[1].matchAll(/<([0-9a-fA-F]+)>\s*<([0-9a-fA-F]+)>/g)) {
        const k = parseInt(l[1], 16);
        const u = l[2];
        cmap[k] = String.fromCharCode(parseInt(u.slice(-4), 16));
      }
    }
    for (const b of st.matchAll(/beginbfrange([\s\S]*?)endbfrange/g)) {
      for (const l of b[1].matchAll(/<([0-9a-fA-F]+)>\s*<([0-9a-fA-F]+)>\s*<([0-9a-fA-F]+)>/g)) {
        const a = parseInt(l[1], 16), z = parseInt(l[2], 16);
        let d = parseInt(l[3], 16);
        for (let k = a; k <= z; k++, d++) cmap[k] = String.fromCharCode(d);
      }
    }
  }
  return cmap;
}

function extractPdfCells(streams, cmap) {
  const chars = [];
  const hasCMap = Object.keys(cmap).length > 0;
  for (const p of streams) {
    if (p.includes('begincmap') || !p.includes('Tj') && !p.includes('TJ')) continue;
    const toks = p.matchAll(/([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+Tm|([+-]?[\d.]+)\s+([+-]?[\d.]+)\s+Td|<([0-9a-fA-F]+)>\s*Tj|\(([^()\\]*(?:\\.[^()\\]*)*)\)\s*Tj/g);
    let x = 0, y = 0, lx = 0, ly = 0;
    for (const t of toks) {
      if (t[5] !== undefined) { x = lx = parseFloat(t[5]); y = ly = parseFloat(t[6]); }
      else if (t[7] !== undefined) { lx += parseFloat(t[7]); ly += parseFloat(t[8]); x = lx; y = ly; }
      else if (t[9] !== undefined && hasCMap) {
        const h = t[9];
        for (let i = 0; i < h.length; i += 4) {
          const ch = cmap[parseInt(h.slice(i, i + 4), 16)] || '';
          if (ch) chars.push({ x: x + (i / 4) * 5, y, ch });
        }
      } else if (t[10] !== undefined) {
        const str = t[10].replace(/\\([()\\])/g, '$1');
        for (let i = 0; i < str.length; i++) chars.push({ x: x + i * 5, y, ch: str[i] });
      }
    }
  }
  chars.sort((a, b) => Math.abs(a.y - b.y) < 4 ? a.x - b.x : a.y - b.y);
  const cells = [];
  let cur = null;
  for (const c of chars) {
    const gap = cur ? (c.x - cur.lastX) : 0;
    if (!cur || Math.abs(c.y - cur.y) >= 4 || gap > 13.5) {
      if (cur && cur.txt.trim()) cells.push({ x: cur.x, y: cur.y, txt: cur.txt.trim() });
      cur = { x: c.x, y: c.y, lastX: c.x, txt: c.ch };
    } else {
      cur.txt += c.ch;
      cur.lastX = c.x;
    }
  }
  if (cur && cur.txt.trim()) cells.push({ x: cur.x, y: cur.y, txt: cur.txt.trim() });
  return { cells, chars };
}

/** 2D coordinate grid parser: locates batch row, upper Day+Date row, and upper Time header row. */
export async function extractPdfGridTimetable(buf, { batchCode = 'FR05', timeZone = 'Asia/Kolkata' } = {}) {
  const streams = await decodePdfStreams(buf);
  const cmap = parseToUnicodeCMap(streams);
  const { cells, chars } = extractPdfCells(streams, cmap);
  if (!cells.length) return null;

  const cleanBatch = String(batchCode || 'FR05').trim().toUpperCase().slice(0, 30) || 'FR05';
  const availableBatches = extractBatchesFromText(cells.map(c => c.txt).join(' '));
  const batchCell = cells.find(c => c.txt.toUpperCase() === cleanBatch)
    || cells.find(c => new RegExp(`^${cleanBatch.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\b`, 'i').test(c.txt));
  if (!batchCell) return null;

  const dayCells = cells
    .filter(c => /^(Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday)$/i.test(c.txt))
    .sort((a, b) => a.x - b.x);
  if (!dayCells.length) return null;

  const dayCols = dayCells.map((d, idx) => {
    const prevX = idx > 0 ? dayCells[idx - 1].x : -Infinity;
    const nextX = idx + 1 < dayCells.length ? dayCells[idx + 1].x : Infinity;
    const dow = DAY_NAMES.findIndex(n => n.toLowerCase() === d.txt.toLowerCase());
    const dateCandidates = cells.filter(c => Math.abs(c.y - d.y) < 35 && /\d{2}-\d{2}-\d{4}/.test(c.txt));
    dateCandidates.sort((a, b) => Math.abs(a.x - d.x) - Math.abs(b.x - d.x));
    const dateCell = dateCandidates[0];
    let isoDate = '';
    if (dateCell) {
      const dm = /(\d{2})-(\d{2})-(\d{4})/.exec(dateCell.txt);
      if (dm) isoDate = `${dm[3]}-${dm[2]}-${dm[1]}`;
    }
    return { dow, dayName: DAY_NAMES[dow], minX: (prevX + d.x) / 2, maxX: (d.x + nextX) / 2, date: isoDate };
  });

  // Find nearest "Batch" header row above batchCell to locate the upper time header band
  const batchHeaders = cells.filter(c => /^Batch$/i.test(c.txt) && c.y < batchCell.y).sort((a, b) => b.y - a.y);
  const headerY = batchHeaders[0]?.y ?? (batchCell.y - 115);
  const timeChars = chars.filter(c => Math.abs(c.y - headerY) <= 28 && c.x > batchCell.x + 30);

  // Extract faculty legend from bottom rows
  const faculty = {};
  const fullText = cells.map(c => c.txt).join(' ');
  const legendRe = /\b([PCMB]\d{1,2})\s*-\s*([A-Z][A-Z\s.]{2,32}?)(?=\s+F-\d+|\s+[PCMB]\d{1,2}\s*-|$)/gi;
  let lm;
  while ((lm = legendRe.exec(fullText)) !== null) faculty[lm[1].toUpperCase()] = lm[2].trim();

  const weekMatch = /W\.e\.f\s*[:\-]\s*([0-9\/\-]+\s*to\s*[0-9\/\-]+)/i.exec(fullText);
  const branchMatch = /Branch\s*Name\s*[:\-]\s*([A-Za-z0-9\s]+?)(?=\s+W\.e\.f|$)/i.exec(fullText);

  // Read every cell on target batch's row (to the right of batch label)
  const rowCells = cells.filter(c => Math.abs(c.y - batchCell.y) <= 8 && c.x > batchCell.x + 25).sort((a, b) => a.x - b.x);
  const eveningMarker = cells.find(c => /Evening\s+Batches/i.test(c.txt));
  const isEveningSection = !!(eveningMarker && batchCell.y > eveningMarker.y);

  const byDow = new Map();
  for (const rc of rowCells) {
    const codeMatch = /^([PCMB]\d{1,2}|AIATS[-\w\s()]*)$/i.exec(rc.txt);
    if (!codeMatch) continue;
    const dayCol = dayCols.find(dc => rc.x >= dc.minX && rc.x <= dc.maxX);
    if (!dayCol || dayCol.dow < 0) continue;

    // Match upper time column directly from header characters in [rc.x - 14, rc.x + 28]
    const colTimeTokens = timeChars
      .filter(tc => tc.x >= rc.x - 14 && tc.x <= rc.x + 28)
      .sort((a, b) => Math.abs(a.y - b.y) < 4 ? a.x - b.x : a.y - b.y)
      .map(tc => tc.ch)
      .join('');
    const tm = /(\d{1,2}\s*:\s*\d{2})\s*[-–]\s*(\d{1,2}\s*:\s*\d{2})/.exec(colTimeTokens);
    if (!tm) continue;

    const isSun = dayCol.dow === 0;
    const startRaw = tm[1].replace(/\s+/g, '');
    const endRaw = tm[2].replace(/\s+/g, '');
    const startH = Number(startRaw.split(':')[0]);
    const inferPm = isSun ? (startH >= 1 && startH <= 6) : (isEveningSection ? (startH >= 1 && startH <= 11) : (startH >= 1 && startH <= 7));
    const start = normalizePdfSlotTime(startRaw, inferPm);
    let end = normalizePdfSlotTime(endRaw, inferPm);
    if (timeMinute(end) <= timeMinute(start)) end = normalizePdfSlotTime(endRaw, true);
    if (!start || !end || timeMinute(end) <= timeMinute(start)) continue;

    if (!byDow.has(dayCol.dow)) byDow.set(dayCol.dow, { dayOfWeek: dayCol.dow, dayName: dayCol.dayName, date: dayCol.date, slots: [] });
    byDow.get(dayCol.dow).slots.push({ start, end, code: codeMatch[1].trim() });
  }

  const today = dayKey();
  const allDays = [...byDow.values()];
  const upcomingDays = allDays.filter(d => !d.date || d.date >= today);
  const days = upcomingDays.length ? upcomingDays : allDays.map(d => ({ ...d, date: today }));
  if (!days.length) return null;
  const schedules = parseTimetableJSON({
    weekLabel: weekMatch ? weekMatch[1].trim() : '',
    branch: branchMatch ? branchMatch[1].trim() : '',
    batchCode: cleanBatch,
    faculty,
    days
  }, { batchCode: cleanBatch, timeZone });

  return {
    meta: {
      weekLabel: weekMatch ? weekMatch[1].trim() : '',
      branch: branchMatch ? branchMatch[1].trim() : '',
      batchCode: cleanBatch,
      availableBatches: availableBatches.length ? availableBatches : [cleanBatch]
    },
    schedules,
    usedAI: false,
    warning: ''
  };
}

/** Parse an uploaded PDF File into previewable weekly Tuition schedules for batchCode. */
export async function importTimetablePdf({ file, batchCode = 'FR05', timeZone = 'Asia/Kolkata', aiCaller, localKey = '', model = DEFAULT_AI_MODEL }) {
  if (!file) throw new Error('Choose a timetable PDF file.');
  if (file.size > 10 * 1024 * 1024) throw new Error('PDF file must be under 10 MB.');
  const buf = await file.arrayBuffer();
  const pdfBase64 = arrayBufferToBase64(buf);
  const cleanBatch = String(batchCode || 'FR05').trim().toUpperCase().slice(0, 30) || 'FR05';

  // Job 1 & 2: Exact 2D PDF coordinate grid extraction (matches batch row to upper Time & Day/Date rows)
  try {
    const gridResult = await extractPdfGridTimetable(buf, { batchCode: cleanBatch, timeZone });
    if (gridResult?.schedules?.length) return gridResult;
  } catch {}

  let parsed = null;
  let usedAI = false;
  let warning = '';

  if (localKey) {
    try {
      parsed = await generateDirectAI({
        kind: 'extractTimetable',
        input: { batchCode: cleanBatch, pdfBase64, note: `Extract weekly schedule for batch ${cleanBatch}` },
        key: localKey,
        model: model || DEFAULT_AI_MODEL
      });
      usedAI = true;
    } catch (e) {
      warning = e.message;
    }
  } else if (aiCaller) {
    try {
      parsed = await aiCaller('extractTimetable', { batchCode: cleanBatch, pdfBase64, note: `Extract weekly schedule for batch ${cleanBatch}` });
      usedAI = true;
    } catch (e) {
      warning = e.message;
    }
  }

  const textBatches = extractBatchesFromText(extractRoughPdfText(buf));

  if (!parsed) {
    const text = extractRoughPdfText(buf);
    const offline = parseOfflineTimetableText(text, { batchCode: cleanBatch, timeZone });
    return {
      meta: { weekLabel: offline.weekLabel, branch: offline.branch, batchCode: offline.batchCode, availableBatches: offline.availableBatches },
      schedules: offline.schedules,
      usedAI: false,
      warning: warning || 'Parsed offline from PDF text. Review times before saving.'
    };
  }

  const aiBatches = Array.isArray(parsed.availableBatches) ? parsed.availableBatches.map(b => String(b || '').trim().toUpperCase()).filter(Boolean) : [];
  const availableBatches = [...new Set([cleanBatch, ...aiBatches, ...textBatches])];
  const schedules = parseTimetableJSON(parsed, { batchCode: cleanBatch, timeZone });
  return {
    meta: { weekLabel: parsed.weekLabel || '', branch: parsed.branch || '', batchCode: cleanBatch, availableBatches },
    schedules,
    usedAI,
    warning
  };
}

/** Replace only previous PDF-imported timetable records while preserving manual schedules. */
export function replacePdfTimetableRecords(records, newSchedules) {
  const removeIds = Object.values(records || {})
    .filter(r => r.type === 'schedule' && r.source === 'pdf-timetable' && !r.deleted)
    .map(r => r.id);
  return { removeIds, upsert: [...newSchedules] };
}
