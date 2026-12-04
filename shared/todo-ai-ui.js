import { escapeHTML as esc, dayKey, formatTimeDisplay, uid } from './core.js';
import { generateAIWeeklyStudyPlan, loadSyllabusState, getMergedChapters, chapterProgress } from './jee-syllabus.js';

const TOOL_KEY = 'regain.jeeTools.v1';

export function defaultToolsState() {
  return {
    examName: 'JEE Main',
    examDate: '2027-01-22',
    dppDay: dayKey(),
    dppSolved: 0,
    pyqSolved: 0,
    mocks: [], // [{ id, date, title, score, outOf, mistake, note }]
    revised: {} // chapterId -> lastRevisedAt
  };
}

export function loadToolsState(storage = typeof localStorage !== 'undefined' ? localStorage : null) {
  try {
    const raw = JSON.parse(storage?.getItem(TOOL_KEY) || '{}');
    const st = { ...defaultToolsState(), ...raw };
    if (st.dppDay !== dayKey()) {
      st.dppDay = dayKey();
      st.dppSolved = 0;
      st.pyqSolved = 0;
    }
    if (!Array.isArray(st.mocks)) st.mocks = [];
    if (!st.revised || typeof st.revised !== 'object') st.revised = {};
    return st;
  } catch {
    return defaultToolsState();
  }
}

export function saveToolsState(st, storage = typeof localStorage !== 'undefined' ? localStorage : null) {
  try { storage?.setItem(TOOL_KEY, JSON.stringify(st)); } catch {}
  return st;
}

export function daysUntilExam(isoDate) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(String(isoDate || ''))) return null;
  const target = new Date(isoDate + 'T09:00:00').getTime();
  const diff = Math.ceil((target - Date.now()) / 86400000);
  return diff;
}

export function createTodoAIUI({
  all,
  records,
  putRecord,
  deleteRecord,
  toggleTask,
  startTaskFocus,
  startTimedTest,
  getTimeFormat = () => '12h',
  getLocalKey = () => '',
  getModel = () => 'gemini-2.5-flash-lite',
  modal,
  closeModal,
  render,
  toast
}) {
  let tools = loadToolsState();
  let filter = 'all'; // 'all' | 'today' | 'overdue' | 'backlog' | 'done'
  let search = '';
  let draft = null;
  let busy = false;
  let aiClass = 'all';
  let aiSubject = 'all';
  let aiChapter = '';
  let aiTopic = '';

  const commitTools = next => { tools = saveToolsState(next); };

  function visibleTasks() {
    const today = dayKey();
    const list = all('task').filter(t => {
      if (search && !String(t.title || t.text || '').toLowerCase().includes(search.toLowerCase())) return false;
      if (filter === 'done') return !!t.done;
      if (filter === 'today') return !t.done && (!t.date || t.date === today);
      if (filter === 'overdue') return !t.done && t.date && t.date < today;
      if (filter === 'backlog') return !t.done && /backlog/i.test(String(t.title || t.text || ''));
      return true;
    });
    return list.sort((a, b) => Number(!!a.done) - Number(!!b.done) || (b.priority || 2) - (a.priority || 2) || (a.date || '').localeCompare(b.date || ''));
  }

  function dueRevisions() {
    const syl = loadSyllabusState();
    const chapters = getMergedChapters(syl);
    const now = Date.now();
    return chapters.filter(ch => {
      const p = chapterProgress(ch, syl);
      if (p.status !== 'completed' && p.status !== 'running') return false;
      const last = Number(tools.revised?.[ch.id] || 0);
      return !last || (now - last) >= 3 * 86400000;
    }).slice(0, 6);
  }

  function cardHTML() {
    const today = dayKey();
    const allTasks = all('task');
    const overdueCount = allTasks.filter(t => !t.done && t.date && t.date < today).length;
    const doneCount = allTasks.filter(t => t.done).length;
    const rows = visibleTasks();
    const daysLeft = daysUntilExam(tools.examDate);
    const fmt = getTimeFormat();
    const revisions = dueRevisions();
    const busyClasses = all('schedule').filter(s => s.enabled && s.kind === 'tuition').map(s => `${s.title} (${s.time})`).slice(0, 4);

    return `
      <section class="card">
        <div class="card-header">
          <div>
            <span class="eyebrow">TO-DO LIST &amp; WORKLOAD</span>
            <h2>Tasks, Backlogs &amp; Daily Execution</h2>
          </div>
          <div class="inline-row">
            ${overdueCount > 0 ? `<button type="button" class="btn secondary" data-todo-ai="carry-overdue">Move ${overdueCount} overdue → Today</button>` : ''}
            ${doneCount > 0 ? `<button type="button" class="btn ghost" data-todo-ai="clear-done">Clear done (${doneCount})</button>` : ''}
          </div>
        </div>

        <form id="smart-todo-form" class="smart-todo-form">
          <div class="form-row">
            <div class="form-field"><input name="title" maxlength="200" required placeholder="Add task (e.g. Solve Rotational Motion PYQs)"></div>
            <button type="submit" class="btn">+ Add</button>
          </div>
          <div class="form-row mt">
            <label>Priority<select name="priority"><option value="3">High / Urgent</option><option value="2" selected>Normal</option><option value="1">Low</option></select></label>
            <label>Tag<select name="tag"><option value="">None</option><option value="#DPP">#DPP</option><option value="#PYQ">#PYQ</option><option value="#NCERT">#NCERT</option><option value="#Revision">#Revision</option><option value="#MockTest">#MockTest</option><option value="#Backlog">#Backlog</option></select></label>
            <label>Due<input name="date" type="date" value="${today}"></label>
          </div>
        </form>

        <div class="inline-row mt" style="justify-content:space-between">
          <div class="task-tools" style="margin:0">
            ${[['all', 'All'], ['today', 'Today'], ['overdue', 'Overdue'], ['backlog', 'Backlogs'], ['done', 'Done']].map(([k, l]) => `<button type="button" class="filter ${filter === k ? 'selected' : ''}" data-todo-ai="filter" data-val="${k}">${l}</button>`).join('')}
          </div>
          <input id="todo-search" type="search" value="${esc(search)}" placeholder="Search tasks…" style="max-width:220px;min-height:38px">
        </div>

        <div class="mt">
          ${rows.length ? rows.map(t => {
            const label = t.title || t.text || '';
            return `<div class="task-row">
              <button type="button" class="check ${t.done ? 'done' : ''}" data-todo-ai="toggle" data-id="${esc(t.id)}">${t.done ? '✓' : ''}</button>
              <div class="task-title ${t.done ? 'done' : ''}">
                ${esc(label)}
                ${t.priority === 3 ? '<small class="priority-high">HIGH</small>' : ''}
                ${t.date ? `<small>${esc(t.date)}${!t.done && t.date < today ? ' · Overdue' : ''}</small>` : ''}
              </div>
              <button type="button" class="text-button" data-todo-ai="focus" data-id="${esc(t.id)}">Focus</button>
              <button type="button" class="text-button" data-todo-ai="delete" data-id="${esc(t.id)}">Delete</button>
            </div>`;
          }).join('') : '<div class="empty">No matching tasks. Add a goal above or mark chapters as Backlog in JEE Syllabus.</div>'}
        </div>
      </section>

      <section class="card section-space">
        <div class="card-header">
          <div>
            <span class="eyebrow">AI STUDY ARCHITECT</span>
            <h2>Weekly Plan Maker (Clash-Safe)</h2>
          </div>
          <span class="pill">${esc(getModel())}</span>
        </div>
        <p class="muted small">Generates a personalized 7-day study schedule &amp; To-Do list around your preferences${busyClasses.length ? ` and saved classes (${esc(busyClasses.join(', '))})` : ''}.</p>
        <form id="ai-studio-form">
          ${(() => {
            const syl = loadSyllabusState();
            const allCh = getMergedChapters(syl);
            const chOpts = allCh.filter(c => (aiClass === 'all' || String(c.classLevel) === aiClass) && (aiSubject === 'all' || c.subject === aiSubject));
            const activeCh = chOpts.find(c => c.id === aiChapter) || null;
            const topOpts = activeCh ? activeCh.topics : [];
            return `
              <div class="form-row">
                <label>Class<select name="classFilter" data-todo-ai-sel="class"><option value="all" ${aiClass === 'all' ? 'selected' : ''}>All (11 + 12)</option><option value="11" ${aiClass === '11' ? 'selected' : ''}>Class 11</option><option value="12" ${aiClass === '12' ? 'selected' : ''}>Class 12</option></select></label>
                <label>Subject<select name="subjectFilter" data-todo-ai-sel="subject"><option value="all" ${aiSubject === 'all' ? 'selected' : ''}>All (PCM)</option><option value="Physics" ${aiSubject === 'Physics' ? 'selected' : ''}>Physics</option><option value="Chemistry" ${aiSubject === 'Chemistry' ? 'selected' : ''}>Chemistry</option><option value="Maths" ${aiSubject === 'Maths' ? 'selected' : ''}>Maths</option></select></label>
                <label>Chapter<select name="chapterId" data-todo-ai-sel="chapter"><option value="">Auto (Smart Mix)</option>${chOpts.map(c => `<option value="${esc(c.id)}" ${aiChapter === c.id ? 'selected' : ''}>Cl ${c.classLevel} ${esc(c.subject)} · ${esc(c.title)}</option>`).join('')}</select></label>
              </div>
              <div class="form-row mt">
                <label>Topic<select name="topicId" data-todo-ai-sel="topic"><option value="">Auto (Next Unchecked)</option>${topOpts.map(t => `<option value="${esc(t.id)}" ${aiTopic === t.id ? 'selected' : ''}>${esc(t.title)}</option>`).join('')}</select></label>
                <label>Strategy<select name="focusMode"><option value="balanced">Balanced PCM</option><option value="backlog">Backlog Crash Blitz</option><option value="running">Running Chapters Mastery</option><option value="revision">Revision &amp; PYQ Sprint</option></select></label>
              </div>
              <div class="form-row mt">
                <label>Daily Study Hours<input name="dailyHours" type="number" min="1" max="12" value="4"></label>
                <label>Preferred Start (HH:MM)<input name="startHour" type="text" value="18:00" pattern="([01]?[0-9]|2[0-3]):[0-5][0-9]"></label>
              </div>
              <label class="setting-line mt"><span>Lighter self-study load on heavy class/FR05 days + Spaced Revision suggestions</span><input name="includeRevision" type="checkbox" checked></label>
              <label class="mt">Preferences / Custom AI Instruction<input name="preferenceText" maxlength="200" placeholder="e.g. Heavy Physics numericals on Sunday, lighter after coaching"></label>
            `;
          })()}
          <div class="inline-row mt">
            <button type="submit" class="btn" ${busy ? 'disabled' : ''}>${busy ? 'Generating AI Week…' : 'Create Precise Weekly Plan'}</button>
            <button type="button" class="btn secondary" data-todo-ai="backlog-blitz" ${busy ? 'disabled' : ''}>Backlog Crash Plan</button>
          </div>
        </form>
        ${draft ? `<div class="syl-draft-box">
          <div class="card-header"><strong>${esc(draft.summary)}</strong><div class="inline-row"><button type="button" class="btn" data-todo-ai="apply-ai">Save to To-Dos &amp; Schedule</button><button type="button" class="btn ghost" data-todo-ai="discard-ai">Discard</button></div></div>
          ${draft.blocks.slice(0, 12).map(b => `<div class="schedule-row"><strong>${esc(formatTimeDisplay(b.time, fmt))}</strong><div>${esc(b.title)}<small>${esc(b.date)} · ${b.minutes}m</small></div></div>`).join('')}
        </div>` : ''}
      </section>

      <div class="two-col section-space">
        <section class="card">
          <div class="card-header">
            <div><span class="eyebrow">TARGET COUNTDOWN &amp; PRACTICE</span><h2>${esc(tools.examName)} · ${daysLeft === null ? 'Set date' : daysLeft >= 0 ? `${daysLeft} days left` : 'Exam day passed'}</h2></div>
            <button type="button" class="text-button" data-todo-ai="edit-exam">Edit target</button>
          </div>
          <div class="jee-practice-grid">
            <div class="syl-stat">
              <small>DPP Questions Today</small>
              <strong>${tools.dppSolved}</strong>
              <div class="inline-row mt"><button type="button" class="btn secondary" data-todo-ai="add-dpp" data-n="5">+5</button><button type="button" class="btn secondary" data-todo-ai="add-dpp" data-n="15">+15</button></div>
            </div>
            <div class="syl-stat">
              <small>JEE PYQs Today</small>
              <strong>${tools.pyqSolved}</strong>
              <div class="inline-row mt"><button type="button" class="btn secondary" data-todo-ai="add-pyq" data-n="5">+5</button><button type="button" class="btn secondary" data-todo-ai="add-pyq" data-n="15">+15</button></div>
            </div>
          </div>
          <h3 class="mt">Spaced Revision Queue (3+ days)</h3>
          ${revisions.length ? revisions.map(ch => `<div class="schedule-row"><div style="flex:1"><strong>Cl ${ch.classLevel} ${esc(ch.subject)} · ${esc(ch.title)}</strong><small>Due for active recall revision</small></div><button type="button" class="text-button" data-todo-ai="revise" data-id="${esc(ch.id)}">Revised ✓</button></div>`).join('') : '<p class="muted small">No completed/running chapters overdue for revision.</p>'}
        </section>

        <section class="card">
          <div class="card-header">
            <div><span class="eyebrow">MOCK TEST ANALYZER</span><h2>Scores &amp; Mistake Log</h2></div>
            <button type="button" class="text-button" data-todo-ai="log-mock">+ Log Mock</button>
          </div>
          ${tools.mocks.length ? tools.mocks.slice(0, 8).map(m => `<div class="schedule-row"><strong class="green">${m.score}/${m.outOf}</strong><div style="flex:1"><strong>${esc(m.title)}</strong><small>${esc(m.date)} · Top leak: ${esc(m.mistake)}${m.note ? ` · ${esc(m.note)}` : ''}</small></div><button type="button" class="text-button" data-todo-ai="del-mock" data-id="${esc(m.id)}">Remove</button></div>`).join('') : '<div class="empty">Log mock scores (/300) and main error reasons (Concept, Silly, Calculation, Time) to spot weak areas.</div>'}
        </section>
      </div>
    `;
  }

  async function click(el) {
    const a = el.dataset.todoAi;
    const id = el.dataset.id;
    if (a === 'filter') { filter = el.dataset.val; render(); return true; }
    if (a === 'toggle') { await toggleTask(id); render(); return true; }
    if (a === 'focus') { await startTaskFocus(id); return true; }
    if (a === 'start-test') {
      if (startTimedTest) await startTimedTest(el.dataset.label || 'Mock Test', Number(el.dataset.mins || 60));
      return true;
    }
    if (a === 'delete') { await deleteRecord(id); render(); return true; }
    if (a === 'carry-overdue') {
      const today = dayKey();
      for (const t of all('task')) {
        if (!t.done && t.date && t.date < today) await putRecord({ ...t, date: today });
      }
      render();
      toast('Moved overdue tasks to Today.');
      return true;
    }
    if (a === 'clear-done') {
      for (const t of all('task')) if (t.done) await deleteRecord(t.id);
      render();
      toast('Cleared completed tasks.');
      return true;
    }
    if (a === 'add-dpp') {
      commitTools({ ...tools, dppSolved: tools.dppSolved + Number(el.dataset.n || 5) });
      render();
      return true;
    }
    if (a === 'add-pyq') {
      commitTools({ ...tools, pyqSolved: tools.pyqSolved + Number(el.dataset.n || 5) });
      render();
      return true;
    }
    if (a === 'revise') {
      commitTools({ ...tools, revised: { ...tools.revised, [id]: Date.now() } });
      render();
      toast('Revision logged.');
      return true;
    }
    if (a === 'del-mock') {
      commitTools({ ...tools, mocks: tools.mocks.filter(m => m.id !== id) });
      render();
      return true;
    }
    if (a === 'edit-exam') {
      modal('Target Exam Countdown', `
        <form id="exam-target-form">
          <label>Exam name<input name="examName" maxlength="60" value="${esc(tools.examName)}" required></label>
          <label class="mt">Exam date<input name="examDate" type="date" value="${esc(tools.examDate)}" required></label>
          <button class="btn wide mt">Save countdown</button>
        </form>
      `);
      return true;
    }
    if (a === 'log-mock') {
      modal('Log Mock Test Score & Error Type', `
        <form id="mock-log-form">
          <label>Test name<input name="title" maxlength="80" placeholder="AIATS-2 / Mock Test" required></label>
          <div class="form-row mt">
            <label>Score<input name="score" type="number" min="0" max="360" required></label>
            <label>Max marks<input name="outOf" type="number" min="10" max="360" value="300" required></label>
          </div>
          <label class="mt">Primary mistake area
            <select name="mistake"><option>Concept Gap</option><option>Silly Mistake</option><option>Calculation Error</option><option>Time Pressure</option></select>
          </label>
          <label class="mt">Action note<input name="note" maxlength="140" placeholder="e.g. Revise Rotational MOI formulas"></label>
          <button class="btn wide mt">Save Mock Result</button>
        </form>
      `);
      return true;
    }
    if (a === 'backlog-blitz') {
      busy = true; render();
      try {
        draft = await generateAIWeeklyStudyPlan(loadSyllabusState(), {
          classFilter: aiClass, subjectFilter: aiSubject, chapterId: aiChapter, topicId: aiTopic,
          focusMode: 'backlog', dailyHours: 4, startHour: '18:00', schedules: all('schedule'),
          includeRevision: true, revisedMap: tools.revised, preferenceText: 'Backlog crash plan',
          localKey: getLocalKey(), model: getModel()
        });
      } finally { busy = false; render(); }
      return true;
    }
    if (a === 'discard-ai') { draft = null; render(); return true; }
    if (a === 'apply-ai' && draft) {
      for (const t of draft.tasks) await putRecord(t);
      for (const b of draft.blocks) {
        await putRecord({ id: `schedule_ai_${b.date}_${b.time.replace(':', '')}_${uid().slice(0, 4)}`, type: 'schedule', title: b.title.slice(0, 120), time: b.time, minutes: b.minutes, days: [b.dayOfWeek], enabled: true, date: b.date });
      }
      draft = null; render(); toast('Weekly AI plan saved to To-Dos & Schedule!');
      return true;
    }
    return false;
  }

  function input(el) {
    if (el.id === 'todo-search') {
      const pos = el.selectionStart ?? el.value.length;
      search = el.value;
      render();
      const restored = document.getElementById('todo-search');
      if (restored) {
        restored.focus();
        try { restored.setSelectionRange(pos, pos); } catch {}
      }
      return true;
    }
    return false;
  }

  async function submit(form) {
    if (form.id === 'smart-todo-form') {
      const f = new FormData(form);
      const tag = String(f.get('tag') || '').trim();
      const rawTitle = String(f.get('title') || '').trim();
      const title = (tag ? `${tag} ${rawTitle}` : rawTitle).slice(0, 200);
      if (!title) return true;
      await putRecord({ id: 'task_' + uid(), type: 'task', title, done: false, priority: Number(f.get('priority')) || 2, date: String(f.get('date') || dayKey()) });
      render(); toast('Task added.');
      return true;
    }
    if (form.id === 'ai-studio-form') {
      const f = new FormData(form);
      busy = true; render();
      try {
        draft = await generateAIWeeklyStudyPlan(loadSyllabusState(), {
          classFilter: String(f.get('classFilter') || 'all'),
          subjectFilter: String(f.get('subjectFilter') || 'all'),
          chapterId: String(f.get('chapterId') || ''),
          topicId: String(f.get('topicId') || ''),
          focusMode: String(f.get('focusMode') || 'balanced'),
          dailyHours: Number(f.get('dailyHours') || 4),
          startHour: String(f.get('startHour') || '18:00'),
          schedules: all('schedule'),
          includeRevision: f.has('includeRevision'),
          revisedMap: tools.revised,
          preferenceText: String(f.get('preferenceText') || ''),
          localKey: getLocalKey(),
          model: getModel()
        });
      } finally { busy = false; render(); }
      return true;
    }
    if (form.id === 'exam-target-form') {
      const f = new FormData(form);
      commitTools({ ...tools, examName: String(f.get('examName') || 'JEE Main').trim(), examDate: String(f.get('examDate') || '2027-01-22') });
      closeModal(); render(); toast('Exam countdown updated.');
      return true;
    }
    if (form.id === 'mock-log-form') {
      const f = new FormData(form);
      const entry = { id: 'mock_' + uid().slice(0, 6), date: dayKey(), title: String(f.get('title') || 'Mock').trim(), score: Number(f.get('score')), outOf: Number(f.get('outOf')) || 300, mistake: String(f.get('mistake') || 'Concept Gap'), note: String(f.get('note') || '').trim() };
      commitTools({ ...tools, mocks: [entry, ...tools.mocks].slice(0, 40) });
      closeModal(); render(); toast('Mock test logged.');
      return true;
    }
    return false;
  }

  function change(el) {
    const sel = el.dataset?.todoAiSel;
    if (!sel) return false;
    if (sel === 'class') { aiClass = el.value; aiChapter = ''; aiTopic = ''; render(); return true; }
    if (sel === 'subject') { aiSubject = el.value; aiChapter = ''; aiTopic = ''; render(); return true; }
    if (sel === 'chapter') { aiChapter = el.value; aiTopic = ''; render(); return true; }
    if (sel === 'topic') { aiTopic = el.value; return true; }
    return false;
  }

  function testsCardHTML() {
    const daysLeft = daysUntilExam(tools.examDate);
    const mocks = tools.mocks || [];
    const count = mocks.length;
    const sum = mocks.reduce((n, m) => n + Math.round(300 * (Number(m.score) || 0) / Math.max(1, Number(m.outOf) || 300)), 0);
    const best = count ? Math.max(...mocks.map(m => Math.round(300 * (Number(m.score) || 0) / Math.max(1, Number(m.outOf) || 300)))) : 0;
    const leaks = {};
    for (const m of mocks) {
      const k = m.mistake || 'Concept Gap';
      leaks[k] = (leaks[k] || 0) + 1;
    }
    return `
      <div class="page-heading"><div><span class="eyebrow">TESTS &amp; PRACTICE</span><h1>Mock Tests &amp; Practice Arena</h1><p>Track DPP/PYQ volume, launch timed tests, and analyze mock score leaks.</p></div></div>
      <div class="two-col">
        <section class="card">
          <div class="card-header">
            <div><span class="eyebrow">TARGET COUNTDOWN</span><h2>${esc(tools.examName)} · ${daysLeft === null ? 'Set date' : daysLeft >= 0 ? `${daysLeft} days left` : 'Exam day passed'}</h2></div>
            <button type="button" class="text-button" data-todo-ai="edit-exam">Edit target</button>
          </div>
          <div class="jee-practice-grid">
            <div class="syl-stat">
              <small>DPP Questions Today</small>
              <strong>${tools.dppSolved}</strong>
              <div class="inline-row mt"><button type="button" class="btn secondary" data-todo-ai="add-dpp" data-n="5">+5</button><button type="button" class="btn secondary" data-todo-ai="add-dpp" data-n="15">+15</button></div>
            </div>
            <div class="syl-stat">
              <small>JEE PYQs Today</small>
              <strong>${tools.pyqSolved}</strong>
              <div class="inline-row mt"><button type="button" class="btn secondary" data-todo-ai="add-pyq" data-n="5">+5</button><button type="button" class="btn secondary" data-todo-ai="add-pyq" data-n="15">+15</button></div>
            </div>
          </div>
        </section>

        <section class="card">
          <div class="card-header"><div><span class="eyebrow">TIMED PRACTICE</span><h2>Launch Timed Test</h2></div></div>
          <p class="muted small">Starts a focused timer tagged as a test session so distractions stay blocked.</p>
          <div class="jee-practice-grid">
            <button type="button" class="btn secondary" data-todo-ai="start-test" data-mins="15" data-label="Speed Drill (15m)">15m Speed Drill</button>
            <button type="button" class="btn secondary" data-todo-ai="start-test" data-mins="30" data-label="Chapter Test (30m)">30m Chapter Test</button>
            <button type="button" class="btn secondary" data-todo-ai="start-test" data-mins="60" data-label="Part Test (60m)">60m Part Test</button>
            <button type="button" class="btn" data-todo-ai="start-test" data-mins="180" data-label="Full JEE Mock (180m)">180m Full Mock</button>
          </div>
        </section>
      </div>

      <section class="card section-space">
        <div class="card-header">
          <div><span class="eyebrow">MOCK ANALYZER</span><h2>Scores &amp; Mistake Breakdown</h2></div>
          <button type="button" class="btn" data-todo-ai="log-mock">+ Log Mock Test</button>
        </div>
        ${count ? `
          <div class="syl-summary-grid">
            <div class="syl-stat"><small>Tests Logged</small><strong>${count}</strong></div>
            <div class="syl-stat"><small>Average (/300)</small><strong>${Math.round(sum / count)}</strong></div>
            <div class="syl-stat"><small>Best (/300)</small><strong>${best}</strong></div>
            <div class="syl-stat"><small>Top Leak</small><strong>${esc(Object.entries(leaks).sort((a, b) => b[1] - a[1])[0]?.[0] || '—')}</strong></div>
          </div>
          <div class="mt">${mocks.slice(0, 15).map(m => `<div class="schedule-row"><strong class="green">${m.score}/${m.outOf}</strong><div style="flex:1"><strong>${esc(m.title)}</strong><small>${esc(m.date)} · ${esc(m.mistake)}${m.note ? ` · ${esc(m.note)}` : ''}</small></div><button type="button" class="text-button" data-todo-ai="del-mock" data-id="${esc(m.id)}">Remove</button></div>`).join('')}</div>
        ` : '<div class="empty">Log your mock test scores (/300) and main leak (Concept Gap, Silly Mistake, Calculation Error, Time Pressure) to spot weak areas.</div>'}
      </section>
    `;
  }

  return { cardHTML, testsCardHTML, click, change, input, submit };
}
