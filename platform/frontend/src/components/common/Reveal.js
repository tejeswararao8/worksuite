import { useEffect, useRef, useState } from 'react';

/**
 * Scroll-triggered reveal. Uses IntersectionObserver + CSS transitions (no animation
 * library). Content stays visible if IntersectionObserver is unavailable, and
 * prefers-reduced-motion disables the transition in CSS.
 */
export default function Reveal({ as: Tag = 'div', delay = 0, className = '', children, style, ...rest }) {
  const ref = useRef(null);
  const [armed, setArmed] = useState(false);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const el = ref.current;
    if (!el || typeof IntersectionObserver === 'undefined') return undefined;
    const rect = el.getBoundingClientRect();
    if (rect.top < window.innerHeight * 0.92 && rect.bottom > 0) {
      // Already on screen at mount: show without waiting for the observer.
      setVisible(true);
      return undefined;
    }
    setArmed(true);
    const io = new IntersectionObserver(([entry]) => {
      if (entry.isIntersecting) { setVisible(true); io.disconnect(); }
    }, { rootMargin: '0px 0px -8% 0px', threshold: 0.08 });
    io.observe(el);
    return () => io.disconnect();
  }, []);

  return (
    <Tag
      ref={ref}
      className={`ws-reveal${armed ? ' is-armed' : ''}${visible ? ' is-visible' : ''} ${className}`.trim()}
      style={{ ...style, '--reveal-delay': `${delay}ms` }}
      {...rest}
    >
      {children}
    </Tag>
  );
}