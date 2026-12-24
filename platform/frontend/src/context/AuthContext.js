import { createContext, useContext, useState, useCallback, useEffect } from 'react';
import { AUTH_LOGOUT_EVENT } from '../api/axios';
import { exchangeCode, KC_AUTH_URL, KC_LOGOUT_URL, KC_CLIENT_ID, KC_REDIRECT_URI } from '../api/authService';
import { generatePkce, generateState } from '../utils/pkce';
import storageService from '../services/storageService';
import { ROUTES } from '../constants/routes';

const AuthContext = createContext(null);

// Session-storage keys for PKCE state (cleared after use)
const PKCE_VERIFIER_KEY = 'pkce_verifier';
const PKCE_STATE_KEY    = 'pkce_state';

function decodeUser(accessToken) {
  const payload = JSON.parse(atob(accessToken.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
  const allRoles = (payload.realm_access?.roles || []).filter(
    (r) => !r.startsWith('default-roles') && r !== 'offline_access' && r !== 'uma_authorization'
  );
  return {
    userId:    payload.sub,
    companyId: payload.companyId,
    email:     payload.email,
    roles:     allRoles,
    role:      allRoles[0] || null,
  };
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => storageService.getUser());

  const logout = useCallback(() => {
    const idToken = storageService.getIdToken();
    storageService.clear();
    setUser(null);
    // End Keycloak session then redirect back to login
    const params = new URLSearchParams({
      client_id:                KC_CLIENT_ID,
      post_logout_redirect_uri: window.location.origin + ROUTES.LOGIN,
    });
    if (idToken) params.set('id_token_hint', idToken);
    window.location.href = `${KC_LOGOUT_URL}?${params}`;
  }, []);

  useEffect(() => {
    window.addEventListener(AUTH_LOGOUT_EVENT, logout);
    return () => window.removeEventListener(AUTH_LOGOUT_EVENT, logout);
  }, [logout]);

  /**
   * Step 1 — Redirect to Keycloak login page with PKCE challenge.
   * Called when user clicks "Sign In".
   */
  const initiateLogin = useCallback(async () => {
    const { codeVerifier, codeChallenge } = await generatePkce();
    const state = generateState();

    sessionStorage.setItem(PKCE_VERIFIER_KEY, codeVerifier);
    sessionStorage.setItem(PKCE_STATE_KEY, state);

    const params = new URLSearchParams({
      response_type:         'code',
      client_id:             KC_CLIENT_ID,
      redirect_uri:          KC_REDIRECT_URI,
      scope:                 'openid profile email',
      state,
      code_challenge:        codeChallenge,
      code_challenge_method: 'S256',
    });

    window.location.href = `${KC_AUTH_URL}?${params}`;
  }, []);

  /**
   * Step 2 — Handle the callback from Keycloak (/auth/callback).
   * Exchanges the authorization code for tokens.
   */
  const handleCallback = useCallback(async (code, returnedState) => {
    const storedState    = sessionStorage.getItem(PKCE_STATE_KEY);
    const codeVerifier   = sessionStorage.getItem(PKCE_VERIFIER_KEY);

    sessionStorage.removeItem(PKCE_STATE_KEY);
    sessionStorage.removeItem(PKCE_VERIFIER_KEY);

    if (!storedState || returnedState !== storedState) {
      throw new Error('Invalid state parameter — possible CSRF attack');
    }
    if (!codeVerifier) {
      throw new Error('Missing PKCE verifier');
    }

    const { data } = await exchangeCode({ code, codeVerifier });

    storageService.setAccessToken(data.access_token);
    storageService.setRefreshToken(data.refresh_token);
    if (data.id_token) storageService.setIdToken(data.id_token);

    const userData = decodeUser(data.access_token);
    storageService.setUser(userData);
    setUser(userData);
    return userData;
  }, []);

  return (
    <AuthContext.Provider value={{ user, initiateLogin, handleCallback, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
