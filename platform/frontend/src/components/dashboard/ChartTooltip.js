/** Consistent tooltip for recharts. `valueLabel` names the measured value. */
export default function ChartTooltip({ active, payload, label, valueLabel }) {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-lg bg-slate-900 px-3 py-2 text-xs shadow-xl">
      {(label ?? payload[0].name) && <p className="mb-1 font-medium text-slate-300">{label ?? payload[0].name}</p>}
      {payload.map((p) => (
        <p key={p.dataKey || p.name} className="flex items-center gap-2 font-semibold text-white">
          <span className="h-2 w-2 rounded-full" style={{ background: p.color || p.payload?.fill }} aria-hidden="true" />
          {Number(p.value).toLocaleString()} {valueLabel && <span className="font-normal text-slate-400">{valueLabel}</span>}
        </p>
      ))}
    </div>
  );
}