import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Clock, CheckCircle2, Send } from 'lucide-react';
import { timesheetApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { DRAFT: 'gray', SUBMITTED: 'yellow', APPROVED: 'green', REJECTED: 'red' };

function getWeekRange(date = new Date()) {
  const d = new Date(date);
  const day = d.getDay();
  const diff = d.getDate() - day + (day === 0 ? -6 : 1);
  const mon = new Date(d.setDate(diff));
  const sun = new Date(mon); sun.setDate(mon.getDate() + 6);
  return {
    from: mon.toISOString().substring(0, 10),
    to: sun.toISOString().substring(0, 10),
  };
}

export default function TimesheetPage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('my');
  const [logModal, setLogModal] = useState(false);
  const week = getWeekRange();

  const { data: logsData, isLoading: ll } = useQuery({
    queryKey: ['timesheet-logs', empId, week.from, week.to],
    queryFn: () => timesheetApi.getByWeek(empId, week.from, week.to),
    enabled: !!empId,
  });

  const { data: pendingData, isLoading: pl } = useQuery({
    queryKey: ['timesheet-pending'],
    queryFn: () => timesheetApi.pendingApprovals({ page: 0, size: 50 }),
    enabled: tab === 'approvals',
  });

  const logMutation = useMutation({
    mutationFn: timesheetApi.logTime,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['timesheet-logs'] }); toastSuccess('Time logged'); setLogModal(false); reset(); },
    onError: toastError,
  });

  const submitWeekMutation = useMutation({
    mutationFn: timesheetApi.submitWeek,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['timesheet-logs'] }); toastSuccess('Timesheet submitted for approval'); },
    onError: toastError,
  });

  const reviewMutation = useMutation({
    mutationFn: ({ id, status }) => timesheetApi.reviewTimesheet(id, { status }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['timesheet-pending'] }); toastSuccess('Timesheet reviewed'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const logs = logsData?.data?.data || [];
  const pending = pendingData?.data?.data?.content || pendingData?.data?.data || [];
  const totalHours = logs.reduce((sum, l) => sum + (l.hoursLogged || 0), 0);

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Timesheet</h2>
          <p className="text-sm text-slate-500">Week: {week.from} → {week.to}</p>
        </div>
        <div className="flex gap-2">
          {tab === 'my' && (
            <>
              <Button variant="secondary" onClick={() => submitWeekMutation.mutate({ employeeId: empId, weekStartDate: week.from, weekEndDate: week.to })}>
                <Send size={16} /> Submit Week
              </Button>
              <Button onClick={() => setLogModal(true)}><Plus size={16} /> Log Time</Button>
            </>
          )}
        </div>
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'my', label: 'My Timesheet' }, { key: 'approvals', label: 'Pending Approvals' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {tab === 'my' && (
        <>
          {/* Summary */}
          <div className="grid grid-cols-3 gap-4">
            {[
              { label: 'Total Hours', value: totalHours.toFixed(1), color: 'text-indigo-600' },
              { label: 'Entries', value: logs.length, color: 'text-slate-800' },
              { label: 'Avg/Day', value: logs.length > 0 ? (totalHours / logs.length).toFixed(1) : '0', color: 'text-slate-800' },
            ].map(({ label, value, color }) => (
              <div key={label} className="bg-white rounded-xl border border-slate-200 p-4 text-center">
                <p className={`text-2xl font-bold ${color}`}>{value}</p>
                <p className="text-xs text-slate-500 mt-0.5">{label}</p>
              </div>
            ))}
          </div>

          {ll ? <div className="flex justify-center py-10"><Spinner /></div> :
            logs.length === 0 ? (
              <div className="text-center py-16 text-slate-400">
                <Clock size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm">No time logged this week</p>
              </div>
            ) : (
              <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
                <table className="w-full text-sm">
                  <thead className="bg-slate-50 border-b border-slate-200">
                    <tr>
                      {['Date', 'Hours', 'Work Type', 'Description', 'Status'].map((h) => (
                        <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {logs.map((l) => (
                      <tr key={l.id} className="border-b border-slate-100 hover:bg-slate-50">
                        <td className="px-4 py-3 text-slate-700">{l.logDate}</td>
                        <td className="px-4 py-3 font-semibold text-slate-800">{l.hoursLogged}h</td>
                        <td className="px-4 py-3"><Badge label={l.workType} color="blue" /></td>
                        <td className="px-4 py-3 text-slate-500 max-w-xs truncate">{l.description || '—'}</td>
                        <td className="px-4 py-3"><Badge label={l.status} color={STATUS_COLOR[l.status] || 'gray'} /></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )
          }
        </>
      )}

      {tab === 'approvals' && (
        pl ? <div className="flex justify-center py-10"><Spinner /></div> :
        pending.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <CheckCircle2 size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No pending approvals</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>
                  {['Employee', 'Week', 'Total Hours', 'Status', 'Actions'].map((h) => (
                    <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {pending.map((a) => (
                  <tr key={a.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 text-slate-700">{a.employeeId}</td>
                    <td className="px-4 py-3 text-slate-600">{a.weekStartDate} → {a.weekEndDate}</td>
                    <td className="px-4 py-3 font-semibold text-slate-800">{a.totalHours}h</td>
                    <td className="px-4 py-3"><Badge label={a.status} color={STATUS_COLOR[a.status] || 'gray'} /></td>
                    <td className="px-4 py-3">
                      <div className="flex gap-2">
                        <button onClick={() => reviewMutation.mutate({ id: a.id, status: 'APPROVED' })}
                          className="text-xs text-green-600 hover:text-green-800 font-medium">Approve</button>
                        <button onClick={() => reviewMutation.mutate({ id: a.id, status: 'REJECTED' })}
                          className="text-xs text-red-500 hover:text-red-700 font-medium">Reject</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}

      {/* Log Time Modal */}
      <Modal open={logModal} onClose={() => { setLogModal(false); reset(); }} title="Log Time" size="md">
        <form onSubmit={handleSubmit((d) => logMutation.mutate({ ...d, employeeId: empId }))} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <Input label="Date" type="date" defaultValue={new Date().toISOString().substring(0, 10)}
              error={errors.logDate?.message} {...register('logDate', { required: 'Required' })} />
            <Input label="Hours" type="number" step="0.5" min="0.5" max="24"
              error={errors.hoursLogged?.message} {...register('hoursLogged', { required: 'Required', valueAsNumber: true })} />
          </div>
          <Select label="Work Type" {...register('workType')}>
            <option value="REGULAR">Regular</option>
            <option value="OVERTIME">Overtime</option>
            <option value="BILLABLE">Billable</option>
            <option value="NON_BILLABLE">Non-Billable</option>
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="What did you work on?" {...register('description')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setLogModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Log Time</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
