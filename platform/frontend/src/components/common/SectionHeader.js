import Badge from './Badge';
import Reveal from './Reveal';

export default function SectionHeader({ eyebrow, title, description, align = 'start', badgeVariant, id }) {
  return (
    <Reveal className={`ws-section-header${align === 'center' ? ' ws-section-header--center' : ''}`}>
      {eyebrow && <Badge variant={badgeVariant}>{eyebrow}</Badge>}
      <h2 id={id}>{title}</h2>
      {description && <p>{description}</p>}
    </Reveal>
  );
}