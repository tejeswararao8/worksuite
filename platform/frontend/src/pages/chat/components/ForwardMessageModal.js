import { useState, useCallback } from 'react';
import { X, Search, Send } from 'lucide-react';
import { useMutation } from '@tanstack/react-query';
import { chatApi } from '../../../api/services';
import toast from 'react-hot-toast';

export default function ForwardMessageModal({ message, conversations, onClose }) {
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState([]);

  const filtered = conversations.filter((c) =>
    c.name?.toLowerCase().includes(search.toLowerCase()) && c.id !== message.conversationId
  );

  const toggle = useCallback((id) =>
    setSelected((prev) => prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]),
  []);

  const forwardMutation = useMutation({
    mutationFn: () => chatApi.forwardMessage(message.id, { targetConversationIds: selected }),
    onSuccess: () => { toast.success(`Forwarded to ${selected.length} conversation(s)`); onClose(); },
    onError: () => toast.error('Forward failed'),
  });

  const handleSearchChange = useCallback((e) => setSearch(e.target.value), []);
  const handleForward = useCallback(() => forwardMutation.mutate(), [forwardMutation]);

  const handleToggle = useCallback((e) => {
    const id = e.currentTarget.dataset.id;
    toggle(id);
  }, [toggle]);

  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50">
      <div className="bg-white rounded-2xl shadow-2xl w-96 flex flex-col max-h-[70vh]">
        {/* Header */}
        <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100">
          <span className="font-semibold text-slate-800">Forward Message</span>
          <button onClick={onClose} className="p-1 rounded-lg hover:bg-slate-100 text-slate-500">
            <X size={16} />
          </button>
        </div>

        {/* Message preview */}
        <div className="px-4 py-2 bg-slate-50 border-b border-slate-100">
          <p className="text-xs text-slate-500 truncate">"{message.content}"</p>
        </div>

        {/* Search */}
        <div className="px-4 py-2 border-b border-slate-100">
          <div className="flex items-center gap-2 bg-slate-100 rounded-lg px-3 py-1.5">
            <Search size={13} className="text-slate-400" />
            <input
              value={search}
              onChange={handleSearchChange}
              placeholder="Search conversations..."
              className="bg-transparent text-sm outline-none w-full text-slate-700 placeholder-slate-400"
            />
          </div>
        </div>

        {/* List */}
        <div className="flex-1 overflow-y-auto py-1">
          {filtered.map((c) => (
            <button
              key={c.id}
              data-id={c.id}
              onClick={handleToggle}
              className={`flex items-center gap-3 w-full px-4 py-2.5 text-left transition-colors ${
                selected.includes(c.id) ? 'bg-indigo-50' : 'hover:bg-slate-50'
              }`}
            >
              <div className="w-8 h-8 rounded-full bg-indigo-200 flex items-center justify-center text-xs font-bold shrink-0">
                {c.name?.[0]?.toUpperCase()}
              </div>
              <span className="text-sm text-slate-700 flex-1 truncate">{c.name}</span>
              {selected.includes(c.id) && (
                <span className="w-4 h-4 rounded-full bg-indigo-600 flex items-center justify-center text-white text-xs">✓</span>
              )}
            </button>
          ))}
        </div>

        {/* Footer */}
        <div className="px-4 py-3 border-t border-slate-100 flex justify-end gap-2">
          <button onClick={onClose} className="px-4 py-2 text-sm text-slate-600 hover:bg-slate-100 rounded-lg">
            Cancel
          </button>
          <button
            onClick={handleForward}
            disabled={selected.length === 0 || forwardMutation.isPending}
            className="flex items-center gap-2 px-4 py-2 text-sm bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:opacity-40"
          >
            <Send size={14} /> Forward {selected.length > 0 && `(${selected.length})`}
          </button>
        </div>
      </div>
    </div>
  );
}
