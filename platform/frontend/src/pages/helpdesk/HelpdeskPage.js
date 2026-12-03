import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Headphones, MessageSquare, ChevronRight } from 'lucide-react';
import { helpdeskApi } from '../../api/services';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { OPEN: 'blue', IN_PROGRESS: 'yellow', PENDING: 'indigo', RESOLVED: 'green', CLOSED: 'gray' };
const PRIORITY_COLOR = { LOW: 'gray', MEDIUM: 'blue', HIGH: 'yellow', URGENT: 'red' };

export default function HelpdeskPage() {
  const qc = useQueryClient();
  const [tab, setTab] = useState('all');
  const [createModal, setCreateModal] = useState(false);
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [resolveModal, setResolveModal] = useState(null);
  const [comment, setComment] = useState('');

  const { data: ticketsData, isLoading } = useQuery({
    queryKey: ['tickets', tab],
    queryFn: () => tab === 'my' ? helpdeskApi.myTickets({ page: 0, size: 50 }) : helpdeskApi.listTickets({ page: 0, size: 50 }),
  });

  const { data: commentsData } = useQuery({
    queryKey: ['ticket-comments', selectedTicket?.id],
    queryFn: () => helpdeskApi.listComments(selectedTicket.id),
    enabled: !!selectedTicket,
  });

  const createMutation = useMutation({
    mutationFn: helpdeskApi.createTicket,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['tickets'] }); toastSuccess('Ticket raised'); setCreateModal(false); reset(); },
    onError: toastError,
  });

  const resolveMutation = useMutation({
    mutationFn: ({ id, data }) => helpdeskApi.resolveTicket(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['tickets'] }); toastSuccess('Ticket resolved'); setResolveModal(null); rReset(); },
    onError: toastError,
  });

  const closeMutation = useMutation({
    mutationFn: helpdeskApi.closeTicket,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['tickets'] }); toastSuccess('Ticket closed'); },
    onError: toastError,
  });

  const commentMutation = useMutation({
    mutationFn: helpdeskApi.addComment,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['ticket-comments'] }); setComment(''); toastSuccess('Comment added'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: rReg, handleSubmit: rSubmit, reset: rReset } = useForm();

  const tickets = ticketsData?.data?.data?.content || ticketsData?.data?.data || [];
  const comments = commentsData?.data?.data || [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Help Desk</h2>
          <p className="text-sm text-slate-500">Support tickets and issue tracking</p>
        </div>
        <Button onClick={() => setCreateModal(true)}><Plus size={16} /> Raise Ticket</Button>
      </div>

      <div className="flex border-b border-slate-200">
        {[{ key: 'all', label: 'All Tickets' }, { key: 'my', label: 'My Tickets' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        {/* Ticket List */}
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 overflow-hidden">
          {isLoading ? (
            <div className="flex justify-center py-10"><Spinner /></div>
          ) : tickets.length === 0 ? (
            <div className="text-center py-16 text-slate-400">
              <Headphones size={40} className="mx-auto mb-3 opacity-30" />
              <p className="text-sm">No tickets found</p>
            </div>
          ) : (
            <div className="divide-y divide-slate-100">
              {tickets.map((t) => (
                <div key={t.id} onClick={() => setSelectedTicket(t)}
                  className={`p-4 hover:bg-slate-50 cursor-pointer transition-colors ${selectedTicket?.id === t.id ? 'bg-indigo-50 border-l-2 border-indigo-500' : ''}`}>
                  <div className="flex items-start justify-between">
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 mb-1">
                        <span className="text-xs font-mono text-slate-400">{t.ticketNumber}</span>
                        <Badge label={t.priority} color={PRIORITY_COLOR[t.priority] || 'gray'} />
                      </div>
                      <p className="text-sm font-semibold text-slate-800 truncate">{t.subject}</p>
                      <p className="text-xs text-slate-500 mt-0.5">{t.category}</p>
                    </div>
                    <div className="flex flex-col items-end gap-1 ml-3">
                      <Badge label={t.status} color={STATUS_COLOR[t.status] || 'gray'} />
                      <span className="text-xs text-slate-400">{t.createdAt?.substring(0, 10)}</span>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Ticket Detail */}
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          {!selectedTicket ? (
            <div className="text-center py-10 text-slate-400">
              <MessageSquare size={32} className="mx-auto mb-2 opacity-30" />
              <p className="text-sm">Select a ticket to view details</p>
            </div>
          ) : (
            <div className="space-y-4">
              <div>
                <span className="text-xs font-mono text-slate-400">{selectedTicket.ticketNumber}</span>
                <h3 className="font-semibold text-slate-800 mt-1">{selectedTicket.subject}</h3>
                <p className="text-sm text-slate-500 mt-1">{selectedTicket.description}</p>
              </div>
              <div className="flex gap-2 flex-wrap">
                <Badge label={selectedTicket.status} color={STATUS_COLOR[selectedTicket.status] || 'gray'} />
                <Badge label={selectedTicket.priority} color={PRIORITY_COLOR[selectedTicket.priority] || 'gray'} />
                <Badge label={selectedTicket.category} color="gray" />
              </div>
              <div className="flex gap-2">
                {selectedTicket.status === 'IN_PROGRESS' && (
                  <Button size="sm" onClick={() => setResolveModal(selectedTicket.id)}>Resolve</Button>
                )}
                {selectedTicket.status === 'RESOLVED' && (
                  <Button size="sm" variant="secondary" onClick={() => closeMutation.mutate(selectedTicket.id)}>Close</Button>
                )}
              </div>
              {/* Comments */}
              <div className="border-t border-slate-100 pt-4">
                <p className="text-xs font-semibold text-slate-600 mb-3">Comments</p>
                <div className="space-y-3 max-h-48 overflow-y-auto">
                  {comments.map((c) => (
                    <div key={c.id} className="bg-slate-50 rounded-lg p-3">
                      <p className="text-xs text-slate-500 mb-1">{c.createdAt?.substring(0, 16)}</p>
                      <p className="text-sm text-slate-700">{c.content}</p>
                    </div>
                  ))}
                </div>
                <div className="flex gap-2 mt-3">
                  <input value={comment} onChange={(e) => setComment(e.target.value)}
                    placeholder="Add a comment..."
                    className="flex-1 border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
                  <Button size="sm" onClick={() => comment && commentMutation.mutate({ ticketId: selectedTicket.id, content: comment, isInternal: false })}>
                    Send
                  </Button>
                </div>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Create Ticket Modal */}
      <Modal open={createModal} onClose={() => { setCreateModal(false); reset(); }} title="Raise Support Ticket" size="md">
        <form onSubmit={handleSubmit((d) => createMutation.mutate(d))} className="space-y-4">
          <Input label="Subject" error={errors.subject?.message} {...register('subject', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Select label="Category" error={errors.category?.message} {...register('category', { required: 'Required' })}>
              <option value="">Select category</option>
              <option value="IT">IT</option>
              <option value="HR">HR</option>
              <option value="ADMIN">Admin</option>
              <option value="PAYROLL">Payroll</option>
              <option value="FACILITIES">Facilities</option>
              <option value="OTHER">Other</option>
            </Select>
            <Select label="Priority" {...register('priority')}>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="URGENT">Urgent</option>
            </Select>
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={4} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="Describe your issue..." {...register('description')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCreateModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Raise Ticket</Button>
          </div>
        </form>
      </Modal>

      {/* Resolve Modal */}
      <Modal open={!!resolveModal} onClose={() => { setResolveModal(null); rReset(); }} title="Resolve Ticket" size="sm">
        <form onSubmit={rSubmit((d) => resolveMutation.mutate({ id: resolveModal, data: d }))} className="space-y-4">
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Resolution Notes</label>
            <textarea rows={4} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              placeholder="How was this resolved?" {...rReg('resolutionNotes', { required: 'Required' })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setResolveModal(null); rReset(); }}>Cancel</Button>
            <Button type="submit">Mark Resolved</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
