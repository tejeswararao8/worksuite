import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { Plus, Briefcase, Users, ChevronRight, Search } from 'lucide-react';
import { recruitmentApi } from '../../api/services';
import { Button, Input, Select, Modal, Badge, Spinner } from '../../components/ui';
import { toastSuccess, toastError } from '../../utils/errorHandler';

const STAGE_COLOR = {
  APPLIED: 'blue', SCREENING: 'yellow', INTERVIEW: 'indigo',
  OFFER: 'purple', HIRED: 'green', REJECTED: 'red',
};

const STAGES = ['APPLIED', 'SCREENING', 'INTERVIEW', 'OFFER', 'HIRED', 'REJECTED'];

export default function RecruitmentPage() {
  const qc = useQueryClient();
  const [tab, setTab] = useState('jobs');
  const [selectedJob, setSelectedJob] = useState(null);
  const [jobModal, setJobModal] = useState(false);
  const [appModal, setAppModal] = useState(false);

  const { data: jobsData, isLoading: jl } = useQuery({
    queryKey: ['jobs'],
    queryFn: () => recruitmentApi.listJobs({ page: 0, size: 50 }),
  });

  const { data: appsData, isLoading: al } = useQuery({
    queryKey: ['applications', selectedJob],
    queryFn: () => recruitmentApi.listByJob(selectedJob, { page: 0, size: 50 }),
    enabled: !!selectedJob,
  });

  const createJobMutation = useMutation({
    mutationFn: recruitmentApi.createJob,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['jobs'] }); toastSuccess('Job posting created'); setJobModal(false); jobReset(); },
    onError: toastError,
  });

  const publishMutation = useMutation({
    mutationFn: recruitmentApi.publishJob,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['jobs'] }); toastSuccess('Job published'); },
    onError: toastError,
  });

  const moveStageMutation = useMutation({
    mutationFn: ({ id, stage }) => recruitmentApi.moveStage(id, { stage }),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['applications'] }); toastSuccess('Stage updated'); },
    onError: toastError,
  });

  const applyMutation = useMutation({
    mutationFn: recruitmentApi.apply,
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['applications'] }); toastSuccess('Application added'); setAppModal(false); appReset(); },
    onError: toastError,
  });

  const { register: jobReg, handleSubmit: jobSubmit, reset: jobReset, formState: { errors: je } } = useForm();
  const { register: appReg, handleSubmit: appSubmit, reset: appReset, formState: { errors: ae } } = useForm();

  const jobs = jobsData?.data?.data?.content || jobsData?.data?.data || [];
  const apps = appsData?.data?.data?.content || appsData?.data?.data || [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-bold text-slate-800">Recruitment ATS</h2>
          <p className="text-sm text-slate-500">Manage job postings and candidate pipeline</p>
        </div>
        <div className="flex gap-2">
          {selectedJob && (
            <Button variant="secondary" onClick={() => recruitmentApi.apply && setAppModal(true)}>
              <Plus size={16} /> Add Candidate
            </Button>
          )}
          <Button onClick={() => setJobModal(true)}><Plus size={16} /> New Job</Button>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-slate-200">
        {[{ key: 'jobs', label: 'Job Postings' }, { key: 'pipeline', label: 'Pipeline' }].map(({ key, label }) => (
          <button key={key} onClick={() => setTab(key)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${tab === key ? 'border-indigo-600 text-indigo-600' : 'border-transparent text-slate-500 hover:text-slate-700'}`}>
            {label}
          </button>
        ))}
      </div>

      {tab === 'jobs' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {jl ? <div className="col-span-3 flex justify-center py-10"><Spinner /></div> :
            jobs.length === 0 ? (
              <div className="col-span-3 text-center py-16 text-slate-400">
                <Briefcase size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm">No job postings yet</p>
              </div>
            ) : jobs.map((job) => (
              <div key={job.id} className="bg-white rounded-xl border border-slate-200 p-5 hover:shadow-md transition-shadow">
                <div className="flex items-start justify-between mb-3">
                  <div>
                    <h3 className="font-semibold text-slate-800">{job.title}</h3>
                    <p className="text-xs text-slate-500 mt-0.5">{job.employmentType} · {job.openings} opening{job.openings > 1 ? 's' : ''}</p>
                  </div>
                  <Badge label={job.status} color={job.status === 'PUBLISHED' ? 'green' : job.status === 'CLOSED' ? 'red' : 'gray'} />
                </div>
                {job.closingDate && <p className="text-xs text-slate-400 mb-3">Closes: {job.closingDate}</p>}
                <div className="flex gap-2 mt-3">
                  {job.status === 'DRAFT' && (
                    <Button size="sm" onClick={() => publishMutation.mutate(job.id)}>Publish</Button>
                  )}
                  <Button size="sm" variant="secondary" onClick={() => { setSelectedJob(job.id); setTab('pipeline'); }}>
                    View Pipeline <ChevronRight size={14} />
                  </Button>
                </div>
              </div>
            ))
          }
        </div>
      )}

      {tab === 'pipeline' && (
        <div>
          {!selectedJob ? (
            <div className="text-center py-16 text-slate-400">
              <p className="text-sm">Select a job from Job Postings to view pipeline</p>
            </div>
          ) : al ? (
            <div className="flex justify-center py-10"><Spinner /></div>
          ) : (
            <div className="grid grid-cols-3 md:grid-cols-6 gap-3">
              {STAGES.map((stage) => {
                const stageApps = apps.filter((a) => a.stage === stage);
                return (
                  <div key={stage} className="bg-slate-50 rounded-xl border border-slate-200 p-3">
                    <div className="flex items-center justify-between mb-3">
                      <span className="text-xs font-semibold text-slate-600">{stage}</span>
                      <span className="text-xs bg-slate-200 text-slate-600 rounded-full px-2 py-0.5">{stageApps.length}</span>
                    </div>
                    <div className="space-y-2">
                      {stageApps.map((app) => (
                        <div key={app.id} className="bg-white rounded-lg border border-slate-200 p-3">
                          <p className="text-xs font-semibold text-slate-800 truncate">{app.candidateName}</p>
                          <p className="text-xs text-slate-400 truncate">{app.candidateEmail}</p>
                          {app.experienceYears && <p className="text-xs text-slate-400">{app.experienceYears}y exp</p>}
                          {stage !== 'HIRED' && stage !== 'REJECTED' && (
                            <div className="flex gap-1 mt-2">
                              {STAGES.indexOf(stage) < STAGES.length - 2 && (
                                <button onClick={() => moveStageMutation.mutate({ id: app.id, stage: STAGES[STAGES.indexOf(stage) + 1] })}
                                  className="text-xs text-indigo-600 hover:text-indigo-800 font-medium">Move →</button>
                              )}
                              <button onClick={() => moveStageMutation.mutate({ id: app.id, stage: 'REJECTED' })}
                                className="text-xs text-red-500 hover:text-red-700 font-medium">Reject</button>
                            </div>
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      )}

      {/* Create Job Modal */}
      <Modal open={jobModal} onClose={() => { setJobModal(false); jobReset(); }} title="Create Job Posting" size="md">
        <form onSubmit={jobSubmit((d) => createJobMutation.mutate(d))} className="space-y-4">
          <Input label="Job Title" error={je.title?.message} {...jobReg('title', { required: 'Required' })} />
          <div className="grid grid-cols-2 gap-4">
            <Input label="Openings" type="number" defaultValue={1} {...jobReg('openings', { required: 'Required', valueAsNumber: true })} />
            <Select label="Employment Type" {...jobReg('employmentType')}>
              <option value="FULL_TIME">Full Time</option>
              <option value="PART_TIME">Part Time</option>
              <option value="CONTRACT">Contract</option>
              <option value="INTERN">Intern</option>
            </Select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Min Experience (yrs)" type="number" {...jobReg('minExperienceYears', { valueAsNumber: true })} />
            <Input label="Max Experience (yrs)" type="number" {...jobReg('maxExperienceYears', { valueAsNumber: true })} />
          </div>
          <Input label="Closing Date" type="date" {...jobReg('closingDate')} />
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setJobModal(false); jobReset(); }}>Cancel</Button>
            <Button type="submit">Create Job</Button>
          </div>
        </form>
      </Modal>

      {/* Add Candidate Modal */}
      <Modal open={appModal} onClose={() => { setAppModal(false); appReset(); }} title="Add Candidate" size="md">
        <form onSubmit={appSubmit((d) => applyMutation.mutate({ ...d, jobPostingId: selectedJob }))} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <Input label="Candidate Name" error={ae.candidateName?.message} {...appReg('candidateName', { required: 'Required' })} />
            <Input label="Email" type="email" error={ae.candidateEmail?.message} {...appReg('candidateEmail', { required: 'Required' })} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Phone" {...appReg('candidatePhone')} />
            <Input label="Experience (yrs)" type="number" {...appReg('experienceYears', { valueAsNumber: true })} />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <Input label="Current CTC" type="number" {...appReg('currentCtc', { valueAsNumber: true })} />
            <Input label="Expected CTC" type="number" {...appReg('expectedCtc', { valueAsNumber: true })} />
          </div>
          <Select label="Source" {...appReg('source')}>
            <option value="DIRECT">Direct</option>
            <option value="REFERRAL">Referral</option>
            <option value="LINKEDIN">LinkedIn</option>
            <option value="PORTAL">Job Portal</option>
          </Select>
          <div className="flex justify-end gap-3 pt-2">
            <Button type="button" variant="secondary" onClick={() => { setAppModal(false); appReset(); }}>Cancel</Button>
            <Button type="submit">Add Candidate</Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
