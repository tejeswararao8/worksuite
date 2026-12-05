export const DASH = '\u2013';

const toDate = (v) => {
  if (!v) return null;
  if (v instanceof Date) return v;
  return new Date(String(v).length === 10 ? `${v}T00:00:00` : v);
};

/** Locale-aware date, e.g. "12 Apr 2026". Returns an en dash for empty/invalid values. */
export function fmtDate(value, lang = 'en', opts = { day: 'numeric', month: 'short', year: 'numeric' }) {
  const d = toDate(value);
  return d && !Number.isNaN(d.getTime()) ? new Intl.DateTimeFormat(lang, opts).format(d) : DASH;
}

/** "HH:mm" from an ISO time such as "09:03:12". */
export const fmtTime = (t) => (t ? String(t).slice(0, 5) : DASH);

export const fmtHours = (h) => (h === null || h === undefined || h === '' ? DASH : `${Number(h).toFixed(1)} h`);

export const shortId = (id) => (id ? `#${String(id).slice(0, 8).toUpperCase()}` : DASH);

export const pad = (n) => String(n).padStart(2, '0');
export const isoDate = (y, m, d) => `${y}-${pad(m + 1)}-${pad(d)}`;
export const todayISO = () => { const n = new Date(); return isoDate(n.getFullYear(), n.getMonth(), n.getDate()); };

/** Inclusive calendar-day count between two ISO dates (the same rule the leave service applies). */
export function inclusiveDays(start, end) {
  const a = toDate(start); const b = toDate(end);
  if (!a || !b) return 0;
  return Math.round((b - a) / 86400000) + 1;
}

export const titleCase = (s) => String(s || '').toLowerCase().replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());