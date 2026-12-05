import { useForm } from 'react-hook-form';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { attendanceApi } from '../../../api/services';
import { useLanguage } from '../../../context/LanguageContext';
import { toastError, toastSuccess } from '../../../utils/errorHandler';
import { fmtDate, todayISO } from '../../../utils/format';
import { TextAreaField, TextField, WsButton } from '../FormFields';

/** Attendance correction request (POST /attendance/corrections); reviewed by the direct manager or HR. */
export default function CorrectionForm({ date, record, onClose }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const qc = useQueryClient();
  const future = date > todayISO();
  const { register, handleSubmit, getValues, formState: { errors } } = useForm({
    defaultValues: { requestedClockIn: record?.clockIn?.slice(0, 5) ?? '', requestedClockOut: record?.clockOut?.slice(0, 5) ?? '', reason: '' },
  });
  const submit = useMutation({
    mutationFn: attendanceApi.applyRegularization,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['attendance-month'] });
      qc.invalidateQueries({ queryKey: ['attendance-corrections'] });
      toastSuccess(t('workspace.attendance.correction.sent'));
      onClose();
    },
    onError: toastError,
  });
  const required = t('workspace.form.required');
  return (
    <form onSubmit={handleSubmit((v) => submit.mutate({ date, requestedClockIn: v.requestedClockIn, requestedClockOut: v.requestedClockOut, reason: v.reason.trim() }))} noValidate className="space-y-4">
      <p className="rounded-xl bg-slate-50 px-3 py-2 text-sm text-slate-600">{fmtDate(date, currentLang, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</p>
      {future && <p role="alert" className="rounded-xl bg-amber-50 px-3 py-2 text-sm text-amber-800">{t('workspace.attendance.correction.future')}</p>}
      <div className="grid gap-4 sm:grid-cols-2">
        <TextField id="cr-in" type="time" required label={t('workspace.attendance.clockIn')} error={errors.requestedClockIn?.message} {...register('requestedClockIn', { required })} />
        <TextField id="cr-out" type="time" required label={t('workspace.attendance.clockOut')} error={errors.requestedClockOut?.message}
          {...register('requestedClockOut', { required, validate: (v) => !getValues('requestedClockIn') || v > getValues('requestedClockIn') || t('workspace.attendance.correction.order') })} />
      </div>
      <TextAreaField id="cr-reason" required label={t('workspace.attendance.correction.reason')} error={errors.reason?.message}
        {...register('reason', { required, minLength: { value: 5, message: t('workspace.form.minLength', { n: 5 }) } })} />
      <div className="flex justify-end gap-2 border-t border-line pt-4">
        <WsButton variant="secondary" onClick={onClose}>{t('workspace.common.cancel')}</WsButton>
        <WsButton type="submit" disabled={submit.isPending || future}>{submit.isPending ? t('workspace.common.saving') : t('workspace.attendance.correction.submit')}</WsButton>
      </div>
    </form>
  );
}