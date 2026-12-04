import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { ArrowLeftRight, CalendarOff, RefreshCw, TrendingUp, UserCheck, UserPlus, Users, UserRoundCheck, Hourglass } from 'lucide-react';
import { useDashboard } from '../../hooks/useDashboard';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import KpiCard from '../../components/dashboard/KpiCard';
import ChartCard from '../../components/dashboard/ChartCard';
import AttentionList from '../../components/dashboard/AttentionList';
import { DonutChart, HBarChart, TrendChart } from '../../components/dashboard/charts';
import { CHART_COLORS } from '../../constants/chartTheme';

const pretty = (s) => String(s || '').toLowerCase().replace(/_/g, ' ').replace(/^\w/, (c) => c.toUpperCase());
const nameFromEmail = (email) => {
  const first = String(email || '').split('@')[0].split(/[._-]/)[0];
  return first ? first[0].toUpperCase() + first.slice(1) : '';
};

export default function DashboardPage() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const { currentLang } = useLanguage();
  const { stats, departments, branches, joining, attendance, refreshAll, isFetching } = useDashboard();
  const s = stats.data || {};

  const hour = new Date().getHours();
  const greeting = hour < 12 ? 'greetingMorning' : hour < 18 ? 'greetingAfternoon' : 'greetingEvening';
  const today = useMemo(
    () => new Intl.DateTimeFormat(currentLang, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' }).format(new Date()),
    [currentLang],
  );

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
    <div className="flex flex-col gap-6 lg:min-h-[calc(100vh-var(--topbar-h)-4rem)]">
      {/* Header */}
      <div className="animate-rise flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight text-slate-900">
            {t(`shell.dashboard.${greeting}`)}{nameFromEmail(user?.email) && `, ${nameFromEmail(user?.email)}`}
          </h2>
          <p className="mt-1 text-sm text-slate-500">{t('shell.dashboard.subtitle')}</p>
        </div>
        <div className="flex items-center gap-3">
          <span className="hidden rounded-lg border border-slate-200 bg-white px-3 py-2 text-xs font-medium text-slate-600 sm:block">{today}</span>
          <button
            type="button"
            onClick={refreshAll}
            disabled={isFetching}
            className="inline-flex h-9 items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 text-xs font-medium text-slate-700 outline-none transition-colors hover:bg-slate-50 focus-visible:ring-2 focus-visible:ring-indigo-500 disabled:opacity-60"
          >
            <RefreshCw size={14} className={isFetching ? 'animate-spin' : ''} aria-hidden="true" /> {t('shell.dashboard.refresh')}
          </button>
        </div>
      </div>

      {/* KPIs */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <KpiCard label={t('dashboard.totalEmployees')} value={s.totalEmployees} hint={t('shell.dashboard.subTotal')} icon={Users} tone="indigo" loading={stats.isLoading} delay={0} />
        <KpiCard label={t('dashboard.activeEmployees')} value={s.activeEmployees} hint={total ? t('shell.dashboard.subActive', { pct: activePct }) : undefined} icon={UserRoundCheck} tone="emerald" loading={stats.isLoading} delay={60} />
        <KpiCard label={t('dashboard.onProbation')} value={s.onProbation} hint={t('shell.dashboard.subProbation')} icon={UserCheck} tone="amber" loading={stats.isLoading} delay={120} />
        <KpiCard label={t('shell.dashboard.onLeave')} value={s.onLeave} hint={t('shell.dashboard.subOnLeave')} icon={CalendarOff} tone="sky" loading={stats.isLoading} delay={180} />
      </div>

      {/* Charts: rows share the remaining height, so the page fills the viewport without placeholder widgets. */}
      <div className="flex flex-1 flex-col gap-5">
        <div className="grid flex-1 gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <ChartCard
              title={t('dashboard.headcountByDept')} subtitle={t('shell.dashboard.employees')}
              loading={departments.isLoading} error={departments.isError} onRetry={departments.refetch} empty={!departments.data?.length}
              bodyClassName="min-h-[260px]"
            >
              <HBarChart data={(departments.data || []).slice(0, 8)} color={CHART_COLORS.indigo} valueLabel={t('shell.dashboard.employees')} />
            </ChartCard>
          </div>
          <ChartCard
            title={t('shell.dashboard.statusMix')}
            loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch} empty={!statusTotal}
            bodyClassName="min-h-[260px]"
          >
            <DonutChart items={statusItems} centerValue={statusTotal.toLocaleString()} centerLabel={t('shell.dashboard.employees')} />
          </ChartCard>
        </div>

        <div className="grid flex-1 gap-5 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <ChartCard
              title={t('dashboard.joiningTrend')} subtitle={t('shell.dashboard.last12')}
              loading={joining.isLoading} error={joining.isError} onRetry={joining.refetch}
              empty={!joining.data?.length || joining.data.every((d) => d.value === 0)}
              bodyClassName="min-h-[240px]"
            >
              <TrendChart data={joining.data || []} valueLabel={t('shell.dashboard.newJoiners')} />
            </ChartCard>
          </div>
          <ChartCard
            title={t('dashboard.assetUtilization')}
            loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch} empty={!assetTotal}
            bodyClassName="min-h-[240px]"
          >
            <DonutChart items={assetItems} centerValue={assetTotal.toLocaleString()} centerLabel={t('shell.dashboard.assetsTotal')} />
          </ChartCard>
        </div>

        <div className="grid flex-1 gap-5 md:grid-cols-2 xl:grid-cols-3">
          <ChartCard
            title={t('dashboard.headcountByBranch')} subtitle={t('shell.dashboard.employees')}
            loading={branches.isLoading} error={branches.isError} onRetry={branches.refetch} empty={!branches.data?.length}
            bodyClassName="min-h-[220px]"
          >
            <HBarChart data={(branches.data || []).slice(0, 6)} color={CHART_COLORS.sky} valueLabel={t('shell.dashboard.employees')} />
          </ChartCard>
          <ChartCard
            title={t('shell.dashboard.attendanceMonth')}
            subtitle={att?.total ? `${att.total.toLocaleString()} ${t('shell.dashboard.attendanceRecords')} · ${t('shell.dashboard.lateArrivals')}: ${att.late} (${att.latePercent}%)` : undefined}
            loading={attendance.isLoading} error={attendance.isError} onRetry={attendance.refetch} empty={!att?.total}
            bodyClassName="min-h-[220px]"
          >
            <DonutChart items={attItems} centerValue={att?.total?.toLocaleString()} centerLabel={t('shell.dashboard.attendanceRecords')} />
          </ChartCard>
          <div className="md:col-span-2 xl:col-span-1">
            <ChartCard
              title={t('shell.dashboard.attention')}
              loading={stats.isLoading} error={stats.isError} onRetry={stats.refetch}
              bodyClassName="min-h-[220px]"
            >
              <AttentionList items={attentionItems} />
            </ChartCard>
          </div>
        </div>
      </div>
    </div>
  );
}