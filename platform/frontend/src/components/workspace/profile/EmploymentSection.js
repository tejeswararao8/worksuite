import { Lock } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useLanguage } from '../../../context/LanguageContext';
import { useEmploymentNames } from '../../../hooks/useWorkspace';
import { fmtDate, titleCase } from '../../../utils/format';
import StatusPill from '../StatusPill';
import InfoGrid, { InfoItem } from './InfoGrid';
import ProfileSection from './ProfileSection';

const STATUS_TONE = { ACTIVE: 'success', PROBATION: 'warning', ON_LEAVE: 'info', RESIGNED: 'neutral', TERMINATED: 'danger', RETIRED: 'neutral' };

/** Read-only: employment fields are maintained by HR and are not part of the self-service update API. */
export default function EmploymentSection({ profile }) {
  const { t } = useTranslation();
  const { currentLang } = useLanguage();
  const names = useEmploymentNames(profile);
  const en = (k, v) => (v ? t(`workspace.profile.enum.${k}.${v}`, titleCase(v)) : '');
  return (
    <ProfileSection title={t('workspace.profile.employment.title')} description={t('workspace.profile.employment.desc')}>
      <InfoGrid>
        <InfoItem label={t('workspace.profile.fields.employeeId')} mono>{profile.employeeCode}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.designation')}>{names.designation}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.department')}>{names.department}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.branch')}>{names.branch}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.workLocation')}>{profile.workLocation}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.joiningDate')}>{profile.joiningDate && fmtDate(profile.joiningDate, currentLang)}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.employmentType')}>{en('employmentType', profile.employmentType)}</InfoItem>
        <InfoItem label={t('workspace.profile.fields.employmentStatus')}>
          {profile.employmentStatus && <StatusPill tone={STATUS_TONE[profile.employmentStatus] || 'neutral'}>{en('employmentStatus', profile.employmentStatus)}</StatusPill>}
        </InfoItem>
        <InfoItem label={t('workspace.profile.fields.manager')}>{names.manager}</InfoItem>
      </InfoGrid>
      <p className="mt-6 flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-xs text-slate-500">
        <Lock size={14} className="mt-0.5 shrink-0 text-slate-400" aria-hidden="true" />{t('workspace.profile.employment.note')}
      </p>
    </ProfileSection>
  );
}