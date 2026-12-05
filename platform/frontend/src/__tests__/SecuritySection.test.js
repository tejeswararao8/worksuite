import { fireEvent, screen, waitFor } from '@testing-library/react';
import SecuritySection from '../components/workspace/profile/SecuritySection';
import { authApi } from '../api/services';
import { toastError, toastSuccess } from '../utils/errorHandler';
import { apiError, renderWithQuery } from '../testing/testUtils';

jest.mock('react-i18next', () => ({ useTranslation: () => ({ t: (k) => k }) }));
jest.mock('../api/services', () => ({ authApi: { changePassword: jest.fn() } }));
jest.mock('../utils/errorHandler', () => ({ toastSuccess: jest.fn(), toastError: jest.fn() }));
jest.mock('../context/AuthContext', () => ({ useAuth: () => ({ user: { email: 'me@example.com', role: 'EMPLOYEE' } }) }));
jest.mock('../context/LanguageContext', () => ({ useLanguage: () => ({ currentLang: 'en' }) }));
jest.mock('../utils/tokenInfo', () => ({ getTokenExpiry: () => null }));

beforeEach(() => jest.clearAllMocks());

const fill = (current, next, confirm) => {
  fireEvent.change(screen.getByLabelText(/workspace.security.current/), { target: { value: current } });
  fireEvent.change(screen.getByLabelText(/^workspace.security.new/), { target: { value: next } });
  fireEvent.change(screen.getByLabelText(/workspace.security.confirm/), { target: { value: confirm } });
  fireEvent.click(screen.getByRole('button', { name: /workspace.security.update/ }));
};

test('weak password is rejected on the client and never sent', async () => {
  renderWithQuery(<SecuritySection />);
  fill('Old#Pass1', 'alllowercase1', 'alllowercase1');
  expect(await screen.findByText('workspace.security.strength')).toBeInTheDocument();
  expect(authApi.changePassword).not.toHaveBeenCalled();
});

test('success is shown only after the backend confirms', async () => {
  let resolve;
  authApi.changePassword.mockReturnValue(new Promise((r) => { resolve = r; }));
  renderWithQuery(<SecuritySection />);
  fill('Old#Pass1', 'New#Pass2026', 'New#Pass2026');

  await waitFor(() => expect(authApi.changePassword).toHaveBeenCalledWith({
    currentPassword: 'Old#Pass1', newPassword: 'New#Pass2026', confirmPassword: 'New#Pass2026',
  }));
  expect(toastSuccess).not.toHaveBeenCalled();
  resolve({ data: { success: true } });
  await waitFor(() => expect(toastSuccess).toHaveBeenCalledWith('workspace.security.changed'));
});

test('server rejection (wrong current password) shows the error, not success', async () => {
  authApi.changePassword.mockRejectedValue(apiError(400, 'Current password is incorrect'));
  renderWithQuery(<SecuritySection />);
  fill('wrong', 'New#Pass2026', 'New#Pass2026');
  await waitFor(() => expect(toastError).toHaveBeenCalled());
  expect(toastError.mock.calls[0][0].response.data.message).toBe('Current password is incorrect');
  expect(toastSuccess).not.toHaveBeenCalled();
});
