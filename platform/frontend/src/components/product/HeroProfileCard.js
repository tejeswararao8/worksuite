import { useTranslation } from 'react-i18next';

/** Floating employee profile / activity card. */
export default function HeroProfileCard() {
  const { t } = useTranslation();
  return (
    <div className="ws-hd__card ws-hd__profile">
      <div className="ws-prof">
        <i className="ws-avatar ws-avatar--a ws-avatar--lg">AK</i>
        <div>
          <b>Aisha Khan</b>
          <small>{t('landing.hd.profile.role')}</small>
        </div>
        <span className="ws-pill ws-pill--active">{t('landing.hd.profile.active')}</span>
      </div>
      <ul className="ws-prof__log">
        <li><i className="is-ok" />{t('landing.hd.profile.a1')}</li>
        <li><i />{t('landing.hd.profile.a2')}</li>
        <li><i className="is-violet" />{t('landing.hd.profile.a3')}</li>
      </ul>
    </div>
  );
}