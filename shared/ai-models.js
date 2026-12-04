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
