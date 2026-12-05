import { AlertCircle, RefreshCw } from 'lucide-react';

/** Error state: says what failed, never hides it, and offers a retry. */
export default function WorkspaceError({ title, description, onRetry, retryLabel, compact = false }) {
  return (
    <div role="alert" className={`flex flex-col items-center justify-center text-center ${compact ? 'px-4 py-8' : 'px-6 py-12'}`}>
      <span className="mb-3 grid h-12 w-12 place-items-center rounded-2xl bg-rose-50 text-rose-500" aria-hidden="true"><AlertCircle size={22} strokeWidth={1.75} /></span>
      <p className="text-sm font-semibold text-ink">{title}</p>
      {description && <p className="mt-1 max-w-md text-sm text-slate-500">{description}</p>}
      {onRetry && (
        <button type="button" onClick={onRetry} className="mt-4 inline-flex h-9 items-center gap-2 rounded-lg border border-line bg-white px-3.5 text-sm font-medium text-slate-700 outline-none transition-colors hover:bg-slate-50 focus-visible:ring-2 focus-visible:ring-brand-primary">
          <RefreshCw size={14} aria-hidden="true" /> {retryLabel}
        </button>
      )}
    </div>
  );
}