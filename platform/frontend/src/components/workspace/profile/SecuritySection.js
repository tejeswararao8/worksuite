import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation } from '@tanstack/react-query';
import { Eye, EyeOff, KeyRound, ShieldCheck } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { authApi } from '../../../api/services';
import { useAuth } from '../../../context/AuthContext';
import { useLanguage } from '../../../context/LanguageContext';
import { errorInfo } from '../../../utils/apiError';
import { toastError, toastSuccess } from '../../../utils/errorHandler';
import { fmtDate } from '../../../utils/format';
import { getTokenExpiry } from '../../../utils/tokenInfo';
import { prettyRole } from '../../../utils/userDisplay';
import { TextField, WsButton } from '../FormFields';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import InfoGrid, { InfoItem } from './InfoGrid';

function PasswordInput({ id, label, error, show, onToggle, toggleLabel, ...props }) {
  return (
    <div className="relative">
      <TextField id={id} label={label} type={show ? 'text' : 'password'} error={error} className="pe-10" {...props} />
      <button type="button" onClick={onToggle} aria-label={toggleLabel} aria-pressed={show}
        className="absolute end-1.5 top-[30px] grid h-7 w-7 place-items-center rounded-md text-slate-500 outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary">
        {show ? <EyeOff size={15} aria-hidden="true" /> : <Eye size={15} aria-hidden="true" />}
      </button>
    </div>
  );
}

export default function SecuritySection() {
  const { t } = useTranslation();
  const { user } = useAuth();
  const { currentLang } = useLanguage();
  const [show, setShow] = useState(false);
  const { register, handleSubmit, reset, getValues, formState: { errors } } = useForm({ defaultValues: { currentPassword: '', newPassword: '', confirmPassword: '' } });
  const change = useMutation({
    mutationFn: ({ currentPassword, newPassword, confirmPassword }) => authApi.changePassword({ currentPassword, newPassword, confirmPassword }),
    // Success is shown only after Keycloak (via the backend) has accepted the new password.
    onSuccess: () => { toastSuccess(t('workspace.security.changed')); reset(); },
    onError: (e) => {
      const { status } = errorInfo(e);
      if ([404, 405, 503].includes(status)) toastError({ response: { data: { message: t('workspace.security.unsupported') } } });
      else toastError(e); // 400: wrong current password / policy message from the server
    },
  });
  const expiry = getTokenExpiry();

  return (
    <div className="grid gap-5 lg:grid-cols-5">
      <WorkspaceCard className="lg:col-span-2" title={t('workspace.security.accountTitle')} subtitle={t('workspace.security.accountDesc')} bodyClassName="p-5 sm:p-6">
        <InfoGrid cols={2}>
          <InfoItem label={t('workspace.security.signedInAs')}>{user?.email}</InfoItem>
          <InfoItem label={t('workspace.security.role')}>{prettyRole(user?.role)}</InfoItem>
          <InfoItem label={t('workspace.security.status')}><StatusPill tone="success">{t('workspace.security.active')}</StatusPill></InfoItem>
          <InfoItem label={t('workspace.security.sessionExpires')}>{expiry && fmtDate(expiry, currentLang, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' })}</InfoItem>
        </InfoGrid>
        <p className="mt-6 flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-xs text-slate-500">
          <ShieldCheck size={14} className="mt-0.5 shrink-0 text-slate-400" aria-hidden="true" />{t('workspace.security.note')}
        </p>
      </WorkspaceCard>

      <WorkspaceCard className="lg:col-span-3" title={t('workspace.security.passwordTitle')} subtitle={t('workspace.security.passwordDesc')} bodyClassName="p-5 sm:p-6">
        <form onSubmit={handleSubmit((v) => change.mutate(v))} noValidate className="max-w-md space-y-4" autoComplete="off">
          <PasswordInput id="sec-cur" label={t('workspace.security.current')} show={show} onToggle={() => setShow((s) => !s)} toggleLabel={show ? t('workspace.security.hide') : t('workspace.security.show')}
            autoComplete="current-password" error={errors.currentPassword?.message} {...register('currentPassword', { required: t('workspace.form.required') })} />
          <PasswordInput id="sec-new" label={t('workspace.security.new')} show={show} onToggle={() => setShow((s) => !s)} toggleLabel={show ? t('workspace.security.hide') : t('workspace.security.show')}
            autoComplete="new-password" hint={t('workspace.security.rules')} error={errors.newPassword?.message}
            {...register('newPassword', {
              required: t('workspace.form.required'),
              minLength: { value: 8, message: t('workspace.security.min') },
              maxLength: { value: 128, message: t('workspace.form.maxLength', { n: 128 }) },
              validate: {
                strength: (v) => (/[a-z]/.test(v) && /[A-Z]/.test(v) && /\d/.test(v)) || t('workspace.security.strength'),
                different: (v) => v !== getValues('currentPassword') || t('workspace.security.same'),
              },
            })} />
          <PasswordInput id="sec-conf" label={t('workspace.security.confirm')} show={show} onToggle={() => setShow((s) => !s)} toggleLabel={show ? t('workspace.security.hide') : t('workspace.security.show')}
            autoComplete="new-password" error={errors.confirmPassword?.message}
            {...register('confirmPassword', { required: t('workspace.form.required'), validate: (v) => v === getValues('newPassword') || t('workspace.security.mismatch') })} />
          <div className="flex justify-end border-t border-line pt-4">
            <WsButton type="submit" disabled={change.isPending}><KeyRound size={15} aria-hidden="true" />{change.isPending ? t('workspace.common.saving') : t('workspace.security.update')}</WsButton>
          </div>
        </form>
      </WorkspaceCard>
    </div>
  );
}