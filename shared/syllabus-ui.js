import { escapeHTML as esc, dayKey, formatTimeDisplay, uid } from './core.js';
import {
  loadSyllabusState,
  saveSyllabusState,
  getMergedChapters,
  chapterProgress,
  computeSyllabusStats,
  toggleSyllabusLeaf,
  setChapterStatus,
  addCustomSyllabusItem,
  logLectureCoverage,
  buildBacklogTaskSync,
  generateAIWeeklyStudyPlan
} from './jee-syllabus.js';

export function createSyllabusUI({
  putRecord,
  getTimeFormat = () => '12h',
  getLocalKey = () => '',
  getModel = () => 'gemini-2.5-flash-lite',
  modal,
  closeModal,
  render,
  toast
}) {
  let state = loadSyllabusState();
  let filterClass = 'all'; // 'all' | '11' | '12'
  let filterSubject = 'all'; // 'all' | 'Physics' | 'Chemistry' | 'Maths'
  let filterStatus = 'all'; // 'all' | 'running' | 'backlog' | 'completed'
  let expandedId = '';
  let weeklyDraft = null;
  let planning = false;

  const commitState = next => {
    state = saveSyllabusState(next);
  };

  function cardHTML() {
    const stats = computeSyllabusStats(state);
    const chapters = getMergedChapters(state).filter(ch => {
      if (filterClass !== 'all' && String(ch.classLevel) !== filterClass) return false;
      if (filterSubject !== 'all' && ch.subject !== filterSubject) return false;
      const p = chapterProgress(ch, state);
      if (filterStatus !== 'all' && p.status !== filterStatus) return false;
      return true;
    });

    const recentLecture = state.lectureLogs[0];

    return `
      <section class="card">
        <div class="card-header">
          <div>
            <span class="eyebrow">CLASS 11 &amp; 12 JEE SYLLABUS</span>
            <h2>Mastery, Lecture Logs &amp; Backlogs</h2>
          </div>
          <div class="inline-row">
            <button type="button" class="btn secondary" data-syl="lecture-now">Log a Lecture</button>
            <button type="button" class="btn" data-syl="ai-week-plan" ${planning ? 'disabled' : ''}>${planning ? 'Planning…' : 'AI Weekly Plan'}</button>
          </div>
        </div>

        <div class="syl-summary-grid">
          <div class="syl-stat"><small>Class 11</small><strong>${stats.byClass[11].percent}%</strong><span>${stats.byClass[11].completed}/${stats.byClass[11].total} ch</span></div>
          <div class="syl-stat"><small>Class 12</small><strong>${stats.byClass[12].percent}%</strong><span>${stats.byClass[12].completed}/${stats.byClass[12].total} ch</span></div>
          <div class="syl-stat"><small>Running</small><strong>${stats.runningChapters}</strong><span>active</span></div>
          <div class="syl-stat"><small>Backlog</small><strong>${stats.backlogChapters}</strong><span>in To-Do</span></div>
        </div>

        <div class="syl-subject-bars">
          ${['Physics', 'Chemistry', 'Maths'].map(sub => {
            const b = stats.bySubject[sub];
            return `<div class="syl-sub-bar"><div><span>${sub}</span><strong>${b.percent}%</strong></div><div class="progress-track"><span style="width:${b.percent}%"></span></div></div>`;
          }).join('')}
        </div>

        ${recentLecture ? `<div class="note">Last logged lecture: <strong>${esc(recentLecture.subject)} · ${esc(recentLecture.chapterTitle)}</strong> (${recentLecture.coveredCount} topics checked${recentLecture.note ? ` · “${esc(recentLecture.note)}”` : ''})</div>` : ''}

        ${weeklyDraft ? `
          <div class="syl-draft-box">
            <div class="card-header">
              <strong>${esc(weeklyDraft.summary)}</strong>
              <div class="inline-row">
                <button type="button" class="btn" data-syl="apply-week-plan">Save to To-Dos &amp; Schedule</button>
                <button type="button" class="btn ghost" data-syl="discard-week-plan">Discard</button>
              </div>
            </div>
            <div class="syl-draft-list">
              ${weeklyDraft.blocks.slice(0, 10).map(b => `<div class="schedule-row"><strong>${esc(formatTimeDisplay(b.time, getTimeFormat()))}</strong><div>${esc(b.title)}<small>${esc(b.date)} · ${b.minutes} min</small></div></div>`).join('')}
            </div>
          </div>
        ` : ''}
      </section>

      <section class="card section-space">
        <div class="card-header">
          <div class="task-tools" style="margin:0">
            ${[['all', 'All Classes'], ['11', 'Class 11'], ['12', 'Class 12']].map(([k, l]) => `<button type="button" class="filter ${filterClass === k ? 'selected' : ''}" data-syl="filter-class" data-val="${k}">${l}</button>`).join('')}
            ${[['all', 'All Subjects'], ['Physics', 'Physics'], ['Chemistry', 'Chemistry'], ['Maths', 'Maths']].map(([k, l]) => `<button type="button" class="filter ${filterSubject === k ? 'selected' : ''}" data-syl="filter-subject" data-val="${k}">${l}</button>`).join('')}
            ${[['all', 'All Status'], ['running', 'Running'], ['backlog', 'Backlog'], ['completed', 'Completed']].map(([k, l]) => `<button type="button" class="filter ${filterStatus === k ? 'selected' : ''}" data-syl="filter-status" data-val="${k}">${l}</button>`).join('')}
          </div>
          <button type="button" class="text-button" data-syl="add-chapter">+ Add Chapter</button>
        </div>

        <div class="syl-list">
          ${chapters.map(ch => chapterRowHTML(ch)).join('') || '<div class="empty">No chapters match these filters.</div>'}
        </div>
      </section>
    `;
  }

  function chapterRowHTML(ch) {
    const p = chapterProgress(ch, state);
    const open = expandedId === ch.id;
    const statusLabel = { not_started: 'Not Started', running: 'Running', backlog: 'Backlog', completed: 'Completed' }[p.status];

    return `
      <div class="syl-chapter ${open ? 'open' : ''}">
        <div class="syl-ch-head">
          <button type="button" class="check ${p.status === 'completed' ? 'done' : ''}" data-syl="toggle-chapter-done" data-id="${esc(ch.id)}" aria-label="Mark ${esc(ch.title)} completed">${p.status === 'completed' ? '✓' : ''}</button>
          <button type="button" class="syl-ch-toggle" data-syl="expand" data-id="${esc(ch.id)}">
            <strong>${esc(ch.title)}</strong>
            <small>Class ${ch.classLevel} · ${esc(ch.subject)} · ${p.doneCount}/${p.total} topics (${p.percent}%)</small>
          </button>
          <span class="pill syl-pill-${p.status}">${statusLabel}</span>
        </div>
        <div class="syl-ch-actions">
          <button type="button" class="text-button" data-syl="set-running" data-id="${esc(ch.id)}">${p.status === 'running' ? '✓ Running' : 'Set Running'}</button>
          <button type="button" class="text-button" data-syl="toggle-backlog" data-id="${esc(ch.id)}">${p.status === 'backlog' ? 'Clear Backlog' : 'Add to Backlog → To-Do'}</button>
          <button type="button" class="text-button" data-syl="lecture-chapter" data-id="${esc(ch.id)}">Lecture Done ✓</button>
          <button type="button" class="text-button" data-syl="add-topic" data-id="${esc(ch.id)}">+ Topic</button>
        </div>
        ${open ? `
          <div class="syl-topics">
            ${(ch.topics || []).map(t => `
              <div class="syl-topic">
                <div class="syl-topic-head">
                  <strong>${esc(t.title)}</strong>
                  <button type="button" class="text-button" data-syl="add-subtopic" data-id="${esc(ch.id)}" data-topic="${esc(t.id)}">+ Subtopic</button>
                </div>
                ${(t.subtopics || []).length ? `
                  <div class="syl-subtopics">
                    ${t.subtopics.map(sub => `
                      <label class="syl-sub-row">
                        <input type="checkbox" data-syl-leaf="${esc(sub.id)}" data-chapter="${esc(ch.id)}" ${state.checked?.[sub.id] ? 'checked' : ''}>
                        <span>${esc(sub.title)}</span>
                      </label>
                    `).join('')}
                  </div>
                ` : `
                  <label class="syl-sub-row">
                    <input type="checkbox" data-syl-leaf="${esc(t.id)}" data-chapter="${esc(ch.id)}" ${state.checked?.[t.id] ? 'checked' : ''}>
                    <span>Topic completed</span>
                  </label>
                `}
              </div>
            `).join('')}
          </div>
        ` : ''}
      </div>
    `;
  }

  function openLectureDialog(preselectedChapterId = '') {
    const chapters = getMergedChapters(state);
    const chosenId = preselectedChapterId || chapters.find(c => chapterProgress(c, state).status === 'running')?.id || chapters[0]?.id;
    const ch = chapters.find(c => c.id === chosenId) || chapters[0];
    if (!ch) return;

    const topicCheckboxes = (c) => (c.topics || []).map(t => `
      <div class="mt"><strong>${esc(t.title)}</strong></div>
      ${(t.subtopics?.length ? t.subtopics : [{ id: t.id, title: t.title }]).map(sub => `
        <label class="syl-sub-row"><input type="checkbox" name="covered" value="${esc(sub.id)}" ${state.checked?.[sub.id] ? 'checked' : ''}><span>${esc(sub.title)}</span></label>
      `).join('')}
    `).join('');

    modal('What happened in today’s lecture?', `
      <form id="syl-lecture-form">
        <label>Running chapter
          <select name="chapterId" id="syl-lecture-chapter">
            ${chapters.map(c => `<option value="${esc(c.id)}" ${c.id === ch.id ? 'selected' : ''}>Cl ${c.classLevel} ${esc(c.subject)} · ${esc(c.title)}</option>`).join('')}
          </select>
        </label>
        <div id="syl-lecture-topics">${topicCheckboxes(ch)}</div>
        <label class="mt">Lecture summary / homework note<input name="note" maxlength="200" placeholder="e.g. Solved PYQs, read NCERT examples"></label>
        <button class="btn wide mt">Save Lecture Progress</button>
      </form>
    `);

    const sel = document.getElementById('syl-lecture-chapter');
    if (sel) {
      sel.onchange = () => {
        const picked = chapters.find(c => c.id === sel.value);
        const box = document.getElementById('syl-lecture-topics');
        if (picked && box) box.innerHTML = topicCheckboxes(picked);
      };
    }
  }

  function openAIPlanDialog() {
    modal('AI Weekly Study Plan & To-Dos', `
      <form id="syl-ai-plan-form">
        <label>Study priority
          <select name="focusMode">
            <option value="balanced">Balanced Class 11 + 12 JEE</option>
            <option value="backlog">Clear Backlog Chapters First</option>
            <option value="running">Deepen Running Chapters First</option>
          </select>
        </label>
        <label>Self-study hours per day<input name="dailyHours" type="number" min="1" max="12" value="4" required></label>
        <label>Preferred start hour (HH:MM)<input name="startHour" type="text" value="18:00" pattern="([01]?[0-9]|2[0-3]):[0-5][0-9]" required></label>
        <label>Extra preference note<input name="preferenceText" maxlength="160" placeholder="e.g. Keep Physics numericals at night"></label>
        <button class="btn wide mt">Generate Weekly Plan</button>
      </form>
    `);
  }

  async function click(el) {
    const a = el.dataset.syl;
    const id = el.dataset.id;
    if (a === 'filter-class') { filterClass = el.dataset.val; render(); return true; }
    if (a === 'filter-subject') { filterSubject = el.dataset.val; render(); return true; }
    if (a === 'filter-status') { filterStatus = el.dataset.val; render(); return true; }
    if (a === 'expand') { expandedId = expandedId === id ? '' : id; render(); return true; }

    if (a === 'toggle-chapter-done') {
      const ch = getMergedChapters(state).find(c => c.id === id);
      if (!ch) return true;
      const cur = chapterProgress(ch, state).status;
      commitState(setChapterStatus(state, id, cur === 'completed' ? 'running' : 'completed', ch));
      await putRecord(buildBacklogTaskSync(ch, false));
      render();
      toast(cur === 'completed' ? 'Chapter reopened.' : `${ch.title} marked Completed!`);
      return true;
    }

    if (a === 'set-running') {
      const ch = getMergedChapters(state).find(c => c.id === id);
      commitState(setChapterStatus(state, id, 'running', ch));
      await putRecord(buildBacklogTaskSync(ch, false));
      render();
      toast(`${ch.title} set as currently running.`);
      return true;
    }

    if (a === 'toggle-backlog') {
      const ch = getMergedChapters(state).find(c => c.id === id);
      if (!ch) return true;
      const isBacklog = chapterProgress(ch, state).status === 'backlog';
      commitState(setChapterStatus(state, id, isBacklog ? 'not_started' : 'backlog', ch));
      await putRecord(buildBacklogTaskSync(ch, !isBacklog));
      render();
      toast(!isBacklog ? 'Added to Backlog & Today’s To-Do list!' : 'Removed from Backlog & To-Do.');
      return true;
    }

    if (a === 'lecture-now' || a === 'lecture-chapter') {
      openLectureDialog(id || '');
      return true;
    }

    if (a === 'add-chapter') {
      modal('Add Chapter to JEE Syllabus', `
        <form id="syl-add-form" data-kind="chapter">
          <label>Class<select name="classLevel"><option value="11">Class 11</option><option value="12">Class 12</option></select></label>
          <label>Subject<select name="subject"><option>Physics</option><option>Chemistry</option><option>Maths</option></select></label>
          <label>Chapter Title<input name="title" maxlength="120" required placeholder="e.g. Fluid Dynamics Practice"></label>
          <button class="btn wide mt">Add Chapter</button>
        </form>
      `);
      return true;
    }

    if (a === 'add-topic') {
      modal('Add Topic', `
        <form id="syl-add-form" data-kind="topic" data-chapter="${esc(id)}">
          <label>Topic Title<input name="title" maxlength="120" required placeholder="e.g. Advanced PYQ Set"></label>
          <button class="btn wide mt">Add Topic</button>
        </form>
      `);
      return true;
    }

    if (a === 'add-subtopic') {
      modal('Add Subtopic', `
        <form id="syl-add-form" data-kind="subtopic" data-chapter="${esc(id)}" data-topic="${esc(el.dataset.topic || '')}">
          <label>Subtopic Title<input name="title" maxlength="120" required placeholder="e.g. Rotational Rolling Problems"></label>
          <button class="btn wide mt">Add Subtopic</button>
        </form>
      `);
      return true;
    }

    if (a === 'ai-week-plan') {
      openAIPlanDialog();
      return true;
    }

    if (a === 'discard-week-plan') { weeklyDraft = null; render(); return true; }

    if (a === 'apply-week-plan' && weeklyDraft) {
      for (const t of weeklyDraft.tasks) await putRecord(t);
      for (const b of weeklyDraft.blocks) {
        await putRecord({
          id: `schedule_ai_${b.date}_${b.time.replace(':', '')}_${uid().slice(0, 4)}`,
          type: 'schedule',
          title: b.title.slice(0, 120),
          time: b.time,
          minutes: b.minutes,
          days: [b.dayOfWeek],
          enabled: true,
          date: b.date
        });
      }
      weeklyDraft = null;
      render();
      toast('Weekly AI plan added to To-Dos & Schedule!');
      return true;
    }

    return false;
  }

  function change(el) {
    if (el.dataset?.sylLeaf) {
      const ch = getMergedChapters(state).find(c => c.id === el.dataset.chapter);
      commitState(toggleSyllabusLeaf(state, el.dataset.sylLeaf, ch));
      render();
      return true;
    }
    return false;
  }

  async function submit(form) {
    if (form.id === 'syl-add-form') {
      const f = new FormData(form);
      const kind = form.dataset.kind;
      const res = addCustomSyllabusItem(state, {
        kind,
        classLevel: f.get('classLevel'),
        subject: f.get('subject'),
        chapterId: form.dataset.chapter,
        topicId: form.dataset.topic,
        title: f.get('title')
      });
      commitState(res.state);
      if (form.dataset.chapter) expandedId = form.dataset.chapter;
      closeModal();
      render();
      toast('Added to JEE Syllabus.');
      return true;
    }

    if (form.id === 'syl-lecture-form') {
      const f = new FormData(form);
      commitState(logLectureCoverage(state, {
        chapterId: f.get('chapterId'),
        coveredIds: f.getAll('covered'),
        note: f.get('note')
      }));
      closeModal();
      render();
      toast('Lecture coverage saved!');
      return true;
    }

    if (form.id === 'syl-ai-plan-form') {
      const f = new FormData(form);
      closeModal();
      planning = true;
      render();
      try {
        weeklyDraft = await generateAIWeeklyStudyPlan(state, {
          focusMode: f.get('focusMode'),
          dailyHours: Number(f.get('dailyHours')),
          startHour: String(f.get('startHour') || '18:00'),
          preferenceText: String(f.get('preferenceText') || ''),
          localKey: getLocalKey(),
          model: getModel()
        });
      } finally {
        planning = false;
        render();
      }
      return true;
    }
    return false;
  }

  return { cardHTML, click, change, submit, openLectureDialog, getState: () => state };
}
