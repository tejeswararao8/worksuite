export default function Badge({ variant, dot = true, children }) {
  return (
    <span className={`ws-badge${variant ? ` ws-badge--${variant}` : ''}`}>
      {dot && <span className="ws-badge__dot" aria-hidden="true" />}
      {children}
    </span>
  );
}