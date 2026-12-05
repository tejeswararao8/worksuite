import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Check, ClipboardCheck, X } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { leaveApi } from '../../../api/services';
import { useLanguage } from '../../../context/LanguageContext';
import { useEmployeeNames } from '../../../hooks/useWorkspace';
import { errorInfo } from '../../../utils/apiError';
import { toastError, toastSuccess } from '../../../utils/errorHandler';
import { fmtDate, shortId } from '../../../utils/format';
import { TextAreaField, WsButton } from '../FormFields';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import WorkspaceError from '../WorkspaceError';
import WorkspaceLoading from '../WorkspaceLoading';
import WorkspaceModal from '../WorkspaceModal';
import { fmtDays } from './leaveConfig';

const COLS = ['employee', 'type', 'from', 'to', 'days', 'reason'];

/** Requests waiting for my decision: HR sees the tenant, managers see their direct reports (enforced by the backend). */
export default function PendingApprovals() {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const qc = useQueryClient();
  const [rejecting, setRejecting] = useState(null);
  const q = useQuery({
    queryKey: ['leave-requests', 'approvals'],
    queryFn: () => leaveApi.getPendingApprovals({ page: 0, size: 100 }),
    select: (r) => r?.data?.data?.content || r?.data?.data || [],
    retry: false,
  });
  const names = useEmployeeNames((q.data || []).filter((r) => !r.employeeName).map((r) => r.employeeId));
  const refresh = () => {
    qc.invalidateQueries({ queryKey: ['leave-requests'] });
    qc.invalidateQueries({ queryKey: ['leave-balance'] });
    qc.invalidateQueries({ queryKey: ['my-dashboard'] });
  };
  const approve = useMutation({ mutationFn: (id) => leaveApi.approve(id), onSuccess: () => { refresh(); toastSuccess(t('workspace.leave.approved')); }, onError: toastError });
  const reject = useMutation({
    mutationFn: ({ id, remarks }) => leaveApi.reject(id, { rejectionRemarks: remarks }),
    onSuccess: () => { refresh(); setRejecting(null); toastSuccess(t('workspace.leave.rejected')); },
    onError: toastError,
  });
  const { register, handleSubmit, reset, formState: { errors } } = useForm({ defaultValues: { remarks: '' } });
  const th = 'whitespace-nowrap px-4 py-3 text-start text-xs font-semibold uppercase tracking-wide text-slate-500';

  if (q.isLoading) return <WorkspaceLoading variant="rows" rows={4} label={t('workspace.common.loading')} />;
  if (q.isError) return <WorkspaceError title={t('workspace.leave.approvalsError')} description={errorInfo(q.error).message} onRetry={q.refetch} retryLabel={t('workspace.common.retry')} />;
  if (!q.data.length) return <WorkspaceEmptyState icon={ClipboardCheck} title={t('workspace.leave.approvalsEmptyTitle')} description={t('workspace.leave.approvalsEmptyDesc')} />;

  return (
    <>
      <div className="app-scroll overflow-x-auto">
        <table className="w-full min-w-[760px] text-sm">
          <thead className="border-b border-line bg-slate-50/70">
            <tr>
              {COLS.map((k) => <th key={k} scope="col" className={th}>{t(`workspace.leave.${k}`)}</th>)}
              <th scope="col" className={`${th} text-end`}>{t('workspace.leave.actions')}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-line">
            {q.data.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50/70">
                <td className="whitespace-nowrap px-4 py-3 font-medium text-ink">{r.employeeName || names[r.employeeId] || shortId(r.employeeId)}</td>
                <td className="whitespace-nowrap px-4 py-3 text-slate-700">{r.leaveTypeName}</td>
                <td className="whitespace-nowrap px-4 py-3 text-slate-600">{fmtDate(r.startDate, currentLang)}</td>
                <td className="whitespace-nowrap px-4 py-3 text-slate-600">{fmtDate(r.endDate, currentLang)}</td>
                <td className="px-4 py-3 tabular-nums text-slate-600">{fmtDays(r.numberOfDays)}</td>
                <td className="max-w-[200px] truncate px-4 py-3 text-slate-500" title={r.reason || ''}>{r.reason || '\u2013'}</td>
                <td className="px-4 py-3">
                  <div className="flex justify-end gap-1.5">
                    <WsButton size="sm" onClick={() => approve.mutate(r.id)} disabled={approve.isPending}><Check size={14} aria-hidden="true" />{t('workspace.leave.approve')}</WsButton>
                    <WsButton size="sm" variant="secondary" onClick={() => { reset(); setRejecting(r); }}><X size={14} aria-hidden="true" />{t('workspace.leave.reject')}</WsButton>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <WorkspaceModal open={!!rejecting} onClose={() => setRejecting(null)} title={t('workspace.leave.rejectTitle')} closeLabel={t('workspace.common.close')} size="sm">
        <form onSubmit={handleSubmit((v) => reject.mutate({ id: rejecting.id, remarks: v.remarks.trim() }))} noValidate className="space-y-4">
          <TextAreaField id="rj-remarks" required label={t('workspace.leave.rejectReason')} error={errors.remarks?.message} data-autofocus {...register('remarks', { required: t('workspace.form.required') })} />
          <div className="flex justify-end gap-2">
            <WsButton variant="secondary" onClick={() => setRejecting(null)}>{t('workspace.common.cancel')}</WsButton>
            <WsButton type="submit" variant="danger" disabled={reject.isPending}>{t('workspace.leave.reject')}</WsButton>
          </div>
        </form>
      </WorkspaceModal>
    </>
  );
}
