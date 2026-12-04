import { useTranslation } from 'react-i18next';
import { useCountUp } from '../../hooks/useCountUp';

const R = 24;
const C = 2 * Math.PI * R;

/** Floating payroll progress card with an animated ring. */
export default function HeroPayrollCard() {
  const { t } = useTranslation();
  const pct = useCountUp(82, { duration: 1600, delay: 700 });
  return (
    <div className="ws-hd__card ws-hd__payroll">
      <div className="ws-pay">
        <svg width="62" height="62" viewBox="0 0 62 62" aria-hidden="true">
          <circle cx="31" cy="31" r={R} fill="none" stroke="#e5ecf8" strokeWidth="7" />
          <circle cx="31" cy="31" r={R} fill="none" stroke="url(#ws-pay-g)" strokeWidth="7" strokeLinecap="round" strokeDasharray={`${(C * pct) / 100} ${C}`} transform="rotate(-90 31 31)" />
          <defs><linearGradient id="ws-pay-g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stopColor="#245bff" /><stop offset="1" stopColor="#06b6d4" /></linearGradient></defs>
        </svg>
        <span className="ws-pay__pct">{Math.round(pct)}%</span>
      </div>
      <div>
        <div className="ws-hd__card-head">{t('landing.hd.payroll.title')}</div>
        <small className="ws-hd__sub">{t('landing.hd.payroll.cycle')}</small>
        <small className="ws-hd__sub ws-hd__sub--ok">{t('landing.hd.payroll.processed')}</small>
      </div>
    </div>
  );
}