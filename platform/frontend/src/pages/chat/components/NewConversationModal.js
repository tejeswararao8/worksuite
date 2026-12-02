import { useState } from 'react';
import { X, Search } from 'lucide-react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi, employeeApi } from '../../../api/services';
import toast from 'react-hot-toast';

export default function NewConversationModal({ onClose }) {
  const qc = useQueryClient();
  const [tab, setTab] = useState('direct'); // direct | group | channel
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState([]);
  const [groupName, setGroupName] = useState('');
  const [channelName, setChannelName] = useState('');
  const [isPrivate, setIsPrivate] = useState(false);

  const { data: employees = [] } = useQuery({
    queryKey: ['employees-search', search],
    queryFn: () => employeeApi.search({ search, size: 20 }).then((r) => r.data.data?.content || []),
    enabled: search.length > 1,
  });

  const directMutation = useMutation({
    mutationFn: (userId) => chatApi.createDirect({ targetUserId: userId }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['conversations'] }); onClose(); },
    onError: () => toast.error('Failed to start conversation'),
  });

  const groupMutation = useMutation({
    mutationFn: () => chatApi.createGroup({ name: groupName, memberIds: selected.map((s) => s.id) }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['conversations'] }); onClose(); },
    onError: () => toast.error('Failed to create group'),
  });

  const channelMutation = useMutation({
    mutationFn: () => chatApi.createChannel({ name: channelName, isPrivate, memberIds: selected.map((s) => s.id) }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['conversations'] }); onClose(); },
    onError: () => toast.error('Failed to create channel'),
  });

  const toggleSelect = (emp) => {
    setSelected((prev) =>
      prev.find((s) => s.id === emp.id) ? prev.filter((s) => s.id !== emp.id) : [...prev, emp]
    );
  };

  const handleSubmit = () => {
    if (tab === 'direct' && selected.length === 1) directMutation.mutate(selected[0].id);
    else if (tab === 'group' && groupName && selected.length > 0) groupMutation.mutate();
    else if (tab === 'channel' && channelName) channelMutation.mutate();
  };

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div className="bg-white rounded-xl shadow-xl w-full max-w-md p-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-semibold text-slate-800 text-lg">New Conversation</h2>
          <button onClick={onClose} className="p-1 rounded hover:bg-slate-100"><X size={18} /></button>
        </div>

        {/* Tabs */}
        <div className="flex gap-1 bg-slate-100 rounded-lg p-1 mb-4">
          {['direct', 'group', 'channel'].map((t) => (
            <button
              key={t}
              onClick={() => { setTab(t); setSelected([]); }}
              className={`flex-1 py-1.5 rounded-md text-sm font-medium capitalize transition-colors ${
                tab === t ? 'bg-white shadow text-indigo-600' : 'text-slate-500 hover:text-slate-700'
              }`}
            >
              {t}
            </button>
          ))}
        </div>

        {/* Name fields */}
        {tab === 'group' && (
          <input
            value={groupName}
            onChange={(e) => setGroupName(e.target.value)}
            placeholder="Group name"
            className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm mb-3 outline-none focus:ring-2 focus:ring-indigo-400"
          />
        )}
        {tab === 'channel' && (
          <div className="mb-3 space-y-2">
            <input
              value={channelName}
              onChange={(e) => setChannelName(e.target.value)}
              placeholder="Channel name (e.g. retail-team)"
              className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-indigo-400"
            />
            <label className="flex items-center gap-2 text-sm text-slate-600 cursor-pointer">
              <input type="checkbox" checked={isPrivate} onChange={(e) => setIsPrivate(e.target.checked)} />
              Private channel
            </label>
          </div>
        )}

        {/* User search */}
        <div className="flex items-center gap-2 border border-slate-200 rounded-lg px-3 py-2 mb-2">
          <Search size={14} className="text-slate-400" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search employees..."
            className="flex-1 text-sm outline-none"
          />
        </div>

        {/* Selected chips */}
        {selected.length > 0 && (
          <div className="flex flex-wrap gap-1 mb-2">
            {selected.map((s) => (
              <span key={s.id} className="flex items-center gap-1 bg-indigo-100 text-indigo-700 text-xs px-2 py-0.5 rounded-full">
                {s.firstName} {s.lastName}
                <button onClick={() => toggleSelect(s)}><X size={10} /></button>
              </span>
            ))}
          </div>
        )}

        {/* Results */}
        <div className="max-h-40 overflow-y-auto space-y-1 mb-4">
          {employees.map((emp) => (
            <button
              key={emp.id}
              onClick={() => tab === 'direct' ? setSelected([emp]) : toggleSelect(emp)}
              className={`w-full flex items-center gap-2 px-2 py-1.5 rounded-lg text-sm text-left transition-colors ${
                selected.find((s) => s.id === emp.id) ? 'bg-indigo-50 text-indigo-700' : 'hover:bg-slate-50'
              }`}
            >
              <div className="w-7 h-7 rounded-full bg-indigo-200 flex items-center justify-center text-xs font-bold shrink-0">
                {emp.firstName?.[0]}
              </div>
              {emp.firstName} {emp.lastName}
              <span className="text-slate-400 text-xs ml-auto">{emp.email}</span>
            </button>
          ))}
        </div>

        <button
          onClick={handleSubmit}
          disabled={
            (tab === 'direct' && selected.length !== 1) ||
            (tab === 'group' && (!groupName || selected.length === 0)) ||
            (tab === 'channel' && !channelName)
          }
          className="w-full bg-indigo-600 text-white py-2 rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
        >
          {tab === 'direct' ? 'Start Chat' : tab === 'group' ? 'Create Group' : 'Create Channel'}
        </button>
      </div>
    </div>
  );
}
