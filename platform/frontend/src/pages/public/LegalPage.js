import { Link } from 'react-router-dom';
import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import '../../styles/website/website.css';
import Container from '../../components/common/Container';
import Logo from '../../components/common/Logo';

/** Placeholder for Privacy / Terms until the real documents are provided. No legal text is invented. */
export default function LegalPage({ kind }) {
  const { t } = useTranslation();
  const title = t(kind === 'terms' ? 'landing.legal.termsTitle' : 'landing.legal.privacyTitle');
  useEffect(() => { document.title = `${title} | WorkSuite`; }, [title]);
  return (
    <div className="ws-site">
      <Container className="ws-legal">
        <Logo />
        <main id="main">
          <h1>{title}</h1>
          <p>{t('landing.legal.body')}</p>
          <Link className="ws-btn ws-btn--secondary" to="/">{t('landing.legal.back')}</Link>
        </main>
      </Container>
    </div>
  );
}