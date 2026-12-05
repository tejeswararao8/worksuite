/** Skeleton placeholders. variant: card | rows | form */
export default function WorkspaceLoading({ variant = 'card', rows = 4, label }) {
  const bar = 'animate-pulse rounded bg-slate-100';
  return (
    <div role="status" aria-busy="true" aria-label={label} className="space-y-3 p-5">
      {variant === 'form'
        ? Array.from({ length: rows }).map((_, i) => (
          <div key={i} className="grid gap-4 sm:grid-cols-2"><div className={`${bar} h-14`} /><div className={`${bar} h-14`} /></div>
        ))
        : Array.from({ length: rows }).map((_, i) => <div key={i} className={`${bar} ${variant === 'rows' ? 'h-10' : 'h-16'}`} />)}
    </div>
  );
}