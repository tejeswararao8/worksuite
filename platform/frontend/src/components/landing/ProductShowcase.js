import { useState } from 'react';
import { Check, Users, CalendarCheck, Sparkles, BarChart3 } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import Button from '../common/Button';
import Container from '../common/Container';
import SectionHeader from '../common/SectionHeader';
import Tabs from '../common/Tabs';
import ProductPreview from '../product/ProductPreview';

const TABS = [
  { id: 'ops', icon: Users },
  { id: 'workforce', icon: CalendarCheck },
  { id: 'experience', icon: Sparkles },
  { id: 'analytics', icon: BarChart3 },
];

export default function ProductShowcase({ onRequestDemo }) {
  const { t } = useTranslation();
  const [active, setActive] = useState('ops');
  const tabs = TABS.map((x) => ({ ...x, label: t(`landing.showcase.tabs.${x.id}.label`) }));
  const base = `landing.showcase.tabs.${active}`;
  const points = t(`${base}.points`, { returnObjects: true });

  return (
    <section id="showcase" className="ws-section ws-section--tint" aria-labelledby="ws-showcase-title">
      <Container>
        <SectionHeader
          align="center"
          id="ws-showcase-title"
          eyebrow={t('landing.showcase.eyebrow')}
          title={t('landing.showcase.title')}
          description={t('landing.showcase.desc')}
        />
        <Tabs idPrefix="ws-showcase" tabs={tabs} active={active} onChange={setActive} label={t('landing.showcase.title')} className="ws-tabs--pill" />
        <div role="tabpanel" id="ws-showcase-panel" aria-labelledby={`ws-showcase-tab-${active}`} className="ws-showcase" key={active}>
          <div className="ws-showcase__copy">
            <h3>{t(`${base}.title`)}</h3>
            <p>{t(`${base}.desc`)}</p>
            <ul className="ws-checklist">
              {points.map((p) => (
                <li key={p}><span><Check size={12} aria-hidden="true" /></span>{p}</li>
              ))}
            </ul>
            <Button arrow variant="secondary" onClick={onRequestDemo}>{t(`${base}.cta`)}</Button>
          </div>
          <div className="ws-showcase__visual"><ProductPreview kind={active} /></div>
        </div>
      </Container>
    </section>
  );
}