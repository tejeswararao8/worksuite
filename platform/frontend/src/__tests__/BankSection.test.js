import { fireEvent, screen, waitFor } from '@testing-library/react';
import BankSection from '../components/workspace/profile/BankSection';
import { selfServiceApi } from '../api/services';
import { toastSuccess } from '../utils/errorHandler';
import { ok, renderWithQuery } from '../testing/testUtils';

jest.mock('react-i18next', () => ({ useTranslation: () => ({ t: (k, o) => (o ? `${k} ${JSON.stringify(o)}` : k) }) }));
jest.mock('../api/services', () => ({
  selfServiceApi: { getBankDetails: jest.fn(), addBankDetail: jest.fn(), updateBankDetail: jest.fn(), deleteBankDetail: jest.fn() },
}));
jest.mock('../utils/errorHandler', () => ({ toastSuccess: jest.fn(), toastError: jest.fn() }));

const BANK = {
  id: 'b1', bankName: 'Emirates NBD', accountHolderName: 'Eli Employee',
  accountNumber: '*********8901', iban: '*******************3456', swiftCode: 'EBILAEAD', currency: 'AED', isPrimary: true,
};

beforeEach(() => jest.clearAllMocks());

test('shows the masked values from the server and offers no reveal toggle', async () => {
  selfServiceApi.getBankDetails.mockReturnValue(ok([BANK]));
  renderWithQuery(<BankSection />);
  const acct = await screen.findByTestId('bank-account-masked');
  expect(acct).toHaveTextContent('8901');
  expect(acct.textContent).not.toMatch(/\d{5,}/);
  expect(screen.queryByLabelText('workspace.profile.bank.reveal')).not.toBeInTheDocument();
});

test('edit form never pre-fills account number or IBAN, and blank keeps them', async () => {
  selfServiceApi.getBankDetails.mockReturnValue(ok([BANK]));
  selfServiceApi.updateBankDetail.mockReturnValue(ok(BANK));
  renderWithQuery(<BankSection />);
  fireEvent.click(await screen.findByLabelText(/workspace.profile.bank.editAccount/));
  expect(screen.getByLabelText(/workspace.profile.bank.accountNumber/)).toHaveValue('');
  expect(screen.getByLabelText(/workspace.profile.bank.iban/)).toHaveValue('');

  fireEvent.change(screen.getByLabelText(/workspace.profile.bank.branch/), { target: { value: 'Marina' } });
  fireEvent.click(screen.getByRole('button', { name: 'workspace.common.save' }));

  await waitFor(() => expect(selfServiceApi.updateBankDetail).toHaveBeenCalled());
  const [, payload] = selfServiceApi.updateBankDetail.mock.calls[0];
  expect(payload.branchName).toBe('Marina');
  expect(payload).not.toHaveProperty('accountNumber');
  expect(payload).not.toHaveProperty('iban');
});

test('delete asks for confirmation and reports success only after the server confirms', async () => {
  selfServiceApi.getBankDetails.mockReturnValue(ok([BANK]));
  let resolve;
  selfServiceApi.deleteBankDetail.mockReturnValue(new Promise((r) => { resolve = r; }));
  renderWithQuery(<BankSection />);

  fireEvent.click(await screen.findByLabelText(/workspace.profile.bank.deleteAccount/));
  expect(selfServiceApi.deleteBankDetail).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole('button', { name: 'workspace.profile.bank.deleteConfirm' }));

  await waitFor(() => expect(selfServiceApi.deleteBankDetail).toHaveBeenCalledWith('b1'));
  expect(toastSuccess).not.toHaveBeenCalled();
  resolve({ status: 204 });
  await waitFor(() => expect(toastSuccess).toHaveBeenCalledWith('workspace.profile.bank.deleted'));
});
