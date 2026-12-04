/** KPI tile: label, value, optional supporting line. No trend arrows unless real comparison data is supplied. */
const TONES = {
  indigo: 'bg-indigo-50 text-indigo-600',
  emerald: 'bg-emerald-50 text-emerald-600',
  amber: 'bg-amber-50 text-amber-600',
  sky: 'bg-sky-50 text-sky-600',
};

export default function KpiCard({ label, value, hint, icon: Icon, tone = 'indigo', loading, delay = 0 }) {
  return (
    <div className="animate-rise flex items-center gap-4 rounded-2xl border border-slate-200 bg-white p-5 shadow-card transition-shadow hover:shadow-card-hover" style={{ animationDelay: `${delay}ms` }}>
      <span className={`grid h-12 w-12 shrink-0 place-items-center rounded-xl ${TONES[tone] || TONES.indigo}`} aria-hidden="true"><Icon size={22} /></span>
      <div className="min-w-0">
        <p className="truncate text-sm text-slate-500">{label}</p>
        {loading ? (
          <span className="mt-1 block h-7 w-16 animate-pulse rounded bg-slate-100" aria-hidden="true" />
        ) : (
          <p className="text-[28px] font-semibold leading-tight tracking-tight text-slate-900 tabular-nums">{value ?? '–'}</p>
        )}
        {hint && !loading && <p className="mt-0.5 truncate text-xs text-slate-400">{hint}</p>}
      </div>
    </div>
  );
}