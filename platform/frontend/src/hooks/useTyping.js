import { useRef, useCallback } from 'react';

/**
 * Sends typing start/stop events via STOMP with auto-stop after 2s of inactivity.
 */
export function useTyping({ sendMessage, conversationId }) {
  const timerRef = useRef(null);
  const isTypingRef = useRef(false);

  const onKeyPress = useCallback(() => {
    if (!isTypingRef.current) {
      isTypingRef.current = true;
      sendMessage('/app/chat.typing', { conversationId, typing: true });
    }
    clearTimeout(timerRef.current);
    timerRef.current = setTimeout(() => {
      isTypingRef.current = false;
      sendMessage('/app/chat.typing', { conversationId, typing: false });
    }, 2000);
  }, [sendMessage, conversationId]);

  return { onKeyPress };
}
