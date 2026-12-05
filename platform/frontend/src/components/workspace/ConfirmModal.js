import WorkspaceModal from './WorkspaceModal';
import { WsButton } from './FormFields';

/** Generic confirmation dialog (the shared ConfirmDialog is delete-specific). */
export default function ConfirmModal({ open, title, message, confirmLabel, cancelLabel, tone = 'primary', busy, onConfirm, onCancel }) {
  return (
    <WorkspaceModal open={open} onClose={onCancel} title={title} size="sm" closeLabel={cancelLabel}>
      <p className="text-sm text-slate-600">{message}</p>
      <div className="mt-5 flex justify-end gap-2">
        <WsButton variant="secondary" onClick={onCancel}>{cancelLabel}</WsButton>
        <WsButton variant={tone === 'danger' ? 'danger' : 'primary'} onClick={onConfirm} disabled={busy} data-autofocus>{confirmLabel}</WsButton>
      </div>
    </WorkspaceModal>
  );
}