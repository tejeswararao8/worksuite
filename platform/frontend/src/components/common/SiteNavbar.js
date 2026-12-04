import { useCallback, useEffect, useMemo, useState } from 'react';
import { Menu } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import LanguageSwitcher from '../ui/LanguageSwitcher';
import { ROUTES } from '../../constants/routes';
import { scrollToSection } from '../../utils/scrollToSection';
import { MEGA_PRODUCT, MEGA_SOLUTIONS, RESOURCES_MENU } from '../landing/landingData';
import Button from './Button';
import Container from './Container';
import Logo from './Logo';
import MegaMenu from './MegaMenu';
import MobileMenu from './MobileMenu';
import NavDropdown from './NavDropdown';

/** Public website navbar: sticky, transparent to solid on scroll, mega menus, mobile drawer. */
export default function SiteNavbar({ onRequestDemo, onNavigate }) {
  // On pages other than the homepage, onNavigate sends the visitor to the section on / instead of scrolling.
  const scrollTo = onNavigate || scrollToSection;
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    let raf = 0;
    const onScroll = () => {
      cancelAnimationFrame(raf);
      raf = requestAnimationFrame(() => setScrolled(window.scrollY > 8));
    };
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => { window.removeEventListener('scroll', onScroll); cancelAnimationFrame(raf); };
  }, []);

  const closeMobile = useCallback(() => setMobileOpen(false), []);
  const go = useCallback((id) => {
    setMobileOpen(false);
    setTimeout(() => scrollTo(id), 30); // let the drawer release its scroll lock first
  }, [scrollTo]);
  const demo = useCallback(() => { setMobileOpen(false); onRequestDemo(); }, [onRequestDemo]);

  const build = useCallback((menu, groups) => groups.map((g) => ({
    key: g.key,
    label: t(`landing.mega.${menu}.groups.${g.key}`),
    items: g.items.map((i) => ({
      ...i,
      title: t(`landing.mega.${menu}.items.${i.key}.t`),
      desc: t(`landing.mega.${menu}.items.${i.key}.d`),
    })),
  })), [t]);

  const productGroups = useMemo(() => build('product', MEGA_PRODUCT), [build]);
  const solutionGroups = useMemo(() => build('solutions', MEGA_SOLUTIONS), [build]);
  const resources = RESOURCES_MENU.map((r) => ({
    ...r, title: t(`landing.menus.${r.key}.t`), desc: t(`landing.menus.${r.key}.d`),
  }));

  const featured = (menu, onClick) => ({
    eyebrow: t(`landing.mega.${menu}.featured.eyebrow`),
    title: t(`landing.mega.${menu}.featured.title`),
    text: t(`landing.mega.${menu}.featured.text`),
    cta: t(`landing.mega.${menu}.featured.cta`),
    onClick,
  });

  const mobileGroups = [
    { key: 'product', label: t('landing.nav.product'), items: productGroups.flatMap((g) => g.items) },
    { key: 'solutions', label: t('landing.nav.solutions'), items: solutionGroups.flatMap((g) => g.items) },
    { key: 'resources', label: t('landing.nav.resources'), items: resources },
  ].map((g) => ({ ...g, items: g.items.map((i) => ({ ...i, onSelect: () => go(i.to) })) }));
  const mobileLinks = [
    { key: 'features', label: t('landing.nav.features'), onSelect: () => go('showcase') },
    { key: 'about', label: t('landing.nav.about'), onSelect: () => go('overview') },
    { key: 'contact', label: t('landing.nav.contact'), onSelect: demo },
  ];

  return (
    <header className={`ws-nav${scrolled ? ' is-scrolled' : ''}`}>
      <Container className="ws-nav__inner">
        <Logo />
        <nav className="ws-nav__links" aria-label={t('landing.nav.label')}>
          <NavDropdown label={t('landing.nav.product')} variant="mega">
            {({ close }) => (
              <MegaMenu
                groups={productGroups}
                onSelect={(id) => { close(); scrollTo(id); }}
                featured={featured('product', () => { close(); onRequestDemo(); })}
              />
            )}
          </NavDropdown>
          <NavDropdown label={t('landing.nav.solutions')} variant="mega">
            {({ close }) => (
              <MegaMenu
                groups={solutionGroups}
                onSelect={(id) => { close(); scrollTo(id); }}
                featured={featured('solutions', () => { close(); scrollTo('roles'); })}
              />
            )}
          </NavDropdown>
          <button type="button" className="ws-nav__link" onClick={() => scrollTo('showcase')}>{t('landing.nav.features')}</button>
          <NavDropdown label={t('landing.nav.resources')} variant="narrow">
            {({ close }) => (
              <ul className="ws-menu__list">
                {resources.map(({ key, icon: Icon, title, desc, to }) => (
                  <li key={key}>
                    <button type="button" className="ws-menu__item" onClick={() => { close(); scrollTo(to); }}>
                      <span className="ws-menu__icon" aria-hidden="true"><Icon size={18} /></span>
                      <span><span className="ws-menu__title">{title}</span><span className="ws-menu__desc">{desc}</span></span>
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </NavDropdown>
          <button type="button" className="ws-nav__link" onClick={() => scrollTo('overview')}>{t('landing.nav.about')}</button>
          <button type="button" className="ws-nav__link" onClick={onRequestDemo}>{t('landing.nav.contact')}</button>
        </nav>
        <div className="ws-nav__actions">
          <span className="ws-nav__lang"><LanguageSwitcher /></span>
          {isAuthenticated ? (
            <Button to={ROUTES.DASHBOARD}>{t('landing.nav.dashboard')}</Button>
          ) : (
            <>
              <Button variant="ghost" to={ROUTES.LOGIN}>{t('landing.nav.login')}</Button>
              <Button to={ROUTES.LOGIN}>{t('landing.nav.getStarted')}</Button>
            </>
          )}
        </div>
        <button
          type="button"
          className="ws-nav__toggle"
          aria-label={t('landing.nav.openMenu')}
          aria-expanded={mobileOpen}
          aria-controls="ws-mobile-menu"
          onClick={() => setMobileOpen(true)}
        >
          <Menu size={20} aria-hidden="true" />
        </button>
      </Container>
      <MobileMenu open={mobileOpen} onClose={closeMobile} groups={mobileGroups} links={mobileLinks}>
        <LanguageSwitcher />
        {isAuthenticated ? (
          <Button size="lg" to={ROUTES.DASHBOARD}>{t('landing.nav.dashboard')}</Button>
        ) : (
          <>
            <Button size="lg" to={ROUTES.LOGIN}>{t('landing.nav.getStarted')}</Button>
            <Button size="lg" variant="secondary" to={ROUTES.LOGIN}>{t('landing.nav.login')}</Button>
          </>
        )}
      </MobileMenu>
    </header>
  );
}