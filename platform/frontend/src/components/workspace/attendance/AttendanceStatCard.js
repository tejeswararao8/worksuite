import { STATUS } from './attendanceConfig';

/** One summary tile. A single colour dot carries the status colour; the card itself stays neutral. */
export default function AttendanceStatCard({ status, label, value, loading }) {
  return (
    <div className="rounded-2xl border border-line bg-white p-4 shadow-card transition-shadow hover:shadow-card-hover">
      <div className="flex items-center gap-2">
        <span className={`h-2 w-2 rounded-full ${STATUS[status].dot}`} aria-hidden="true" />
        <p className="truncate text-xs font-medium text-slate-500">{label}</p>
      </div>
      {loading ? <span className="mt-2 block h-8 w-10 animate-pulse rounded bg-slate-100" aria-hidden="true" />
        : <p className="mt-1.5 text-2xl font-semibold tabular-nums tracking-tight text-ink">{value}</p>}
    </div>
  );
}