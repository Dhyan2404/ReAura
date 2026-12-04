import { scheduleGlass } from './liquid-glass.js';
import { resolveBlockContext } from './blocked-model.js';
import { formatClock, formatMinutes } from '../shared/core.js';

chrome.runtime.sendMessage({ type: 'BLOCK_LOG' }).catch(() => {});

const params = new URL(location.href).searchParams;
const backBtn = document.getElementById('back-home');
const dashBtn = document.getElementById('dashboard');
const breakBtn = document.getElementById('break-pass');
const closeBtn = document.getElementById('close-tab');
const tasksEl = document.getElementById('gate-tasks');
const sessionEl = document.getElementById('session');
const breakStatusEl = document.getElementById('break-status');

let currentData = { settings: {}, state: {} };
let blockCtx = resolveBlockContext(params, {}, {});

function applyTheme() {
  const s = currentData.settings || {};
  const theme = s.ecosystemTheme || 'dark';
  document.documentElement.dataset.theme = theme === 'system' ? (matchMedia('(prefers-color-scheme:dark)').matches ? 'dark' : 'light') : theme;
  document.documentElement.dataset.reduced = String(!!s.reducedMotion);
  const frost = Number.isFinite(Number(s.glassFrost)) ? Number(s.glassFrost) : 60;
  document.documentElement.style.setProperty('--dh-glass-blur', `${Math.round(frost * 0.28)}px`);
  scheduleGlass();
}

function renderState() {
  blockCtx = resolveBlockContext(params, currentData.settings || {}, currentData.state || {}, Date.now());
  document.getElementById('reason').textContent = blockCtx.reason;
  backBtn.textContent = blockCtx.backAction.label;
  document.getElementById('streak-pill').textContent = blockCtx.sessionSummary.streak
    ? `${blockCtx.sessionSummary.streak}D STREAK`
    : (blockCtx.sessionSummary.strict ? 'STRICT LOCK' : 'ENFORCED');

  const g = blockCtx.sessionSummary;
  document.getElementById('goal-summary').textContent = `${formatMinutes(g.todayMinutes)} of ${formatMinutes(g.goalMinutes)} today`;
  document.getElementById('goal-pct').textContent = `${g.goalPercent}%`;
  document.getElementById('goal-bar').style.width = `${g.goalPercent}%`;

  if (g.active) {
    sessionEl.hidden = false;
    const clock = formatClock(g.remainingMs, g.mode === 'stopwatch');
    sessionEl.textContent = `${g.subject} · ${g.strict ? 'strict focus' : g.paused ? 'paused' : 'focusing'} · ${clock}`;
  } else {
    sessionEl.hidden = true;
  }

  breakBtn.hidden = !blockCtx.exceptionHost;
  breakBtn.disabled = !blockCtx.canTakeBreak;
  breakBtn.title = blockCtx.canTakeBreak ? 'Pause blocking on this site for 5 minutes' : 'Disabled during strict focus';

  if (blockCtx.tasks.length) {
    tasksEl.hidden = false;
    tasksEl.innerHTML = `<div class="gate-tasks-head"><span>UP NEXT</span><small>${blockCtx.tasks.length} remaining</small></div>` +
      blockCtx.tasks.map(t => `<label class="gate-task-row"><input type="checkbox" data-task-id="${t.id}"><span></span></label>`).join('');
    tasksEl.querySelectorAll('.gate-task-row span').forEach((span, i) => {
      span.textContent = blockCtx.tasks[i].text;
    });
  } else {
    tasksEl.hidden = true;
  }
}

backBtn.onclick = () => {
  if (blockCtx.backAction.kind === 'navigate' && blockCtx.backAction.url) {
    location.href = blockCtx.backAction.url;
    return;
  }
  if (history.length > 1) {
    history.back();
  } else {
    location.href = chrome.runtime.getURL('home.html');
  }
};

dashBtn.onclick = () => {
  location.href = chrome.runtime.getURL('home.html');
};

closeBtn.onclick = async () => {
  try {
    if (chrome.tabs?.getCurrent) {
      const tab = await chrome.tabs.getCurrent();
      if (tab?.id) {
        await chrome.tabs.remove(tab.id);
        return;
      }
    }
  } catch {}
  window.close();
  location.href = chrome.runtime.getURL('home.html');
};

breakBtn.onclick = async () => {
  if (!blockCtx.canTakeBreak || !blockCtx.exceptionHost) return;
  breakBtn.disabled = true;
  try {
    await chrome.runtime.sendMessage({
      type: 'FOCUS_EXCEPTION_ADD',
      host: blockCtx.exceptionHost,
      minutes: 5,
      reason: '5-minute mindful break from block screen'
    });
    breakStatusEl.textContent = '5-minute pass granted. Redirecting back…';
    if (blockCtx.backAction.url) location.href = blockCtx.backAction.url;
    else history.back();
  } catch (e) {
    breakStatusEl.textContent = e.message || 'Could not grant break pass.';
    breakBtn.disabled = false;
  }
};

tasksEl.addEventListener('change', async e => {
  const id = e.target?.dataset?.taskId;
  if (!id) return;
  try {
    currentData = await chrome.runtime.sendMessage({ type: 'TASK_TOGGLE', id });
    renderState();
  } catch {}
});

chrome.runtime.sendMessage({ type: 'GET' }).then(data => {
  if (data && !data.error) currentData = data;
  applyTheme();
  renderState();
}).catch(() => {
  applyTheme();
  renderState();
});

setInterval(() => {
  if (currentData?.state?.timer?.phase === 'focus') renderState();
}, 1000);

matchMedia('(prefers-color-scheme:dark)').addEventListener('change', applyTheme);
