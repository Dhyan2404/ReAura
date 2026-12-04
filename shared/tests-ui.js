import { escapeHTML as esc, dayKey, uid } from './core.js';
import { getMergedChapters, loadSyllabusState } from './jee-syllabus.js';
import { SUBJECT_BRANCHES, chapterBranch, generateJeeTestPaper, evaluateJeeTest, renderDiagramSVG } from './jee-question-bank.js';

const OWNER_EMAIL = 'dhyan20190@gmail.com';
const TESTS_STORAGE_KEY = 'regain.testLab.v1';

const LANG_TEXT = {
  en: { saveNext: 'Save & Next', markReview: 'Mark for Review & Next', clear: 'Clear Response', submit: 'Submit Test', secA: 'Section A · MCQ', secB: 'Section B · Integer' },
  hi: { saveNext: 'सहेजें और आगे बढ़ें', markReview: 'समीक्षा के लिए चिह्नित करें', clear: 'उत्तर साफ़ करें', submit: 'टेस्ट सबमिट करें', secA: 'अनुभाग A · MCQ', secB: 'अनुभाग B · पूर्णांक' },
  gu: { saveNext: 'સાચવો અને આગળ વધો', markReview: 'સમીક્ષા માટે ચિહ્નિત કરો', clear: 'જવાબ સાફ કરો', submit: 'ટેસ્ટ સબમિટ કરો', secA: 'વિભાગ A · MCQ', secB: 'વિભાગ B · પૂર્ણાંક' }
};

export function formatMathHTML(text) {
  let s = esc(String(text || ''));
  s = s.replace(/\$\$([^$]+)\$\$/g, '<span class="math-block">$1</span>');
  s = s.replace(/\$([^$]+)\$/g, '<code class="math-inline">$1</code>');
  s = s.replace(/\\frac\{([^}]+)\}\{([^}]+)\}/g, '($1)/($2)');
  s = s.replace(/\\text\{([^}]+)\}/g, '$1');
  s = s.replace(/\\implies/g, '⇒').replace(/\\times/g, '×').replace(/\\cdot/g, '·').replace(/\\Delta/g, 'Δ').replace(/\\mu/g, 'μ').replace(/\\Omega/g, 'Ω');
  return s;
}

function loadLabState() {
  try {
    const raw = JSON.parse(localStorage.getItem(TESTS_STORAGE_KEY) || '{}');
    return {
      attempts: Array.isArray(raw.attempts) ? raw.attempts : [],
      globalTests: Array.isArray(raw.globalTests) ? raw.globalTests : [],
      leaderboards: raw.leaderboards && typeof raw.leaderboards === 'object' ? raw.leaderboards : {}
    };
  } catch {
    return { attempts: [], globalTests: [], leaderboards: {} };
  }
}

function saveLabState(st) {
  try { localStorage.setItem(TESTS_STORAGE_KEY, JSON.stringify(st)); } catch {}
  return st;
}

export function createTestsUI({
  getUserEmail = () => '',
  getUserName = () => 'Student',
  getShowChapterTag = () => true,
  putRecord,
  render,
  toast
}) {
  let lab = loadLabState();
  let subTab = 'lab'; // 'lab' | 'global' | 'analytics'
  let activePaper = null;
  let activeResponses = {}; // qId -> { value, marked, visited }
  let activeQIdx = 0;
  let activeSubFilter = 'All';
  let activeSecFilter = 'all'; // 'all' | 'mcq' | 'integer'
  let timeLeftSec = 0;
  let ticker = null;
  let lastResult = null;
  let switchWarnings = 0;
  let ownerDraftPaper = null;
  let ownerSelectedQIds = new Set();
  let ownerDraftTitle = '';

  function onProctorSwitch() {
    if (!activePaper) return;
    switchWarnings++;
    if (switchWarnings >= 3) {
      toast('Test auto-submitted due to 3 app/tab switches (NTA Proctor Lock).');
      submitActiveTest();
    } else {
      toast(`Warning ${switchWarnings}/3: Switching apps, tabs, or split-screen is not allowed during an active NTA test!`);
      render();
    }
  }
  if (typeof document !== 'undefined') {
    document.addEventListener('visibilitychange', () => { if (document.hidden && activePaper) onProctorSwitch(); });
    document.addEventListener('contextmenu', e => { if (activePaper) e.preventDefault(); });
    document.addEventListener('copy', e => { if (activePaper) e.preventDefault(); });
    document.addEventListener('keydown', e => {
      if (!activePaper) return;
      if (e.key === 'PrintScreen' || (e.ctrlKey && (e.key === 'p' || e.key === 'P' || e.key === 's' || e.key === 'S'))) {
        e.preventDefault();
        toast('Screenshots and printing are disabled during an active NTA test.');
      }
    });
  }

  // Test Lab builder state (multi-select subjects, multi-select branches, 10+ syllabus subtopics)
  let selMode = 'main';
  let selClass = 'all';
  let selSubjects = new Set(['Physics', 'Chemistry', 'Maths']);
  let selBranches = new Set(); // empty => all branches of selected subjects
  let selChapters = new Set(); // empty => all in filter
  let selSubtopics = new Set(); // empty => all syllabus subtopics selected (default!)
  let expandedChapterId = '';
  let selCount = 30;
  let selDuration = 60;
  let selDiff = 'main';
  let selLang = 'en';
  let mix = { pyq: 25, ref: 30, concept: 15, new: 30 };

  const isOwner = () => String(getUserEmail() || '').toLowerCase() === OWNER_EMAIL;

  function stopTicker() {
    if (ticker) { clearInterval(ticker); ticker = null; }
  }

  function startTest(paper) {
    stopTicker();
    activePaper = paper;
    activeResponses = {};
    activeQIdx = 0;
    activeSubFilter = paper.subjects?.[0] || 'Chemistry';
    activeSecFilter = 'all';
    lastResult = null;
    switchWarnings = 0;
    try { document.documentElement?.requestFullscreen?.().catch?.(() => {}); } catch {}
    timeLeftSec = (paper.durationMinutes || 60) * 60;
    if (paper.questions[0]) activeResponses[paper.questions[0].id] = { visited: true };
    ticker = setInterval(() => {
      if (!activePaper) return stopTicker();
      timeLeftSec--;
      const el = document.getElementById('nta-timer-digits');
      if (el) {
        const h = Math.floor(timeLeftSec / 3600);
        const m = Math.floor((timeLeftSec % 3600) / 60);
        const s = timeLeftSec % 60;
        el.textContent = `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
      }
      if (timeLeftSec <= 0) submitActiveTest();
    }, 1000);
    render();
  }

  function submitActiveTest() {
    if (!activePaper) return;
    stopTicker();
    const result = evaluateJeeTest(activePaper, activeResponses);
    const attempt = {
      id: 'att_' + uid().slice(0, 8),
      testId: activePaper.id,
      title: activePaper.title,
      mode: activePaper.mode,
      date: dayKey(),
      at: Date.now(),
      ...result
    };
    lab = saveLabState({ ...lab, attempts: [attempt, ...lab.attempts].slice(0, 50) });

    // Record to Global Leaderboard if this is a Global Owner Test
    if (activePaper.isGlobal) {
      const board = [...(lab.leaderboards[activePaper.id] || [])];
      const entry = { name: getUserName() || 'Student', email: getUserEmail() || 'local', score: result.score, maxScore: result.maxScore, accuracy: result.accuracy, at: Date.now() };
      const idx = board.findIndex(b => b.email === entry.email && b.name === entry.name);
      if (idx >= 0) board[idx] = entry; else board.push(entry);
      board.sort((a, b) => b.score - a.score || b.accuracy - a.accuracy);
      lab = saveLabState({ ...lab, leaderboards: { ...lab.leaderboards, [activePaper.id]: board } });
    }

    lastResult = attempt;
    activePaper = null;
    subTab = 'analytics';
    render();
    toast(`Test submitted! Score: ${result.score}/${result.maxScore}`);
  }

  function buildPaperFromUI(titleOverride = '', isGlobal = false) {
    const subjects = selSubjects.size ? [...selSubjects] : ['Physics', 'Chemistry', 'Maths'];
    const syl = loadSyllabusState();
    const allCh = getMergedChapters(syl).filter(c =>
      subjects.includes(c.subject) &&
      (selClass === 'all' || String(c.classLevel) === selClass) &&
      (!selBranches.size || selBranches.has(chapterBranch(c)))
    );
    const chosenChIds = selChapters.size ? [...selChapters] : allCh.map(c => c.id);
    const subLabel = subjects.length === 3 ? 'PCM' : subjects.join(' + ');
    const title = titleOverride || `${selMode === 'advanced' ? 'JEE Adv' : 'JEE Main'} · ${subLabel} (${selCount}Q)`;
    const paper = generateJeeTestPaper({
      title,
      mode: selMode,
      subjects,
      classFilter: selClass,
      chapterIds: chosenChIds,
      subtopicIds: [...selSubtopics],
      totalQuestions: selCount,
      durationMinutes: selDuration,
      difficulty: selDiff,
      mix,
      lang: selLang
    });
    paper.isGlobal = isGlobal;
    return paper;
  }

  function paletteStatusClass(q) {
    const r = activeResponses[q.id];
    const hasAns = r && r.value !== undefined && r.value !== null && String(r.value).trim() !== '';
    if (hasAns && r?.marked) return 'nta-ans-mark';
    if (r?.marked) return 'nta-marked';
    if (hasAns) return 'nta-answered';
    if (r?.visited) return 'nta-not-ans';
    return 'nta-not-visit';
  }

  function runnerHTML() {
    const qs = activePaper.questions;
    const filteredIndices = qs
      .map((q, idx) => ({ q, idx }))
      .filter(({ q }) => (activeSubFilter === 'All' || q.subject === activeSubFilter) && (activeSecFilter === 'all' || q.qType === activeSecFilter));
    if (!qs[activeQIdx]) activeQIdx = 0;
    const q = qs[activeQIdx];
    const r = activeResponses[q.id] || {};
    const L = LANG_TEXT[activePaper.lang || 'en'] || LANG_TEXT.en;
    const h = Math.floor(timeLeftSec / 3600), m = Math.floor((timeLeftSec % 3600) / 60), s = timeLeftSec % 60;
    const showMeta = getShowChapterTag();

    return `
      <section class="card">
        <div class="card-header">
          <div>
            <span class="eyebrow">${activePaper.mode === 'advanced' ? 'JEE ADVANCED MODE' : 'JEE MAIN MODE'}</span>
            <h2>${esc(activePaper.title)}</h2>
          </div>
          <div class="inline-row">
            <span class="pill">Proctor Lock · ${switchWarnings}/3</span>
            <strong id="nta-timer-digits" class="pill">${String(h).padStart(2,'0')}:${String(m).padStart(2,'0')}:${String(s).padStart(2,'0')}</strong>
            <button type="button" class="btn danger" data-test-ui="submit-test">${esc(L.submit)}</button>
          </div>
        </div>

        <div class="inline-row" style="justify-content:space-between">
          <div class="segments">${(activePaper.subjects?.length ? activePaper.subjects : ['Chemistry', 'Physics', 'Maths']).map(sub => `<button type="button" class="${activeSubFilter === sub ? 'selected' : ''}" data-test-ui="run-sub" data-val="${esc(sub)}">${esc(sub)}</button>`).join('')}</div>
          <div class="segments">
            <button type="button" class="${activeSecFilter === 'all' ? 'selected' : ''}" data-test-ui="run-sec" data-val="all">All</button>
            <button type="button" class="${activeSecFilter === 'mcq' ? 'selected' : ''}" data-test-ui="run-sec" data-val="mcq">${esc(L.secA)}</button>
            <button type="button" class="${activeSecFilter === 'integer' ? 'selected' : ''}" data-test-ui="run-sec" data-val="integer">${esc(L.secB)}</button>
          </div>
        </div>

        <div class="two-col mt" style="user-select:none">
          <div class="card" style="margin:0">
            <div class="card-header">
              <strong>Question ${activeQIdx + 1} of ${qs.length} · ${q.qType === 'integer' ? 'Numerical / Integer' : 'Single Choice MCQ'} (+${q.marks}/-${q.negative})</strong>
              ${showMeta ? `<span class="pill">${esc(q.chapterTitle)} · ${esc(q.sourceLabel)}</span>` : ''}
            </div>
            <p style="font-size:15px;line-height:1.6">${formatMathHTML(q.stem)}</p>
            ${q.diagram ? renderDiagramSVG(q.diagram) : ''}

            ${q.qType === 'integer'
              ? `<label class="mt">Enter Numerical / Integer Answer<input id="nta-int-input" type="text" inputmode="numeric" value="${esc(r.value ?? '')}" placeholder="Type integer answer"></label>`
              : `<div class="mt" style="display:grid;gap:10px">${q.options.map((opt, oi) => `
                  <button type="button" class="btn ${Number(r.value) === oi ? '' : 'secondary'}" style="justify-content:flex-start;text-align:left" data-test-ui="pick-opt" data-idx="${oi}">
                    <strong>(${String.fromCharCode(65 + oi)})</strong>&nbsp; ${formatMathHTML(opt)}
                  </button>`).join('')}</div>`
            }

            <div class="inline-row mt">
              <button type="button" class="btn" data-test-ui="save-next">${esc(L.saveNext)}</button>
              <button type="button" class="btn secondary" data-test-ui="mark-next">${esc(L.markReview)}</button>
              <button type="button" class="btn ghost" data-test-ui="clear-resp">${esc(L.clear)}</button>
            </div>
          </div>

          <div class="card" style="margin:0">
            <h3>Question Palette</h3>
            <div class="nta-legend muted small">
              <span><i class="nta-dot nta-answered"></i> Answered</span>
              <span><i class="nta-dot nta-not-ans"></i> Not Answered</span>
              <span><i class="nta-dot nta-marked"></i> Marked</span>
              <span><i class="nta-dot nta-not-visit"></i> Not Visited</span>
            </div>
            <div class="nta-palette mt">
              ${(filteredIndices.length ? filteredIndices : qs.map((qq, idx) => ({ q: qq, idx }))).map(({ q: pq, idx }) => `
                <button type="button" class="nta-pal-btn ${paletteStatusClass(pq)} ${idx === activeQIdx ? 'is-cur' : ''}" data-test-ui="jump" data-idx="${idx}">${idx + 1}</button>
              `).join('')}
            </div>
          </div>
        </div>
      </section>
    `;
  }

  function labHTML() {
    const syl = loadSyllabusState();
    const allCh = getMergedChapters(syl);
    const activeSubs = selSubjects.size ? [...selSubjects] : ['Physics', 'Chemistry', 'Maths'];
    const branches = activeSubs.flatMap(s => SUBJECT_BRANCHES[s] || []);
    const visibleChapters = allCh.filter(c =>
      activeSubs.includes(c.subject) &&
      (selClass === 'all' || String(c.classLevel) === selClass) &&
      (!selBranches.size || selBranches.has(chapterBranch(c)))
    );
    const expCh = visibleChapters.find(c => c.id === expandedChapterId) || null;

    return `
      <section class="card">
        <div class="card-header">
          <div><span class="eyebrow">JEE TEST LAB</span><h2>Create Custom Practice or Mock Test</h2></div>
          <span class="pill">20,000+ Parametric + AI Bank</span>
        </div>

        <div class="form-row">
          <label>Exam Mode<select data-test-sel="mode"><option value="main" ${selMode === 'main' ? 'selected' : ''}>JEE Main (+4 / -1)</option><option value="advanced" ${selMode === 'advanced' ? 'selected' : ''}>JEE Advanced (+4 / -2)</option></select></label>
          <label>Class<select data-test-sel="class"><option value="all" ${selClass === 'all' ? 'selected' : ''}>Class 11 + 12</option><option value="11" ${selClass === '11' ? 'selected' : ''}>Class 11</option><option value="12" ${selClass === '12' ? 'selected' : ''}>Class 12</option></select></label>
          <label>Difficulty<select data-test-sel="diff"><option value="easy" ${selDiff === 'easy' ? 'selected' : ''}>Easy (NCERT)</option><option value="main" ${selDiff === 'main' ? 'selected' : ''}>JEE Main</option><option value="advanced" ${selDiff === 'advanced' ? 'selected' : ''}>JEE Advanced</option><option value="mixed" ${selDiff === 'mixed' ? 'selected' : ''}>Mixed</option></select></label>
          <label>Language<select data-test-sel="lang"><option value="en" ${selLang === 'en' ? 'selected' : ''}>English</option><option value="hi" ${selLang === 'hi' ? 'selected' : ''}>हिन्दी</option><option value="gu" ${selLang === 'gu' ? 'selected' : ''}>ગુજરાતી</option></select></label>
        </div>

        <div class="inline-row mt" style="flex-wrap:wrap;gap:8px">
          <div class="segments">
            <button type="button" class="${selSubjects.size === 3 ? 'selected' : ''}" data-test-ui="sub-all">All (PCM)</button>
            ${['Physics', 'Chemistry', 'Maths'].map(s => `<button type="button" class="${selSubjects.has(s) ? 'selected' : ''}" data-test-ui="sub" data-val="${s}">${s}</button>`).join('')}
          </div>
          ${branches.length ? `<div class="task-tools" style="margin:0">
            <button type="button" class="filter ${!selBranches.size ? 'selected' : ''}" data-test-ui="branch-all">All Branches</button>
            ${branches.map(b => `<button type="button" class="filter ${selBranches.has(b) ? 'selected' : ''}" data-test-ui="branch" data-val="${esc(b)}">${esc(b)}</button>`).join('')}
          </div>` : ''}
        </div>

        <div class="form-row mt">
          <label>Questions<input type="number" min="3" max="90" value="${selCount}" data-test-sel="count"></label>
          <label>Duration (min)<input type="number" min="5" max="360" value="${selDuration}" data-test-sel="duration"></label>
          <label>PYQ %<input type="number" min="0" max="100" value="${mix.pyq}" data-test-sel="mix-pyq"></label>
          <label>Ref Books %<input type="number" min="0" max="100" value="${mix.ref}" data-test-sel="mix-ref"></label>
          <label>Concept %<input type="number" min="0" max="100" value="${mix.concept}" data-test-sel="mix-concept"></label>
          <label>New %<input type="number" min="0" max="100" value="${mix.new}" data-test-sel="mix-new"></label>
        </div>

        <div class="card-header mt">
          <strong>Chapters (${selChapters.size ? `${selChapters.size} selected` : `All ${visibleChapters.length} visible`})</strong>
          <div class="inline-row">
            <button type="button" class="text-button" data-test-ui="ch-all">Select All Topics (Default)</button>
            <button type="button" class="text-button" data-test-ui="ch-clear">Clear Selection</button>
          </div>
        </div>
        <div class="task-tools" style="margin-top:8px">
          ${visibleChapters.map(c => `
            <button type="button" class="filter ${selChapters.has(c.id) ? 'selected' : ''}" data-test-ui="tog-ch" data-id="${esc(c.id)}">
              Cl ${c.classLevel} ${esc(c.title)}
            </button>`).join('')}
        </div>

        ${expCh ? `<div class="syl-draft-box">
          <div class="card-header"><strong>Syllabus Topics in ${esc(expCh.title)} (${expCh.topics.reduce((n, t) => n + (t.subtopics?.length || 0), 0)} topics)</strong><button type="button" class="text-button" data-test-ui="top-all" data-id="${esc(expCh.id)}">All Topics Selected (Default)</button></div>
          ${expCh.topics.map(t => `
            <div class="mt">
              <small class="muted"><strong>${esc(t.title)}</strong></small>
              <div class="task-tools" style="margin:6px 0 0">${(t.subtopics || []).map(st => `<button type="button" class="filter ${selSubtopics.size === 0 || selSubtopics.has(st.id) ? 'selected' : ''}" data-test-ui="tog-subtop" data-id="${esc(st.id)}">${esc(st.title)}</button>`).join('')}</div>
            </div>`).join('')}
        </div>` : ''}

        <div class="inline-row mt">
          <button type="button" class="btn" data-test-ui="start-custom">Start NTA Test (${selCount}Q · ${selDuration}m)</button>
          ${isOwner() ? `<button type="button" class="btn secondary" data-test-ui="curate-global">Owner: Select Questions &amp; Publish Global Exam</button>` : ''}
        </div>
        ${ownerDraftPaper ? `<div class="syl-draft-box mt">
          <div class="card-header">
            <strong>Owner Exam Question Picker (${ownerSelectedQIds.size}/${ownerDraftPaper.questions.length} selected)</strong>
            <div class="inline-row">
              <button type="button" class="btn" data-test-ui="publish-curated">Publish Selected Exam</button>
              <button type="button" class="btn ghost" data-test-ui="cancel-curate">Cancel</button>
            </div>
          </div>
          <label class="mt">Global Exam Title<input type="text" id="owner-exam-title" value="${esc(ownerDraftTitle)}"></label>
          <div style="max-height:360px;overflow:auto;margin-top:8px">
            ${ownerDraftPaper.questions.map((q, idx) => `
              <label class="schedule-row" style="cursor:pointer;align-items:flex-start">
                <input type="checkbox" ${ownerSelectedQIds.has(q.id) ? 'checked' : ''} data-test-ui="tog-owner-q" data-id="${esc(q.id)}">
                <div style="flex:1">
                  <strong>Q${idx + 1} · ${esc(q.subject)} · ${esc(q.chapterTitle)} ${q.diagram ? '· [Diagram]' : ''}</strong>
                  <div class="small">${formatMathHTML(q.stem)}</div>
                </div>
              </label>`).join('')}
          </div>
        </div>` : ''}
      </section>
    `;
  }

  function globalHTML() {
    const tests = lab.globalTests || [];
    return `
      <section class="card">
        <div class="card-header">
          <div><span class="eyebrow">CENTRALIZED WEEKLY LEADERBOARD</span><h2>Owner Global Tests (${tests.length})</h2></div>
          ${isOwner() ? '<span class="pill">Owner: dhyan20190@gmail.com</span>' : ''}
        </div>
        ${!tests.length ? `<div class="empty">No global weekly tests published yet.${isOwner() ? ' Go to Test Lab and tap "Publish Weekly Global Test (Owner)" to create one for all students.' : ''}</div>` : tests.map(t => {
          const board = lab.leaderboards[t.id] || [];
          return `<div class="syl-chapter mt">
            <div class="card-header">
              <div><strong>${esc(t.title)}</strong><small class="muted" style="display:block">${t.questions.length} Q · ${t.durationMinutes} min · ${t.mode === 'advanced' ? 'JEE Advanced' : 'JEE Main'}</small></div>
              <button type="button" class="btn" data-test-ui="start-global" data-id="${esc(t.id)}">Take Test</button>
            </div>
            ${board.length ? `<div class="mt"><strong>Weekly Rank Leaderboard</strong>${board.slice(0, 10).map((b, i) => `<div class="lb-row"><span class="lb-rank">#${i + 1}</span><div class="lb-meta"><strong>${esc(b.name)}</strong><small> · ${b.score}/${b.maxScore} (${b.accuracy}%)</small></div></div>`).join('')}</div>` : '<p class="muted small">Be the first to attempt and set the #1 rank!</p>'}
          </div>`;
        }).join('')}
      </section>
    `;
  }

  function analyticsHTML() {
    const att = lastResult || lab.attempts[0] || null;
    if (!att) return '<section class="card"><div class="empty">Complete any test in Test Lab to unlock AIR estimate, Subject & Chapter failure analysis, and AI weak-area suggestions.</div></section>';
    return `
      <section class="card">
        <div class="card-header">
          <div><span class="eyebrow">PERFORMANCE ANALYTICS</span><h2>${esc(att.title)}</h2></div>
          <span class="pill">Est. AIR #${att.estAir.toLocaleString()} · ${att.percentile}%ile</span>
        </div>
        <div class="syl-summary-grid">
          <div class="syl-stat"><small>Score</small><strong>${att.score}/${att.maxScore}</strong></div>
          <div class="syl-stat"><small>Accuracy</small><strong>${att.accuracy}%</strong></div>
          <div class="syl-stat"><small>Correct / Wrong</small><strong>${att.correct} / ${att.wrong}</strong></div>
          <div class="syl-stat"><small>Skipped</small><strong>${att.skipped}</strong></div>
        </div>

        <h3 class="mt">Subject Analysis</h3>
        <div class="syl-subject-bars">
          ${Object.entries(att.bySubject || {}).map(([s, d]) => {
            const pct = d.max > 0 ? Math.max(0, Math.round((d.score / d.max) * 100)) : 0;
            return `<div class="syl-sub-bar"><div><strong>${esc(s)}</strong><span>${d.score}/${d.max} (${d.correct}✓ ${d.wrong}✗)</span></div><div class="progress-track"><span style="width:${pct}%"></span></div></div>`;
          }).join('')}
        </div>

        <h3 class="mt">AI Weak-Area Recommendations</h3>
        <div class="note">
          ${att.recommendations.map(r => `<div>• ${esc(r)}</div>`).join('')}
        </div>
        ${att.weakChapters?.length ? `<button type="button" class="btn secondary mt" data-test-ui="add-weak-todos">Add Weak Chapters to To-Do List</button>` : ''}

        <details class="mt">
          <summary>Question-by-Question Review &amp; Solutions (${att.detailed?.length || 0})</summary>
          ${(att.detailed || []).map(d => `
            <div class="schedule-row" style="align-items:flex-start">
              <strong class="${d.isCorrect ? 'green' : ''}">Q${d.index} (${d.delta >= 0 ? '+' + d.delta : d.delta})</strong>
              <div style="flex:1">
                <div>${formatMathHTML(d.question.stem)}</div>
                ${d.question.diagram ? renderDiagramSVG(d.question.diagram) : ''}
                <small>Your answer: ${d.skipped ? 'Skipped' : d.question.qType === 'integer' ? esc(d.userAnswer) : String.fromCharCode(65 + Number(d.userAnswer))} · Correct: ${d.question.qType === 'integer' ? esc(d.question.answerValue) : String.fromCharCode(65 + Number(d.question.answerIndex))}</small>
                <div class="small muted mt">${formatMathHTML(d.question.solution)}</div>
              </div>
            </div>
          `).join('')}
        </details>
      </section>
    `;
  }

  function cardHTML() {
    if (activePaper) return runnerHTML();
    const tabs = `<div class="segments subtab-bar">
      <button type="button" class="${subTab === 'lab' ? 'selected' : ''}" data-test-ui="tab" data-val="lab">Test Lab</button>
      <button type="button" class="${subTab === 'global' ? 'selected' : ''}" data-test-ui="tab" data-val="global">Global &amp; Rank</button>
      <button type="button" class="${subTab === 'analytics' ? 'selected' : ''}" data-test-ui="tab" data-val="analytics">Analytics &amp; AIR</button>
    </div>`;
    return tabs + (subTab === 'global' ? globalHTML() : subTab === 'analytics' ? analyticsHTML() : labHTML());
  }

  async function click(el) {
    const a = el.dataset.testUi;
    if (!a) return false;
    if (a === 'tab') { subTab = el.dataset.val; render(); return true; }
    if (a === 'sub-all') { selSubjects = new Set(['Physics', 'Chemistry', 'Maths']); selBranches.clear(); selChapters.clear(); selSubtopics.clear(); expandedChapterId = ''; render(); return true; }
    if (a === 'sub') {
      const val = el.dataset.val;
      if (selSubjects.has(val) && selSubjects.size > 1) selSubjects.delete(val);
      else selSubjects.add(val);
      selBranches.clear(); selChapters.clear(); selSubtopics.clear(); expandedChapterId = ''; render(); return true;
    }
    if (a === 'branch-all') { selBranches.clear(); selChapters.clear(); selSubtopics.clear(); render(); return true; }
    if (a === 'branch') {
      const val = el.dataset.val;
      if (selBranches.has(val)) selBranches.delete(val); else selBranches.add(val);
      selChapters.clear(); selSubtopics.clear(); render(); return true;
    }
    if (a === 'ch-all') { selChapters.clear(); selSubtopics.clear(); render(); return true; }
    if (a === 'ch-clear') { selChapters.clear(); selSubtopics.clear(); expandedChapterId = ''; render(); return true; }
    if (a === 'tog-ch') {
      const id = el.dataset.id;
      if (selChapters.has(id)) selChapters.delete(id); else selChapters.add(id);
      expandedChapterId = id;
      render(); return true;
    }
    if (a === 'top-all') { selSubtopics.clear(); render(); return true; }
    if (a === 'tog-subtop') {
      const id = el.dataset.id;
      if (selSubtopics.has(id)) selSubtopics.delete(id); else selSubtopics.add(id);
      render(); return true;
    }
    if (a === 'start-custom') { startTest(buildPaperFromUI('', false)); return true; }
    if (a === 'curate-global') {
      ownerDraftPaper = buildPaperFromUI(`Weekly Global Test (${dayKey()})`, true);
      ownerDraftTitle = ownerDraftPaper.title;
      ownerSelectedQIds = new Set(ownerDraftPaper.questions.map(q => q.id));
      render(); return true;
    }
    if (a === 'tog-owner-q') {
      const id = el.dataset.id;
      if (ownerSelectedQIds.has(id)) ownerSelectedQIds.delete(id); else ownerSelectedQIds.add(id);
      render(); return true;
    }
    if (a === 'cancel-curate') { ownerDraftPaper = null; render(); return true; }
    if (a === 'publish-curated' && ownerDraftPaper) {
      const titleInput = document.getElementById('owner-exam-title')?.value?.trim();
      const chosenQs = ownerDraftPaper.questions.filter(q => ownerSelectedQIds.has(q.id));
      if (!chosenQs.length) { toast('Select at least 1 question to publish.'); return true; }
      const paper = { ...ownerDraftPaper, title: titleInput || ownerDraftTitle, questions: chosenQs };
      lab = saveLabState({ ...lab, globalTests: [paper, ...lab.globalTests].slice(0, 20) });
      ownerDraftPaper = null;
      subTab = 'global';
      render();
      toast(`Published "${paper.title}" (${chosenQs.length}Q) for all students!`);
      return true;
    }
    if (a === 'start-global') {
      const t = lab.globalTests.find(x => x.id === el.dataset.id);
      if (t) startTest(t);
      return true;
    }
    if (a === 'run-sub') {
      activeSubFilter = el.dataset.val;
      const first = activePaper.questions.findIndex(q => q.subject === activeSubFilter);
      if (first >= 0) activeQIdx = first;
      render(); return true;
    }
    if (a === 'run-sec') { activeSecFilter = el.dataset.val; render(); return true; }
    if (a === 'jump') {
      activeQIdx = Number(el.dataset.idx) || 0;
      const q = activePaper.questions[activeQIdx];
      if (q) activeResponses[q.id] = { ...(activeResponses[q.id] || {}), visited: true };
      render(); return true;
    }
    if (a === 'pick-opt') {
      const q = activePaper.questions[activeQIdx];
      activeResponses[q.id] = { ...(activeResponses[q.id] || {}), visited: true, value: Number(el.dataset.idx) };
      render(); return true;
    }
    if (a === 'save-next' || a === 'mark-next') {
      const q = activePaper.questions[activeQIdx];
      if (q.qType === 'integer') {
        const inp = document.getElementById('nta-int-input');
        if (inp) activeResponses[q.id] = { ...(activeResponses[q.id] || {}), visited: true, value: inp.value.trim() };
      }
      if (a === 'mark-next') activeResponses[q.id] = { ...(activeResponses[q.id] || {}), visited: true, marked: true };
      if (activeQIdx + 1 < activePaper.questions.length) activeQIdx++;
      const nextQ = activePaper.questions[activeQIdx];
      if (nextQ) activeResponses[nextQ.id] = { ...(activeResponses[nextQ.id] || {}), visited: true };
      render(); return true;
    }
    if (a === 'clear-resp') {
      const q = activePaper.questions[activeQIdx];
      activeResponses[q.id] = { visited: true };
      render(); return true;
    }
    if (a === 'submit-test') { submitActiveTest(); return true; }
    if (a === 'add-weak-todos') {
      const att = lastResult || lab.attempts[0];
      for (const w of att?.weakChapters || []) {
        await putRecord({ id: `task_weak_${w.chapterId}_${dayKey()}`, type: 'task', title: `[Weak Area · ${w.subject}] Revise ${w.chapterTitle} & PYQs`, done: false, priority: 3, date: dayKey() });
      }
      toast('Weak chapters added to your To-Do list!');
      return true;
    }
    return false;
  }

  function change(el) {
    const sel = el.dataset?.testSel;
    if (!sel) return false;
    if (sel === 'mode') selMode = el.value;
    else if (sel === 'class') selClass = el.value;
    else if (sel === 'diff') selDiff = el.value;
    else if (sel === 'lang') selLang = el.value;
    else if (sel === 'count') selCount = Math.max(3, Math.min(90, Number(el.value) || 30));
    else if (sel === 'duration') selDuration = Math.max(5, Math.min(360, Number(el.value) || 60));
    else if (sel === 'mix-pyq') mix.pyq = Math.max(0, Math.min(100, Number(el.value) || 0));
    else if (sel === 'mix-ref') mix.ref = Math.max(0, Math.min(100, Number(el.value) || 0));
    else if (sel === 'mix-concept') mix.concept = Math.max(0, Math.min(100, Number(el.value) || 0));
    else if (sel === 'mix-new') mix.new = Math.max(0, Math.min(100, Number(el.value) || 0));
    render();
    return true;
  }

  return { cardHTML, click, change };
}
