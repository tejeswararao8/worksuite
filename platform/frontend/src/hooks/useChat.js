import { useState, useCallback, useRef } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { chatApi } from '../api/services';
import toast from 'react-hot-toast';

export function useChat() {
  const qc = useQueryClient();
  const [activeConversationId, setActiveConversationId] = useState(null);
  const [typingUsers, setTypingUsers] = useState({}); // { [conversationId]: [userId, ...] }
  const messagesEndRef = useRef(null);

  // ── Conversations list ──────────────────────────────────────────────────────
  const { data: conversations = [], isLoading: loadingConversations } = useQuery({
    queryKey: ['conversations'],
    queryFn: () => chatApi.getConversations().then((r) => r.data.data),
  });

  // ── Messages for active conversation ───────────────────────────────────────
  const { data: messages = [], isLoading: loadingMessages } = useQuery({
    queryKey: ['messages', activeConversationId],
    queryFn: () =>
      chatApi.getMessages(activeConversationId).then((r) => r.data.data),
    enabled: !!activeConversationId,
  });

  // ── Send message ────────────────────────────────────────────────────────────
  const sendMutation = useMutation({
    mutationFn: ({ conversationId, content, type, replyTo, fileId }) =>
      chatApi.sendMessage(conversationId, { content, type, replyTo, fileId }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['messages', activeConversationId] });
      qc.invalidateQueries({ queryKey: ['conversations'] });
      scrollToBottom();
    },
    onError: () => toast.error('Failed to send message'),
  });

  // ── Edit message ────────────────────────────────────────────────────────────
  const editMutation = useMutation({
    mutationFn: ({ messageId, content }) => chatApi.editMessage(messageId, { content }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['messages', activeConversationId] }),
  });

  // ── Delete message ──────────────────────────────────────────────────────────
  const deleteMutation = useMutation({
    mutationFn: ({ messageId, deleteForEveryone }) =>
      chatApi.deleteMessage(messageId, { deleteForEveryone }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['messages', activeConversationId] }),
  });

  // ── React to message ────────────────────────────────────────────────────────
  const reactMutation = useMutation({
    mutationFn: ({ messageId, emoji }) => chatApi.reactToMessage(messageId, { emoji }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['messages', activeConversationId] }),
  });

  // ── Pin message ─────────────────────────────────────────────────────────────
  const pinMutation = useMutation({
    mutationFn: ({ messageId, pin }) => chatApi.pinMessage(messageId, { pin }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['messages', activeConversationId] }),
  });

  // ── Handle incoming real-time message ──────────────────────────────────────
  const handleIncomingMessage = useCallback(
    (msg) => {
      qc.setQueryData(['messages', msg.conversationId], (old = []) => [...old, msg]);
      qc.invalidateQueries({ queryKey: ['conversations'] });
      if (msg.conversationId === activeConversationId) scrollToBottom();
    },
    [qc, activeConversationId]
  );

  // ── Handle typing events ────────────────────────────────────────────────────
  const handleTyping = useCallback(({ conversationId, userId, typing }) => {
    setTypingUsers((prev) => {
      const current = prev[conversationId] || [];
      return {
        ...prev,
        [conversationId]: typing
          ? [...new Set([...current, userId])]
          : current.filter((id) => id !== userId),
      };
    });
  }, []);

  // ── Handle read receipts ────────────────────────────────────────────────────
  const handleReadReceipt = useCallback(
    ({ conversationId }) => {
      qc.invalidateQueries({ queryKey: ['messages', conversationId] });
    },
    [qc]
  );

  const scrollToBottom = () => {
    setTimeout(() => messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' }), 50);
  };

  const selectConversation = useCallback((id) => {
    setActiveConversationId(id);
    if (id) chatApi.markRead(id).catch(() => {});
  }, []);

  return {
    conversations,
    loadingConversations,
    messages,
    loadingMessages,
    activeConversationId,
    selectConversation,
    typingUsers,
    messagesEndRef,
    sendMessage: sendMutation.mutate,
    editMessage: editMutation.mutate,
    deleteMessage: deleteMutation.mutate,
    reactToMessage: reactMutation.mutate,
    pinMessage: pinMutation.mutate,
    handleIncomingMessage,
    handleTyping,
    handleReadReceipt,
  };
}
