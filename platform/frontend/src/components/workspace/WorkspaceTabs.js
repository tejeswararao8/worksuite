import { useRef } from 'react';

/**
 * Accessible tab list (WAI-ARIA tabs, automatic activation) with an underline indicator.
 * The parent renders the matching role="tabpanel" with id `${idPrefix}-panel`.
 */
export default function WorkspaceTabs({ idPrefix, tabs, active, onChange, label }) {
  const refs = useRef({});
  const onKeyDown = (e) => {
    const rtl = document.documentElement.dir === 'rtl';
    const idx = tabs.findIndex((t) => t.id === active);
    let next = idx;
    if (e.key === 'Home') next = 0;
    else if (e.key === 'End') next = tabs.length - 1;
    else if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
      const dir = (e.key === 'ArrowRight' ? 1 : -1) * (rtl ? -1 : 1);
      next = (idx + dir + tabs.length) % tabs.length;
    } else return;
    e.preventDefault();
    onChange(tabs[next].id);
    refs.current[tabs[next].id]?.focus();
  };
  return (
    <div role="tablist" aria-label={label} onKeyDown={onKeyDown} className="app-scroll flex gap-1 overflow-x-auto border-b border-line">
      {tabs.map(({ id, label: text, icon: Icon, badge }) => {
        const on = active === id;
        return (
          <button
            key={id} ref={(el) => { refs.current[id] = el; }} type="button" role="tab" id={`${idPrefix}-tab-${id}`}
            aria-selected={on} aria-controls={`${idPrefix}-panel`} tabIndex={on ? 0 : -1} onClick={() => onChange(id)}
            className={`relative flex shrink-0 items-center gap-2 whitespace-nowrap px-4 py-3 text-sm font-medium outline-none transition-colors focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-brand-primary/60 ${on ? 'text-indigo-700' : 'text-slate-500 hover:text-ink'}`}
          >
            {Icon && <Icon size={16} strokeWidth={1.85} aria-hidden="true" />}
            {text}
            {badge != null && <span className={`rounded-full px-1.5 py-px text-[11px] font-semibold ${on ? 'bg-indigo-100 text-indigo-700' : 'bg-slate-100 text-slate-500'}`}>{badge}</span>}
            {on && <span className="absolute inset-x-3 bottom-0 h-[2px] rounded-full bg-gradient-to-r from-brand-blue to-brand-violet" aria-hidden="true" />}
          </button>
        );
      })}
    </div>
  );
}