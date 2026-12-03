import { useState, useRef } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { FileText, Upload, Download, Trash2, Search, Filter } from 'lucide-react';
import toast from 'react-hot-toast';
import { orgDocumentApi } from '../../api/services';
import { useAuth } from '../../context/AuthContext';

const CATEGORIES = ['ALL', 'POLICY', 'HANDBOOK', 'SOP', 'CIRCULAR', 'TEMPLATE', 'OTHER'];

const CATEGORY_COLORS = {
  POLICY:   'bg-blue-100 text-blue-700',
  HANDBOOK: 'bg-purple-100 text-purple-700',
  SOP:      'bg-green-100 text-green-700',
  CIRCULAR: 'bg-yellow-100 text-yellow-700',
  TEMPLATE: 'bg-pink-100 text-pink-700',
  OTHER:    'bg-gray-100 text-gray-600',
};

function formatBytes(bytes) {
  if (!bytes) return '—';
  if (bytes < 1024) return bytes + ' B';
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
}

export default function DocumentsPage() {
  const { user } = useAuth();
  const isAdmin = user?.roles?.some(r => ['HR_ADMIN', 'DOCUMENT_WRITE'].includes(r));

  const qc = useQueryClient();
  const fileRef = useRef();

  const [activeCategory, setActiveCategory] = useState('ALL');
  const [search, setSearch] = useState('');
  const [showUpload, setShowUpload] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', category: 'POLICY' });
  const [selectedFile, setSelectedFile] = useState(null);

  const { data, isLoading } = useQuery({
    queryKey: ['org-documents', activeCategory],
    queryFn: () => orgDocumentApi.list(activeCategory !== 'ALL' ? { category: activeCategory } : {}),
  });

  const uploadMutation = useMutation({
    mutationFn: () => {
      const fd = new FormData();
      fd.append('title', form.title);
      fd.append('category', form.category);
      if (form.description) fd.append('description', form.description);
      fd.append('file', selectedFile);
      return orgDocumentApi.upload(fd);
    },
    onSuccess: () => {
      toast.success('Document uploaded');
      qc.invalidateQueries(['org-documents']);
      setShowUpload(false);
      setForm({ title: '', description: '', category: 'POLICY' });
      setSelectedFile(null);
    },
    onError: () => toast.error('Upload failed'),
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => orgDocumentApi.delete(id),
    onSuccess: () => { toast.success('Document deleted'); qc.invalidateQueries(['org-documents']); },
    onError: () => toast.error('Delete failed'),
  });

  const handleView = async (doc) => {
    try {
      const res = await orgDocumentApi.viewUrl(doc.id);
      window.open(res.data?.data || res.data, '_blank');
    } catch {
      toast.error('Could not open document');
    }
  };

  const docs = (data?.data?.data?.content || data?.data?.content || [])
    .filter(d => !search || d.title.toLowerCase().includes(search.toLowerCase()));

  return (
    <div className="p-6 space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Organization Documents</h1>
          <p className="text-sm text-gray-500 mt-1">Company policies, handbooks, SOPs and circulars</p>
        </div>
        {isAdmin && (
          <button
            onClick={() => setShowUpload(true)}
            className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 text-sm font-medium"
          >
            <Upload size={16} /> Upload Document
          </button>
        )}
      </div>

      {/* Filters */}
      <div className="flex flex-wrap items-center gap-3">
        <div className="relative flex-1 min-w-[200px] max-w-xs">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
          <input
            value={search}
            onChange={e => setSearch(e.target.value)}
            placeholder="Search documents..."
            className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>
        <div className="flex items-center gap-2 flex-wrap">
          <Filter size={14} className="text-gray-400" />
          {CATEGORIES.map(cat => (
            <button
              key={cat}
              onClick={() => setActiveCategory(cat)}
              className={`px-3 py-1 rounded-full text-xs font-medium border transition-colors ${
                activeCategory === cat
                  ? 'bg-blue-600 text-white border-blue-600'
                  : 'bg-white text-gray-600 border-gray-200 hover:border-blue-400'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Document Grid */}
      {isLoading ? (
        <div className="flex justify-center py-16"><div className="w-8 h-8 border-4 border-blue-500 border-t-transparent rounded-full animate-spin" /></div>
      ) : docs.length === 0 ? (
        <div className="text-center py-16 text-gray-400">
          <FileText size={48} className="mx-auto mb-3 opacity-30" />
          <p>No documents found</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {docs.map(doc => (
            <div key={doc.id} className="bg-white border border-gray-200 rounded-xl p-4 hover:shadow-md transition-shadow flex flex-col gap-3">
              <div className="flex items-start justify-between gap-2">
                <div className="p-2 bg-blue-50 rounded-lg">
                  <FileText size={20} className="text-blue-600" />
                </div>
                <span className={`text-xs font-medium px-2 py-0.5 rounded-full ${CATEGORY_COLORS[doc.category] || CATEGORY_COLORS.OTHER}`}>
                  {doc.category}
                </span>
              </div>

              <div className="flex-1">
                <p className="font-semibold text-gray-800 text-sm leading-tight">{doc.title}</p>
                {doc.description && (
                  <p className="text-xs text-gray-500 mt-1 line-clamp-2">{doc.description}</p>
                )}
              </div>

              <div className="text-xs text-gray-400 space-y-0.5">
                <p>{doc.fileName}</p>
                <p>{formatBytes(doc.fileSize)} · {doc.publishedAt ? new Date(doc.publishedAt).toLocaleDateString() : '—'}</p>
              </div>

              <div className="flex items-center gap-2 pt-1 border-t border-gray-100">
                <button
                  onClick={() => handleView(doc)}
                  className="flex-1 flex items-center justify-center gap-1.5 py-1.5 text-xs font-medium text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                >
                  <Download size={13} /> View / Download
                </button>
                {isAdmin && (
                  <button
                    onClick={() => { if (window.confirm('Delete this document?')) deleteMutation.mutate(doc.id); }}
                    className="p-1.5 text-red-400 hover:bg-red-50 rounded-lg transition-colors"
                  >
                    <Trash2 size={14} />
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Upload Modal */}
      {showUpload && (
        <div className="fixed inset-0 bg-black/40 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6 space-y-4">
            <h2 className="text-lg font-bold text-gray-900">Upload Document</h2>

            <div className="space-y-3">
              <div>
                <label className="block text-xs font-medium text-gray-600 mb-1">Title *</label>
                <input
                  value={form.title}
                  onChange={e => setForm(f => ({ ...f, title: e.target.value }))}
                  className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="e.g. Leave Policy 2025"
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 mb-1">Category *</label>
                <select
                  value={form.category}
                  onChange={e => setForm(f => ({ ...f, category: e.target.value }))}
                  className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  {CATEGORIES.filter(c => c !== 'ALL').map(c => (
                    <option key={c} value={c}>{c}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 mb-1">Description</label>
                <textarea
                  value={form.description}
                  onChange={e => setForm(f => ({ ...f, description: e.target.value }))}
                  rows={2}
                  className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none"
                  placeholder="Optional description..."
                />
              </div>

              <div>
                <label className="block text-xs font-medium text-gray-600 mb-1">File *</label>
                <div
                  onClick={() => fileRef.current?.click()}
                  className="border-2 border-dashed border-gray-200 rounded-lg p-4 text-center cursor-pointer hover:border-blue-400 transition-colors"
                >
                  {selectedFile ? (
                    <p className="text-sm text-gray-700 font-medium">{selectedFile.name}</p>
                  ) : (
                    <p className="text-sm text-gray-400">Click to select a file (PDF, DOC, XLSX…)</p>
                  )}
                </div>
                <input ref={fileRef} type="file" className="hidden" onChange={e => setSelectedFile(e.target.files[0])} />
              </div>
            </div>

            <div className="flex gap-3 pt-2">
              <button
                onClick={() => { setShowUpload(false); setSelectedFile(null); }}
                className="flex-1 py-2 border border-gray-200 rounded-lg text-sm text-gray-600 hover:bg-gray-50"
              >
                Cancel
              </button>
              <button
                onClick={() => uploadMutation.mutate()}
                disabled={!form.title || !selectedFile || uploadMutation.isPending}
                className="flex-1 py-2 bg-blue-600 text-white rounded-lg text-sm font-medium hover:bg-blue-700 disabled:opacity-50"
              >
                {uploadMutation.isPending ? 'Uploading…' : 'Upload'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
