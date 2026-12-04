import { useEffect, useRef, useState } from 'react';
import { ChevronDown, X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Logo from './Logo';

/** Full-screen mobile navigation with accordion groups, focus management and Escape-to-close. */
export default function MobileMenu({ open, onClose, groups, links, children }) {
  const { t } = useTranslation();
  const [expanded, setExpanded] = useState(null);
  const closeRef = useRef(null);

  useEffect(() => {
    if (!open) return undefined;
    const prev = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    closeRef.current?.focus();
    const onKey = (e) => { if (e.key === 'Escape') onClose(); };
    document.addEventListener('keydown', onKey);
    return () => { document.body.style.overflow = prev; document.removeEventListener('keydown', onKey); };
  }, [open, onClose]);

  return (
    <div
      id="ws-mobile-menu"
      className={`ws-mobile${open ? ' is-open' : ''}`}
      role="dialog"
      aria-modal="true"
      aria-label={t('landing.nav.label')}
      inert={!open}
    >
      <div className="ws-mobile__head">
        <Logo />
        <button ref={closeRef} type="button" className="ws-nav__toggle" onClick={onClose} aria-label={t('landing.nav.closeMenu')}>
          <X size={20} aria-hidden="true" />
        </button>
      </div>
      {groups.map((g) => (
        <div className="ws-mobile__group" key={g.key}>
          <button
            type="button"
            className="ws-mobile__trigger"
            aria-expanded={expanded === g.key}
            onClick={() => setExpanded(expanded === g.key ? null : g.key)}
          >
            {g.label}
            <ChevronDown size={18} aria-hidden="true" style={{ transform: expanded === g.key ? 'rotate(180deg)' : 'none', transition: 'transform .25s' }} />
          </button>
          {expanded === g.key && (
            <div className="ws-mobile__sub">
              {g.items.map((it) => (
                <button key={it.key} type="button" onClick={() => it.onSelect()}>{it.title}</button>
              ))}
            </div>
          )}
        </div>
      ))}
      {links.map((l) => (
        <div className="ws-mobile__group" key={l.key}>
          <button type="button" className="ws-mobile__link" onClick={l.onSelect}>{l.label}</button>
        </div>
      ))}
      <div className="ws-mobile__cta">{children}</div>
    </div>
  );
}