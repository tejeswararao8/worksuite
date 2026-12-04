import { LayoutDashboard, Users, Clock, CalendarCheck, Wallet, Target } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useTimedFlag } from '../../hooks/useCountUp';
import FloatingNotification from './FloatingNotification';
import HeroApprovalCard from './HeroApprovalCard';
import HeroChart from './HeroChart';
import HeroMetric from './HeroMetric';
import HeroPayrollCard from './HeroPayrollCard';
import HeroProfileCard from './HeroProfileCard';
import MockWindow from './MockWindow';

const RAIL = [LayoutDashboard, Users, Clock, CalendarCheck, Wallet, Target];

/** Hero product composition: one main workspace window with layered, overlapping detail cards. */
export default function HeroDashboard() {
  const { t } = useTranslation();
  const approved = useTimedFlag(2600);

  return (
    <div className="ws-hd">
      <div className="ws-hd__aura" aria-hidden="true" />
      <div className="ws-hd__stage" aria-hidden="true">
        <MockWindow searchPlaceholder={t('landing.mock.search')} className="ws-hd__window">
          <div className="ws-hdm">
            <div className="ws-hdm__rail">
              {RAIL.map((Icon, i) => <span key={i} className={i === 0 ? 'is-active' : ''}><Icon size={16} /></span>)}
            </div>
            <div className="ws-hdm__body">
              <div className="ws-hdm__top">
                <div className="ws-hdm__title">{t('landing.hd.title')} <span className="ws-hdm__live"><i />{t('landing.hd.live')}</span></div>
              </div>
              <div className="ws-hdm__kpis">
                <HeroMetric label={t('landing.hd.kpi.headcount')} value={1248} delta="+2.4%" delay={300} />
                <HeroMetric label={t('landing.hd.kpi.present')} value={94.2} decimals={1} suffix="%" tone="cyan" delay={420} />
                <HeroMetric label={t('landing.hd.kpi.requests')} value={18} tone="violet" delay={540} />
              </div>
              <HeroChart />
              <div className="ws-hdm__row">
                <div className="ws-hdm__panel">
                  <div className="ws-hd__card-head">{t('landing.hd.perf.title')}</div>
                  {[['goals', 78], ['reviews', 64], ['feedback', 86]].map(([k, v], i) => (
                    <div className="ws-perf" key={k}>
                      <span>{t(`landing.hd.perf.${k}`)}<b>{v}%</b></span>
                      <div className="ws-progress"><span style={{ width: `${v}%`, animationDelay: `${900 + i * 140}ms` }} /></div>
                    </div>
                  ))}
                </div>
                <div className="ws-hdm__panel">
                  <div className="ws-hd__card-head">{t('landing.hd.dept.title')}</div>
                  <div className="ws-stack ws-stack--lg"><span style={{ flex: 38 }} /><span style={{ flex: 24 }} /><span style={{ flex: 22 }} /><span style={{ flex: 16 }} /></div>
                  <ul className="ws-legend">
                    {['eng', 'design', 'ops', 'people'].map((k) => <li key={k}><i />{t(`landing.hd.dept.${k}`)}</li>)}
                  </ul>
                </div>
              </div>
            </div>
          </div>
        </MockWindow>
        <HeroApprovalCard approved={approved} />
        <HeroProfileCard />
        <HeroPayrollCard />
        <FloatingNotification show={approved} title={t('landing.hd.notif.title')} text={t('landing.hd.notif.text')} />
      </div>
      <p className="ws-hd__note">{t('landing.mock.sample')}</p>
    </div>
  );
}