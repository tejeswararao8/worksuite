import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { User, CreditCard, Lock, Plus, Pencil } from 'lucide-react';
import { selfServiceApi, authApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

export default function ProfilePage() {
  const qc = useQueryClient();
  const { user } = useAuth();
  const [tab, setTab] = useState('profile');
  const [bankModal, setBankModal] = useState(false);
  const [editBank, setEditBank] = useState(null);

  const { data: profileData, isLoading: pl } = useQuery({
    queryKey: ['my-profile'],
    queryFn: selfServiceApi.getProfile,
  });

  const { data: bankData, isLoading: bl } = useQuery({
    queryKey: ['my-bank'],
    queryFn: selfServiceApi.getBankDetails,
    enabled: tab === 'bank',
  });

  const updateProfileMutation = useMutation({
    mutationFn: selfServiceApi.updateProfile,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-profile'] }); toastSuccess('Profile updated'); },
    onError: toastError,
  });

  const addBankMutation = useMutation({
    mutationFn: selfServiceApi.addBankDetail,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-bank'] }); toastSuccess('Bank detail added'); setBankModal(false); bankReset(); },
    onError: toastError,
  });

  const updateBankMutation = useMutation({
    mutationFn: ({ id, data }) => selfServiceApi.updateBankDetail(id, data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-bank'] }); toastSuccess('Bank detail updated'); setEditBank(null); bankReset(); },
    onError: toastError,
  });

  const changePasswordMutation = useMutation({
    mutationFn: authApi.changePassword,
    onSuccess: () => { toastSuccess('Password changed'); pwReset(); },
    onError: toastError,
  });

  const { register: profReg, handleSubmit: profSubmit } = useForm();
  const { register: bankReg, handleSubmit: bankSubmit, reset: bankReset } = useForm();
  const { register: pwReg, handleSubmit: pwSubmit, reset: pwReset, formState: { errors: pwErr } } = useForm();

  const profile = profileData?.data?.data;
  const banks   = bankData?.data?.data || [];

  const TABS = [
    { key: 'profile', label: 'Personal Info', icon: User },
    { key: 'bank',    label: 'Bank Details',  icon: CreditCard },
    { key: 'security',label: 'Security',      icon: Lock },
  ];

  return (
    <div className="space-y-5">
      <div>
        <h2 className="text-lg font-bold text-slate-800">My Profile</h2>
        <p className="text-sm text-slate-500">Manage your personal information and settings</p>
      </div>

      {/* Profile header */}
      {profile && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 flex items-center gap-5">
          <div className="w-16 h-16 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 text-2xl font-bold shrink-0">
            {profile.firstName?.[0]}{profile.lastName?.[0]}
          </div>
          <div>
            <p className="text-lg font-bold text-slate-800">{profile.firstName} {profile.lastName}</p>
            <p className="text-sm text-slate-500">{profile.email}</p>
            <div className="flex items-center gap-2 mt-1">
              <Badge label={profile.employmentStatus} color="green" />
              <span className="text-xs text-slate-400">{profile.employeeCode}</span>
            </div>
          </div>
        </div>
      )}

      {/* Tabs */}
      <div className="flex border-b border-slate-200">
        {TABS.map(({ key, label, icon: Icon }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`flex items-center gap-2 px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            <Icon size={14} />{label}
          </button>
        ))}
      </div>

      {/* Personal Info Tab */}
      {tab === 'profile' && (
        pl ? <div className="flex justify-center py-10"><Spinner /></div> :
        profile && (
          <div className="bg-white rounded-xl border border-slate-200 p-6">
            <form onSubmit={profSubmit(d => updateProfileMutation.mutate(d))} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <Input label="Mobile" defaultValue={profile.mobile} {...profReg('mobile')} />
                <Input label="Alternate Mobile" defaultValue={profile.alternateMobile} {...profReg('alternateMobile')} />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Select label="Gender" defaultValue={profile.gender} {...profReg('gender')}>
                  <option value="">Select</option>
                  <option value="MALE">Male</option>
                  <option value="FEMALE">Female</option>
                  <option value="OTHER">Other</option>
                </Select>
                <Select label="Marital Status" defaultValue={profile.maritalStatus} {...profReg('maritalStatus')}>
                  <option value="">Select</option>
                  <option value="SINGLE">Single</option>
                  <option value="MARRIED">Married</option>
                  <option value="DIVORCED">Divorced</option>
                  <option value="WIDOWED">Widowed</option>
                </Select>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Input label="Date of Birth" type="date" defaultValue={profile.dateOfBirth} {...profReg('dateOfBirth')} />
                <Input label="Blood Group" defaultValue={profile.bloodGroup} {...profReg('bloodGroup')} />
              </div>
              <Input label="Nationality" defaultValue={profile.nationality} {...profReg('nationality')} />
              <div className="flex flex-col gap-1">
                <label className="text-sm font-medium text-slate-700">Current Address</label>
                <textarea rows={2} defaultValue={profile.currentAddress}
                  className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
                  {...profReg('currentAddress')} />
              </div>
              <div className="flex flex-col gap-1">
                <label className="text-sm font-medium text-slate-700">Permanent Address</label>
                <textarea rows={2} defaultValue={profile.permanentAddress}
                  className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
                  {...profReg('permanentAddress')} />
              </div>
              <div className="flex justify-end">
                <Button type="submit" disabled={updateProfileMutation.isPending}>Save Changes</Button>
              </div>
            </form>
          </div>
        )
      )}

      {/* Bank Details Tab */}
      {tab === 'bank' && (
        <div className="space-y-4">
          <div className="flex justify-end">
            <Button onClick={() => setBankModal(true)}><Plus size={16} /> Add Bank Account</Button>
          </div>
          {bl ? <div className="flex justify-center py-10"><Spinner /></div> :
            banks.length === 0 ? (
              <div className="text-center py-16 text-slate-400">
                <CreditCard size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm">No bank accounts added</p>
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {banks.map(b => (
                  <div key={b.id} className="bg-white rounded-xl border border-slate-200 p-5">
                    <div className="flex items-start justify-between mb-3">
                      <div>
                        <p className="font-semibold text-slate-800">{b.bankName}</p>
                        <p className="text-xs text-slate-500">{b.accountHolderName}</p>
                      </div>
                      <div className="flex items-center gap-2">
                        {b.isPrimary && <Badge label="Primary" color="green" />}
                        <button onClick={() => setEditBank(b)} className="text-slate-400 hover:text-indigo-600">
                          <Pencil size={14} />
                        </button>
                      </div>
                    </div>
                    {[
                      { label: 'Account No', value: `****${b.accountNumber?.slice(-4)}` },
                      { label: 'IBAN', value: b.iban || '—' },
                      { label: 'Currency', value: b.currency },
                    ].map(({ label, value }) => (
                      <div key={label} className="flex justify-between text-sm py-1 border-b border-slate-50">
                        <span className="text-slate-400">{label}</span>
                        <span className="text-slate-700 font-medium">{value}</span>
                      </div>
                    ))}
                  </div>
                ))}
              </div>
            )
          }
        </div>
      )}

      {/* Security Tab */}
      {tab === 'security' && (
        <div className="bg-white rounded-xl border border-slate-200 p-6 max-w-md">
          <h3 className="text-base font-semibold text-slate-800 mb-4">Change Password</h3>
          <form onSubmit={pwSubmit(d => changePasswordMutation.mutate(d))} className="space-y-4">
            <Input label="Current Password" type="password" error={pwErr.currentPassword?.message}
              {...pwReg('currentPassword', { required: 'Required' })} />
            <Input label="New Password" type="password" error={pwErr.newPassword?.message}
              {...pwReg('newPassword', { required: 'Required', minLength: { value: 8, message: 'Min 8 characters' } })} />
            <div className="flex justify-end">
              <Button type="submit" disabled={changePasswordMutation.isPending}>Update Password</Button>
            </div>
          </form>
        </div>
      )}

      {/* Add Bank Modal */}
      <Modal open={bankModal} onClose={() => { setBankModal(false); bankReset(); }} title="Add Bank Account" size="md">
        <form onSubmit={bankSubmit(d => addBankMutation.mutate(d))} className="space-y-4">
          <Input label="Bank Name" {...bankReg('bankName', { required: 'Required' })} />
          <Input label="Account Holder Name" {...bankReg('accountHolderName', { required: 'Required' })} />
          <Input label="Account Number" {...bankReg('accountNumber', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Input label="IBAN" {...bankReg('iban')} />
            <Input label="SWIFT Code" {...bankReg('swiftCode')} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Branch Name" {...bankReg('branchName')} />
            <Select label="Currency" {...bankReg('currency')}>
              <option value="AED">AED</option><option value="USD">USD</option>
              <option value="EUR">EUR</option><option value="GBP">GBP</option>
              <option value="INR">INR</option>
            </Select>
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setBankModal(false); bankReset(); }}>Cancel</Button>
            <Button type="submit" disabled={addBankMutation.isPending}>Add</Button>
          </div>
        </form>
      </Modal>

      {/* Edit Bank Modal */}
      <Modal open={!!editBank} onClose={() => { setEditBank(null); bankReset(); }} title="Edit Bank Account" size="md">
        {editBank && (
          <form onSubmit={bankSubmit(d => updateBankMutation.mutate({ id: editBank.id, data: d }))} className="space-y-4">
            <Input label="Bank Name" defaultValue={editBank.bankName} {...bankReg('bankName')} />
            <Input label="Account Holder Name" defaultValue={editBank.accountHolderName} {...bankReg('accountHolderName')} />
            <Input label="IBAN" defaultValue={editBank.iban} {...bankReg('iban')} />
            <div className="grid grid-cols-2 gap-4">
              <Input label="SWIFT Code" defaultValue={editBank.swiftCode} {...bankReg('swiftCode')} />
              <Select label="Currency" defaultValue={editBank.currency} {...bankReg('currency')}>
                <option value="AED">AED</option><option value="USD">USD</option>
                <option value="EUR">EUR</option><option value="GBP">GBP</option>
                <option value="INR">INR</option>
              </Select>
            </div>
            <div className="flex justify-end gap-3 pt-2">
              <Button type="button" variant="secondary" onClick={() => { setEditBank(null); bankReset(); }}>Cancel</Button>
              <Button type="submit" disabled={updateBankMutation.isPending}>Update</Button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
