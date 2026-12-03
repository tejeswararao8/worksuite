import { useState, useCallback } from 'react';
import { X, UserPlus, UserMinus, LogOut, Edit2, Check } from 'lucide-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../../../api/services';
import { useAuth } from '../../../context/AuthContext';
import toast from 'react-hot-toast';

export default function GroupInfoPanel({ conversation, onClose }) {
  const { user } = useAuth();
  const qc = useQueryClient();
  const [editingName, setEditingName] = useState(false);
  const [name, setName] = useState(conversation.name);

  const isAdmin = conversation.adminIds?.includes(user?.userId);

  const updateMutation = useMutation({
    mutationFn: (data) => chatApi.updateGroup(conversation.id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['conversations'] }); setEditingName(false); },
    onError: () => toast.error('Update failed'),
  });

  const removeMutation = useMutation({
    mutationFn: (userId) => chatApi.removeMember(conversation.id, userId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['conversations'] }),
    onError: () => toast.error('Failed to remove member'),
  });

  const leaveMutation = useMutation({
    mutationFn: () => chatApi.leaveGroup(conversation.id),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['conversations'] }); onClose(); },
    onError: () => toast.error('Failed to leave group'),
  });

  const handleRemove = useCallback((userId) => removeMutation.mutate(userId), [removeMutation]);
  const handleLeave  = useCallback(() => leaveMutation.mutate(), [leaveMutation]);
  const handleSaveName = useCallback(() => updateMutation.mutate({ name }), [updateMutation, name]);

  return (
    <div className="absolute right-0 top-14 w-72 bg-white shadow-xl border border-slate-200 rounded-xl z-20 overflow-hidden">
      <div className="flex items-center justify-between px-4 py-3 border-b border-slate-100">
        <span className="font-semibold text-slate-800 text-sm">Group Info</span>
        <button onClick={onClose}><X size={16} className="text-slate-400" /></button>
      </div>

      {/* Group name */}
      <div className="px-4 py-3 border-b border-slate-100">
        <div className="flex items-center gap-2">
          <div className="w-12 h-12 rounded-full bg-indigo-200 flex items-center justify-center text-xl font-bold text-indigo-700">
            {conversation.name?.[0]}
          </div>
          <div className="flex-1">
            {editingName ? (
              <div className="flex items-center gap-1">
                <input
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  className="flex-1 border border-slate-200 rounded px-2 py-1 text-sm outline-none focus:ring-2 focus:ring-indigo-400"
                  autoFocus
                />
                <button onClick={handleSaveName} className="text-indigo-600">
                  <Check size={16} />
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-1">
                <span className="font-medium text-slate-800">{conversation.name}</span>
                {isAdmin && (
                  <button onClick={() => setEditingName(true)} className="text-slate-400 hover:text-slate-600">
                    <Edit2 size={13} />
                  </button>
                )}
              </div>
            )}
            <p className="text-xs text-slate-400">{conversation.memberCount} members</p>
          </div>
        </div>
      </div>

      {/* Members */}
      <div className="px-4 py-2 max-h-52 overflow-y-auto">
        <p className="text-xs font-semibold text-slate-400 uppercase mb-2">Members</p>
        {conversation.members?.map((m) => (
          <div key={m.userId} className="flex items-center justify-between py-1.5">
            <div className="flex items-center gap-2">
              <div className="w-7 h-7 rounded-full bg-indigo-100 flex items-center justify-center text-xs font-bold text-indigo-600">
                {m.name?.[0]}
              </div>
              <div>
                <p className="text-sm text-slate-700">{m.name}</p>
                {conversation.adminIds?.includes(m.userId) && (
                  <span className="text-xs text-indigo-500">Admin</span>
                )}
              </div>
            </div>
            {isAdmin && m.userId !== user?.userId && (
              <button
                onClick={() => handleRemove(m.userId)}
                className="text-red-400 hover:text-red-600 p-1"
                title="Remove"
              >
                <UserMinus size={14} />
              </button>
            )}
          </div>
        ))}
      </div>

      {/* Actions */}
      <div className="px-4 py-3 border-t border-slate-100 space-y-1">
        <button
          onClick={handleLeave}
          className="flex items-center gap-2 w-full text-sm text-red-500 hover:bg-red-50 px-2 py-1.5 rounded-lg transition-colors"
        >
          <LogOut size={14} /> Leave Group
        </button>
      </div>
    </div>
  );
}
