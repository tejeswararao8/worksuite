import { useTranslation } from 'react-i18next';
import { ArrowLeftRight, CalendarOff, Hourglass, TrendingUp, UserCheck, UserPlus, UserRoundCheck, Users } from 'lucide-react';
import { useDashboard } from '../../hooks/useDashboard';
import { CHART_COLORS } from '../../constants/chartTheme';
import { errorInfo } from '../../utils/apiError';
import AttentionList from './AttentionList';
import ChartCard from './ChartCard';
import { DonutChart, HBarChart, TrendChart } from './charts';
import KpiCard from './KpiCard';

const pretty = (s) => String(s || '').toLowerCase().replace(/_/g, ' ').replace(/^\w/, (c) => c.toUpperCase());

/**
 * Organisation-wide analytics (existing HR dashboard widgets). The data comes from endpoints that require HR read access,
 * so for employees without it (403) the whole section is simply not rendered; any other failure is shown on its card.
 */
export default function OrganizationOverview() {
  const { t } = useTranslation();
  const { stats, departments, branches, joining, attendance } = useDashboard();
  if (stats.isError && errorInfo(stats.error).status === 403) return null;

  const s = stats.data || {};
  const total = s.totalEmployees ?? 0;
  const activePct = total ? Math.round(((s.activeEmployees ?? 0) / total) * 100) : 0;

  const statusItems = [
    { name: t('shell.dashboard.statusActive'), value: s.activeEmployees ?? 0, color: CHART_COLORS.emerald },
    { name: t('shell.dashboard.statusProbation'), value: s.onProbation ?? 0, color: CHART_COLORS.amber },
    { name: t('shell.dashboard.statusOnLeave'), value: s.onLeave ?? 0, color: CHART_COLORS.sky },
    { name: t('shell.dashboard.statusResigned'), value: s.resigned ?? 0, color: CHART_COLORS.slate },
  ];
  const statusTotal = statusItems.reduce((n, i) => n + i.value, 0);
  const assetItems = [
    { name: t('shell.dashboard.assetsAvailable'), value: s.availableAssets ?? 0, color: CHART_COLORS.emerald },
    { name: t('shell.dashboard.assetsAssigned'), value: s.assignedAssets ?? 0, color: CHART_COLORS.indigo },
  ];
  const assetTotal = assetItems.reduce((n, i) => n + i.value, 0);
  const attentionItems = [
    { id: 'transfers', to: '/transfers', icon: ArrowLeftRight, label: t('shell.dashboard.attnTransfers'), count: s.pendingTransfers ?? 0 },
    { id: 'promotions', to: '/promotions', icon: TrendingUp, label: t('shell.dashboard.attnPromotions'), count: s.pendingPromotions ?? 0 },
    { id: 'probation', to: '/probation', icon: Hourglass, label: t('shell.dashboard.attnProbation'), count: s.probationEndingSoon ?? 0 },
    { id: 'onboarding', to: '/onboarding', icon: UserPlus, label: t('shell.dashboard.attnOnboarding'), count: s.employeesInOnboarding ?? 0 },
  ];
  const att = attendance.data;
  const attItems = (att?.statuses || []).map((x) => ({ name: pretty(x.name), value: x.count }));

  return (
    <section aria-labelledby="org-overview" className="mt-10">
      <div className="mb-4">
        <h2 id="org-overview" className="text-lg font-semibold tracking-tight text-ink">{t('workspace.dashboard.orgTitle')}</h2>
        <p className="mt-0.5 text-sm text-slate-500">{t('workspace.dashboard.orgDesc')}</p>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <KpiCard label={t('dashboard.totalEmployees')} value={s.totalEmployees} hint={t('shell.dashboard.subTotal')} icon={Users} tone="indigo" loading={stats.isLoading} />
        <KpiCard label={t('dashboard.activeEmployees')} value={s.activeEmployees} hint={total ? t('shell.dashboard.subActive', { pct: activePct }) : undefined} icon={UserRoundCheck} tone="emerald" loading={stats.isLoading} delay={60} />
        <KpiCard label={t('dashboard.onProbation')} value={s.onProbation} hint={t('shell.dashboard.subProbation')} icon={UserCheck} tone="amber" loading={stats.isLoading} delay={120} />
        <KpiCard label={t('shell.dashboard.onLeave')} value={s.onLeave} hint={t('shell.dashboard.subOnLeave')} icon={CalendarOff} tone="sky" loading={stats.isLoading} delay={180} />
      </div>

      <div className="mt-5 space-y-5">
        <div className="grid gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <ChartCard
              title={t('dashboard.headcountByDept')} subtitle={t('shell.dashboard.employees')}
              loading={departments.isLoading} error={departments.isError} onRetry={departments.refetch} empty={!departments.data?.length} bodyClassName="min-h-[260px]"
            >
              <HBarChart data={(departments.data || []).slice(0, 8)} color={CHART_COLORS.indigo} valueLabel={t('shell.dashboard.employees')} />
            </ChartCard>
          </div>
          <ChartCard title={t('shell.dashboard.statusMix')} loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch} empty={!statusTotal} bodyClassName="min-h-[260px]">
            <DonutChart items={statusItems} centerValue={statusTotal.toLocaleString()} centerLabel={t('shell.dashboard.employees')} />
          </ChartCard>
        </div>
        <div className="grid gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <ChartCard
              title={t('dashboard.joiningTrend')} subtitle={t('shell.dashboard.last12')} loading={joining.isLoading} error={joining.isError} onRetry={joining.refetch}
              empty={!joining.data?.length || joining.data.every((d) => d.value === 0)} bodyClassName="min-h-[240px]"
            >
              <TrendChart data={joining.data || []} valueLabel={t('shell.dashboard.newJoiners')} />
            </ChartCard>
          </div>
          <ChartCard title={t('dashboard.assetUtilization')} loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch} empty={!assetTotal} bodyClassName="min-h-[240px]">
            <DonutChart items={assetItems} centerValue={assetTotal.toLocaleString()} centerLabel={t('shell.dashboard.assetsTotal')} />
          </ChartCard>
        </div>
        <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
          <ChartCard title={t('dashboard.headcountByBranch')} subtitle={t('shell.dashboard.employees')} loading={branches.isLoading} error={branches.isError} onRetry={branches.refetch} empty={!branches.data?.length} bodyClassName="min-h-[220px]">
            <HBarChart data={(branches.data || []).slice(0, 6)} color={CHART_COLORS.sky} valueLabel={t('shell.dashboard.employees')} />
          </ChartCard>
          <ChartCard
            title={t('shell.dashboard.attendanceMonth')}
            subtitle={att?.total ? `${att.total.toLocaleString()} ${t('shell.dashboard.attendanceRecords')} \u00b7 ${t('shell.dashboard.lateArrivals')}: ${att.late} (${att.latePercent}%)` : undefined}
            loading={attendance.isLoading} error={attendance.isError} onRetry={attendance.refetch} empty={!att?.total} bodyClassName="min-h-[220px]"
          >
            <DonutChart items={attItems} centerValue={att?.total?.toLocaleString()} centerLabel={t('shell.dashboard.attendanceRecords')} />
          </ChartCard>
          <div className="md:col-span-2 xl:col-span-1">
            <ChartCard title={t('shell.dashboard.attention')} loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch} bodyClassName="min-h-[220px]">
              <AttentionList items={attentionItems} />
            </ChartCard>
          </div>
        </div>
      </div>
    </section>
  );
}
