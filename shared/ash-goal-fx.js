// Regain-inspired Focus Completion Animation: timer bar disintegrates into glowing ash & ember particles
// that arc across the screen into the Daily Goal card with a shockwave surge & +Xm badge.

export function playAshToGoalEffect({ durationMinutes = 0, sourceSelector = '.timer-card, .home-clock', targetSelector = '.v4-hero' } = {}) {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  if (document.documentElement.dataset.reduced === 'true') return;

  const srcEl = document.querySelector(sourceSelector);
  const dstEl = document.querySelector(targetSelector);
  if (!srcEl || !dstEl) return;

  const sRect = srcEl.getBoundingClientRect();
  const dRect = dstEl.getBoundingClientRect();
  if (!sRect.width || !dRect.width) return;

  const canvas = document.createElement('canvas');
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  canvas.width = Math.round(window.innerWidth * dpr);
  canvas.height = Math.round(window.innerHeight * dpr);
  canvas.style.cssText = 'position:fixed;inset:0;width:100vw;height:100vh;pointer-events:none;z-index:99999;';
  document.body.appendChild(canvas);

  const ctx = canvas.getContext('2d');
  ctx.scale(dpr, dpr);

  // Subtle shatter tremor on the timer card
  srcEl.animate([
    { transform: 'translateX(0) scale(1)', filter: 'brightness(1)' },
    { transform: 'translateX(-4px) scale(0.985)', filter: 'brightness(1.35)' },
    { transform: 'translateX(4px) scale(0.975)', opacity: 0.72 },
    { transform: 'translateX(0) scale(1)', opacity: 1, filter: 'brightness(1)' },
  ], { duration: 480, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' });

  const tx = dRect.left + dRect.width * 0.62;
  const ty = dRect.top + dRect.height * 0.45;

  const colors = ['#6ee7b7', '#34d399', '#fde047', '#f8fafc', '#93c5fd', '#71717a', '#a1a1aa'];
  const particles = [];
  const total = 105;

  for (let i = 0; i < total; i++) {
    const isAsh = i % 3 === 0;
    const sx = sRect.left + Math.random() * sRect.width;
    const sy = sRect.top + sRect.height * (0.18 + Math.random() * 0.65);
    const delay = Math.random() * 0.24;
    const dur = isAsh ? (0.75 + Math.random() * 0.45) : (0.72 + Math.random() * 0.38);
    const ctrlX = (sx + tx) * 0.5 + (Math.random() - 0.5) * 180;
    const ctrlY = Math.min(sy, ty) - 60 - Math.random() * 140;
    particles.push({
      isAsh,
      sx, sy,
      px: sx, py: sy,
      ctrlX, ctrlY,
      vx: (Math.random() - 0.5) * 90,
      vy: 30 + Math.random() * 90,
      size: isAsh ? (2.4 + Math.random() * 3.2) : (2.2 + Math.random() * 3.4),
      color: isAsh ? (i % 2 === 0 ? '#71717a' : '#d4d4d8') : colors[i % 5],
      delay,
      dur,
      seed: Math.random() * Math.PI * 2,
    });
  }

  let shockFired = false;
  const startAt = performance.now();
  const totalDur = 1480;

  function frame(now) {
    const elapsed = (now - startAt) / 1000;
    ctx.clearRect(0, 0, window.innerWidth, window.innerHeight);

    let activeCount = 0;
    for (const p of particles) {
      const tRaw = (elapsed - p.delay) / p.dur;
      if (tRaw < 0 || tRaw > 1) {
        if (tRaw < 0) activeCount++;
        continue;
      }
      activeCount++;
      if (p.isAsh) {
        // Burnt cinders flake & fall lightly like ashes
        const x = p.sx + p.vx * tRaw + Math.sin(tRaw * 11 + p.seed) * 10;
        const y = p.sy + p.vy * tRaw * tRaw + Math.cos(tRaw * 8 + p.seed) * 6;
        const alpha = Math.max(0, 1 - tRaw);
        ctx.save();
        ctx.globalAlpha = alpha * 0.85;
        ctx.fillStyle = p.color;
        ctx.translate(x, y);
        ctx.rotate(tRaw * 5 + p.seed);
        ctx.fillRect(-p.size / 2, -p.size / 2, p.size, p.size * 0.72);
        ctx.restore();
      } else {
        // Luminous embers arc to the Daily Goal ring
        const ease = 1 - Math.pow(1 - tRaw, 2.2);
        const inv = 1 - ease;
        const x = inv * inv * p.sx + 2 * inv * ease * p.ctrlX + ease * ease * tx + Math.sin(ease * 9 + p.seed) * 9 * (1 - ease);
        const y = inv * inv * p.sy + 2 * inv * ease * p.ctrlY + ease * ease * ty;
        ctx.save();
        ctx.globalAlpha = Math.sin(Math.min(1, tRaw) * Math.PI);
        ctx.strokeStyle = p.color;
        ctx.lineWidth = p.size * 0.85;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(p.px, p.py);
        ctx.lineTo(x, y);
        ctx.stroke();

        ctx.fillStyle = '#ffffff';
        ctx.beginPath();
        ctx.arc(x, y, p.size * 0.55, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
        p.px = x;
        p.py = y;
      }
    }

    // Impact pulse on the Daily Goal hero when the ember stream arrives (~0.85s)
    if (!shockFired && elapsed >= 0.82) {
      shockFired = true;
      dstEl.animate([
        { transform: 'scale(1)', boxShadow: '0 0 0 0 rgba(52,211,153,0)' },
        { transform: 'scale(1.032)', boxShadow: '0 0 0 12px rgba(52,211,153,0.34)' },
        { transform: 'scale(1)', boxShadow: '0 0 0 26px rgba(52,211,153,0)' },
      ], { duration: 540, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' });

      if (durationMinutes > 0) {
        const badge = document.createElement('div');
        badge.textContent = `+${durationMinutes}m → Daily Goal ✨`;
        badge.style.cssText = `position:fixed;left:${Math.round(tx)}px;top:${Math.round(ty - 12)}px;transform:translate(-50%,-50%);padding:6px 14px;border-radius:999px;background:#064e3b;color:#6ee7b7;border:1px solid #34d399;font-weight:800;font-size:13px;z-index:100000;pointer-events:none;box-shadow:0 10px 25px rgba(0,0,0,0.45);`;
        document.body.appendChild(badge);
        badge.animate([
          { opacity: 0, transform: 'translate(-50%, 6px) scale(0.8)' },
          { opacity: 1, transform: 'translate(-50%, -18px) scale(1.06)', offset: 0.3 },
          { opacity: 0, transform: 'translate(-50%, -52px) scale(0.98)' },
        ], { duration: 1150, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' }).onfinish = () => badge.remove();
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
