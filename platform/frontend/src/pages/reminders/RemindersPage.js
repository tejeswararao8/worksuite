import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Bell, Trash2, CheckCircle2 } from 'lucide-react';
import { remindersApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

export default function RemindersPage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const ownerId = user?.id;
  const [createModal, setCreateModal] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ['reminders', ownerId],
    queryFn: () => remindersApi.listMine(ownerId, { page: 0, size: 50 }),
    enabled: !!ownerId,
  });

  const createMutation = useMutation({
    mutationFn: remindersApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['reminders'] }); toastSuccess('Reminder set'); setCreateModal(false); reset(); },
    onError: toastError,
  });

  const deleteMutation = useMutation({
    mutationFn: remindersApi.delete,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['reminders'] }); toastSuccess('Reminder deleted'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();

  const reminders = data?.data?.data?.content || data?.data?.data || [];
  const upcoming = reminders.filter((r) => !r.isSent);
  const sent = reminders.filter((r) => r.isSent);

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Reminders</h2>
          <p className="text-sm text-slate-500">Smart alerts and deadlines</p>
        </div>
        <Button onClick={() => setCreateModal(true)}><Plus size={16} /> Set Reminder</Button>
      </div>

      {isLoading ? (
        <div className="flex justify-center py-10"><Spinner /></div>
      ) : reminders.length === 0 ? (
        <div className="text-center py-16 text-slate-400">
          <Bell size={40} className="mx-auto mb-3 opacity-30" />
          <p className="text-sm">No reminders set</p>
        </div>
      ) : (
        <div className="space-y-6">
          {upcoming.length > 0 && (
            <div>
              <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3">Upcoming</p>
              <div className="space-y-3">
                {upcoming.map((r) => (
                  <div key={r.id} className="bg-white rounded-xl border border-slate-200 p-4 flex items-start justify-between">
                    <div className="flex items-start gap-3">
                      <div className="w-8 h-8 bg-indigo-100 rounded-lg flex items-center justify-center shrink-0">
                        <Bell size={16} className="text-indigo-600" />
                      </div>
                      <div>
                        <p className="font-semibold text-slate-800">{r.title}</p>
                        {r.description && <p className="text-sm text-slate-500 mt-0.5">{r.description}</p>}
                        <div className="flex items-center gap-3 mt-1">
                          <span className="text-xs text-slate-400">{r.remindAt?.replace('T', ' ').substring(0, 16)}</span>
                          {r.repeatType !== 'NONE' && <Badge label={r.repeatType} color="blue" />}
                          {r.referenceType && <Badge label={r.referenceType} color="gray" />}
                        </div>
                      </div>
                    </div>
                    <button onClick={() => deleteMutation.mutate(r.id)} className="text-slate-300 hover:text-red-500 transition-colors ml-3">
                      <Trash2 size={16} />
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
          {sent.length > 0 && (
            <div>
              <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3">Sent</p>
              <div className="space-y-2">
                {sent.map((r) => (
                  <div key={r.id} className="bg-slate-50 rounded-xl border border-slate-100 p-4 flex items-center justify-between opacity-60">
                    <div className="flex items-center gap-3">
                      <CheckCircle2 size={16} className="text-green-500 shrink-0" />
                      <div>
                        <p className="text-sm font-medium text-slate-600">{r.title}</p>
                        <p className="text-xs text-slate-400">{r.remindAt?.replace('T', ' ').substring(0, 16)}</p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}

      <Modal open={createModal} onClose={() => { setCreateModal(false); reset(); }} title="Set Reminder" size="md">
        <form onSubmit={handleSubmit((d) => createMutation.mutate({ ...d, ownerId }))} className="space-y-4">
          <Input label="Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={2} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...register('description')} />
          </div>
          <Input label="Remind At" type="datetime-local" error={errors.remindAt?.message}
            {...register('remindAt', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Select label="Repeat" {...register('repeatType')}>
              <option value="NONE">No Repeat</option>
              <option value="DAILY">Daily</option>
              <option value="WEEKLY">Weekly</option>
              <option value="MONTHLY">Monthly</option>
            </Select>
            <Select label="Reference Type" {...register('referenceType')}>
              <option value="">None</option>
              <option value="TASK">Task</option>
              <option value="TICKET">Ticket</option>
              <option value="LEAVE">Leave</option>
              <option value="APPRAISAL">Appraisal</option>
              <option value="CUSTOM">Custom</option>
            </Select>
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCreateModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Set Reminder</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
