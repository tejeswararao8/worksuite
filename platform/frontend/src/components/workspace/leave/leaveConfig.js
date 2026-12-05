// Leave request status -> StatusPill tone. Keys are the backend LeaveStatus values.
export const LEAVE_TONE = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'neutral' };

// Restrained accents for balance cards (applied to a small icon tile and the progress bar only).
export const ACCENTS = [
  { icon: 'bg-indigo-50 text-indigo-600', bar: 'bg-indigo-500', soft: 'bg-indigo-200' },
  { icon: 'bg-sky-50 text-sky-600', bar: 'bg-sky-500', soft: 'bg-sky-200' },
  { icon: 'bg-emerald-50 text-emerald-600', bar: 'bg-emerald-500', soft: 'bg-emerald-200' },
  { icon: 'bg-violet-50 text-violet-600', bar: 'bg-violet-500', soft: 'bg-violet-200' },
  { icon: 'bg-amber-50 text-amber-600', bar: 'bg-amber-500', soft: 'bg-amber-200' },
  { icon: 'bg-rose-50 text-rose-600', bar: 'bg-rose-500', soft: 'bg-rose-200' },
];

export const num = (n) => (n === null || n === undefined ? 0 : Number(n));
export const fmtDays = (n) => { const v = num(n); return Number.isInteger(v) ? String(v) : v.toFixed(1); };
