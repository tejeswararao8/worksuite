import { useEffect, useMemo, useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import { useNavigate } from 'react-router-dom';
import { CornerDownLeft, Search } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { getVisibleModules } from '../../constants/navigation';

const isMac = typeof navigator !== 'undefined' && /Mac|iPhone|iPad/.test(navigator.platform || '');

/**
 * Command-palette page search (Ctrl/⌘ K). It searches the app's navigation (pages and modules) only;
 * it does not query employees or other records.
 */
export default function GlobalSearch() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const [index, setIndex] = useState(0);
  const inputRef = useRef(null);
  const opener = useRef(null);

  const entries = useMemo(() => getVisibleModules(user).flatMap((m) => m.items.filter((i) => !i.alias).map((i) => ({
    ...i, label: t(`shell.nav.${i.id}`), group: t(`shell.modules.${m.id}`),
  }))), [user, t]);

  const results = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = q ? entries.filter((e) => `${e.label} ${e.group}`.toLowerCase().includes(q)) : entries;
    return list.slice(0, 8);
  }, [entries, query]);

  const close = () => { setOpen(false); setQuery(''); setIndex(0); opener.current?.focus?.(); };
  const show = () => { opener.current = document.activeElement; setOpen(true); };

  useEffect(() => {
    const onKey = (e) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') { e.preventDefault(); if (open) close(); else show(); }
    };
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  });
  useEffect(() => { if (open) inputRef.current?.focus(); }, [open]);
  useEffect(() => { setIndex(0); }, [query]);

  const go = (entry) => { navigate(entry.to, { state: { navId: entry.id } }); setOpen(false); setQuery(''); setIndex(0); };
  const onKeyDown = (e) => {
    if (e.key === 'Escape') close();
    else if (e.key === 'ArrowDown') { e.preventDefault(); setIndex((i) => Math.min(i + 1, results.length - 1)); }
    else if (e.key === 'ArrowUp') { e.preventDefault(); setIndex((i) => Math.max(i - 1, 0)); }
    else if (e.key === 'Enter' && results[index]) { e.preventDefault(); go(results[index]); }
    else if (e.key === 'Tab') e.preventDefault(); // keep focus inside the dialog
  };

  return (
    <>
      {/* Compact icon button below md, full field from md up */}
      <button type="button" onClick={show} aria-label={t('shell.topbar.search')}
        className="grid h-9 w-9 place-items-center rounded-lg text-slate-600 outline-none transition-colors hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary min-[2100px]:hidden">
        <Search size={18} strokeWidth={1.75} aria-hidden="true" />
      </button>
      <button type="button" onClick={show} aria-label={t('shell.topbar.search')}
        className="hidden h-9 w-[280px] items-center gap-2.5 rounded-lg border border-slate-200 bg-slate-50/80 px-3 text-sm text-slate-400 outline-none transition-colors hover:border-slate-300 hover:bg-white focus-visible:ring-2 focus-visible:ring-brand-primary min-[2100px]:flex">
        <Search size={15} strokeWidth={1.75} aria-hidden="true" />
        <span className="flex-1 truncate text-start">{t('shell.topbar.searchPlaceholder')}</span>
        <kbd dir="ltr" className="hidden shrink-0 items-center gap-0.5 rounded-md border border-slate-200 bg-white px-1.5 py-0.5 font-sans text-[11px] font-medium text-slate-500 lg:flex">{isMac ? '⌘' : 'Ctrl'}<span>K</span></kbd>
      </button>

      {/* Portal: the top bar uses backdrop-filter, which would otherwise confine position:fixed children to the bar. */}
      {open && createPortal(
        <div className="fixed inset-0 z-modal flex items-start justify-center bg-slate-950/45 p-4 pt-[12vh] backdrop-blur-[2px]" onMouseDown={(e) => { if (e.target === e.currentTarget) close(); }}>
          <div role="dialog" aria-modal="true" aria-label={t('shell.topbar.searchHint')} className="w-full max-w-xl animate-pop overflow-hidden rounded-2xl bg-white shadow-popover ring-1 ring-slate-200">
            <div className="flex items-center gap-3 border-b border-slate-100 px-4">
              <Search size={18} className="text-slate-400" aria-hidden="true" />
              <input
                ref={inputRef} value={query} onChange={(e) => setQuery(e.target.value)} onKeyDown={onKeyDown}
                role="combobox" aria-expanded="true" aria-controls="global-search-list"
                aria-activedescendant={results[index] ? `gs-${results[index].id}` : undefined}
                placeholder={t('shell.topbar.searchPlaceholder')}
                className="h-14 w-full bg-transparent text-sm text-slate-800 outline-none placeholder:text-slate-400"
              />
              <kbd className="rounded-md border border-slate-200 px-1.5 py-0.5 font-sans text-[11px] text-slate-400">Esc</kbd>
            </div>
            {!query && <p className="px-5 pb-1 pt-3 text-[11px] font-semibold uppercase tracking-wider text-slate-400">{t('shell.topbar.pages')}</p>}
            <ul id="global-search-list" role="listbox" className="max-h-80 overflow-y-auto p-2">
              {results.length === 0 && <li className="px-3 py-8 text-center text-sm text-slate-400">{t('shell.topbar.noResults')}</li>}
              {results.map((r, i) => (
                <li key={r.id} id={`gs-${r.id}`} role="option" aria-selected={i === index}>
                  <button type="button" tabIndex={-1} onMouseEnter={() => setIndex(i)} onClick={() => go(r)}
                    className={`flex w-full items-center gap-3 rounded-lg px-3 py-2 text-start ${i === index ? 'bg-indigo-50' : ''}`}>
                    <span className={`grid h-8 w-8 place-items-center rounded-lg ${i === index ? 'bg-indigo-100 text-indigo-600' : 'bg-slate-100 text-slate-500'}`}><r.icon size={16} strokeWidth={1.75} aria-hidden="true" /></span>
                    <span className="min-w-0 flex-1">
                      <span className="block truncate text-sm font-medium text-slate-800">{r.label}</span>
                      <span className="block truncate text-xs text-slate-400">{r.group}</span>
                    </span>
                    {i === index && <CornerDownLeft size={14} className="text-slate-400 rtl:-scale-x-100" aria-hidden="true" />}
                  </button>
                </li>
              ))}
            </ul>
            <div className="flex items-center gap-4 border-t border-slate-100 bg-slate-50/70 px-4 py-2 text-[11px] text-slate-400">
              <span><kbd className="font-sans">↑↓</kbd> {t('shell.topbar.navigate')}</span>
              <span><kbd className="font-sans">↵</kbd> {t('shell.topbar.searchHint')}</span>
              <span className="ms-auto"><kbd className="font-sans">Esc</kbd> {t('shell.topbar.close')}</span>
            </div>
          </div>
        </div>,
        document.body,
      )}
    </>
  );
}
