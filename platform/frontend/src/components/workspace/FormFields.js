const base = 'w-full rounded-lg border bg-white px-3 text-sm text-ink outline-none transition-colors placeholder:text-slate-400 focus:border-brand-primary focus:ring-2 focus:ring-brand-primary/20 disabled:bg-slate-50 disabled:text-slate-500';

function Wrap({ id, label, required, error, hint, children }) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-[13px] font-medium text-slate-700">
        {label}{required && <span className="ms-0.5 text-rose-500" aria-hidden="true">*</span>}
      </label>
      {children}
      {error ? <p id={`${id}-err`} role="alert" className="text-xs text-rose-600">{error}</p>
        : hint ? <p id={`${id}-hint`} className="text-xs text-slate-400">{hint}</p> : null}
    </div>
  );
}

const aria = (id, error, hint) => ({ 'aria-invalid': !!error, 'aria-describedby': error ? `${id}-err` : hint ? `${id}-hint` : undefined });

/** react-hook-form compatible inputs (ref is a normal prop in React 19). */
export function TextField({ id, label, required, error, hint, className = '', ...props }) {
  return (
    <Wrap {...{ id, label, required, error, hint }}>
      <input id={id} {...aria(id, error, hint)} className={`${base} h-10 ${error ? 'border-rose-400' : 'border-slate-300'} ${className}`} {...props} />
    </Wrap>
  );
}

export function SelectField({ id, label, required, error, hint, children, className = '', ...props }) {
  return (
    <Wrap {...{ id, label, required, error, hint }}>
      <select id={id} {...aria(id, error, hint)} className={`${base} h-10 ${error ? 'border-rose-400' : 'border-slate-300'} ${className}`} {...props}>{children}</select>
    </Wrap>
  );
}

export function TextAreaField({ id, label, required, error, hint, rows = 3, className = '', ...props }) {
  return (
    <Wrap {...{ id, label, required, error, hint }}>
      <textarea id={id} rows={rows} {...aria(id, error, hint)} className={`${base} resize-none py-2 ${error ? 'border-rose-400' : 'border-slate-300'} ${className}`} {...props} />
    </Wrap>
  );
}

/** Primary / secondary buttons in the workspace style. */
export function WsButton({ variant = 'primary', size = 'md', className = '', children, ...props }) {
  const v = {
    primary: 'bg-gradient-to-r from-brand-blue via-brand-primary to-brand-violet text-white shadow-sm hover:brightness-110',
    secondary: 'border border-line bg-white text-slate-700 hover:bg-slate-50',
    ghost: 'text-slate-600 hover:bg-slate-100',
    danger: 'bg-rose-600 text-white hover:bg-rose-700',
  }[variant];
  const s = size === 'sm' ? 'h-8 px-3 text-[13px]' : 'h-10 px-4 text-sm';
  return (
    <button type="button" className={`inline-flex items-center justify-center gap-2 whitespace-nowrap rounded-lg font-medium outline-none transition-all focus-visible:ring-2 focus-visible:ring-brand-primary focus-visible:ring-offset-1 active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-50 motion-reduce:transition-none ${v} ${s} ${className}`} {...props}>
      {children}
    </button>
  );
}