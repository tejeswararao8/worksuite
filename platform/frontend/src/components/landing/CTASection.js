import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';
import Button from '../common/Button';
import Container from '../common/Container';
import Reveal from '../common/Reveal';

export default function CTASection({ onRequestDemo }) {
  const { t } = useTranslation();
  return (
    <section className="ws-cta-wrap" aria-labelledby="ws-cta-title">
      <Container>
        <Reveal className="ws-cta ws-dark">
          <div className="ws-cta__orb" aria-hidden="true" />
          <h2 id="ws-cta-title">{t('landing.cta.title')}</h2>
          <p>{t('landing.cta.text')}</p>
          <div className="ws-cta__actions">
            <Button size="lg" variant="light" arrow to={ROUTES.LOGIN}>{t('landing.cta.primary')}</Button>
            <Button size="lg" variant="outline-light" onClick={onRequestDemo}>{t('landing.cta.demo')}</Button>
          </div>
        </Reveal>
      </Container>
    </section>
  );
}