// Auth (Keycloak PKCE — Authorization Code Flow)
// No client secret. Public client. RFC 7636 PKCE only.
// Allowlist of trusted Keycloak origins — prevents SSRF via env var manipulation.
const ALLOWED_KC_ORIGINS = ['http://localhost:8080', 'https://auth.yourdomain.com'];

export const KC_URL = process.env.REACT_APP_KC_URL || 'http://localhost:8080';
export const KC_REALM = process.env.REACT_APP_KC_REALM || 'vve-platform';
export const KC_CLIENT_ID = process.env.REACT_APP_KC_CLIENT_ID || 'vve-frontend';
export const KC_REDIRECT_URI = process.env.REACT_APP_KC_REDIRECT_URI || 'http://localhost:3000/auth/callback';

if (!ALLOWED_KC_ORIGINS.includes(KC_URL)) {
  throw new Error(`Untrusted Keycloak URL: ${KC_URL}`);
}

export const KC_TOKEN_URL  = `${KC_URL}/realms/${KC_REALM}/protocol/openid-connect/token`;
export const KC_AUTH_URL   = `${KC_URL}/realms/${KC_REALM}/protocol/openid-connect/auth`;
export const KC_LOGOUT_URL = `${KC_URL}/realms/${KC_REALM}/protocol/openid-connect/logout`;

/**
 * Exchange the authorization code (from Keycloak callback) for tokens.
 * Requires the same codeVerifier used to generate the challenge.
 * No client_secret — public client.
 */
export async function exchangeCode({ code, codeVerifier }) {
  const { default: axios } = await import('axios');
  const params = new URLSearchParams();
  params.append('grant_type',    'authorization_code');
  params.append('client_id',     KC_CLIENT_ID);
  params.append('redirect_uri',  KC_REDIRECT_URI);
  params.append('code',          code);
  params.append('code_verifier', codeVerifier);
  return axios.post(KC_TOKEN_URL, params, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  });
}

/**
 * Refresh the access token using the stored refresh token.
 * No client_secret — public client.
 */
export async function refreshToken({ refreshToken: token }) {
  const { default: axios } = await import('axios');
  const params = new URLSearchParams();
  params.append('grant_type',    'refresh_token');
  params.append('client_id',     KC_CLIENT_ID);
  params.append('refresh_token', token);
  return axios.post(KC_TOKEN_URL, params, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
  });
}
