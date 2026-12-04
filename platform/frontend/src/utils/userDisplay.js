/** Display helpers derived from the JWT user object (it only carries email and role). */
export function displayName(user) {
  const local = String(user?.email || '').split('@')[0];
  const parts = local.split(/[._-]+/).filter(Boolean);
  if (!parts.length) return '';
  return parts.map((p) => p[0].toUpperCase() + p.slice(1)).join(' ');
}
export function initials(user) {
  const parts = displayName(user).split(' ').filter(Boolean);
  if (!parts.length) return 'U';
  return (parts[0][0] + (parts[1]?.[0] || '')).toUpperCase();
}
export function prettyRole(role) {
  return String(role || '').toLowerCase().split('_').filter(Boolean).map((w) => (w === 'hr' ? 'HR' : w[0].toUpperCase() + w.slice(1))).join(' ');
}