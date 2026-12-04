/** Page heading shown above page content. The dashboard and chat render their own headers, so theirs is screen-reader only. */
export default function PageTitle({ title, moduleLabel, hidden }) {
  if (hidden) return <h1 className="sr-only">{title}</h1>;
  return (
    <div className="mb-5">
      <p className="text-xs font-medium text-slate-500">{moduleLabel}</p>
      <h1 className="text-xl font-semibold tracking-tight text-ink" aria-label={`${moduleLabel}: ${title}`}>{title}</h1>
    </div>
  );
}