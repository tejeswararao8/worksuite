import { fetchAllPages } from '../hooks/useWorkspace';

jest.mock('../api/services', () => ({ attendanceApi: {}, employeeApi: {}, leaveApi: {}, selfServiceApi: {} }));

const resp = (content, hasNext) => ({ data: { success: true, data: { content, hasNext } } });

test('follows hasNext until the last page and requests size 100', async () => {
  const fetchPage = jest.fn()
    .mockResolvedValueOnce(resp([1, 2], true))
    .mockResolvedValueOnce(resp([3], false));
  await expect(fetchAllPages(fetchPage)).resolves.toEqual([1, 2, 3]);
  expect(fetchPage).toHaveBeenNthCalledWith(1, { page: 0, size: 100 });
  expect(fetchPage).toHaveBeenNthCalledWith(2, { page: 1, size: 100 });
});

test('propagates errors instead of returning a partial list', async () => {
  const fetchPage = jest.fn().mockResolvedValueOnce(resp([1], true)).mockRejectedValueOnce(new Error('boom'));
  await expect(fetchAllPages(fetchPage)).rejects.toThrow('boom');
});
