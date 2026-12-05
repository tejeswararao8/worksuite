import { useMemo, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { attendanceApi } from '../../api/services';
import AttendanceCalendar from '../../components/workspace/attendance/AttendanceCalendar';
import AttendanceDayDetails from '../../components/workspace/attendance/AttendanceDayDetails';
import AttendanceHistory from '../../components/workspace/attendance/AttendanceHistory';
import AttendanceStatCard from '../../components/workspace/attendance/AttendanceStatCard';
import ClockCard from '../../components/workspace/attendance/ClockCard';
import CorrectionForm from '../../components/workspace/attendance/CorrectionForm';
import MyCorrections from '../../components/workspace/attendance/MyCorrections';
import { SUMMARY_KEYS } from '../../components/workspace/attendance/attendanceConfig';
import WorkspaceCard from '../../components/workspace/WorkspaceCard';
import WorkspaceError from '../../components/workspace/WorkspaceError';
import WorkspaceHeader from '../../components/workspace/WorkspaceHeader';
import WorkspaceModal from '../../components/workspace/WorkspaceModal';
import { useAttendanceMonth, useAttendanceToday, useHolidays } from '../../hooks/useWorkspace';
import { errorInfo } from '../../utils/apiError';
import { toastError, toastSuccess } from '../../utils/errorHandler';
import { todayISO } from '../../utils/format';

export default function AttendancePage() {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth());
  const [selected, setSelected] = useState(todayISO());
  const [correction, setCorrection] = useState(false);

  const monthQ = useAttendanceMonth(year, month);
  const todayQ = useAttendanceToday();
  const holidaysQ = useHolidays(year);

  const refresh = () => { qc.invalidateQueries({ queryKey: ['attendance-today'] }); qc.invalidateQueries({ queryKey: ['attendance-month'] }); };
  const clockIn = useMutation({ mutationFn: attendanceApi.clockIn, onSuccess: () => { refresh(); toastSuccess(t('workspace.attendance.clockedIn')); }, onError: toastError });
  const clockOut = useMutation({ mutationFn: attendanceApi.clockOut, onSuccess: () => { refresh(); toastSuccess(t('workspace.attendance.clockedOut')); }, onError: toastError });

  const records = useMemo(() => monthQ.data || [], [monthQ.data]);
  const recordMap = useMemo(() => Object.fromEntries(records.map((r) => [r.date, r])), [records]);
  const holidayMap = useMemo(() => Object.fromEntries((holidaysQ.data || []).map((h) => [h.date, h.name])), [holidaysQ.data]);
  const counts = useMemo(() => records.reduce((a, r) => { a[r.status] = (a[r.status] || 0) + 1; return a; }, {}), [records]);
  // Holidays that have no attendance row still count toward the month's holiday tile.
  const monthPrefix = `${year}-${String(month + 1).padStart(2, '0')}`;
  const extraHolidays = Object.keys(holidayMap).filter((d) => d.startsWith(monthPrefix) && !recordMap[d]).length;

  const go = (delta) => {
    const d = new Date(year, month + delta, 1);
    setYear(d.getFullYear()); setMonth(d.getMonth()); setSelected(null);
  };
  const goToday = () => { setYear(now.getFullYear()); setMonth(now.getMonth()); setSelected(todayISO()); };
  const selRecord = selected ? recordMap[selected] : null;

  return (
    <div>
      <WorkspaceHeader title={t('workspace.attendance.title')} description={t('workspace.attendance.subtitle')} />
      <div className="space-y-5">
        <ClockCard record={todayQ.data} loading={todayQ.isLoading} busy={clockIn.isPending || clockOut.isPending} onClockIn={() => clockIn.mutate()} onClockOut={() => clockOut.mutate()} />

        {monthQ.isError ? (
          <WorkspaceCard bodyClassName="p-0">
            <WorkspaceError title={t('workspace.attendance.loadError')} description={errorInfo(monthQ.error).message} onRetry={monthQ.refetch} retryLabel={t('workspace.common.retry')} />
          </WorkspaceCard>
        ) : (
          <>
            <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 xl:grid-cols-6">
              {SUMMARY_KEYS.map((k) => (
                <AttendanceStatCard key={k} status={k} label={t(`workspace.attendance.status.${k}`)} loading={monthQ.isLoading}
                  value={(counts[k] || 0) + (k === 'HOLIDAY' ? extraHolidays : 0)} />
              ))}
            </div>
            <div className="grid gap-5 lg:grid-cols-3">
              <div className="lg:col-span-2">
                <AttendanceCalendar
                  year={year} month={month} recordMap={recordMap} holidayMap={holidayMap} selected={selected} onSelect={setSelected}
                  onPrev={() => go(-1)} onNext={() => go(1)} onToday={goToday} loading={monthQ.isLoading}
                />
              </div>
              <AttendanceDayDetails date={selected} record={selRecord} holiday={selected ? holidayMap[selected] : null} onRequestCorrection={() => setCorrection(true)} />
            </div>
            <AttendanceHistory records={records} onView={(d) => { setSelected(d); window.scrollTo?.({ top: 0 }); }} />
            <MyCorrections />
          </>
        )}
      </div>

      <WorkspaceModal open={correction && !!selected} onClose={() => setCorrection(false)} title={t('workspace.attendance.correction.title')} description={t('workspace.attendance.correction.desc')} closeLabel={t('workspace.common.close')}>
        {selected && <CorrectionForm date={selected} record={selRecord} onClose={() => setCorrection(false)} />}
      </WorkspaceModal>
    </div>
  );
}