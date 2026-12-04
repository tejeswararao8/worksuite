import { useTranslation } from 'react-i18next';
import SidebarItem from './SidebarItem';

/** Indented child list of a group, with a quiet guide line. */
export default function SidebarSubmenu({ id, items, activeId, onNavigate }) {
  const { t } = useTranslation();
  return (
    <ul id={id} className="ms-[18px] space-y-px border-s border-nav-line ps-2 pt-0.5">
      {items.map((item) => (
        <li key={item.id}>
          <SidebarItem item={item} level="nested" label={t(`shell.nav.${item.id}`)} active={activeId === item.id} onNavigate={onNavigate} />
        </li>
      ))}
    </ul>
  );
}