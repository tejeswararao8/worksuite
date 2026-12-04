import {
  Area, AreaChart, Bar, BarChart, CartesianGrid, Cell, LabelList, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis,
} from 'recharts';
import { AXIS_TICK, CHART_COLORS, CHART_SERIES, GRID_STROKE } from '../../constants/chartTheme';
import ChartTooltip from './ChartTooltip';

const clip = (s, n = 16) => (s && s.length > n ? `${s.slice(0, n - 1)}…` : s);

/** Horizontal bar chart for ranked categories (headcount by department / branch). */
export function HBarChart({ data, color = CHART_COLORS.indigo, valueLabel }) {
  return (
    <div dir="ltr" className="h-full w-full"><ResponsiveContainer width="100%" height="100%">
      <BarChart data={data} layout="vertical" margin={{ top: 0, right: 36, left: 0, bottom: 0 }} barCategoryGap="28%">
        <CartesianGrid horizontal={false} stroke={GRID_STROKE} />
        <XAxis type="number" hide />
        <YAxis type="category" dataKey="name" width={112} tickLine={false} axisLine={false} tick={AXIS_TICK} tickFormatter={(v) => clip(v)} />
        <Tooltip cursor={{ fill: 'rgba(79,70,229,0.06)' }} content={<ChartTooltip valueLabel={valueLabel} />} />
        <Bar dataKey="count" fill={color} radius={[0, 6, 6, 0]} maxBarSize={22} isAnimationActive animationDuration={700}>
          <LabelList dataKey="count" position="right" style={{ fontSize: 12, fill: '#334155', fontWeight: 600 }} />
        </Bar>
      </BarChart>
    </ResponsiveContainer></div>
  );
}

/** Monthly trend area chart. */
export function TrendChart({ data, color = CHART_COLORS.indigo, valueLabel }) {
  return (
    <div dir="ltr" className="h-full w-full"><ResponsiveContainer width="100%" height="100%">
      <AreaChart data={data} margin={{ top: 8, right: 8, left: -18, bottom: 0 }}>
        <defs>
          <linearGradient id="dash-trend" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stopColor={color} stopOpacity={0.22} />
            <stop offset="100%" stopColor={color} stopOpacity={0} />
          </linearGradient>
        </defs>
        <CartesianGrid vertical={false} stroke={GRID_STROKE} />
        <XAxis dataKey="month" tickLine={false} axisLine={false} tick={AXIS_TICK} tickFormatter={(m) => String(m).split(' ')[0]} minTickGap={12} />
        <YAxis allowDecimals={false} tickLine={false} axisLine={false} tick={AXIS_TICK} />
        <Tooltip cursor={{ stroke: '#CBD5E1' }} content={<ChartTooltip valueLabel={valueLabel} />} />
        <Area type="monotone" dataKey="value" stroke={color} strokeWidth={2.5} fill="url(#dash-trend)" dot={false} activeDot={{ r: 5, strokeWidth: 2, stroke: '#fff' }} animationDuration={800} />
      </AreaChart>
    </ResponsiveContainer></div>
  );
}

/** Donut with an aligned legend. `items`: [{ name, value, color? }] */
export function DonutChart({ items, centerLabel, centerValue }) {
  return (
    <div className="flex h-full flex-col gap-3">
      <div className="relative min-h-[140px] flex-1">
        <div dir="ltr" className="h-full w-full"><ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie data={items} dataKey="value" nameKey="name" innerRadius="62%" outerRadius="88%" paddingAngle={items.length > 1 ? 2 : 0} stroke="none" animationDuration={700}>
              {items.map((it, i) => <Cell key={it.name} fill={it.color || CHART_SERIES[i % CHART_SERIES.length]} />)}
            </Pie>
            <Tooltip content={<ChartTooltip />} />
          </PieChart>
        </ResponsiveContainer></div>
        {centerValue != null && (
          <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
            <span className="text-2xl font-semibold tabular-nums text-slate-900">{centerValue}</span>
            {centerLabel && <span className="text-xs text-slate-500">{centerLabel}</span>}
          </div>
        )}
      </div>
      <ul className="grid grid-cols-2 gap-x-4 gap-y-1.5">
        {items.map((it, i) => (
          <li key={it.name} className="flex items-center justify-between gap-2 text-xs">
            <span className="flex min-w-0 items-center gap-2 text-slate-600">
              <span className="h-2.5 w-2.5 shrink-0 rounded-sm" style={{ background: it.color || CHART_SERIES[i % CHART_SERIES.length] }} aria-hidden="true" />
              <span className="truncate">{it.name}</span>
            </span>
            <span className="font-semibold tabular-nums text-slate-800">{it.value.toLocaleString()}</span>
          </li>
        ))}
      </ul>
    </div>
  );
}