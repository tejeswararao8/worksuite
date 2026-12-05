import { DASH } from '../../../utils/format';

export function InfoItem({ label, children, mono = false }) {
  const empty = children === null || children === undefined || children === '';
  return (
    <div className="min-w-0">
      <dt className="text-xs font-medium text-slate-500">{label}</dt>
      <dd className={`mt-1 break-words text-sm ${empty ? 'text-slate-400' : 'text-ink'} ${mono ? 'font-mono' : ''}`}>{empty ? DASH : children}</dd>
    </div>
  );
}

/** Read-mode label/value grid. */
export default function InfoGrid({ children, cols = 3 }) {
  const c = { 2: 'sm:grid-cols-2', 3: 'sm:grid-cols-2 lg:grid-cols-3' }[cols];
  return <dl className={`grid grid-cols-1 gap-x-8 gap-y-5 ${c}`}>{children}</dl>;
}