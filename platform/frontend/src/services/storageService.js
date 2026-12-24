// All localStorage access is centralized here.
// No component or hook should call localStorage directly.

const KEYS = {
  ACCESS_TOKEN:  'accessToken',
  REFRESH_TOKEN: 'refreshToken',
  ID_TOKEN:      'idToken',
  USER:          'user',
  LANGUAGE:      'i18nextLng',
  SIDEBAR_COLLAPSED: 'ui.sidebarCollapsed',
};

const storageService = {
  getAccessToken:  () => localStorage.getItem(KEYS.ACCESS_TOKEN),
  setAccessToken:  (token) => localStorage.setItem(KEYS.ACCESS_TOKEN, token),

  getRefreshToken: () => localStorage.getItem(KEYS.REFRESH_TOKEN),
  setRefreshToken: (token) => localStorage.setItem(KEYS.REFRESH_TOKEN, token),

  getIdToken:  () => localStorage.getItem(KEYS.ID_TOKEN),
  setIdToken:  (token) => localStorage.setItem(KEYS.ID_TOKEN, token),

  getUser:  () => {
    const raw = localStorage.getItem(KEYS.USER);
    try { return raw ? JSON.parse(raw) : null; } catch { return null; }
  },
  setUser:  (user) => localStorage.setItem(KEYS.USER, JSON.stringify(user)),

  getLanguage: () => localStorage.getItem(KEYS.LANGUAGE),
  setLanguage: (lang) => localStorage.setItem(KEYS.LANGUAGE, lang),

  // UI preference (not sensitive): whether the desktop sidebar is collapsed.
  getSidebarCollapsed: () => localStorage.getItem(KEYS.SIDEBAR_COLLAPSED) === '1',
  setSidebarCollapsed: (v) => localStorage.setItem(KEYS.SIDEBAR_COLLAPSED, v ? '1' : '0'),

  clear: () => localStorage.clear(),
};

export default storageService;
