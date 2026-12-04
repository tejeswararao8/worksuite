import { createPortal } from 'react-dom';

/** Tooltip for collapsed-sidebar icons. Portal + fixed coordinates so the scroller's edge mask cannot clip it. */
export default function SidebarTooltip({ tip }) {
  if (!tip) return null;
  const { label, rect, rtl } = tip;
  const side = rtl ? { right: window.innerWidth - rect.left + 12 } : { left: rect.right + 12 };
  return createPortal(
    <div
      role="tooltip"
      style={{ top: rect.top + rect.height / 2, ...side, transform: 'translateY(-50%)' }}
      className="pointer-events-none fixed z-popover animate-slide-in whitespace-nowrap rounded-lg bg-slate-900 px-2.5 py-1.5 text-xs font-medium text-white shadow-popover ring-1 ring-white/10"
    >
      {label}
    </div>,
    document.body,
  );
}