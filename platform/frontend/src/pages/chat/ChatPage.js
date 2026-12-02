import { useState } from 'react';
import { useChat } from '../../hooks/useChat';
import { useWebSocket } from '../../hooks/useWebSocket';
import { usePresence } from '../../hooks/usePresence';
import { useTyping } from '../../hooks/useTyping';
import { useAuth } from '../../context/AuthContext';

import ConversationList from './components/ConversationList';
import ChatHeader from './components/ChatHeader';
import MessageThread from './components/MessageThread';
import MessageInput from './components/MessageInput';
import MessageSearch from './components/MessageSearch';
import EditMessageModal from './components/EditMessageModal';

export default function ChatPage() {
  const { user } = useAuth();
  const [replyTo, setReplyTo] = useState(null);
  const [editingMessage, setEditingMessage] = useState(null);
  const [showSearch, setShowSearch] = useState(false);

  const {
    conversations, loadingConversations,
    messages, loadingMessages,
    activeConversationId, selectConversation,
    typingUsers, messagesEndRef,
    sendMessage, editMessage, deleteMessage, reactToMessage, pinMessage,
    handleIncomingMessage, handleTyping, handleReadReceipt,
  } = useChat();

  const { presenceMap, handlePresenceUpdate, getStatus } = usePresence();

  const { sendMessage: wsSend } = useWebSocket({
    onMessage: handleIncomingMessage,
    onTyping: handleTyping,
    onPresence: handlePresenceUpdate,
    onReadReceipt: handleReadReceipt,
  });

  const { onKeyPress } = useTyping({
    sendMessage: wsSend,
    conversationId: activeConversationId,
  });

  const activeConversation = conversations.find((c) => c.id === activeConversationId);

  return (
    <div className="flex h-[calc(100vh-56px)] bg-slate-50 overflow-hidden">
      {/* Left: conversation list */}
      <ConversationList
        conversations={conversations}
        loading={loadingConversations}
        activeId={activeConversationId}
        onSelect={selectConversation}
        getStatus={getStatus}
        currentUserId={user?.userId}
      />

      {/* Center: chat area */}
      <div className="flex-1 flex flex-col overflow-hidden relative">
        <ChatHeader
          conversation={activeConversation}
          getStatus={getStatus}
          onSearchToggle={() => setShowSearch((s) => !s)}
        />

        {activeConversationId ? (
          <>
            <MessageThread
              messages={messages}
              loading={loadingMessages}
              typingUsers={typingUsers}
              conversationId={activeConversationId}
              messagesEndRef={messagesEndRef}
              onReact={reactToMessage}
              onReply={setReplyTo}
              onEdit={setEditingMessage}
              onDelete={deleteMessage}
              onPin={pinMessage}
              onForward={(msg) => {
                // Forward: open new conversation picker — simplified to copy content
                navigator.clipboard.writeText(msg.content);
              }}
            />

            <MessageInput
              conversationId={activeConversationId}
              replyTo={replyTo}
              onClearReply={() => setReplyTo(null)}
              onSend={sendMessage}
              onKeyPress={onKeyPress}
            />
          </>
        ) : (
          <EmptyState />
        )}
      </div>

      {/* Right: search panel */}
      {showSearch && activeConversationId && (
        <MessageSearch
          conversationId={activeConversationId}
          onClose={() => setShowSearch(false)}
        />
      )}

      {/* Edit modal */}
      {editingMessage && (
        <EditMessageModal
          message={editingMessage}
          onSave={editMessage}
          onClose={() => setEditingMessage(null)}
        />
      )}
    </div>
  );
}

function EmptyState() {
  return (
    <div className="flex-1 flex flex-col items-center justify-center text-center p-8">
      <div className="w-16 h-16 bg-indigo-100 rounded-full flex items-center justify-center mb-4">
        <span className="text-3xl">💬</span>
      </div>
      <h3 className="font-semibold text-slate-700 mb-1">Select a conversation</h3>
      <p className="text-sm text-slate-400">Choose from your existing chats or start a new one</p>
    </div>
  );
}
