import test from 'node:test';
import assert from 'node:assert/strict';
import {
  JEE_SYLLABUS_CATALOG,
  defaultSyllabusState,
  getMergedChapters,
  chapterProgress,
  computeSyllabusStats,
  toggleSyllabusLeaf,
  setChapterStatus,
  addCustomSyllabusItem,
  logLectureCoverage,
  buildBacklogTaskSync,
  buildLocalWeeklyStudyPlan
} from '../shared/jee-syllabus.js';
import { buildLeaderboardData, pickSpotlightUsers, leaderboardHTML } from '../shared/leaderboard-ui.js';
import { photoStampJournalHTML, studyDayQuote, addPhotoStamp, getDayPhotoStamps, removePhotoStamp, todayStampKey } from '../shared/stamps-ui.js';
import { mergeLeaderboardEntries, publishAndFetchGlobalLeaderboard } from '../shared/global-leaderboard-service.js';
import { BG_PRESETS, getBgState, setBgPreset, setBgDim, wallpaperPickerHTML } from '../shared/bg-wallpaper.js';
import { loadToolsState, saveToolsState, daysUntilExam, defaultToolsState } from '../shared/todo-ai-ui.js';
import { generateJeeTestPaper, evaluateJeeTest } from '../shared/jee-question-bank.js';
import { extractBatchesFromText, parseOfflineTimetableText } from '../shared/timetable-pdf.js';

test('JEE syllabus catalog separates Binomial, P&C, Sequences & Series and gives every chapter >=10 subtopics', () => {
  assert.ok(JEE_SYLLABUS_CATALOG.length >= 60);
  assert.ok(JEE_SYLLABUS_CATALOG.some(c => c.id === 'm11_pnc'));
  assert.ok(JEE_SYLLABUS_CATALOG.some(c => c.id === 'm11_binom'));
  assert.ok(JEE_SYLLABUS_CATALOG.some(c => c.id === 'm11_seq'));
  for (const ch of JEE_SYLLABUS_CATALOG) {
    const subCount = ch.topics.reduce((n, t) => n + t.subtopics.length, 0);
    assert.ok(subCount >= 12, `Chapter ${ch.title} only has ${subCount} subtopics`);
    for (const t of ch.topics) {
      assert.ok(t.subtopics.length >= 10, `Topic ${t.title} in ${ch.title} only has ${t.subtopics.length} subtopics`);
    }
  }
});

test('syllabus completion, backlog auto To-Do sync, custom chapters/topics/subtopics, and lecture logs', () => {
  let st = defaultSyllabusState();
  const ch = JEE_SYLLABUS_CATALOG[0];

  // Add custom chapter + topic + subtopic
  const addedCh = addCustomSyllabusItem(st, { kind: 'chapter', classLevel: 11, subject: 'Physics', title: 'Custom Error Practice' });
  st = addedCh.state;
  const addedTop = addCustomSyllabusItem(st, { kind: 'topic', chapterId: addedCh.id, title: 'Custom Topic' });
  st = addedTop.state;
  const addedSub = addCustomSyllabusItem(st, { kind: 'subtopic', chapterId: addedCh.id, topicId: addedTop.id, title: 'Custom Subtopic' });
  st = addedSub.state;
  const merged = getMergedChapters(st);
  const customCh = merged.find(c => c.id === addedCh.id);
  assert.equal(customCh.topics[0].subtopics[0].title, 'Custom Subtopic');

  // Toggle leaf topic -> running, complete chapter -> 100%
  const leafId = ch.topics[0].subtopics[0].id;
  st = toggleSyllabusLeaf(st, leafId, ch);
  assert.equal(chapterProgress(ch, st).status, 'running');

  // Log lecture coverage + note
  st = logLectureCoverage(st, { chapterId: ch.id, coveredIds: [ch.topics[0].subtopics[1].id], note: 'Covered examples' });
  assert.equal(st.lectureLogs.length, 1);
  assert.equal(st.lectureLogs[0].note, 'Covered examples');

  // Mark Backlog & auto-generate To-Do task
  st = setChapterStatus(st, ch.id, 'backlog', ch);
  const backlogTask = buildBacklogTaskSync(ch, true);
  assert.equal(backlogTask.type, 'task');
  assert.equal(backlogTask.priority, 3);
  assert.match(backlogTask.title, /Backlog/);
  assert.equal(buildBacklogTaskSync(ch, false).deleted, true);

  // Mark chapter completed checks all topics
  st = setChapterStatus(st, ch.id, 'completed', ch);
  assert.equal(chapterProgress(ch, st).percent, 100);
  const stats = computeSyllabusStats(st);
  assert.ok(stats.completedChapters >= 1);

  // Weekly plan builder uses backlog/running chapters cleanly
  const plan = buildLocalWeeklyStudyPlan(st, { focusMode: 'backlog', dailyHours: 2, startHour: '18:00', blockMinutes: 60 });
  assert.ok(plan.tasks.length >= 7);
  assert.ok(plan.blocks.length >= 7);

  // Precision targeting + lighter load on heavy class days + spaced revision suggestions
  const todayDow = new Date().getDay();
  const precise = buildLocalWeeklyStudyPlan(st, {
    classFilter: '11',
    subjectFilter: 'Maths',
    chapterId: 'm11_binom',
    topicId: 'm11_binom_t1',
    dailyHours: 4,
    startHour: '16:00',
    blockMinutes: 60,
    includeRevision: true,
    schedules: [{ id: 't1', type: 'schedule', enabled: true, days: [todayDow], blocks: [{ start: '15:30', end: '19:30', isBreak: false }] }]
  });
  assert.match(precise.blocks[0].title, /Binomial Theorem/);
  assert.match(precise.blocks[0].title, /Class day · Light load/);
  assert.ok(precise.blocks.some(b => /\[Revision\]/.test(b.title)));
  assert.ok(precise.blocks[0].time >= '19:30');
  // Strict single-chapter guarantee: every block & task must be Binomial Theorem only
  assert.ok(precise.blocks.every(b => /Binomial Theorem/.test(b.title)));
  assert.ok(precise.tasks.every(t => /Binomial Theorem/.test(t.title)));
});

test('extractBatchesFromText and parseOfflineTimetableText isolate strictly the requested batch row', () => {
  const sample = `
    Branch Name : Ambavadi W.e.f : 30/11/26 to 06/12/26
    FS05 M1 C1 P1 M1 C1 P1
    FR05 C3 P2 M2 P3 P3 C3
    FR04 P1 M1 C1 P1 M1 C1
    M2-PANKAJ KANANI C3-RAHUL MAHESHWARI P3-HITESH SIR
  `;
  const batches = extractBatchesFromText(sample);
  assert.deepEqual(batches.sort(), ['FR04', 'FR05', 'FS05']);
  const parsed = parseOfflineTimetableText(sample, { batchCode: 'FR05' });
  assert.equal(parsed.batchCode, 'FR05');
  assert.deepEqual(parsed.availableBatches.sort(), ['FR04', 'FR05', 'FS05']);
  // Ensure M1/C1/P1 from FS05/FR04 do NOT leak into FR05
  const allTags = parsed.schedules.flatMap(s => s.blocks.map(b => b.tag));
  assert.ok(allTags.some(t => /Rahul Maheshwari|Hitesh Sir|Pankaj Kanani|P2/i.test(t)));
  assert.equal(allTags.some(t => /\b(M1|P1|C1)\b/.test(t)), false);
});

test('buildLeaderboardData ranks top study apps, distraction apps, and calculates focus share', () => {
  const now = Date.now();
  const records = {
    s1: { id: 's1', type: 'session', mode: 'focus', durationMs: 3600000, endedAt: now, device: 'Phone' },
    a1: { id: 'a1', type: 'activity', source: 'browser', app: 'khanacademy.org', label: 'Khan Academy', category: 'study', durationMs: 1800000, startedAt: now },
    a2: { id: 'a2', type: 'activity', source: 'android', app: 'com.instagram.android', label: 'Instagram', category: 'distraction', durationMs: 900000, startedAt: now }
  };
  const lb = buildLeaderboardData(records, 7);
  assert.equal(lb.topStudy[0].name, 'Khan Academy');
  assert.equal(lb.topDistract[0].name, 'Instagram');
  assert.ok(lb.focusScore > 80);
  assert.equal(lb.rankBadge, 'Grandmaster Focus');
});

test('todo-ai-ui tools state resets daily DPP/PYQ counts across days and computes exam countdown', () => {
  const mem = new Map();
  const mockStorage = { getItem: k => mem.get(k) ?? null, setItem: (k, v) => mem.set(k, String(v)) };
  const st = defaultToolsState();
  saveToolsState({ ...st, dppDay: '2020-01-01', dppSolved: 25, pyqSolved: 15, mocks: [{ id: 'm1', score: 210, outOf: 300 }] }, mockStorage);
  const loaded = loadToolsState(mockStorage);
  assert.equal(loaded.dppSolved, 0);
  assert.equal(loaded.pyqSolved, 0);
  assert.equal(loaded.mocks.length, 1);
  assert.equal(daysUntilExam('bad-date'), null);
  assert.ok(typeof daysUntilExam('2028-01-22') === 'number');
});

test('generateJeeTestPaper and evaluateJeeTest build MCQ + Integer sections and compute AIR/weak areas', () => {
  const paper = generateJeeTestPaper({
    mode: 'main',
    subjects: ['Physics', 'Chemistry', 'Maths'],
    totalQuestions: 15,
    durationMinutes: 45,
    mix: { pyq: 25, ref: 30, concept: 15, new: 30 }
  });
  assert.equal(paper.questions.length, 15);
  assert.ok(paper.questions.some(q => q.qType === 'mcq'));
  assert.ok(paper.questions.some(q => q.qType === 'integer'));
  const responses = {};
  const first = paper.questions[0];
  responses[first.id] = { value: first.qType === 'integer' ? first.answerValue : first.answerIndex };
  const res = evaluateJeeTest(paper, responses);
  assert.equal(res.correct, 1);
  assert.equal(res.score, 4);
  assert.ok(res.estAir >= 1);
  assert.ok(res.recommendations.length >= 1);
});

test('pickSpotlightUsers & leaderboardHTML display only Most Time Focused and Most Distracted people', () => {
  const users = [
    { name: 'Aarav', totalMinutes: 1200, distractMinutes: 40, streak: 9, focusScore: 97 },
    { name: 'Rohan', totalMinutes: 300, distractMinutes: 260, streak: 2, focusScore: 54 },
    { name: 'Mira', totalMinutes: 600, distractMinutes: 10, streak: 5, focusScore: 98, isSelf: true }
  ];
  const spot = pickSpotlightUsers(users);
  assert.equal(spot.mostFocused.name, 'Aarav');
  assert.equal(spot.mostDistracted.name, 'Rohan');
  const html = leaderboardHTML({}, 7, users);
  assert.ok(html.includes('MOST TIME FOCUSED'));
  assert.ok(html.includes('MOST DISTRACTED'));
  assert.ok(html.includes('Aarav'));
  assert.ok(html.includes('Rohan'));
  assert.ok(!html.includes('Mira'));
});

test('photoStampJournalHTML & storage manage photo study stamps, quote, and certified seal', () => {
  const day = todayStampKey();
  const mem = new Map();
  globalThis.localStorage = { getItem: k => mem.get(k) ?? null, setItem: (k, v) => mem.set(k, String(v)), removeItem: k => mem.delete(k) };
  assert.equal(addPhotoStamp('2020-01-01', { dataUrl: 'data:image/jpeg;base64,abc', durationMs: 3600000 }), null);
  const added = addPhotoStamp(day, { dataUrl: 'data:image/jpeg;base64,abc', durationMs: 3600000 });
  assert.ok(added && getDayPhotoStamps(day).length === 1);
  const html = photoStampJournalHTML(451, day, 60);
  assert.ok(html.includes('Studied that day'));
  assert.ok(html.includes('7h 31m'));
  assert.ok(html.includes('REAURA'));
  assert.ok(html.includes('CERTIFIED'));
  assert.ok(studyDayQuote(7.5 * 3600000, 1).includes('A long, deep stretch.'));
  removePhotoStamp(day, added.id);
  assert.equal(getDayPhotoStamps(day).length, 0);
});

test('non-Google global leaderboard merges ntfy.sh + textdb.dev records cleanly without Firebase', async () => {
  const merged = mergeLeaderboardEntries([
    [{ uid: 'u1', name: 'Aarav', totalMinutes: 100, distractMinutes: 15, updatedAt: 1000 }],
    [{ uid: 'u1', name: 'Aarav', totalMinutes: 140, distractMinutes: 15, updatedAt: 2000 }, { uid: 'u2', name: 'Rohan', totalMinutes: 60, distractMinutes: 90, updatedAt: 1500 }]
  ], 'u1', 2500);
  assert.equal(merged.length, 2);
  assert.equal(merged[0].totalMinutes, 140);
  assert.equal(merged[0].isSelf, true);

  let postedNtfy = 0, postedTextDb = 0;
  const mockFetch = async (url, opts = {}) => {
    if (url.startsWith('https://ntfy.sh/') && opts.method === 'POST') { postedNtfy++; return { ok: true, text: async () => '' }; }
    if (url.startsWith('https://textdb.dev/') && opts.method === 'POST') { postedTextDb++; return { ok: true, text: async () => '' }; }
    if (url.startsWith('https://textdb.dev/')) return { ok: true, text: async () => JSON.stringify([{ uid: 'ext1', name: 'Kavya', totalMinutes: 500, distractMinutes: 5, focusScore: 99, streak: 12, updatedAt: Date.now() }]) };
    if (url.includes('/json?poll=1')) return { ok: true, text: async () => JSON.stringify({ event: 'message', message: JSON.stringify({ uid: 'ext2', name: 'Dev', totalMinutes: 120, distractMinutes: 80, focusScore: 60, streak: 2, updatedAt: Date.now() }) }) };
    return { ok: false, text: async () => '' };
  };
  const res = await publishAndFetchGlobalLeaderboard({ uid: 'me1', name: 'Dhyan', totalMinutes: 300, distractMinutes: 10, weekMinutes: 200, streak: 5, focusScore: 97 }, mockFetch);
  assert.equal(res.synced, true);
  assert.equal(res.provider, 'ntfy.sh + textdb.dev');
  assert.equal(postedNtfy, 1);
  assert.equal(postedTextDb, 1);
  assert.equal(res.users.length, 3);
  assert.equal(res.users[0].name, 'Kavya');
});

test('bg-wallpaper manages default presets, custom background dim, and picker HTML', () => {
  const mem = new Map();
  globalThis.localStorage = { getItem: k => mem.get(k) ?? null, setItem: (k, v) => mem.set(k, String(v)), removeItem: k => mem.delete(k) };
  assert.ok(BG_PRESETS.some(p => p.id === 'titanium'));
  assert.ok(BG_PRESETS.some(p => p.id === 'liquid'));
  setBgPreset('titanium');
  assert.equal(setBgDim(60), 60);
  const st = getBgState();
  assert.equal(st.preset, 'titanium');
  assert.equal(st.dim, 60);
  const html = wallpaperPickerHTML();
  assert.ok(html.includes('Black Titanium'));
  assert.ok(html.includes('Obsidian Liquid'));
  assert.ok(html.includes('+ Custom Photo'));
});
