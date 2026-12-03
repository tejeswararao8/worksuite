import { useEffect, useRef, useCallback } from 'react';
import storageService from '../services/storageService';

const WS_URL = process.env.REACT_APP_WS_URL || 'http://localhost:8081/ws-chat';

/**
 * Minimal STOMP-over-SockJS WebSocket hook.
 * Uses @stomp/stompjs + sockjs-client (add to package.json if not present).
 */
export function useWebSocket({ onMessage, onTyping, onPresence, onReadReceipt }) {
  const clientRef = useRef(null);
  const subscriptionsRef = useRef([]);

  const connect = useCallback(async () => {
    const { Client } = await import('@stomp/stompjs');
    const SockJS = (await import('sockjs-client')).default;

    const token = storageService.getAccessToken();

    const client = new Client({
      webSocketFactory: () => new SockJS(WS_URL),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        if (!token) return; // CWE-306: reject unauthenticated connections
        const s1 = client.subscribe('/user/queue/messages', (frame) => {
          onMessage?.(JSON.parse(frame.body));
        });
        const s2 = client.subscribe('/user/queue/typing', (frame) => {
          onTyping?.(JSON.parse(frame.body));
        });
        const s3 = client.subscribe('/user/queue/presence', (frame) => {
          onPresence?.(JSON.parse(frame.body));
        });
        const s4 = client.subscribe('/user/queue/read-receipts', (frame) => {
          onReadReceipt?.(JSON.parse(frame.body));
        });
        subscriptionsRef.current = [s1, s2, s3, s4];
      },
      onStompError: (frame) => {
        if (frame.headers?.message?.includes('Unauthorized') ||
            frame.headers?.message?.includes('401')) {
          client.deactivate();
        }
      },
    });

    client.activate();
    clientRef.current = client;
  }, [onMessage, onTyping, onPresence, onReadReceipt]);

  useEffect(() => {
    connect();
    return () => {
      subscriptionsRef.current.forEach((s) => s?.unsubscribe());
      clientRef.current?.deactivate();
    };
  }, [connect]);

  const sendMessage = useCallback((destination, body) => {
    clientRef.current?.publish({
      destination,
      body: JSON.stringify(body),
    });
  }, []);

  return { sendMessage };
}
