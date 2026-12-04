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

const COACH_STEPS = [
  {
    eyebrow: '1 / 5 · FOCUS & TIME',
    body: 'Track live study time in 12h or 24h format using Timer, Stopwatch, or Pomodoro. Super Battery Saver keeps background drain at 0%.',
    navHash: ['focus', 'today'],
    findTarget: () => document.querySelector('#main .goal-hero, #main .home-clock, #main .card')
  },
  {
    eyebrow: '2 / 5 · ON-DEVICE BLOCKING',
    body: 'Block distracting apps, YouTube Shorts, and Instagram Reels. Everything runs privately on your device with zero screen data uploaded.',
    navHash: ['blocks', 'blocking'],
    findTarget: () => document.querySelector('#main #blocking-form .card, #main .card')
  },
  {
    eyebrow: '3 / 5 · JEE SYLLABUS & FR05 SCHEDULE',
    body: 'Follow your FR05 weekly timetable and tick off 10+ topics per JEE chapter — backlogs sync automatically into daily To-Dos.',
    navHash: ['plan', 'planner'],
    subtab: 'plan:syllabus',
    findTarget: () => document.querySelector('#main [data-syl]')?.closest('.card') || document.querySelector('#main .card')
  },
  {
    eyebrow: '4 / 5 · SPOTLIGHT LEADERBOARD',
    body: 'A focused showdown showing ONLY the #1 Most Time Focused champion and the Most Distracted person across synced devices.',
    navHash: ['insights', 'activity'],
    subtab: 'activity:leaderboard',
    findTarget: () => document.querySelector('#main article')?.closest('.card') || document.querySelector('#main .card')
  },
  {
    eyebrow: '5 / 5 · SYSTEM THEME & REPLAY',
    body: 'Switch between System, Dark, Light, or Black & White contrast paired with Liquid Glass frost — and replay this guide anytime here.',
    navHash: ['settings', 'settings'],
    findTarget: () => document.querySelector('#main .theme-pills')?.closest('.card') || document.querySelector('#main #preferences')?.closest('.card') || document.querySelector('#main .card')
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
    @keyframes reauraTitDrift {
      0%   { transform: scale(1.02) translate3d(-0.8%, -0.6%, 0); }
      50%  { transform: scale(1.08) translate3d(0.8%, 0.6%, 0); }
      100% { transform: scale(1.02) translate3d(-0.8%, -0.6%, 0); }
    }
    @keyframes reauraSheenSweep {
      0%   { transform: translateX(-140%) skewX(-20deg); opacity: 0; }
      25%  { opacity: 0.65; }
      80%  { opacity: 0.45; }
      100% { transform: translateX(220%) skewX(-20deg); opacity: 0; }
    }
    @keyframes reauraGlassReveal {
      0%   { opacity: 0; filter: blur(16px); transform: scale(1.08) translateY(6px); letter-spacing: 0.08em; }
      100% { opacity: 1; filter: blur(0px); transform: scale(1.00) translateY(0px); letter-spacing: -0.025em; }
    }
    #reaura-hello-intro, #reaura-coach-popover {
      font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'SF Pro Display', system-ui, sans-serif;
    }
    .reaura-minimal-capsule {
      position: relative;
      padding: 12px 24px;
    }
    .reaura-serif-hero {
      font-family: 'Georgia', 'Times New Roman', ui-serif, serif;
      font-size: clamp(38px, 6.8vw, 56px);
      font-weight: 700;
      line-height: 0.98;
      letter-spacing: -0.02em;
      background: linear-gradient(175deg, #ffffff 0%, #aeb4bf 55%, #f5f7fb 100%);
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
      filter: drop-shadow(0 8px 22px rgba(0, 0, 0, 0.72));
    }
    .reaura-serif-hero.reveal-on {
      animation: reauraGlassReveal 950ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
    }
    .reaura-cta-pill {
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      width: min(360px, calc(100vw - 48px));
      height: 54px;
      border-radius: 999px;
      border: 1px solid rgba(255, 255, 255, 0.24);
      background: rgba(22, 24, 30, 0.62);
      backdrop-filter: blur(26px) saturate(140%);
      -webkit-backdrop-filter: blur(26px) saturate(140%);
      box-shadow: inset 0 1px 0 rgba(255,255,255,0.24), 0 16px 38px rgba(0,0,0,0.52);
      color: #ffffff;
      font-size: 15.5px;
      font-weight: 600;
      cursor: pointer;
      transition: transform 220ms cubic-bezier(0.22,1,0.36,1), border-color 220ms ease, background 220ms ease;
    }
    .reaura-cta-pill:hover { transform: translateY(-1px); border-color: rgba(255,255,255,0.42); background: rgba(34,37,45,0.72); }
    .reaura-cta-pill:active { transform: scale(0.97); }
  `;
  document.head.appendChild(st);
}

/** Plays clean obsidian "hello" + "नमस्ते" -> "Made by Dhyan" -> Real In-App Coachmark Spotlight Walkthrough. */
export function playHelloIntro({ force = false, onDone } = {}) {
  if (typeof document === 'undefined') { onDone?.(); return; }
  if (!force && !shouldShowHelloIntro()) { onDone?.(); return; }
  try { localStorage.setItem(STORAGE_KEY, '1'); } catch {}

  injectIntroStyles();
  document.getElementById('reaura-hello-intro')?.remove();

  const root = document.createElement('div');
  root.id = 'reaura-hello-intro';
  root.style.cssText = 'position:fixed;inset:0;z-index:99999;pointer-events:auto;';

  const defsSvg = `
    <defs>
      <filter id="sf-chrome-depth" x="-30%" y="-30%" width="160%" height="160%">
        <feDropShadow dx="2" dy="14" stdDeviation="14" flood-color="#000000" flood-opacity="0.82"/>
      </filter>
    </defs>
  `;

  root.innerHTML = `
    <!-- Monochrome Black Titanium splash layer matching Image A & Image B -->
    <div id="hello-splash" style="position:fixed;inset:0;display:grid;place-items:center;overflow:hidden;background:#050507;color:#f6f8fc;padding:24px;transition:opacity 540ms cubic-bezier(0.22,1,0.36,1);">
      <div style="position:absolute;inset:-4%;pointer-events:none;overflow:hidden">
        <img src="media/intro-bg.jpg" alt="" style="width:100%;height:100%;object-fit:cover;animation:reauraTitDrift 18s ease-in-out infinite;opacity:0.96;" />
        <div style="position:absolute;inset:0;background:radial-gradient(circle at 50% 45%, rgba(0,0,0,0.06) 0%, rgba(0,0,0,0.48) 100%);"></div>
      </div>
      <button type="button" id="hello-skip-top" style="position:fixed;top:22px;right:22px;z-index:5;padding:7px 14px;border-radius:999px;border:1px solid rgba(255,255,255,0.20);background:rgba(20,22,28,0.52);backdrop-filter:blur(16px);color:rgba(244,247,255,0.88);font-size:12.5px;font-weight:500;cursor:pointer;">Skip tutorial</button>

      <!-- Image A: Dark Chrome Liquid Glass "hello" + "नमस्ते" + 3 dots -->
      <div id="hello-stage-1" style="position:relative;z-index:2;display:flex;flex-direction:column;align-items:center;gap:18px;transition:opacity 520ms cubic-bezier(0.22,1,0.36,1), transform 520ms cubic-bezier(0.22,1,0.36,1), filter 520ms ease;max-width:440px;width:100%;">
        <svg viewBox="-150 -60 2600 840" style="width:100%;max-width:320px;height:auto;overflow:visible">
          ${defsSvg}
          <g transform="scale(1,-1) translate(0,-728)">
            ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" d="${d}" fill="none" stroke="rgba(255,255,255,0.88)" stroke-width="64" stroke-linecap="round" stroke-linejoin="round" filter="url(#sf-chrome-depth)"/>`).join('')}
            ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" d="${d}" fill="none" stroke="rgba(18,20,26,0.78)" stroke-width="46" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
            ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" d="${d}" fill="none" stroke="rgba(255,255,255,0.92)" stroke-width="14" stroke-linecap="round" stroke-linejoin="round" transform="translate(-5,7)"/>`).join('')}
          </g>
        </svg>
        <svg id="hello-svg-hi" viewBox="-40 -90 2480 1120" style="width:72%;max-width:248px;height:auto;overflow:visible;opacity:0;transform:scale(0.97);transition:opacity 340ms ease, transform 400ms cubic-bezier(0.22,1,0.36,1)">
          <g transform="scale(1,-1) translate(0,-938)">
            ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" d="${d}" fill="none" stroke="rgba(255,255,255,0.88)" stroke-width="60" stroke-linecap="round" stroke-linejoin="round" filter="url(#sf-chrome-depth)"/>`).join('')}
            ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" d="${d}" fill="none" stroke="rgba(18,20,26,0.78)" stroke-width="42" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
            ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" d="${d}" fill="none" stroke="rgba(255,255,255,0.92)" stroke-width="13" stroke-linecap="round" stroke-linejoin="round" transform="translate(-5,7)"/>`).join('')}
          </g>
        </svg>
      </div>
      <div id="stage-1-dots" style="position:fixed;bottom:34px;left:0;right:0;z-index:3;display:flex;justify-content:center;gap:7px;transition:opacity 400ms ease">
        <span style="width:6px;height:6px;border-radius:999px;background:#ffffff;opacity:0.95"></span>
        <span style="width:6px;height:6px;border-radius:999px;background:#ffffff;opacity:0.32"></span>
        <span style="width:6px;height:6px;border-radius:999px;background:#ffffff;opacity:0.32"></span>
      </div>

      <!-- Image B: Floating Serif "REAURA / Made by Dhyan / Your next good hour" + Bottom "Get Started ↗" -->
      <div id="hello-stage-2" style="position:absolute;inset:0;z-index:3;display:flex;flex-direction:column;align-items:center;justify-content:center;opacity:0;transform:scale(0.97);pointer-events:none;transition:opacity 600ms cubic-bezier(0.22,1,0.36,1), transform 600ms cubic-bezier(0.22,1,0.36,1);padding:24px;">
        <div class="reaura-minimal-capsule" style="text-align:center;max-width:440px;width:100%;">
          <div style="font-size:11.5px;letter-spacing:0.36em;text-transform:uppercase;color:#d7c6ab;margin-bottom:14px;font-weight:500">REAURA</div>
          <div id="made-by-title" class="reaura-serif-hero">Made by<br>Dhyan</div>
          <div style="margin-top:14px;font-family:'Georgia','Times New Roman',serif;font-style:italic;font-size:16.5px;color:rgba(218,222,232,0.88)">Your next good hour</div>
        </div>
        <button type="button" id="hello-get-started" class="reaura-cta-pill" style="position:fixed;bottom:34px;left:50%;transform:translateX(-50%);">
          <span>Get Started</span>
          <span style="position:absolute;right:22px;font-size:16px;opacity:0.86">↗</span>
        </button>
      </div>
    </div>

    <!-- Real In-App Spotlight Coachmark Layer (dims real app, cuts out real card + points arrow) -->
    <div id="reaura-coach-layer" style="position:fixed;inset:0;opacity:0;pointer-events:none;transition:opacity 360ms ease;">
      <svg style="position:fixed;inset:0;width:100%;height:100%;pointer-events:auto;">
        <defs>
          <mask id="reaura-coach-mask">
            <rect width="100%" height="100%" fill="#ffffff"/>
            <rect id="coach-cutout" x="0" y="0" width="0" height="0" rx="20" fill="#000000" style="transition:all 320ms cubic-bezier(0.22,1,0.36,1)"/>
          </mask>
        </defs>
        <rect width="100%" height="100%" fill="rgba(4, 7, 14, 0.72)" mask="url(#reaura-coach-mask)"/>
      </svg>
      <div id="coach-ring" style="position:fixed;pointer-events:none;border-radius:20px;border:1.5px solid rgba(255,255,255,0.46);box-shadow:0 0 0 4px rgba(160,205,255,0.14);transition:all 320ms cubic-bezier(0.22,1,0.36,1);"></div>

      <div id="reaura-coach-popover" style="position:fixed;width:min(350px, calc(100vw - 28px));background:#151924;border:1px solid rgba(255,255,255,0.13);border-radius:18px;padding:18px 18px 16px;color:#eef2fb;box-shadow:0 24px 54px rgba(0,0,0,0.58);pointer-events:auto;transition:top 320ms cubic-bezier(0.22,1,0.36,1), left 320ms cubic-bezier(0.22,1,0.36,1), opacity 220ms ease;">
        <div id="coach-arrow" style="position:absolute;width:14px;height:14px;background:#151924;transform:rotate(45deg);border-left:1px solid rgba(255,255,255,0.13);border-top:1px solid rgba(255,255,255,0.13);"></div>
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
          <span id="coach-eyebrow" style="font-size:10.5px;letter-spacing:0.12em;font-weight:600;color:rgba(170,206,255,0.86)"></span>
          <button type="button" id="coach-skip" style="background:none;border:none;color:rgba(210,220,242,0.62);font-size:12px;cursor:pointer;padding:2px 4px">Skip</button>
        </div>
        <div id="coach-body" style="font-size:13.5px;line-height:1.52;color:rgba(240,244,252,0.92);margin-bottom:16px"></div>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div id="coach-dots" style="display:flex;gap:5px;align-items:center"></div>
          <button type="button" id="coach-next" aria-label="Next tutorial step" style="width:36px;height:36px;border-radius:11px;border:none;background:#ffffff;color:#141824;display:grid;place-items:center;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,0.28);font-weight:700;font-size:16px">→</button>
        </div>
      </div>
    </div>
  `;

  document.body.appendChild(root);

  let closed = false;
  let stepIdx = 0;
  const timers = [];

  const navigateHome = () => {
    const usesFocus = !!document.querySelector('a[href="#focus"]');
    location.hash = usesFocus ? '#focus' : '#today';
  };

  const finish = () => {
    if (closed) return;
    closed = true;
    timers.forEach(clearTimeout);
    window.removeEventListener('resize', positionCoachmark);
    if (root.querySelector('#reaura-coach-layer')?.style.opacity === '1') navigateHome();
    root.style.transition = 'opacity 400ms ease';
    root.style.opacity = '0';
    setTimeout(() => { root.remove(); onDone?.(); }, 410);
  };

  root.querySelector('#hello-skip-top').addEventListener('click', finish);
  root.querySelector('#coach-skip').addEventListener('click', finish);

  const animateLayeredPaths = (selector, strokeCount, totalMs, delayOffset = 0) => {
    const all = [...root.querySelectorAll(selector)];
    const primary = all.slice(0, strokeCount);
    const lens = primary.map(p => (typeof p.getTotalLength === 'function' ? p.getTotalLength() : 600));
    const sum = Math.max(1, lens.reduce((a, b) => a + b, 0));
    let elapsed = delayOffset;
    const timings = primary.map((p, i) => {
      const L = lens[i];
      const dur = Math.max(150, Math.round((L / sum) * totalMs));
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
    return elapsed + 160;
  };

  function positionCoachmark() {
    if (closed) return;
    const step = COACH_STEPS[stepIdx];
    const target = step?.findTarget();
    const cut = root.querySelector('#coach-cutout');
    const ring = root.querySelector('#coach-ring');
    const pop = root.querySelector('#reaura-coach-popover');
    const arrow = root.querySelector('#coach-arrow');
    if (!cut || !ring || !pop || !arrow) return;

    const vw = window.innerWidth;
    const vh = window.innerHeight;
    let r = target ? target.getBoundingClientRect() : new DOMRect(vw / 2 - 150, vh / 3, 300, 140);
    if (r.height > vh * 0.56) {
      r = new DOMRect(r.left, Math.max(16, r.top), r.width, vh * 0.42);
    }
    const pad = 6;
    const cx = Math.max(8, r.left - pad);
    const cy = Math.max(8, r.top - pad);
    const cw = Math.min(vw - 16, r.width + pad * 2);
    const ch = Math.max(48, Math.min(vh - 16, r.height + pad * 2));

    cut.setAttribute('x', cx.toFixed(1));
    cut.setAttribute('y', cy.toFixed(1));
    cut.setAttribute('width', cw.toFixed(1));
    cut.setAttribute('height', ch.toFixed(1));

    ring.style.left = `${cx}px`;
    ring.style.top = `${cy}px`;
    ring.style.width = `${cw}px`;
    ring.style.height = `${ch}px`;

    const popRect = pop.getBoundingClientRect();
    const popW = popRect.width || Math.min(350, vw - 28);
    const popH = popRect.height || 170;
    const placeBelow = (cy + ch / 2) < (vh * 0.5);
    const popTop = placeBelow
      ? Math.min(vh - popH - 16, cy + ch + 16)
      : Math.max(16, cy - popH - 16);
    const popLeft = Math.max(14, Math.min(vw - popW - 14, cx + cw / 2 - popW / 2));

    pop.style.top = `${Math.round(popTop)}px`;
    pop.style.left = `${Math.round(popLeft)}px`;

    const arrowX = Math.max(22, Math.min(popW - 36, (cx + cw / 2) - popLeft - 7));
    arrow.style.left = `${Math.round(arrowX)}px`;
    if (placeBelow) {
      arrow.style.top = '-7px';
      arrow.style.bottom = '';
      arrow.style.transform = 'rotate(45deg)';
    } else {
      arrow.style.bottom = '-7px';
      arrow.style.top = '';
      arrow.style.transform = 'rotate(225deg)';
    }
  }

  function showCoachStep(idx) {
    if (closed) return;
    stepIdx = idx;
    const step = COACH_STEPS[idx];
    const usesFocus = !!document.querySelector('a[href="#focus"]');
    const targetHash = '#' + (usesFocus ? step.navHash[0] : step.navHash[1]);
    if (location.hash !== targetHash) location.hash = targetHash;

    timers.push(setTimeout(() => {
      if (closed) return;
      if (step.subtab) {
        const subBtn = document.querySelector(`[data-subtab="${step.subtab}"]`);
        if (subBtn && !subBtn.classList.contains('selected')) subBtn.click();
      }
      timers.push(setTimeout(() => {
        if (closed) return;
        const target = step.findTarget();
        target?.scrollIntoView?.({ block: 'center', behavior: 'instant' });
        root.querySelector('#coach-eyebrow').textContent = step.eyebrow;
        root.querySelector('#coach-body').textContent = step.body;
        root.querySelector('#coach-dots').innerHTML = COACH_STEPS.map((_, i) =>
          `<span style="height:6px;width:${i === idx ? '20px' : '6px'};border-radius:999px;background:#ffffff;opacity:${i === idx ? '0.95' : '0.28'};transition:all 260ms cubic-bezier(0.22,1,0.36,1)"></span>`
        ).join('');
        root.querySelector('#coach-next').textContent = idx === COACH_STEPS.length - 1 ? '✓' : '→';
        requestAnimationFrame(positionCoachmark);
      }, 75));
    }, 85));
  }

  root.querySelector('#coach-next').addEventListener('click', () => {
    if (stepIdx + 1 < COACH_STEPS.length) showCoachStep(stepIdx + 1);
    else finish();
  });

  // 1) "hello" -> "नमस्ते"
  const enEnd = animateLayeredPaths('.sf-hello-stroke', HELLO_EN_PATHS.length, 1650, 70);
  timers.push(setTimeout(() => {
    const hi = root.querySelector('#hello-svg-hi');
    if (hi) { hi.style.opacity = '1'; hi.style.transform = 'scale(1)'; }
    animateLayeredPaths('.sf-hello-hi-stroke', HELLO_HI_PATHS.length, 1450, 40);
  }, Math.min(1600, enEnd)));

  const startCoachTour = () => {
    if (closed) return;
    const splash = root.querySelector('#hello-splash');
    const coach = root.querySelector('#reaura-coach-layer');
    if (splash) { splash.style.opacity = '0'; splash.style.pointerEvents = 'none'; }
    if (coach) { coach.style.opacity = '1'; coach.style.pointerEvents = 'auto'; }
    window.addEventListener('resize', positionCoachmark);
    showCoachStep(0);
  };
  root.querySelector('#hello-get-started').addEventListener('click', startCoachTour);

  // 2) Smooth optical transition from Image A -> Image B ("Made by Dhyan" + Get Started ↗)
  timers.push(setTimeout(() => {
    const s1 = root.querySelector('#hello-stage-1');
    const d1 = root.querySelector('#stage-1-dots');
    const s2 = root.querySelector('#hello-stage-2');
    if (s1) { s1.style.opacity = '0'; s1.style.filter = 'blur(12px)'; s1.style.transform = 'scale(0.94) translateY(-10px)'; }
    if (d1) d1.style.opacity = '0';
    if (s2) { s2.style.opacity = '1'; s2.style.transform = 'scale(1)'; s2.style.pointerEvents = 'auto'; }
    root.querySelector('#made-by-title')?.classList.add('reveal-on');
  }, 3350));
}
