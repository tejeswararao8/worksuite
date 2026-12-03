import { useState, useRef, useCallback } from 'react';
import {
  Send, Paperclip, Smile, X, Bold, Italic, Code, AtSign, Clock,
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
  members = [],
}) {
  const [text, setText] = useState('');
  const [showEmoji, setShowEmoji] = useState(false);
  const [mentionQuery, setMentionQuery] = useState(null);
  const [mentionIndex, setMentionIndex] = useState(0);
  const [showSchedule, setShowSchedule] = useState(false);
  const [scheduleAt, setScheduleAt] = useState('');
  const fileRef = useRef(null);
  const qc = useQueryClient();

  const filteredMembers = mentionQuery !== null
    ? members.filter((m) => m.name?.toLowerCase().includes(mentionQuery.toLowerCase())).slice(0, 6)
    : [];

  const insertMention = useCallback((member) => {
    const atIdx = text.lastIndexOf('@');
    const before = text.slice(0, atIdx);
    const after = text.slice(atIdx + 1 + (mentionQuery?.length || 0));
    setText(`${before}@${member.userId} ${after}`);
    setMentionQuery(null);
  }, [text, mentionQuery]);

  const appendEmoji = useCallback((e) => {
    setText((t) => t + e);
    setShowEmoji(false);
  }, []);

  const handleMentionClick = useCallback((e) => {
    const userId = e.currentTarget.dataset.userid;
    const member = members.find((m) => m.userId === userId);
    if (member) insertMention(member);
  }, [members, insertMention]);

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

  const triggerMention = useCallback(() => {
    setText((t) => (t.endsWith('@') ? t : t + '@'));
    setMentionQuery('');
    setMentionIndex(0);
  }, []);

  const handleFileChange = useCallback((e) => {
    const file = e.target.files?.[0];
    if (file) {
      if (file.size > 25 * 1024 * 1024) { toast.error('Max file size is 25MB'); return; }
      uploadMutation.mutate(file);
    }
    e.target.value = '';
  }, [uploadMutation]);

  const handleAttachClick = useCallback(() => fileRef.current?.click(), []);
  const toggleEmoji = useCallback(() => setShowEmoji((s) => !s), []);

  const handleTextChange = (e) => {
    const val = e.target.value;
    setText(val);
    onKeyPress?.();

    // Detect @mention trigger
    const cursor = e.target.selectionStart;
    const textUpToCursor = val.slice(0, cursor);
    const atMatch = textUpToCursor.match(/@([\w ]*)$/);
    if (atMatch) {
      setMentionQuery(atMatch[1]);
      setMentionIndex(0);
    } else {
      setMentionQuery(null);
    }
  };

  const handleKeyDown = (e) => {
    if (filteredMembers.length > 0) {
      if (e.key === 'ArrowDown') { e.preventDefault(); setMentionIndex((i) => Math.min(i + 1, filteredMembers.length - 1)); return; }
      if (e.key === 'ArrowUp')   { e.preventDefault(); setMentionIndex((i) => Math.max(i - 1, 0)); return; }
      if (e.key === 'Enter' || e.key === 'Tab') { e.preventDefault(); insertMention(filteredMembers[mentionIndex]); return; }
      if (e.key === 'Escape') { setMentionQuery(null); return; }
    }
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  const handleSend = (scheduledAt = null) => {
    const trimmed = text.trim();
    if (!trimmed) return;
    onSend({ conversationId, content: trimmed, type: 'TEXT', replyTo: replyTo?.id, scheduledAt });
    setText('');
    setScheduleAt('');
    setShowSchedule(false);
    onClearReply?.();
  };

  const handleScheduleSend = useCallback(() => {
    if (!scheduleAt) { toast.error('Pick a date and time'); return; }
    const dt = new Date(scheduleAt);
    if (dt <= new Date()) { toast.error('Scheduled time must be in the future'); return; }
    handleSend(dt.toISOString());
  }, [scheduleAt, text]);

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
        <ToolBtn icon={<AtSign size={13} />} onClick={triggerMention} title="Mention" />
        <ToolBtn icon={<Clock size={13} />} onClick={() => setShowSchedule((s) => !s)} title="Send later" />
      </div>

      {/* Schedule picker */}
      {showSchedule && (
        <div className="flex items-center gap-2 mb-2 bg-indigo-50 border border-indigo-200 rounded-lg px-3 py-2">
          <Clock size={14} className="text-indigo-500 shrink-0" />
          <input
            type="datetime-local"
            value={scheduleAt}
            onChange={(e) => setScheduleAt(e.target.value)}
            min={new Date(Date.now() + 60000).toISOString().slice(0, 16)}
            className="text-sm border border-indigo-200 rounded-lg px-2 py-1 outline-none focus:ring-2 focus:ring-indigo-400 bg-white"
          />
          <button
            onClick={handleScheduleSend}
            disabled={!text.trim()}
            className="text-xs bg-indigo-600 text-white px-3 py-1 rounded-lg hover:bg-indigo-700 disabled:opacity-40"
          >
            Schedule
          </button>
          <button onClick={() => setShowSchedule(false)} className="text-slate-400 hover:text-slate-600">
            <X size={13} />
          </button>
        </div>
      )}

      {/* @mention autocomplete */}
      {filteredMembers.length > 0 && (
        <div className="bg-white border border-slate-200 rounded-xl shadow-lg mb-2 overflow-hidden">
          {filteredMembers.map((m, i) => (
            <button
              key={m.userId}
              data-userid={m.userId}
              onClick={handleMentionClick}
              className={`flex items-center gap-2 w-full px-3 py-2 text-sm text-left transition-colors ${
                i === mentionIndex ? 'bg-indigo-50 text-indigo-700' : 'hover:bg-slate-50 text-slate-700'
              }`}
            >
              <div className="w-6 h-6 rounded-full bg-indigo-200 flex items-center justify-center text-xs font-bold shrink-0">
                {m.name?.[0]?.toUpperCase()}
              </div>
              {m.name}
            </button>
          ))}
        </div>
      )}

      {/* Input row */}
      <div className="flex items-end gap-2">
        {/* File attach */}
        <button
          onClick={handleAttachClick}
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
          onChange={handleFileChange}
        />

        {/* Textarea */}
        <textarea
          id="msg-input"
          value={text}
          onChange={handleTextChange}
          onKeyDown={handleKeyDown}
          placeholder="Type a message... (@ to mention, Shift+Enter for new line)"
          rows={1}
          className="flex-1 resize-none border border-slate-200 rounded-xl px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-indigo-400 max-h-32 overflow-y-auto"
          style={{ minHeight: '40px' }}
        />

        {/* Emoji */}
        <div className="relative shrink-0">
          <button
            onClick={toggleEmoji}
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
                    onClick={() => appendEmoji(e)}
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
