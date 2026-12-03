import { X, Bookmark, ExternalLink } from 'lucide-react';
import { format } from 'date-fns';

export default function SavedMessagesPanel({ savedMessages, onUnsave, onClose }) {
  return (
    <aside className="w-80 flex flex-col bg-white border-l border-slate-200 shrink-0">
      {/* Header */}
      <div className="flex items-center justify-between px-4 py-3 border-b border-slate-200">
        <div className="flex items-center gap-2">
          <Bookmark size={16} className="text-indigo-500" />
          <span className="font-semibold text-slate-800 text-sm">Saved Messages</span>
        </div>
        <button onClick={onClose} className="p-1 rounded-lg hover:bg-slate-100 text-slate-500">
          <X size={16} />
        </button>
      </div>

      {/* List */}
      <div className="flex-1 overflow-y-auto py-2">
        {savedMessages.length === 0 ? (
          <div className="flex flex-col items-center justify-center h-full text-center px-6 py-12">
            <Bookmark size={32} className="text-slate-300 mb-3" />
            <p className="text-sm text-slate-400">No saved messages yet.</p>
            <p className="text-xs text-slate-300 mt-1">Hover a message and click Save to bookmark it.</p>
          </div>
        ) : (
          savedMessages.map((s) => (
            <div key={s.id} className="px-4 py-3 border-b border-slate-100 hover:bg-slate-50 group">
              <div className="flex items-start justify-between gap-2">
                <div className="flex-1 min-w-0">
                  <p className="text-xs font-medium text-indigo-600 mb-0.5">{s.senderName}</p>
                  <p className="text-sm text-slate-700 line-clamp-3">{s.content || '📎 File'}</p>
                  <p className="text-xs text-slate-400 mt-1">
                    {s.savedAt ? format(new Date(s.savedAt), 'MMM d, HH:mm') : ''}
                  </p>
                </div>
                <button
                  onClick={() => onUnsave(s.messageId)}
                  className="opacity-0 group-hover:opacity-100 p-1 rounded hover:bg-red-50 text-slate-400 hover:text-red-500 transition-all shrink-0"
                  title="Remove bookmark"
                >
                  <X size={14} />
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </aside>
  );
}
