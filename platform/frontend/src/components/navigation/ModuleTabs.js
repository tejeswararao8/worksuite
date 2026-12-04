import { useCallback, useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
import { ChevronDown } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useDismiss } from '../../hooks/useDismiss';
import { useMenuNavigation } from '../../hooks/useMenuNavigation';
import MainNavigationItem from './MainNavigationItem';

const GAP = 2;

/**
 * Primary module tabs. Tabs that do not fit the available width move into a plain "More" list
 * (not a mega menu). The selected tab is always kept visible.
 */
export default function ModuleTabs({ modules, selectedId, ownerId, onSelect }) {
  const { t, i18n } = useTranslation();
  const wrapRef = useRef(null);
  const measureRef = useRef(null);
  const moreRef = useRef(null);
  const moreTrigger = useRef(null);
  const moreMenu = useRef(null);
  const [fit, setFit] = useState(modules.length);
  const [moreOpen, setMoreOpen] = useState(false);
  const closeMore = useCallback(() => setMoreOpen(false), []);
  useDismiss(moreRef, moreOpen, closeMore, moreTrigger);
  useMenuNavigation(moreMenu, moreOpen);

  const recalc = useCallback(() => {
    const wrap = wrapRef.current;
    const m = measureRef.current;
    if (!wrap || !m) return;
    const widths = Array.from(m.children).map((el) => el.offsetWidth);
    const moreW = widths.pop() || 0;
    const avail = wrap.clientWidth;
    let used = 0;
    let n = 0;
    for (let i = 0; i < widths.length; i += 1) {
      const next = used + widths[i] + (i ? GAP : 0);
      const reserve = i < widths.length - 1 ? GAP + moreW : 0;
      if (next + reserve <= avail) { used = next; n = i + 1; } else break;
    }
    setFit(n);
  }, []);

  useLayoutEffect(recalc, [recalc, modules, i18n.language]);
  useEffect(() => {
    const ro = new ResizeObserver(recalc);
    ro.observe(wrapRef.current);
    document.fonts?.ready?.then(recalc);
    return () => ro.disconnect();
  }, [recalc]);

  const { visible, overflow } = useMemo(() => {
    const idx = modules.map((_, i) => i);
    const selectedIdx = Math.max(0, modules.findIndex((m) => m.id === selectedId));
    let vis = idx.slice(0, fit);
    if (fit > 0 && fit < modules.length && !vis.includes(selectedIdx)) vis = [...vis.slice(0, fit - 1), selectedIdx].sort((a, b) => a - b);
    return { visible: vis.map((i) => modules[i]), overflow: modules.filter((_, i) => !vis.includes(i)) };
  }, [modules, fit, selectedId]);

  const onKeyDown = (e) => {
    const keys = ['ArrowLeft', 'ArrowRight', 'Home', 'End'];
    if (!keys.includes(e.key)) return;
    const btns = Array.from(wrapRef.current.querySelectorAll('ul[data-tabs] > li > button'));
    const idx = btns.indexOf(document.activeElement);
    if (idx < 0) return;
    const rtl = document.documentElement.dir === 'rtl';
    let next = idx;
    if (e.key === 'Home') next = 0;
    else if (e.key === 'End') next = btns.length - 1;
    else next = (idx + (e.key === 'ArrowRight' ? 1 : -1) * (rtl ? -1 : 1) + btns.length) % btns.length;
    e.preventDefault();
    btns[next].focus();
  };

  const label = (m) => t(`shell.modules.${m.id}`);
  const overflowHasOwner = overflow.some((m) => m.id === ownerId);

  return (
    <nav ref={wrapRef} aria-label={t('shell.sidebar.modulesLabel')} className="relative hidden h-full min-w-0 flex-1 lg:block">
      <ul data-tabs className="flex h-full items-stretch justify-center gap-0.5" onKeyDown={onKeyDown}>
        {visible.map((m) => (
          <li key={m.id} className="h-full">
            <MainNavigationItem module={m} label={label(m)} selected={m.id === selectedId} owner={m.id === ownerId} onSelect={onSelect} />
          </li>
        ))}
        {overflow.length > 0 && (
          <li ref={moreRef} className="relative h-full">
            <button
              ref={moreTrigger} type="button" aria-haspopup="menu" aria-expanded={moreOpen} onClick={() => setMoreOpen((o) => !o)}
              className="group/tab flex h-full items-center px-0.5 outline-none"
            >
              <span className="flex h-9 items-center gap-1 rounded-lg px-2.5 text-[13px] font-medium text-slate-600 transition-colors group-hover/tab:bg-slate-100 group-focus-visible/tab:ring-2 group-focus-visible/tab:ring-brand-primary/60">
                {t('shell.sidebar.more')}
                {overflowHasOwner && <span className="h-1.5 w-1.5 rounded-full bg-brand-cyan" aria-hidden="true" />}
                <ChevronDown size={14} className={`transition-transform duration-150 ${moreOpen ? 'rotate-180' : ''}`} aria-hidden="true" />
              </span>
            </button>
            {moreOpen && (
              <div ref={moreMenu} role="menu" className="absolute end-0 top-[calc(100%-4px)] z-popover w-60 animate-pop rounded-xl bg-white p-1.5 shadow-popover ring-1 ring-line">
                {overflow.map((m) => (
                  <button
                    key={m.id} type="button" role="menuitem"
                    onClick={() => { onSelect(m.id); closeMore(); }}
                    className="flex w-full items-center gap-3 rounded-lg px-3 py-2 text-start text-[13.5px] text-slate-700 outline-none transition-colors hover:bg-slate-50 focus-visible:bg-slate-100"
                  >
                    <m.icon size={16} strokeWidth={1.85} className="text-slate-400" aria-hidden="true" />
                    <span className="flex-1 truncate">{label(m)}</span>
                    {m.id === ownerId && <span className="h-1.5 w-1.5 rounded-full bg-brand-cyan" aria-hidden="true" />}
                  </button>
                ))}
              </div>
            )}
          </li>
        )}
      </ul>
      {/* Off-screen copy used only to measure tab widths (all tabs, then the More button). */}
      <ul ref={measureRef} aria-hidden="true" className="invisible fixed -left-[9999px] top-0 flex gap-0.5">
        {modules.map((m) => (
          <li key={m.id} className="h-9"><MainNavigationItem module={m} label={label(m)} measure /></li>
        ))}
        <li className="h-9"><span className="flex h-9 items-center gap-1 rounded-lg px-3.5 text-[13px] font-medium">{t('shell.sidebar.more')}<ChevronDown size={14} /></span></li>
      </ul>
    </nav>
  );
}