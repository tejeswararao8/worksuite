import { useCallback, useRef, useState } from 'react';
import { Check, Globe } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../context/LanguageContext';
import { useDismiss } from '../../hooks/useDismiss';
import { useMenuNavigation } from '../../hooks/useMenuNavigation';

/** Language picker built on the existing LanguageContext (same languages, same persistence). */
export default function LanguageMenu() {
  const { t } = useTranslation();
  const { currentLang, changeLanguage, supportedLanguages } = useLanguage();
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);
  const triggerRef = useRef(null);
  const menuRef = useRef(null);
  const close = useCallback(() => setOpen(false), []);
  useDismiss(rootRef, open, close, triggerRef);
  useMenuNavigation(menuRef, open);

  return (
    <div className="relative" ref={rootRef}>
      <button ref={triggerRef} type="button" aria-haspopup="menu" aria-expanded={open} aria-label={t('shell.topbar.language')} onClick={() => setOpen((o) => !o)}
        className="flex h-9 items-center gap-1.5 rounded-lg px-2 text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-indigo-500">
        <Globe size={17} strokeWidth={1.75} aria-hidden="true" />
        <span className="hidden text-xs font-semibold uppercase 2xl:inline">{currentLang}</span>
      </button>
      {open && (
        <div ref={menuRef} role="menu" aria-label={t('shell.topbar.language')} className="absolute end-0 top-11 z-popover w-44 animate-pop rounded-xl bg-white p-1.5 shadow-popover ring-1 ring-slate-200">
          {supportedLanguages.map((l) => (
            <button key={l.code} type="button" role="menuitemradio" aria-checked={l.code === currentLang}
              onClick={() => { changeLanguage(l.code); close(); triggerRef.current?.focus(); }}
              className="flex w-full items-center justify-between rounded-lg px-3 py-2 text-start text-[13.5px] text-slate-700 outline-none transition-colors hover:bg-slate-50 focus-visible:bg-slate-100">
              <span>{l.label}</span>
              {l.code === currentLang && <Check size={15} className="text-indigo-600" aria-hidden="true" />}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}