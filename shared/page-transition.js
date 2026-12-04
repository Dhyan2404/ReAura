let activeAnim = null;

/** Animate view transitions with directional spring physics or gentle cross-fade. */
export function animateViewTransition(el, { style = 'spring', direction = 1, reduced = false } = {}) {
  if (!el || typeof el.animate !== 'function') return null;
  activeAnim?.cancel?.();
  activeAnim = null;
  if (reduced || style === 'none' || globalThis.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
    return null;
  }
  const rtl = globalThis.getComputedStyle?.(el)?.direction === 'rtl' ? -1 : 1;
  const dir = (direction >= 0 ? 1 : -1) * rtl;

  if (style === 'fade') {
    activeAnim = el.animate(
      [
        { opacity: 0.25, transform: 'scale(0.988)' },
        { opacity: 1, transform: 'scale(1)' }
      ],
      { duration: 220, easing: 'cubic-bezier(0.16, 1, 0.3, 1)' }
    );
    return activeAnim;
  }

  activeAnim = el.animate(
    [
      { opacity: 0.55, transform: `translate3d(${dir * 26}px, 6px, 0) scale(0.992)` },
      { opacity: 1, transform: 'translate3d(0, 0, 0) scale(1)' }
    ],
    { duration: 310, easing: 'cubic-bezier(0.22, 1, 0.36, 1)' }
  );
  return activeAnim;
}
