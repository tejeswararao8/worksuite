import { Link } from 'react-router-dom';

/**
 * A link in the contextual sidebar. `rail` renders the icon-only collapsed form.
 * The clicked entry is stored in router state (navId) so entries that share a route stay distinguishable.
 */
export default function SidebarNavigationItem({ item, label, active, rail = false, onNavigate, ...rest }) {
  const Icon = item.icon;
  return (
    <Link
      to={item.to}
      state={{ navId: item.id }}
      aria-current={active ? 'page' : undefined}
      aria-label={rail ? label : undefined}
      onClick={onNavigate}
      className={`group/item relative flex items-center rounded-lg text-[13.5px] font-medium outline-none transition-colors duration-150 focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${
        rail ? 'mx-auto h-11 w-11 justify-center' : 'h-10 gap-3 px-3'
      } ${active ? 'bg-nav-active/55 text-nav-strong shadow-[inset_0_0_0_1px_rgba(255,255,255,0.07)]' : 'text-nav-text hover:bg-nav-hover/70 hover:text-nav-strong'}`}
      {...rest}
    >
      {active && (
        <span className={`absolute inset-y-2 w-[3px] rounded-e-full bg-gradient-to-b from-brand-cyan to-brand-violet ${rail ? '-start-4' : '-start-3'}`} aria-hidden="true" />
      )}
      <Icon size={18} strokeWidth={1.75} className={`shrink-0 transition-colors ${active ? 'text-nav-accent' : 'text-nav-muted group-hover/item:text-nav-text'}`} aria-hidden="true" />
      {!rail && <span className="min-w-0 flex-1 truncate">{label}</span>}
    </Link>
  );
}