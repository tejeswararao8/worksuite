import { ArrowRight } from 'lucide-react';

/**
 * Multi-column mega menu content: grouped items with icon, title and description,
 * plus an optional featured panel. Presentational; navigation is delegated to onSelect.
 * groups:   [{ key, label, items: [{ key, icon, title, desc, to }] }]
 * featured: { eyebrow, title, text, cta, onClick }
 */
export default function MegaMenu({ groups, featured, onSelect }) {
  return (
    <div className={`ws-mega${featured ? ' has-featured' : ''}`}>
      <div className="ws-mega__groups" style={{ '--cols': groups.length }}>
        {groups.map((g) => (
          <section key={g.key} className="ws-mega__group" aria-label={g.label}>
            <h3 className="ws-mega__heading">{g.label}</h3>
            <ul>
              {g.items.map(({ key, icon: Icon, title, desc, to }) => (
                <li key={key}>
                  <button type="button" className="ws-mega__item" onClick={() => onSelect(to)}>
                    <span className="ws-mega__icon" aria-hidden="true"><Icon size={18} /></span>
                    <span className="ws-mega__text">
                      <span className="ws-mega__title">{title}</span>
                      <span className="ws-mega__desc">{desc}</span>
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          </section>
        ))}
      </div>
      {featured && (
        <aside className="ws-mega__featured">
          <span className="ws-mega__eyebrow">{featured.eyebrow}</span>
          <strong>{featured.title}</strong>
          <p>{featured.text}</p>
          <button type="button" className="ws-mega__cta" onClick={featured.onClick}>
            {featured.cta}
            <ArrowRight size={15} className="ws-flip" aria-hidden="true" />
          </button>
        </aside>
      )}
    </div>
  );
}