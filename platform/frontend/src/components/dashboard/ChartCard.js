import { AlertCircle, BarChart3, RefreshCw } from 'lucide-react';
import { useTranslation } from 'react-i18next';

/**
 * Dashboard widget frame with built-in loading, error and empty states.
 * The body fills the remaining card height, so charts expand with the grid row.
 */
export default function ChartCard({ title, subtitle, action, loading, error, empty, onRetry, className = '', bodyClassName = 'min-h-[220px]', children }) {
  const { t } = useTranslation();
  return (
    <section className={`flex h-full flex-col rounded-2xl border border-slate-200 bg-white p-5 shadow-card ${className}`}>
      <header className="mb-4 flex items-start justify-between gap-3">
        <div className="min-w-0">
          <h2 className="truncate text-sm font-semibold text-slate-900">{title}</h2>
          {subtitle && <p className="mt-0.5 truncate text-xs text-slate-500">{subtitle}</p>}
        </div>
        {action}
      </header>
      <div className={`relative flex-1 ${bodyClassName}`}>
        {loading ? (
          <div className="absolute inset-0 animate-pulse space-y-3" aria-busy="true" aria-label={t('common.loading')}>
            <div className="h-full rounded-xl bg-slate-100" />
          </div>
        ) : error ? (
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 text-center" role="alert">
            <AlertCircle size={22} className="text-rose-400" aria-hidden="true" />
            <p className="text-sm text-slate-500">{t('shell.dashboard.loadError')}</p>
            {onRetry && (
              <button type="button" onClick={onRetry} className="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-indigo-600 outline-none hover:bg-indigo-50 focus-visible:ring-2 focus-visible:ring-indigo-500">
                <RefreshCw size={13} aria-hidden="true" /> {t('shell.dashboard.retry')}
              </button>
            )}
          </div>
        ) : empty ? (
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 text-center">
            <span className="grid h-10 w-10 place-items-center rounded-full bg-slate-100 text-slate-400"><BarChart3 size={18} aria-hidden="true" /></span>
            <p className="text-sm text-slate-400">{t('shell.dashboard.noData')}</p>
          </div>
        ) : (
          <div className="absolute inset-0">{children}</div>
        )}
      </div>
    </section>
  );
}