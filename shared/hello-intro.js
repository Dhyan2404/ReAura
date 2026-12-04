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
    eyebrow: 'FOCUS TIMER & SUPER BATTERY SAVER',
    title: 'Stay in flow with zero drain',
    body: 'Use Countdown, Pomodoro, or Stopwatch. With Super Battery Saver ON, timers sync to the cloud and compute exact elapsed time when you reopen ReAura.'
  },
  {
    eyebrow: 'ON-DEVICE APP BLOCKING',
    title: 'Block distractions privately',
    body: 'Block selected apps, YouTube Shorts, and Instagram Reels. Your data stays on your mobile — no messages, passwords, or screenshots are uploaded.'
  },
  {
    eyebrow: '2D PDF TIMETABLE & JEE SYLLABUS',
    title: 'Smart FR05 Schedule & 10+ Topics',
    body: 'Import your weekly coaching PDF matched strictly to your batch row, track 10+ subtopics per chapter, and turn backlogs into daily To-Dos.'
  },
  {
    eyebrow: 'CLOUD SYNC & GLOBAL LEADERBOARD',
    title: 'Connect devices & track rank',
    body: 'Sign in with Gmail or scan a QR between phones and PC to sync everything, and view your rank on the Global Community Leaderboard.'
  }
];

export function shouldShowHelloIntro() {
  try { return !localStorage.getItem(STORAGE_KEY); } catch { return false; }
}

/** Plays "hello" + "नमस्ते" writing -> "Made by Dhyan" writing -> Quick App Tutorial (with Skip) -> Home. */
export function playHelloIntro({ force = false, onDone } = {}) {
  if (typeof document === 'undefined') { onDone?.(); return; }
  if (!force && !shouldShowHelloIntro()) { onDone?.(); return; }
  try { localStorage.setItem(STORAGE_KEY, '1'); } catch {}

  document.getElementById('reaura-hello-intro')?.remove();
  const root = document.createElement('div');
  root.id = 'reaura-hello-intro';
  root.style.cssText = [
    'position:fixed;inset:0;z-index:99999;display:grid;place-items:center;',
    'background:radial-gradient(circle at 25% 20%, rgba(124,132,255,0.24), transparent 55%), var(--bg, #0d1322);',
    'backdrop-filter:blur(28px);-webkit-backdrop-filter:blur(28px);',
    'color:var(--ink, #f4f7ff);transition:opacity 620ms cubic-bezier(0.22,1,0.36,1), transform 620ms cubic-bezier(0.22,1,0.36,1);',
    'padding:24px;'
  ].join('');

  root.innerHTML = `
    <button type="button" id="hello-skip-top" style="position:fixed;top:20px;right:20px;z-index:2;padding:8px 14px;border-radius:999px;border:1px solid rgba(140,160,210,0.3);background:rgba(140,160,210,0.12);color:inherit;font-size:13px;cursor:pointer;">Skip tutorial</button>

    <div id="hello-stage-1" style="display:flex;flex-direction:column;align-items:center;gap:24px;transition:opacity 550ms ease, transform 550ms ease;max-width:460px;width:100%;">
      <svg viewBox="-150 -60 2600 840" style="width:100%;max-width:340px;height:auto;overflow:visible">
        <g transform="scale(1,-1) translate(0,-728)">
          ${HELLO_EN_PATHS.map(d => `<path class="sf-hello-stroke" d="${d}" fill="none" stroke="currentColor" stroke-width="58" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
        </g>
      </svg>
      <svg id="hello-svg-hi" viewBox="-40 -90 2480 1120" style="width:76%;max-width:260px;height:auto;overflow:visible;opacity:0;transition:opacity 280ms ease">
        <g transform="scale(1,-1) translate(0,-938)">
          ${HELLO_HI_PATHS.map(d => `<path class="sf-hello-hi-stroke" d="${d}" fill="none" stroke="currentColor" stroke-width="56" stroke-linecap="round" stroke-linejoin="round"/>`).join('')}
        </g>
      </svg>
    </div>

    <div id="hello-stage-2" style="position:absolute;inset:0;display:grid;place-items:center;opacity:0;transform:scale(0.94);pointer-events:none;transition:opacity 600ms cubic-bezier(0.22,1,0.36,1), transform 600ms cubic-bezier(0.22,1,0.36,1);">
      <div style="text-align:center;max-width:440px;padding:0 20px">
        <div style="font-size:12px;letter-spacing:0.28em;text-transform:uppercase;opacity:0.65;margin-bottom:14px">REAURA</div>
        <div id="made-by-write" style="font-size:clamp(30px,5vw,44px);font-weight:700;letter-spacing:-0.02em;min-height:1.25em;font-style:italic"></div>
        <svg viewBox="0 0 360 18" style="width:220px;max-width:75%;height:auto;margin:6px auto 0;display:block">
          <path id="made-by-line" d="M 10 10 Q 180 2 350 11" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round"/>
        </svg>
        <div style="margin-top:10px;font-size:14px;opacity:0.7">Your next good hour</div>
      </div>
    </div>

    <div id="hello-stage-3" style="position:absolute;inset:0;display:grid;place-items:center;opacity:0;transform:translateY(16px) scale(0.96);pointer-events:none;transition:opacity 550ms cubic-bezier(0.22,1,0.36,1), transform 550ms cubic-bezier(0.22,1,0.36,1);padding:20px;">
      <div class="card" style="max-width:440px;width:100%;margin:0;padding:24px;border-radius:24px;border:1px solid rgba(150,170,220,0.22);background:rgba(20,28,48,0.72);backdrop-filter:blur(24px);">
        <div id="tut-eyebrow" class="eyebrow"></div>
        <h2 id="tut-title" style="margin:6px 0 10px"></h2>
        <p id="tut-body" class="muted" style="line-height:1.6"></p>
        <div id="tut-dots" style="display:flex;gap:6px;margin:16px 0"></div>
        <div style="display:flex;gap:10px;justify-content:space-between;align-items:center">
          <button type="button" id="tut-skip" class="btn ghost">Skip tutorial</button>
          <div style="display:flex;gap:8px">
            <button type="button" id="tut-prev" class="btn secondary">Back</button>
            <button type="button" id="tut-next" class="btn">Next</button>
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
    root.style.transform = 'scale(1.04)';
    setTimeout(() => { root.remove(); onDone?.(); }, 600);
  };

  root.querySelector('#hello-skip-top').addEventListener('click', finish);
  root.querySelector('#tut-skip').addEventListener('click', finish);

  const animatePaths = (selector, totalMs, delayOffset = 0) => {
    const els = [...root.querySelectorAll(selector)];
    const lens = els.map(p => (typeof p.getTotalLength === 'function' ? p.getTotalLength() : 600));
    const sum = Math.max(1, lens.reduce((a, b) => a + b, 0));
    let elapsed = delayOffset;
    els.forEach((p, i) => {
      const L = lens[i];
      const dur = Math.max(140, Math.round((L / sum) * totalMs));
      p.style.strokeDasharray = `${L}`;
      p.style.strokeDashoffset = `${L}`;
      p.style.transition = `stroke-dashoffset ${dur}ms cubic-bezier(0.45,0,0.55,1) ${elapsed}ms`;
      elapsed += Math.round(dur * 0.85);
    });
    requestAnimationFrame(() => requestAnimationFrame(() => {
      els.forEach(p => { p.style.strokeDashoffset = '0'; });
    }));
    return elapsed + 160;
  };

  let slideIdx = 0;
  const renderSlide = () => {
    const s = TUTORIAL_SLIDES[slideIdx];
    root.querySelector('#tut-eyebrow').textContent = `${slideIdx + 1} / ${TUTORIAL_SLIDES.length} · ${s.eyebrow}`;
    root.querySelector('#tut-title').textContent = s.title;
    root.querySelector('#tut-body').textContent = s.body;
    root.querySelector('#tut-dots').innerHTML = TUTORIAL_SLIDES.map((_, i) =>
      `<span style="height:6px;width:${i === slideIdx ? '22px' : '6px'};border-radius:999px;background:currentColor;opacity:${i === slideIdx ? '0.9' : '0.28'};transition:all 250ms ease"></span>`
    ).join('');
    root.querySelector('#tut-prev').style.visibility = slideIdx === 0 ? 'hidden' : 'visible';
    root.querySelector('#tut-next').textContent = slideIdx === TUTORIAL_SLIDES.length - 1 ? 'Start Using ReAura' : 'Next';
  };
  root.querySelector('#tut-prev').addEventListener('click', () => { if (slideIdx > 0) { slideIdx--; renderSlide(); } });
  root.querySelector('#tut-next').addEventListener('click', () => {
    if (slideIdx + 1 < TUTORIAL_SLIDES.length) { slideIdx++; renderSlide(); }
    else finish();
  });

  // 1) Write "hello" then "नमस्ते"
  const enEnd = animatePaths('.sf-hello-stroke', 1800, 60);
  timers.push(setTimeout(() => {
    const hi = root.querySelector('#hello-svg-hi');
    if (hi) hi.style.opacity = '1';
    animatePaths('.sf-hello-hi-stroke', 1550, 40);
  }, Math.min(1750, enEnd)));

  // 2) Smooth transition to writing "Made by Dhyan" + underline stroke
  timers.push(setTimeout(() => {
    const s1 = root.querySelector('#hello-stage-1');
    const s2 = root.querySelector('#hello-stage-2');
    if (s1) { s1.style.opacity = '0'; s1.style.transform = 'scale(0.94) translateY(-12px)'; }
    if (s2) { s2.style.opacity = '1'; s2.style.transform = 'scale(1)'; }
    const target = root.querySelector('#made-by-write');
    const phrase = 'Made by Dhyan';
    for (let i = 0; i <= phrase.length; i++) {
      timers.push(setTimeout(() => { if (target) target.textContent = phrase.slice(0, i); }, i * 85));
    }
    animatePaths('#made-by-line', 750, 450);
  }, 3550));

  // 3) Smooth transition to small interactive tutorial (with Skip option)
  timers.push(setTimeout(() => {
    const s2 = root.querySelector('#hello-stage-2');
    const s3 = root.querySelector('#hello-stage-3');
    if (s2) { s2.style.opacity = '0'; s2.style.transform = 'scale(0.95) translateY(-10px)'; }
    if (s3) { s3.style.opacity = '1'; s3.style.transform = 'translateY(0) scale(1)'; s3.style.pointerEvents = 'auto'; }
    renderSlide();
  }, 5650));
}
