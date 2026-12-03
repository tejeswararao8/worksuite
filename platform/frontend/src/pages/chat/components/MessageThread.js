import { useEffect } from 'react';
import { format, isToday, isYesterday, isSameDay } from 'date-fns';
import MessageBubble from './MessageBubble';

export default function MessageThread({
  messages,
  loading,
  typingUsers,
  conversationId,
  messagesEndRef,
  onReact,
  onReply,
  onEdit,
  onDelete,
  onPin,
  onForward,
  onSave,
  onUnsave,
  savedMessageIds = new Set(),
}) {
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, messagesEndRef]);

  const typingList = typingUsers[conversationId] || [];

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center">
        <div className="w-6 h-6 border-2 border-indigo-400 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  return (
    <div className="flex-1 overflow-y-auto px-4 py-4 space-y-0.5">
      {messages.map((msg, idx) => {
        const prev = messages[idx - 1];
        const showDate = !prev || !isSameDay(new Date(msg.createdAt), new Date(prev.createdAt));

        return (
          <div key={msg.id}>
            {showDate && <DateSeparator date={new Date(msg.createdAt)} />}
            <MessageBubble
              message={msg}
              onReact={onReact}
              onReply={onReply}
              onEdit={onEdit}
              onDelete={onDelete}
              onPin={onPin}
              onForward={onForward}
              onSave={onSave}
              onUnsave={onUnsave}
              isSaved={savedMessageIds.has(msg.id)}
            />
          </div>
        );
      })}

      {/* Typing indicator */}
      {typingList.length > 0 && (
        <div className="flex items-center gap-2 px-2 py-1">
          <div className="flex gap-0.5">
            <span className="w-2 h-2 bg-slate-400 rounded-full animate-bounce" style={{ animationDelay: '0ms' }} />
            <span className="w-2 h-2 bg-slate-400 rounded-full animate-bounce" style={{ animationDelay: '150ms' }} />
            <span className="w-2 h-2 bg-slate-400 rounded-full animate-bounce" style={{ animationDelay: '300ms' }} />
          </div>
          <span className="text-xs text-slate-400">
            {typingList.length === 1
              ? 'Someone is typing...'
              : `${typingList.length} people are typing...`}
          </span>
        </div>
      )}

      <div ref={messagesEndRef} />
    </div>
  );
}

function DateSeparator({ date }) {
  const label = isToday(date)
    ? 'Today'
    : isYesterday(date)
    ? 'Yesterday'
    : format(date, 'MMMM d, yyyy');

  return (
    <div className="flex items-center gap-3 my-4">
      <div className="flex-1 h-px bg-slate-200" />
      <span className="text-xs text-slate-400 font-medium px-2">{label}</span>
      <div className="flex-1 h-px bg-slate-200" />
    </div>
  );
}
