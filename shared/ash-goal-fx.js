// Next-level Regain Focus & Stopwatch Completion Effect (Web, Desktop & Extension).
// Sweeping ash disintegration + vortex comet embers to Daily Goal + Goal Crushed golden fireworks.

export function playAshToGoalEffect({ durationMinutes = 0, goalComplete = false, sourceSelector = '.timer-card, .home-clock', targetSelector = '.v4-hero' } = {}) {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  if (document.documentElement.dataset.reduced === 'true') return;

  const srcEl = document.querySelector(sourceSelector);
  const dstEl = document.querySelector(targetSelector);
  if (!srcEl && !dstEl) return;

  const sRect = srcEl?.getBoundingClientRect() || { left: window.innerWidth * 0.15, top: window.innerHeight * 0.45, width: window.innerWidth * 0.7, height: 180 };
  const dRect = dstEl?.getBoundingClientRect() || { left: window.innerWidth * 0.15, top: 60, width: window.innerWidth * 0.7, height: 160 };

  const canvas = document.createElement('canvas');
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  canvas.width = Math.round(window.innerWidth * dpr);
  canvas.height = Math.round(window.innerHeight * dpr);
  canvas.style.cssText = 'position:fixed;inset:0;width:100vw;height:100vh;pointer-events:none;z-index:99999;';
  document.body.appendChild(canvas);

  const ctx = canvas.getContext('2d');
  ctx.scale(dpr, dpr);

  srcEl?.animate([
    { transform: 'scale(1)', filter: 'brightness(1)' },
    { transform: 'scale(0.96)', filter: 'brightness(1.4)', opacity: 0.55 },
    { transform: 'scale(1)', opacity: 1, filter: 'brightness(1)' },
  ], { duration: 480, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' });

  const tx = dRect.left + dRect.width * 0.60;
  const ty = Math.max(96, dRect.top + dRect.height * 0.45);

  const colors = ['#6ee7b7', '#34d399', '#fde047', '#f8fafc', '#60a5fa'];
  const fwColors = ['#fbbf24', '#34d399', '#fef08a', '#a78bfa', '#fb7185'];
  const particles = [];
  const total = goalComplete ? 220 : 165;

  for (let i = 0; i < total; i++) {
    if (goalComplete && i >= 165) {
      const ang = (Math.PI * 2 * (i - 165)) / 55 + (Math.random() - 0.5) * 0.2;
      const spd = 110 + Math.random() * 190;
      particles.push({
        kind: 2, sx: tx, sy: ty, px: tx, py: ty,
        vx: Math.cos(ang) * spd, vy: Math.sin(ang) * spd,
        size: 2.8 + Math.random() * 3.2, color: fwColors[i % fwColors.length],
        delay: 0.78 + Math.random() * 0.12, dur: 0.72 + Math.random() * 0.35, seed: Math.random() * 6.28,
      });
    } else {
      const normX = (i % 82) / 82;
      const isAsh = i % 5 === 0 || i % 5 === 3;
      const sx = sRect.left + normX * sRect.width;
      const sy = sRect.top + sRect.height * (0.15 + Math.random() * 0.7);
      particles.push({
        kind: isAsh ? 0 : 1,
        sx, sy, px: sx, py: sy,
        ctrlX: (sx + tx) * 0.5 + (Math.random() - 0.5) * 200,
        ctrlY: Math.min(sy, ty) - 65 - Math.random() * 160,
        vx: (Math.random() - 0.5) * 105,
        vy: 35 + Math.random() * 100,
        size: isAsh ? (3.0 + Math.random() * 3.6) : (2.6 + Math.random() * 3.6),
        color: isAsh ? (i % 2 === 0 ? '#71717a' : '#e4e4e7') : colors[i % colors.length],
        delay: normX * 0.26,
        dur: isAsh ? (0.76 + Math.random() * 0.42) : (0.64 + Math.random() * 0.32),
        seed: Math.random() * Math.PI * 2,
      });
    }
  }

  let shockFired = false;
  const startAt = performance.now();
  const totalDur = 1720;

  function frame(now) {
    const elapsed = (now - startAt) / 1000;
    ctx.clearRect(0, 0, window.innerWidth, window.innerHeight);

    if (elapsed <= 0.34) {
      const pSweep = elapsed / 0.34;
      const bx = sRect.left + pSweep * sRect.width;
      ctx.save();
      ctx.globalAlpha = Math.sin(pSweep * Math.PI) * 0.9;
      ctx.strokeStyle = '#fde047';
      ctx.lineWidth = 3.5;
      ctx.beginPath();
      ctx.moveTo(bx, sRect.top + 8);
      ctx.lineTo(bx, sRect.top + sRect.height - 8);
      ctx.stroke();
      ctx.restore();
    }

    let activeCount = 0;
    for (const p of particles) {
      const tRaw = (elapsed - p.delay) / p.dur;
      if (tRaw < 0 || tRaw > 1) {
        if (tRaw < 0) activeCount++;
        continue;
      }
      activeCount++;
      if (p.kind === 0) {
        const x = p.sx + p.vx * tRaw + Math.sin(tRaw * 12 + p.seed) * 10;
        const y = p.sy + p.vy * tRaw * tRaw + Math.cos(tRaw * 8 + p.seed) * 6;
        ctx.save();
        ctx.globalAlpha = Math.max(0, 1 - tRaw) * 0.88;
        ctx.fillStyle = p.color;
        ctx.translate(x, y);
        ctx.rotate(tRaw * 5.5 + p.seed);
        ctx.fillRect(-p.size / 2, -p.size / 2, p.size, p.size * 0.65);
        ctx.restore();
      } else if (p.kind === 1) {
        const ease = 1 - Math.pow(1 - tRaw, 2.3);
        const inv = 1 - ease;
        const x = inv * inv * p.sx + 2 * inv * ease * p.ctrlX + ease * ease * tx + Math.sin(ease * 10 + p.seed) * 10 * (1 - ease);
        const y = inv * inv * p.sy + 2 * inv * ease * p.ctrlY + ease * ease * ty;
        ctx.save();
        ctx.globalAlpha = Math.sin(Math.min(1, tRaw) * Math.PI);
        ctx.strokeStyle = p.color;
        ctx.lineWidth = p.size * 0.9;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(p.px, p.py);
        ctx.lineTo(x, y);
        ctx.stroke();
        ctx.fillStyle = '#ffffff';
        ctx.beginPath();
        ctx.arc(x, y, p.size * 0.56, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
        p.px = x;
        p.py = y;
      } else {
        const dec = 1 - Math.pow(1 - tRaw, 2);
        const x = p.sx + p.vx * dec;
        const y = p.sy + p.vy * dec + 40 * tRaw * tRaw;
        ctx.save();
        ctx.globalAlpha = Math.max(0, 1 - tRaw);
        ctx.strokeStyle = p.color;
        ctx.lineWidth = p.size * 0.85;
        ctx.beginPath();
        ctx.moveTo(p.px, p.py);
        ctx.lineTo(x, y);
        ctx.stroke();
        ctx.restore();
        p.px = x;
        p.py = y;
      }
    }

    if (!shockFired && elapsed >= 0.78) {
      shockFired = true;
      dstEl?.animate([
        { transform: 'scale(1)', boxShadow: '0 0 0 0 rgba(52,211,153,0)' },
        { transform: 'scale(1.04)', boxShadow: `0 0 0 14px ${goalComplete ? 'rgba(251,191,36,0.42)' : 'rgba(52,211,153,0.42)'}` },
        { transform: 'scale(1)', boxShadow: '0 0 0 32px rgba(52,211,153,0)' },
      ], { duration: 580, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' });

      if (durationMinutes > 0 || goalComplete) {
        const badge = document.createElement('div');
        badge.textContent = goalComplete
          ? `★ DAILY GOAL CRUSHED! (+${durationMinutes}m)`
          : `+${durationMinutes}m → Daily Goal ⚡`;
        badge.style.cssText = `position:fixed;left:${Math.round(tx)}px;top:${Math.round(ty - 10)}px;transform:translate(-50%,-50%);padding:7px 16px;border-radius:999px;background:${goalComplete ? '#422006' : '#064e3b'};color:${goalComplete ? '#fef08a' : '#6ee7b7'};border:1.5px solid ${goalComplete ? '#fbbf24' : '#34d399'};font-weight:800;font-size:13.5px;z-index:100000;pointer-events:none;box-shadow:0 12px 28px rgba(0,0,0,0.5);`;
        document.body.appendChild(badge);
        badge.animate([
          { opacity: 0, transform: 'translate(-50%, 6px) scale(0.8)' },
          { opacity: 1, transform: 'translate(-50%, -22px) scale(1.06)', offset: 0.28 },
          { opacity: 0, transform: 'translate(-50%, -62px) scale(0.98)' },
        ], { duration: 1250, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' }).onfinish = () => badge.remove();
      }
    }

    if (elapsed * 1000 < totalDur && (activeCount > 0 || !shockFired)) {
      requestAnimationFrame(frame);
    } else {
      canvas.remove();
    }
  }

  requestAnimationFrame(frame);
}
