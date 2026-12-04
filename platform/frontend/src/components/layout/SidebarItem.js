import { Link } from 'react-router-dom';

const SIZES = {
  primary: 'h-9 gap-3 px-3 text-[13.5px]',
  nested: 'h-8 gap-2.5 px-2.5 text-[13px]',
  rail: 'mx-auto h-10 w-10 justify-center',
};

/**
 * A single navigation link.
 * level: primary (top-level row) | nested (inside a group) | rail (icon-only, collapsed sidebar).
 * Active primary/rail items show an accent bar flush with the sidebar edge; nested items use a soft surface and a dot.
 */
export default function SidebarItem({ item, label, active, level = 'primary', onNavigate, ...rest }) {
  const Icon = item.icon;
  const nested = level === 'nested';
  const rail = level === 'rail';
  const tone = active ? 'bg-nav-active text-nav-strong' : 'text-nav-text hover:bg-nav-hover hover:text-nav-strong';
  return (
    <Link
      to={item.to}
      state={{ navId: item.id }}
      aria-current={active ? 'page' : undefined}
      aria-label={rail ? label : undefined}
      onClick={onNavigate}
      className={`group/item relative flex items-center rounded-lg font-medium outline-none transition-colors duration-150 focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${SIZES[level]} ${tone}`}
      {...rest}
    >
      {active && !nested && (
        <span className={`absolute inset-y-1.5 w-[3px] rounded-e-full bg-nav-accent ${rail ? '-start-4' : '-start-3'}`} aria-hidden="true" />
      )}
      <Icon
        size={nested ? 15 : 17}
        strokeWidth={1.75}
        className={`shrink-0 transition-colors ${active ? 'text-nav-accent' : 'text-nav-muted group-hover/item:text-nav-text'}`}
        aria-hidden="true"
      />
      {!rail && <span className="min-w-0 flex-1 truncate">{label}</span>}
      {active && nested && <span className="h-1.5 w-1.5 shrink-0 rounded-full bg-nav-accent" aria-hidden="true" />}
    </Link>
  );
}