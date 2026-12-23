/**
 * PKCE (Proof Key for Code Exchange) utilities.
 * Uses the browser's native Web Crypto API — no external dependencies.
 * RFC 7636 compliant.
 */

function base64UrlEncode(buffer) {
  return btoa(String.fromCharCode(...new Uint8Array(buffer)))
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=/g, '');
}

export async function generatePkce() {
  // 32 random bytes → 43-char base64url verifier (within RFC 7636 43–128 char range)
  const verifierBytes = crypto.getRandomValues(new Uint8Array(32));
  const codeVerifier = base64UrlEncode(verifierBytes);

  const challengeBytes = await crypto.subtle.digest(
    'SHA-256',
    new TextEncoder().encode(codeVerifier)
  );
  const codeChallenge = base64UrlEncode(challengeBytes);

  return { codeVerifier, codeChallenge };
}

export function generateState() {
  return base64UrlEncode(crypto.getRandomValues(new Uint8Array(16)));
}
