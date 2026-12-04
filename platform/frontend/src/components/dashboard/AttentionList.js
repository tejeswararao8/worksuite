import { Link } from 'react-router-dom';
import { CheckCircle2, ChevronRight } from 'lucide-react';
import { useTranslation } from 'react-i18next';

/** Pending work counted by the backend, each row linking to the module that handles it. */
export default function AttentionList({ items }) {
  const { t } = useTranslation();
  const anything = items.some((i) => i.count > 0);
  if (!anything) {
    return (
      <div className="flex h-full flex-col items-center justify-center gap-2 text-center">
        <span className="grid h-10 w-10 place-items-center rounded-full bg-emerald-50 text-emerald-500"><CheckCircle2 size={20} aria-hidden="true" /></span>
        <p className="text-sm text-slate-500">{t('shell.dashboard.allClear')}</p>
      </div>
    );
  }
  return (
    <ul className="flex h-full flex-col justify-center gap-1">
      {items.map(({ id, to, label, count, icon: Icon }) => (
        <li key={id}>
          <Link to={to} className="group flex items-center gap-3 rounded-xl px-2.5 py-2.5 outline-none transition-colors hover:bg-slate-50 focus-visible:ring-2 focus-visible:ring-indigo-500">
            <span className="grid h-9 w-9 shrink-0 place-items-center rounded-lg bg-slate-100 text-slate-500 transition-colors group-hover:bg-indigo-50 group-hover:text-indigo-600"><Icon size={17} aria-hidden="true" /></span>
            <span className="min-w-0 flex-1 truncate text-sm text-slate-700">{label}</span>
            <span className={`min-w-[28px] rounded-full px-2 py-0.5 text-center text-xs font-semibold tabular-nums ${count > 0 ? 'bg-amber-100 text-amber-700' : 'bg-slate-100 text-slate-400'}`}>{count}</span>
            <ChevronRight size={15} className="text-slate-300 rtl:rotate-180" aria-hidden="true" />
          </Link>
        </li>
      ))}
    </ul>
  );
}