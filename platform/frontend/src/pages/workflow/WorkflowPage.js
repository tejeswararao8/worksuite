import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm, useFieldArray } from 'react-hook-form';
import { Plus, Trash2, GitBranch, ChevronDown, ChevronUp, ArrowRight } from 'lucide-react';
import { workflowApi } from '../../api/services';
import { Button, Input, Select, Modal, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const ENTITY_TYPES = [
  { value: 'LEAVE_REQUEST',    label: 'Leave Request' },
  { value: 'EXPENSE',          label: 'Expense Claim' },
  { value: 'TIMESHEET',        label: 'Timesheet Approval' },
  { value: 'COMP_OFF',         label: 'Comp-Off Request' },
  { value: 'LEAVE_ENCASHMENT', label: 'Leave Encashment' },
  { value: 'TRANSFER',         label: 'Employee Transfer' },
  { value: 'PROMOTION',        label: 'Promotion' },
  { value: 'RECRUITMENT_HIRE', label: 'Recruitment Hire' },
];

const APPROVER_TYPES = [
  { value: 'SPECIFIC_USER',   label: 'Specific User' },
  { value: 'ROLE',            label: 'By Role' },
  { value: 'DIRECT_MANAGER',  label: 'Direct Manager' },
  { value: 'DEPARTMENT_HEAD', label: 'Department Head' },
  { value: 'HR_MANAGER',      label: 'HR Manager' },
];

const MODULE_MAP = {
  LEAVE_REQUEST: 'Leave', EXPENSE: 'Expense', TIMESHEET: 'Timesheet',
  COMP_OFF: 'Leave', LEAVE_ENCASHMENT: 'Leave', TRANSFER: 'HR',
  PROMOTION: 'HR', RECRUITMENT_HIRE: 'Recruitment',
};

function StepBadge({ order, name, approverType }) {
  return (
    <div className="flex items-center gap-2">
      <div className="w-7 h-7 rounded-full bg-indigo-100 text-indigo-700 text-xs font-bold flex items-center justify-center shrink-0">
        {order}
      </div>
      <div>
        <p className="text-sm font-medium text-slate-800">{name}</p>
        <p className="text-xs text-slate-500">{APPROVER_TYPES.find(a => a.value === approverType)?.label || approverType}</p>
      </div>
    </div>
  );
}

export default function WorkflowPage() {
  const qc = useQueryClient();
  const [modal, setModal] = useState(false);
  const [editId, setEditId] = useState(null);
  const [expanded, setExpanded] = useState({});

  const { data, isLoading } = useQuery({
    queryKey: ['workflow-definitions'],
    queryFn: workflowApi.listAll,
  });

  const { register, handleSubmit, control, reset, formState: { errors } } = useForm({
    defaultValues: { name: '', entityType: '', description: '', steps: [] },
  });

  const { fields, append, remove } = useFieldArray({ control, name: 'steps' });

  const createMutation = useMutation({
    mutationFn: workflowApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflow-definitions'] }); toastSuccess('Workflow created'); closeModal(); },
    onError: toastError,
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, data }) => workflowApi.update(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflow-definitions'] }); toastSuccess('Workflow updated'); closeModal(); },
    onError: toastError,
  });

  const deleteMutation = useMutation({
    mutationFn: workflowApi.delete,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflow-definitions'] }); toastSuccess('Workflow deleted'); },
    onError: toastError,
  });

  const definitions = data?.data?.data || [];

  const openCreate = () => {
    setEditId(null);
    reset({ name: '', entityType: '', description: '', steps: [] });
    setModal(true);
  };

  const openEdit = (def) => {
    setEditId(def.id);
    reset({
      name: def.name, entityType: def.entityType, description: def.description || '',
      steps: def.steps.map(s => ({
        stepName: s.stepName, approverType: s.approverType,
        approverRole: s.approverRole || '', isMandatory: s.isMandatory,
        timeoutHours: s.timeoutHours || '',
      })),
    });
    setModal(true);
  };

  const closeModal = () => { setModal(false); setEditId(null); reset(); };

  const onSubmit = (d) => {
    const payload = {
      ...d,
      module: MODULE_MAP[d.entityType] || 'HR',
      steps: d.steps.map((s, i) => ({ ...s, stepOrder: i + 1, isMandatory: s.isMandatory !== false })),
    };
    if (editId) updateMutation.mutate({ id: editId, data: payload });
    else createMutation.mutate(payload);
  };

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Workflow Engine</h2>
          <p className="text-sm text-slate-500">Configure multi-level approval chains per module</p>
        </div>
        <Button onClick={openCreate}><Plus size={16} /> New Workflow</Button>
      </div>

      {isLoading ? (
        <div className="flex justify-center py-16"><Spinner /></div>
      ) : definitions.length === 0 ? (
        <div className="text-center py-20 text-slate-400">
          <GitBranch size={48} className="mx-auto mb-4 opacity-20" />
          <p className="text-sm">No workflows configured yet</p>
          <p className="text-xs mt-1">Create approval chains for leave, expense, timesheet and more</p>
        </div>
      ) : (
        <div className="space-y-3">
          {definitions.map((def) => (
            <div key={def.id} className="bg-white rounded-xl border border-slate-200 overflow-hidden">
              <div className="flex items-center justify-between px-5 py-4">
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded-lg bg-indigo-50 flex items-center justify-center">
                    <GitBranch size={16} className="text-indigo-600" />
                  </div>
                  <div>
                    <p className="font-semibold text-slate-800">{def.name}</p>
                    <p className="text-xs text-slate-500">
                      {def.module} · {ENTITY_TYPES.find(e => e.value === def.entityType)?.label || def.entityType} · {def.steps?.length || 0} steps
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <Button size="sm" variant="secondary" onClick={() => openEdit(def)}>Edit</Button>
                  <Button size="sm" variant="danger" onClick={() => deleteMutation.mutate(def.id)}>Delete</Button>
                  <button onClick={() => setExpanded(p => ({ ...p, [def.id]: !p[def.id] }))}
                    className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-400">
                    {expanded[def.id] ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
                  </button>
                </div>
              </div>

              {expanded[def.id] && def.steps?.length > 0 && (
                <div className="px-5 pb-5 border-t border-slate-100 pt-4">
                  <div className="flex items-center gap-2 flex-wrap">
                    {def.steps.map((step, i) => (
                      <div key={step.id} className="flex items-center gap-2">
                        <StepBadge order={step.stepOrder} name={step.stepName} approverType={step.approverType} />
                        {i < def.steps.length - 1 && <ArrowRight size={14} className="text-slate-300" />}
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      <Modal open={modal} onClose={closeModal} title={editId ? 'Edit Workflow' : 'Create Workflow'} size="lg">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <Input label="Workflow Name" error={errors.name?.message}
              {...register('name', { required: 'Required' })} />
            <Select label="Entity Type" error={errors.entityType?.message}
              {...register('entityType', { required: 'Required' })}>
              <option value="">Select entity type</option>
              {ENTITY_TYPES.map(e => <option key={e.value} value={e.value}>{e.label}</option>)}
            </Select>
          </div>
          <Input label="Description (optional)" {...register('description')} />

          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <p className="text-sm font-semibold text-slate-700">Approval Steps</p>
              <Button type="button" size="sm" variant="secondary"
                onClick={() => append({ stepName: '', approverType: 'DIRECT_MANAGER', approverRole: '', isMandatory: true, timeoutHours: '' })}>
                <Plus size={14} /> Add Step
              </Button>
            </div>

            {fields.length === 0 && (
              <p className="text-xs text-slate-400 text-center py-4 border border-dashed border-slate-200 rounded-lg">
                No steps added. Click "Add Step" to build the approval chain.
              </p>
            )}

            {fields.map((field, index) => (
              <div key={field.id} className="border border-slate-200 rounded-lg p-4 space-y-3 bg-slate-50">
                <div className="flex items-center justify-between">
                  <span className="text-xs font-semibold text-slate-500 uppercase">Step {index + 1}</span>
                  <button type="button" onClick={() => remove(index)} className="text-red-400 hover:text-red-600">
                    <Trash2 size={14} />
                  </button>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <Input label="Step Name" placeholder="e.g. Manager Approval"
                    {...register(`steps.${index}.stepName`, { required: 'Required' })} />
                  <Select label="Approver Type" {...register(`steps.${index}.approverType`)}>
                    {APPROVER_TYPES.map(a => <option key={a.value} value={a.value}>{a.label}</option>)}
                  </Select>
                </div>
                <div className="grid grid-cols-2 gap-3">
                  <Input label="Role (if By Role)" placeholder="e.g. HR_MANAGER"
                    {...register(`steps.${index}.approverRole`)} />
                  <Input label="Timeout (hours)" type="number" placeholder="e.g. 48"
                    {...register(`steps.${index}.timeoutHours`, { valueAsNumber: true })} />
                </div>
              </div>
            ))}
          </div>

          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={closeModal}>Cancel</Button>
            <Button type="submit">{editId ? 'Update' : 'Create'} Workflow</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
