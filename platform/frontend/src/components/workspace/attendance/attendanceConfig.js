// Status -> visual treatment. The keys are the backend AttendanceStatus values.
export const STATUS = {
  PRESENT:  { tone: 'success', dot: 'bg-emerald-500', cell: 'bg-emerald-50 text-emerald-800' },
  ABSENT:   { tone: 'danger',  dot: 'bg-rose-500',    cell: 'bg-rose-50 text-rose-800' },
  WFH:      { tone: 'info',    dot: 'bg-sky-500',     cell: 'bg-sky-50 text-sky-800' },
  HALF_DAY: { tone: 'warning', dot: 'bg-amber-500',   cell: 'bg-amber-50 text-amber-800' },
  LEAVE:    { tone: 'violet',  dot: 'bg-violet-500',  cell: 'bg-violet-50 text-violet-800' },
  HOLIDAY:  { tone: 'neutral', dot: 'bg-slate-400',   cell: 'bg-slate-100 text-slate-600' },
  WEEKEND:  { tone: 'neutral', dot: 'bg-slate-300',   cell: 'bg-transparent text-slate-400' },
};
export const SUMMARY_KEYS = ['PRESENT', 'ABSENT', 'WFH', 'HALF_DAY', 'LEAVE', 'HOLIDAY'];