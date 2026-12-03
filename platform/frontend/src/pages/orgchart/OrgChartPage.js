import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Network, List, ChevronRight, ChevronDown, User } from 'lucide-react';
import { orgChartApi } from '../../api/services';
import { Spinner } from '../../components/ui';

function TreeNode({ node, depth = 0 }) {
  const [expanded, setExpanded] = useState(depth < 2);
  const hasChildren = node.children && node.children.length > 0;

  return (
    <div className={`${depth > 0 ? 'ml-6 border-l border-slate-200 pl-4' : ''}`}>
      <div className="flex items-center gap-2 py-2 group">
        {hasChildren ? (
          <button onClick={() => setExpanded(!expanded)}
            className="w-5 h-5 flex items-center justify-center text-slate-400 hover:text-slate-600 shrink-0">
            {expanded ? <ChevronDown size={14} /> : <ChevronRight size={14} />}
          </button>
        ) : (
          <span className="w-5 h-5 shrink-0" />
        )}
        <div className="flex items-center gap-3 bg-white border border-slate-200 rounded-xl px-4 py-2.5 shadow-sm hover:shadow-md transition-shadow min-w-0">
          {node.photoUrl ? (
            <img src={node.photoUrl} alt={node.name} className="w-8 h-8 rounded-full object-cover shrink-0" />
          ) : (
            <div className="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center shrink-0">
              <span className="text-indigo-600 text-xs font-bold">{node.name?.[0]}</span>
            </div>
          )}
          <div className="min-w-0">
            <p className="text-sm font-semibold text-slate-800 truncate">{node.name}</p>
            <p className="text-xs text-slate-500 truncate">{node.designation || '—'}</p>
            {node.department && <p className="text-xs text-indigo-500 truncate">{node.department}</p>}
          </div>
        </div>
        {hasChildren && (
          <span className="text-xs text-slate-400 shrink-0">{node.children.length} report{node.children.length !== 1 ? 's' : ''}</span>
        )}
      </div>
      {expanded && hasChildren && node.children.map(child => (
        <TreeNode key={child.id} node={child} depth={depth + 1} />
      ))}
    </div>
  );
}

export default function OrgChartPage() {
  const [view, setView] = useState('tree');
  const [search, setSearch] = useState('');

  const { data: treeData, isLoading: tl } = useQuery({
    queryKey: ['orgchart-tree'],
    queryFn: () => orgChartApi.getTree(),
    enabled: view === 'tree',
  });

  const { data: flatData, isLoading: fl } = useQuery({
    queryKey: ['orgchart-flat'],
    queryFn: () => orgChartApi.getFlat(),
    enabled: view === 'flat',
  });

  const tree = treeData?.data?.data;
  const flat = (flatData?.data?.data || []).filter(e =>
    !search || e.name?.toLowerCase().includes(search.toLowerCase()) ||
    e.designation?.toLowerCase().includes(search.toLowerCase()) ||
    e.department?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Org Chart</h2>
          <p className="text-sm text-slate-500">Company hierarchy and reporting structure</p>
        </div>
        <div className="flex items-center gap-2 bg-slate-100 rounded-xl p-1">
          <button onClick={() => setView('tree')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors ${view === 'tree' ? 'bg-white text-slate-800 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
            <Network size={14} /> Tree
          </button>
          <button onClick={() => setView('flat')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-sm font-medium transition-colors ${view === 'flat' ? 'bg-white text-slate-800 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
            <List size={14} /> List
          </button>
        </div>
      </div>

      {view === 'flat' && (
        <input value={search} onChange={e => setSearch(e.target.value)}
          placeholder="Search by name, designation or department..."
          className="w-full border border-slate-300 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500" />
      )}

      {view === 'tree' && (
        tl ? <div className="flex justify-center py-10"><Spinner /></div> :
        !tree ? (
          <div className="text-center py-16 text-slate-400">
            <Network size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No org chart data available</p>
          </div>
        ) : (
          <div className="bg-slate-50 rounded-xl border border-slate-200 p-5 overflow-auto">
            <TreeNode node={tree} />
          </div>
        )
      )}

      {view === 'flat' && (
        fl ? <div className="flex justify-center py-10"><Spinner /></div> :
        flat.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <User size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No employees found</p>
          </div>
        ) : (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 border-b border-slate-200">
                <tr>{['Employee', 'Code', 'Designation', 'Department', 'Reports To'].map(h => (
                  <th key={h} className="px-4 py-3 text-left text-xs font-semibold text-slate-500">{h}</th>
                ))}</tr>
              </thead>
              <tbody>
                {flat.map(e => (
                  <tr key={e.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-3">
                        {e.photoUrl ? (
                          <img src={e.photoUrl} alt={e.name} className="w-7 h-7 rounded-full object-cover" />
                        ) : (
                          <div className="w-7 h-7 rounded-full bg-indigo-100 flex items-center justify-center">
                            <span className="text-indigo-600 text-xs font-bold">{e.name?.[0]}</span>
                          </div>
                        )}
                        <div>
                          <p className="font-medium text-slate-800">{e.name}</p>
                          <p className="text-xs text-slate-400">{e.email}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-slate-500 font-mono text-xs">{e.employeeCode}</td>
                    <td className="px-4 py-3 text-slate-600">{e.designation || '—'}</td>
                    <td className="px-4 py-3 text-slate-600">{e.department || '—'}</td>
                    <td className="px-4 py-3 text-slate-600">{e.managerName || <span className="text-slate-300">—</span>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}
    </div>
  );
}
