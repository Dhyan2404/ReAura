// Custom & built-in wallpaper manager for Web, Desktop, and Chrome Extension.
const PRESET_KEY = 'reaura.bgPreset.v1';
const CUSTOM_KEY = 'reaura.bgCustom.v1';
const DIM_KEY = 'reaura.bgDim.v1';

export const BG_PRESETS = [
  { id: 'none', name: 'Pure Theme', hint: 'Crisp OLED / Gradient' },
  { id: 'titanium', name: 'Black Titanium', hint: 'Architectural dark curves', url: 'media/intro-bg.jpg' },
  { id: 'liquid', name: 'Obsidian Liquid', hint: 'Moody fluid glass flow', url: 'media/bg-liquid.jpg' },
  { id: 'aurora', name: 'Emerald Aurora', hint: 'Deep forest night glow', gradient: 'radial-gradient(ellipse at 80% 10%, rgba(16,185,129,0.34), transparent 56%), radial-gradient(ellipse at 15% 88%, rgba(56,189,248,0.22), transparent 60%), linear-gradient(155deg, #020c0a, #041714 55%, #070b14)' },
  { id: 'sunset', name: 'Warm Library', hint: 'Muted espresso amber mesh', gradient: 'radial-gradient(ellipse at 82% 14%, rgba(245,158,11,0.28), transparent 55%), radial-gradient(ellipse at 12% 90%, rgba(190,24,93,0.20), transparent 58%), linear-gradient(155deg, #0d0908, #19100e 52%, #0c0912)' },
  { id: 'custom', name: 'Custom Image', hint: 'Your uploaded photo' },
];

export function getBgState() {
  try {
    return {
      preset: localStorage.getItem(PRESET_KEY) || 'none',
      customUrl: localStorage.getItem(CUSTOM_KEY) || '',
      dim: Math.max(0, Math.min(85, Number(localStorage.getItem(DIM_KEY) ?? 45))),
    };
  } catch {
    return { preset: 'none', customUrl: '', dim: 45 };
  }
}

export function setBgPreset(id) {
  try { localStorage.setItem(PRESET_KEY, id || 'none'); } catch {}
}

export function setBgDim(dim) {
  const n = Math.max(0, Math.min(85, Math.round(Number(dim) || 0)));
  try { localStorage.setItem(DIM_KEY, String(n)); } catch {}
  return n;
}

export function setCustomBgDataUrl(dataUrl) {
  try {
    if (dataUrl) {
      localStorage.setItem(CUSTOM_KEY, dataUrl);
      localStorage.setItem(PRESET_KEY, 'custom');
    } else {
      localStorage.removeItem(CUSTOM_KEY);
      if (localStorage.getItem(PRESET_KEY) === 'custom') localStorage.setItem(PRESET_KEY, 'none');
    }
  } catch {}
}

export function compressWallpaperFile(file, maxDim = 1280) {
  return new Promise((resolve, reject) => {
    if (!file) return reject(new Error('No wallpaper selected.'));
    const reader = new FileReader();
    reader.onerror = () => reject(new Error('Could not read file.'));
    reader.onload = () => {
      const img = new Image();
      img.onerror = () => reject(new Error('Unsupported image format.'));
      img.onload = () => {
        const s = Math.min(1, maxDim / Math.max(img.width || 1, img.height || 1));
        const w = Math.max(200, Math.round(img.width * s));
        const h = Math.max(200, Math.round(img.height * s));
        const canvas = document.createElement('canvas');
        canvas.width = w;
        canvas.height = h;
        canvas.getContext('2d').drawImage(img, 0, 0, w, h);
        resolve(canvas.toDataURL('image/jpeg', 0.80));
      };
      img.src = reader.result;
    };
    reader.readAsDataURL(file);
  });
}

export function applyWebBackground(theme = 'bw') {
  const host = typeof document !== 'undefined' && document.getElementById('liquid-scene');
  if (!host) return;
  const st = getBgState();
  const preset = BG_PRESETS.find(p => p.id === st.preset) || BG_PRESETS[0];
  let layer = host.querySelector('.custom-bg-layer');
  let scrim = host.querySelector('.custom-bg-scrim');
  if (!layer) {
    layer = document.createElement('div');
    layer.className = 'custom-bg-layer';
    host.appendChild(layer);
    scrim = document.createElement('div');
    scrim.className = 'custom-bg-scrim';
    host.appendChild(scrim);
  }
  const hasPhoto = (st.preset === 'custom' && st.customUrl) || preset.url;
  const imgUrl = st.preset === 'custom' ? st.customUrl : preset.url;
  if (st.preset === 'none' || (st.preset === 'custom' && !st.customUrl)) {
    layer.style.backgroundImage = '';
    layer.style.opacity = '0';
    scrim.style.opacity = '0';
  } else if (hasPhoto && imgUrl) {
    layer.style.backgroundImage = `url("${imgUrl}")`;
    layer.style.opacity = '1';
    const isLight = theme === 'light';
    scrim.style.background = isLight ? `rgba(244,247,252,${(st.dim / 100).toFixed(2)})` : `rgba(4,6,11,${(st.dim / 100).toFixed(2)})`;
    scrim.style.opacity = '1';
  } else if (preset.gradient) {
    layer.style.backgroundImage = preset.gradient;
    layer.style.opacity = '1';
    scrim.style.background = `rgba(2,4,8,${Math.max(0.08, st.dim / 200).toFixed(2)})`;
    scrim.style.opacity = '1';
  }
}

export function wallpaperPickerHTML() {
  const st = getBgState();
  return `
    <div class="bg-picker-block">
      <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;margin:14px 0 8px">
        <strong style="font-size:14px">App Background</strong>
        <button type="button" class="btn secondary" data-action="pick-custom-bg" style="min-height:36px;padding:6px 12px;font-size:12px">+ Custom Photo</button>
      </div>
      <div class="bg-preset-row">
        ${BG_PRESETS.filter(p => p.id !== 'custom' || st.customUrl).map(p => `
          <button type="button" class="bg-preset-pill ${st.preset === p.id ? 'selected' : ''}" data-action="set-bg-preset" data-bg="${p.id}">
            <strong>${p.name}</strong>
            <small>${p.hint}</small>
          </button>
        `).join('')}
      </div>
      <div class="form-field" style="margin-top:12px">
        <label for="bg-dim-range">Background dim (${st.dim}%)</label>
        <input id="bg-dim-range" type="range" min="0" max="85" step="5" value="${st.dim}">
      </div>
      <input type="file" id="custom-bg-input" accept="image/*" class="hidden" aria-label="Choose custom background">
    </div>
  `;
}
