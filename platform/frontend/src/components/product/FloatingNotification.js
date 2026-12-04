import { Check } from 'lucide-react';

/** Toast that slides in once `show` becomes true. Decorative. */
export default function FloatingNotification({ show, title, text }) {
  return (
    <div className={`ws-toast${show ? ' is-visible' : ''}`}>
      <span className="ws-toast__icon"><Check size={14} strokeWidth={3} /></span>
      <span><b>{title}</b><small>{text}</small></span>
    </div>
  );
}