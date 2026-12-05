import { useQuery, useQueries } from '@tanstack/react-query';
import { attendanceApi, employeeApi, leaveApi, selfServiceApi } from '../api/services';

const unwrap = (res) => res?.data?.data;

/** The signed-in employee's own profile (GET /me/profile). 404 means no employee record is linked to this login. */
export function useMyProfile() {
  return useQuery({
    queryKey: ['my-profile'],
    queryFn: selfServiceApi.getProfile,
    select: unwrap,
    retry: false,
  });
}

/**
 * Read-only job details with names resolved by the backend (GET /me/employment). This works for every
 * employee; the HR lookup endpoints it replaces require HR read permissions.
 */
export function useMyEmployment(enabled = true) {
  return useQuery({
    queryKey: ['my-employment'],
    queryFn: selfServiceApi.getEmployment,
    select: unwrap,
    enabled,
    retry: false,
    staleTime: 5 * 60 * 1000,
  });
}

/** Display names for the profile's organisation fields, from /me/employment. */
export function useEmploymentNames(profile) {
  const q = useMyEmployment(!!profile);
  const e = q.data;
  return {
    department: e?.departmentName ?? null,
    branch: e?.branchName ?? null,
    designation: e?.designationTitle ?? null,
    team: e?.teamName ?? null,
    manager: e?.managerName ?? null,
  };
}

export function useAttendanceMonth(year, month) {
  return useQuery({
    queryKey: ['attendance-month', year, month],
    queryFn: () => attendanceApi.getMonthly({ year, month: month + 1 }),
    select: (r) => unwrap(r) || [],
  });
}

export function useAttendanceToday() {
  return useQuery({
    queryKey: ['attendance-today'],
    queryFn: attendanceApi.getToday,
    select: unwrap,
    refetchInterval: 60000,
  });
}

export function useLeaveBalances() {
  return useQuery({ queryKey: ['leave-balance'], queryFn: leaveApi.getMyBalance, select: (r) => unwrap(r) || [] });
}

export function useLeaveTypes() {
  return useQuery({ queryKey: ['leave-types'], queryFn: leaveApi.getLeaveTypes, select: (r) => unwrap(r) || [] });
}

/** Fetches every page of a paged endpoint (the backend caps page size at 100). */
export async function fetchAllPages(fetchPage, size = 100, maxPages = 50) {
  const all = [];
  for (let page = 0; page < maxPages; page += 1) {
    // eslint-disable-next-line no-await-in-loop
    const data = unwrap(await fetchPage({ page, size }));
    const content = data?.content ?? (Array.isArray(data) ? data : []);
    all.push(...content);
    if (!data?.hasNext) break;
  }
  return all;
}

/** All of my leave requests (newest first); tabs, counts and search are computed on the client. */
export function useMyLeaveRequests() {
  return useQuery({
    queryKey: ['leave-requests', 'my'],
    queryFn: () => fetchAllPages((p) => leaveApi.getMyRequests(p)),
  });
}

/** My attendance corrections (paged on the server). */
export function useMyCorrections(page = 0, size = 10) {
  return useQuery({
    queryKey: ['attendance-corrections', 'my', page, size],
    queryFn: () => attendanceApi.getMyRegularizations({ page, size }),
    select: unwrap,
  });
}

/** Paged attendance history with a date range and status filter. */
export function useAttendanceHistory({ from, to, status, page = 0, size = 10 }) {
  return useQuery({
    queryKey: ['attendance-history', from, to, status, page, size],
    queryFn: () => attendanceApi.getHistory({ from: from || undefined, to: to || undefined, status: status || undefined, page, size }),
    select: unwrap,
  });
}

/** Personal summary in one request (GET /me/dashboard). */
export function useMyDashboard(enabled = true) {
  return useQuery({ queryKey: ['my-dashboard'], queryFn: selfServiceApi.getDashboard, select: unwrap, enabled, retry: false });
}

export function useHolidays(year) {
  return useQuery({
    queryKey: ['holidays', year],
    queryFn: () => leaveApi.getHolidays(year),
    select: (r) => unwrap(r) || [],
    staleTime: 10 * 60 * 1000,
  });
}

/** Display names for a set of employee ids (best effort; needs read access, falls back to nothing). */
export function useEmployeeNames(ids) {
  const unique = [...new Set(ids.filter(Boolean))];
  const results = useQueries({
    queries: unique.map((id) => ({
      queryKey: ['employee-name', id],
      queryFn: () => employeeApi.getById(id),
      select: (r) => { const e = unwrap(r); return e ? `${e.firstName ?? ''} ${e.lastName ?? ''}`.trim() : null; },
      retry: false,
      staleTime: 10 * 60 * 1000,
    })),
  });
  const map = {};
  unique.forEach((id, i) => { if (results[i].data) map[id] = results[i].data; });
  return map;
}