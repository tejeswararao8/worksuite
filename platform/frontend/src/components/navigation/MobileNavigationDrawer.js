import { useEffect } from 'react';

/**
 * Behaviour for the off-canvas navigation drawer (the sidebar element itself is `containerId`):
 * backdrop, body scroll lock, Escape to close, focus moved into the drawer, Tab trapped, focus restored on close.
 */
export default function MobileNavigationDrawer({ open, onClose, containerId }) {
  useEffect(() => {
    if (!open) return undefined;
    const container = document.getElementById(containerId);
    const opener = document.activeElement;
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const focusables = () => Array.from(container?.querySelectorAll('a[href], button:not([disabled]), input, [tabindex]:not([tabindex="-1"])') || [])
      .filter((el) => el.offsetParent !== null && !el.closest('[inert]'));
    const focusTimer = setTimeout(() => focusables()[0]?.focus(), 40); // after the slide-in has made the drawer visible
    const onKey = (e) => {
      if (e.key === 'Escape') { onClose(); return; }
      if (e.key !== 'Tab') return;
      const list = focusables();
      if (!list.length) return;
      const first = list[0];
      const last = list[list.length - 1];
      if (e.shiftKey && document.activeElement === first) { e.preventDefault(); last.focus(); }
      else if (!e.shiftKey && document.activeElement === last) { e.preventDefault(); first.focus(); }
    };
    document.addEventListener('keydown', onKey);
    return () => {
      clearTimeout(focusTimer);
      document.body.style.overflow = prevOverflow;
      document.removeEventListener('keydown', onKey);
      opener?.focus?.();
    };
  }, [open, onClose, containerId]);

  return (
    <div
      onClick={onClose}
      aria-hidden="true"
      className={`fixed inset-0 z-drawer bg-slate-950/55 backdrop-blur-[2px] transition-opacity duration-nav ease-nav motion-reduce:transition-none lg:hidden ${open ? 'opacity-100' : 'pointer-events-none opacity-0'}`}
    />
  );
}