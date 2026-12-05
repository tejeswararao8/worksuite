import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { CreditCard, Pencil, Plus, ShieldCheck, Trash2 } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { selfServiceApi } from '../../../api/services';
import { errorInfo } from '../../../utils/apiError';
import { toastError, toastSuccess } from '../../../utils/errorHandler';
import ConfirmModal from '../ConfirmModal';
import { SelectField, TextField, WsButton } from '../FormFields';
import StatusPill from '../StatusPill';
import WorkspaceCard from '../WorkspaceCard';
import WorkspaceEmptyState from '../WorkspaceEmptyState';
import WorkspaceError from '../WorkspaceError';
import WorkspaceLoading from '../WorkspaceLoading';
import WorkspaceModal from '../WorkspaceModal';
import { InfoItem } from './InfoGrid';

const CURRENCIES = ['AED', 'USD', 'EUR', 'GBP', 'INR'];
// The backend always returns account number and IBAN masked (e.g. "*********8901").
// Render the mask with spaced bullets; the full values never reach the browser.
const pretty = (masked) => (masked ? String(masked).replace(/\*+/, (m) => '\u2022'.repeat(Math.min(m.length, 8)) + ' ') : '');

function BankCard({ bank, onEdit, onDelete }) {
  const { t } = useTranslation();
  return (
    <article className="rounded-2xl border border-line bg-white p-5 shadow-card transition-shadow hover:shadow-card-hover">
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 items-center gap-3">
          <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-indigo-50 text-indigo-600" aria-hidden="true"><CreditCard size={18} /></span>
          <div className="min-w-0">
            <h3 className="truncate text-sm font-semibold text-ink">{bank.bankName}</h3>
            <p className="truncate text-xs text-slate-500">{bank.accountHolderName}</p>
          </div>
        </div>
        <div className="flex shrink-0 items-center gap-1">
          {bank.isPrimary && <StatusPill tone="success">{t('workspace.profile.bank.primary')}</StatusPill>}
          <button type="button" onClick={() => onEdit(bank)} aria-label={t('workspace.profile.bank.editAccount', { bank: bank.bankName })}
            className="grid h-8 w-8 place-items-center rounded-lg text-slate-500 outline-none hover:bg-slate-100 focus-visible:ring-2 focus-visible:ring-brand-primary"><Pencil size={15} aria-hidden="true" /></button>
          <button type="button" onClick={() => onDelete(bank)} aria-label={t('workspace.profile.bank.deleteAccount', { bank: bank.bankName })}
            className="grid h-8 w-8 place-items-center rounded-lg text-slate-500 outline-none hover:bg-rose-50 hover:text-rose-600 focus-visible:ring-2 focus-visible:ring-brand-primary"><Trash2 size={15} aria-hidden="true" /></button>
        </div>
      </div>
      <dl className="mt-5 grid grid-cols-2 gap-x-6 gap-y-4">
        <div className="col-span-2">
          <dt className="text-xs font-medium text-slate-500">{t('workspace.profile.bank.accountNumber')}</dt>
          <dd className="mt-1 font-mono text-sm text-ink" data-testid="bank-account-masked">{pretty(bank.accountNumber)}</dd>
        </div>
        <InfoItem label={t('workspace.profile.bank.iban')} mono>{pretty(bank.iban)}</InfoItem>
        <InfoItem label={t('workspace.profile.bank.swift')} mono>{bank.swiftCode}</InfoItem>
        <InfoItem label={t('workspace.profile.bank.branch')}>{bank.branchName}</InfoItem>
        <InfoItem label={t('workspace.profile.bank.currency')}>{bank.currency}</InfoItem>
      </dl>
    </article>
  );
}

function BankForm({ bank, onClose }) {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const editing = !!bank;
  // Account number and IBAN are never pre-filled: the server only sends masked values.
  const { register, handleSubmit, formState: { errors, isDirty } } = useForm({
    defaultValues: {
      bankName: bank?.bankName ?? '', accountHolderName: bank?.accountHolderName ?? '', accountNumber: '',
      iban: '', swiftCode: bank?.swiftCode ?? '', branchName: bank?.branchName ?? '', currency: bank?.currency ?? 'AED',
    },
  });
  const save = useMutation({
    mutationFn: (data) => (editing ? selfServiceApi.updateBankDetail(bank.id, data) : selfServiceApi.addBankDetail(data)),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-bank'] }); toastSuccess(t(editing ? 'workspace.profile.bank.updated' : 'workspace.profile.bank.added')); onClose(); },
    onError: toastError,
  });
  const onSubmit = (v) => {
    const clean = (s) => String(s || '').replace(/\s+/g, '');
    const data = { bankName: v.bankName.trim(), accountHolderName: v.accountHolderName.trim(), swiftCode: clean(v.swiftCode).toUpperCase(), branchName: v.branchName.trim(), currency: v.currency };
    if (!editing || clean(v.accountNumber)) data.accountNumber = clean(v.accountNumber);
    if (clean(v.iban)) data.iban = clean(v.iban).toUpperCase(); // empty = keep the stored IBAN
    save.mutate(data);
  };
  const req = (m) => ({ required: m });
  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4" autoComplete="off">
      <div className="grid gap-4 sm:grid-cols-2">
        <TextField id="bk-bank" required label={t('workspace.profile.bank.bankName')} error={errors.bankName?.message} {...register('bankName', { ...req(t('workspace.form.required')), maxLength: { value: 100, message: t('workspace.form.maxLength', { n: 100 }) } })} />
        <TextField id="bk-holder" required label={t('workspace.profile.bank.holder')} error={errors.accountHolderName?.message} {...register('accountHolderName', { ...req(t('workspace.form.required')), maxLength: { value: 100, message: t('workspace.form.maxLength', { n: 100 }) } })} />
      </div>
      <TextField
        id="bk-acct" required={!editing} label={t('workspace.profile.bank.accountNumber')} inputMode="text" autoComplete="off"
        hint={editing ? t('workspace.profile.bank.keepAccount') : undefined} error={errors.accountNumber?.message}
        {...register('accountNumber', { required: editing ? false : t('workspace.form.required'), validate: (v) => !v || /^[A-Za-z0-9-]{4,34}$/.test(v.replace(/\s+/g, '')) || t('workspace.profile.errors.account') })}
      />
      <div className="grid gap-4 sm:grid-cols-2">
        <TextField id="bk-iban" label={t('workspace.profile.bank.iban')} hint={editing ? t('workspace.profile.bank.keepIban') : undefined} error={errors.iban?.message} {...register('iban', { validate: (v) => !v || /^[A-Za-z]{2}[0-9]{2}[0-9A-Za-z]{10,30}$/.test(v.replace(/\s+/g, '')) || t('workspace.profile.errors.iban') })} />
        <TextField id="bk-swift" label={t('workspace.profile.bank.swift')} error={errors.swiftCode?.message} {...register('swiftCode', { validate: (v) => !v || /^[A-Za-z0-9]{8}([A-Za-z0-9]{3})?$/.test(v.replace(/\s+/g, '')) || t('workspace.profile.errors.swift') })} />
        <TextField id="bk-branch" label={t('workspace.profile.bank.branch')} {...register('branchName', { maxLength: { value: 100, message: t('workspace.form.maxLength', { n: 100 }) } })} />
        <SelectField id="bk-cur" label={t('workspace.profile.bank.currency')} {...register('currency')}>
          {CURRENCIES.map((c) => <option key={c} value={c}>{c}</option>)}
        </SelectField>
      </div>
      <div className="flex justify-end gap-2 border-t border-line pt-4">
        <WsButton variant="secondary" onClick={onClose}>{t('workspace.common.cancel')}</WsButton>
        <WsButton type="submit" disabled={save.isPending || (editing && !isDirty)}>{save.isPending ? t('workspace.common.saving') : t('workspace.common.save')}</WsButton>
      </div>
    </form>
  );
}

export default function BankSection() {
  const { t } = useTranslation();
  const qc = useQueryClient();
  const [modal, setModal] = useState(null); // null | 'add' | bank
  const [toDelete, setToDelete] = useState(null);
  const q = useQuery({ queryKey: ['my-bank'], queryFn: selfServiceApi.getBankDetails, select: (r) => r?.data?.data || [], retry: false });
  const remove = useMutation({
    mutationFn: (id) => selfServiceApi.deleteBankDetail(id),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['my-bank'] }); toastSuccess(t('workspace.profile.bank.deleted')); setToDelete(null); },
    onError: toastError,
  });

  return (
    <WorkspaceCard
      title={t('workspace.profile.bank.title')} subtitle={t('workspace.profile.bank.desc')} bodyClassName="p-5 sm:p-6"
      action={!q.isLoading && !q.isError && <WsButton size="sm" onClick={() => setModal('add')}><Plus size={14} aria-hidden="true" />{t('workspace.profile.bank.add')}</WsButton>}
    >
      {q.isLoading ? <WorkspaceLoading variant="card" rows={2} label={t('workspace.common.loading')} />
        : q.isError ? <WorkspaceError title={t('workspace.profile.bank.loadError')} description={errorInfo(q.error).message} onRetry={q.refetch} retryLabel={t('workspace.common.retry')} compact />
          : q.data.length === 0 ? (
            <WorkspaceEmptyState icon={CreditCard} title={t('workspace.profile.bank.emptyTitle')} description={t('workspace.profile.bank.emptyDesc')}
              action={<WsButton onClick={() => setModal('add')}><Plus size={14} aria-hidden="true" />{t('workspace.profile.bank.add')}</WsButton>} />
          ) : (
            <div className="grid gap-4 lg:grid-cols-2">{q.data.map((b) => <BankCard key={b.id} bank={b} onEdit={setModal} onDelete={setToDelete} />)}</div>
          )}
      <p className="mt-5 flex items-start gap-2 rounded-xl bg-slate-50 p-3 text-xs text-slate-500">
        <ShieldCheck size={14} className="mt-0.5 shrink-0 text-slate-400" aria-hidden="true" />{t('workspace.profile.bank.privacy')}
      </p>
      <WorkspaceModal
        open={!!modal} onClose={() => setModal(null)} closeLabel={t('workspace.common.close')}
        title={modal && modal !== 'add' ? t('workspace.profile.bank.editTitle') : t('workspace.profile.bank.addTitle')}
      >
        {modal && <BankForm key={modal === 'add' ? 'add' : modal.id} bank={modal === 'add' ? null : modal} onClose={() => setModal(null)} />}
      </WorkspaceModal>
      <ConfirmModal
        open={!!toDelete} tone="danger" busy={remove.isPending}
        title={t('workspace.profile.bank.deleteTitle')}
        message={toDelete ? t('workspace.profile.bank.deleteMessage', { bank: toDelete.bankName, last4: String(toDelete.accountNumber || '').slice(-4) }) : ''}
        confirmLabel={t('workspace.profile.bank.deleteConfirm')} cancelLabel={t('workspace.common.cancel')}
        onConfirm={() => remove.mutate(toDelete.id)} onCancel={() => !remove.isPending && setToDelete(null)}
      />
    </WorkspaceCard>
  );
}