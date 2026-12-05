import { useMemo, useState } from 'react';
import { CalendarCheck, ChevronLeft, ChevronRight } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, isoDate, todayISO } from '../../../utils/format';
import StatusPill from '../StatusPill';
import { LEAVE_TONE } from './leaveConfig';

const addDay = (iso) => {
  const d = new Date(`${iso}T00:00:00`);
  d.setDate(d.getDate() + 1);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};

/** Month calendar of my approved / pending leave and company holidays. */
export default function LeaveCalendar({ requests, holidays }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth());
  const [selected, setSelected] = useState(todayISO());

  // date -> my active requests covering that date
  const leaveByDate = useMemo(() => {
    const m = {};
    requests.filter((r) => ['APPROVED', 'PENDING'].includes(r.status)).forEach((r) => {
      for (let d = r.startDate; d <= r.endDate; d = addDay(d)) (m[d] = m[d] || []).push(r);
    });
    return m;
  }, [requests]);
  const holidayByDate = useMemo(() => Object.fromEntries(holidays.map((h) => [h.date, h.name])), [holidays]);

  const days = new Date(year, month + 1, 0).getDate();
  const lead = new Date(year, month, 1).getDay();
  const today = todayISO();
  const weekdays = Array.from({ length: 7 }, (_, i) => fmtDate(new Date(2024, 0, 7 + i), currentLang, { weekday: 'short' }));
  const go = (n) => { const d = new Date(year, month + n, 1); setYear(d.getFullYear()); setMonth(d.getMonth()); };
  const nav = 'grid h-9 w-9 place-items-center rounded-lg text-slate-600 outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary';
  const selLeave = leaveByDate[selected] || [];

  return (
    <div className="grid gap-5 p-4 sm:p-5 lg:grid-cols-5">
      <div className="lg:col-span-3">
        <div className="mb-3 flex items-center justify-between">
          <h3 className="text-sm font-semibold text-ink">{fmtDate(new Date(year, month, 1), currentLang, { month: 'long', year: 'numeric' })}</h3>
          <div className="flex gap-1">
            <button type="button" onClick={() => go(-1)} aria-label={t('workspace.attendance.prevMonth')} className={nav}><ChevronLeft size={18} className="rtl:rotate-180" aria-hidden="true" /></button>
            <button type="button" onClick={() => go(1)} aria-label={t('workspace.attendance.nextMonth')} className={nav}><ChevronRight size={18} className="rtl:rotate-180" aria-hidden="true" /></button>
          </div>
        </div>
        <div className="mb-1 grid grid-cols-7 text-center text-[11px] font-semibold uppercase tracking-wide text-slate-400">
          {weekdays.map((d, i) => <div key={i} className="py-1.5">{d}</div>)}
        </div>
        <div key={`${year}-${month}`} className="grid animate-pop grid-cols-7 gap-1 sm:gap-1.5">
          {Array.from({ length: lead }).map((_, i) => <div key={`e${i}`} />)}
          {Array.from({ length: days }, (_, i) => i + 1).map((d) => {
            const iso = isoDate(year, month, d);
            const lv = leaveByDate[iso];
            const approved = lv && lv.some((r) => r.status === 'APPROVED');
            const holiday = holidayByDate[iso];
            const weekend = [0, 6].includes(new Date(year, month, d).getDay());
            let cls = weekend ? 'text-slate-400' : 'text-slate-700 hover:bg-slate-50';
            if (holiday) cls = 'bg-violet-50 text-violet-800';
            if (lv) cls = approved ? 'bg-emerald-50 text-emerald-800' : 'bg-amber-50 text-amber-800';
            const full = fmtDate(iso, currentLang, { weekday: 'long', day: 'numeric', month: 'long' });
            const extra = `${lv ? `, ${t(`workspace.leave.statuses.${approved ? 'APPROVED' : 'PENDING'}`)}` : ''}${holiday ? `, ${holiday}` : ''}`;
            return (
              <button
                key={iso} type="button" onClick={() => setSelected(iso)} aria-pressed={iso === selected} aria-current={iso === today ? 'date' : undefined} aria-label={full + extra}
                className={`relative flex h-11 flex-col sm:h-14 items-center justify-center rounded-xl text-[13px] font-medium outline-none transition-colors focus-visible:ring-2 focus-visible:ring-brand-primary ${cls} ${iso === selected ? 'ring-2 ring-brand-primary ring-offset-1' : ''}`}
              >
                <span className={iso === today ? 'grid h-6 w-6 place-items-center rounded-full bg-brand-primary text-xs font-semibold text-white' : ''}>{d}</span>
                {(lv || holiday) && <span className={`mt-0.5 h-1 w-1 rounded-full ${lv ? (approved ? 'bg-emerald-500' : 'bg-amber-500') : 'bg-violet-500'}`} aria-hidden="true" />}
              </button>
            );
          })}
        </div>
        <ul className="mt-4 flex flex-wrap gap-x-4 gap-y-2 border-t border-line pt-4 text-xs text-slate-500">
          <li className="flex items-center gap-1.5"><span className="h-2 w-2 rounded-full bg-emerald-500" aria-hidden="true" />{t('workspace.leave.statuses.APPROVED')}</li>
          <li className="flex items-center gap-1.5"><span className="h-2 w-2 rounded-full bg-amber-500" aria-hidden="true" />{t('workspace.leave.statuses.PENDING')}</li>
          <li className="flex items-center gap-1.5"><span className="h-2 w-2 rounded-full bg-violet-500" aria-hidden="true" />{t('workspace.leave.holiday')}</li>
        </ul>
      </div>
      <div className="rounded-2xl bg-slate-50/70 p-4 lg:col-span-2">
        <h3 className="text-sm font-semibold text-ink">{fmtDate(selected, currentLang, { weekday: 'long', day: 'numeric', month: 'long' })}</h3>
        <div className="mt-3 space-y-2">
          {holidayByDate[selected] && <p className="flex items-center gap-2 rounded-xl bg-violet-50 px-3 py-2 text-sm text-violet-800"><CalendarCheck size={15} aria-hidden="true" />{holidayByDate[selected]}</p>}
          {selLeave.map((r) => (
            <div key={r.id} className="rounded-xl border border-line bg-white px-3 py-2.5">
              <div className="flex items-center justify-between gap-2">
                <span className="text-sm font-medium text-ink">{r.leaveTypeName}</span>
                <StatusPill tone={LEAVE_TONE[r.status]}>{t(`workspace.leave.statuses.${r.status}`)}</StatusPill>
              </div>
              <p className="mt-1 text-xs text-slate-500">{fmtDate(r.startDate, currentLang)} {'\u2013'} {fmtDate(r.endDate, currentLang)}</p>
            </div>
          ))}
          {!holidayByDate[selected] && selLeave.length === 0 && <p className="py-6 text-center text-sm text-slate-400">{t('workspace.leave.nothingOnDay')}</p>}
        </div>
      </div>
    </div>
  );
}
