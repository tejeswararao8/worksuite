import { PRESENCE_COLORS } from '../../../hooks/usePresence';

export default function PresenceDot({ status = 'OFFLINE', className = '' }) {
  return (
    <span
      className={`inline-block w-2.5 h-2.5 rounded-full border-2 border-white ${PRESENCE_COLORS[status]} ${className}`}
    />
  );
}
