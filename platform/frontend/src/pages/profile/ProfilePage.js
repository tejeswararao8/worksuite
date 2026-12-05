import { useCallback, useState } from 'react';
import { Building2, CreditCard, Lock, Phone, UserRound, UserX } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import ConfirmModal from '../../components/workspace/ConfirmModal';
import BankSection from '../../components/workspace/profile/BankSection';
import ContactSection from '../../components/workspace/profile/ContactSection';
import EmploymentSection from '../../components/workspace/profile/EmploymentSection';
import PersonalInfoSection from '../../components/workspace/profile/PersonalInfoSection';
import ProfileHeader from '../../components/workspace/profile/ProfileHeader';
import SecuritySection from '../../components/workspace/profile/SecuritySection';
import WorkspaceCard from '../../components/workspace/WorkspaceCard';
import WorkspaceEmptyState from '../../components/workspace/WorkspaceEmptyState';
import WorkspaceError from '../../components/workspace/WorkspaceError';
import WorkspaceHeader from '../../components/workspace/WorkspaceHeader';
import WorkspaceLoading from '../../components/workspace/WorkspaceLoading';
import WorkspaceTabs from '../../components/workspace/WorkspaceTabs';
import { useEmploymentNames, useMyProfile } from '../../hooks/useWorkspace';
import { errorInfo } from '../../utils/apiError';

const TABS = [
  { id: 'personal', icon: UserRound },
  { id: 'employment', icon: Building2 },
  { id: 'contact', icon: Phone },
  { id: 'bank', icon: CreditCard },
  { id: 'security', icon: Lock },
];

export default function ProfilePage() {
  const { t } = useTranslation();
  const [tab, setTab] = useState('personal');
  const [dirty, setDirty] = useState(false);
  const [pendingTab, setPendingTab] = useState(null);
  const profileQ = useMyProfile();
  const profile = profileQ.data;
  const names = useEmploymentNames(profile);
  const setDirtyStable = useCallback((v) => setDirty(v), []);

  const requestTab = (id) => (dirty && id !== tab ? setPendingTab(id) : setTab(id));
  const tabs = TABS.map((x) => ({ ...x, label: t(`workspace.profile.tabs.${x.id}`) }));
  const notLinked = profileQ.isError && errorInfo(profileQ.error).status === 404;

  return (
    <div>
      <WorkspaceHeader title={t('workspace.profile.title')} description={t('workspace.profile.subtitle')} />

      {profileQ.isLoading && (
        <WorkspaceCard bodyClassName="p-0"><WorkspaceLoading variant="form" rows={4} label={t('workspace.common.loading')} /></WorkspaceCard>
      )}

      {profileQ.isError && (
        <WorkspaceCard bodyClassName="p-0">
          {notLinked ? (
            <WorkspaceEmptyState icon={UserX} title={t('workspace.profile.notLinkedTitle')} description={t('workspace.profile.notLinkedDesc')} />
          ) : (
            <WorkspaceError title={t('workspace.profile.loadError')} description={errorInfo(profileQ.error).message} onRetry={profileQ.refetch} retryLabel={t('workspace.common.retry')} />
          )}
        </WorkspaceCard>
      )}

      {profile && (
        <div className="space-y-5">
          <ProfileHeader profile={profile} names={names} />
          <WorkspaceTabs idPrefix="profile" tabs={tabs} active={tab} onChange={requestTab} label={t('workspace.profile.title')} />
          <div role="tabpanel" id="profile-panel" aria-labelledby={`profile-tab-${tab}`} key={tab} className="animate-pop">
            {tab === 'personal' && <PersonalInfoSection profile={profile} onDirtyChange={setDirtyStable} />}
            {tab === 'employment' && <EmploymentSection profile={profile} />}
            {tab === 'contact' && <ContactSection profile={profile} onDirtyChange={setDirtyStable} />}
            {tab === 'bank' && <BankSection />}
            {tab === 'security' && <SecuritySection />}
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!pendingTab} title={t('workspace.form.discardTitle')} message={t('workspace.form.discardMessage')}
        confirmLabel={t('workspace.form.discard')} cancelLabel={t('workspace.form.keepEditing')} tone="danger"
        onConfirm={() => { setDirty(false); setTab(pendingTab); setPendingTab(null); }} onCancel={() => setPendingTab(null)}
      />
    </div>
  );
}