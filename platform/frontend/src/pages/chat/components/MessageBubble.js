import { useState, useRef } from 'react';
import { format } from 'date-fns';
import {
  Check, CheckCheck, Clock, MoreVertical,
  Reply, Edit2, Trash2, Pin, Forward, Copy, Bookmark, BookmarkCheck,
} from 'lucide-react';
import { useAuth } from '../../../context/AuthContext';

const QUICK_REACTIONS = ['👍', '❤️', '😂', '😮', '👏', '😢'];

const EMOJI_CATEGORIES = [
  { label: 'People', emojis: ['😀','😂','😍','🥰','😎','🤔','😅','😭','😡','🥳','😴','🤯','😇','🤩','😬','🙄','😤','🤗','😏','😶'] },
  { label: 'Gestures', emojis: ['👍','👎','👏','🙌','🤝','🤜','✌️','🤞','👌','🤌','🫶','💪','🙏','👋','🤙','☝️','👆','👇','👈','👉'] },
  { label: 'Hearts', emojis: ['❤️','🧡','💛','💚','💙','💜','🖤','🤍','🤎','💔','❤️‍🔥','💕','💞','💓','💗','💖','💘','💝','💟','♥️'] },
  { label: 'Nature', emojis: ['🐶','🐱','🐭','🐹','🐰','🦊','🐻','🐼','🐨','🐯','🦁','🐮','🐷','🐸','🐵','🐔','🐧','🐦','🦆','🦅'] },
  { label: 'Food', emojis: ['🍎','🍊','🍋','🍇','🍓','🍔','🍕','🌮','🍜','🍣','🍦','🎂','☕','🧃','🍺','🥂','🍷','🧋','🥤','🍵'] },
  { label: 'Objects', emojis: ['🎉','🎊','🎁','🏆','🥇','🎯','🔥','⚡','✨','💫','🌟','⭐','🌈','☀️','🌙','❄️','💎','🔑','📱','💻'] },
  { label: 'Symbols', emojis: ['✅','❌','⚠️','💯','🔴','🟡','🟢','🔵','⬆️','⬇️','➡️','⬅️','🔄','💬','📢','🔔','🔕','❓','❗','💡'] },
];

const STATUS_ICON = {
  SENDING:   <Clock size={12} className="text-slate-400" />,
  SENT:      <Check size={12} className="text-slate-400" />,
  DELIVERED: <CheckCheck size={12} className="text-slate-400" />,
  READ:      <CheckCheck size={12} className="text-blue-500" />,
};

export default function MessageBubble({
  message,
  onReact,
  onReply,
  onEdit,
  onDelete,
  onPin,
  onForward,
  onSave,
  onUnsave,
  isSaved,
}) {
  const { user } = useAuth();
  const isMine = message.senderId === user?.userId;
  const [showMenu, setShowMenu] = useState(false);
  const [showEmoji, setShowEmoji] = useState(false);
  const [emojiTab, setEmojiTab] = useState(0);
  const menuRef = useRef(null);

  const handleCopy = () => {
    navigator.clipboard.writeText(message.content);
    setShowMenu(false);
  };

  return (
    <div className={`group flex items-end gap-2 mb-1 ${isMine ? 'flex-row-reverse' : 'flex-row'}`}>
      {/* Avatar */}
      {!isMine && (
        <div className="w-7 h-7 rounded-full bg-indigo-200 flex items-center justify-center text-xs font-bold shrink-0 mb-1">
          {message.senderName?.[0]?.toUpperCase() || '?'}
        </div>
      )}

      <div className={`max-w-[70%] flex flex-col ${isMine ? 'items-end' : 'items-start'}`}>
        {/* Sender name (group/channel) */}
        {!isMine && message.senderName && (
          <span className="text-xs text-indigo-500 font-medium mb-0.5 px-1">{message.senderName}</span>
        )}

        {/* Reply preview */}
        {message.replyTo && (
          <div className={`text-xs px-2 py-1 rounded-t-lg border-l-2 border-indigo-400 bg-slate-100 text-slate-500 mb-0.5 max-w-full truncate ${isMine ? 'self-end' : 'self-start'}`}>
            ↩ {message.replyTo.content}
          </div>
        )}

        {/* Bubble */}
        <div
          className={`relative px-3 py-2 rounded-2xl text-sm leading-relaxed ${
            isMine
              ? 'bg-indigo-600 text-white rounded-br-sm'
              : 'bg-white text-slate-800 shadow-sm rounded-bl-sm'
          } ${message.deletedForEveryone ? 'italic opacity-60' : ''}`}
        >
          {/* File attachment */}
          {message.type === 'FILE' && message.file && (
            <a
              href={message.file.url}
              target="_blank"
              rel="noreferrer"
              className="flex items-center gap-2 underline text-xs mb-1"
            >
              📎 {message.file.name}
            </a>
          )}

          {/* Image */}
          {message.type === 'IMAGE' && message.file && (
            <img
              src={message.file.url}
              alt="attachment"
              className="max-w-xs rounded-lg mb-1 cursor-pointer"
            />
          )}

          {/* Text */}
          {message.deletedForEveryone
            ? 'This message was deleted'
            : message.content}

          {/* Edited badge */}
          {message.editedAt && !message.deletedForEveryone && (
            <span className={`text-xs ml-1 ${isMine ? 'text-indigo-200' : 'text-slate-400'}`}>(edited)</span>
          )}

          {/* Pinned badge */}
          {message.pinned && (
            <span className="absolute -top-2 right-1 text-xs">📌</span>
          )}
        </div>

        {/* Reactions */}
        {message.reactions?.length > 0 && (
          <div className="flex flex-wrap gap-0.5 mt-0.5 px-1">
            {Object.entries(
              message.reactions.reduce((acc, r) => {
                acc[r.emoji] = (acc[r.emoji] || 0) + 1;
                return acc;
              }, {})
            ).map(([emoji, count]) => (
              <button
                key={emoji}
                onClick={() => onReact({ messageId: message.id, emoji })}
                className="flex items-center gap-0.5 bg-slate-100 hover:bg-slate-200 rounded-full px-1.5 py-0.5 text-xs transition-colors"
              >
                {emoji} {count > 1 && count}
              </button>
            ))}
          </div>
        )}

        {/* Timestamp + status */}
        <div className={`flex items-center gap-1 mt-0.5 px-1 ${isMine ? 'flex-row-reverse' : ''}`}>
          <span className="text-xs text-slate-400">
            {format(new Date(message.createdAt), 'HH:mm')}
          </span>
          {isMine && STATUS_ICON[message.status || 'SENT']}
        </div>
      </div>

      {/* Action buttons — visible on hover */}
      <div className={`flex items-center gap-0.5 opacity-0 group-hover:opacity-100 transition-opacity mb-4 ${isMine ? 'flex-row-reverse' : ''}`}>
        {/* Emoji picker */}
        <div className="relative">
          <button
            onClick={() => setShowEmoji(!showEmoji)}
            className="p-1 rounded-full hover:bg-slate-200 text-slate-500 text-sm"
          >
            😊
          </button>
          {showEmoji && (
            <div className="absolute bottom-8 left-0 bg-white shadow-xl rounded-xl z-20 border border-slate-100 w-72">
              {/* Quick reactions */}
              <div className="flex gap-1 px-3 pt-2 pb-1 border-b border-slate-100">
                {QUICK_REACTIONS.map((e) => (
                  <button key={e} onClick={() => { onReact({ messageId: message.id, emoji: e }); setShowEmoji(false); }}
                    className="text-xl hover:scale-125 transition-transform p-0.5">{e}</button>
                ))}
              </div>
              {/* Category tabs */}
              <div className="flex gap-0.5 px-2 pt-1 overflow-x-auto">
                {EMOJI_CATEGORIES.map((cat, i) => (
                  <button key={cat.label} onClick={() => setEmojiTab(i)}
                    className={`text-xs px-2 py-0.5 rounded-full whitespace-nowrap transition-colors ${
                      emojiTab === i ? 'bg-indigo-100 text-indigo-700 font-medium' : 'text-slate-500 hover:bg-slate-100'
                    }`}>{cat.label}</button>
                ))}
              </div>
              {/* Emoji grid */}
              <div className="grid grid-cols-10 gap-0.5 p-2 max-h-36 overflow-y-auto">
                {EMOJI_CATEGORIES[emojiTab].emojis.map((e) => (
                  <button key={e} onClick={() => { onReact({ messageId: message.id, emoji: e }); setShowEmoji(false); }}
                    className="text-lg hover:scale-125 transition-transform p-0.5 rounded hover:bg-slate-100">{e}</button>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Reply */}
        <button
          onClick={() => onReply(message)}
          className="p-1 rounded-full hover:bg-slate-200 text-slate-500"
        >
          <Reply size={14} />
        </button>

        {/* More menu */}
        <div className="relative" ref={menuRef}>
          <button
            onClick={() => setShowMenu(!showMenu)}
            className="p-1 rounded-full hover:bg-slate-200 text-slate-500"
          >
            <MoreVertical size={14} />
          </button>
          {showMenu && (
            <div className={`absolute bottom-8 bg-white shadow-lg rounded-xl py-1 z-10 border border-slate-100 w-40 ${isMine ? 'right-0' : 'left-0'}`}>
              <MenuItem icon={<Copy size={13} />} label="Copy" onClick={handleCopy} />
              <MenuItem icon={<Forward size={13} />} label="Forward" onClick={() => { onForward(message); setShowMenu(false); }} />
              <MenuItem icon={<Pin size={13} />} label={message.pinned ? 'Unpin' : 'Pin'} onClick={() => { onPin({ messageId: message.id, pin: !message.pinned }); setShowMenu(false); }} />
              {isSaved
                ? <MenuItem icon={<BookmarkCheck size={13} />} label="Unsave" onClick={() => { onUnsave(message); setShowMenu(false); }} />
                : <MenuItem icon={<Bookmark size={13} />} label="Save" onClick={() => { onSave(message); setShowMenu(false); }} />
              }
              {isMine && !message.deletedForEveryone && (
                <>
                  <MenuItem icon={<Edit2 size={13} />} label="Edit" onClick={() => { onEdit(message); setShowMenu(false); }} />
                  <div className="border-t border-slate-100 my-1" />
                  <MenuItem icon={<Trash2 size={13} />} label="Delete" onClick={() => { onDelete({ messageId: message.id, deleteForEveryone: true }); setShowMenu(false); }} danger />
                </>
              )}
              {!isMine && (
                <MenuItem icon={<Trash2 size={13} />} label="Delete for me" onClick={() => { onDelete({ messageId: message.id, deleteForEveryone: false }); setShowMenu(false); }} danger />
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function MenuItem({ icon, label, onClick, danger }) {
  return (
    <button
      onClick={onClick}
      className={`flex items-center gap-2 w-full px-3 py-1.5 text-sm hover:bg-slate-50 transition-colors ${danger ? 'text-red-500' : 'text-slate-700'}`}
    >
      {icon} {label}
    </button>
  );
}
