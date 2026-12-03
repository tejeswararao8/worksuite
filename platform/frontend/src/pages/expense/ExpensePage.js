import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Receipt, CheckCircle2, XCircle, Clock, Settings } from 'lucide-react';
import { expenseApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STATUS_COLOR = { PENDING: 'yellow', APPROVED: 'green', REJECTED: 'red', REIMBURSED: 'indigo' };
const STATUS_ICON = {
  PENDING:    <Clock size={14} className="text-yellow-500" />,
  APPROVED:   <CheckCircle2 size={14} className="text-green-500" />,
  REJECTED:   <XCircle size={14} className="text-red-500" />,
  REIMBURSED: <CheckCircle2 size={14} className="text-indigo-500" />,
};

export default function ExpensePage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const empId = user?.employeeId || user?.id;
  const [tab, setTab] = useState('my');
  const [createModal, setCreateModal] = useState(false);
  const [rejectModal, setRejectModal] = useState(null);
  const [catModal, setCatModal] = useState(false);

  const { data: catsData } = useQuery({
    queryKey: ['expense-categories'],
    queryFn: expenseApi.getCategories,
  });

  const { data: myData, isLoading: ml } = useQuery({
    queryKey: ['my-expenses', empId],
    queryFn: () => expenseApi.myExpenses(empId, { page: 0, size: 50 }),
    enabled: !!empId && tab === 'my',
  });

  const { data: pendingData, isLoading: pl } = useQuery({
    queryKey: ['pending-expenses'],
    queryFn: () => expenseApi.pendingApprovals({ page: 0, size: 50 }),
    enabled: tab === 'approvals',
  });

  const createMutation = useMutation({
    mutationFn: expenseApi.createExpense,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-expenses'] }); toastSuccess('Expense submitted'); setCreateModal(false); reset(); },
    onError: toastError,
  });

  const approveMutation = useMutation({
    mutationFn: expenseApi.approveExpense,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['pending-expenses'] }); toastSuccess('Expense approved'); },
    onError: toastError,
  });

  const rejectMutation = useMutation({
    mutationFn: ({ id, data }) => expenseApi.rejectExpense(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['pending-expenses'] }); toastSuccess('Expense rejected'); setRejectModal(null); rReset(); },
    onError: toastError,
  });

  const reimburseMutation = useMutation({
    mutationFn: expenseApi.reimburse,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['pending-expenses'] }); toastSuccess('Marked as reimbursed'); },
    onError: toastError,
  });

  const createCatMutation = useMutation({
    mutationFn: expenseApi.createCategory,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['expense-categories'] }); toastSuccess('Category created'); setCatModal(false); catReset(); },
    onError: toastError,
  });

  const deleteCatMutation = useMutation({
    mutationFn: expenseApi.deleteCategory,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['expense-categories'] }); toastSuccess('Category deleted'); },
    onError: toastError,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm();
  const { register: rReg, handleSubmit: rSubmit, reset: rReset } = useForm();
  const { register: catReg, handleSubmit: catSubmit, reset: catReset } = useForm();

  const categories = catsData?.data?.data || catsData?.data || [];
  const myExpenses = myData?.data?.data?.content || myData?.data?.data || [];
  const pending = pendingData?.data?.data?.content || pendingData?.data?.data || [];
  const totalPending = myExpenses.filter((e) => e.status === 'PENDING').reduce((s, e) => s + e.amount, 0);
  const totalApproved = myExpenses.filter((e) => e.status === 'APPROVED').reduce((s, e) => s + e.amount, 0);

  const ExpenseTable = ({ expenses, showActions, isApproval }) => (
    expenses.length === 0 ? (
      <div className="text-center py-16 text-slate-400">
        <Receipt size={40} className="mx-auto mb-3 opacity-30" />
        <p className="text-sm">No expenses found</p>
      </div>
    ) : (
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 border-b border-slate-200">
            <tr>
              {['Title', 'Category', 'Amount', 'Date', 'Status', ...(showActions ? ['Actions'] : [])].map((h) => (
                <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500 whitespace-nowrap">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {expenses.map((e) => (
              <tr key={e.id} className="border-b border-slate-100 hover:bg-slate-50">
                <td className="px-4 py-3 font-medium text-slate-800">{e.title}</td>
                <td className="px-4 py-3 text-slate-600">{e.categoryName || '—'}</td>
                <td className="px-4 py-3 font-semibold text-slate-800">{e.currency} {e.amount?.toFixed(2)}</td>
                <td className="px-4 py-3 text-slate-600">{e.expenseDate}</td>
                <td className="px-4 py-3">
                  <span className="flex items-center gap-1.5">
                    {STATUS_ICON[e.status]}
                    <Badge label={e.status} color={STATUS_COLOR[e.status] || 'gray'} />
                  </span>
                </td>
                {showActions && (
                  <td className="px-4 py-3">
                    <div className="flex gap-2">
                      {isApproval && e.status === 'PENDING' && (
                        <>
                          <button onClick={() => approveMutation.mutate(e.id)}
                            className="text-xs text-green-600 hover:text-green-800 font-medium">Approve</button>
                          <button onClick={() => setRejectModal(e.id)}
                            className="text-xs text-red-500 hover:text-red-700 font-medium">Reject</button>
                        </>
                      )}
                      {isApproval && e.status === 'APPROVED' && (
                        <button onClick={() => reimburseMutation.mutate(e.id)}
                          className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">Reimburse</button>
                      )}
                    </div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    )
  );

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Expense Management</h2>
          <p className="text-sm text-slate-500">Submit and track expense claims</p>
        </div>
        <div className="flex gap-2">
          <Button variant="secondary" onClick={() => setCatModal(true)}>
            <Settings size={16} /> Categories
          </Button>
          <Button onClick={() => setCreateModal(true)}><Plus size={16} /> Submit Expense</Button>
        </div>
      </div>

      {tab === 'my' && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {[
            { label: 'Total Claims',  value: myExpenses.length,                                          color: 'text-slate-800' },
            { label: 'Pending',       value: `AED ${totalPending.toFixed(0)}`,                           color: 'text-yellow-600' },
            { label: 'Approved',      value: `AED ${totalApproved.toFixed(0)}`,                          color: 'text-green-600' },
            { label: 'Reimbursed',    value: myExpenses.filter((e) => e.status === 'REIMBURSED').length, color: 'text-indigo-600' },
          ].map(({ label, value, color }) => (
            <div key={label} className="bg-white rounded-xl border border-slate-200 p-4 text-center">
              <p className={`text-xl font-bold ${color}`}>{value}</p>
              <p className="text-xs text-slate-500 mt-0.5">{label}</p>
            </div>
          ))}
        </div>
      )}

      <div className="flex border-b border-slate-200">
        {[{ key: 'my', label: 'My Expenses' }, { key: 'approvals', label: 'Pending Approvals' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        {tab === 'my' && (ml ? <div className="flex justify-center py-10"><Spinner /></div> : <ExpenseTable expenses={myExpenses} showActions={false} />)}
        {tab === 'approvals' && (pl ? <div className="flex justify-center py-10"><Spinner /></div> : <ExpenseTable expenses={pending} showActions isApproval />)}
      </div>

      {/* Submit Expense Modal */}
      <Modal open={createModal} onClose={() => { setCreateModal(false); reset(); }} title="Submit Expense" size="md">
        <form onSubmit={handleSubmit((d) => createMutation.mutate({ ...d, employeeId: empId }))} className="space-y-4">
          <Input label="Title" error={errors.title?.message} {...register('title', { required: 'Required' })} />
          <Select label="Category" error={errors.categoryId?.message} {...register('categoryId', { required: 'Required' })}>
            <option value="">Select category...</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </Select>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Amount" type="number" step="0.01" error={errors.amount?.message}
              {...register('amount', { required: 'Required', valueAsNumber: true })} />
            <Select label="Currency" {...register('currency')}>
              <option value="AED">AED</option>
              <option value="USD">USD</option>
              <option value="EUR">EUR</option>
              <option value="INR">INR</option>
            </Select>
          </div>
          <Input label="Expense Date" type="date" error={errors.expenseDate?.message}
            {...register('expenseDate', { required: 'Required' })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...register('description')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setCreateModal(false); reset(); }}>Cancel</Button>
            <Button type="submit">Submit Expense</Button>
          </div>
        </form>
      </Modal>

      {/* Reject Modal */}
      <Modal open={!!rejectModal} onClose={() => { setRejectModal(null); rReset(); }} title="Reject Expense" size="sm">
        <form onSubmit={rSubmit((d) => rejectMutation.mutate({ id: rejectModal, data: d }))} className="space-y-4">
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Rejection Reason</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...rReg('rejectionRemarks', { required: 'Required' })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setRejectModal(null); rReset(); }}>Cancel</Button>
            <Button type="submit">Reject</Button>
          </div>
        </form>
      </Modal>

      {/* Manage Categories Modal */}
      <Modal open={catModal} onClose={() => { setCatModal(false); catReset(); }} title="Expense Categories" size="md">
        <div className="space-y-4">
          <form onSubmit={catSubmit((d) => createCatMutation.mutate(d))} className="flex gap-2">
            <Input placeholder="Category name" {...catReg('name', { required: true })} />
            <Button type="submit">Add</Button>
          </form>
          <div className="divide-y divide-slate-100">
            {categories.length === 0 ? (
              <p className="text-sm text-slate-400 py-4 text-center">No categories yet</p>
            ) : categories.map((c) => (
              <div key={c.id} className="flex items-center justify-between py-2.5">
                <div>
                  <p className="text-sm font-medium text-slate-800">{c.name}</p>
                  {c.maxAmountPerClaim && <p className="text-xs text-slate-400">Max: AED {c.maxAmountPerClaim}</p>}
                </div>
                <button onClick={() => deleteCatMutation.mutate(c.id)}
                  className="text-xs text-red-500 hover:text-red-700 font-medium">Delete</button>
              </div>
            ))}
          </div>
        </div>
      </Modal>
    </div>
  );
}
