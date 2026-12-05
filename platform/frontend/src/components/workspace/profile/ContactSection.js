import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { Info } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useUnsavedChanges } from '../../../hooks/useUnsavedChanges';
import ConfirmModal from '../ConfirmModal';
import { TextAreaField, TextField, WsButton } from '../FormFields';
import InfoGrid, { InfoItem } from './InfoGrid';
import ProfileSection from './ProfileSection';
import { buildDiff, useProfileUpdate } from './useProfileUpdate';

const KEYS = ['mobile', 'alternateMobile', 'currentAddress', 'permanentAddress'];
const PHONE = /^\+?[0-9][0-9\s\-()]{5,19}$/;

export default function ContactSection({ profile, onDirtyChange }) {
  const { t } = useTranslation();
  const [editing, setEditing] = useState(false);
  const [confirmDiscard, setConfirmDiscard] = useState(false);
  const defaults = () => ({
    mobile: profile.mobile ?? '', alternateMobile: profile.alternateMobile ?? '',
    currentAddress: profile.currentAddress ?? '', permanentAddress: profile.permanentAddress ?? '',
  });
  const { register, handleSubmit, reset, formState: { errors, isDirty } } = useForm({ defaultValues: defaults() });
  const update = useProfileUpdate(() => setEditing(false));

  useEffect(() => { if (!editing) reset(defaults()); }, [profile, editing]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => { onDirtyChange?.(editing && isDirty); return () => onDirtyChange?.(false); }, [editing, isDirty, onDirtyChange]);
  useUnsavedChanges(editing && isDirty);

  const cancel = () => (isDirty ? setConfirmDiscard(true) : setEditing(false));
  // Changed fields only; an emptied optional field is sent as "" and cleared by the server.
  const onSubmit = (values) => {
    const diff = buildDiff(values, profile, { keys: KEYS });
    if (!Object.keys(diff).length) { setEditing(false); return; }
    update.mutate(diff);
  };
  const phone = { pattern: { value: PHONE, message: t('workspace.profile.errors.phone') } };

  return (
    <ProfileSection
      title={t('workspace.profile.contact.title')} description={t('workspace.profile.contact.desc')}
      editable editing={editing} onEdit={() => setEditing(true)} editLabel={t('workspace.common.edit')}
    >
      {!editing ? (
        <div className="space-y-5">
          <InfoGrid cols={2}>
            <InfoItem label={t('workspace.profile.fields.workEmail')}>{profile.email}</InfoItem>
            <InfoItem label={t('workspace.profile.fields.mobile')}>{profile.mobile}</InfoItem>
            <InfoItem label={t('workspace.profile.fields.alternateMobile')}>{profile.alternateMobile}</InfoItem>
            <InfoItem label={t('workspace.profile.fields.currentAddress')}>{profile.currentAddress}</InfoItem>
            <InfoItem label={t('workspace.profile.fields.permanentAddress')}>{profile.permanentAddress}</InfoItem>
          </InfoGrid>
          <p className="flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-xs text-slate-500">
            <Info size={14} className="mt-0.5 shrink-0 text-slate-400" aria-hidden="true" />{t('workspace.profile.contact.note')}
          </p>
        </div>
      ) : (
        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
          <div className="grid gap-4 sm:grid-cols-2">
            <TextField id="ct-email" label={t('workspace.profile.fields.workEmail')} value={profile.email || ''} disabled readOnly hint={t('workspace.profile.emailManaged')} />
            <TextField id="ct-mobile" type="tel" autoComplete="tel" label={t('workspace.profile.fields.mobile')} error={errors.mobile?.message} {...register('mobile', { ...phone, required: t('workspace.form.required') })} />
            <TextField id="ct-alt" type="tel" label={t('workspace.profile.fields.alternateMobile')} error={errors.alternateMobile?.message} {...register('alternateMobile', phone)} />
          </div>
          <TextAreaField id="ct-cur" label={t('workspace.profile.fields.currentAddress')} error={errors.currentAddress?.message} {...register('currentAddress', { maxLength: { value: 500, message: t('workspace.form.maxLength', { n: 500 }) } })} />
          <TextAreaField id="ct-perm" label={t('workspace.profile.fields.permanentAddress')} error={errors.permanentAddress?.message} {...register('permanentAddress', { maxLength: { value: 500, message: t('workspace.form.maxLength', { n: 500 }) } })} />
          <div className="flex flex-wrap justify-end gap-2 border-t border-line pt-4">
            <WsButton variant="secondary" onClick={cancel}>{t('workspace.common.cancel')}</WsButton>
            <WsButton type="submit" disabled={update.isPending || !isDirty}>{update.isPending ? t('workspace.common.saving') : t('workspace.common.save')}</WsButton>
          </div>
        </form>
      )}
      <ConfirmModal
        open={confirmDiscard} title={t('workspace.form.discardTitle')} message={t('workspace.form.discardMessage')}
        confirmLabel={t('workspace.form.discard')} cancelLabel={t('workspace.form.keepEditing')} tone="danger"
        onConfirm={() => { setConfirmDiscard(false); reset(defaults()); setEditing(false); }} onCancel={() => setConfirmDiscard(false)}
      />
    </ProfileSection>
  );
}