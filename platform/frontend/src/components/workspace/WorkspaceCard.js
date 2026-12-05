/** Standard surface used across My Workspace: white, hairline border, soft shadow. */
export default function WorkspaceCard({ title, subtitle, action, children, className = '', bodyClassName = 'p-5', as: Tag = 'section' }) {
  return (
    <Tag className={`rounded-2xl border border-line bg-white shadow-card ${className}`}>
      {(title || action) && (
        <div className="flex items-start justify-between gap-3 border-b border-line px-5 py-4">
          <div className="min-w-0">
            {title && <h2 className="truncate text-sm font-semibold text-ink">{title}</h2>}
            {subtitle && <p className="mt-0.5 truncate text-xs text-slate-500">{subtitle}</p>}
          </div>
          {action}
        </div>
      )}
      <div className={bodyClassName}>{children}</div>
    </Tag>
  );
}