import { ChevronDown } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import SidebarSubmenu from './SidebarSubmenu';

/** Expandable navigation group (expanded sidebar). Height animates with a grid-rows transition. */
export default function SidebarGroup({ group, open, onToggle, activeId, hasActive, onNavigate }) {
  const { t } = useTranslation();
  const Icon = group.icon;
  const panelId = `nav-group-${group.id}`;
  return (
    <div>
      <button
        type="button"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={onToggle}
        className={`group/item flex h-9 w-full items-center gap-3 rounded-lg px-3 text-[13.5px] font-medium outline-none transition-colors duration-150 focus-visible:ring-2 focus-visible:ring-nav-accent/70 ${
          hasActive ? 'text-nav-strong' : 'text-nav-text hover:bg-nav-hover hover:text-nav-strong'
        }`}
      >
        <Icon size={17} strokeWidth={1.75} className={`shrink-0 transition-colors ${hasActive ? 'text-nav-accent' : 'text-nav-muted group-hover/item:text-nav-text'}`} aria-hidden="true" />
        <span className="min-w-0 flex-1 truncate text-start">{t(`shell.groups.${group.id}`)}</span>
        <ChevronDown size={14} aria-hidden="true" className={`shrink-0 text-nav-muted transition-transform duration-nav ease-nav motion-reduce:transition-none ${open ? 'rotate-180' : ''}`} />
      </button>
      <div
        inert={!open}
        className={`grid transition-[grid-template-rows,opacity] duration-nav ease-nav motion-reduce:transition-none ${open ? 'grid-rows-[1fr] opacity-100' : 'grid-rows-[0fr] opacity-0'}`}
      >
        <div className="overflow-hidden">
          <SidebarSubmenu id={panelId} items={group.items} activeId={activeId} onNavigate={onNavigate} />
        </div>
      </div>
    </div>
  );
}