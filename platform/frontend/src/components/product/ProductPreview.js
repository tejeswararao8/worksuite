import { useTranslation } from 'react-i18next';
import MockWindow from './MockWindow';
import PortalMockup from './PortalMockup';

const ROWS = [
  ['AK', 'a', 'engineering', 'active'],
  ['RM', 'b', 'design', 'onboarding'],
  ['SN', 'c', 'finance', 'active'],
  ['DP', 'd', 'people', 'onLeave'],
  ['LT', 'e', 'engineering', 'active'],
];

function OpsPreview({ t }) {
  return (
    <div className="ws-table">
      <div className="ws-table__head"><span>{t('landing.mock.employee')}</span><span>{t('landing.mock.department')}</span><span>{t('landing.mock.status')}</span></div>
      {ROWS.map(([ini, tone, dept, status]) => (
        <div className="ws-table__row" key={ini}>
          <span><i className={`ws-avatar ws-avatar--${tone}`}>{ini}</i><b /></span>
          <span>{t(`landing.mock.${dept}`)}</span>
          <span><em className={`ws-pill ws-pill--${status}`}>{t(`landing.mock.${status}`)}</em></span>
        </div>
      ))}
    </div>
  );
}

function WorkforcePreview({ t }) {
  const days = t('landing.mock.week', { returnObjects: true });
  const grid = [[1, 1, 1, 1, 0], [1, 2, 1, 1, 1], [1, 1, 0, 1, 1], [3, 3, 3, 1, 1], [1, 1, 1, 2, 1]];
  return (
    <div className="ws-board">
      <div className="ws-board__days">{days.map((d) => <span key={d}>{d}</span>)}</div>
      {grid.map((row, r) => (
        <div className="ws-board__row" key={r}>
          <i className={`ws-avatar ws-avatar--${'abcde'[r]}`} />
          {row.map((c, i) => <span key={i} className={`ws-cell ws-cell--${c}`} />)}
        </div>
      ))}
      <div className="ws-board__legend">
        <span><i className="ws-cell ws-cell--1" />{t('landing.mock.presentToday')}</span>
        <span><i className="ws-cell ws-cell--2" />{t('landing.mock.pending')}</span>
        <span><i className="ws-cell ws-cell--3" />{t('landing.mock.onLeave')}</span>
      </div>
    </div>
  );
}

function AnalyticsPreview({ t }) {
  const hc = [62, 44, 30, 22];
  return (
    <div className="ws-analytics">
      <div className="ws-card-mini">
        <div className="ws-card-mini__head">{t('landing.mock.reportHeadcount')}</div>
        {hc.map((w, i) => (
          <div className="ws-hbar" key={i}><span style={{ width: `${w + 30}%`, '--i': i }} /></div>
        ))}
      </div>
      <div className="ws-card-mini">
        <div className="ws-card-mini__head">{t('landing.mock.reportTrend')}</div>
        <svg viewBox="0 0 200 70" className="ws-line" preserveAspectRatio="none">
          <defs>
            <linearGradient id="ws-line-g" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0" stopColor="#245bff" stopOpacity=".3" /><stop offset="1" stopColor="#245bff" stopOpacity="0" />
            </linearGradient>
          </defs>
          <path d="M0 52 L30 44 L60 48 L90 30 L120 36 L150 18 L200 22 L200 70 L0 70Z" fill="url(#ws-line-g)" />
          <path d="M0 52 L30 44 L60 48 L90 30 L120 36 L150 18 L200 22" fill="none" stroke="#245bff" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      </div>
      <div className="ws-card-mini ws-card-mini--wide">
        <div className="ws-card-mini__head">{t('landing.mock.reportLeave')}</div>
        <div className="ws-stack"><span style={{ flex: 5 }} /><span style={{ flex: 3 }} /><span style={{ flex: 2 }} /></div>
      </div>
    </div>
  );
}

/** Switchable showcase preview. `kind`: ops | workforce | experience | analytics */
export default function ProductPreview({ kind }) {
  const { t } = useTranslation();
  if (kind === 'experience') return <PortalMockup />;
  return (
    <MockWindow searchPlaceholder={t('landing.mock.search')}>
      <div className="ws-preview-body">
        {kind === 'ops' && <OpsPreview t={t} />}
        {kind === 'workforce' && <WorkforcePreview t={t} />}
        {kind === 'analytics' && <AnalyticsPreview t={t} />}
      </div>
    </MockWindow>
  );
}