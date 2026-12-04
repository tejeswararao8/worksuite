import { Search } from 'lucide-react';

/** Browser-style frame shared by all product previews. Purely decorative (aria-hidden). */
export default function MockWindow({ searchPlaceholder, children, className = '' }) {
  return (
    <div className={`ws-win ${className}`.trim()} aria-hidden="true">
      <div className="ws-win__bar">
        <span /><span /><span />
        {searchPlaceholder && (
          <div className="ws-win__search"><Search size={12} /> {searchPlaceholder}</div>
        )}
      </div>
      {children}
    </div>
  );
}