import { useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { ROUTES } from '../../constants/routes';

export default function AuthCallbackPage() {
  const { handleCallback } = useAuth();
  const navigate = useNavigate();
  const handled = useRef(false);

  useEffect(() => {
    if (handled.current) return;
    handled.current = true;

    const params = new URLSearchParams(window.location.search);
    const code  = params.get('code');
    const state = params.get('state');
    const error = params.get('error');

    if (error) {
      const desc = params.get('error_description') || error;
      navigate(`${ROUTES.LOGIN}?error=${encodeURIComponent(desc)}`, { replace: true });
      return;
    }

    if (!code || !state) {
      navigate(ROUTES.LOGIN, { replace: true });
      return;
    }

    handleCallback(code, state)
      .then(() => navigate(ROUTES.DASHBOARD, { replace: true }))
      .catch((err) => {
        navigate(`${ROUTES.LOGIN}?error=${encodeURIComponent(err.message)}`, { replace: true });
      });
  }, [handleCallback, navigate]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-indigo-50 to-slate-100">
      <div className="text-center">
        <div className="w-10 h-10 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin mx-auto mb-4" />
        <p className="text-slate-500 text-sm">Completing sign in…</p>
      </div>
    </div>
  );
}
