import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Target, ChevronDown, ChevronRight, TrendingUp } from 'lucide-react';
import { okrApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { ON_TRACK: 'green', AT_RISK: 'yellow', BEHIND: 'red', COMPLETED: 'indigo', CANCELLED: 'gray' };
const KR_COLOR     = { IN_PROGRESS: 'blue', COMPLETED: 'green', MISSED: 'red', CANCELLED: 'gray' };
const LEVEL_COLOR  = { COMPANY: 'indigo', DEPARTMENT: 'blue', TEAM: 'green', INDIVIDUAL: 'gray' };

function ProgressBar({ value }) {
  const pct = Math.min(Math.round(value || 0), 100);
  const color = pct >= 100 ? 'bg-green-500' : pct >= 60 ? 'bg-indigo-500' : pct >= 30 ? 'bg-yellow-500' : 'bg-red-400';
  return (
    <div className="w-full bg-slate-100 rounded-full h-2">
      <div className={`${color} h-2 rounded-full transition-all`} style={{ width: `${pct}%` }} />
    </div>
  );
}

function ObjectiveCard({ obj, onAddKR, onCheckIn }) {
  const [expanded, setExpanded] = useState(true);
  return (
    <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
      <div className="p-5">
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-start gap-3 min-w-0">
            <button onClick={() => setExpanded(!expanded)} className="mt-0.5 text-slate-400 hover:text-slate-600 shrink-0">
              {expanded ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
            </button>
            <div className="min-w-0">
              <p className="font-semibold text-slate-800">{obj.title}</p>
              <p className="text-xs text-slate-500 mt-0.5">Q{obj.cycleQuarter} {obj.cycleYear} · {obj.startDate} → {obj.endDate}</p>
            </div>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <Badge label={obj.level} color={LEVEL_COLOR[obj.level] || 'gray'} />
            <Badge label={obj.status} color={STATUS_COLOR[obj.status] || 'gray'} />
          </div>
        </div>
        <div className="mt-3 ml-7">
          <div className="flex justify-between text-xs text-slate-500 mb-1">
            <span>Overall Progress</span>
            <span className="font-semibold">{Math.round(obj.progress || 0)}%</span>
          </div>
          <ProgressBar value={obj.progress} />
        </div>
      </div>

      {expanded && (
        <div className="border-t border-slate-100 px-5 pb-4">
          <div className="flex items-center justify-between py-3">
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide">Key Results</p>
            <button onClick={() => onAddKR(obj.id)}
              className="flex items-center gap-1 text-xs text-indigo-600 hover:text-indigo-800 font-medium">
              <Plus size={12} /> Add KR
            </button>
          </div>
          {(!obj.keyResults || obj.keyResults.length === 0) ? (
            <p className="text-xs text-slate-400 py-2">No key results yet</p>
          ) : (
            <div className="space-y-3">
              {obj.keyResults.map(kr => {
                const pct = Math.min(Math.round(kr.progress || 0), 100);
                return (
                  <div key={kr.id} className="bg-slate-50 rounded-lg p-3">
                    <div className="flex items-start justify-between gap-2 mb-2">
                      <div className="min-w-0">
                        <p className="text-sm font-medium text-slate-700">{kr.title}</p>
                        <p className="text-xs text-slate-400 mt-0.5">
                          {kr.currentValue} / {kr.targetValue} {kr.unit || ''} · {kr.metricType}
                        </p>
                      </div>
                      <div className="flex items-center gap-2 shrink-0">
                        <span className="text-xs font-semibold text-slate-600">{pct}%</span>
                        <Badge label={kr.status} color={KR_COLOR[kr.status] || 'gray'} />
                      </div>
                    </div>
                    <ProgressBar value={kr.progress} />
                    {kr.status === 'IN_PROGRESS' && (
                      <button onClick={() => onCheckIn(kr)}
                        className="mt-2 text-xs text-indigo-600 hover:text-indigo-800 font-medium">
                        Check-in
                      </button>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}
    </div>
  );
}

export default function OkrPage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('my');
  const [objModal, setObjModal] = useState(false);
  const [krModal, setKrModal] = useState(null);
  const [checkInModal, setCheckInModal] = useState(null);

  const { data: myData, isLoading: ml } = useQuery({
    queryKey: ['okr-my', empId],
    queryFn: () => okrApi.listByOwner(empId),
    enabled: !!empId,
  });

  const { data: allData, isLoading: al } = useQuery({
    queryKey: ['okr-all'],
    queryFn: () => okrApi.list({ page: 0, size: 50 }),
  });

  const createObjMutation = useMutation({
    mutationFn: okrApi.createObjective,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['okr-my'] }); qc.invalidateQueries({ queryKey: ['okr-all'] }); toastSuccess('Objective created'); setObjModal(false); reset(); },
    onError: toastError,
  });

  const addKrMutation = useMutation({
    mutationFn: ({ objectiveId, data }) => okrApi.addKeyResult(objectiveId, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['okr-my'] }); qc.invalidateQueries({ queryKey: ['okr-all'] }); toastSuccess('Key result added'); setKrModal(null); krReset(); },
    onError: toastError,
  });

  const checkInMutation = useMutation({
    mutationFn: ({ keyResultId, data }) => okrApi.updateProgress(keyResultId, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['okr-my'] }); qc.invalidateQueries({ queryKey: ['okr-all'] }); toastSuccess('Progress updated'); setCheckInModal(null); ciReset(); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: krReg, handleSubmit: krSubmit, reset: krReset } = useForm();
  const { register: ciReg, handleSubmit: ciSubmit, reset: ciReset } = useForm();

  const myObjectives  = myData?.data?.data || [];
  const allObjectives = allData?.data?.data?.content || allData?.data?.data || [];
  const objectives    = tab === 'my' ? myObjectives : allObjectives;
  const isLoading     = tab === 'my' ? ml : al;

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">OKR</h2>
          <p className="text-sm text-slate-500">Objectives & Key Results</p>
        </div>
        <Button onClick={() => setObjModal(true)}><Plus size={16} /> New Objective</Button>
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'my', label: 'My OKRs' }, { key: 'all', label: 'All OKRs' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {isLoading ? <div className="flex justify-center py-10"><Spinner /></div> :
        objectives.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <Target size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No objectives found</p>
          </div>
        ) : (
          <div className="space-y-4">
            {objectives.map(obj => (
              <ObjectiveCard key={obj.id} obj={obj}
                onAddKR={(id) => setKrModal(id)}
                onCheckIn={(kr) => setCheckInModal(kr)} />
            ))}
          </div>
        )
      }

      {/* Create Objective Modal */}
      <Modal open={objModal} onClose={() => { setObjModal(false); reset(); }} title="Create Objective" size="md">
        <form onSubmit={handleSubmit(d => createObjMutation.mutate({ ...d, ownerId: empId, cycleYear: Number(d.cycleYear), cycleQuarter: Number(d.cycleQuarter) }))} className="space-y-4">
          <Input label="Objective Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...register('description')} />
          </div>
          <Select label="Level" {...register('level', { required: 'Required' })}>
            <option value="INDIVIDUAL">Individual</option>
            <option value="TEAM">Team</option>
            <option value="DEPARTMENT">Department</option>
            <option value="COMPANY">Company</option>
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Year" type="number" defaultValue={new Date().getFullYear()} {...register('cycleYear', { required: 'Required' })} />
            <Select label="Quarter" {...register('cycleQuarter', { required: 'Required' })}>
              <option value="1">Q1</option><option value="2">Q2</option>
              <option value="3">Q3</option><option value="4">Q4</option>
            </Select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Start Date" type="date" error={errors.startDate?.message} {...register('startDate', { required: 'Required' })} />
            <Input label="End Date" type="date" error={errors.endDate?.message} {...register('endDate', { required: 'Required' })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setObjModal(false); reset(); }}>Cancel</Button>
            <Button type="submit" disabled={createObjMutation.isPending}>Create</Button>
          </div>
        </form>
      </Modal>

      {/* Add Key Result Modal */}
      <Modal open={!!krModal} onClose={() => { setKrModal(null); krReset(); }} title="Add Key Result" size="md">
        <form onSubmit={krSubmit(d => addKrMutation.mutate({ objectiveId: krModal, data: { ...d, targetValue: Number(d.targetValue), startValue: Number(d.startValue || 0) } }))} className="space-y-4">
          <Input label="Key Result Title" {...krReg('title', { required: 'Required' })} />
          <Select label="Metric Type" {...krReg('metricType', { required: 'Required' })}>
            <option value="NUMERIC">Numeric</option>
            <option value="PERCENTAGE">Percentage</option>
            <option value="BOOLEAN">Boolean</option>
            <option value="CURRENCY">Currency</option>
          </Select>
          <div className="grid grid-cols-3 gap-4">
            <Input label="Start Value" type="number" defaultValue={0} {...krReg('startValue')} />
            <Input label="Target Value" type="number" {...krReg('targetValue', { required: 'Required' })} />
            <Input label="Unit" placeholder="%, $, hrs..." {...krReg('unit')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setKrModal(null); krReset(); }}>Cancel</Button>
            <Button type="submit" disabled={addKrMutation.isPending}>Add</Button>
          </div>
        </form>
      </Modal>

      {/* Check-in Modal */}
      <Modal open={!!checkInModal} onClose={() => { setCheckInModal(null); ciReset(); }} title="Progress Check-in" size="sm">
        {checkInModal && (
          <form onSubmit={ciSubmit(d => checkInMutation.mutate({ keyResultId: checkInModal.id, data: { currentValue: Number(d.currentValue) } }))} className="space-y-4">
            <div className="bg-slate-50 rounded-lg p-3 text-sm">
              <p className="font-medium text-slate-700">{checkInModal.title}</p>
              <p className="text-xs text-slate-500 mt-1">Current: {checkInModal.currentValue} / Target: {checkInModal.targetValue} {checkInModal.unit}</p>
            </div>
            <Input label="New Current Value" type="number" step="any"
              defaultValue={checkInModal.currentValue}
              {...ciReg('currentValue', { required: 'Required' })} />
            <div className="flex justify-end gap-3 pt-2">
              <Button type="button" variant="secondary" onClick={() => { setCheckInModal(null); ciReset(); }}>Cancel</Button>
              <Button type="submit" disabled={checkInMutation.isPending}>Update</Button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
