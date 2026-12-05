import storageService from '../services/storageService';

/** Read-only view of the current access token's claims (roles, expiry). Never exposes the token itself. */
function claims() {
  try {
    const token = storageService.getAccessToken();
    return token ? JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))) : {};
  } catch {
    return {};
  }
}

export const getTokenRoles = () => claims().realm_access?.roles || [];
export const getTokenExpiry = () => { const e = claims().exp; return e ? new Date(e * 1000) : null; };
/** The only role this codebase defines for approving other people's requests. */
export const canApproveRequests = () => getTokenRoles().includes('HR_ADMIN');