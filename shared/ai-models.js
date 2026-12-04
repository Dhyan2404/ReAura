import { escapeHTML as esc } from './core.js';

export const DEFAULT_AI_MODEL = 'gemini-2.5-flash-lite';

export const GEMINI_MODELS = [
  { id: 'gemini-2.5-flash-lite', label: 'Gemini 2.5 Flash-Lite · Fastest & lowest cost' },
  { id: 'gemini-2.5-flash', label: 'Gemini 2.5 Flash · Balanced & smart' },
  { id: 'gemini-2.5-pro', label: 'Gemini 2.5 Pro · Deepest reasoning' },
  { id: 'gemini-2.0-flash', label: 'Gemini 2.0 Flash · Fast stable' },
  { id: 'gemini-2.0-flash-lite', label: 'Gemini 2.0 Flash-Lite · Ultra-light' },
  { id: 'gemini-3-flash-preview', label: 'Gemini 3 Flash Preview · Next-gen fast' },
  { id: 'gemini-3.1-pro-preview', label: 'Gemini 3.1 Pro Preview · Next-gen pro' },
  { id: 'gemini-3.5-flash-lite', label: 'Gemini 3.5 Flash-Lite · Legacy default' },
  { id: '4hydrogen', label: '4Hydrogen · Gemini API model' }
];

/** Render a Gemini model dropdown select, preserving any custom saved model ID. */
export function modelSelectHTML(name = 'model', current = DEFAULT_AI_MODEL, id = '') {
  const selected = String(current || DEFAULT_AI_MODEL).trim() || DEFAULT_AI_MODEL;
  const list = GEMINI_MODELS.some(m => m.id === selected)
    ? GEMINI_MODELS
    : [{ id: selected, label: `${selected} (Custom)` }, ...GEMINI_MODELS];
  return `<select ${id ? `id="${esc(id)}"` : ''} name="${esc(name)}" required>${list
    .map(m => `<option value="${esc(m.id)}" ${m.id === selected ? 'selected' : ''}>${esc(m.label)}</option>`)
    .join('')}</select>`;
}

/** Shared Bring-Your-Own-Key (BYOK) free Gemini API key setup guide (zero billing needed). */
export const BYOK_GUIDE_HTML = `
  <div class="note" style="margin:10px 0 14px">
    <strong>BYOK · Bring Your Own Key (Zero Billing Required)</strong>
    <ol class="small muted" style="margin:6px 0 8px;padding-left:18px;line-height:1.65">
      <li>Open <a href="https://aistudio.google.com/apikey" target="_blank" rel="noopener" style="text-decoration:underline;font-weight:600">Google AI Studio (aistudio.google.com/apikey) ↗</a> and sign in with Gmail.</li>
      <li>Click <strong>Create API key</strong> and select any Google Cloud project (Google AI Studio’s free tier needs no billing card).</li>
      <li>Copy your <code>AIza…</code> key and paste it below.</li>
      <li>Your key stays <strong>only on this device</strong> and calls Gemini directly — no Firebase Blaze plan needed.</li>
    </ol>
    <a class="btn secondary small" href="https://aistudio.google.com/apikey" target="_blank" rel="noopener">Get Free Gemini API Key ↗</a>
  </div>
`;
