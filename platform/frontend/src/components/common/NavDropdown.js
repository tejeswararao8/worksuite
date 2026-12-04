import { useEffect, useId, useRef, useState } from 'react';
import { ChevronDown } from 'lucide-react';

/**
 * Accessible disclosure dropdown shell for the navbar.
 * `children` is a render function receiving `close`, so any panel (MegaMenu, simple list) can be used.
 * - Click / Enter / Space toggles; hover opens on mouse pointers.
 * - Escape closes and returns focus; ArrowUp/Down move between the panel's buttons.
 * - Focus leaving the component closes it.
 * variant "mega" panels are laid out against the navbar container, "narrow" ones against the trigger.
 */
export default function NavDropdown({ label, variant = 'narrow', children }) {
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const panelRef = useRef(null);
  const closeTimer = useRef(null);
  const id = useId();

  useEffect(() => () => clearTimeout(closeTimer.current), []);

  const close = () => setOpen(false);

  const onKeyDown = (e) => {
    if (e.key === 'Escape' && open) {
      setOpen(false);
      triggerRef.current?.focus();
    } else if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
      e.preventDefault();
      if (!open) setOpen(true);
      requestAnimationFrame(() => {
        const list = Array.from(panelRef.current?.querySelectorAll('button') || []);
        if (!list.length) return;
        const idx = list.indexOf(document.activeElement);
        const next = e.key === 'ArrowDown' ? (idx + 1) % list.length : (idx <= 0 ? list.length - 1 : idx - 1);
        list[next].focus();
      });
    }
  };
  const onBlur = (e) => { if (!rootRef.current?.contains(e.relatedTarget)) setOpen(false); };
  const hoverOpen = (e) => { if (e.pointerType === 'mouse') { clearTimeout(closeTimer.current); setOpen(true); } };
  const hoverClose = (e) => { if (e.pointerType === 'mouse') closeTimer.current = setTimeout(() => setOpen(false), 140); };

  return (
    <div
      className={`ws-nav__item ws-nav__item--${variant}`}
      ref={rootRef}
      onKeyDown={onKeyDown}
      onBlur={onBlur}
      onPointerEnter={hoverOpen}
      onPointerLeave={hoverClose}
    >
      <button
        ref={triggerRef}
        type="button"
        className="ws-nav__link"
        aria-expanded={open}
        aria-controls={id}
        aria-haspopup="true"
        onClick={() => setOpen((o) => !o)}
      >
        {label}
        <ChevronDown size={14} className="ws-nav__chevron" aria-hidden="true" />
      </button>
      <div id={id} ref={panelRef} className={`ws-menu ws-menu--${variant}${open ? ' is-open' : ''}`} inert={!open}>
        {children({ close, open })}
      </div>
    </div>
  );
}