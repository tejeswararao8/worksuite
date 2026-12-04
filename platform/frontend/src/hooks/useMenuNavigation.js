import { useEffect } from 'react';

/**
 * Roving focus for menus: focuses the first [role^="menuitem"] on open and moves with ArrowUp/Down, Home, End.
 */
export function useMenuNavigation(ref, active) {
  useEffect(() => {
    const root = ref.current;
    if (!active || !root) return undefined;
    const items = () => Array.from(root.querySelectorAll('[role^="menuitem"]:not([disabled])'));
    items()[0]?.focus();
    const onKey = (e) => {
      const list = items();
      if (!list.length) return;
      const idx = list.indexOf(document.activeElement);
      let next = null;
      if (e.key === 'ArrowDown') next = (idx + 1) % list.length;
      else if (e.key === 'ArrowUp') next = (idx <= 0 ? list.length : idx) - 1;
      else if (e.key === 'Home') next = 0;
      else if (e.key === 'End') next = list.length - 1;
      if (next === null) return;
      e.preventDefault();
      list[next].focus();
    };
    root.addEventListener('keydown', onKey);
    return () => root.removeEventListener('keydown', onKey);
  }, [ref, active]);
}