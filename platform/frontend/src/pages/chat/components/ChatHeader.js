import { useState } from 'react';
import { Phone, Video, Search, Info, Users, Pin, X } from 'lucide-react';
import { useQuery } from '@tanstack/react-query';
import { chatApi } from '../../../api/services';
import PresenceDot from './PresenceDot';
import GroupInfoPanel from './GroupInfoPanel';

export default function ChatHeader({ conversation, getStatus, onSearchToggle }) {
  const [showInfo, setShowInfo] = useState(false);
  const [showPinned, setShowPinned] = useState(false);

  const { data: pinnedMessages = [] } = useQuery({
    queryKey: ['pinned', conversation?.id],
    queryFn: () => chatApi.getPinnedMessages(conversation.id).then((r) => r.data.data),
    enabled: !!conversation?.id && showPinned,
  });

  if (!conversation) {
    return (
      <div className="h-14 border-b border-slate-200 flex items-center px-4 bg-white">
        <span className="text-slate-400 text-sm">Select a conversation</span>
      </div>
    );
  }

  const isGroup = conversation.type !== 'DIRECT';
  const status = !isGroup ? getStatus(conversation.otherUserId) : null;

  return (
    <>
      <div className="h-14 border-b border-slate-200 flex items-center justify-between px-4 bg-white shrink-0">
        {/* Left: avatar + name */}
        <div className="flex items-center gap-3">
          <div className="relative">
            <div className="w-9 h-9 rounded-full bg-indigo-200 flex items-center justify-center font-bold text-indigo-700">
              {conversation.name?.[0]?.toUpperCase()}
            </div>
            {!isGroup && <PresenceDot status={status} className="absolute -bottom-0.5 -right-0.5" />}
          </div>
          <div>
            <p className="font-semibold text-slate-800 text-sm leading-tight">{conversation.name}</p>
            <p className="text-xs text-slate-400">
              {isGroup
                ? `${conversation.memberCount || ''} members`
                : status?.toLowerCase()}
            </p>
          </div>
        </div>

        {/* Right: actions */}
        <div className="flex items-center gap-1">
          <HeaderBtn icon={<Pin size={16} />} onClick={() => setShowPinned(!showPinned)} title="Pinned messages" />
          <HeaderBtn icon={<Search size={16} />} onClick={onSearchToggle} title="Search messages" />
          <HeaderBtn icon={<Phone size={16} />} onClick={() => {}} title="Voice call" />
          <HeaderBtn icon={<Video size={16} />} onClick={() => {}} title="Video call" />
          {isGroup && (
            <HeaderBtn icon={<Users size={16} />} onClick={() => setShowInfo(!showInfo)} title="Group info" />
          )}
          <HeaderBtn icon={<Info size={16} />} onClick={() => setShowInfo(!showInfo)} title="Info" />
        </div>
      </div>

      {/* Pinned messages drawer */}
      {showPinned && pinnedMessages.length > 0 && (
        <div className="bg-amber-50 border-b border-amber-200 px-4 py-2">
          <div className="flex items-center justify-between mb-1">
            <span className="text-xs font-semibold text-amber-700">📌 Pinned Messages</span>
            <button onClick={() => setShowPinned(false)}><X size={14} className="text-amber-600" /></button>
          </div>
          {pinnedMessages.slice(0, 3).map((m) => (
            <p key={m.id} className="text-xs text-amber-800 truncate">{m.content}</p>
          ))}
        </div>
      )}

      {/* Group info side panel */}
      {showInfo && isGroup && (
        <GroupInfoPanel conversation={conversation} onClose={() => setShowInfo(false)} />
      )}
    </>
  );
}

function HeaderBtn({ icon, onClick, title }) {
  return (
    <button
      onClick={onClick}
      title={title}
      className="p-2 rounded-lg hover:bg-slate-100 text-slate-500 transition-colors"
    >
      {icon}
    </button>
  );
}
