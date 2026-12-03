import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Target, TrendingUp, CheckCircle2, Clock } from 'lucide-react';
import { performanceApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { IN_PROGRESS: 'blue', COMPLETED: 'green', MISSED: 'red', CANCELLED: 'gray' };
const APPRAISAL_COLOR = { PENDING: 'yellow', SELF_REVIEW: 'blue', MANAGER_REVIEW: 'indigo', COMPLETED: 'green', CANCELLED: 'gray' };

export default function PerformancePage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('goals');
  const [goalModal, setGoalModal] = useState(false);
  const [selfReviewModal, setSelfReviewModal] = useState(null);

  const { data: goalsData, isLoading: gl } = useQuery({
    queryKey: ['goals', empId],
    queryFn: () => performanceApi.listGoals(empId, { page: 0, size: 50 }),
    enabled: !!empId,
  });

  const { data: appraisalsData, isLoading: al } = useQuery({
    queryKey: ['appraisals'],
    queryFn: () => performanceApi.listAppraisals({ page: 0, size: 50 }),
  });

  const createGoalMutation = useMutation({
    mutationFn: performanceApi.createGoal,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['goals'] }); toastSuccess('Goal created'); setGoalModal(false); reset(); },
    onError: toastError,
  });

  const updateProgressMutation = useMutation({
    mutationFn: ({ id, data }) => performanceApi.updateProgress(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['goals'] }); toastSuccess('Progress updated'); },
    onError: toastError,
  });

  const selfReviewMutation = useMutation({
    mutationFn: ({ id, data }) => performanceApi.selfReview(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['appraisals'] }); toastSuccess('Self review submitted'); setSelfReviewModal(null); srReset(); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: srReg, handleSubmit: srSubmit, reset: srReset } = useForm();

  const goals = goalsData?.data?.data?.content || goalsData?.data?.data || [];
  const appraisals = appraisalsData?.data?.data?.content || appraisalsData?.data?.data || [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Performance</h2>
          <p className="text-sm text-slate-500">Goals, KPIs and appraisal cycles</p>
        </div>
        {tab === 'goals' && (
          <Button onClick={() => setGoalModal(true)}><Plus size={16} /> Add Goal</Button>
        )}
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'goals', label: 'My Goals' }, { key: 'appraisals', label: 'Appraisals' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {tab === 'goals' && (
        gl ? <div className="flex justify-center py-10"><Spinner /></div> :
        goals.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Target size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No goals set yet</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {goals.map((goal) => {
              const pct = goal.targetValue > 0 ? Math.min(Math.round((goal.achievedValue || 0) / goal.targetValue * 100), 100) : 0;
              return (
                <div key={goal.id} className="bg-white rounded-xl border border-slate-200 p-5">
                  <div className="flex items-start justify-between mb-2">
                    <div>
                      <h3 className="font-semibold text-slate-800">{goal.title}</h3>
                      <p className="text-xs text-slate-500">{goal.category} · Q{goal.cycleQuarter} {goal.cycleYear}</p>
                    </div>
                    <Badge label={goal.status} color={STATUS_COLOR[goal.status] || 'gray'} />
                  </div>
                  {goal.targetValue && (
                    <div className="mt-3">
                      <div className="flex justify-between text-xs text-slate-500 mb-1">
                        <span>Progress: {goal.achievedValue || 0} / {goal.targetValue}</span>
                        <span>{pct}%</span>
                      </div>
                      <div className="w-full bg-slate-100 rounded-full h-2">
                        <div className="bg-indigo-500 h-2 rounded-full transition-all" style={{ width: `${pct}%` }} />
                      </div>
                    </div>
                  )}
                  <div className="flex items-center justify-between mt-3 text-xs text-slate-400">
                    <span>Due: {goal.dueDate}</span>
                    {goal.status === 'IN_PROGRESS' && (
                      <button onClick={() => updateProgressMutation.mutate({ id: goal.id, data: { achievedValue: (goal.achievedValue || 0) + 1 } })}
                        className="text-indigo-600 hover:text-indigo-800 font-medium">+1 Progress</button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )
      )}

      {tab === 'appraisals' && (
        al ? <div className="flex justify-center py-10"><Spinner /></div> :
        appraisals.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <TrendingUp size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No appraisals found</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>
                  {['Cycle', 'Year', 'Type', 'Period', 'Self Rating', 'Manager Rating', 'Final', 'Status', 'Actions'].map((h) => (
                    <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500 whitespace-nowrap">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {appraisals.map((a) => (
                  <tr key={a.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3 font-medium text-slate-800">{a.cycleName}</td>
                    <td className="px-4 py-3 text-slate-600">{a.cycleYear}</td>
                    <td className="px-4 py-3 text-slate-600">{a.cycleType}</td>
                    <td className="px-4 py-3 text-slate-500 text-xs">{a.reviewStartDate} → {a.reviewEndDate}</td>
                    <td className="px-4 py-3 text-slate-600">{a.selfRating ?? '—'}</td>
                    <td className="px-4 py-3 text-slate-600">{a.managerRating ?? '—'}</td>
                    <td className="px-4 py-3 font-semibold text-slate-800">{a.finalRating ?? '—'}</td>
                    <td className="px-4 py-3"><Badge label={a.status} color={APPRAISAL_COLOR[a.status] || 'gray'} /></td>
                    <td className="px-4 py-3">
                      {a.status === 'PENDING' && (
                        <button onClick={() => setSelfReviewModal(a.id)}
                          className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">Self Review</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}

      {/* Create Goal Modal */}
      <Modal open={goalModal} onClose={() => { setGoalModal(false); reset(); }} title="Create Goal" size="md">
        <form onSubmit={handleSubmit((d) => createGoalMutation.mutate({ ...d, employeeId: empId }))} className="space-y-4">
          <Input label="Goal Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Select label="Category" {...register('category')}>
              <option value="PERFORMANCE">Performance</option>
              <option value="LEARNING">Learning</option>
              <option value="BEHAVIOUR">Behaviour</option>
              <option value="BUSINESS">Business</option>
            </Select>
            <Input label="Target Value" type="number" {...register('targetValue', { valueAsNumber: true })} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Start Date" type="date" error={errors.startDate?.message} {...register('startDate', { required: 'Required' })} />
            <Input label="Due Date" type="date" error={errors.dueDate?.message} {...register('dueDate', { required: 'Required' })} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Year" type="number" defaultValue={new Date().getFullYear()} {...register('cycleYear', { required: 'Required', valueAsNumber: true })} />
            <Input label="Quarter" type="number" placeholder="1-4" {...register('cycleQuarter', { valueAsNumber: true })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setGoalModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Create Goal</Button>
          </div>
        </form>
      </Modal>

      {/* Self Review Modal */}
      <Modal open={!!selfReviewModal} onClose={() => { setSelfReviewModal(null); srReset(); }} title="Submit Self Review" size="sm">
        <form onSubmit={srSubmit((d) => selfReviewMutation.mutate({ id: selfReviewModal, data: d }))} className="space-y-4">
          <Input label="Self Rating (1-5)" type="number" step="0.1" min="1" max="5" {...srReg('selfRating', { required: 'Required', valueAsNumber: true })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Comments</label>
            <textarea rows={4} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Your self assessment..." {...srReg('selfComments')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setSelfReviewModal(null); srReset(); }}>Cancel</Button>
            <Button type="submit">Submit Review</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
