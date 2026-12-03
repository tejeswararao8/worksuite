import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, UserX, CheckCircle2 } from 'lucide-react';
import { separationApi } from '../../api/services';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { SUBMITTED: 'yellow', UNDER_REVIEW: 'blue', APPROVED: 'green', REJECTED: 'red', WITHDRAWN: 'gray', COMPLETED: 'indigo' };
const FNF_COLOR    = { PENDING: 'yellow', IN_PROGRESS: 'blue', COMPLETED: 'green' };

export default function SeparationPage() {
  const qc = useQueryClient();
  const [tab, setTab] = useState('list');
  const [modal, setModal] = useState(false);
  const [approveModal, setApproveModal] = useState(null);
  const [exitModal, setExitModal] = useState(null);
  const [fnfModal, setFnfModal] = useState(null);

  const { data, isLoading } = useQuery({
    queryKey: ['separation'],
    queryFn: () => separationApi.list({ page: 0, size: 50 }),
  });

  const createMutation = useMutation({
    mutationFn: separationApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['separation'] }); toastSuccess('Separation request submitted'); setModal(false); reset(); },
    onError: toastError,
  });

  const approveMutation = useMutation({
    mutationFn: ({ id, data }) => separationApi.approve(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['separation'] }); toastSuccess('Request updated'); setApproveModal(null); arReset(); },
    onError: toastError,
  });

  const exitMutation = useMutation({
    mutationFn: ({ id, data }) => separationApi.exitInterview(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['separation'] }); toastSuccess('Exit interview submitted'); setExitModal(null); exReset(); },
    onError: toastError,
  });

  const fnfMutation = useMutation({
    mutationFn: ({ id, data }) => separationApi.processFnF(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['separation'] }); toastSuccess('FnF processed'); setFnfModal(null); fnReset(); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: arReg, handleSubmit: arSubmit, reset: arReset } = useForm();
  const { register: exReg, handleSubmit: exSubmit, reset: exReset } = useForm();
  const { register: fnReg, handleSubmit: fnSubmit, reset: fnReset } = useForm();

  const records = data?.data?.data?.content || data?.data?.data || [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Separation & Exit</h2>
          <p className="text-sm text-slate-500">Manage employee separations, exit interviews and FnF</p>
        </div>
        <Button onClick={() => setModal(true)}><Plus size={16} /> New Request</Button>
      </div>

      {isLoading ? <div className="flex justify-center py-10"><Spinner /></div> :
        records.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <UserX size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No separation requests found</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>{['Employee', 'Type', 'Resignation Date', 'Last Working Day', 'Notice Days', 'Exit Interview', 'FnF', 'Status', 'Actions'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500 whitespace-nowrap">{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {records.map(r => (
                  <tr key={r.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-800">{r.employeeName || r.employeeId}</td>
                    <td className="px-4 py-3 text-slate-600">{r.separationType}</td>
                    <td className="px-4 py-3 text-slate-600">{r.resignationDate}</td>
                    <td className="px-4 py-3 text-slate-600">{r.lastWorkingDay}</td>
                    <td className="px-4 py-3 text-slate-600">{r.noticePeriodDays}d</td>
                    <td className="px-4 py-3">
                      {r.exitInterviewDone
                        ? <CheckCircle2 size={16} className="text-green-500" />
                        : <span className="text-xs text-slate-400">Pending</span>}
                    </td>
                    <td className="px-4 py-3"><Badge label={r.fnfStatus} color={FNF_COLOR[r.fnfStatus] || 'gray'} /></td>
                    <td className="px-4 py-3"><Badge label={r.status} color={STATUS_COLOR[r.status] || 'gray'} /></td>
                    <td className="px-4 py-3 flex items-center gap-2">
                      {r.status === 'SUBMITTED' && (
                        <button onClick={() => setApproveModal(r.id)} className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">Review</button>
                      )}
                      {r.status === 'APPROVED' && !r.exitInterviewDone && (
                        <button onClick={() => setExitModal(r.id)} className="text-xs text-blue-600 hover:text-blue-800 font-medium">Exit Interview</button>
                      )}
                      {r.status === 'APPROVED' && r.fnfStatus === 'PENDING' && (
                        <button onClick={() => setFnfModal(r.id)} className="text-xs text-green-600 hover:text-green-800 font-medium">FnF</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      }

      {/* Create Modal */}
      <Modal open={modal} onClose={() => { setModal(false); reset(); }} title="New Separation Request" size="md">
        <form onSubmit={handleSubmit(d => createMutation.mutate(d))} className="space-y-4">
          <Input label="Employee ID" error={errors.employeeId?.message} {...register('employeeId', { required: 'Required' })} />
          <Select label="Separation Type" {...register('separationType', { required: 'Required' })}>
            <option value="RESIGNATION">Resignation</option>
            <option value="TERMINATION">Termination</option>
            <option value="RETIREMENT">Retirement</option>
            <option value="CONTRACT_END">Contract End</option>
            <option value="ABSCONDING">Absconding</option>
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Resignation Date" type="date" error={errors.resignationDate?.message} {...register('resignationDate', { required: 'Required' })} />
            <Input label="Last Working Day" type="date" error={errors.lastWorkingDay?.message} {...register('lastWorkingDay', { required: 'Required' })} />
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Reason</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...register('reason')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setModal(false); reset(); }}>Cancel</Button>
            <Button type="submit" disabled={createMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>

      {/* Approve Modal */}
      <Modal open={!!approveModal} onClose={() => { setApproveModal(null); arReset(); }} title="Review Separation Request" size="sm">
        <form onSubmit={arSubmit(d => approveMutation.mutate({ id: approveModal, data: d }))} className="space-y-4">
          <Select label="Decision" {...arReg('status', { required: 'Required' })}>
            <option value="APPROVED">Approve</option>
            <option value="REJECTED">Reject</option>
            <option value="UNDER_REVIEW">Under Review</option>
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">HR Remarks</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...arReg('hrRemarks')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setApproveModal(null); arReset(); }}>Cancel</Button>
            <Button type="submit" disabled={approveMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>

      {/* Exit Interview Modal */}
      <Modal open={!!exitModal} onClose={() => { setExitModal(null); exReset(); }} title="Exit Interview" size="md">
        <form onSubmit={exSubmit(d => exitMutation.mutate({ id: exitModal, data: { ...d, overallExperienceRating: Number(d.overallExperienceRating), wouldRecommendCompany: d.wouldRecommendCompany === 'true' } }))} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <Input label="Interviewer ID" {...exReg('exitInterviewerId', { required: 'Required' })} />
            <Input label="Interview Date" type="date" {...exReg('exitInterviewDate', { required: 'Required' })} />
          </div>
          <Select label="Overall Experience (1-5)" {...exReg('overallExperienceRating', { required: 'Required' })}>
            {[1,2,3,4,5].map(n => <option key={n} value={n}>{n}</option>)}
          </Select>
          <Select label="Would Recommend Company?" {...exReg('wouldRecommendCompany', { required: 'Required' })}>
            <option value="true">Yes</option>
            <option value="false">No</option>
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Exit Feedback</label>
            <textarea rows={4} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Employee's feedback..." {...exReg('exitFeedback')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setExitModal(null); exReset(); }}>Cancel</Button>
            <Button type="submit" disabled={exitMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>

      {/* FnF Modal */}
      <Modal open={!!fnfModal} onClose={() => { setFnfModal(null); fnReset(); }} title="Full & Final Settlement" size="sm">
        <form onSubmit={fnSubmit(d => fnfMutation.mutate({ id: fnfModal, data: d }))} className="space-y-4">
          <Input label="Processed By (ID)" {...fnReg('fnfProcessedBy', { required: 'Required' })} />
          <Input label="Processed Date" type="date" {...fnReg('fnfProcessedDate', { required: 'Required' })} />
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setFnfModal(null); fnReset(); }}>Cancel</Button>
            <Button type="submit" disabled={fnfMutation.isPending}>Process FnF</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
