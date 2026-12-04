/**
 * One primary-module tab in the main navbar.
 * `selected`: the module whose sidebar is showing. `owner`: the module that contains the current page
 * (shown as a small dot when a different module is being previewed, so the user never loses their place).
 */
export default function MainNavigationItem({ module, label, selected, owner, onSelect, measure = false, ...rest }) {
  const Icon = module.icon;
  return (
    <button
      type="button"
      data-module={module.id}
      aria-current={selected ? 'true' : undefined}
      tabIndex={measure ? -1 : undefined}
      onClick={measure ? undefined : () => onSelect(module.id)}
      className="group/tab relative flex h-full items-center px-0.5 outline-none"
      {...rest}
    >
      <span
        className={`flex h-9 items-center gap-1.5 whitespace-nowrap rounded-lg px-1.5 text-[13px] font-medium transition-colors 2xl:px-2.5 duration-150 group-focus-visible/tab:ring-2 group-focus-visible/tab:ring-brand-primary/60 ${
          selected ? 'bg-indigo-50 text-indigo-700' : 'text-slate-600 group-hover/tab:bg-slate-100 group-hover/tab:text-ink'
        }`}
      >
        <Icon size={16} strokeWidth={1.85} className={`hidden 2xl:block ${selected ? 'text-brand-primary' : 'text-slate-400 group-hover/tab:text-slate-600'}`} aria-hidden="true" />
        {label}
        {owner && !selected && <span className="h-1.5 w-1.5 rounded-full bg-brand-cyan" title="" aria-hidden="true" />}
      </span>
      {selected && (
        <span className="absolute inset-x-3 bottom-0 h-[3px] rounded-t-full bg-gradient-to-r from-brand-blue via-brand-primary to-brand-violet" aria-hidden="true" />
      )}
    </button>
  );
}