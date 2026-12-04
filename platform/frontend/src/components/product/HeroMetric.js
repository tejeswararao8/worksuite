import { useCountUp } from '../../hooks/useCountUp';

/** KPI tile with a count-up value. `value` is numeric; format via decimals/suffix. */
export default function HeroMetric({ label, value, decimals = 0, suffix = '', delta, tone = 'blue', delay = 0, children }) {
  const n = useCountUp(value, { decimals, delay, duration: 1500 });
  const text = n.toLocaleString(undefined, { minimumFractionDigits: decimals, maximumFractionDigits: decimals });
  return (
    <div className={`ws-hm ws-hm--${tone}`}>
      <span className="ws-hm__label">{label}</span>
      <span className="ws-hm__value">{text}{suffix}</span>
      {delta && <span className="ws-hm__delta">{delta}</span>}
      {children}
    </div>
  );
}