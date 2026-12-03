import { useState } from 'react';
import { Search, Plus, Hash, Users, User, Bookmark } from 'lucide-react';
import { format } from 'date-fns';
import PresenceDot from './PresenceDot';
import NewConversationModal from './NewConversationModal';

export default function ConversationList({
  conversations,
  loading,
  activeId,
  onSelect,
  getStatus,
  currentUserId,
  onShowSaved,
}) {
  const [search, setSearch] = useState('');
  const [showModal, setShowModal] = useState(false);

  const filtered = conversations.filter((c) =>
    c.name?.toLowerCase().includes(search.toLowerCase())
  );

  const directs  = filtered.filter((c) => c.type === 'DIRECT');
  const groups   = filtered.filter((c) => c.type === 'GROUP');
  const channels = filtered.filter((c) => c.type === 'CHANNEL');

  return (
    <aside className="w-72 flex flex-col bg-slate-900 text-white border-r border-slate-700 shrink-0">
      {/* Header */}
      <div className="flex items-center justify-between px-4 py-4 border-b border-slate-700">
        <span className="font-semibold text-indigo-400 text-lg">Chat</span>
        <div className="flex items-center gap-1">
          <button
            onClick={onShowSaved}
            className="p-1.5 rounded-lg hover:bg-slate-700 transition-colors"
            title="Saved messages"
          >
            <Bookmark size={16} />
          </button>
          <button
            onClick={() => setShowModal(true)}
            className="p-1.5 rounded-lg hover:bg-slate-700 transition-colors"
            title="New conversation"
          >
            <Plus size={18} />
          </button>
        </div>
      </div>

      {/* Search */}
      <div className="px-3 py-2">
        <div className="flex items-center gap-2 bg-slate-800 rounded-lg px-3 py-1.5">
          <Search size={14} className="text-slate-400 shrink-0" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search..."
            className="bg-transparent text-sm text-white placeholder-slate-400 outline-none w-full"
          />
        </div>
      </div>

      {/* List */}
      <div className="flex-1 overflow-y-auto py-2 space-y-4 px-2">
        {loading && (
          <p className="text-xs text-slate-400 px-2">Loading...</p>
        )}

        <Section label="Direct Messages" icon={<User size={13} />}>
          {directs.map((c) => (
            <ConvItem
              key={c.id}
              conv={c}
              active={c.id === activeId}
              onClick={() => onSelect(c.id)}
              status={getStatus(c.otherUserId)}
              type="direct"
            />
          ))}
        </Section>

        <Section label="Groups" icon={<Users size={13} />}>
          {groups.map((c) => (
            <ConvItem
              key={c.id}
              conv={c}
              active={c.id === activeId}
              onClick={() => onSelect(c.id)}
              type="group"
            />
          ))}
        </Section>

        <Section label="Channels" icon={<Hash size={13} />}>
          {channels.map((c) => (
            <ConvItem
              key={c.id}
              conv={c}
              active={c.id === activeId}
              onClick={() => onSelect(c.id)}
              type="channel"
            />
          ))}
        </Section>
      </div>

      {showModal && <NewConversationModal onClose={() => setShowModal(false)} />}
    </aside>
  );
}

function Section({ label, icon, children }) {
  if (!children || children.length === 0) return null;
  return (
    <div>
      <div className="flex items-center gap-1.5 px-2 mb-1 text-xs font-semibold text-slate-400 uppercase tracking-wider">
        {icon} {label}
      </div>
      <div className="space-y-0.5">{children}</div>
    </div>
  );
}

function ConvItem({ conv, active, onClick, status, type }) {
  const avatar = conv.iconUrl ? (
    <img src={conv.iconUrl} alt="" className="w-8 h-8 rounded-full object-cover" />
  ) : (
    <div className="w-8 h-8 rounded-full bg-indigo-600 flex items-center justify-center text-xs font-bold shrink-0">
      {conv.name?.[0]?.toUpperCase() || '?'}
    </div>
  );

  return (
    <button
      onClick={onClick}
      className={`w-full flex items-center gap-2.5 px-2 py-2 rounded-lg text-left transition-colors ${
        active ? 'bg-indigo-600' : 'hover:bg-slate-700'
      }`}
    >
      <div className="relative shrink-0">
        {avatar}
        {type === 'direct' && (
          <PresenceDot status={status} className="absolute -bottom-0.5 -right-0.5" />
        )}
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center justify-between">
          <span className="text-sm font-medium truncate">{conv.name}</span>
          {conv.lastMessageAt && (
            <span className="text-xs text-slate-400 shrink-0 ml-1">
              {format(new Date(conv.lastMessageAt), 'HH:mm')}
            </span>
          )}
        </div>
        <p className="text-xs text-slate-400 truncate">{conv.lastMessage || ''}</p>
      </div>
      {conv.unreadCount > 0 && (
        <span className="bg-indigo-500 text-white text-xs rounded-full px-1.5 py-0.5 shrink-0">
          {conv.unreadCount}
        </span>
      )}
    </button>
  );
}
