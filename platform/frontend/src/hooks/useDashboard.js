import { useCallback } from 'react';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { dashboardApi } from '../api/services';
import { QUERY_KEYS } from '../constants/queryKeys';

const unwrap = (res) => res?.data?.data;
const num = (v) => Number(v) || 0;

/**
 * Dashboard data, one query per widget so a failing endpoint only affects its own card.
 * Every value comes from an existing backend endpoint; nothing is synthesised client-side
 * beyond reshaping (sorting, renaming keys, number coercion).
 */
export function useDashboard() {
  const qc = useQueryClient();
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth() + 1;

  const stats = useQuery({
    queryKey: QUERY_KEYS.DASHBOARD_SUMMARY,
    queryFn: dashboardApi.getStats,
    select: (r) => unwrap(r) || {},
  });

  const departments = useQuery({
    queryKey: QUERY_KEYS.HEADCOUNT_DEPT,
    queryFn: dashboardApi.headcountByDepartment,
    select: (r) => (unwrap(r) || [])
      .map((d) => ({ name: d.department, count: num(d.count) }))
      .sort((a, b) => b.count - a.count),
  });

  const branches = useQuery({
    queryKey: QUERY_KEYS.HEADCOUNT_BRANCH,
    queryFn: dashboardApi.headcountByBranch,
    select: (r) => (unwrap(r) || [])
      .map((d) => ({ name: d.branch, count: num(d.count) }))
      .sort((a, b) => b.count - a.count),
  });

  const joining = useQuery({
    queryKey: QUERY_KEYS.JOINING_TREND,
    queryFn: () => dashboardApi.joiningTrend(12),
    select: (r) => (unwrap(r) || []).map((d) => ({ month: d.month, value: num(d.value) })),
  });

  const attendance = useQuery({
    queryKey: [...QUERY_KEYS.ATTENDANCE_SUMMARY, year, month],
    queryFn: () => dashboardApi.attendanceSummary(year, month),
    select: (r) => {
      const d = unwrap(r) || {};
      return {
        total: num(d.totalRecords),
        late: num(d.lateCount),
        latePercent: num(d.latePercent),
        statuses: Object.entries(d.statusBreakdown || {}).map(([name, count]) => ({ name, count: num(count) })),
      };
    },
  });

  const refreshAll = useCallback(() => {
    [QUERY_KEYS.DASHBOARD_SUMMARY, QUERY_KEYS.HEADCOUNT_DEPT, QUERY_KEYS.HEADCOUNT_BRANCH, QUERY_KEYS.JOINING_TREND, QUERY_KEYS.ATTENDANCE_SUMMARY]
      .forEach((key) => qc.invalidateQueries({ queryKey: key }));
  }, [qc]);

  const isFetching = [stats, departments, branches, joining, attendance].some((q) => q.isFetching);
  return { stats, departments, branches, joining, attendance, refreshAll, isFetching };
}