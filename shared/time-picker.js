import { escapeHTML as esc, parseTime24, toTime24 } from './core.js';

function hourOptionsHTML(selected, format) {
  if (format === '24h') {
    return Array.from({ length: 24 }, (_, h) => {
      const label = String(h).padStart(2, '0');
      return `<option value="${h}" ${h === selected ? 'selected' : ''}>${label}</option>`;
    }).join('');
  }
  return Array.from({ length: 12 }, (_, i) => {
    const h = i + 1;
    return `<option value="${h}" ${h === selected ? 'selected' : ''}>${String(h).padStart(2, '0')}</option>`;
  }).join('');
}

function minuteOptionsHTML(selected) {
  return Array.from({ length: 60 }, (_, m) => {
    const label = String(m).padStart(2, '0');
    return `<option value="${m}" ${m === selected ? 'selected' : ''}>${label}</option>`;
  }).join('');
}

/** Render a dual 12h/24h time picker that stores canonical HH:MM in a hidden input. */
export function timePickerHTML({ id = '', name = 'time', value = '18:00', format = '12h', label = 'Time' } = {}) {
  const fmt = format === '24h' ? '24h' : '12h';
  const p = parseTime24(value);
  const hourSelected = fmt === '24h' ? p.h24 : p.hour12;
  return `<div class="time-picker" data-tp-format="${fmt}">
    <input type="hidden" ${id ? `id="${esc(id)}"` : ''} name="${esc(name)}" value="${esc(p.value)}" data-tp-value>
    <div class="time-picker-bar">
      <select class="tp-hour" aria-label="${esc(label)} hour">${hourOptionsHTML(hourSelected, fmt)}</select>
      <span class="tp-colon" aria-hidden="true">:</span>
      <select class="tp-min" aria-label="${esc(label)} minute">${minuteOptionsHTML(p.minute)}</select>
      <div class="tp-period" role="group" aria-label="AM or PM" ${fmt === '24h' ? 'hidden' : ''}>
        <button type="button" class="tp-ampm ${p.period === 'AM' ? 'selected' : ''}" data-tp-period="AM" aria-pressed="${p.period === 'AM'}">AM</button>
        <button type="button" class="tp-ampm ${p.period === 'PM' ? 'selected' : ''}" data-tp-period="PM" aria-pressed="${p.period === 'PM'}">PM</button>
      </div>
      <button type="button" class="tp-fmt" data-tp-toggle title="Switch between 12-hour and 24-hour">${fmt === '24h' ? '24H' : '12H'}</button>
    </div>
  </div>`;
}

/** Sync a time picker UI from a canonical HH:MM string and optional format. */
export function syncTimePicker(root, hhmm, nextFormat) {
  const picker = root?.classList?.contains('time-picker') ? root : root?.closest?.('.time-picker');
  if (!picker) return;
  const fmt = nextFormat === '24h' || nextFormat === '12h' ? nextFormat : (picker.dataset.tpFormat === '24h' ? '24h' : '12h');
  const p = parseTime24(hhmm);
  picker.dataset.tpFormat = fmt;
  const hidden = picker.querySelector('[data-tp-value]');
  if (hidden) hidden.value = p.value;
  const hourSelect = picker.querySelector('.tp-hour');
  const minSelect = picker.querySelector('.tp-min');
  if (hourSelect) hourSelect.innerHTML = hourOptionsHTML(fmt === '24h' ? p.h24 : p.hour12, fmt);
  if (minSelect) minSelect.value = String(p.minute);
  const periodWrap = picker.querySelector('.tp-period');
  if (periodWrap) periodWrap.hidden = fmt === '24h';
  picker.querySelectorAll('[data-tp-period]').forEach(btn => {
    const active = btn.dataset.tpPeriod === p.period;
    btn.classList.toggle('selected', active);
    btn.setAttribute('aria-pressed', String(active));
  });
  const toggleBtn = picker.querySelector('[data-tp-toggle]');
  if (toggleBtn) toggleBtn.textContent = fmt === '24h' ? '24H' : '12H';
}

function updateFromControls(picker) {
  const fmt = picker.dataset.tpFormat === '24h' ? '24h' : '12h';
  const hour = picker.querySelector('.tp-hour')?.value ?? '18';
  const min = picker.querySelector('.tp-min')?.value ?? '0';
  const period = picker.querySelector('[data-tp-period].selected')?.dataset.tpPeriod || 'PM';
  const next = toTime24(hour, min, period, fmt);
  const hidden = picker.querySelector('[data-tp-value]');
  if (hidden) {
    hidden.value = next;
    hidden.dispatchEvent(new Event('change', { bubbles: true }));
  }
}

let wired = false;

/** Attach delegated event listeners once for all .time-picker widgets on the page. */
export function wireTimePickerEvents({ onFormatChange } = {}) {
  if (wired) return;
  wired = true;
  document.addEventListener('change', e => {
    if (!e.target.matches('.tp-hour, .tp-min')) return;
    const picker = e.target.closest('.time-picker');
    if (picker) updateFromControls(picker);
  });
  document.addEventListener('click', e => {
    const periodBtn = e.target.closest('[data-tp-period]');
    if (periodBtn) {
      const picker = periodBtn.closest('.time-picker');
      if (!picker) return;
      picker.querySelectorAll('[data-tp-period]').forEach(b => {
        const active = b === periodBtn;
        b.classList.toggle('selected', active);
        b.setAttribute('aria-pressed', String(active));
      });
      updateFromControls(picker);
      return;
    }
    const toggleBtn = e.target.closest('[data-tp-toggle]');
    if (toggleBtn) {
      const picker = toggleBtn.closest('.time-picker');
      if (!picker) return;
      const nextFormat = picker.dataset.tpFormat === '24h' ? '12h' : '24h';
      const currentVal = picker.querySelector('[data-tp-value]')?.value || '18:00';
      syncTimePicker(picker, currentVal, nextFormat);
      onFormatChange?.(nextFormat);
    }
  });
}
