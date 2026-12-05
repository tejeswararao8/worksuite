import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { selfServiceApi } from '../../../api/services';
import { toastError, toastSuccess } from '../../../utils/errorHandler';

/**
 * Sends only the fields that actually changed to PUT /me/profile. The service ignores null fields,
 * so unchanged and unknown values are never overwritten (the profile read does not return every writable field).
 */
export function useProfileUpdate(onDone) {
  const qc = useQueryClient();
  const { t } = useTranslation();
  return useMutation({
    mutationFn: selfServiceApi.updateProfile,
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['my-profile'] });
      toastSuccess(t('workspace.profile.saved'));
      onDone?.();
    },
    onError: toastError,
  });
}

/** Changed fields only. Enum fields are skipped when blank (an empty string is not a valid enum value). */
export function buildDiff(values, original, { keys, enumKeys = [], writeOnly = [] }) {
  const diff = {};
  keys.forEach((k) => {
    const next = (values[k] ?? '').toString().trim();
    const prev = (original?.[k] ?? '').toString().trim();
    if (writeOnly.includes(k)) { if (next) diff[k] = next; return; }
    if (next === prev) return;
    if (enumKeys.includes(k) && !next) return;
    diff[k] = next;
  });
  return diff;
}