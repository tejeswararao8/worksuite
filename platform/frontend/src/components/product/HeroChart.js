import { useTranslation } from 'react-i18next';

const LINE = 'M0 78 C28 78 56 52 90 52 S152 66 180 62 S244 26 270 28 S330 44 360 40';

/** Attendance area chart. The line draws itself once (CSS), the peak marker fades in after. */
export default function HeroChart() {
  const { t } = useTranslation();
  const days = t('landing.mock.week', { returnObjects: true });
  return (
    <div className="ws-hc">
      <div className="ws-hc__head">
        <span>{t('landing.hd.chart.title')}</span>
        <span className="ws-hc__legend">
          <i className="ws-hc__dot" />{t('landing.mock.attendance')}
          <i className="ws-hc__dot ws-hc__dot--dash" />{t('landing.hd.chart.target')}
        </span>
      </div>
      <div className="ws-hc__plot">
        <svg viewBox="0 0 360 110" preserveAspectRatio="none" className="ws-hc__svg" focusable="false">
          <defs>
            <linearGradient id="ws-hc-area" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0" stopColor="#245bff" stopOpacity=".28" />
              <stop offset="1" stopColor="#245bff" stopOpacity="0" />
            </linearGradient>
            <linearGradient id="ws-hc-line" x1="0" y1="0" x2="1" y2="0">
              <stop offset="0" stopColor="#245bff" />
              <stop offset="1" stopColor="#6d5dfb" />
            </linearGradient>
          </defs>
          {[22, 52, 82].map((y) => <line key={y} x1="0" x2="360" y1={y} y2={y} stroke="#e8eef8" strokeWidth="1" />)}
          <line x1="0" x2="360" y1="46" y2="46" stroke="#94a3b8" strokeWidth="1" strokeDasharray="4 4" />
          <path className="ws-hc__area" d={`${LINE} L360 110 L0 110Z`} fill="url(#ws-hc-area)" />
          <path className="ws-hc__line" d={LINE} pathLength="1" fill="none" stroke="url(#ws-hc-line)" strokeWidth="3" strokeLinecap="round" />
        </svg>
        <span className="ws-hc__marker" />
        <span className="ws-hc__tip">96% <small>{t('landing.hd.chart.tip')}</small></span>
      </div>
      <div className="ws-hc__axis">{days.map((d) => <span key={d}>{d}</span>)}</div>
    </div>
  );
}