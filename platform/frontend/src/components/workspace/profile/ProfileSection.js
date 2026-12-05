import { Pencil } from 'lucide-react';
import WorkspaceCard from '../WorkspaceCard';
import { WsButton } from '../FormFields';

/** A profile panel with an optional Edit button; the body switches between read and edit content. */
export default function ProfileSection({ title, description, editable, editing, onEdit, editLabel, children }) {
  return (
    <WorkspaceCard
      title={title} subtitle={description} bodyClassName="p-5 sm:p-6"
      action={editable && !editing ? (
        <WsButton variant="secondary" size="sm" onClick={onEdit}><Pencil size={14} aria-hidden="true" />{editLabel}</WsButton>
      ) : null}
    >
      {children}
    </WorkspaceCard>
  );
}