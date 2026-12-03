import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Timer, Clock } from 'lucide-react';
import { overtimeApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { PENDING: 'yellow', APPROVED: 'green', REJECTED: 'red', CANCELLED: 'gray' };
const TYPE_COLOR   = { WEEKDAY: 'blue', WEEKEND: 'indigo', HOLIDAY: 'purple' };

export default function OvertimePage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('my');
  const [modal, setModal] = useState(false);
  const [approveModal, setApproveModal] = useState(null);

  const { data: myData, isLoading: ml } = useQuery({
    queryKey: ['overtime-my', empId],
    queryFn: () => overtimeApi.listByEmployee(empId),
    enabled: !!empId,
  });

  const { data: allData, isLoading: al } = useQuery({
    queryKey: ['overtime-all'],
    queryFn: () => overtimeApi.list({ page: 0, size: 50 }),
  });

  const createMutation = useMutation({
    mutationFn: overtimeApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['overtime-my'] }); toastSuccess('Overtime request submitted'); setModal(false); reset(); },
    onError: toastError,
  });

  const approveMutation = useMutation({
    mutationFn: ({ id, data }) => overtimeApi.approve(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['overtime-all'] }); toastSuccess('Request updated'); setApproveModal(null); arReset(); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: arReg, handleSubmit: arSubmit, reset: arReset } = useForm();

  const myRecords  = myData?.data?.data || [];
  const allRecords = allData?.data?.data?.content || allData?.data?.data || [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Overtime</h2>
          <p className="text-sm text-slate-500">Track and manage overtime requests</p>
        </div>
        {tab === 'my' && (
          <Button onClick={() => setModal(true)}><Plus size={16} /> Request Overtime</Button>
        )}
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'my', label: 'My Requests' }, { key: 'all', label: 'All Requests' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {tab === 'my' && (
        ml ? <div className="flex justify-center py-10"><Spinner /></div> :
        myRecords.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Timer size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No overtime requests yet</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>{['Date', 'Type', 'Start', 'End', 'Hours', 'Reason', 'Status'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {myRecords.map(r => (
                  <tr key={r.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-800">{r.date}</td>
                    <td className="px-4 py-3"><Badge label={r.type} color={TYPE_COLOR[r.type] || 'gray'} /></td>
                    <td className="px-4 py-3 text-slate-600">{r.startTime?.substring(0, 5)}</td>
                    <td className="px-4 py-3 text-slate-600">{r.endTime?.substring(0, 5)}</td>
                    <td className="px-4 py-3 font-semibold text-slate-800">{r.overtimeHours}h</td>
                    <td className="px-4 py-3 text-slate-500 max-w-xs truncate">{r.reason || '—'}</td>
                    <td className="px-4 py-3"><Badge label={r.status} color={STATUS_COLOR[r.status] || 'gray'} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}

      {tab === 'all' && (
        al ? <div className="flex justify-center py-10"><Spinner /></div> :
        allRecords.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Clock size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No overtime requests found</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>{['Date', 'Type', 'Hours', 'Status', 'Actions'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {allRecords.map(r => (
                  <tr key={r.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-800">{r.date}</td>
                    <td className="px-4 py-3"><Badge label={r.type} color={TYPE_COLOR[r.type] || 'gray'} /></td>
                    <td className="px-4 py-3 font-semibold text-slate-800">{r.overtimeHours}h</td>
                    <td className="px-4 py-3"><Badge label={r.status} color={STATUS_COLOR[r.status] || 'gray'} /></td>
                    <td className="px-4 py-3">
                      {r.status === 'PENDING' && (
                        <button onClick={() => setApproveModal(r.id)}
                          className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">Review</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}

      <Modal open={modal} onClose={() => { setModal(false); reset(); }} title="Request Overtime" size="md">
        <form onSubmit={handleSubmit(d => createMutation.mutate({ ...d, employeeId: empId }))} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <Input label="Date" type="date" error={errors.date?.message} {...register('date', { required: 'Required' })} />
            <Select label="Type" {...register('type', { required: 'Required' })}>
              <option value="WEEKDAY">Weekday</option>
              <option value="WEEKEND">Weekend</option>
              <option value="HOLIDAY">Holiday</option>
            </Select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Start Time" type="time" error={errors.startTime?.message} {...register('startTime', { required: 'Required' })} />
            <Input label="End Time" type="time" error={errors.endTime?.message} {...register('endTime', { required: 'Required' })} />
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Reason</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Reason for overtime..." {...register('reason')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setModal(false); reset(); }}>Cancel</Button>
            <Button type="submit" disabled={createMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>

      <Modal open={!!approveModal} onClose={() => { setApproveModal(null); arReset(); }} title="Review Overtime Request" size="sm">
        <form onSubmit={arSubmit(d => approveMutation.mutate({ id: approveModal, data: d }))} className="space-y-4">
          <Select label="Decision" {...arReg('status', { required: 'Required' })}>
            <option value="APPROVED">Approve</option>
            <option value="REJECTED">Reject</option>
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Remarks</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...arReg('approverRemarks')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setApproveModal(null); arReset(); }}>Cancel</Button>
            <Button type="submit" disabled={approveMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
