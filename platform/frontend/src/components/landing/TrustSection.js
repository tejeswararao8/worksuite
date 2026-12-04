import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import Reveal from '../common/Reveal';
import { TRUST_ICONS } from './landingData';

export default function TrustSection() {
  const { t } = useTranslation();
  const items = t('landing.trust.items', { returnObjects: true });
  return (
    <section className="ws-trust" aria-labelledby="ws-trust-title">
      <Container>
        <Reveal>
          <h2 id="ws-trust-title" className="ws-trust__title">{t('landing.trust.title')}</h2>
          <ul className="ws-trust__list">
            {items.map((it, i) => {
              const Icon = TRUST_ICONS[i];
              return (
                <li key={it.t}>
                  <span className="ws-trust__icon" aria-hidden="true"><Icon size={20} /></span>
                  <span><b>{it.t}</b><small>{it.d}</small></span>
                </li>
              );
            })}
          </ul>
        </Reveal>
      </Container>
    </section>
  );
}