const STORAGE_KEY = 'regain.helloIntroSeen.v1';

const HELLO_EN_PATHS = [
  'M-109.06069946289062,95.92639923095703 C1.9544999599456787,157.6403045654297 103.11389923095703,236.9969940185547 217.881103515625,372.07550048828125 C296,464.2846984863281 337.9999084472656,569.5725708007812 340,642.1939697265625 C341,696.1920166015625 314.6702880859375,737.156005859375 266,737.156005859375 C212,737.156005859375 178,696.1920166015625 157,602.1610107421875 C134,498.82000732421875 117,380.239990234375 74,0',
  'M78.21453094482422,37.160953521728516 C100.22924041748047,230.68260192871094 184,372 291,372 C355,372 395.6745910644531,321 384.1253967285156,248 C377.6238098144531,205 370.0873107910156,161 361.3063049316406,110 C351.0714111328125,46 380.3254089355469,-4 468.96173095703125,-4 C598.2246704101562,-4 739.2435302734375,67.83381652832031 811.4124145507812,179.0941619873047 C836,217 846,251 847,284 C848,344 814,389 754,389 C678,389 620,303 620,193 C620,75 684,-8 819.9180908203125,-8 C1004.7244873046875,-8 1209.4246826171875,213.84754943847656 1303.4808349609375,461.42327880859375 C1330.037353515625,531.3258056640625 1340,596.2349243164062 1340,641.593994140625 C1340,695.3764038085938 1323,736.673583984375 1275,736.673583984375 C1228,736.673583984375 1197,700.1784057617188 1169,642.5543823242188 C1136.1939697265625,575.7216186523438 1111.927734375,479.32598876953125 1102,370.3599853515625 C1077,96.94000244140625 1133,-4 1266.152099609375,-4 C1427.6083984375,-4 1607.1151123046875,220.92921447753906 1698.771728515625,462.18878173828125 C1725.037353515625,531.3258056640625 1735,596.2349243164062 1735,641.593994140625 C1735,695.3764038085938 1718,736.673583984375 1670,736.673583984375 C1623,736.673583984375 1592,700.1784057617188 1564,642.5543823242188 C1531.1939697265625,575.7216186523438 1506.927734375,479.32598876953125 1497,370.3599853515625 C1472,96.94000244140625 1528,-4 1646.906005859375,-4 C1765.623779296875,-4 1830.114990234375,99.48485565185547 1868.77880859375,209.3712158203125 C1907,318 1954,385 2052,385 C2133,385 2197,325 2197,212 C2197,87 2115.90087890625,-7 2013.41845703125,-8 C1923.234130859375,-9 1864,64 1870,174 C1877,296 1951,385 2048,385 C2104,385 2151.03564453125,360.1071472167969 2188,333 C2288.21435546875,259.8928527832031 2365.4287109375,305.0714416503906 2395,377.3571472167969'
];

const HELLO_HI_PATHS = [
  'M148,413 C191.9613037109375,399.0122985839844 221,363.4808044433594 221,310 C221,252 180,207 125,207 C74,207 37,243 37,296 C37,371.625 103.00070190429688,420 205,417 C307.9993896484375,414 395.1940002441406,357.94769287109375 462.27020263671875,271.68231201171875',
  'M515.2055053710938,640.3654174804688 C478.7607116699219,397.39300537109375 449.9226989746094,172.48890686035156 427.38238525390625,-50.3916015625',
  'M849.9161987304688,651.1098022460938 C852.17578125,542.0632934570312 850.93701171875,462.6221008300781 843.1148071289062,372.4389953613281 C831.5830078125,239.4864044189453 783.6737060546875,158.65420532226562 706.3648681640625,158.65420532226562 C659.4534912109375,158.65420532226562 625.3939208984375,190.0135040283203 625.3939208984375,238.11180114746094 C625.3939208984375,303.3052978515625 686.0765991210938,355.46148681640625 797.9151611328125,351.043701171875 C903.5411376953125,346.8713073730469 1011.497802734375,312.81109619140625 1086.0015869140625,243.64889526367188',
  'M1143.8330078125,654.775390625 C1106.62158203125,412.3577880859375 1076.0614013671875,180.14309692382812 1054.73046875,-42.3916015625',
  'M1484.206298828125,654.72998046875 C1568.29833984375,606.2442016601562 1621.8236083984375,499.24371337890625 1621.8236083984375,396.5723876953125 C1621.8236083984375,271.39068603515625 1538.67236328125,189 1421.8236083984375,189 C1308.0948486328125,189 1231.1029052734375,267.7770080566406 1256.8236083984375,331 C1278.3321533203125,383.86920166015625 1352.943115234375,385.5563049316406 1412.8236083984375,337 C1487.125,276.75 1516.8270263671875,143.9499969482422 1528.8236083984375,-35',
  'M1603.191650390625,301.98583984375 C1662.073974609375,278.72955322265625 1747.0185546875,274.7247314453125 1824.642578125,292.89703369140625',
  'M2221.82373046875,662.3325805664062 C2180.82373046875,414.54559326171875 2146.82373046875,183.26089477539062 2120.82373046875,-42',
  'M2140.86181640625,120.98700714111328 C2161.3857421875,278.66741943359375 2107.806396484375,403 1977.8236083984375,403 C1880.8236083984375,403 1805.8236083984375,312 1805.8236083984375,199 C1805.8236083984375,117 1835.8236083984375,27 1891.8236083984375,-36',
  'M2077.867919921875,834.4241333007812 C1934.2354736328125,844.1658325195312 1890.8643798828125,886.9712524414062 1890.8643798828125,930.74462890625 C1890.8643798828125,965.7967529296875 1922.5157470703125,989.1245727539062 1966.02099609375,987.4231567382812 C2065.895751953125,983.7774658203125 2165.322998046875,875.1155395507812 2216.171875,733.6319580078125',
  'M7.1930999755859375,660.1329956054688 C101.7603988647461,659.36181640625 215,658 361.5357360839844,658 C509.86846923828125,658 816.0955810546875,657.80419921875 999.2918090820312,658.0155029296875 C1166.410888671875,658.2083129882812 1575.82421875,658.7503051757812 1801.909912109375,658.74609375 C2017.107666015625,658.7421264648438 2205.16455078125,661.0795288085938 2382.82373046875,665.75732421875'
];

const TUTORIAL_SLIDES = [
  {
    eyebrow: 'TIME & FOCUS TIMER',
    title: 'Track study time effortlessly',
    body: 'See live session time in 12h or 24h clock format across Pomodoro, Deep Focus, and Stopwatch. Super Battery Saver keeps 0% drain.',
    kind: 'focus'
  },
  {
    eyebrow: 'ON-DEVICE BLOCKING',
    title: 'Block Shorts, Reels & distractions',
    body: 'Lock distracting apps, YouTube Shorts, and Instagram Reels when a timer runs. Blocking checks stay 100% private on your phone.',
    kind: 'privacy'
  },
  {
    eyebrow: 'JEE SYLLABUS & FR05 TIMETABLE',
    title: 'Your entire JEE syllabus mapped',
    body: 'Match weekly coaching PDFs directly to your FR05 batch row, tick off 10+ topics per chapter, and queue backlogs straight to To-Dos.',
    kind: 'syllabus'
  },
  {
    eyebrow: 'SYSTEM THEME & LIQUID GLASS',
    title: 'Adapts to your look',
    body: 'Switch seamlessly between System, Dark, Light, or Black & White OLED contrast paired with adjustable frosted Liquid Glass.',
    kind: 'theme'
  },
  {
    eyebrow: 'SPOTLIGHT LEADERBOARD',
    title: 'Most Focused vs Most Distracted',
    body: 'Our redesigned Leaderboard spotlights ONLY the #1 Most Time Focused champion and the Most Distracted person across synced devices.',
    kind: 'leaderboard'
  }
];

export function shouldShowHelloIntro() {
  try { return !localStorage.getItem(STORAGE_KEY); } catch { return false; }
}

function injectIntroStyles() {
  if (document.getElementById('reaura-hello-styles')) return;
  const st = document.createElement('style');
  st.id = 'reaura-hello-styles';
  st.textContent = `
    @keyframes reauraBgDrift {
      0%   { transform: scale(1.04) translate3d(-1.4%, -1.0%, 0); }
      50%  { transform: scale(1.13) translate3d(1.6%, 1.2%, 0); }
      100% { transform: scale(1.04) translate3d(-1.4%, -1.0%, 0); }
    }
    @keyframes reauraSheenSweep {
      0%   { transform: translateX(-140%) skewX(-22deg); opacity: 0; }
      20%  { opacity: 0.75; }
      80%  { opacity: 0.55; }
      100% { transform: translateX(220%) skewX(-22deg); opacity: 0; }
    }
    @keyframes reauraGlassReveal {
      0%   { opacity: 0; filter: blur(18px); transform: scale(1.10) translateY(8px); letter-spacing: 0.09em; }
      100% { opacity: 1; filter: blur(0px); transform: scale(1.00) translateY(0px); letter-spacing: -0.025em; }
    }
    #reaura-hello-intro {
      font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'SF Pro Display', system-ui, sans-serif;
    }
    .reaura-glass-pill-btn {
      position: relative;
      overflow: hidden;
      border-radius: 999px;
      border: 1px solid rgba(255, 255, 255, 0.28);
      background: linear-gradient(145deg, rgba(255,255,255,0.16), rgba(255,255,255,0.05));
      backdrop-filter: blur(22px) saturate(160%);
      -webkit-backdrop-filter: blur(22px) saturate(160%);
      box-shadow: inset 0 1px 1px rgba(255,255,255,0.45), 0 10px 28px rgba(4, 9, 26, 0.35);
      color: rgba(246, 250, 255, 0.94);
      cursor: pointer;
      transition: transform 220ms cubic-bezier(0.22,1,0.36,1), background 220ms ease, border-color 220ms ease;
    }
    .reaura-glass-pill-btn:hover { transform: translateY(-1px) scale(1.02); border-color: rgba(255,255,255,0.48); }
    .reaura-glass-pill-btn:active { transform: scale(0.96); }
    .reaura-liquid-capsule {
      position: relative;
      overflow: hidden;
      border-radius: 32px;
      padding: 32px 36px;
      border: 1px solid rgba(255, 255, 255, 0.28);
      background: linear-gradient(150deg, rgba(255,255,255,0.14) 0%, rgba(168,210,255,0.06) 52%, rgba(255,255,255,0.04) 100%);
      backdrop-filter: blur(36px) saturate(185%);
      -webkit-backdrop-filter: blur(36px) saturate(185%);
      box-shadow: inset 0 1.5px 1px rgba(255,255,255,0.52), inset 0 -1px 1px rgba(130,190,255,0.22), 0 30px 72px rgba(3, 8, 24, 0.62);
    }
    .reaura-liquid-capsule::after {
      content: '';
      position: absolute;
      inset: 0;
      width: 48%;
      background: linear-gradient(90deg, transparent, rgba(255,255,255,0.26), transparent);
      transform: translateX(-140%) skewX(-22deg);
      pointer-events: none;
    }
    .reaura-liquid-capsule.sheen-active::after {
      animation: reauraSheenSweep 1500ms cubic-bezier(0.22, 1, 0.36, 1) 240ms forwards;
    }
    .reaura-glass-title {
      font-size: clamp(32px, 5.4vw, 46px);
      font-weight: 700;
      line-height: 1.15;
      background: linear-gradient(165deg, rgba(255,255,255,0.96) 0%, rgba(196,228,255,0.68) 54%, rgba(255,255,255,0.94) 100%);
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
      text-shadow: 0 4px 28px rgba(138, 198, 255, 0.36);
    }
    .reaura-glass-title.reveal-on {
      animation: reauraGlassReveal 1050ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
    }
    .reaura-tut-chip {
      padding: 8px 13px;
      border-radius: 14px;
      font-size: 12.5px;
      font-weight: 500;
      border: 1px solid rgba(255,255,255,0.20);
      background: rgba(255,255,255,0.07);
      color: rgba(242,247,255,0.88);
      cursor: pointer;
      transition: all 240ms cubic-bezier(0.22,1,0.36,1);
    }
    .reaura-tut-chip.active {
      border-color: rgba(168, 220, 255, 0.72);
      background: linear-gradient(135deg, rgba(145, 206, 255, 0.34), rgba(166, 146, 255, 0.26));
      box-shadow: inset 0 1px 1px rgba(255,255,255,0.5), 0 6px 18px rgba(80,150,255,0.24);
      color: #ffffff;
      transform: translateY(-1px);
    }
    .reaura-tut-chip:active { transform: scale(0.95); }
    .reaura-tut-slide-enter {
      transition: opacity 320ms cubic-bezier(0.22,1,0.36,1), transform 360ms cubic-bezier(0.22,1,0.36,1);
    }
  `;
  document.head.appendChild(st);
}

/** Plays translucent Liquid Glass "hello" + "नमस्ते" -> "Made by Dhyan" -> Interactive Tutorial -> Home. */
export function playHelloIntro({ force = false, onDone } = {}) {
  if (typeof document === 'undefined') { onDone?.(); return; }
  if (!force && !shouldShowHelloIntro()) { onDone?.(); return; }
  try { localStorage.setItem(STORAGE_KEY, '1'); } catch {}

  injectIntroStyles();
  document.getElementById('reaura-hello-intro')?.remove();
  const root = document.createElement('div');
  root.id = 'reaura-hello-intro';
  root.style.cssText = [
    'position:fixed;inset:0;z-index:99999;display:grid;place-items:center;overflow:hidden;',
    'background:#070c1b;color:#f4f8ff;',
    'transition:opacity 650ms cubic-bezier(0.22,1,0.36,1), transform 650ms cubic-bezier(0.22,1,0.36,1);',
    'padding:24px;'
  ].join('');

  const defsSvg = `
    <defs>
      <linearGradient id="sf-glass-fill" x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stop-color="rgba(255,255,255,0.88)"/>
        <stop offset="50%" stop-color="rgba(186,226,255,0.54)"/>
        <stop offset="100%" stop-color="rgba(244,238,255,0.86)"/>
      </linearGradient>
      <filter id="sf-glass-glow" x="-25%" y="-25%" width="150%" height="150%">
        <feGaussianBlur stdDeviation="16" result="blur"/>
        <feMerge>
          <feMergeNode in="blur"/>
          <feMergeNode in="SourceGraphic"/>
        </feMerge>
      </filter>
    </defs>
  `;

  root.innerHTML = `
    <div style="position:absolute;inset:-4%;z-index:0;pointer-events:none;overflow:hidden;">
      <img src="media/intro-bg.jpg" alt="" style="width:100%;height:100%;object-fit:cover;animation:reauraBgDrift 18s ease-in-out infinite;opacity:0.96;filter:saturate(1.12);" />
      <div style="position:absolute;inset:0;background:radial-gradient(circle at 50% 42%, rgba(8,14,34,0.14) 0%, rgba(5,9,24,0.68) 78%, rgba(3,6,18,0.86) 100%);"></div>
    </div>

    <button type="button" id="hello-skip-top" class="reaura-glass-pill-btn" style="position:fixed;top:22px;right:22px;z-index:5;padding:9px 16px;font-size:13px;font-weight:500;">Skip tutorial</button>

    <div id="hello-stage-1" style="position:relative;z-index:2;display:flex;flex-direction:column;align-items:center;gap:22px;transition:opacity 580ms cubic-bezier(0.22,1,0.36,1), transform 580ms cubic-bezier(0.22,1,0.36,1), filter 580ms ease;max-width:480px;width:100%;">
      <svg viewBox="-150 -60 2600 840" style="width:100%;max-width:360px;height:auto;overflow:visible">
        ${defsSvg}
        <g transform="scale(1,-1) translate(0,-728)">
          ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" data-group="en" d="${d}" fill="none" stroke="rgba(130,196,255,0.22)" stroke-width="110" stroke-linecap="round" stroke-linejoin="round" filter="url(#sf-glass-glow)"/>`).join('')}
          ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" data-group="en" d="${d}" fill="none" stroke="url(#sf-glass-fill)" stroke-width="62" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
          ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" data-group="en" d="${d}" fill="none" stroke="rgba(255,255,255,0.92)" stroke-width="20" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
        </g>
      </svg>
      <svg id="hello-svg-hi" viewBox="-40 -90 2480 1120" style="width:78%;max-width:276px;height:auto;overflow:visible;opacity:0;transform:scale(0.97);transition:opacity 360ms ease, transform 420ms cubic-bezier(0.22,1,0.36,1)">
        <g transform="scale(1,-1) translate(0,-938)">
          ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" data-group="hi" d="${d}" fill="none" stroke="rgba(164,174,255,0.22)" stroke-width="106" stroke-linecap="round" stroke-linejoin="round" filter="url(#sf-glass-glow)"/>`).join('')}
          ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" data-group="hi" d="${d}" fill="none" stroke="url(#sf-glass-fill)" stroke-width="60" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
          ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" data-group="hi" d="${d}" fill="none" stroke="rgba(255,255,255,0.92)" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
        </g>
      </svg>
    </div>

    <div id="hello-stage-2" style="position:absolute;inset:0;z-index:2;display:grid;place-items:center;opacity:0;transform:scale(0.95);pointer-events:none;transition:opacity 650ms cubic-bezier(0.22,1,0.36,1), transform 650ms cubic-bezier(0.22,1,0.36,1), filter 650ms ease;padding:24px;">
      <div id="made-by-capsule" class="reaura-liquid-capsule" style="text-align:center;max-width:440px;width:100%;">
        <div style="font-size:11px;letter-spacing:0.34em;text-transform:uppercase;color:rgba(210,228,255,0.72);margin-bottom:14px">REAURA · V4.1</div>
        <div id="made-by-title" class="reaura-glass-title">Made by Dhyan</div>
        <div style="margin-top:12px;font-size:14px;color:rgba(222,235,255,0.78);letter-spacing:0.01em">Your next good hour</div>
      </div>
    </div>

    <div id="hello-stage-3" style="position:absolute;inset:0;z-index:3;display:grid;place-items:center;opacity:0;transform:translateY(20px) scale(0.96);pointer-events:none;transition:opacity 580ms cubic-bezier(0.22,1,0.36,1), transform 580ms cubic-bezier(0.22,1,0.36,1);padding:20px;">
      <div id="tut-glass-shell" class="reaura-liquid-capsule sheen-active" style="max-width:472px;width:100%;padding:26px;transition:background 320ms ease, border-color 320ms ease, color 320ms ease;">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px">
          <div id="tut-eyebrow" style="font-size:11px;letter-spacing:0.14em;font-weight:600;color:rgba(164,218,255,0.92)"></div>
          <div id="tut-dots" style="display:flex;gap:5px;align-items:center"></div>
        </div>
        <div id="tut-slide-body" class="reaura-tut-slide-enter">
          <h2 id="tut-title" style="margin:4px 0 8px;font-size:22px;color:rgba(255,255,255,0.96)"></h2>
          <p id="tut-body" style="margin:0 0 14px;font-size:14px;line-height:1.58;color:rgba(222,234,255,0.82)"></p>
          <div id="tut-interactive" style="padding:14px;border-radius:18px;border:1px solid rgba(255,255,255,0.18);background:rgba(10,16,36,0.42);backdrop-filter:blur(14px);margin-bottom:18px;"></div>
        </div>
        <div style="display:flex;gap:10px;justify-content:space-between;align-items:center">
          <button type="button" id="tut-skip" style="background:none;border:none;color:rgba(205,220,248,0.72);font-size:13px;cursor:pointer;padding:8px 4px">Skip tutorial</button>
          <div style="display:flex;gap:8px">
            <button type="button" id="tut-prev" class="reaura-glass-pill-btn" style="padding:10px 16px;font-size:13.5px;font-weight:500;">Back</button>
            <button type="button" id="tut-next" class="reaura-glass-pill-btn" style="padding:10px 20px;font-size:13.5px;font-weight:600;background:linear-gradient(135deg, rgba(145,208,255,0.48), rgba(164,142,255,0.42));border-color:rgba(255,255,255,0.52);">Next</button>
          </div>
        </div>
      </div>
    </div>
  `;

  document.body.appendChild(root);

  let closed = false;
  const timers = [];
  const finish = () => {
    if (closed) return;
    closed = true;
    timers.forEach(clearTimeout);
    root.style.opacity = '0';
    root.style.transform = 'scale(1.05)';
    setTimeout(() => { root.remove(); onDone?.(); }, 620);
  };

  root.querySelector('#hello-skip-top').addEventListener('click', finish);
  root.querySelector('#tut-skip').addEventListener('click', finish);

  // Sync layered strokes cleanly across glow + frosted body + specular rim
  const animateLayeredPaths = (selector, strokeCount, totalMs, delayOffset = 0) => {
    const all = [...root.querySelectorAll(selector)];
    const primary = all.slice(0, strokeCount);
    const lens = primary.map(p => (typeof p.getTotalLength === 'function' ? p.getTotalLength() : 600));
    const sum = Math.max(1, lens.reduce((a, b) => a + b, 0));
    let elapsed = delayOffset;
    const timings = primary.map((p, i) => {
      const L = lens[i];
      const dur = Math.max(160, Math.round((L / sum) * totalMs));
      const t = { L, dur, start: elapsed };
      elapsed += Math.round(dur * 0.82);
      return t;
    });
    all.forEach((p, idx) => {
      const t = timings[idx % strokeCount];
      p.style.strokeDasharray = `${t.L}`;
      p.style.strokeDashoffset = `${t.L}`;
      p.style.transition = `stroke-dashoffset ${t.dur}ms cubic-bezier(0.22, 1, 0.36, 1) ${t.start}ms`;
    });
    requestAnimationFrame(() => requestAnimationFrame(() => {
      all.forEach(p => { p.style.strokeDashoffset = '0'; });
    }));
    return elapsed + 180;
  };

  // Interactive tutorial sandbox state
  const demo = {
    preset: '25m Focus',
    clock24: false,
    batterySaver: true,
    shields: { shorts: true, reels: true, apps: true },
    subject: 'Physics',
    topicsDone: { Electrostatics: true, 'Rotational Motion': true, 'Wave Optics': false },
    theme: 'System',
    focusHours: 14
  };

  const applyTutThemePreview = (themeName) => {
    const shell = root.querySelector('#tut-glass-shell');
    if (!shell) return;
    if (themeName === 'Light') {
      shell.style.background = 'linear-gradient(150deg, rgba(242,248,255,0.88), rgba(214,232,255,0.78))';
      shell.style.borderColor = 'rgba(255,255,255,0.85)';
      shell.style.color = '#0d1b36';
    } else if (themeName === 'Black & White') {
      shell.style.background = 'linear-gradient(150deg, rgba(16,16,16,0.92), rgba(6,6,6,0.94))';
      shell.style.borderColor = 'rgba(255,255,255,0.52)';
      shell.style.color = '#ffffff';
    } else {
      shell.style.background = '';
      shell.style.borderColor = '';
      shell.style.color = '';
    }
  };

  const renderInteractiveBox = (kind) => {
    const box = root.querySelector('#tut-interactive');
    if (!box) return;
    if (kind === 'focus') {
      const now = new Date();
      const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: !demo.clock24 });
      const timerTxt = demo.preset === '25m Focus' ? '25:00' : demo.preset === '50m Deep' ? '50:00' : '01:14:22';
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
          <span style="font-size:11px;text-transform:uppercase;letter-spacing:0.1em;opacity:0.75">LIVE TIME &amp; TIMER PREVIEW</span>
          <button type="button" id="demo-clock-btn" class="reaura-tut-chip" style="padding:4px 10px;font-size:11px">${timeStr} · ${demo.clock24 ? '24h' : '12h'}</button>
        </div>
        <div style="font-size:28px;font-weight:800;letter-spacing:-0.02em;margin-bottom:8px;font-variant-numeric:tabular-nums">${timerTxt}</div>
        <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:8px">
          ${['25m Focus', '50m Deep', 'Stopwatch'].map(m => `<button type="button" class="reaura-tut-chip ${demo.preset === m ? 'active' : ''}" data-preset="${m}">${m}</button>`).join('')}
        </div>
        <button type="button" id="demo-batt-btn" class="reaura-tut-chip ${demo.batterySaver ? 'active' : ''}" style="width:100%;display:flex;justify-content:space-between;align-items:center;">
          <span>Super Battery Saver: <strong>${demo.batterySaver ? 'ON' : 'OFF'}</strong></span>
          <span style="font-size:11.5px;opacity:0.86">${demo.batterySaver ? '0% drain · cloud resume' : 'Live tick'}</span>
        </button>
      `;
      box.querySelector('#demo-clock-btn').addEventListener('click', () => { demo.clock24 = !demo.clock24; renderInteractiveBox('focus'); });
      box.querySelectorAll('[data-preset]').forEach(btn => btn.addEventListener('click', () => { demo.preset = btn.dataset.preset; renderInteractiveBox('focus'); }));
      box.querySelector('#demo-batt-btn').addEventListener('click', () => { demo.batterySaver = !demo.batterySaver; renderInteractiveBox('focus'); });
    } else if (kind === 'privacy') {
      const count = Object.values(demo.shields).filter(Boolean).length;
      box.innerHTML = `
        <div style="font-size:11px;text-transform:uppercase;letter-spacing:0.1em;opacity:0.75;margin-bottom:8px">ON-DEVICE APP &amp; SHORTS BLOCKING</div>
        <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:10px">
          ${[['shorts', 'YouTube Shorts'], ['reels', 'Instagram Reels'], ['apps', 'Distracting Apps']].map(([k, lbl]) =>
            `<button type="button" class="reaura-tut-chip ${demo.shields[k] ? 'active' : ''}" data-shield="${k}">${demo.shields[k] ? '✓ ' : ''}${lbl}</button>`
          ).join('')}
        </div>
        <div style="padding:9px 11px;border-radius:12px;background:rgba(46,216,148,0.14);border:1px solid rgba(92,236,180,0.34);font-size:12px">
          ${count}/3 active shields · Private guardrails (no screen content uploaded)
        </div>
      `;
      box.querySelectorAll('[data-shield]').forEach(btn => btn.addEventListener('click', () => {
        const k = btn.dataset.shield;
        demo.shields[k] = !demo.shields[k];
        renderInteractiveBox('privacy');
      }));
    } else if (kind === 'syllabus') {
      const slots = { Physics: '4:15 PM · FR05 · Kinematics & Waves', Chemistry: '6:00 PM · FR05 · Organic Mechanisms', Maths: '7:45 PM · FR05 · Definite Integrals' };
      const doneCount = Object.values(demo.topicsDone).filter(Boolean).length;
      const pct = Math.round((doneCount / 3) * 100);
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
          <span style="font-size:11px;text-transform:uppercase;letter-spacing:0.1em;opacity:0.75">JEE SYLLABUS &amp; FR05 SLOT</span>
          <span style="font-size:11.5px;font-weight:700">${pct}% done</span>
        </div>
        <div style="display:flex;gap:6px;margin-bottom:8px">
          ${Object.keys(slots).map(sub => `<button type="button" class="reaura-tut-chip ${demo.subject === sub ? 'active' : ''}" data-sub="${sub}">${sub}</button>`).join('')}
        </div>
        <div style="font-size:12px;opacity:0.9;margin-bottom:8px">${slots[demo.subject]}</div>
        <div style="display:flex;flex-wrap:wrap;gap:6px">
          ${Object.keys(demo.topicsDone).map(t => `<button type="button" class="reaura-tut-chip ${demo.topicsDone[t] ? 'active' : ''}" data-topic="${t}">${demo.topicsDone[t] ? '☑ ' : '☐ '}${t}</button>`).join('')}
        </div>
      `;
      box.querySelectorAll('[data-sub]').forEach(b => b.addEventListener('click', () => { demo.subject = b.dataset.sub; renderInteractiveBox('syllabus'); }));
      box.querySelectorAll('[data-topic]').forEach(b => b.addEventListener('click', () => {
        const t = b.dataset.topic;
        demo.topicsDone[t] = !demo.topicsDone[t];
        renderInteractiveBox('syllabus');
      }));
    } else if (kind === 'theme') {
      box.innerHTML = `
        <div style="font-size:11px;text-transform:uppercase;letter-spacing:0.1em;opacity:0.75;margin-bottom:8px">PREVIEW SYSTEM THEME LIVE</div>
        <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:10px">
          ${['System', 'Dark', 'Light', 'Black & White'].map(th => `<button type="button" class="reaura-tut-chip ${demo.theme === th ? 'active' : ''}" data-theme-pick="${th}">${th}</button>`).join('')}
        </div>
        <div style="font-size:12px;opacity:0.86">Selected: <strong>${demo.theme}</strong> · Auto-syncs across Android, Desktop &amp; Extension with Liquid Glass frost.</div>
      `;
      box.querySelectorAll('[data-theme-pick]').forEach(b => b.addEventListener('click', () => {
        demo.theme = b.dataset.themePick;
        applyTutThemePreview(demo.theme);
        renderInteractiveBox('theme');
      }));
    } else {
      box.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
          <span style="font-size:11px;text-transform:uppercase;letter-spacing:0.1em;opacity:0.75">ONLY 2 SPOTLIGHT HEROES</span>
          <button type="button" id="demo-boost-focus" class="reaura-tut-chip active" style="padding:4px 10px;font-size:11px">+2h Focus</button>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px">
          <div style="padding:10px;border-radius:14px;border:1px solid rgba(92,236,180,0.45);background:rgba(38,208,144,0.16)">
            <div style="font-size:10px;opacity:0.85;letter-spacing:0.08em">MOST FOCUSED</div>
            <div style="font-weight:700;font-size:13px;margin:2px 0">${demo.focusHours >= 18 ? 'You' : 'Aarav'}</div>
            <div style="font-size:16px;font-weight:800">${Math.max(18, demo.focusHours)}h 40m</div>
          </div>
          <div style="padding:10px;border-radius:14px;border:1px solid rgba(255,126,142,0.45);background:rgba(255,102,118,0.16)">
            <div style="font-size:10px;opacity:0.85;letter-spacing:0.08em">MOST DISTRACTED</div>
            <div style="font-weight:700;font-size:13px;margin:2px 0">Rohan</div>
            <div style="font-size:16px;font-weight:800">3h 25m</div>
          </div>
        </div>
      `;
      box.querySelector('#demo-boost-focus').addEventListener('click', () => {
        demo.focusHours += 2;
        renderInteractiveBox('leaderboard');
      });
    }
  };

  let slideIdx = 0;
  const renderSlide = (dir = 0) => {
    const s = TUTORIAL_SLIDES[slideIdx];
    const bodyEl = root.querySelector('#tut-slide-body');
    const apply = () => {
      root.querySelector('#tut-eyebrow').textContent = `${slideIdx + 1} / ${TUTORIAL_SLIDES.length} · ${s.eyebrow}`;
      root.querySelector('#tut-title').textContent = s.title;
      root.querySelector('#tut-body').textContent = s.body;
      renderInteractiveBox(s.kind);
      root.querySelector('#tut-dots').innerHTML = TUTORIAL_SLIDES.map((_, i) =>
        `<span style="height:6px;width:${i === slideIdx ? '24px' : '6px'};border-radius:999px;background:#fff;opacity:${i === slideIdx ? '0.94' : '0.26'};transition:all 280ms cubic-bezier(0.22,1,0.36,1)"></span>`
      ).join('');
      root.querySelector('#tut-prev').style.visibility = slideIdx === 0 ? 'hidden' : 'visible';
      root.querySelector('#tut-next').textContent = slideIdx === TUTORIAL_SLIDES.length - 1 ? 'Start Using ReAura' : 'Next';
    };
    if (dir !== 0 && bodyEl) {
      bodyEl.style.opacity = '0';
      bodyEl.style.transform = `translateX(${dir > 0 ? '-18px' : '18px'})`;
      timers.push(setTimeout(() => {
        apply();
        bodyEl.style.transition = 'none';
        bodyEl.style.transform = `translateX(${dir > 0 ? '20px' : '-20px'})`;
        requestAnimationFrame(() => requestAnimationFrame(() => {
          bodyEl.style.transition = 'opacity 320ms cubic-bezier(0.22,1,0.36,1), transform 360ms cubic-bezier(0.22,1,0.36,1)';
          bodyEl.style.opacity = '1';
          bodyEl.style.transform = 'translateX(0)';
        }));
      }, 150));
    } else {
      apply();
    }
  };
  root.querySelector('#tut-prev').addEventListener('click', () => { if (slideIdx > 0) { slideIdx--; renderSlide(-1); } });
  root.querySelector('#tut-next').addEventListener('click', () => {
    if (slideIdx + 1 < TUTORIAL_SLIDES.length) { slideIdx++; renderSlide(1); }
    else finish();
  });

  // 1) Translucent Liquid Glass "hello" then "नमस्ते"
  const enEnd = animateLayeredPaths('.sf-hello-stroke', HELLO_EN_PATHS.length, 1750, 80);
  timers.push(setTimeout(() => {
    const hi = root.querySelector('#hello-svg-hi');
    if (hi) { hi.style.opacity = '1'; hi.style.transform = 'scale(1)'; }
    animateLayeredPaths('.sf-hello-hi-stroke', HELLO_HI_PATHS.length, 1500, 40);
  }, Math.min(1680, enEnd)));

  // 2) Optical blur-to-sharp Liquid Glass reveal for "Made by Dhyan" (NO typing/handwriting)
  timers.push(setTimeout(() => {
    const s1 = root.querySelector('#hello-stage-1');
    const s2 = root.querySelector('#hello-stage-2');
    if (s1) { s1.style.opacity = '0'; s1.style.filter = 'blur(14px)'; s1.style.transform = 'scale(0.92) translateY(-14px)'; }
    if (s2) { s2.style.opacity = '1'; s2.style.transform = 'scale(1)'; }
    root.querySelector('#made-by-capsule')?.classList.add('sheen-active');
    root.querySelector('#made-by-title')?.classList.add('reveal-on');
  }, 3450));

  // 3) Smooth transition to interactive Liquid Glass tutorial (with Skip)
  timers.push(setTimeout(() => {
    const s2 = root.querySelector('#hello-stage-2');
    const s3 = root.querySelector('#hello-stage-3');
    if (s2) { s2.style.opacity = '0'; s2.style.filter = 'blur(14px)'; s2.style.transform = 'scale(0.94) translateY(-10px)'; }
    if (s3) { s3.style.opacity = '1'; s3.style.transform = 'translateY(0) scale(1)'; s3.style.pointerEvents = 'auto'; }
    renderSlide(0);
  }, 5650));
}
