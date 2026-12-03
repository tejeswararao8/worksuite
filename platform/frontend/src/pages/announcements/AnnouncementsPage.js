import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Megaphone, Pin, Trash2 } from 'lucide-react';
import { announcementsApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const PRIORITY_COLOR = { NORMAL: 'gray', IMPORTANT: 'yellow', URGENT: 'red' };
const PRIORITY_BG = { NORMAL: 'bg-white', IMPORTANT: 'bg-yellow-50', URGENT: 'bg-red-50' };

export default function AnnouncementsPage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const [createModal, setCreateModal] = useState(false);

  const { data, isLoading } = useQuery({
    queryKey: ['announcements'],
    queryFn: () => announcementsApi.list({ page: 0, size: 50 }),
  });

  const createMutation = useMutation({
    mutationFn: announcementsApi.create,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['announcements'] }); toastSuccess('Announcement posted'); setCreateModal(false); reset(); },
    onError: toastError,
  });

  const deleteMutation = useMutation({
    mutationFn: announcementsApi.delete,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['announcements'] }); toastSuccess('Announcement deleted'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm({
    defaultValues: { audience: 'ALL', priority: 'NORMAL', isPinned: false },
  });

  const announcements = data?.data?.data?.content || data?.data?.data || [];
  const pinned = announcements.filter((a) => a.isPinned);
  const regular = announcements.filter((a) => !a.isPinned);

  const AnnouncementCard = ({ a }) => (
    <div className={`rounded-xl border border-slate-200 p-5 ${PRIORITY_BG[a.priority] || 'bg-white'}`}>
      <div className="flex items-start justify-between mb-2">
        <div className="flex items-center gap-2">
          {a.isPinned && <Pin size={14} className="text-indigo-500 shrink-0" />}
          <h3 className="font-semibold text-slate-800">{a.title}</h3>
        </div>
        <div className="flex items-center gap-2">
          <Badge label={a.priority} color={PRIORITY_COLOR[a.priority] || 'gray'} />
          <button onClick={() => deleteMutation.mutate(a.id)} className="text-slate-300 hover:text-red-500 transition-colors">
            <Trash2 size={14} />
          </button>
        </div>
      </div>
      <p className="text-sm text-slate-600 leading-relaxed">{a.content}</p>
      <div className="flex items-center justify-between mt-3 text-xs text-slate-400">
        <span>Audience: {a.audience}</span>
        <span>{a.publishDate}</span>
      </div>
    </div>
  );

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Announcements</h2>
          <p className="text-sm text-slate-500">Company-wide notice board</p>
        </div>
        <Button onClick={() => setCreateModal(true)}><Plus size={16} /> Post Announcement</Button>
      </div>

      {isLoading ? (
        <div className="flex justify-center py-10"><Spinner /></div>
      ) : announcements.length === 0 ? (
        <div className="text-center py-16 text-slate-400">
          <Megaphone size={40} className="mx-auto mb-3 opacity-30" />
          <p className="text-sm">No announcements yet</p>
        </div>
      ) : (
        <div className="space-y-6">
          {pinned.length > 0 && (
            <div>
              <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                <Pin size={12} /> Pinned
              </p>
              <div className="space-y-3">
                {pinned.map((a) => <AnnouncementCard key={a.id} a={a} />)}
              </div>
            </div>
          )}
          {regular.length > 0 && (
            <div>
              {pinned.length > 0 && <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3">Recent</p>}
              <div className="space-y-3">
                {regular.map((a) => <AnnouncementCard key={a.id} a={a} />)}
              </div>
            </div>
          )}
        </div>
      )}

      <Modal open={createModal} onClose={() => { setCreateModal(false); reset(); }} title="Post Announcement" size="md">
        <form onSubmit={handleSubmit((d) => createMutation.mutate({ ...d, authorId: user?.id, publishDate: d.publishDate || new Date().toISOString().substring(0, 10) }))} className="space-y-4">
          <Input label="Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Content</label>
            <textarea rows={4} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Announcement content..." {...register('content', { required: 'Required' })} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Select label="Audience" {...register('audience')}>
              <option value="ALL">All Employees</option>
              <option value="DEPARTMENT">Department</option>
              <option value="BRANCH">Branch</option>
            </Select>
            <Select label="Priority" {...register('priority')}>
              <option value="NORMAL">Normal</option>
              <option value="IMPORTANT">Important</option>
              <option value="URGENT">Urgent</option>
            </Select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Publish Date" type="date" defaultValue={new Date().toISOString().substring(0, 10)} {...register('publishDate')} />
            <Input label="Expiry Date" type="date" {...register('expiryDate')} />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-700 cursor-pointer">
            <input type="checkbox" className="rounded" {...register('isPinned')} />
            Pin this announcement
          </label>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCreateModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Post</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
