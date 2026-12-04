import { useNavigate } from 'react-router-dom';
import '../../styles/website/website.css';
import SiteNavbar from '../../components/common/SiteNavbar';

/**
 * Adds the public website navbar above an existing page (used for /login) without
 * wrapping or restyling the page itself. Section links return to the homepage.
 */
export default function PublicShell({ children }) {
  const navigate = useNavigate();
  return (
    <>
      <div className="ws-site ws-site--bar">
        <SiteNavbar
          onNavigate={(id) => navigate('/', { state: { scrollTo: id } })}
          onRequestDemo={() => navigate('/', { state: { openDemo: true } })}
        />
      </div>
      {children}
    </>
  );
}