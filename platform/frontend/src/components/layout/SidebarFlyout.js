import { createPortal } from 'react-dom';
import { useTranslation } from 'react-i18next';
import SidebarItem from './SidebarItem';

/**
 * Floating panel next to a collapsed-sidebar icon: a tooltip for single links, a small menu for groups.
 * Rendered in a portal with fixed coordinates: the nav scroller uses a mask-image fade, which would clip it otherwise.
 */
export default function SidebarFlyout({ flyout, activeId, onEnter, onLeave, onNavigate }) {
  const { t } = useTranslation();
  if (!flyout) return null;
  const { group, single, rect, rtl } = flyout;
  const side = rtl ? { right: window.innerWidth - rect.left + 12 } : { left: rect.right + 12 };

  if (single) {
    return createPortal(
      <div
        role="tooltip"
        style={{ top: rect.top + rect.height / 2, ...side, transform: 'translateY(-50%)' }}
        className="pointer-events-none fixed z-popover animate-slide-in whitespace-nowrap rounded-lg bg-slate-900 px-2.5 py-1.5 text-xs font-medium text-white shadow-popover ring-1 ring-white/10"
      >
        {t(`shell.nav.${single.id}`)}
      </div>,
      document.body,
    );
  }
  return createPortal(
    <div
      style={{ top: Math.max(8, rect.top - 6), ...side }}
      onPointerEnter={onEnter}
      onPointerLeave={onLeave}
      className="fixed z-popover w-56 animate-slide-in rounded-xl bg-nav-bg p-2 shadow-popover ring-1 ring-white/10"
    >
      <p className="px-2.5 pb-1.5 pt-1 text-[10.5px] font-semibold uppercase tracking-[0.09em] text-nav-muted">{t(`shell.groups.${group.id}`)}</p>
      <ul className="space-y-px">
        {group.items.map((item) => (
          <li key={item.id}>
            <SidebarItem item={item} level="nested" label={t(`shell.nav.${item.id}`)} active={activeId === item.id} onNavigate={onNavigate} />
          </li>
        ))}
      </ul>
    </div>,
    document.body,
  );
}
