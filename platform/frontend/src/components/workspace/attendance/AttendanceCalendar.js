import { ChevronLeft, ChevronRight } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, isoDate, todayISO } from '../../../utils/format';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceLoading from '../WorkspaceLoading';
import { STATUS, SUMMARY_KEYS } from './attendanceConfig';

const WEEK_START = 0; // Sunday, matching the previous calendar

/** Month grid showing one attendance status per day, with holiday overlay and selection. */
export default function AttendanceCalendar({ year, month, recordMap, holidayMap, selected, onSelect, onPrev, onNext, onToday, loading }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const days = new Date(year, month + 1, 0).getDate();
  const lead = (new Date(year, month, 1).getDay() - WEEK_START + 7) % 7;
  const today = todayISO();
  const weekdays = Array.from({ length: 7 }, (_, i) => fmtDate(new Date(2024, 0, 7 + ((i + WEEK_START) % 7)), currentLang, { weekday: 'short' }));
  const monthLabel = fmtDate(new Date(year, month, 1), currentLang, { month: 'long', year: 'numeric' });
  const nav = 'grid h-9 w-9 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary';

  return (
    <WorkspaceCard
      title={monthLabel} bodyClassName="p-4 sm:p-5"
      action={(
        <div className="flex items-center gap-1">
          <button type="button" onClick={onToday} className="h-9 rounded-lg px-3 text-[13px] font-medium text-indigo-600 outline-none hover:bg-indigo-50 focus-visible:ring-2 focus-visible:ring-brand-primary">{t('workspace.attendance.thisMonth')}</button>
          <button type="button" onClick={onPrev} aria-label={t('workspace.attendance.prevMonth')} className={nav}><ChevronLeft size={18} className="rtl:rotate-180" aria-hidden="true" /></button>
          <button type="button" onClick={onNext} aria-label={t('workspace.attendance.nextMonth')} className={nav}><ChevronRight size={18} className="rtl:rotate-180" aria-hidden="true" /></button>
        </div>
      )}
    >
      <div className="mb-1 grid grid-cols-7 text-center text-[11px] font-semibold uppercase tracking-wide text-slate-400">
        {weekdays.map((d, i) => <div key={i} className="py-1.5">{d}</div>)}
      </div>
      {loading ? <WorkspaceLoading variant="rows" rows={5} label={t('workspace.common.loading')} /> : (
        <div key={`${year}-${month}`} className="grid animate-pop grid-cols-7 gap-1 sm:gap-1.5">
          {Array.from({ length: lead }).map((_, i) => <div key={`e${i}`} />)}
          {Array.from({ length: days }, (_, i) => i + 1).map((d) => {
            const iso = isoDate(year, month, d);
            const rec = recordMap[iso];
            const holiday = holidayMap[iso];
            const status = rec?.status || (holiday ? 'HOLIDAY' : null);
            const cfg = status ? STATUS[status] : null;
            const isToday = iso === today;
            const isSel = iso === selected;
            const label = `${fmtDate(iso, currentLang, { weekday: 'long', day: 'numeric', month: 'long' })}${status ? `, ${t(`workspace.attendance.status.${status}`, status)}` : ''}${holiday ? `, ${holiday}` : ''}`;
            return (
              <button
                key={iso} type="button" onClick={() => onSelect(iso)} aria-pressed={isSel} aria-label={label} aria-current={isToday ? 'date' : undefined}
                className={`relative flex h-11 flex-col sm:h-14 items-center justify-center rounded-xl text-[13px] font-medium outline-none transition-all duration-150 focus-visible:ring-2 focus-visible:ring-brand-primary motion-reduce:transition-none ${
                  cfg ? cfg.cell : 'text-slate-600 hover:bg-slate-50'
                } ${isSel ? 'ring-2 ring-brand-primary ring-offset-1' : 'hover:brightness-95'}`}
              >
                <span className={isToday ? 'grid h-6 w-6 place-items-center rounded-full bg-brand-primary text-xs font-semibold text-white' : ''}>{d}</span>
                {cfg && status !== 'WEEKEND' && <span className={`mt-0.5 h-1 w-1 rounded-full ${cfg.dot}`} aria-hidden="true" />}
              </button>
            );
          })}
        </div>
      )}
      <ul className="mt-4 flex flex-wrap gap-x-4 gap-y-2 border-t border-line pt-4">
        {SUMMARY_KEYS.map((k) => (
          <li key={k} className="flex items-center gap-1.5 text-xs text-slate-500"><span className={`h-2 w-2 rounded-full ${STATUS[k].dot}`} aria-hidden="true" />{t(`workspace.attendance.status.${k}`)}</li>
        ))}
      </ul>
    </WorkspaceCard>
  );
}