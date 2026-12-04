import { Link } from 'react-router-dom';
import { ChevronRight, House } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';

/** Home › Group trail above the page title. Single-page groups show only Home to avoid repeating the title. */
export default function Breadcrumbs({ groupId, groupSingle }) {
  const { t } = useTranslation();
  return (
    <nav aria-label="Breadcrumb" className="hidden text-xs text-slate-500 sm:block">
      <ol className="flex items-center gap-1.5">
        <li>
          <Link to={ROUTES.DASHBOARD} aria-label={t('shell.topbar.home')} className="flex items-center gap-1 rounded outline-none transition-colors hover:text-indigo-600 focus-visible:ring-2 focus-visible:ring-indigo-500">
            <House size={12} aria-hidden="true" />{t('shell.topbar.home')}
          </Link>
        </li>
        {groupId && !groupSingle && (
          <li className="flex items-center gap-1.5">
            <ChevronRight size={11} className="text-slate-300 rtl:rotate-180" aria-hidden="true" />
            <span>{t(`shell.groups.${groupId}`)}</span>
          </li>
        )}
      </ol>
    </nav>
  );
}