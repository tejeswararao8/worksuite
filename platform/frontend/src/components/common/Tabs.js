import { useRef } from 'react';

/**
 * Accessible tab list (WAI-ARIA tabs pattern, automatic activation).
 * The parent renders the matching role="tabpanel" with id `${idPrefix}-panel`
 * and aria-labelledby `${idPrefix}-tab-${active}`.
 */
export default function Tabs({ idPrefix, tabs, active, onChange, label, orientation = 'horizontal', className = '' }) {
  const refs = useRef({});
  const vertical = orientation === 'vertical';

  const onKeyDown = (e) => {
    const keys = vertical ? ['ArrowUp', 'ArrowDown'] : ['ArrowLeft', 'ArrowRight'];
    const rtl = document.documentElement.dir === 'rtl';
    const idx = tabs.findIndex((t) => t.id === active);
    let next = idx;
    if (e.key === 'Home') next = 0;
    else if (e.key === 'End') next = tabs.length - 1;
    else if (keys.includes(e.key)) {
      let dir = e.key === keys[1] ? 1 : -1;
      if (!vertical && rtl) dir *= -1;
      next = (idx + dir + tabs.length) % tabs.length;
    } else return;
    e.preventDefault();
    onChange(tabs[next].id);
    refs.current[tabs[next].id]?.focus();
  };

  return (
    <div role="tablist" aria-label={label} aria-orientation={orientation} className={`ws-tabs ws-tabs--${orientation} ${className}`.trim()} onKeyDown={onKeyDown}>
      {tabs.map(({ id, label: text, icon: Icon }) => (
        <button
          key={id}
          ref={(el) => { refs.current[id] = el; }}
          role="tab"
          type="button"
          id={`${idPrefix}-tab-${id}`}
          aria-selected={active === id}
          aria-controls={`${idPrefix}-panel`}
          tabIndex={active === id ? 0 : -1}
          className={`ws-tab${active === id ? ' is-active' : ''}`}
          onClick={() => onChange(id)}
        >
          {Icon && <Icon size={16} aria-hidden="true" />}
          {text}
        </button>
      ))}
    </div>
  );
}