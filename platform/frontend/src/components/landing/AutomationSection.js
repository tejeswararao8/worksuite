import { useState } from 'react';
import { Info, UserPlus, CalendarCheck, Repeat } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import SectionHeader from '../common/SectionHeader';
import Tabs from '../common/Tabs';

const FLOWS = [
  { id: 'onboarding', icon: UserPlus },
  { id: 'leave', icon: CalendarCheck },
  { id: 'lifecycle', icon: Repeat },
];

export default function AutomationSection() {
  const { t } = useTranslation();
  const [active, setActive] = useState('onboarding');
  const tabs = FLOWS.map((f) => ({ ...f, label: t(`landing.automation.flows.${f.id}.label`) }));
  const steps = t(`landing.automation.flows.${active}.steps`, { returnObjects: true });

  return (
    <section id="automation" className="ws-section ws-dark" aria-labelledby="ws-auto-title">
      <div className="ws-dark__grid" aria-hidden="true" />
      <Container>
        <SectionHeader
          align="center"
          badgeVariant="glass"
          id="ws-auto-title"
          eyebrow={t('landing.automation.eyebrow')}
          title={t('landing.automation.title')}
          description={t('landing.automation.desc')}
        />
        <Tabs idPrefix="ws-auto" tabs={tabs} active={active} onChange={setActive} label={t('landing.automation.title')} className="ws-tabs--pill ws-tabs--dark" />
        <div role="tabpanel" id="ws-auto-panel" aria-labelledby={`ws-auto-tab-${active}`} className="ws-flow" key={active}>
          <p className="ws-flow__desc">{t(`landing.automation.flows.${active}.desc`)}</p>
          <ol className="ws-flow__steps">
            {steps.map((s, i) => (
              <li key={s} style={{ '--i': i }}>
                <span className="ws-flow__node">{i + 1}</span>
                <span className="ws-flow__label">{s}</span>
              </li>
            ))}
          </ol>
          <p className="ws-flow__notice"><Info size={16} aria-hidden="true" />{t('landing.automation.notice')}</p>
        </div>
      </Container>
    </section>
  );
}