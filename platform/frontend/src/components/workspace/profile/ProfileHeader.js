import { BadgeCheck, Briefcase, Building2, Mail, MapPin } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { titleCase } from '../../../utils/format';
import StatusPill from '../StatusPill';

const STATUS_TONE = { ACTIVE: 'success', PROBATION: 'warning', ON_LEAVE: 'info', RESIGNED: 'neutral', TERMINATED: 'danger', RETIRED: 'neutral' };
// Fields the profile read returns and the employee may fill in; completeness is measured only on these.
const MEASURED = ['mobile', 'gender', 'dateOfBirth', 'nationality', 'maritalStatus', 'bloodGroup'];

export default function ProfileHeader({ profile, names }) {
  const { t } = useTranslation();
  const filled = MEASURED.filter((k) => profile[k]).length;
  const pct = Math.round((filled / MEASURED.length) * 100);
  const initials = `${profile.firstName?.[0] ?? ''}${profile.lastName?.[0] ?? ''}`.toUpperCase();
  const meta = [
    [Briefcase, names.designation], [Building2, names.department], [MapPin, names.branch || profile.workLocation], [Mail, profile.email],
  ].filter(([, v]) => v);

  return (
    <section className="relative overflow-hidden rounded-2xl border border-line bg-white shadow-card animate-rise">
      <div className="h-20 bg-gradient-to-r from-brand-blue via-brand-primary to-brand-violet sm:h-24" aria-hidden="true">
        <div className="h-full w-full bg-[radial-gradient(60%_120%_at_85%_0%,rgba(6,182,212,0.35),transparent_60%)]" />
      </div>
      <div className="flex flex-col gap-5 px-5 pb-5 sm:flex-row sm:items-end sm:gap-6 sm:px-7 sm:pb-6">
        <div className="-mt-10 shrink-0 sm:-mt-12">
          {profile.photoUrl ? (
            <img src={profile.photoUrl} alt="" className="h-20 w-20 rounded-2xl border-4 border-white object-cover shadow-md sm:h-24 sm:w-24" />
          ) : (
            <span className="grid h-20 w-20 place-items-center rounded-2xl border-4 border-white bg-gradient-to-br from-indigo-100 to-violet-100 text-2xl font-semibold text-indigo-700 shadow-md sm:h-24 sm:w-24 sm:text-3xl" aria-hidden="true">{initials}</span>
          )}
        </div>
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-2">
            <h2 className="truncate text-xl font-semibold tracking-tight text-ink sm:text-2xl">{profile.firstName} {profile.lastName}</h2>
            {profile.employmentStatus && <StatusPill tone={STATUS_TONE[profile.employmentStatus] || 'neutral'}>{t(`workspace.profile.enum.employmentStatus.${profile.employmentStatus}`, titleCase(profile.employmentStatus))}</StatusPill>}
          </div>
          <p className="mt-0.5 text-sm text-slate-500">{t('workspace.profile.fields.employeeId')} <span className="font-mono text-slate-700">{profile.employeeCode}</span></p>
          <ul className="mt-3 flex flex-wrap gap-x-5 gap-y-1.5 text-sm text-slate-600">
            {meta.map(([Icon, v]) => <li key={v} className="flex min-w-0 items-center gap-1.5"><Icon size={14} className="shrink-0 text-slate-400" aria-hidden="true" /><span className="truncate">{v}</span></li>)}
          </ul>
        </div>
        <div className="w-full shrink-0 rounded-xl bg-slate-50 p-3 sm:w-52">
          <div className="flex items-center justify-between text-xs">
            <span className="flex items-center gap-1.5 font-medium text-slate-600"><BadgeCheck size={14} className={pct === 100 ? 'text-emerald-500' : 'text-slate-400'} aria-hidden="true" />{t('workspace.profile.completeness')}</span>
            <span className="font-semibold text-ink">{filled}/{MEASURED.length}</span>
          </div>
          <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-slate-200" role="progressbar" aria-valuenow={pct} aria-valuemin={0} aria-valuemax={100} aria-label={t('workspace.profile.completeness')}>
            <div className="h-full rounded-full bg-gradient-to-r from-brand-blue to-brand-violet transition-all duration-nav ease-nav" style={{ width: `${pct}%` }} />
          </div>
        </div>
      </div>
    </section>
  );
}