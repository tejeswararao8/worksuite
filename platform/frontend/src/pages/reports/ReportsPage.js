import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  BarChart, Bar, LineChart, Line, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer
} from 'recharts';
import { reportApi, analyticsApi } from '../../api/services';
import { Button, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';
import { downloadBlob, getFileExtension } from '../../utils/download';
import { Download, FileSpreadsheet, FileText, Users, TrendingUp, Clock, DollarSign, Target, Headphones } from 'lucide-react';

const COLORS = ['#6366f1','#22c55e','#f59e0b','#ef4444','#3b82f6','#8b5cf6','#ec4899','#14b8a6'];

const TABS = [
  { key: 'overview',    label: 'Overview' },
  { key: 'headcount',   label: 'Headcount' },
  { key: 'attendance',  label: 'Attendance' },
  { key: 'leave',       label: 'Leave' },
  { key: 'expense',     label: 'Expense' },
  { key: 'recruitment', label: 'Recruitment' },
  { key: 'performance', label: 'Performance' },
  { key: 'exports',     label: 'Exports' },
];

function ChartCard({ title, children, loading }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5">
      <h3 className="text-sm font-semibold text-slate-700 mb-4">{title}</h3>
      {loading ? <div className="flex justify-center py-10"><Spinner /></div> : children}
    </div>
  );
}

function KpiCard({ label, value, icon: Icon, color }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5 flex items-center gap-4">
      <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${color}`}>
        <Icon size={22} className="text-white" />
      </div>
      <div>
        <p className="text-2xl font-bold text-slate-800">{value ?? '—'}</p>
        <p className="text-xs text-slate-500 mt-0.5">{label}</p>
      </div>
    </div>
  );
}

export default function ReportsPage() {
  const [tab, setTab] = useState('overview');
  const [exportLoading, setExportLoading] = useState({});

  const { data: kpi, isLoading: kpiLoading } = useQuery({
    queryKey: ['analytics-kpi'],
    queryFn: analyticsApi.kpiSummary,
    enabled: tab === 'overview',
  });

  const { data: deptData, isLoading: deptLoading } = useQuery({
    queryKey: ['analytics-headcount-dept'],
    queryFn: analyticsApi.headcountByDepartment,
    enabled: tab === 'headcount' || tab === 'overview',
  });

  const { data: trendData, isLoading: trendLoading } = useQuery({
    queryKey: ['analytics-headcount-trend'],
    queryFn: () => analyticsApi.headcountTrend(12),
    enabled: tab === 'headcount',
  });

  const { data: attritionData, isLoading: attrLoading } = useQuery({
    queryKey: ['analytics-attrition'],
    queryFn: () => analyticsApi.attritionTrend(12),
    enabled: tab === 'headcount',
  });

  const { data: genderData } = useQuery({
    queryKey: ['analytics-gender'],
    queryFn: analyticsApi.genderDiversity,
    enabled: tab === 'headcount',
  });

  const { data: ageData } = useQuery({
    queryKey: ['analytics-age'],
    queryFn: analyticsApi.ageDiversity,
    enabled: tab === 'headcount',
  });

  const { data: attSummary, isLoading: attLoading } = useQuery({
    queryKey: ['analytics-attendance-summary'],
    queryFn: () => analyticsApi.attendanceSummary(new Date().getFullYear(), new Date().getMonth() + 1),
    enabled: tab === 'attendance',
  });

  const { data: lateTrend } = useQuery({
    queryKey: ['analytics-late-trend'],
    queryFn: () => analyticsApi.lateArrivalTrend(6),
    enabled: tab === 'attendance',
  });

  const { data: leaveUtil, isLoading: leaveLoading } = useQuery({
    queryKey: ['analytics-leave-util'],
    queryFn: () => analyticsApi.leaveUtilization(new Date().getFullYear()),
    enabled: tab === 'leave',
  });

  const { data: leaveTrend } = useQuery({
    queryKey: ['analytics-leave-trend'],
    queryFn: () => analyticsApi.leaveTrend(6),
    enabled: tab === 'leave',
  });

  const { data: expCat, isLoading: expLoading } = useQuery({
    queryKey: ['analytics-expense-cat'],
    queryFn: () => analyticsApi.expenseByCategory(),
    enabled: tab === 'expense',
  });

  const { data: expTrend } = useQuery({
    queryKey: ['analytics-expense-trend'],
    queryFn: () => analyticsApi.expenseTrend(6),
    enabled: tab === 'expense',
  });

  const { data: funnel, isLoading: funnelLoading } = useQuery({
    queryKey: ['analytics-funnel'],
    queryFn: analyticsApi.recruitmentFunnel,
    enabled: tab === 'recruitment',
  });

  const { data: ratingDist, isLoading: ratingLoading } = useQuery({
    queryKey: ['analytics-rating'],
    queryFn: () => analyticsApi.ratingDistribution(new Date().getFullYear()),
    enabled: tab === 'performance',
  });

  const kpiData = kpi?.data?.data || {};
  const dept    = deptData?.data?.data || [];
  const trend   = trendData?.data?.data || [];
  const attrition = attritionData?.data?.data || [];
  const gender  = genderData?.data?.data || [];
  const age     = ageData?.data?.data || [];
  const attSum  = attSummary?.data?.data || {};
  const late    = lateTrend?.data?.data || [];
  const lvUtil  = leaveUtil?.data?.data || [];
  const lvTrend = leaveTrend?.data?.data || [];
  const expCats = expCat?.data?.data || [];
  const expTr   = expTrend?.data?.data || [];
  const funnelD = funnel?.data?.data || [];
  const ratings = ratingDist?.data?.data || [];

  const handleExport = async (key, apiFn, format) => {
    const loadKey = `${key}-${format}`;
    setExportLoading(p => ({ ...p, [loadKey]: true }));
    try {
      const { data } = await apiFn(format.toUpperCase());
      downloadBlob(data, `${key}_report.${getFileExtension(format)}`);
      toastSuccess('Downloaded successfully');
    } catch (err) {
      toastError(err);
    } finally {
      setExportLoading(p => ({ ...p, [loadKey]: false }));
    }
  };

  const EXPORTS = [
    { key: 'employees',    label: 'Employee Report',    apiFn: (f) => reportApi.employees({ format: f }) },
    { key: 'departments',  label: 'Department Report',  apiFn: (f) => reportApi.departments({ format: f }) },
    { key: 'branches',     label: 'Branch Report',      apiFn: (f) => reportApi.branches({ format: f }) },
    { key: 'assets',       label: 'Asset Report',       apiFn: (f) => reportApi.assets({ format: f }) },
    { key: 'transfers',    label: 'Transfer Report',    apiFn: (f) => reportApi.transfers({ format: f }) },
    { key: 'promotions',   label: 'Promotion Report',   apiFn: (f) => reportApi.promotions({ format: f }) },
  ];

  return (
    <div className="space-y-5">
      <div>
        <h2 className="text-lg font-bold text-slate-800">Reports & Analytics</h2>
        <p className="text-sm text-slate-500">Real-time insights across all HR modules</p>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-slate-200 overflow-x-auto">
        {TABS.map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-4 py-3 text-sm font-medium border-b-2 whitespace-nowrap transition-colors ${
              tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'
            }`}>
            {label}
          </button>
        ))}
      </div>

      {/* ── OVERVIEW ── */}
      {tab === 'overview' && (
        <div className="space-y-5">
          {kpiLoading ? <div className="flex justify-center py-10"><Spinner /></div> : (
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
              <KpiCard label="Total Employees"    value={kpiData.totalEmployees}       icon={Users}       color="bg-indigo-500" />
              <KpiCard label="New Hires (Month)"  value={kpiData.newHiresThisMonth}    icon={TrendingUp}  color="bg-green-500" />
              <KpiCard label="Exits (Month)"      value={kpiData.exitedThisMonth}      icon={TrendingUp}  color="bg-red-500" />
              <KpiCard label="Pending Leaves"     value={kpiData.pendingLeaveRequests} icon={Clock}       color="bg-yellow-500" />
              <KpiCard label="Open Tickets"       value={kpiData.openHelpdeskTickets}  icon={Headphones}  color="bg-blue-500" />
              <KpiCard label="Pending Expenses"   value={kpiData.pendingExpenses}      icon={DollarSign}  color="bg-purple-500" />
            </div>
          )}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
            <ChartCard title="Headcount by Department" loading={deptLoading}>
              <ResponsiveContainer width="100%" height={260}>
                <BarChart data={dept} margin={{ top: 5, right: 10, left: -10, bottom: 5 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="department" tick={{ fontSize: 11 }} />
                  <YAxis tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#6366f1" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </ChartCard>
            <ChartCard title="Gender Diversity">
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie data={gender} dataKey="count" nameKey="gender" cx="50%" cy="50%" outerRadius={90} label={({ gender: g, percent }) => `${g} ${(percent * 100).toFixed(0)}%`}>
                    {gender.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </ChartCard>
          </div>
        </div>
      )}

      {/* ── HEADCOUNT ── */}
      {tab === 'headcount' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title="Monthly New Hires (12 months)" loading={trendLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="month" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Line type="monotone" dataKey="value" stroke="#6366f1" strokeWidth={2} dot={{ r: 3 }} name="New Hires" />
              </LineChart>
            </ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Monthly Attrition (12 months)" loading={attrLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={attrition}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="month" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Line type="monotone" dataKey="value" stroke="#ef4444" strokeWidth={2} dot={{ r: 3 }} name="Exits" />
              </LineChart>
            </ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Age Distribution">
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={age}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="ageGroup" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#22c55e" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Headcount by Department" loading={deptLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={dept} layout="vertical">
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis type="number" tick={{ fontSize: 11 }} />
                <YAxis dataKey="department" type="category" tick={{ fontSize: 11 }} width={100} />
                <Tooltip />
                <Bar dataKey="count" fill="#6366f1" radius={[0, 4, 4, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── ATTENDANCE ── */}
      {tab === 'attendance' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title={`Attendance Breakdown — ${new Date().toLocaleString('default', { month: 'long', year: 'numeric' })}`} loading={attLoading}>
            {attSum.statusBreakdown && (
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie data={Object.entries(attSum.statusBreakdown).map(([k, v]) => ({ name: k, value: v }))}
                    dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90}
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}>
                    {Object.keys(attSum.statusBreakdown).map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Pie>
                  <Tooltip /><Legend />
                </PieChart>
              </ResponsiveContainer>
            )}
          </ChartCard>
          <ChartCard title="Late Arrivals Trend (6 months)">
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={late}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="month" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="value" fill="#f59e0b" radius={[4, 4, 0, 0]} name="Late Arrivals" />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── LEAVE ── */}
      {tab === 'leave' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title={`Leave Utilization ${new Date().getFullYear()}`} loading={leaveLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={lvUtil}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="leaveType" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="totalDays" fill="#e2e8f0" name="Total Days" radius={[4, 4, 0, 0]} />
                <Bar dataKey="usedDays"  fill="#6366f1" name="Used Days"  radius={[4, 4, 0, 0]} />
                <Legend />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Leave Requests Trend (6 months)">
            <ResponsiveContainer width="100%" height={260}>
              <LineChart data={lvTrend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="month" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Line type="monotone" dataKey="value" stroke="#6366f1" strokeWidth={2} dot={{ r: 3 }} name="Requests" />
              </LineChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── EXPENSE ── */}
      {tab === 'expense' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title="Expense by Category (YTD)" loading={expLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={expCats} dataKey="totalAmount" nameKey="category" cx="50%" cy="50%" outerRadius={90}
                  label={({ category, percent }) => `${category} ${(percent * 100).toFixed(0)}%`}>
                  {expCats.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip formatter={(v) => `AED ${Number(v).toLocaleString()}`} /><Legend />
              </PieChart>
            </ResponsiveContainer>
          </ChartCard>
          <ChartCard title="Expense Trend (6 months)">
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={expTr}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="month" tick={{ fontSize: 10 }} />
                <YAxis tick={{ fontSize: 11 }} tickFormatter={(v) => `${(v/1000).toFixed(0)}k`} />
                <Tooltip formatter={(v) => `AED ${Number(v).toLocaleString()}`} />
                <Bar dataKey="value" fill="#8b5cf6" radius={[4, 4, 0, 0]} name="Total (AED)" />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── RECRUITMENT ── */}
      {tab === 'recruitment' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title="Application Pipeline by Stage" loading={funnelLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={funnelD} layout="vertical">
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis type="number" tick={{ fontSize: 11 }} />
                <YAxis dataKey="stage" type="category" tick={{ fontSize: 11 }} width={110} />
                <Tooltip />
                <Bar dataKey="count" fill="#6366f1" radius={[0, 4, 4, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── PERFORMANCE ── */}
      {tab === 'performance' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <ChartCard title={`Appraisal Rating Distribution ${new Date().getFullYear()}`} loading={ratingLoading}>
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={ratings} dataKey="count" nameKey="ratingBucket" cx="50%" cy="50%" outerRadius={90}
                  label={({ ratingBucket, percent }) => `${ratingBucket} ${(percent * 100).toFixed(0)}%`}>
                  {ratings.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip /><Legend />
              </PieChart>
            </ResponsiveContainer>
          </ChartCard>
        </div>
      )}

      {/* ── EXPORTS ── */}
      {tab === 'exports' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {EXPORTS.map(({ key, label, apiFn }) => (
            <div key={key} className="bg-white rounded-xl border border-slate-200 p-5">
              <h3 className="text-sm font-semibold text-slate-800 mb-3">{label}</h3>
              <div className="flex gap-2 flex-wrap">
                {[{ fmt: 'excel', Icon: FileSpreadsheet }, { fmt: 'csv', Icon: Download }, { fmt: 'pdf', Icon: FileText }].map(({ fmt, Icon }) => {
                  const lk = `${key}-${fmt}`;
                  return (
                    <Button key={fmt} size="sm" variant={fmt === 'excel' ? 'primary' : 'secondary'}
                      onClick={() => handleExport(key, apiFn, fmt)} disabled={exportLoading[lk]}>
                      <Icon size={14} /> {fmt.toUpperCase()}
                    </Button>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
