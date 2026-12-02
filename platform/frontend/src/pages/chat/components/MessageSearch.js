import { useState } from 'react';
import { Search, X } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { chatApi } from '../../../api/services';
import { format } from 'date-fns';

export default function MessageSearch({ conversationId, onClose }) {
  const [query, setQuery] = useState('');
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');

  const { data: results = [], isFetching } = useQuery({
    queryKey: ['chat-search', conversationId, query, from, to],
    queryFn: () =>
      chatApi.searchMessages({ conversationId, q: query, from, to }).then((r) => r.data.data),
    enabled: query.length > 2,
  });

  return (
    <div className="w-72 border-l border-slate-200 bg-white flex flex-col shrink-0">
      <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100">
        <span className="font-semibold text-slate-800 text-sm">Search Messages</span>
        <button onClick={onClose}><X size={16} className="text-slate-400" /></button>
      </div>

      <div className="px-3 py-3 space-y-2 border-b border-slate-100">
        <div className="flex items-center gap-2 border border-slate-200 rounded-lg px-2 py-1.5">
          <Search size={14} className="text-slate-400" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search messages..."
            className="flex-1 text-sm outline-none"
            autoFocus
          />
        </div>
        <div className="flex gap-2">
          <input
            type="date"
            value={from}
            onChange={(e) => setFrom(e.target.value)}
            className="flex-1 border border-slate-200 rounded px-2 py-1 text-xs outline-none"
            placeholder="From"
          />
          <input
            type="date"
            value={to}
            onChange={(e) => setTo(e.target.value)}
            className="flex-1 border border-slate-200 rounded px-2 py-1 text-xs outline-none"
            placeholder="To"
          />
        </div>
      </div>

      <div className="flex-1 overflow-y-auto px-3 py-2 space-y-2">
        {isFetching && <p className="text-xs text-slate-400 text-center py-4">Searching...</p>}
        {!isFetching && query.length > 2 && results.length === 0 && (
          <p className="text-xs text-slate-400 text-center py-4">No results found</p>
        )}
        {results.map((msg) => (
          <div key={msg.id} className="bg-slate-50 rounded-lg px-3 py-2 border border-slate-100">
            <div className="flex items-center justify-between mb-0.5">
              <span className="text-xs font-medium text-indigo-600">{msg.senderName}</span>
              <span className="text-xs text-slate-400">{format(new Date(msg.createdAt), 'dd MMM HH:mm')}</span>
            </div>
            <p className="text-sm text-slate-700 line-clamp-2">{msg.content}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
