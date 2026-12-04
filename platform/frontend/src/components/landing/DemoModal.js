import { useEffect, useRef, useState } from 'react';
import { CheckCircle2, X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Button from '../common/Button';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
// Optional: when set, the request is prepared as an email to this address.
// There is no backend endpoint for demo requests, so none is invented here.
const DEMO_EMAIL = process.env.REACT_APP_DEMO_REQUEST_EMAIL;

/** "Request a demo" dialog. Frontend-only flow: validates, then hands off via mailto when configured. */
export default function DemoModal({ open, onClose }) {
  const { t } = useTranslation();
  const [values, setValues] = useState({ name: '', email: '', company: '', message: '' });
  const [errors, setErrors] = useState({});
  const [done, setDone] = useState(false);
  const panelRef = useRef(null);
  const firstRef = useRef(null);
  const lastFocused = useRef(null);

  useEffect(() => {
    if (!open) return undefined;
    lastFocused.current = document.activeElement;
    const prevOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    firstRef.current?.focus();
    const onKey = (e) => {
      if (e.key === 'Escape') { onClose(); return; }
      if (e.key !== 'Tab') return;
      const nodes = panelRef.current?.querySelectorAll('button, input, textarea, a[href]');
      if (!nodes?.length) return;
      const first = nodes[0];
      const last = nodes[nodes.length - 1];
      if (e.shiftKey && document.activeElement === first) { e.preventDefault(); last.focus(); }
      else if (!e.shiftKey && document.activeElement === last) { e.preventDefault(); first.focus(); }
    };
    document.addEventListener('keydown', onKey);
    return () => {
      document.body.style.overflow = prevOverflow;
      document.removeEventListener('keydown', onKey);
      lastFocused.current?.focus?.();
    };
  }, [open, onClose]);

  useEffect(() => {
    if (!open) { setDone(false); setErrors({}); setValues({ name: '', email: '', company: '', message: '' }); }
  }, [open]);

  if (!open) return null;

  const set = (k) => (e) => setValues((v) => ({ ...v, [k]: e.target.value }));

  const submit = (e) => {
    e.preventDefault();
    const next = {};
    if (!values.name.trim()) next.name = t('landing.demo.required');
    if (!values.company.trim()) next.company = t('landing.demo.required');
    if (!values.email.trim()) next.email = t('landing.demo.required');
    else if (!EMAIL_RE.test(values.email.trim())) next.email = t('landing.demo.invalidEmail');
    setErrors(next);
    if (Object.keys(next).length) return;

    if (DEMO_EMAIL) {
      const body = `Name: ${values.name}\nEmail: ${values.email}\nCompany: ${values.company}\n\n${values.message}`;
      window.location.href = `mailto:${encodeURIComponent(DEMO_EMAIL)}?subject=${encodeURIComponent('WorkSuite demo request')}&body=${encodeURIComponent(body)}`;
    }
    setDone(true);
  };

  const field = (id, label, props = {}) => (
    <div className="ws-field">
      <label htmlFor={`demo-${id}`}>{label}</label>
      {id === 'message' ? (
        <textarea id={`demo-${id}`} rows={3} value={values[id]} onChange={set(id)} />
      ) : (
        <input
          id={`demo-${id}`}
          ref={id === 'name' ? firstRef : undefined}
          value={values[id]}
          onChange={set(id)}
          aria-invalid={!!errors[id]}
          aria-describedby={errors[id] ? `demo-${id}-err` : undefined}
          {...props}
        />
      )}
      {errors[id] && <p className="ws-field__error" id={`demo-${id}-err`} role="alert">{errors[id]}</p>}
    </div>
  );

  return (
    <div className="ws-modal" onMouseDown={(e) => { if (e.target === e.currentTarget) onClose(); }}>
      <div className="ws-modal__panel" role="dialog" aria-modal="true" aria-labelledby="demo-title" ref={panelRef}>
        <button type="button" className="ws-modal__close" onClick={onClose} aria-label={t('landing.demo.close')}>
          <X size={18} aria-hidden="true" />
        </button>
        {done ? (
          <div className="ws-success" role="status">
            <div className="ws-success__icon"><CheckCircle2 size={30} aria-hidden="true" /></div>
            <h2 id="demo-title">{t('landing.demo.successTitle')}</h2>
            <p className="ws-modal__lead">{DEMO_EMAIL ? t('landing.demo.mailFallback') : t('landing.demo.successText')}</p>
            <div style={{ marginTop: 24 }}><Button onClick={onClose}>{t('landing.demo.done')}</Button></div>
          </div>
        ) : (
          <>
            <h2 id="demo-title">{t('landing.demo.title')}</h2>
            <p className="ws-modal__lead">{t('landing.demo.lead')}</p>
            <form className="ws-form" onSubmit={submit} noValidate>
              {field('name', t('landing.demo.name'), { autoComplete: 'name' })}
              {field('email', t('landing.demo.email'), { type: 'email', autoComplete: 'email' })}
              {field('company', t('landing.demo.company'), { autoComplete: 'organization' })}
              {field('message', t('landing.demo.message'))}
              <Button type="submit" size="lg" arrow>{t('landing.demo.submit')}</Button>
            </form>
          </>
        )}
      </div>
    </div>
  );
}