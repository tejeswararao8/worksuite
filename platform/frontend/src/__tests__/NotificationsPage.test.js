import { fireEvent, screen, waitFor } from '@testing-library/react';
import NotificationsPage from '../pages/notifications/NotificationsPage';
import { notificationApi } from '../api/services';
import { apiError, ok, renderWithQuery } from '../testing/testUtils';

jest.mock('react-i18next', () => ({ useTranslation: () => ({ t: (k) => k }) }));
jest.mock('../api/services', () => ({
  notificationApi: { getAll: jest.fn(), getUnreadCount: jest.fn(), markRead: jest.fn(), markAllRead: jest.fn(), remove: jest.fn() },
}));
jest.mock('../utils/errorHandler', () => ({ toastSuccess: jest.fn(), toastError: jest.fn() }));

const page = (content) => ok({ content, page: 0, size: 20, totalElements: content.length, totalPages: 1, hasNext: false });
const N1 = { id: 'n1', title: 'Leave request approved', message: 'Your Casual Leave was approved', type: 'WORKFLOW_APPROVAL', read: false, createdAt: '2026-12-05T01:53:00' };

beforeEach(() => {
  jest.clearAllMocks();
  notificationApi.getUnreadCount.mockReturnValue(ok({ count: 1 }));
});

test('lists notifications and marks one read via POST /{id}/read', async () => {
  notificationApi.getAll.mockReturnValue(page([N1]));
  notificationApi.markRead.mockReturnValue(ok(N1));
  renderWithQuery(<NotificationsPage />);
  fireEvent.click(await screen.findByText('Leave request approved'));
  await waitFor(() => expect(notificationApi.markRead).toHaveBeenCalled());
  expect(notificationApi.markRead.mock.calls[0][0]).toBe('n1');
});

test('delete requires confirmation', async () => {
  notificationApi.getAll.mockReturnValue(page([N1]));
  notificationApi.remove.mockReturnValue(Promise.resolve({ status: 204 }));
  renderWithQuery(<NotificationsPage />);
  fireEvent.click(await screen.findByLabelText('workspace.notifications.remove'));
  expect(notificationApi.remove).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole('button', { name: 'common.delete' }));
  await waitFor(() => expect(notificationApi.remove).toHaveBeenCalled());
  expect(notificationApi.remove.mock.calls[0][0]).toBe('n1');
});

test('load failure shows an error with retry instead of an empty list', async () => {
  notificationApi.getAll.mockReturnValueOnce(Promise.reject(apiError(500, 'An unexpected error occurred'))).mockReturnValue(page([N1]));
  renderWithQuery(<NotificationsPage />);
  expect(await screen.findByText('workspace.notifications.loadError')).toBeInTheDocument();
  expect(screen.queryByText('common.noNotifications')).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole('button', { name: 'workspace.common.retry' }));
  expect(await screen.findByText('Leave request approved')).toBeInTheDocument();
});
