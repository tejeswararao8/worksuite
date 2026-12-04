import { useState } from 'react';
import { Check, ChevronDown } from 'lucide-react';
import { useTranslation } from 'react-i18next';

/** Mobile/tablet module selector shown at the top of the drawer (replaces the horizontal tabs). */
export default function ModuleSwitcher({ modules, selectedId, ownerId, onSelect }) {
  const { t } = useTranslation();
  const [open, setOpen] = useState(false);
  const selected = modules.find((m) => m.id === selectedId);
  return (
    <div className="border-b border-nav-line px-3 py-3 lg:hidden">
      <button
        type="button" aria-expanded={open} aria-controls="module-switcher-list" onClick={() => setOpen((o) => !o)}
        className="flex w-full items-center gap-3 rounded-xl bg-nav-surface px-3 py-2.5 text-start outline-none transition-colors hover:bg-nav-hover focus-visible:ring-2 focus-visible:ring-nav-accent/70"
      >
        <span className="grid h-8 w-8 shrink-0 place-items-center rounded-lg bg-gradient-to-br from-brand-blue to-brand-violet text-white">{selected && <selected.icon size={16} aria-hidden="true" />}</span>
        <span className="min-w-0 flex-1">
          <span className="block text-[10.5px] font-semibold uppercase tracking-[0.09em] text-nav-muted">{t('shell.sidebar.switchModule')}</span>
          <span className="block truncate text-sm font-semibold text-nav-strong">{selected && t(`shell.modules.${selected.id}`)}</span>
        </span>
        <ChevronDown size={16} className={`shrink-0 text-nav-muted transition-transform duration-nav ease-nav ${open ? 'rotate-180' : ''}`} aria-hidden="true" />
      </button>
      <div inert={!open} id="module-switcher-list" className={`grid transition-[grid-template-rows] duration-nav ease-nav motion-reduce:transition-none ${open ? 'grid-rows-[1fr]' : 'grid-rows-[0fr]'}`}>
        <ul className="overflow-hidden">
          <li className="pt-2" aria-hidden="true" />
          {modules.map((m) => (
            <li key={m.id}>
              <button
                type="button" onClick={() => { onSelect(m.id); setOpen(false); }} aria-current={m.id === selectedId ? 'true' : undefined}
                className={`flex h-10 w-full items-center gap-3 rounded-lg px-3 text-start text-[13.5px] font-medium outline-none transition-colors focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${m.id === selectedId ? 'bg-nav-active/55 text-nav-strong' : 'text-nav-text hover:bg-nav-hover/70 hover:text-nav-strong'}`}
              >
                <m.icon size={17} strokeWidth={1.75} className={m.id === selectedId ? 'text-nav-accent' : 'text-nav-muted'} aria-hidden="true" />
                <span className="min-w-0 flex-1 truncate">{t(`shell.modules.${m.id}`)}</span>
                {m.id === ownerId && m.id !== selectedId && <span className="h-1.5 w-1.5 rounded-full bg-brand-cyan" aria-hidden="true" />}
                {m.id === selectedId && <Check size={15} className="text-nav-accent" aria-hidden="true" />}
              </button>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}