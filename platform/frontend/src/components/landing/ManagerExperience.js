import { useState } from 'react';
import { Check, Building2, UserCog, UserRound, ShieldCheck } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Container from '../common/Container';
import SectionHeader from '../common/SectionHeader';
import Tabs from '../common/Tabs';

const ROLES = [
  { id: 'hr', icon: Building2 },
  { id: 'managers', icon: UserCog },
  { id: 'employees', icon: UserRound },
  { id: 'platform', icon: ShieldCheck },
];

export default function ManagerExperience() {
  const { t } = useTranslation();
  const [active, setActive] = useState('hr');
  const tabs = ROLES.map((r) => ({ ...r, label: t(`landing.roles.items.${r.id}.label`) }));
  const base = `landing.roles.items.${active}`;
  const points = t(`${base}.points`, { returnObjects: true });
  const Icon = ROLES.find((r) => r.id === active).icon;

  return (
    <section id="roles" className="ws-section ws-section--tint" aria-labelledby="ws-roles-title">
      <Container>
        <SectionHeader
          id="ws-roles-title"
          eyebrow={t('landing.roles.eyebrow')}
          title={t('landing.roles.title')}
          description={t('landing.roles.desc')}
        />
        <div className="ws-roles">
          <Tabs idPrefix="ws-roles" tabs={tabs} active={active} onChange={setActive} label={t('landing.roles.title')} orientation="vertical" className="ws-roles__tabs" />
          <div role="tabpanel" id="ws-roles-panel" aria-labelledby={`ws-roles-tab-${active}`} className="ws-roles__panel" key={active}>
            <span className="ws-roles__icon" aria-hidden="true"><Icon size={26} /></span>
            <h3>{t(`${base}.title`)}</h3>
            <p>{t(`${base}.desc`)}</p>
            <ul className="ws-checklist ws-checklist--grid">
              {points.map((p) => (
                <li key={p}><span><Check size={12} aria-hidden="true" /></span>{p}</li>
              ))}
            </ul>
          </div>
        </div>
      </Container>
    </section>
  );
}