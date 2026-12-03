import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Monitor, Plus, Search, UserPlus, RotateCcw, Wrench, CheckCircle,
  Trash2, Clock, AlertTriangle, ChevronRight, X
} from 'lucide-react';
import toast from 'react-hot-toast';
import { assetApi, employeeApi } from '../../api/services';

// ── constants ────────────────────────────────────────────────────────────────
const STATUS_TABS = ['ALL', 'AVAILABLE', 'ASSIGNED', 'IN_REPAIR', 'RETIRED'];

const STATUS_STYLE = {
  AVAILABLE: 'bg-green-100 text-green-700',
  ASSIGNED:  'bg-blue-100 text-blue-700',
  IN_REPAIR: 'bg-yellow-100 text-yellow-700',
  RETIRED:   'bg-gray-100 text-gray-500',
};

const TYPE_ICON = { LAPTOP: '💻', DESKTOP: '🖥️', MOBILE: '📱', MONITOR: '🖥️', SIM: '📶', ACCESS_CARD: '🪪', OTHER: '📦' };

const ASSET_TYPES = ['LAPTOP', 'DESKTOP', 'MOBILE', 'MONITOR', 'SIM', 'ACCESS_CARD', 'OTHER'];

const EVENT_STYLE = {
  CREATED:       'bg-gray-100 text-gray-600',
  ASSIGNED:      'bg-blue-100 text-blue-700',
  RETURNED:      'bg-green-100 text-green-700',
  SENT_TO_REPAIR:'bg-yellow-100 text-yellow-700',
  REPAIRED:      'bg-emerald-100 text-emerald-700',
  RETIRED:       'bg-red-100 text-red-600',
  UPDATED:       'bg-purple-100 text-purple-700',
};

// ── small helpers ─────────────────────────────────────────────────────────────
function Badge({ label, className }) {
  return <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${className}`}>{label}</span>;
}

function Field({ label, children }) {
  return (
    <div>
      <label className="block text-xs font-medium text-gray-500 mb-1">{label}</label>
      {children}
    </div>
  );
}

function Input({ label, ...props }) {
  return (
    <Field label={label}>
      <input className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" {...props} />
    </Field>
  );
}

function Select({ label, children, ...props }) {
  return (
    <Field label={label}>
      <select className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" {...props}>
        {children}
      </select>
    </Field>
  );
}

function Textarea({ label, ...props }) {
  return (
    <Field label={label}>
      <textarea rows={2} className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none" {...props} />
    </Field>
  );
}

function Modal({ open, onClose, title, children }) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6 space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-bold text-gray-900">{title}</h2>
          <button onClick={onClose} className="p-1 rounded hover:bg-gray-100"><X size={18} /></button>
        </div>
        {children}
      </div>
    </div>
  );
}

function ModalActions({ onClose, loading, submitLabel }) {
  return (
    <div className="flex gap-3 pt-2">
      <button type="button" onClick={onClose} className="flex-1 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:bg-gray-50">Cancel</button>
      <button type="submit" disabled={loading} className="flex-1 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700 disabled:opacity-50">
        {loading ? 'Saving…' : submitLabel}
      </button>
    </div>
  );
}

// ── main page ─────────────────────────────────────────────────────────────────
export default function AssetsPage() {
  const qc = useQueryClient();

  const [tab, setTab]         = useState('ALL');
  const [search, setSearch]   = useState('');
  const [modal, setModal]     = useState(null); // 'add' | 'assign' | 'return' | 'repair' | 'repaired'
  const [selected, setSelected] = useState(null);
  const [historyAsset, setHistoryAsset] = useState(null);
  const [form, setForm]       = useState({});

  const close = () => { setModal(null); setSelected(null); setForm({}); };
  const open  = (m, asset = null) => { setModal(m); setSelected(asset); setForm({}); };

  // ── queries ────────────────────────────────────────────────────────────────
  const { data, isLoading } = useQuery({
    queryKey: ['assets', tab],
    queryFn: () => assetApi.getAll(tab !== 'ALL' ? { status: tab } : {}),
  });

  const { data: historyData, isLoading: historyLoading } = useQuery({
    queryKey: ['asset-history', historyAsset?.id],
    queryFn: () => assetApi.getHistory(historyAsset.id),
    enabled: !!historyAsset,
  });

  const { data: empData } = useQuery({
    queryKey: ['employees-list'],
    queryFn: () => employeeApi.search({ size: 200 }),
  });

  // ── mutations ──────────────────────────────────────────────────────────────
  const useAssetMutation = (fn, msg) => useMutation({
    mutationFn: fn,
    onSuccess: () => { toast.success(msg); qc.invalidateQueries(['assets']); close(); },
    onError: (e) => toast.error(e?.response?.data?.message || 'Action failed'),
  });

  const createMut    = useAssetMutation((d) => assetApi.create(d),                          'Asset added');
  const assignMut    = useAssetMutation((d) => assetApi.assign(selected?.id, d),            'Asset assigned');
  const returnMut    = useAssetMutation((d) => assetApi.returnAsset(selected?.id, d),       'Asset returned');
  const repairMut    = useAssetMutation((d) => assetApi.sendToRepair(selected?.id, d),      'Sent to repair');
  const repairedMut  = useAssetMutation((d) => assetApi.markRepaired(selected?.id, d.notes),'Marked as repaired');
  const retireMut    = useMutation({
    mutationFn: (id) => assetApi.retire(id),
    onSuccess: () => { toast.success('Asset retired'); qc.invalidateQueries(['assets']); },
    onError: () => toast.error('Retire failed'),
  });

  // ── data ───────────────────────────────────────────────────────────────────
  const assets = (data?.data?.data?.content || data?.data?.content || [])
    .filter(a => !search ||
      a.name?.toLowerCase().includes(search.toLowerCase()) ||
      a.assetCode?.toLowerCase().includes(search.toLowerCase()) ||
      a.serialNumber?.toLowerCase().includes(search.toLowerCase()));

  const employees = empData?.data?.data?.content || empData?.data?.content || [];
  const history   = historyData?.data?.data || historyData?.data || [];

  const counts = STATUS_TABS.reduce((acc, s) => {
    acc[s] = s === 'ALL' ? (data?.data?.data?.totalElements || assets.length) :
      assets.filter(a => a.status === s).length;
    return acc;
  }, {});

  // ── render ─────────────────────────────────────────────────────────────────
  return (
    <div className="p-6 space-y-5">

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Asset Management</h1>
          <p className="text-sm text-gray-500 mt-1">Track, assign and manage company assets</p>
        </div>
        <button onClick={() => open('add')}
          className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 text-sm font-medium">
          <Plus size={16} /> Add Asset
        </button>
      </div>

      {/* Status tabs */}
      <div className="flex gap-2 flex-wrap">
        {STATUS_TABS.map(s => (
          <button key={s} onClick={() => setTab(s)}
            className={`px-4 py-1.5 rounded-full text-sm font-medium border transition-colors ${
              tab === s ? 'bg-blue-600 text-white border-blue-600' : 'bg-white text-gray-600 border-gray-200 hover:border-blue-400'
            }`}>
            {s} {counts[s] > 0 && <span className="ml-1 opacity-70">({counts[s]})</span>}
          </button>
        ))}
      </div>

      {/* Search */}
      <div className="relative max-w-sm">
        <Search size={15} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
        <input value={search} onChange={e => setSearch(e.target.value)}
          placeholder="Search by name, code, serial…"
          className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" />
      </div>

      {/* Table */}
      {isLoading ? (
        <div className="flex justify-center py-16"><div className="w-8 h-8 border-4 border-blue-500 border-t-transparent rounded-full animate-spin" /></div>
      ) : assets.length === 0 ? (
        <div className="text-center py-16 text-gray-400">
          <Monitor size={48} className="mx-auto mb-3 opacity-30" />
          <p>No assets found</p>
        </div>
      ) : (
        <div className="bg-white border border-gray-200 rounded-xl overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 border-b border-gray-200">
              <tr>
                {['Asset', 'Type', 'Serial No.', 'Assigned To', 'Warranty', 'Status', 'Actions'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wide">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {assets.map(a => (
                <tr key={a.id} className="hover:bg-gray-50 transition-colors">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      <span className="text-lg">{TYPE_ICON[a.assetType] || '📦'}</span>
                      <div>
                        <p className="font-medium text-gray-800">{a.name}</p>
                        <p className="text-xs text-gray-400">{a.assetCode}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-gray-600">{a.assetType}</td>
                  <td className="px-4 py-3 text-gray-500 font-mono text-xs">{a.serialNumber || '—'}</td>
                  <td className="px-4 py-3">
                    {a.assignedToEmployeeName
                      ? <span className="text-gray-700">{a.assignedToEmployeeName}</span>
                      : <span className="text-gray-300">—</span>}
                  </td>
                  <td className="px-4 py-3">
                    {a.warrantyExpiry ? (
                      <div className="flex items-center gap-1">
                        {a.warrantyExpiringSoon && <AlertTriangle size={13} className="text-amber-500" />}
                        <span className={a.warrantyExpiringSoon ? 'text-amber-600 font-medium' : 'text-gray-500'}>
                          {new Date(a.warrantyExpiry).toLocaleDateString()}
                        </span>
                      </div>
                    ) : <span className="text-gray-300">—</span>}
                  </td>
                  <td className="px-4 py-3">
                    <Badge label={a.status} className={STATUS_STYLE[a.status] || 'bg-gray-100 text-gray-500'} />
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-1">
                      {a.status === 'AVAILABLE' && (
                        <button onClick={() => open('assign', a)} title="Assign"
                          className="p-1.5 rounded hover:bg-blue-50 text-blue-500"><UserPlus size={14} /></button>
                      )}
                      {a.status === 'ASSIGNED' && (
                        <button onClick={() => open('return', a)} title="Return"
                          className="p-1.5 rounded hover:bg-green-50 text-green-600"><RotateCcw size={14} /></button>
                      )}
                      {(a.status === 'AVAILABLE' || a.status === 'RETURNED') && (
                        <button onClick={() => open('repair', a)} title="Send to Repair"
                          className="p-1.5 rounded hover:bg-yellow-50 text-yellow-600"><Wrench size={14} /></button>
                      )}
                      {a.status === 'IN_REPAIR' && (
                        <button onClick={() => open('repaired', a)} title="Mark Repaired"
                          className="p-1.5 rounded hover:bg-emerald-50 text-emerald-600"><CheckCircle size={14} /></button>
                      )}
                      <button onClick={() => setHistoryAsset(a)} title="History"
                        className="p-1.5 rounded hover:bg-purple-50 text-purple-500"><Clock size={14} /></button>
                      {a.status !== 'ASSIGNED' && a.status !== 'RETIRED' && (
                        <button onClick={() => { if (window.confirm('Retire this asset?')) retireMut.mutate(a.id); }}
                          title="Retire" className="p-1.5 rounded hover:bg-red-50 text-red-400"><Trash2 size={14} /></button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* ── Add Asset Modal ── */}
      <Modal open={modal === 'add'} onClose={close} title="Add New Asset">
        <form onSubmit={e => { e.preventDefault(); createMut.mutate(form); }} className="space-y-3">
          <Input label="Asset Name *" value={form.name || ''} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} required />
          <Select label="Type *" value={form.assetType || ''} onChange={e => setForm(f => ({ ...f, assetType: e.target.value }))} required>
            <option value="">Select type</option>
            {ASSET_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
          </Select>
          <Input label="Serial Number" value={form.serialNumber || ''} onChange={e => setForm(f => ({ ...f, serialNumber: e.target.value }))} />
          <div className="grid grid-cols-2 gap-3">
            <Input label="Brand" value={form.brand || ''} onChange={e => setForm(f => ({ ...f, brand: e.target.value }))} />
            <Input label="Model" value={form.model || ''} onChange={e => setForm(f => ({ ...f, model: e.target.value }))} />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <Input label="Purchase Date" type="date" value={form.purchaseDate || ''} onChange={e => setForm(f => ({ ...f, purchaseDate: e.target.value }))} />
            <Input label="Warranty Expiry" type="date" value={form.warrantyExpiry || ''} onChange={e => setForm(f => ({ ...f, warrantyExpiry: e.target.value }))} />
          </div>
          <Textarea label="Notes" value={form.notes || ''} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
          <ModalActions onClose={close} loading={createMut.isPending} submitLabel="Add Asset" />
        </form>
      </Modal>

      {/* ── Assign Modal ── */}
      <Modal open={modal === 'assign'} onClose={close} title={`Assign — ${selected?.name}`}>
        <form onSubmit={e => { e.preventDefault(); assignMut.mutate(form); }} className="space-y-3">
          <Select label="Employee *" value={form.employeeId || ''} onChange={e => setForm(f => ({ ...f, employeeId: e.target.value }))} required>
            <option value="">Select employee</option>
            {employees.map(e => <option key={e.id} value={e.id}>{e.firstName} {e.lastName} — {e.employeeCode}</option>)}
          </Select>
          <Textarea label="Notes" value={form.notes || ''} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
          <ModalActions onClose={close} loading={assignMut.isPending} submitLabel="Assign" />
        </form>
      </Modal>

      {/* ── Return Modal ── */}
      <Modal open={modal === 'return'} onClose={close} title={`Return — ${selected?.name}`}>
        <form onSubmit={e => { e.preventDefault(); returnMut.mutate(form); }} className="space-y-3">
          <Select label="Condition after return" value={form.newStatus || 'AVAILABLE'} onChange={e => setForm(f => ({ ...f, newStatus: e.target.value }))}>
            <option value="AVAILABLE">Available (Good condition)</option>
            <option value="IN_REPAIR">Send to Repair</option>
          </Select>
          <Textarea label="Notes" value={form.notes || ''} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
          <ModalActions onClose={close} loading={returnMut.isPending} submitLabel="Confirm Return" />
        </form>
      </Modal>

      {/* ── Repair Modal ── */}
      <Modal open={modal === 'repair'} onClose={close} title={`Send to Repair — ${selected?.name}`}>
        <form onSubmit={e => { e.preventDefault(); repairMut.mutate(form); }} className="space-y-3">
          <Input label="Vendor / Service Center *" value={form.vendor || ''} onChange={e => setForm(f => ({ ...f, vendor: e.target.value }))} required />
          <Input label="Estimated Cost" type="number" value={form.repairCost || ''} onChange={e => setForm(f => ({ ...f, repairCost: e.target.value }))} />
          <Textarea label="Issue / Notes" value={form.notes || ''} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
          <ModalActions onClose={close} loading={repairMut.isPending} submitLabel="Send to Repair" />
        </form>
      </Modal>

      {/* ── Mark Repaired Modal ── */}
      <Modal open={modal === 'repaired'} onClose={close} title={`Mark Repaired — ${selected?.name}`}>
        <form onSubmit={e => { e.preventDefault(); repairedMut.mutate(form); }} className="space-y-3">
          <Textarea label="Repair notes" value={form.notes || ''} onChange={e => setForm(f => ({ ...f, notes: e.target.value }))} />
          <ModalActions onClose={close} loading={repairedMut.isPending} submitLabel="Mark as Repaired" />
        </form>
      </Modal>

      {/* ── History Drawer ── */}
      {historyAsset && (
        <div className="fixed inset-0 bg-black/30 z-50 flex justify-end" onClick={() => setHistoryAsset(null)}>
          <div className="bg-white w-full max-w-sm h-full shadow-2xl flex flex-col" onClick={e => e.stopPropagation()}>
            <div className="flex items-center justify-between px-5 py-4 border-b border-gray-200">
              <div>
                <p className="font-bold text-gray-900">{historyAsset.name}</p>
                <p className="text-xs text-gray-400">{historyAsset.assetCode} · History</p>
              </div>
              <button onClick={() => setHistoryAsset(null)} className="p-1 rounded hover:bg-gray-100"><X size={18} /></button>
            </div>
            <div className="flex-1 overflow-y-auto p-5 space-y-3">
              {historyLoading ? (
                <div className="flex justify-center py-8"><div className="w-6 h-6 border-4 border-blue-500 border-t-transparent rounded-full animate-spin" /></div>
              ) : history.length === 0 ? (
                <p className="text-center text-gray-400 py-8">No history yet</p>
              ) : history.map(h => (
                <div key={h.id} className="flex gap-3">
                  <div className="flex flex-col items-center">
                    <div className={`w-2 h-2 rounded-full mt-1.5 ${EVENT_STYLE[h.eventType]?.includes('blue') ? 'bg-blue-500' : EVENT_STYLE[h.eventType]?.includes('green') ? 'bg-green-500' : EVENT_STYLE[h.eventType]?.includes('yellow') ? 'bg-yellow-500' : EVENT_STYLE[h.eventType]?.includes('red') ? 'bg-red-500' : 'bg-gray-400'}`} />
                    <div className="w-px flex-1 bg-gray-200 mt-1" />
                  </div>
                  <div className="pb-4 flex-1">
                    <div className="flex items-center gap-2 flex-wrap">
                      <Badge label={h.eventType?.replace(/_/g, ' ')} className={EVENT_STYLE[h.eventType] || 'bg-gray-100 text-gray-600'} />
                      <span className="text-xs text-gray-400">{h.eventAt ? new Date(h.eventAt).toLocaleString() : ''}</span>
                    </div>
                    {h.employeeName && <p className="text-sm text-gray-700 mt-1">👤 {h.employeeName}</p>}
                    {h.vendor && <p className="text-sm text-gray-600 mt-0.5">🔧 {h.vendor}{h.repairCost ? ` · AED ${h.repairCost}` : ''}</p>}
                    {h.notes && <p className="text-xs text-gray-500 mt-0.5">{h.notes}</p>}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
