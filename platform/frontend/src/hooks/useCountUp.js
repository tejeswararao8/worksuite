import { useEffect, useState } from 'react';

export const prefersReducedMotion = () =>
  typeof window !== 'undefined' && !!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

/** Animates a number from 0 to `target` (ease-out). Returns the target immediately for reduced motion. */
export function useCountUp(target, { duration = 1400, delay = 0, decimals = 0 } = {}) {
  const [value, setValue] = useState(() => (prefersReducedMotion() ? target : 0));

  useEffect(() => {
    if (prefersReducedMotion()) { setValue(target); return undefined; }
    let raf = 0;
    let startTs = 0;
    const timer = setTimeout(() => {
      const tick = (ts) => {
        if (!startTs) startTs = ts;
        const p = Math.min((ts - startTs) / duration, 1);
        setValue(target * (1 - Math.pow(1 - p, 3)));
        if (p < 1) raf = requestAnimationFrame(tick);
      };
      raf = requestAnimationFrame(tick);
    }, delay);
    return () => { clearTimeout(timer); cancelAnimationFrame(raf); };
  }, [target, duration, delay]);

  return Number(value.toFixed(decimals));
}

/** Becomes true after `delay` ms (immediately for reduced motion). */
export function useTimedFlag(delay) {
  const [on, setOn] = useState(() => prefersReducedMotion());
  useEffect(() => {
    if (prefersReducedMotion()) { setOn(true); return undefined; }
    const timer = setTimeout(() => setOn(true), delay);
    return () => clearTimeout(timer);
  }, [delay]);
  return on;
}