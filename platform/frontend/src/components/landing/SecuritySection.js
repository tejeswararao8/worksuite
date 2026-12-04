import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import Reveal from '../common/Reveal';
import SectionHeader from '../common/SectionHeader';
import { SECURITY_ICONS } from './landingData';

export default function SecuritySection() {
  const { t } = useTranslation();
  const items = t('landing.security.items', { returnObjects: true });
  return (
    <section id="security" className="ws-section ws-section--white" aria-labelledby="ws-sec-title">
      <Container className="ws-sec">
        <div className="ws-sec__intro">
          <SectionHeader
            id="ws-sec-title"
            eyebrow={t('landing.security.eyebrow')}
            title={t('landing.security.title')}
            description={t('landing.security.desc')}
          />
          <p className="ws-sec__note">{t('landing.security.note')}</p>
        </div>
        <ul className="ws-sec__list">
          {items.map((it, i) => {
            const Icon = SECURITY_ICONS[i];
            return (
              <Reveal as="li" key={it.t} delay={i * 60}>
                <span className="ws-sec__icon" aria-hidden="true"><Icon size={20} /></span>
                <span><b>{it.t}</b><small>{it.d}</small></span>
              </Reveal>
            );
          })}
        </ul>
      </Container>
    </section>
  );
}