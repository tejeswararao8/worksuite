import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Star, Users } from 'lucide-react';
import { feedbackApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR   = { PENDING: 'yellow', SUBMITTED: 'green' };
const REVIEWER_COLOR = { SELF: 'indigo', MANAGER: 'blue', PEER: 'green', SUBORDINATE: 'purple' };

export default function FeedbackPage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('pending');
  const [cycleModal, setCycleModal] = useState(false);
  const [submitModal, setSubmitModal] = useState(null);
  const [summaryModal, setSummaryModal] = useState(null);

  const { data: pendingData, isLoading: pl } = useQuery({
    queryKey: ['feedback-pending', empId],
    queryFn: () => feedbackApi.myPending(empId),
    enabled: !!empId,
  });

  const { data: cyclesData, isLoading: cl } = useQuery({
    queryKey: ['feedback-cycles'],
    queryFn: () => feedbackApi.listCycles({ page: 0, size: 50 }),
  });

  const { data: summaryData } = useQuery({
    queryKey: ['feedback-summary', summaryModal?.cycleId, summaryModal?.subjectId],
    queryFn: () => feedbackApi.getSummary(summaryModal.cycleId, summaryModal.subjectId),
    enabled: !!summaryModal,
  });

  const createCycleMutation = useMutation({
    mutationFn: feedbackApi.createCycle,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['feedback-cycles'] }); toastSuccess('Cycle created'); setCycleModal(false); reset(); },
    onError: toastError,
  });

  const submitFeedbackMutation = useMutation({
    mutationFn: ({ id, data }) => feedbackApi.submitFeedback(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['feedback-pending'] }); toastSuccess('Feedback submitted'); setSubmitModal(null); srReset(); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: srReg, handleSubmit: srSubmit, reset: srReset } = useForm();

  const pending = pendingData?.data?.data || [];
  const cycles  = cyclesData?.data?.data?.content || cyclesData?.data?.data || [];
  const summary = summaryData?.data?.data;

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">360° Feedback</h2>
          <p className="text-sm text-slate-500">Multi-source feedback cycles</p>
        </div>
        <Button onClick={() => setCycleModal(true)}><Plus size={16} /> New Cycle</Button>
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'pending', label: 'My Pending Feedback' }, { key: 'cycles', label: 'Cycles' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {tab === 'pending' && (
        pl ? <div className="flex justify-center py-10"><Spinner /></div> :
        pending.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Star size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No pending feedback requests</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {pending.map(f => (
              <div key={f.id} className="bg-white rounded-xl border border-slate-200 p-5">
                <div className="flex items-start justify-between mb-3">
                  <div>
                    <p className="font-semibold text-slate-800">{f.cycleName}</p>
                    <p className="text-xs text-slate-500 mt-0.5">Subject: {f.subjectId}</p>
                  </div>
                  <Badge label={f.reviewerType} color={REVIEWER_COLOR[f.reviewerType] || 'gray'} />
                </div>
                <Badge label={f.status} color={STATUS_COLOR[f.status] || 'gray'} />
                {f.status === 'PENDING' && (
                  <button onClick={() => setSubmitModal(f.id)}
                    className="mt-3 w-full text-sm text-indigo-600 border border-indigo-200 rounded-lg py-2 hover:bg-indigo-50 transition-colors font-medium">
                    Submit Feedback
                  </button>
                )}
              </div>
            ))}
          </div>
        )
      )}

      {tab === 'cycles' && (
        cl ? <div className="flex justify-center py-10"><Spinner /></div> :
        cycles.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Users size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No feedback cycles created</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>{['Cycle Name', 'Year', 'Start Date', 'End Date', 'Status'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {cycles.map(c => (
                  <tr key={c.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-800">{c.name}</td>
                    <td className="px-4 py-3 text-slate-600">{c.cycleYear}</td>
                    <td className="px-4 py-3 text-slate-600">{c.startDate}</td>
                    <td className="px-4 py-3 text-slate-600">{c.endDate}</td>
                    <td className="px-4 py-3"><Badge label={c.status} color={c.status === 'ACTIVE' ? 'green' : 'gray'} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}

      {/* Create Cycle Modal */}
      <Modal open={cycleModal} onClose={() => { setCycleModal(false); reset(); }} title="Create Feedback Cycle" size="md">
        <form onSubmit={handleSubmit(d => createCycleMutation.mutate({ ...d, cycleYear: Number(d.cycleYear) }))} className="space-y-4">
          <Input label="Cycle Name" error={errors.name?.message} {...register('name', { required: 'Required' })} />
          <Input label="Year" type="number" defaultValue={new Date().getFullYear()} {...register('cycleYear', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Input label="Start Date" type="date" error={errors.startDate?.message} {...register('startDate', { required: 'Required' })} />
            <Input label="End Date" type="date" error={errors.endDate?.message} {...register('endDate', { required: 'Required' })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCycleModal(false); reset(); }}>Cancel</Button>
            <Button type="submit" disabled={createCycleMutation.isPending}>Create</Button>
          </div>
        </form>
      </Modal>

      {/* Submit Feedback Modal */}
      <Modal open={!!submitModal} onClose={() => { setSubmitModal(null); srReset(); }} title="Submit Feedback" size="md">
        <form onSubmit={srSubmit(d => submitFeedbackMutation.mutate({ id: submitModal, data: { ...d, rating: Number(d.rating) } }))} className="space-y-4">
          <Select label="Rating (1-5)" {...srReg('rating', { required: 'Required' })}>
            {[1,2,3,4,5].map(n => <option key={n} value={n}>{n} — {['','Poor','Below Average','Average','Good','Excellent'][n]}</option>)}
          </Select>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Strengths</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Key strengths..." {...srReg('strengths')} />
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Areas for Improvement</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Improvement areas..." {...srReg('improvements')} />
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Additional Comments</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...srReg('comments')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setSubmitModal(null); srReset(); }}>Cancel</Button>
            <Button type="submit" disabled={submitFeedbackMutation.isPending}>Submit</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
