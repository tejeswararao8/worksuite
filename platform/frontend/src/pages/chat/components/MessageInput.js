import { useState, useRef } from 'react';
import {
  Send, Paperclip, Smile, X, Bold, Italic, Code,
} from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../../../api/services';
import toast from 'react-hot-toast';

const QUICK_EMOJIS = ['😊', '👍', '❤️', '😂', '🙏', '🔥', '✅', '👀'];

export default function MessageInput({
  conversationId,
  replyTo,
  onClearReply,
  onSend,
  onKeyPress,
}) {
  const [text, setText] = useState('');
  const [showEmoji, setShowEmoji] = useState(false);
  const fileRef = useRef(null);
  const qc = useQueryClient();

  const uploadMutation = useMutation({
    mutationFn: (file) => {
      const form = new FormData();
      form.append('file', file);
      return chatApi.uploadFile(conversationId, form);
    },
    onSuccess: (res) => {
      const { fileId, type } = res.data.data;
      onSend({ conversationId, content: '', type, fileId, replyTo: replyTo?.id });
      onClearReply?.();
      qc.invalidateQueries({ queryKey: ['messages', conversationId] });
    },
    onError: () => toast.error('File upload failed'),
  });

  const handleSend = () => {
    const trimmed = text.trim();
    if (!trimmed) return;
    onSend({ conversationId, content: trimmed, type: 'TEXT', replyTo: replyTo?.id });
    setText('');
    onClearReply?.();
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  const insertFormat = (prefix, suffix = prefix) => {
    const ta = document.getElementById('msg-input');
    const start = ta.selectionStart;
    const end = ta.selectionEnd;
    const selected = text.slice(start, end);
    const newText = text.slice(0, start) + prefix + selected + suffix + text.slice(end);
    setText(newText);
    setTimeout(() => {
      ta.focus();
      ta.setSelectionRange(start + prefix.length, end + prefix.length);
    }, 0);
  };

  return (
    <div className="border-t border-slate-200 bg-white px-4 py-3">
      {/* Reply preview */}
      {replyTo && (
        <div className="flex items-center justify-between bg-indigo-50 border-l-4 border-indigo-400 px-3 py-1.5 rounded mb-2 text-sm">
          <span className="text-slate-600 truncate">↩ Replying to: <span className="font-medium">{replyTo.content}</span></span>
          <button onClick={onClearReply} className="ml-2 text-slate-400 hover:text-slate-600">
            <X size={14} />
          </button>
        </div>
      )}

      {/* Formatting toolbar */}
      <div className="flex items-center gap-1 mb-1.5">
        <ToolBtn icon={<Bold size={13} />} onClick={() => insertFormat('**')} title="Bold" />
        <ToolBtn icon={<Italic size={13} />} onClick={() => insertFormat('_')} title="Italic" />
        <ToolBtn icon={<Code size={13} />} onClick={() => insertFormat('`')} title="Code" />
      </div>

      {/* Input row */}
      <div className="flex items-end gap-2">
        {/* File attach */}
        <button
          onClick={() => fileRef.current?.click()}
          className="p-2 rounded-lg hover:bg-slate-100 text-slate-500 transition-colors shrink-0"
          title="Attach file"
        >
          <Paperclip size={18} />
        </button>
        <input
          ref={fileRef}
          type="file"
          className="hidden"
          accept=".pdf,.docx,.xlsx,.jpg,.jpeg,.png,.zip"
          onChange={(e) => {
            const file = e.target.files?.[0];
            if (file) {
              if (file.size > 25 * 1024 * 1024) { toast.error('Max file size is 25MB'); return; }
              uploadMutation.mutate(file);
            }
            e.target.value = '';
          }}
        />

        {/* Textarea */}
        <textarea
          id="msg-input"
          value={text}
          onChange={(e) => { setText(e.target.value); onKeyPress?.(); }}
          onKeyDown={handleKeyDown}
          placeholder="Type a message... (Shift+Enter for new line)"
          rows={1}
          className="flex-1 resize-none border border-slate-200 rounded-xl px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-indigo-400 max-h-32 overflow-y-auto"
          style={{ minHeight: '40px' }}
        />

        {/* Emoji */}
        <div className="relative shrink-0">
          <button
            onClick={() => setShowEmoji(!showEmoji)}
            className="p-2 rounded-lg hover:bg-slate-100 text-slate-500 transition-colors"
          >
            <Smile size={18} />
          </button>
          {showEmoji && (
            <div className="absolute bottom-12 right-0 bg-white shadow-xl rounded-xl p-3 border border-slate-100 z-10">
              <div className="grid grid-cols-4 gap-1">
                {QUICK_EMOJIS.map((e) => (
                  <button
                    key={e}
                    onClick={() => { setText((t) => t + e); setShowEmoji(false); }}
                    className="text-xl hover:scale-125 transition-transform p-1"
                  >
                    {e}
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Send */}
        <button
          onClick={handleSend}
          disabled={!text.trim() && !uploadMutation.isPending}
          className="p-2 bg-indigo-600 text-white rounded-xl hover:bg-indigo-700 disabled:opacity-40 disabled:cursor-not-allowed transition-colors shrink-0"
        >
          <Send size={18} />
        </button>
      </div>
    </div>
  );
}

function ToolBtn({ icon, onClick, title }) {
  return (
    <button
      onClick={onClick}
      title={title}
      className="p-1 rounded hover:bg-slate-100 text-slate-500 transition-colors"
    >
      {icon}
    </button>
  );
}
