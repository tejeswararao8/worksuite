import { Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { ROUTES } from '../../constants/routes';
import { scrollToSection } from '../../utils/scrollToSection';
import Container from './Container';
import Logo from './Logo';

export default function SiteFooter({ onRequestDemo }) {
  const { t } = useTranslation();
  const col = (title, links) => (
    <nav aria-label={title}>
      <h3>{title}</h3>
      <ul>
        {links.map(({ label, onClick, to }) => (
          <li key={label}>
            {to ? <Link className="ws-footer__link" to={to}>{label}</Link>
              : <button type="button" className="ws-footer__link" onClick={onClick}>{label}</button>}
          </li>
        ))}
      </ul>
    </nav>
  );
  const go = (id) => () => scrollToSection(id);
  return (
    <footer className="ws-footer">
      <Container>
        <div className="ws-footer__grid">
          <div className="ws-footer__brand">
            <Logo light />
            <p>{t('landing.footer.tagline')}</p>
          </div>
          {col(t('landing.footer.product'), [
            { label: t('landing.menus.coreHr.t'), onClick: go('overview') },
            { label: t('landing.menus.attendance.t'), onClick: go('overview') },
            { label: t('landing.menus.payroll.t'), onClick: go('overview') },
            { label: t('landing.nav.features'), onClick: go('showcase') },
          ])}
          {col(t('landing.footer.solutions'), [
            { label: t('landing.menus.hr.t'), onClick: go('roles') },
            { label: t('landing.menus.managers.t'), onClick: go('roles') },
            { label: t('landing.menus.employees.t'), onClick: go('roles') },
            { label: t('landing.menus.platform.t'), onClick: go('roles') },
          ])}
          {col(t('landing.footer.resources'), [
            { label: t('landing.menus.experience.t'), onClick: go('experience') },
            { label: t('landing.menus.automation.t'), onClick: go('automation') },
            { label: t('landing.menus.security.t'), onClick: go('security') },
          ])}
          {col(t('landing.footer.account'), [
            { label: t('landing.nav.contact'), onClick: onRequestDemo },
            { label: t('landing.nav.login'), to: ROUTES.LOGIN },
            { label: t('landing.nav.getStarted'), to: ROUTES.LOGIN },
          ])}
        </div>
        <div className="ws-footer__bottom">
          <span>© {new Date().getFullYear()} WorkSuite. {t('landing.footer.rights')}</span>
          <span className="ws-footer__legal">
            <Link className="ws-footer__link" to="/privacy">{t('landing.footer.privacy')}</Link>
            <Link className="ws-footer__link" to="/terms">{t('landing.footer.terms')}</Link>
          </span>
        </div>
      </Container>
    </footer>
  );
}