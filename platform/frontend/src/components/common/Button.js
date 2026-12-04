import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';

/**
 * Website button. Renders a router <Link> when `to` is given, otherwise a <button>.
 * variant: primary | secondary | ghost | light | outline-light
 */
export default function Button({
  variant = 'primary', size = 'md', to, arrow = false, className = '', children, type = 'button', ...rest
}) {
  const cls = `ws-btn ws-btn--${variant}${size === 'lg' ? ' ws-btn--lg' : ''} ${className}`.trim();
  const content = (
    <>
      {children}
      {arrow && <ArrowRight size={16} className="ws-btn__arrow ws-flip" aria-hidden="true" />}
    </>
  );
  if (to) return <Link to={to} className={cls} {...rest}>{content}</Link>;
  return <button type={type} className={cls} {...rest}>{content}</button>;
}