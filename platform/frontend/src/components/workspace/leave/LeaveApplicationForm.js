import { useMemo } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { AlertTriangle, Info } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { leaveApi } from '../../../api/services';
import { toastError, toastSuccess } from '../../../utils/errorHandler';
import { inclusiveDays, todayISO } from '../../../utils/format';
import { SelectField, TextAreaField, TextField, WsButton } from '../FormFields';
import { fmtDays, num } from './leaveConfig';

const addDays = (iso, n) => {
  const d = new Date(`${iso}T00:00:00`);
  d.setDate(d.getDate() + n);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
};

function Note({ tone, icon: Icon, children }) {
  const c = tone === 'error' ? 'bg-rose-50 text-rose-800' : tone === 'warn' ? 'bg-amber-50 text-amber-800' : 'bg-slate-50 text-slate-600';
  return <p className={`flex items-start gap-2 rounded-xl px-3 py-2 text-[13px] ${c}`}><Icon size={15} className="mt-0.5 shrink-0" aria-hidden="true" />{children}</p>;
}

/**
 * Leave application (and edit of a pending request when `request` is given). Duration follows the rule used by the
 * leave service (inclusive calendar days, 0.5 for a half day), so the preview matches what is deducted.
 * Weekend and holiday overlaps are shown as information only.
 */
export default function LeaveApplicationForm({ balances, leaveTypes, requests, holidays, onClose, request }) {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const editing = !!request;
  const isHalf = editing && ['FIRST_HALF', 'SECOND_HALF'].includes(request.session);
  const { register, handleSubmit, watch, setValue, formState: { errors, isDirty } } = useForm({
    defaultValues: editing
      ? { leaveTypeId: request.leaveTypeId, startDate: request.startDate, endDate: request.endDate, halfDay: isHalf, session: isHalf ? request.session : 'FIRST_HALF', reason: request.reason || '' }
      : { leaveTypeId: '', startDate: '', endDate: '', halfDay: false, session: 'FIRST_HALF', reason: '' },
  });
  const [typeId, start, end, half] = watch(['leaveTypeId', 'startDate', 'endDate', 'halfDay']);

  const apply = useMutation({
    mutationFn: (data) => (editing ? leaveApi.updateRequest(request.id, data) : leaveApi.apply(data)),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['leave-requests'] });
      qc.invalidateQueries({ queryKey: ['leave-balance'] });
      qc.invalidateQueries({ queryKey: ['my-dashboard'] });
      toastSuccess(t(editing ? 'workspace.leave.updated' : 'workspace.leave.applied'));
      onClose();
    },
    onError: toastError,
  });

  const balance = balances.find((b) => b.leaveTypeId === typeId);
  const type = leaveTypes.find((x) => x.id === typeId);
  const effectiveEnd = half ? start : end;
  const valid = !!start && !!effectiveEnd && effectiveEnd >= start;
  const days = !valid ? 0 : half ? 0.5 : inclusiveDays(start, effectiveEnd);
  // When editing, the request's own reservation is released by the server before the new one is checked.
  const reserved = editing && request.leaveTypeId === typeId ? num(request.numberOfDays) : 0;
  const available = balance ? num(balance.remainingDays) + reserved : 0;

  const info = useMemo(() => {
    if (!valid) return { weekend: 0, holiday: [], overlap: null, crossYear: false, late: false };
    let weekend = 0;
    const holiday = [];
    for (let d = start; d <= effectiveEnd; d = addDays(d, 1)) {
      const dow = new Date(`${d}T00:00:00`).getDay();
      if (dow === 0 || dow === 6) weekend += 1;
      const h = holidays.find((x) => x.date === d);
      if (h) holiday.push(h.name);
    }
    const overlap = requests.find((r) => r.id !== request?.id && ['PENDING', 'APPROVED'].includes(r.status) && r.startDate <= effectiveEnd && r.endDate >= start);
    const notice = num(type?.minNoticeDays);
    return {
      weekend, holiday, overlap, crossYear: start.slice(0, 4) !== effectiveEnd.slice(0, 4),
      late: notice > 0 && start < addDays(todayISO(), notice),
    };
  }, [valid, start, effectiveEnd, holidays, requests, type, request]);

  const insufficient = !!balance && valid && days > available;
  const blocked = insufficient || !!info.overlap || info.crossYear;
  const required = t('workspace.form.required');

  const onSubmit = (v) => apply.mutate({
    leaveTypeId: v.leaveTypeId,
    startDate: v.startDate,
    endDate: v.halfDay ? v.startDate : v.endDate,
    session: v.halfDay ? v.session : 'FULL_DAY',
    reason: v.reason.trim() || undefined,
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
      <SelectField id="lv-type" required label={t('workspace.leave.type')} error={errors.leaveTypeId?.message} {...register('leaveTypeId', { required })}>
        <option value="">{t('workspace.common.select')}</option>
        {balances.map((b) => <option key={b.leaveTypeId} value={b.leaveTypeId}>{b.leaveTypeName} ({fmtDays(b.remainingDays)} {t('workspace.leave.daysLeft')})</option>)}
      </SelectField>

      <div className="grid gap-4 sm:grid-cols-2">
        <TextField
          id="lv-start" type="date" required label={t('workspace.leave.from')} error={errors.startDate?.message}
          {...register('startDate', { required, onChange: (e) => { if (!watch('endDate') || watch('endDate') < e.target.value || watch('halfDay')) setValue('endDate', e.target.value); } })}
        />
        <TextField
          id="lv-end" type="date" required label={t('workspace.leave.to')} min={start || undefined} disabled={half} error={errors.endDate?.message}
          {...register('endDate', { required: half ? false : required, validate: (v) => half || !start || v >= start || t('workspace.leave.errors.order') })}
        />
      </div>

      <div className="flex flex-wrap items-center gap-x-5 gap-y-2">
        <label className="flex cursor-pointer items-center gap-2 text-sm text-slate-700">
          <input
            type="checkbox" className="h-4 w-4 rounded border-slate-300 text-brand-primary focus:ring-brand-primary"
            {...register('halfDay', { onChange: (e) => { if (e.target.checked && start) setValue('endDate', start); } })}
          />
          {t('workspace.leave.halfDay')}
        </label>
        {half && (
          <select
            aria-label={t('workspace.leave.session')} {...register('session')}
            className="h-9 rounded-lg border border-slate-300 bg-white px-2.5 text-sm outline-none focus:border-brand-primary focus:ring-2 focus:ring-brand-primary/20"
          >
            <option value="FIRST_HALF">{t('workspace.leave.firstHalf')}</option>
            <option value="SECOND_HALF">{t('workspace.leave.secondHalf')}</option>
          </select>
        )}
      </div>

      <TextAreaField
        id="lv-reason" label={t('workspace.leave.reason')} hint={t('workspace.leave.reasonHint')} error={errors.reason?.message}
        {...register('reason', { maxLength: { value: 500, message: t('workspace.form.maxLength', { n: 500 }) } })}
      />

      {typeId && (
        <div className="space-y-2" aria-live="polite">
          <dl className="grid grid-cols-3 gap-2 rounded-xl border border-line bg-slate-50/60 p-3 text-center">
            <div><dt className="text-[11px] uppercase tracking-wide text-slate-500">{t('workspace.leave.available')}</dt><dd className="mt-0.5 text-lg font-semibold tabular-nums text-ink">{fmtDays(available)}</dd></div>
            <div><dt className="text-[11px] uppercase tracking-wide text-slate-500">{t('workspace.leave.requested')}</dt><dd className="mt-0.5 text-lg font-semibold tabular-nums text-indigo-700">{valid ? fmtDays(days) : '\u2013'}</dd></div>
            <div><dt className="text-[11px] uppercase tracking-wide text-slate-500">{t('workspace.leave.after')}</dt><dd className={`mt-0.5 text-lg font-semibold tabular-nums ${insufficient ? 'text-rose-600' : 'text-ink'}`}>{valid ? fmtDays(available - days) : '\u2013'}</dd></div>
          </dl>
          {insufficient && <Note tone="error" icon={AlertTriangle}>{t('workspace.leave.errors.insufficient', { available: fmtDays(available) })}</Note>}
          {info.overlap && <Note tone="error" icon={AlertTriangle}>{t('workspace.leave.errors.overlap')}</Note>}
          {info.crossYear && <Note tone="error" icon={AlertTriangle}>{t('workspace.leave.errors.crossYear')}</Note>}
          {info.late && <Note tone="warn" icon={AlertTriangle}>{t('workspace.leave.warnings.notice', { n: type.minNoticeDays })}</Note>}
          {valid && (info.weekend > 0 || info.holiday.length > 0) && (
            <Note tone="info" icon={Info}>{t('workspace.leave.warnings.countedDays', { weekends: info.weekend, holidays: info.holiday.length })}</Note>
          )}
          {type?.requiresDocument && <Note tone="info" icon={Info}>{t('workspace.leave.warnings.document')}</Note>}
        </div>
      )}

      <div className="flex justify-end gap-2 border-t border-line pt-4">
        <WsButton variant="secondary" onClick={onClose}>{t('workspace.common.cancel')}</WsButton>
        <WsButton type="submit" disabled={apply.isPending || blocked || (editing && !isDirty)}>{apply.isPending ? t('workspace.common.saving') : t(editing ? 'workspace.leave.saveChanges' : 'workspace.leave.submit')}</WsButton>
      </div>
    </form>
  );
}
