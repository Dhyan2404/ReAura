import liquidGL from './vendor/liquidgl/liquidGL.js';
// Decorative lenses inspired by AndroidLiquidGlass: specular rims, chromatic dispersion & dynamic frost.
window.__liquidGLStaticScene__ = true;
window.__liquidGLDisableWorker__ = true; // MV3 forbids blob workers; static scene needs none.
const lenses = new Map();
let scene, scheduled = 0, renderFrame = 0, disabled = false, disposed = false, pointerWired = false;

function requestRender() {
  if (disposed || document.hidden || renderFrame) return;
  renderFrame = requestAnimationFrame(() => {
    renderFrame = 0;
    if (!disposed && !document.hidden) window.__liquidGLRenderer__?.render();
  });
}

const selector = '.sidebar,#mobile-nav,.gate-card,#my-root>.glass,.v4-hero';

function release(el) {
  const entry = lenses.get(el);
  if (!entry) return;
  try { entry.lens?.destroy(); } catch {}
  entry.plate.remove();
  el.classList.remove('liquid-ready');
  lenses.delete(el);
}

function eligible(el) {
  const b = el.getBoundingClientRect();
  return b.width > 0 && b.height > 0 && b.bottom > 0 && b.top < innerHeight && b.right > 0 && b.left < innerWidth;
}

function ensureScene() {
  if (scene) return;
  scene = document.createElement('div');
  scene.id = 'liquid-scene';
  scene.setAttribute('aria-hidden', 'true');
  scene.innerHTML = '<i class="scene-orb orb-a"></i><i class="scene-orb orb-b"></i><i class="scene-orb orb-c"></i><i class="scene-ribbon ribbon-a"></i><i class="scene-ribbon ribbon-b"></i><i class="scene-ribbon ribbon-c"></i>';
  document.body.prepend(scene);
}

function wirePointerSpecular() {
  if (pointerWired) return;
  pointerWired = true;
  let raf = 0;
  document.addEventListener('pointermove', e => {
    if (raf) return;
    const target = e.target?.closest?.('.liquid-surface, .card, .gate-card');
    if (!target) return;
    raf = requestAnimationFrame(() => {
      raf = 0;
      const rect = target.getBoundingClientRect();
      if (!rect.width || !rect.height) return;
      target.style.setProperty('--lg-mx', `${Math.round(((e.clientX - rect.left) / rect.width) * 100)}%`);
      target.style.setProperty('--lg-my', `${Math.round(((e.clientY - rect.top) / rect.height) * 100)}%`);
    });
  }, { passive: true });
}

function currentFrost() {
  const raw = parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--dh-glass-blur'));
  if (!Number.isFinite(raw)) return 0.06;
  return Math.max(0, Math.min(0.2, raw / 140));
}

function reconcile() {
  scheduled = 0;
  if (disposed) return;
  ensureScene();
  wirePointerSpecular();
  const fallback = disabled || matchMedia('(forced-colors: active)').matches || matchMedia('(prefers-reduced-transparency: reduce)').matches || document.hidden || document.documentElement.dataset.glass === 'simple';
  const all = [...document.querySelectorAll(selector)].filter(el => !el.closest('#dialog') && !el.parentElement?.closest('.card,.v4-hero,.gate-card'));
  all.forEach(el => el.classList.add('liquid-surface'));
  const desired = fallback ? [] : all.filter(eligible).slice(0, 6);
  for (const el of lenses.keys()) {
    if (!desired.includes(el) || !el.isConnected || !lenses.get(el).plate.isConnected) release(el);
  }
  const theme = document.documentElement.dataset.theme;
  const tint = theme === 'light'
    ? 'rgba(239,245,255,0.32)'
    : theme === 'bw'
      ? 'rgba(18,18,18,0.42)'
      : 'rgba(18,36,61,0.34)';
  const frost = currentFrost();

  for (const el of desired) {
    if (lenses.has(el)) continue;
    const plate = document.createElement('div');
    plate.className = 'liquid-lens';
    plate.setAttribute('aria-hidden', 'true');
    plate.setAttribute('data-liquid-ignore', '');
    plate.id = 'lg-' + Math.random().toString(36).slice(2);
    el.prepend(plate);
    const entry = { plate, lens: null };
    lenses.set(el, entry);
    try {
      entry.lens = liquidGL({
        target: '#' + plate.id,
        snapshot: '#liquid-scene',
        content: false,
        resolution: Math.min(devicePixelRatio || 1, 1.5),
        engine: 'webgl2',
        zIndex: 1,
        refraction: 0.038,
        aberration: 0.0085,
        bevelDepth: 0.22,
        bevelWidth: 0.11,
        frost,
        shadow: false,
        specular: true,
        reveal: 'none',
        tilt: false,
        interaction: 'none',
        tint,
        on: {
          init: lens => {
            if (disposed || !el.isConnected || lenses.get(el) !== entry || document.hidden) return;
            el.classList.add('liquid-ready');
            const canvas = lens.renderer?.canvas;
            if (canvas && !canvas.dataset.regainGlass) {
              canvas.dataset.regainGlass = 'true';
              canvas.setAttribute('aria-hidden', 'true');
              canvas.addEventListener('webglcontextlost', () => {
                if (canvas.isConnected) {
                  disabled = true;
                  scheduleGlass();
                }
              }, { once: true });
            }
            document.documentElement.dataset.glassRenderer = lens.renderer?.backend ? 'gpu' : 'css';
            requestRender();
          }
        }
      });
    } catch {
      release(el);
      disabled = true;
    }
  }
  if (fallback || disabled) document.documentElement.dataset.glassRenderer = 'css';
  else requestRender();
}

export function scheduleGlass() {
  if (disposed) return;
  clearTimeout(scheduled);
  scheduled = setTimeout(reconcile, 90);
}

export function refreshGlass() {
  document.documentElement.dataset.glassRenderer = 'css';
  for (const el of [...lenses.keys()]) release(el);
  scheduleGlass();
}

export function disposeGlass() {
  disposed = true;
  clearTimeout(scheduled);
  cancelAnimationFrame(renderFrame);
  renderFrame = 0;
  for (const el of [...lenses.keys()]) release(el);
  scene?.remove();
  scene = null;
}

function scrollGlass() {
  const active = scrollY > 6 ? 'scrolled' : 'top';
  if (document.documentElement.dataset.scrollEdge !== active) document.documentElement.dataset.scrollEdge = active;
  if (!document.getElementById('mobile-nav')) {
    requestRender();
    scheduleGlass();
  }
}

window.addEventListener('scroll', scrollGlass, { passive: true });
scrollGlass();
window.addEventListener('resize', requestRender, { passive: true });
window.addEventListener('resize', scheduleGlass, { passive: true });
document.addEventListener('visibilitychange', scheduleGlass);
window.addEventListener('pagehide', disposeGlass);

let materialKey = '';
new MutationObserver(() => {
  const key = ['theme', 'glass'].map(k => document.documentElement.dataset[k]).join('|');
  if (key !== materialKey) {
    materialKey = key;
    refreshGlass();
  }
}).observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme', 'data-glass'] });

window.addEventListener('pageshow', event => {
  if (event.persisted) {
    disposed = false;
    scheduleGlass();
  }
});

document.documentElement.dataset.glassRenderer = 'css';
scheduleGlass();
matchMedia('(forced-colors: active)').addEventListener('change', refreshGlass);
matchMedia('(prefers-reduced-transparency: reduce)').addEventListener('change', refreshGlass);
