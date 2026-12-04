import { useEffect } from 'react';

/**
 * Calls `onDismiss` on outside pointer-down or Escape while `active`.
 * When `returnFocusRef` is given, Escape also returns focus to that element.
 */
export function useDismiss(ref, active, onDismiss, returnFocusRef) {
  useEffect(() => {
    if (!active) return undefined;
    const onDown = (e) => { if (ref.current && !ref.current.contains(e.target)) onDismiss(); };
    const onKey = (e) => {
      if (e.key !== 'Escape') return;
      onDismiss();
      returnFocusRef?.current?.focus();
    };
    document.addEventListener('pointerdown', onDown);
    document.addEventListener('keydown', onKey);
    return () => { document.removeEventListener('pointerdown', onDown); document.removeEventListener('keydown', onKey); };
  }, [ref, active, onDismiss, returnFocusRef]);
}