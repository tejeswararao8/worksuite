/** Compact value indicator used under the hero CTAs. */
export default function TrustIndicator({ icon: Icon, children }) {
  return (
    <li className="ws-ti">
      <span className="ws-ti__icon" aria-hidden="true"><Icon size={15} /></span>
      <span>{children}</span>
    </li>
  );
}