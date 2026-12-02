import { useState, useCallback } from 'react';

/**
 * Tracks presence status of other users.
 * presenceMap: { [userId]: 'ONLINE' | 'OFFLINE' | 'AWAY' | 'BUSY' }
 */
export function usePresence() {
  const [presenceMap, setPresenceMap] = useState({});

  const handlePresenceUpdate = useCallback(({ userId, status }) => {
    setPresenceMap((prev) => ({ ...prev, [userId]: status }));
  }, []);

  const getStatus = useCallback(
    (userId) => presenceMap[userId] || 'OFFLINE',
    [presenceMap]
  );

  return { presenceMap, handlePresenceUpdate, getStatus };
}

export const PRESENCE_COLORS = {
  ONLINE:  'bg-green-500',
  BUSY:    'bg-red-500',
  AWAY:    'bg-yellow-400',
  OFFLINE: 'bg-slate-400',
};
