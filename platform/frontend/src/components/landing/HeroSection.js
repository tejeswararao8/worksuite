import { Layers, Users, ShieldCheck } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';
import Badge from '../common/Badge';
import Button from '../common/Button';
import Container from '../common/Container';
import HeroDashboard from '../product/HeroDashboard';
import TrustIndicator from './TrustIndicator';

const POINT_ICONS = [Layers, Users, ShieldCheck];

export default function HeroSection({ onRequestDemo }) {
  const { t } = useTranslation();
  const points = t('landing.hero.points', { returnObjects: true });
  return (
    <section className="ws-hero" aria-labelledby="ws-hero-title">
      <div className="ws-hero__bg" aria-hidden="true"><i /><i /><i /></div>
      <Container className="ws-hero__grid">
        <div className="ws-hero__copy">
          <div className="ws-enter" style={{ '--d': '0ms' }}><Badge>{t('landing.hero.badge')}</Badge></div>
          <h1 id="ws-hero-title" className="ws-hero__title">
            <span className="ws-enter" style={{ '--d': '80ms' }}>{t('landing.hero.titleA')}</span>{' '}
            <span className="ws-enter ws-text-gradient ws-hero__accent" style={{ '--d': '170ms' }}>{t('landing.hero.titleB')}</span>{' '}
            <span className="ws-enter" style={{ '--d': '260ms' }}>{t('landing.hero.titleC')}</span>
          </h1>
          <p className="ws-hero__text ws-enter" style={{ '--d': '350ms' }}>{t('landing.hero.text')}</p>
          <div className="ws-hero__ctas ws-enter" style={{ '--d': '440ms' }}>
            <Button size="lg" arrow to={ROUTES.LOGIN}>{t('landing.hero.cta')}</Button>
            <Button size="lg" variant="secondary" onClick={onRequestDemo}>{t('landing.hero.demo')}</Button>
          </div>
          <ul className="ws-hero__points ws-enter" style={{ '--d': '520ms' }}>
            {points.map((p, i) => <TrustIndicator key={p} icon={POINT_ICONS[i]}>{p}</TrustIndicator>)}
          </ul>
        </div>
        <div className="ws-hero__visual">
          <HeroDashboard />
        </div>
      </Container>
    </section>
  );
}