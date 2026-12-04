import { Check } from 'lucide-react';
import { useTranslation } from 'react-i18next';

/** Floating leave-approval card. `approved` flips the pending row into its approved state. */
export default function HeroApprovalCard({ approved }) {
  const { t } = useTranslation();
  return (
    <div className="ws-hd__card ws-hd__approvals">
      <div className="ws-hd__card-head">{t('landing.hd.approvals.title')}</div>
      <div className="ws-appr">
        <i className="ws-avatar ws-avatar--b">RM</i>
        <div className="ws-appr__who"><b>Rahul M.</b><small>{t('landing.hd.approvals.type')}</small></div>
      </div>
      <div className={`ws-appr__actions${approved ? ' is-done' : ''}`}>
        {approved ? (
          <span className="ws-appr__ok"><Check size={13} strokeWidth={3} /> {t('landing.hd.approvals.approved')}</span>
        ) : (
          <>
            <span className="ws-appr__btn ws-appr__btn--ok">{t('landing.hd.approvals.approve')}</span>
            <span className="ws-appr__btn">{t('landing.hd.approvals.decline')}</span>
          </>
        )}
      </div>
    </div>
  );
}