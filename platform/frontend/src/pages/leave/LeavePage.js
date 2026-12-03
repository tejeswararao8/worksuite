import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, CalendarDays, CheckCircle2, XCircle, Clock, ChevronDown } from 'lucide-react';
import { leaveApi } from '../../api/services';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = {
  PENDING:  'yellow',
  APPROVED: 'green',
  REJECTED: 'red',
  CANCELLED:'gray',
};

const STATUS_ICON = {
  PENDING:  <Clock size={14} className="text-yellow-500" />,
  APPROVED: <CheckCircle2 size={14} className="text-green-500" />,
  REJECTED: <XCircle size={14} className="text-red-500" />,
};

const BALANCE_COLORS = [
  'from-indigo-500 to-indigo-600',
  'from-green-500 to-green-600',
  'from-blue-500 to-blue-600',
  'from-purple-500 to-purple-600',
  'from-orange-500 to-orange-600',
  'from-pink-500 to-pink-600',
];

export default function LeavePage() {
  const qc = useQueryClient();
  const [modalOpen, setModalOpen] = useState(false);
  const [activeTab, setActiveTab] = useState('my');

  const { data: balanceData, isLoading: bl } = useQuery({
    queryKey: ['leave-balance'],
    queryFn:  () => leaveApi.getMyBalance(),
  });

  const { data: requestsData, isLoading: rl } = useQuery({
    queryKey: ['leave-requests', activeTab],
    queryFn:  () => activeTab === 'my' ? leaveApi.getMyRequests() : leaveApi.getPendingApprovals(),
  });

  const { data: typesData } = useQuery({
    queryKey: ['leave-types'],
    queryFn:  () => leaveApi.getLeaveTypes(),
  });

  const applyMutation = useMutation({
    mutationFn: leaveApi.apply,
    onSuccess:  () => {
      qc.invalidateQueries({ queryKey: ['leave-requests'] });
      qc.invalidateQueries({ queryKey: ['leave-balance'] });
      toastSuccess('Leave applied successfully');
      setModalOpen(false);
      reset();
    },
    onError: toastError,
  });

  const cancelMutation = useMutation({
    mutationFn: leaveApi.cancel,
    onSuccess:  () => { qc.invalidateQueries({ queryKey: ['leave-requests'] }); toastSuccess('Leave cancelled'); },
    onError:    toastError,
  });

  const approveMutation = useMutation({
    mutationFn: ({ id }) => leaveApi.approve(id),
    onSuccess:  () => { qc.invalidateQueries({ queryKey: ['leave-requests'] }); toastSuccess('Leave approved'); },
    onError:    toastError,
  });

  const rejectMutation = useMutation({
    mutationFn: ({ id, remarks }) => leaveApi.reject(id, { remarks }),
    onSuccess:  () => { qc.invalidateQueries({ queryKey: ['leave-requests'] }); toastSuccess('Leave rejected'); },
    onError:    toastError,
  });

  const { register, handleSubmit, reset, watch, formState: { errors, isSubmitting } } = useForm();
  const balances  = balanceData?.data?.data  || [];
  const requests  = requestsData?.data?.data?.content || requestsData?.data?.data || [];
  const leaveTypes = typesData?.data?.data   || [];

  const onSubmit = (data) => applyMutation.mutate(data);

  return (
    <div className="space-y-5">

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Leave Management</h2>
          <p className="text-sm text-slate-500">Track your leave balance and requests</p>
        </div>
        <Button onClick={() => setModalOpen(true)}>
          <Plus size={16} /> Apply Leave
        </Button>
      </div>

      {/* Leave Balance Cards */}
      {bl ? (
        <div className="flex justify-center py-6"><Spinner /></div>
      ) : (
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          {balances.length === 0 ? (
            // Placeholder cards when no data
            [
              { name: 'Casual Leave',    total: 12, used: 0, remaining: 12 },
              { name: 'Sick Leave',      total: 10, used: 0, remaining: 10 },
              { name: 'Earned Leave',    total: 15, used: 0, remaining: 15 },
              { name: 'Maternity',       total: 90, used: 0, remaining: 90 },
              { name: 'Comp Off',        total: 0,  used: 0, remaining: 0  },
              { name: 'Loss of Pay',     total: 0,  used: 0, remaining: 0  },
            ].map((b, i) => (
              <BalanceCard key={b.name} balance={b} colorClass={BALANCE_COLORS[i % BALANCE_COLORS.length]} />
            ))
          ) : (
            balances.map((b, i) => (
              <BalanceCard key={b.leaveTypeId} balance={b} colorClass={BALANCE_COLORS[i % BALANCE_COLORS.length]} />
            ))
          )}
        </div>
      )}

      {/* Requests Table */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        {/* Tabs */}
        <div className="flex border-b border-slate-200 bg-slate-50">
          {[
            { key: 'my',       label: 'My Requests' },
            { key: 'approvals',label: 'Pending Approvals' },
          ].map(({ key, label }) => (
            <button key={key} onClick={() => setActiveTab(key)}
              className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${
                activeTab === key
                  ? 'border-indigo-600 text-indigo-600 bg-white'
                  : 'border-transparent text-slate-500 hover:text-slate-700'
              }`}>
              {label}
            </button>
          ))}
        </div>

        {rl ? (
          <div className="flex justify-center py-10"><Spinner /></div>
        ) : !requests.length ? (
          <div className="flex flex-col items-center justify-center py-16 text-slate-400">
            <CalendarDays size={40} className="mb-3 opacity-30" />
            <p className="text-sm">No leave requests found</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>
                  {['Leave Type', 'From', 'To', 'Days', 'Reason', 'Status', 'Actions'].map((h) => (
                    <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500 whitespace-nowrap">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {requests.map((r) => (
                  <tr key={r.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                    <td className="px-4 py-3 font-medium text-slate-700">{r.leaveTypeName || r.leaveTypeId}</td>
                    <td className="px-4 py-3 text-slate-600">{r.startDate}</td>
                    <td className="px-4 py-3 text-slate-600">{r.endDate}</td>
                    <td className="px-4 py-3 text-slate-600">{r.numberOfDays}</td>
                    <td className="px-4 py-3 text-slate-500 max-w-xs truncate">{r.reason || '—'}</td>
                    <td className="px-4 py-3">
                      <span className="flex items-center gap-1.5">
                        {STATUS_ICON[r.status]}
                        <Badge label={r.status} color={STATUS_COLOR[r.status] || 'gray'} />
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2">
                        {activeTab === 'my' && r.status === 'PENDING' && (
                          <button onClick={() => cancelMutation.mutate(r.id)}
                            className="text-xs text-red-500 hover:text-red-700 font-medium">
                            Cancel
                          </button>
                        )}
                        {activeTab === 'approvals' && r.status === 'PENDING' && (
                          <>
                            <button onClick={() => approveMutation.mutate({ id: r.id })}
                              className="text-xs text-green-600 hover:text-green-800 font-medium">
                              Approve
                            </button>
                            <button onClick={() => rejectMutation.mutate({ id: r.id, remarks: 'Rejected' })}
                              className="text-xs text-red-500 hover:text-red-700 font-medium">
                              Reject
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Apply Leave Modal */}
      <Modal open={modalOpen} onClose={() => { setModalOpen(false); reset(); }} title="Apply Leave" size="md">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <Select label="Leave Type" error={errors.leaveTypeId?.message}
            {...register('leaveTypeId', { required: 'Required' })}>
            <option value="">Select leave type</option>
            {leaveTypes.length === 0
              ? ['Casual Leave', 'Sick Leave', 'Earned Leave'].map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))
              : leaveTypes.map((t) => (
                  <option key={t.id} value={t.id}>{t.name}</option>
                ))
            }
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Input label="From Date" type="date" error={errors.startDate?.message}
              {...register('startDate', { required: 'Required' })} />
            <Input label="To Date" type="date" error={errors.endDate?.message}
              {...register('endDate', { required: 'Required' })} />
          </div>
          <Select label="Session" {...register('session')}>
            <option value="FULL_DAY">Full Day</option>
            <option value="FIRST_HALF">First Half</option>
            <option value="SECOND_HALF">Second Half</option>
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Reason</label>
            <textarea rows={3}
              className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Reason for leave..."
              {...register('reason')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setModalOpen(false); reset(); }}>Cancel</Button>
            <Button type="submit" disabled={isSubmitting}>Apply Leave</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

function BalanceCard({ balance, colorClass }) {
  const total     = balance.totalDays     ?? balance.total     ?? 0;
  const used      = balance.usedDays      ?? balance.used      ?? 0;
  const remaining = balance.remainingDays ?? balance.remaining ?? total - used;
  const pct       = total > 0 ? Math.round((used / total) * 100) : 0;

  return (
    <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
      <div className={`bg-gradient-to-br ${colorClass} p-3`}>
        <p className="text-xs font-semibold text-white/80 truncate">{balance.leaveTypeName || balance.name}</p>
        <p className="text-2xl font-bold text-white mt-0.5">{remaining}</p>
        <p className="text-xs text-white/70">remaining</p>
      </div>
      <div className="p-3">
        <div className="flex justify-between text-xs text-slate-500 mb-1.5">
          <span>Used: {used}</span>
          <span>Total: {total}</span>
        </div>
        <div className="w-full bg-slate-100 rounded-full h-1.5">
          <div className={`bg-gradient-to-r ${colorClass} h-1.5 rounded-full transition-all`}
            style={{ width: `${Math.min(pct, 100)}%` }} />
        </div>
      </div>
    </div>
  );
}
