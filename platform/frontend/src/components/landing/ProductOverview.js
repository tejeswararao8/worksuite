import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import Reveal from '../common/Reveal';
import SectionHeader from '../common/SectionHeader';
import { OVERVIEW_GROUPS } from './landingData';

export default function ProductOverview() {
  const { t } = useTranslation();
  return (
    <section id="overview" className="ws-section ws-section--white" aria-labelledby="ws-overview-title">
      <Container className="ws-overview">
        <div className="ws-overview__intro">
          <SectionHeader
            id="ws-overview-title"
            eyebrow={t('landing.overview.eyebrow')}
            title={t('landing.overview.title')}
            description={t('landing.overview.desc')}
          />
        </div>
        <div className="ws-overview__groups">
          {OVERVIEW_GROUPS.map((g, gi) => (
            <Reveal key={g.key} delay={gi * 70} className="ws-group">
              <div className="ws-group__head">
                <span className="ws-group__num" aria-hidden="true">0{gi + 1}</span>
                <div>
                  <h3>{t(`landing.overview.groups.${g.key}.t`)}</h3>
                  <p>{t(`landing.overview.groups.${g.key}.d`)}</p>
                </div>
              </div>
              <ul className="ws-group__list">
                {g.modules.map(([key, Icon]) => (
                  <li key={key}>
                    <span className="ws-group__icon" aria-hidden="true"><Icon size={18} /></span>
                    <span><b>{t(`landing.overview.modules.${key}.t`)}</b><small>{t(`landing.overview.modules.${key}.d`)}</small></span>
                  </li>
                ))}
              </ul>
            </Reveal>
          ))}
        </div>
      </Container>
    </section>
  );
}