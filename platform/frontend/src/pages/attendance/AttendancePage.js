import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  ChevronLeft, ChevronRight, Clock, CheckCircle2,
  XCircle, Home, AlertCircle, LogIn, LogOut,
} from 'lucide-react';
import { attendanceApi } from '../../api/services';
import { Spinner, Badge } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_CONFIG = {
  PRESENT:  { dot: 'bg-green-500',  text: 'text-green-700',  bg: 'bg-green-50',   label: 'Present'  },
  ABSENT:   { dot: 'bg-red-500',    text: 'text-red-700',    bg: 'bg-red-50',     label: 'Absent'   },
  WFH:      { dot: 'bg-blue-500',   text: 'text-blue-700',   bg: 'bg-blue-50',    label: 'WFH'      },
  HALF_DAY: { dot: 'bg-yellow-500', text: 'text-yellow-700', bg: 'bg-yellow-50',  label: 'Half Day' },
  HOLIDAY:  { dot: 'bg-slate-400',  text: 'text-slate-500',  bg: 'bg-slate-100',  label: 'Holiday'  },
  LEAVE:    { dot: 'bg-purple-500', text: 'text-purple-700', bg: 'bg-purple-50',  label: 'On Leave' },
};

const DAYS   = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
const MONTHS = ['January','February','March','April','May','June','July','August','September','October','November','December'];

function formatTime(t) { return t ? t.substring(0, 5) : '—'; }

export default function AttendancePage() {
  const qc    = useQueryClient();
  const today = new Date();
  const [year, setYear]     = useState(today.getFullYear());
  const [month, setMonth]   = useState(today.getMonth());
  const [selected, setSelected] = useState(null);

  const { data: monthData, isLoading } = useQuery({
    queryKey: ['attendance-month', year, month],
    queryFn:  () => attendanceApi.getMonthly({ year, month: month + 1 }),
  });

  const { data: todayData } = useQuery({
    queryKey:      ['attendance-today'],
    queryFn:       () => attendanceApi.getToday(),
    refetchInterval: 60000,
  });

  const clockInMutation = useMutation({
    mutationFn: attendanceApi.clockIn,
    onSuccess:  () => { qc.invalidateQueries({ queryKey: ['attendance-today'] }); qc.invalidateQueries({ queryKey: ['attendance-month'] }); toastSuccess('Clocked in successfully'); },
    onError:    toastError,
  });

  const clockOutMutation = useMutation({
    mutationFn: attendanceApi.clockOut,
    onSuccess:  () => { qc.invalidateQueries({ queryKey: ['attendance-today'] }); qc.invalidateQueries({ queryKey: ['attendance-month'] }); toastSuccess('Clocked out successfully'); },
    onError:    toastError,
  });

  const records    = monthData?.data?.data || [];
  const todayRec   = todayData?.data?.data;
  const recordMap  = {};
  records.forEach((r) => { recordMap[r.date] = r; });

  const daysInMonth    = new Date(year, month + 1, 0).getDate();
  const firstDayOfMonth = new Date(year, month, 1).getDay();

  const prevMonth = () => { if (month === 0) { setYear(y => y - 1); setMonth(11); } else setMonth(m => m - 1); setSelected(null); };
  const nextMonth = () => { if (month === 11) { setYear(y => y + 1); setMonth(0); } else setMonth(m => m + 1); setSelected(null); };

  const summary = records.reduce((acc, r) => { acc[r.status] = (acc[r.status] || 0) + 1; return acc; }, {});

  const selectedDateStr  = selected ? `${year}-${String(month + 1).padStart(2, '0')}-${String(selected).padStart(2, '0')}` : null;
  const selectedRecord   = selectedDateStr ? recordMap[selectedDateStr] : null;
  const isClockedIn      = todayRec?.clockIn && !todayRec?.clockOut;
  const isClockedOut     = todayRec?.clockIn && todayRec?.clockOut;

  return (
    <div className="space-y-5">

      {/* Clock In/Out Card */}
      <div className="bg-white rounded-xl border border-slate-200 p-5">
        <div className="flex items-center justify-between flex-wrap gap-4">
          <div>
            <p className="text-xs text-slate-400 font-medium uppercase tracking-wide">Today</p>
            <p className="text-lg font-bold text-slate-800">
              {today.toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}
            </p>
            {todayRec && (
              <div className="flex items-center gap-4 mt-1 text-sm text-slate-500">
                {todayRec.clockIn  && <span className="flex items-center gap-1"><LogIn  size={13} className="text-green-500" /> In: {formatTime(todayRec.clockIn)}</span>}
                {todayRec.clockOut && <span className="flex items-center gap-1"><LogOut size={13} className="text-red-500"   /> Out: {formatTime(todayRec.clockOut)}</span>}
                {todayRec.workingHours && <span className="flex items-center gap-1"><Clock size={13} /> {todayRec.workingHours}h worked</span>}
              </div>
            )}
          </div>
          <div className="flex items-center gap-3">
            {!isClockedIn && !isClockedOut && (
              <button onClick={() => clockInMutation.mutate()} disabled={clockInMutation.isPending}
                className="flex items-center gap-2 px-5 py-2.5 bg-green-600 text-white text-sm font-semibold rounded-xl hover:bg-green-700 transition-colors disabled:opacity-50">
                <LogIn size={16} /> Clock In
              </button>
            )}
            {isClockedIn && (
              <button onClick={() => clockOutMutation.mutate()} disabled={clockOutMutation.isPending}
                className="flex items-center gap-2 px-5 py-2.5 bg-red-600 text-white text-sm font-semibold rounded-xl hover:bg-red-700 transition-colors disabled:opacity-50">
                <LogOut size={16} /> Clock Out
              </button>
            )}
            {isClockedOut && (
              <span className="flex items-center gap-2 px-5 py-2.5 bg-slate-100 text-slate-500 text-sm font-semibold rounded-xl">
                <CheckCircle2 size={16} className="text-green-500" /> Day Complete
              </span>
            )}
          </div>
        </div>
      </div>

      {/* Summary Stats */}
      <div className="grid grid-cols-3 sm:grid-cols-6 gap-3">
        {[
          { key: 'PRESENT',  label: 'Present',  badgeColor: 'green'  },
          { key: 'ABSENT',   label: 'Absent',   badgeColor: 'red'    },
          { key: 'WFH',      label: 'WFH',      badgeColor: 'blue'   },
          { key: 'HALF_DAY', label: 'Half Day', badgeColor: 'yellow' },
          { key: 'LEAVE',    label: 'On Leave', badgeColor: 'indigo' },
          { key: 'HOLIDAY',  label: 'Holidays', badgeColor: 'gray'   },
        ].map(({ key, label }) => (
          <div key={key} className="bg-white rounded-xl border border-slate-200 p-4 text-center">
            <p className="text-2xl font-bold text-slate-800">{summary[key] || 0}</p>
            <p className="text-xs text-slate-500 mt-0.5">{label}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">

        {/* Calendar */}
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-5">
          <div className="flex items-center justify-between mb-4">
            <button onClick={prevMonth} className="p-1.5 rounded-lg hover:bg-slate-100 transition-colors">
              <ChevronLeft size={18} className="text-slate-500" />
            </button>
            <h3 className="text-base font-semibold text-slate-800">{MONTHS[month]} {year}</h3>
            <button onClick={nextMonth} className="p-1.5 rounded-lg hover:bg-slate-100 transition-colors">
              <ChevronRight size={18} className="text-slate-500" />
            </button>
          </div>

          <div className="grid grid-cols-7 mb-1">
            {DAYS.map((d) => (
              <div key={d} className="text-center text-xs font-semibold text-slate-400 py-1">{d}</div>
            ))}
          </div>

          {isLoading ? (
            <div className="flex justify-center py-10"><Spinner /></div>
          ) : (
            <div className="grid grid-cols-7 gap-1">
              {Array.from({ length: firstDayOfMonth }).map((_, i) => <div key={`e-${i}`} />)}
              {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((day) => {
                const dateStr   = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
                const record    = recordMap[dateStr];
                const cfg       = record ? STATUS_CONFIG[record.status] : null;
                const isToday   = day === today.getDate() && month === today.getMonth() && year === today.getFullYear();
                const isWeekend = [0, 6].includes(new Date(year, month, day).getDay());
                const isSel     = selected === day;

                return (
                  <button key={day} onClick={() => setSelected(isSel ? null : day)}
                    className={`relative aspect-square flex flex-col items-center justify-center rounded-lg text-xs font-medium transition-all
                      ${isSel ? 'ring-2 ring-indigo-500 ring-offset-1' : ''}
                      ${cfg ? `${cfg.bg} ${cfg.text}` : isWeekend ? 'text-slate-300' : 'hover:bg-slate-50 text-slate-600'}`}>
                    <span className={isToday ? 'w-6 h-6 bg-indigo-600 text-white rounded-full flex items-center justify-center text-xs font-bold' : ''}>
                      {day}
                    </span>
                    {cfg && <span className={`w-1.5 h-1.5 rounded-full mt-0.5 ${cfg.dot}`} />}
                  </button>
                );
              })}
            </div>
          )}

          {/* Legend */}
          <div className="flex flex-wrap gap-3 mt-4 pt-4 border-t border-slate-100">
            {Object.entries(STATUS_CONFIG).map(([key, cfg]) => (
              <div key={key} className="flex items-center gap-1.5 text-xs text-slate-500">
                <span className={`w-2 h-2 rounded-full ${cfg.dot}`} />{cfg.label}
              </div>
            ))}
          </div>
        </div>

        {/* Day Detail */}
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <h3 className="text-sm font-semibold text-slate-700 mb-4">
            {selected ? `${MONTHS[month]} ${selected}, ${year}` : 'Day Details'}
          </h3>

          {!selected && (
            <p className="text-sm text-slate-400 text-center py-10">Click a date to view details</p>
          )}

          {selected && !selectedRecord && (
            <div className="text-center py-10">
              <XCircle size={32} className="mx-auto text-slate-200 mb-2" />
              <p className="text-sm text-slate-400">No record found</p>
              <p className="text-xs text-slate-300 mt-1">
                {[0, 6].includes(new Date(year, month, selected).getDay()) ? 'Weekend' : 'Not marked yet'}
              </p>
            </div>
          )}

          {selected && selectedRecord && (
            <div className="space-y-3">
              <Badge
                label={STATUS_CONFIG[selectedRecord.status]?.label || selectedRecord.status}
                color={
                  selectedRecord.status === 'PRESENT' ? 'green' :
                  selectedRecord.status === 'ABSENT'  ? 'red'   :
                  selectedRecord.status === 'WFH'     ? 'blue'  :
                  selectedRecord.status === 'LEAVE'   ? 'indigo': 'gray'
                }
              />
              {[
                { label: 'Clock In',      value: formatTime(selectedRecord.clockIn),    icon: <LogIn  size={13} className="text-green-500" /> },
                { label: 'Clock Out',     value: formatTime(selectedRecord.clockOut),   icon: <LogOut size={13} className="text-red-500"   /> },
                { label: 'Working Hours', value: selectedRecord.workingHours ? `${selectedRecord.workingHours}h` : '—', icon: <Clock size={13} className="text-slate-400" /> },
              ].map(({ label, value, icon }) => (
                <div key={label} className="flex items-center justify-between py-2 border-b border-slate-100">
                  <span className="text-xs text-slate-400">{label}</span>
                  <span className="text-sm font-medium text-slate-700 flex items-center gap-1">{icon}{value}</span>
                </div>
              ))}
              {selectedRecord.isLate && (
                <div className="flex items-center gap-2 p-2 bg-yellow-50 rounded-lg">
                  <AlertCircle size={14} className="text-yellow-500" />
                  <span className="text-xs text-yellow-700">Marked Late</span>
                </div>
              )}
              {selectedRecord.remarks && (
                <p className="text-xs text-slate-500 p-2 bg-slate-50 rounded-lg">{selectedRecord.remarks}</p>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
