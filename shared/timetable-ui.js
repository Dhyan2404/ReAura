import { escapeHTML as esc, formatTimeDisplay } from './core.js';
import { importTimetablePdf, replacePdfTimetableRecords } from './timetable-pdf.js';

/** Shared PDF Weekly Timetable upload, preview, and apply controller for App and Extension. */
export function createTimetableUI(ctx) {
  let preview = null;
  let lastFile = null;
  let busy = false;
  let error = '';

  function card() {
    const batch = ctx.getBatchCode?.() || 'FR05';
    const fmt = ctx.getTimeFormat?.() || '12h';
    const needsFirstBatchConfirm = typeof localStorage !== 'undefined' && !localStorage.getItem('regain.batchChosen') && preview?.meta?.availableBatches?.length;
    return `<section class="card section-space pdf-timetable-card">
      <div class="card-header">
        <div>
          <span class="eyebrow">AUTO WEEKLY TIMETABLE</span>
          <h2>Import timetable PDF</h2>
        </div>
        <span class="pill">Only Batch ${esc(batch)}</span>
      </div>
      <p class="muted small">Upload your weekly PDF timetable to show <strong>only batch ${esc(batch)}</strong> (other batches stay hidden). Change batch anytime in Settings.</p>
      <div class="inline-row mt">
        <button type="button" class="btn ${busy ? 'secondary' : ''}" data-timetable-action="pick" ${busy ? 'disabled' : ''}>${busy ? 'Reading PDF timetable…' : 'Upload weekly PDF'}</button>
        <button type="button" class="btn ghost" data-timetable-action="go-settings">Change batch (${esc(batch)})</button>
      </div>
      <input id="timetable-pdf-input" type="file" accept="application/pdf,.pdf" class="hidden">
      ${error ? `<div class="note warn mt">${esc(error)}</div>` : ''}
      ${preview ? `<div class="pdf-preview mt">
        ${needsFirstBatchConfirm ? `<div class="note">
          <strong>First-time setup · Pick your default batch from this PDF:</strong>
          <div class="inline-row mt">
            <select id="pdf-first-batch">${preview.meta.availableBatches.map(b => `<option value="${esc(b)}" ${b === batch ? 'selected' : ''}>${esc(b)}</option>`).join('')}</select>
            <button type="button" class="btn" data-timetable-action="set-default-batch">Set as default batch</button>
          </div>
        </div>` : ''}
        <div class="note">
          <strong>Showing ONLY Batch ${esc(preview.meta.batchCode)} row</strong>${preview.meta.branch ? ` · ${esc(preview.meta.branch)}` : ''}${preview.meta.weekLabel ? ` · ${esc(preview.meta.weekLabel)}` : ''}
          <br>${preview.usedAI ? 'Extracted with Gemini AI' : 'Parsed offline from PDF text'}${preview.warning ? ` · ${esc(preview.warning)}` : ''}
        </div>
        <div class="pdf-day-grid">
          ${preview.schedules.map(s => `<div class="pdf-day-card">
            <div class="pdf-day-head"><strong>${esc(s.title)}</strong><span>${s.minutes}m</span></div>
            ${s.blocks.map(b => `<div class="pdf-slot ${b.isBreak ? 'is-break' : ''}">
              <span>${esc(formatTimeDisplay(b.start, fmt))} – ${esc(formatTimeDisplay(b.end, fmt))}</span>
              <strong>${esc(b.tag)}</strong>
            </div>`).join('')}
          </div>`).join('')}
        </div>
        <div class="inline-row mt">
          <button type="button" class="btn" data-timetable-action="apply">Apply weekly timetable (${preview.schedules.length} days)</button>
          <button type="button" class="btn ghost" data-timetable-action="discard">Discard preview</button>
        </div>
      </div>` : ''}
    </section>`;
  }

  async function handleFile(file, overrideBatch = '') {
    if (!file) return;
    lastFile = file;
    busy = true;
    error = '';
    ctx.render();
    try {
      const batchCode = overrideBatch || ctx.getBatchCode?.() || 'FR05';
      const timeZone = Intl.DateTimeFormat().resolvedOptions().timeZone || 'Asia/Kolkata';
      preview = await importTimetablePdf({
        file,
        batchCode,
        timeZone,
        localKey: ctx.getLocalKey?.() || '',
        model: ctx.getModel?.(),
        aiCaller: ctx.aiCaller
      });
      ctx.toast(`Loaded only ${batchCode} (${preview.schedules.length} days).`);
    } catch (e) {
      error = e.message || 'Could not read timetable PDF.';
      preview = null;
    } finally {
      busy = false;
      ctx.render();
    }
  }

  async function click(el) {
    const action = el.dataset.timetableAction;
    if (!action) return false;
    if (action === 'pick') {
      document.getElementById('timetable-pdf-input')?.click();
      return true;
    }
    if (action === 'go-settings') {
      ctx.goSettings?.();
      return true;
    }
    if (action === 'set-default-batch') {
      const sel = document.getElementById('pdf-first-batch');
      const picked = String(sel?.value || ctx.getBatchCode?.() || 'FR05').trim().toUpperCase();
      if (typeof localStorage !== 'undefined') localStorage.setItem('regain.batchChosen', '1');
      await ctx.setBatchCode?.(picked);
      if (lastFile) await handleFile(lastFile, picked);
      else ctx.render();
      ctx.toast(`Default batch set to ${picked}.`);
      return true;
    }
    if (action === 'discard') {
      preview = null;
      error = '';
      ctx.render();
      return true;
    }
    if (action === 'apply' && preview) {
      const plan = replacePdfTimetableRecords(ctx.records(), preview.schedules);
      await ctx.applyPlan(plan);
      const count = preview.schedules.length;
      const batch = preview.meta.batchCode;
      preview = null;
      error = '';
      ctx.render();
      ctx.toast(`Weekly timetable applied for ${batch} (${count} days).`);
      return true;
    }
    return false;
  }

  return { card, handleFile, click };
}
