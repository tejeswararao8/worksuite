import { AlertTriangle, CalendarSearch, Clock, LogIn, LogOut, PencilLine } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { fmtDate, fmtHours, fmtTime, titleCase, todayISO } from '../../../utils/format';
import { WsButton } from '../FormFields';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import { STATUS } from './attendanceConfig';

function Row({ icon: Icon, label, children }) {
  return (
    <div className="flex items-center justify-between gap-3 border-b border-line py-3 last:border-0">
      <span className="flex items-center gap-2 text-sm text-slate-500"><Icon size={15} className="text-slate-400" aria-hidden="true" />{label}</span>
      <span className="text-sm font-medium tabular-nums text-ink">{children}</span>
    </div>
  );
}

/** Details of the selected day, with a correction request when the day is not in the future. */
export default function AttendanceDayDetails({ date, record, holiday, onRequestCorrection }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const title = date ? fmtDate(date, currentLang, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }) : t('workspace.attendance.dayDetails');
  return (
    <WorkspaceCard title={title} subtitle={date ? t('workspace.attendance.dayDetails') : undefined} bodyClassName="p-5" className="h-full">
      {!date ? (
        <WorkspaceEmptyState compact icon={CalendarSearch} title={t('workspace.attendance.pickDay')} description={t('workspace.attendance.pickDayDesc')} />
      ) : (
        <div>
          <div className="mb-2 flex flex-wrap items-center gap-2">
            {record?.status
              ? <StatusPill tone={STATUS[record.status]?.tone || 'neutral'}>{t(`workspace.attendance.status.${record.status}`, titleCase(record.status))}</StatusPill>
              : <StatusPill tone="neutral">{holiday ? t('workspace.attendance.status.HOLIDAY') : t('workspace.attendance.noRecord')}</StatusPill>}
            {holiday && <span className="text-sm text-slate-600">{holiday}</span>}
          </div>
          {record && (
            <>
              <Row icon={LogIn} label={t('workspace.attendance.clockIn')}>{fmtTime(record.clockIn)}</Row>
              <Row icon={LogOut} label={t('workspace.attendance.clockOut')}>{fmtTime(record.clockOut)}</Row>
              <Row icon={Clock} label={t('workspace.attendance.worked')}>{fmtHours(record.workingHours)}</Row>
              {record.source && <Row icon={CalendarSearch} label={t('workspace.attendance.source')}>{titleCase(record.source)}</Row>}
              {record.isLate && (
                <p className="mt-3 flex items-center gap-2 rounded-xl bg-amber-50 px-3 py-2 text-sm text-amber-800">
                  <AlertTriangle size={15} aria-hidden="true" />{t('workspace.attendance.late')}{record.lateMinutes ? ` (${record.lateMinutes} ${t('workspace.attendance.min')})` : ''}
                </p>
              )}
              {record.remarks && <p className="mt-3 rounded-xl bg-slate-50 px-3 py-2 text-sm text-slate-600"><span className="font-medium text-slate-700">{t('workspace.attendance.remarks')}: </span>{record.remarks}</p>}
            </>
          )}
          {!record && !holiday && <p className="mt-2 text-sm text-slate-500">{t('workspace.attendance.noRecordDesc')}</p>}
          {date <= todayISO() && (
            <WsButton variant="secondary" size="sm" className="mt-4" onClick={onRequestCorrection}><PencilLine size={14} aria-hidden="true" />{t('workspace.attendance.correction.request')}</WsButton>
          )}
        </div>
      )}
    </WorkspaceCard>
  );
}