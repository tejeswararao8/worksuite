import { useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { useUnsavedChanges } from '../../../hooks/useUnsavedChanges';
import { fmtDate, titleCase, todayISO } from '../../../utils/format';
import ConfirmModal from '../ConfirmModal';
import { SelectField, TextField, WsButton } from '../FormFields';
import InfoGrid, { InfoItem } from './InfoGrid';
import ProfileSection from './ProfileSection';
import { buildDiff, useProfileUpdate } from './useProfileUpdate';

const KEYS = ['dateOfBirth', 'gender', 'maritalStatus', 'nationality', 'bloodGroup'];
const ENUMS = ['gender', 'maritalStatus'];
const BLOOD = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
const GENDERS = ['MALE', 'FEMALE', 'OTHER'];
const MARITAL = ['SINGLE', 'MARRIED', 'DIVORCED', 'WIDOWED'];

export default function PersonalInfoSection({ profile, onDirtyChange }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const [editing, setEditing] = useState(false);
  const [confirmDiscard, setConfirmDiscard] = useState(false);
  const defaults = () => Object.fromEntries(KEYS.map((k) => [k, profile[k] ?? '']));
  const { register, handleSubmit, reset, formState: { errors, isDirty } } = useForm({ defaultValues: defaults() });
  const update = useProfileUpdate(() => setEditing(false));

  useEffect(() => { if (!editing) reset(defaults()); }, [profile, editing]); // eslint-disable-line react-hooks/exhaustive-deps
  useEffect(() => { onDirtyChange?.(editing && isDirty); return () => onDirtyChange?.(false); }, [editing, isDirty, onDirtyChange]);
  useUnsavedChanges(editing && isDirty);

  const label = (k, v) => (v ? t(`workspace.profile.enum.${k}.${v}`, titleCase(v)) : '');
  const cancel = () => (isDirty ? setConfirmDiscard(true) : setEditing(false));
  const onSubmit = (values) => {
    const diff = buildDiff(values, profile, { keys: KEYS, enumKeys: ENUMS });
    if (!Object.keys(diff).length) { setEditing(false); return; }
    update.mutate(diff);
  };
  const req = t('workspace.form.required');

  return (
    <ProfileSection
      title={t('workspace.profile.personal.title')} description={t('workspace.profile.personal.desc')}
      editable editing={editing} onEdit={() => setEditing(true)} editLabel={t('workspace.common.edit')}
    >
      {!editing ? (
        <InfoGrid>
          <InfoItem label={t('workspace.profile.fields.firstName')}>{profile.firstName}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.lastName')}>{profile.lastName}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.dateOfBirth')}>{profile.dateOfBirth && fmtDate(profile.dateOfBirth, currentLang)}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.gender')}>{label('gender', profile.gender)}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.maritalStatus')}>{label('maritalStatus', profile.maritalStatus)}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.nationality')}>{profile.nationality}</InfoItem>
          <InfoItem label={t('workspace.profile.fields.bloodGroup')}>{profile.bloodGroup}</InfoItem>
        </InfoGrid>
      ) : (
        <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-5">
          <div className="grid gap-4 sm:grid-cols-2">
            <TextField id="pi-first" label={t('workspace.profile.fields.firstName')} value={profile.firstName || ''} disabled readOnly hint={t('workspace.profile.nameManaged')} />
            <TextField id="pi-last" label={t('workspace.profile.fields.lastName')} value={profile.lastName || ''} disabled readOnly />
            <TextField
              id="pi-dob" type="date" label={t('workspace.profile.fields.dateOfBirth')} max={todayISO()} min="1900-01-01"
              error={errors.dateOfBirth?.message}
              {...register('dateOfBirth', { validate: (v) => !v || v <= todayISO() || t('workspace.profile.errors.dobFuture') })}
            />
            <SelectField id="pi-gender" label={t('workspace.profile.fields.gender')} {...register('gender')}>
              <option value="">{t('workspace.common.select')}</option>
              {GENDERS.map((g) => <option key={g} value={g}>{label('gender', g)}</option>)}
            </SelectField>
            <SelectField id="pi-marital" label={t('workspace.profile.fields.maritalStatus')} {...register('maritalStatus')}>
              <option value="">{t('workspace.common.select')}</option>
              {MARITAL.map((g) => <option key={g} value={g}>{label('maritalStatus', g)}</option>)}
            </SelectField>
            <TextField
              id="pi-nat" label={t('workspace.profile.fields.nationality')} autoComplete="country-name" error={errors.nationality?.message}
              {...register('nationality', { maxLength: { value: 60, message: t('workspace.form.maxLength', { n: 60 }) } })}
            />
            <SelectField id="pi-blood" label={t('workspace.profile.fields.bloodGroup')} {...register('bloodGroup')}>
              <option value="">{t('workspace.common.select')}</option>
              {(profile.bloodGroup && !BLOOD.includes(profile.bloodGroup) ? [profile.bloodGroup, ...BLOOD] : BLOOD).map((g) => <option key={g} value={g}>{g}</option>)}
            </SelectField>
          </div>
          <p className="text-xs text-slate-400"><span className="text-rose-500">*</span> {req}</p>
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