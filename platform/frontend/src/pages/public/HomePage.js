import { Suspense, lazy, useCallback, useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { scrollToSection } from '../../utils/scrollToSection';
import '../../styles/website/website.css';
import { useLanguage } from '../../context/LanguageContext';
import { applyLanguageDirection } from '../../i18n';
import SiteFooter from '../../components/common/SiteFooter';
import SiteNavbar from '../../components/common/SiteNavbar';
import HeroSection from '../../components/landing/HeroSection';
import TrustSection from '../../components/landing/TrustSection';

// Below-the-fold sections load in a separate chunk so the hero paints first.
const BelowFold = lazy(() => import('./BelowFold'));
const DemoModal = lazy(() => import('../../components/landing/DemoModal'));

const STRUCTURED_DATA = {
  '@context': 'https://schema.org',
  '@type': 'SoftwareApplication',
  name: 'WorkSuite HRMS',
  applicationCategory: 'BusinessApplication',
  operatingSystem: 'Web',
  description: 'Unified HRMS for core HR, attendance, leave, payroll, performance, recruitment and employee self-service.',
};

export default function HomePage() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const location = useLocation();
  const navigate = useNavigate();
  const [demoOpen, setDemoOpen] = useState(false);
  const openDemo = useCallback(() => setDemoOpen(true), []);
  const closeDemo = useCallback(() => setDemoOpen(false), []);

  // Arriving from another public page (e.g. /login) with a target section or the demo dialog.
  useEffect(() => {
    const { scrollTo, openDemo } = location.state || {};
    if (!scrollTo && !openDemo) return undefined;
    navigate(location.pathname, { replace: true, state: null });
    if (openDemo) { setDemoOpen(true); return undefined; }
    // Sections below the hero load lazily, so wait for the target to exist.
    let tries = 0;
    const timer = setInterval(() => {
      tries += 1;
      if (document.getElementById(scrollTo) || tries > 40) { clearInterval(timer); scrollToSection(scrollTo); }
    }, 100);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // The app only applies document direction when the user changes language; apply it on first load too.
  useEffect(() => { applyLanguageDirection(currentLang); }, [currentLang]);

  useEffect(() => {
    const previous = document.title;
    document.title = t('landing.seo.title');
    const meta = document.querySelector('meta[name="description"]');
    const prevDesc = meta?.getAttribute('content');
    meta?.setAttribute('content', t('landing.seo.description'));
    return () => { document.title = previous; if (meta && prevDesc != null) meta.setAttribute('content', prevDesc); };
  }, [t, currentLang]);

  return (
    <div className="ws-site">
      <a className="ws-skip-link" href="#main">{t('landing.skip')}</a>
      <SiteNavbar onRequestDemo={openDemo} />
      <main id="main" tabIndex={-1}>
        <HeroSection onRequestDemo={openDemo} />
        <TrustSection />
        <Suspense fallback={<div style={{ minHeight: '100vh' }} aria-hidden="true" />}>
          <BelowFold onRequestDemo={openDemo} />
        </Suspense>
      </main>
      <SiteFooter onRequestDemo={openDemo} />
      {demoOpen && (
        <Suspense fallback={null}>
          <DemoModal open={demoOpen} onClose={closeDemo} />
        </Suspense>
      )}
      <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(STRUCTURED_DATA) }} />
    </div>
  );
}