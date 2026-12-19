import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { CheckCircle, XCircle, Clock, AlertCircle } from 'lucide-react';
import { approvalsApi, leaveApi, attendanceApi, timesheetApi, expenseApi } from '../../api/services';
import WorkspaceLoading from '../../components/workspace/WorkspaceLoading';
import WorkspaceError from '../../components/workspace/WorkspaceError';
import WorkspaceEmptyState from '../../components/workspace/WorkspaceEmptyState';
import StatusPill from '../../components/workspace/StatusPill';
import toast from 'react-hot-toast';

const TABS = [
  { id: 'leave',      label: 'Leave' },
  { id: 'attendance', label: 'Attendance' },
  { id: 'timesheet',  label: 'Timesheet' },
  { id: 'expense',    label: 'Expenses' },
  { id: 'overtime',   label: 'Overtime' },
];

function CountBadge({ count }) {
  if (!count) return null;
  return (
    <span className="ml-1.5 inline-flex h-5 min-w-[20px] items-center justify-center rounded-full bg-red-500 px-1.5 text-[11px] font-semibold text-white">
      {count > 99 ? '99+' : count}
    </span>
  );
}

function RejectModal({ open, onConfirm, onCancel }) {
  const [reason, setReason] = useState('');
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl">
        <h3 className="mb-3 text-base font-semibold text-ink">Rejection Reason</h3>
        <textarea
          className="w-full rounded-lg border border-line p-3 text-sm focus:outline-none focus:ring-2 focus:ring-brand-primary"
          rows={3}
          placeholder="Enter reason for rejection..."
          value={reason}
          onChange={(e) => setReason(e.target.value)}
        />
        <div className="mt-4 flex justify-end gap-2">
          <button onClick={onCancel} className="rounded-lg border border-line px-4 py-2 text-sm text-ink hover:bg-slate-50">Cancel</button>
          <button
            onClick={() => { if (reason.trim()) onConfirm(reason.trim()); }}
            disabled={!reason.trim()}
            className="rounded-lg bg-red-600 px-4 py-2 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-50"
          >
            Reject
          </button>
        </div>
      </div>
    </div>
  );
}

function LeaveTab({ summary }) {
  const qc = useQueryClient();
  const [rejectTarget, setRejectTarget] = useState(null);
  const { data, isLoading, isError } = useQuery({
    queryKey: ['approvals', 'leave'],
    queryFn: () => approvalsApi.leave({ page: 0, size: 50 }).then((r) => r.data.data),
  });
  const approve = useMutation({
    mutationFn: (id) => leaveApi.approve(id),
    onSuccess: () => { toast.success('Leave approved'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to approve'),
  });
  const reject = useMutation({
    mutationFn: ({ id, reason }) => leaveApi.reject(id, { rejectionRemarks: reason }),
    onSuccess: () => { toast.success('Leave rejected'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to reject'),
  });

  if (isLoading) return <WorkspaceLoading />;
  if (isError) return <WorkspaceError />;
  const rows = data || [];
  if (!rows.length) return <WorkspaceEmptyState message="No pending leave requests" />;

  return (
    <>
      <RejectModal
        open={!!rejectTarget}
        onConfirm={(reason) => { reject.mutate({ id: rejectTarget, reason }); setRejectTarget(null); }}
        onCancel={() => setRejectTarget(null)}
      />
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-line text-left text-xs font-semibold uppercase tracking-wide text-muted">
              <th className="py-3 pr-4">Employee</th>
              <th className="py-3 pr-4">Leave Type</th>
              <th className="py-3 pr-4">From</th>
              <th className="py-3 pr-4">To</th>
              <th className="py-3 pr-4">Days</th>
              <th className="py-3 pr-4">Reason</th>
              <th className="py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {rows.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50">
                <td className="py-3 pr-4 font-medium text-ink">{r.employee_name}</td>
                <td className="py-3 pr-4 text-muted">{r.leave_type}</td>
                <td className="py-3 pr-4 text-muted">{r.from_date}</td>
                <td className="py-3 pr-4 text-muted">{r.to_date}</td>
                <td className="py-3 pr-4 text-muted">{r.total_days}</td>
                <td className="max-w-[200px] truncate py-3 pr-4 text-muted">{r.reason || '—'}</td>
                <td className="py-3">
                  <div className="flex gap-2">
                    <button
                      onClick={() => approve.mutate(r.id)}
                      disabled={approve.isPending}
                      className="flex items-center gap-1 rounded-lg bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700 disabled:opacity-50"
                    >
                      <CheckCircle size={13} /> Approve
                    </button>
                    <button
                      onClick={() => setRejectTarget(r.id)}
                      className="flex items-center gap-1 rounded-lg border border-red-300 px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50"
                    >
                      <XCircle size={13} /> Reject
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

function AttendanceTab() {
  const qc = useQueryClient();
  const [rejectTarget, setRejectTarget] = useState(null);
  const { data, isLoading, isError } = useQuery({
    queryKey: ['approvals', 'attendance'],
    queryFn: () => approvalsApi.attendance({ page: 0, size: 50 }).then((r) => r.data.data),
  });
  const approve = useMutation({
    mutationFn: (id) => attendanceApi.approveRegularization(id, {}),
    onSuccess: () => { toast.success('Correction approved'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to approve'),
  });
  const reject = useMutation({
    mutationFn: ({ id, reason }) => attendanceApi.rejectRegularization(id, { remarks: reason }),
    onSuccess: () => { toast.success('Correction rejected'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to reject'),
  });

  if (isLoading) return <WorkspaceLoading />;
  if (isError) return <WorkspaceError />;
  const rows = data || [];
  if (!rows.length) return <WorkspaceEmptyState message="No pending attendance corrections" />;

  return (
    <>
      <RejectModal
        open={!!rejectTarget}
        onConfirm={(reason) => { reject.mutate({ id: rejectTarget, reason }); setRejectTarget(null); }}
        onCancel={() => setRejectTarget(null)}
      />
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-line text-left text-xs font-semibold uppercase tracking-wide text-muted">
              <th className="py-3 pr-4">Employee</th>
              <th className="py-3 pr-4">Date</th>
              <th className="py-3 pr-4">Clock In</th>
              <th className="py-3 pr-4">Clock Out</th>
              <th className="py-3 pr-4">Reason</th>
              <th className="py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {rows.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50">
                <td className="py-3 pr-4 font-medium text-ink">{r.employee_name}</td>
                <td className="py-3 pr-4 text-muted">{r.date}</td>
                <td className="py-3 pr-4 text-muted">{r.clock_in || '—'}</td>
                <td className="py-3 pr-4 text-muted">{r.clock_out || '—'}</td>
                <td className="max-w-[200px] truncate py-3 pr-4 text-muted">{r.reason || '—'}</td>
                <td className="py-3">
                  <div className="flex gap-2">
                    <button onClick={() => approve.mutate(r.id)} disabled={approve.isPending}
                      className="flex items-center gap-1 rounded-lg bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700 disabled:opacity-50">
                      <CheckCircle size={13} /> Approve
                    </button>
                    <button onClick={() => setRejectTarget(r.id)}
                      className="flex items-center gap-1 rounded-lg border border-red-300 px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50">
                      <XCircle size={13} /> Reject
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

function TimesheetTab() {
  const qc = useQueryClient();
  const [rejectTarget, setRejectTarget] = useState(null);
  const { data, isLoading, isError } = useQuery({
    queryKey: ['approvals', 'timesheet'],
    queryFn: () => approvalsApi.timesheet({ page: 0, size: 50 }).then((r) => r.data.data),
  });
  const review = useMutation({
    mutationFn: ({ id, status, remarks }) => timesheetApi.reviewTimesheet(id, { status, remarks }),
    onSuccess: () => { toast.success('Timesheet reviewed'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to review'),
  });

  if (isLoading) return <WorkspaceLoading />;
  if (isError) return <WorkspaceError />;
  const rows = data || [];
  if (!rows.length) return <WorkspaceEmptyState message="No pending timesheet approvals" />;

  return (
    <>
      <RejectModal
        open={!!rejectTarget}
        onConfirm={(reason) => { review.mutate({ id: rejectTarget, status: 'REJECTED', remarks: reason }); setRejectTarget(null); }}
        onCancel={() => setRejectTarget(null)}
      />
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-line text-left text-xs font-semibold uppercase tracking-wide text-muted">
              <th className="py-3 pr-4">Employee</th>
              <th className="py-3 pr-4">Week Start</th>
              <th className="py-3 pr-4">Week End</th>
              <th className="py-3 pr-4">Total Hours</th>
              <th className="py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {rows.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50">
                <td className="py-3 pr-4 font-medium text-ink">{r.employee_name}</td>
                <td className="py-3 pr-4 text-muted">{r.week_start_date}</td>
                <td className="py-3 pr-4 text-muted">{r.week_end_date}</td>
                <td className="py-3 pr-4 text-muted">{r.total_hours}h</td>
                <td className="py-3">
                  <div className="flex gap-2">
                    <button onClick={() => review.mutate({ id: r.id, status: 'APPROVED', remarks: '' })} disabled={review.isPending}
                      className="flex items-center gap-1 rounded-lg bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700 disabled:opacity-50">
                      <CheckCircle size={13} /> Approve
                    </button>
                    <button onClick={() => setRejectTarget(r.id)}
                      className="flex items-center gap-1 rounded-lg border border-red-300 px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50">
                      <XCircle size={13} /> Reject
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

function ExpenseTab() {
  const qc = useQueryClient();
  const [rejectTarget, setRejectTarget] = useState(null);
  const { data, isLoading, isError } = useQuery({
    queryKey: ['approvals', 'expense'],
    queryFn: () => approvalsApi.expense({ page: 0, size: 50 }).then((r) => r.data.data),
  });
  const approve = useMutation({
    mutationFn: (id) => expenseApi.approveExpense(id),
    onSuccess: () => { toast.success('Expense approved'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to approve'),
  });
  const reject = useMutation({
    mutationFn: ({ id, reason }) => expenseApi.rejectExpense(id, { rejectionRemarks: reason }),
    onSuccess: () => { toast.success('Expense rejected'); qc.invalidateQueries(['approvals']); },
    onError: () => toast.error('Failed to reject'),
  });

  if (isLoading) return <WorkspaceLoading />;
  if (isError) return <WorkspaceError />;
  const rows = data || [];
  if (!rows.length) return <WorkspaceEmptyState message="No pending expense approvals" />;

  return (
    <>
      <RejectModal
        open={!!rejectTarget}
        onConfirm={(reason) => { reject.mutate({ id: rejectTarget, reason }); setRejectTarget(null); }}
        onCancel={() => setRejectTarget(null)}
      />
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-line text-left text-xs font-semibold uppercase tracking-wide text-muted">
              <th className="py-3 pr-4">Employee</th>
              <th className="py-3 pr-4">Title</th>
              <th className="py-3 pr-4">Category</th>
              <th className="py-3 pr-4">Amount</th>
              <th className="py-3 pr-4">Date</th>
              <th className="py-3">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {rows.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50">
                <td className="py-3 pr-4 font-medium text-ink">{r.employee_name}</td>
                <td className="py-3 pr-4 text-muted">{r.title}</td>
                <td className="py-3 pr-4 text-muted">{r.category_name || '—'}</td>
                <td className="py-3 pr-4 text-muted">{r.currency} {Number(r.amount).toFixed(2)}</td>
                <td className="py-3 pr-4 text-muted">{r.expense_date}</td>
                <td className="py-3">
                  <div className="flex gap-2">
                    <button onClick={() => approve.mutate(r.id)} disabled={approve.isPending}
                      className="flex items-center gap-1 rounded-lg bg-green-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-green-700 disabled:opacity-50">
                      <CheckCircle size={13} /> Approve
                    </button>
                    <button onClick={() => setRejectTarget(r.id)}
                      className="flex items-center gap-1 rounded-lg border border-red-300 px-3 py-1.5 text-xs font-medium text-red-600 hover:bg-red-50">
                      <XCircle size={13} /> Reject
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}

function OvertimeTab() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['approvals', 'overtime'],
    queryFn: () => approvalsApi.overtime({ page: 0, size: 50 }).then((r) => r.data.data),
  });
  if (isLoading) return <WorkspaceLoading />;
  if (isError) return <WorkspaceEmptyState message="Overtime approvals unavailable" />;
  const rows = data || [];
  if (!rows.length) return <WorkspaceEmptyState message="No pending overtime requests" />;
  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-line text-left text-xs font-semibold uppercase tracking-wide text-muted">
            <th className="py-3 pr-4">Employee</th>
            <th className="py-3 pr-4">Date</th>
            <th className="py-3 pr-4">Hours</th>
            <th className="py-3 pr-4">Reason</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-line">
          {rows.map((r) => (
            <tr key={r.id} className="hover:bg-slate-50">
              <td className="py-3 pr-4 font-medium text-ink">{r.employee_name}</td>
              <td className="py-3 pr-4 text-muted">{r.overtime_date}</td>
              <td className="py-3 pr-4 text-muted">{r.hours}h</td>
              <td className="max-w-[200px] truncate py-3 pr-4 text-muted">{r.reason || '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default function ApprovalsPage() {
  const [activeTab, setActiveTab] = useState('leave');

  const { data: summary } = useQuery({
    queryKey: ['approvals', 'summary'],
    queryFn: () => approvalsApi.summary().then((r) => r.data.data),
    refetchInterval: 60000,
  });

  const total = summary?.total || 0;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-semibold text-ink">Approvals Inbox</h1>
          <p className="mt-0.5 text-sm text-muted">
            {total > 0 ? `${total} pending item${total !== 1 ? 's' : ''} require your attention` : 'No pending approvals'}
          </p>
        </div>
        {total > 0 && (
          <span className="flex items-center gap-1.5 rounded-full bg-amber-100 px-3 py-1 text-sm font-medium text-amber-700">
            <AlertCircle size={14} /> {total} pending
          </span>
        )}
      </div>

      <div className="rounded-xl border border-line bg-white shadow-sm">
        <div className="flex gap-0 overflow-x-auto border-b border-line">
          {TABS.map((tab) => {
            const count = summary?.[tab.id] || 0;
            const active = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`flex shrink-0 items-center gap-1 px-5 py-3.5 text-sm font-medium transition-colors ${
                  active
                    ? 'border-b-2 border-brand-primary text-brand-primary'
                    : 'text-muted hover:text-ink'
                }`}
              >
                {tab.label}
                <CountBadge count={count} />
              </button>
            );
          })}
        </div>
        <div className="p-5">
          {activeTab === 'leave'      && <LeaveTab summary={summary} />}
          {activeTab === 'attendance' && <AttendanceTab />}
          {activeTab === 'timesheet'  && <TimesheetTab />}
          {activeTab === 'expense'    && <ExpenseTab />}
          {activeTab === 'overtime'   && <OvertimeTab />}
        </div>
      </div>
    </div>
  );
}
