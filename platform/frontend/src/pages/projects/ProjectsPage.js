import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, FolderKanban, ChevronRight } from 'lucide-react';
import { projectsApi } from '../../api/services';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const TASK_STATUSES = ['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE'];
const STATUS_COLOR = { TODO: 'gray', IN_PROGRESS: 'blue', IN_REVIEW: 'yellow', DONE: 'green', CANCELLED: 'red' };
const PRIORITY_COLOR = { LOW: 'gray', MEDIUM: 'blue', HIGH: 'yellow', CRITICAL: 'red' };

export default function ProjectsPage() {
  const qc = useQueryClient();
  const [selectedProject, setSelectedProject] = useState(null);
  const [projectModal, setProjectModal] = useState(false);
  const [taskModal, setTaskModal] = useState(false);

  const { data: projectsData, isLoading: pl } = useQuery({
    queryKey: ['projects'],
    queryFn: () => projectsApi.listProjects({ page: 0, size: 50 }),
  });

  const { data: tasksData, isLoading: tl } = useQuery({
    queryKey: ['tasks', selectedProject],
    queryFn: () => projectsApi.listTasks(selectedProject, { page: 0, size: 100 }),
    enabled: !!selectedProject,
  });

  const createProjectMutation = useMutation({
    mutationFn: projectsApi.createProject,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['projects'] }); toastSuccess('Project created'); setProjectModal(false); pReset(); },
    onError: toastError,
  });

  const createTaskMutation = useMutation({
    mutationFn: projectsApi.createTask,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['tasks'] }); toastSuccess('Task created'); setTaskModal(false); tReset(); },
    onError: toastError,
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, status }) => projectsApi.updateTaskStatus(id, { status }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['tasks'] }); },
    onError: toastError,
  });

  const { register: pReg, handleSubmit: pSubmit, reset: pReset, formState: { errors: pe } } = useForm();
  const { register: tReg, handleSubmit: tSubmit, reset: tReset, formState: { errors: te } } = useForm();

  const projects = projectsData?.data?.data?.content || projectsData?.data?.data || [];
  const tasks = tasksData?.data?.data?.content || tasksData?.data?.data || [];
  const currentProject = projects.find((p) => p.id === selectedProject);

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">
            {currentProject ? currentProject.name : 'Projects'}
          </h2>
          <p className="text-sm text-slate-500">
            {currentProject ? (
              <button onClick={() => setSelectedProject(null)} className="text-indigo-600 hover:underline">← All Projects</button>
            ) : 'Manage projects and tasks'}
          </p>
        </div>
        <div className="flex gap-2">
          {selectedProject && (
            <Button onClick={() => setTaskModal(true)}><Plus size={16} /> Add Task</Button>
          )}
          <Button variant={selectedProject ? 'secondary' : 'primary'} onClick={() => setProjectModal(true)}>
            <Plus size={16} /> New Project
          </Button>
        </div>
      </div>

      {!selectedProject ? (
        pl ? <div className="flex justify-center py-10"><Spinner /></div> :
        projects.length === 0 ? (
          <div className="text-center py-16 text-slate-400">
            <FolderKanban size={40} className="mx-auto mb-3 opacity-30" />
            <p className="text-sm">No projects yet</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {projects.map((p) => (
              <div key={p.id} className="bg-white rounded-xl border border-slate-200 p-5 hover:shadow-md transition-shadow cursor-pointer"
                onClick={() => setSelectedProject(p.id)}>
                <div className="flex items-start justify-between mb-2">
                  <div className="flex items-center gap-2">
                    <div className="w-3 h-3 rounded-full" style={{ backgroundColor: p.color || '#6366f1' }} />
                    <h3 className="font-semibold text-slate-800">{p.name}</h3>
                  </div>
                  <Badge label={p.status} color={p.status === 'ACTIVE' ? 'green' : p.status === 'COMPLETED' ? 'blue' : 'gray'} />
                </div>
                {p.description && <p className="text-xs text-slate-500 mb-3 line-clamp-2">{p.description}</p>}
                <div className="flex items-center justify-between text-xs text-slate-400">
                  <Badge label={p.priority} color={PRIORITY_COLOR[p.priority] || 'gray'} />
                  <span className="flex items-center gap-1">View Board <ChevronRight size={12} /></span>
                </div>
              </div>
            ))}
          </div>
        )
      ) : (
        tl ? <div className="flex justify-center py-10"><Spinner /></div> : (
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {TASK_STATUSES.map((status) => {
              const statusTasks = tasks.filter((t) => t.status === status);
              return (
                <div key={status} className="bg-slate-50 rounded-xl border border-slate-200 p-3 min-h-64">
                  <div className="flex items-center justify-between mb-3">
                    <span className="text-xs font-semibold text-slate-600">{status.replace('_', ' ')}</span>
                    <span className="text-xs bg-slate-200 text-slate-600 rounded-full px-2 py-0.5">{statusTasks.length}</span>
                  </div>
                  <div className="space-y-2">
                    {statusTasks.map((task) => (
                      <div key={task.id} className="bg-white rounded-lg border border-slate-200 p-3">
                        <p className="text-xs font-semibold text-slate-800">{task.title}</p>
                        <div className="flex items-center justify-between mt-2">
                          <Badge label={task.priority} color={PRIORITY_COLOR[task.priority] || 'gray'} />
                          <Badge label={task.type} color="gray" />
                        </div>
                        {task.dueDate && <p className="text-xs text-slate-400 mt-1">Due: {task.dueDate}</p>}
                        <div className="flex gap-1 mt-2">
                          {status !== 'DONE' && (
                            <button onClick={() => updateStatusMutation.mutate({ id: task.id, status: TASK_STATUSES[TASK_STATUSES.indexOf(status) + 1] || 'DONE' })}
                              className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">→ Next</button>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              );
            })}
          </div>
        )
      )}

      {/* Create Project Modal */}
      <Modal open={projectModal} onClose={() => { setProjectModal(false); pReset(); }} title="Create Project" size="md">
        <form onSubmit={pSubmit((d) => createProjectMutation.mutate(d))} className="space-y-4">
          <Input label="Project Name" error={pe.name?.message} {...pReg('name', { required: 'Required' })} />
          <div className="flex flex-col gap-1">
            <label className="text-sm font-medium text-slate-700">Description</label>
            <textarea rows={3} className="border border-slate-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 resize-none"
              {...pReg('description')} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Select label="Priority" {...pReg('priority')}>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="CRITICAL">Critical</option>
            </Select>
            <Input label="Color" type="color" defaultValue="#6366f1" {...pReg('color')} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Start Date" type="date" {...pReg('startDate')} />
            <Input label="End Date" type="date" {...pReg('endDate')} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setProjectModal(false); pReset(); }}>Cancel</Button>
            <Button type="submit">Create Project</Button>
          </div>
        </form>
      </Modal>

      {/* Create Task Modal */}
      <Modal open={taskModal} onClose={() => { setTaskModal(false); tReset(); }} title="Create Task" size="md">
        <form onSubmit={tSubmit((d) => createTaskMutation.mutate({ ...d, projectId: selectedProject, reporterId: 'current' }))} className="space-y-4">
          <Input label="Task Title" error={te.title?.message} {...tReg('title', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Select label="Type" {...tReg('type')}>
              <option value="TASK">Task</option>
              <option value="BUG">Bug</option>
              <option value="STORY">Story</option>
              <option value="EPIC">Epic</option>
            </Select>
            <Select label="Priority" {...tReg('priority')}>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="CRITICAL">Critical</option>
            </Select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Due Date" type="date" {...tReg('dueDate')} />
            <Input label="Estimated Hours" type="number" step="0.5" {...tReg('estimatedHours', { valueAsNumber: true })} />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setTaskModal(false); tReset(); }}>Cancel</Button>
            <Button type="submit">Create Task</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
