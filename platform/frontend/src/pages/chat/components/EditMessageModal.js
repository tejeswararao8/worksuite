import { useState } from 'react';
import { X, Check } from 'lucide-react';

export default function EditMessageModal({ message, onSave, onClose }) {
  const [content, setContent] = useState(message.content);

  const handleSave = () => {
    if (content.trim() && content !== message.content) {
      onSave({ messageId: message.id, content: content.trim() });
    }
    onClose();
  };

  return (
    <div className="fixed inset-0 bg-black/30 flex items-center justify-center z-50">
      <div className="bg-white rounded-xl shadow-xl w-full max-w-md p-5">
        <div className="flex items-center justify-between mb-3">
          <span className="font-semibold text-slate-800">Edit Message</span>
          <button onClick={onClose}><X size={16} className="text-slate-400" /></button>
        </div>
        <textarea
          value={content}
          onChange={(e) => setContent(e.target.value)}
          rows={3}
          className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-indigo-400 resize-none"
          autoFocus
        />
        <div className="flex justify-end gap-2 mt-3">
          <button onClick={onClose} className="px-4 py-1.5 text-sm text-slate-600 hover:bg-slate-100 rounded-lg">Cancel</button>
          <button
            onClick={handleSave}
            disabled={!content.trim()}
            className="px-4 py-1.5 text-sm bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:opacity-40 flex items-center gap-1"
          >
            <Check size={14} /> Save
          </button>
        </div>
      </div>
    </div>
  );
}
