import { useEffect, useMemo, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { CalendarDays, CalendarPlus, ClipboardCheck, ListChecks } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { leaveApi } from '../../api/services';
import ConfirmModal from '../../components/workspace/ConfirmModal';
import { WsButton } from '../../components/workspace/FormFields';
import LeaveApplicationForm from '../../components/workspace/leave/LeaveApplicationForm';
import LeaveBalanceCard from '../../components/workspace/leave/LeaveBalanceCard';
import LeaveCalendar from '../../components/workspace/leave/LeaveCalendar';
import LeaveRequestTable from '../../components/workspace/leave/LeaveRequestTable';
import PendingApprovals from '../../components/workspace/leave/PendingApprovals';
import WorkspaceCard from '../../components/workspace/WorkspaceCard';
import WorkspaceEmptyState from '../../components/workspace/WorkspaceEmptyState';
import WorkspaceError from '../../components/workspace/WorkspaceError';
import WorkspaceHeader from '../../components/workspace/WorkspaceHeader';
import WorkspaceLoading from '../../components/workspace/WorkspaceLoading';
import WorkspaceModal from '../../components/workspace/WorkspaceModal';
import WorkspaceTabs from '../../components/workspace/WorkspaceTabs';
import { useHolidays, useLeaveBalances, useLeaveTypes, useMyDashboard, useMyLeaveRequests } from '../../hooks/useWorkspace';
import { errorInfo } from '../../utils/apiError';
import { toastError, toastSuccess } from '../../utils/errorHandler';
import { canApproveRequests } from '../../utils/tokenInfo';

export default function LeavePage() {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const { state, pathname } = useLocation();
  const navigate = useNavigate();
  const year = new Date().getFullYear();
  const [tab, setTab] = useState('all');
  const [applyOpen, setApplyOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [cancelling, setCancelling] = useState(null);
  const dashboardQ = useMyDashboard();
  // HR admins always; direct managers when the backend reports requests waiting for them.
  const approver = canApproveRequests() || (dashboardQ.data?.pendingApprovals || 0) > 0;

  const balancesQ = useLeaveBalances();
  const typesQ = useLeaveTypes();
  const requestsQ = useMyLeaveRequests();
  const holidaysQ = useHolidays(year);
  const requests = useMemo(() => requestsQ.data || [], [requestsQ.data]);

  // "Apply Leave" shortcuts (dashboard) arrive with router state; consume it so a refresh does not reopen the form.
  useEffect(() => {
    if (state && state.openApply) { setApplyOpen(true); navigate(pathname, { replace: true, state: { navId: state.navId } }); }
  }, [state, pathname, navigate]);

  const cancel = useMutation({
    mutationFn: (id) => leaveApi.cancel(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['leave-requests'] });
      qc.invalidateQueries({ queryKey: ['leave-balance'] });
      qc.invalidateQueries({ queryKey: ['my-dashboard'] });
      setCancelling(null);
      toastSuccess(t('workspace.leave.cancelled'));
    },
    onError: toastError,
  });

  const counts = useMemo(() => requests.reduce((a, r) => { a[r.status] = (a[r.status] || 0) + 1; return a; }, {}), [requests]);
  const tabs = [
    { id: 'all', label: t('workspace.leave.tabs.all'), icon: ListChecks, badge: requests.length },
    { id: 'APPROVED', label: t('workspace.leave.statuses.APPROVED'), badge: counts.APPROVED || 0 },
    { id: 'REJECTED', label: t('workspace.leave.statuses.REJECTED'), badge: counts.REJECTED || 0 },
    { id: 'CANCELLED', label: t('workspace.leave.statuses.CANCELLED'), badge: counts.CANCELLED || 0 },
    { id: 'calendar', label: t('workspace.leave.tabs.calendar'), icon: CalendarDays },
    ...(approver ? [{ id: 'approvals', label: t('workspace.leave.tabs.approvals'), icon: ClipboardCheck }] : []),
  ];
  const balances = balancesQ.data || [];

  let body;
  if (tab === 'approvals') body = <PendingApprovals />;
  else if (requestsQ.isLoading) body = <WorkspaceLoading variant="rows" rows={5} label={t('workspace.common.loading')} />;
  else if (requestsQ.isError) body = <WorkspaceError title={t('workspace.leave.requestsError')} description={errorInfo(requestsQ.error).message} onRetry={requestsQ.refetch} retryLabel={t('workspace.common.retry')} />;
  else if (tab === 'calendar') body = <LeaveCalendar requests={requests} holidays={holidaysQ.data || []} />;
  else body = <LeaveRequestTable requests={requests} statusFilter={tab === 'all' ? '' : tab} onCancel={setCancelling} onEdit={setEditing} onApply={() => setApplyOpen(true)} />;

  return (
    <div>
      <WorkspaceHeader
        title={t('workspace.leave.title')} description={t('workspace.leave.subtitle')}
        actions={<WsButton onClick={() => setApplyOpen(true)}><CalendarPlus size={16} aria-hidden="true" />{t('workspace.leave.apply')}</WsButton>}
      />

      <section aria-label={t('workspace.leave.balances')} className="mb-6">
        {balancesQ.isLoading ? (
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-[repeat(auto-fill,minmax(210px,1fr))]">{Array.from({ length: 4 }).map((_, i) => <div key={i} className="h-36 animate-pulse rounded-2xl bg-slate-100" />)}</div>
        ) : balancesQ.isError ? (
          <WorkspaceCard bodyClassName="p-0"><WorkspaceError compact title={t('workspace.leave.balancesError')} description={errorInfo(balancesQ.error).message} onRetry={balancesQ.refetch} retryLabel={t('workspace.common.retry')} /></WorkspaceCard>
        ) : balances.length === 0 ? (
          <WorkspaceCard bodyClassName="p-0"><WorkspaceEmptyState compact icon={CalendarDays} title={t('workspace.leave.noBalancesTitle')} description={t('workspace.leave.noBalancesDesc')} /></WorkspaceCard>
        ) : (
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-[repeat(auto-fill,minmax(210px,1fr))]">
            {balances.map((b, i) => <LeaveBalanceCard key={b.id || b.leaveTypeId} balance={b} index={i} />)}
          </div>
        )}
      </section>

      <WorkspaceCard bodyClassName="p-0" className="overflow-hidden">
        <WorkspaceTabs idPrefix="leave" tabs={tabs} active={tab} onChange={setTab} label={t('workspace.leave.requests')} />
        <div role="tabpanel" id="leave-panel" aria-labelledby={`leave-tab-${tab}`} key={tab} className="animate-pop">{body}</div>
      </WorkspaceCard>

      <WorkspaceModal open={applyOpen} onClose={() => setApplyOpen(false)} title={t('workspace.leave.apply')} description={t('workspace.leave.applyDesc')} closeLabel={t('workspace.common.close')}>
        {balances.length === 0
          ? <WorkspaceEmptyState compact icon={CalendarDays} title={t('workspace.leave.noBalancesTitle')} description={t('workspace.leave.noBalancesDesc')} />
          : <LeaveApplicationForm balances={balances} leaveTypes={typesQ.data || []} requests={requests} holidays={holidaysQ.data || []} onClose={() => setApplyOpen(false)} />}
      </WorkspaceModal>

      <WorkspaceModal open={!!editing} onClose={() => setEditing(null)} title={t('workspace.leave.editTitle')} description={t('workspace.leave.editDesc')} closeLabel={t('workspace.common.close')}>
        {editing && (
          <LeaveApplicationForm key={editing.id} request={editing} balances={balances} leaveTypes={typesQ.data || []}
            requests={requests} holidays={holidaysQ.data || []} onClose={() => setEditing(null)} />
        )}
      </WorkspaceModal>

      <ConfirmModal
        open={!!cancelling} title={t('workspace.leave.cancelTitle')} message={t('workspace.leave.cancelMessage', { type: cancelling ? cancelling.leaveTypeName : '' })}
        confirmLabel={t('workspace.leave.cancelConfirm')} cancelLabel={t('workspace.leave.keep')} tone="danger" busy={cancel.isPending}
        onConfirm={() => cancel.mutate(cancelling.id)} onCancel={() => setCancelling(null)}
      />
    </div>
  );
}
