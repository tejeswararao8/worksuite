import { Link } from 'react-router-dom';

export default function Logo({ light = false, label = 'WorkSuite' }) {
  return (
    <Link to="/" className={`ws-logo${light ? ' ws-logo--light' : ''}`} aria-label={`${label} home`}>
      <span className="ws-logo__mark" aria-hidden="true">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
          <path d="M3 6l4.2 12L12 8l4.8 10L21 6" stroke="#fff" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </span>
      <span>{label}</span>
    </Link>
  );
}