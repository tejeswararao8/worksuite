import { useQuery, useMutation, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { notificationApi } from '../api/services';
import { QUERY_KEYS } from '../constants/queryKeys';
import { toastSuccess, toastError } from '../utils/errorHandler';

/**
 * In-app notifications for the signed-in user (backend scopes them to the caller and tenant).
 * Mutations only report success after the backend confirms.
 */
export function useNotifications({ page = 0, size = 50 } = {}) {
  const { t } = useTranslation();
  const qc = useQueryClient();

  const { data, isLoading, isError, error, refetch, isFetching } = useQuery({
    queryKey: [...QUERY_KEYS.NOTIFICATIONS, page, size],
    queryFn: () => notificationApi.getAll({ page, size }),
    placeholderData: keepPreviousData,
  });

  const { data: countData } = useQuery({
    queryKey: QUERY_KEYS.UNREAD_COUNT,
    queryFn: notificationApi.getUnreadCount,
    refetchInterval: 30000,
  });

  const invalidate = () => {
    qc.invalidateQueries({ queryKey: QUERY_KEYS.NOTIFICATIONS });
    qc.invalidateQueries({ queryKey: QUERY_KEYS.UNREAD_COUNT });
  };

  const markReadMutation = useMutation({
    mutationFn: notificationApi.markRead,
    onSuccess: invalidate,
    onError: toastError,
  });

  const markAllReadMutation = useMutation({
    mutationFn: notificationApi.markAllRead,
    onSuccess: () => { invalidate(); toastSuccess(t('common.markAllRead')); },
    onError: toastError,
  });

  const removeMutation = useMutation({
    mutationFn: notificationApi.remove,
    onSuccess: () => { invalidate(); toastSuccess(t('common.deleteSuccess')); },
    onError: toastError,
  });

  const pageData = data?.data?.data;
  const notifications = pageData?.content || (Array.isArray(pageData) ? pageData : []);
  const unreadCount   = countData?.data?.data?.count || 0;

  return {
    notifications, isLoading, isError, error, isFetching, refetch,
    totalPages: pageData?.totalPages ?? 1,
    totalElements: pageData?.totalElements ?? notifications.length,
    unreadCount,
    markReadMutation, markAllReadMutation, removeMutation,
  };
}
