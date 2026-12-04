import { useTranslation } from 'react-i18next';
import { Bell, CalendarPlus, Clock, FileText, Megaphone, CheckCircle2, Wallet } from 'lucide-react';

/** Employee self-service portal illustration. */
export default function PortalMockup() {
  const { t } = useTranslation();
  return (
    <div className="ws-portal" aria-hidden="true">
      <div className="ws-portal__top">
        <div>
          <strong>{t('landing.mock.welcome')}</strong>
          <small>{t('landing.mock.sample')}</small>
        </div>
        <span className="ws-portal__bell"><Bell size={16} /></span>
      </div>
      <div className="ws-portal__grid">
        <div className="ws-portal__tile ws-portal__tile--hero">
          <small>{t('landing.mock.leaveBalance')}</small>
          <strong>14 <span>{t('landing.mock.days')}</span></strong>
          <div className="ws-portal__actions">
            <span><CalendarPlus size={14} /> {t('landing.mock.applyLeave')}</span>
            <span><Clock size={14} /> {t('landing.mock.checkIn')}</span>
          </div>
        </div>
        <div className="ws-portal__tile">
          <Megaphone size={16} />
          <b>{t('landing.mock.announcements')}</b>
          <small>{t('landing.mock.announcementText')}</small>
        </div>
        <div className="ws-portal__tile">
          <CheckCircle2 size={16} />
          <b>{t('landing.mock.approvals')}</b>
          <div className="ws-progress ws-progress--v"><span style={{ width: '66%' }} /></div>
        </div>
        <div className="ws-portal__tile">
          <FileText size={16} />
          <b>{t('landing.mock.documents')}</b>
          <small>{t('landing.mock.payslip')}</small>
        </div>
        <div className="ws-portal__tile">
          <Wallet size={16} />
          <b>{t('landing.mock.payroll')}</b>
          <div className="ws-progress"><span style={{ width: '82%' }} /></div>
        </div>
      </div>
    </div>
  );
}