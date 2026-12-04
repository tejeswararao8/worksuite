import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import Reveal from '../common/Reveal';
import SectionHeader from '../common/SectionHeader';
import PortalMockup from '../product/PortalMockup';
import { EXPERIENCE_ICONS } from './landingData';

export default function EmployeeExperience() {
  const { t } = useTranslation();
  const items = t('landing.experience.items', { returnObjects: true });
  return (
    <section id="experience" className="ws-section ws-section--white" aria-labelledby="ws-exp-title">
      <Container className="ws-exp">
        <div className="ws-exp__visual">
          <Reveal><div className="ws-exp__stage"><PortalMockup /></div></Reveal>
        </div>
        <div className="ws-exp__copy">
          <SectionHeader
            id="ws-exp-title"
            eyebrow={t('landing.experience.eyebrow')}
            title={t('landing.experience.title')}
            description={t('landing.experience.desc')}
            badgeVariant="violet"
          />
          <ul className="ws-exp__list">
            {items.map((it, i) => {
              const Icon = EXPERIENCE_ICONS[i];
              return (
                <Reveal as="li" key={it.t} delay={(i % 4) * 60}>
                  <span className="ws-exp__icon" aria-hidden="true"><Icon size={18} /></span>
                  <span><b>{it.t}</b><small>{it.d}</small></span>
                </Reveal>
              );
            })}
          </ul>
        </div>
      </Container>
    </section>
  );
}