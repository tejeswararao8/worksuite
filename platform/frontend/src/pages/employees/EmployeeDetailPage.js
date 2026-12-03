import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, User, Briefcase, CreditCard, FileText,
  Phone, Package, Star, Clock, CalendarDays, Receipt,
  Activity, Camera,
} from 'lucide-react';
import { employeeApi, assetApi, skillsApi, documentApi } from '../../api/services';
import { Badge, Spinner } from '../../components/ui';
import { EMPLOYMENT_STATUS_COLOR } from '../../constants/enums';

const TABS = [
  { key: 'personal',    label: 'Personal Info',     icon: User },
  { key: 'work',        label: 'Work Info',          icon: Briefcase },
  { key: 'bank',        label: 'Bank Details',       icon: CreditCard },
  { key: 'documents',   label: 'Documents',          icon: FileText },
  { key: 'emergency',   label: 'Emergency Contacts', icon: Phone },
  { key: 'assets',      label: 'Assets',             icon: Package },
  { key: 'skills',      label: 'Skills & Certs',     icon: Star },
  { key: 'attendance',  label: 'Attendance',         icon: Clock },
  { key: 'leave',       label: 'Leave Balance',      icon: CalendarDays },
  { key: 'payslips',    label: 'Payslips',           icon: Receipt },
  { key: 'timeline',    label: 'Timeline',           icon: Activity },
];

function InfoRow({ label, value }) {
  return (
    <div className="flex flex-col gap-0.5">
      <span className="text-xs text-slate-400 font-medium">{label}</span>
      <span className="text-sm text-slate-800">{value || '—'}</span>
    </div>
  );
}

function SectionCard({ title, children }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200 p-5">
      {title && <h3 className="text-sm font-semibold text-slate-700 mb-4 pb-2 border-b border-slate-100">{title}</h3>}
      {children}
    </div>
  );
}

// ─── Tab Panels ───────────────────────────────────────────────────────────────

function PersonalTab({ emp }) {
  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <SectionCard title="Personal Details">
        <div className="grid grid-cols-2 gap-4">
          <InfoRow label="First Name"      value={emp.firstName} />
          <InfoRow label="Last Name"       value={emp.lastName} />
          <InfoRow label="Email"           value={emp.email} />
          <InfoRow label="Mobile"          value={emp.mobile} />
          <InfoRow label="Alternate Mobile" value={emp.alternateMobile} />
          <InfoRow label="Gender"          value={emp.gender} />
          <InfoRow label="Date of Birth"   value={emp.dateOfBirth} />
          <InfoRow label="Blood Group"     value={emp.bloodGroup} />
          <InfoRow label="Nationality"     value={emp.nationality} />
          <InfoRow label="Marital Status"  value={emp.maritalStatus} />
        </div>
      </SectionCard>
      <SectionCard title="Address">
        <div className="grid grid-cols-1 gap-4">
          <InfoRow label="Current Address"   value={emp.currentAddress} />
          <InfoRow label="Permanent Address" value={emp.permanentAddress} />
        </div>
      </SectionCard>
    </div>
  );
}

function WorkTab({ emp }) {
  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <SectionCard title="Employment Details">
        <div className="grid grid-cols-2 gap-4">
          <InfoRow label="Employee Code"    value={emp.employeeCode} />
          <InfoRow label="Joining Date"     value={emp.joiningDate} />
          <InfoRow label="Employment Type"  value={emp.employmentType} />
          <InfoRow label="Employment Status" value={emp.employmentStatus} />
          <InfoRow label="Work Location"    value={emp.workLocation} />
        </div>
      </SectionCard>
      <SectionCard title="Org Details">
        <div className="grid grid-cols-2 gap-4">
          <InfoRow label="Department"   value={emp.departmentId} />
          <InfoRow label="Designation"  value={emp.designationId} />
          <InfoRow label="Branch"       value={emp.branchId} />
          <InfoRow label="Team"         value={emp.teamId} />
          <InfoRow label="Reports To"   value={emp.managerId} />
        </div>
      </SectionCard>
    </div>
  );
}

function AssetsTab({ employeeId }) {
  const { data, isLoading } = useQuery({
    queryKey: ['employee-assets', employeeId],
    queryFn: () => assetApi.getByEmployee(employeeId),
    enabled: !!employeeId,
  });
  const assets = data?.data?.data || [];

  if (isLoading) return <div className="flex justify-center py-10"><Spinner /></div>;

  return (
    <SectionCard title="Assigned Assets">
      {!assets.length ? (
        <p className="text-sm text-slate-400 text-center py-6">No assets assigned</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="bg-slate-50 border-b border-slate-200">
              <tr>
                {['Code', 'Name', 'Type', 'Serial No.', 'Status'].map((h) => (
                  <th key={h} className="px-4 py-2 text-left text-xs font-semibold text-slate-500">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {assets.map((a) => (
                <tr key={a.id} className="border-b border-slate-100 hover:bg-slate-50">
                  <td className="px-4 py-2">{a.assetCode}</td>
                  <td className="px-4 py-2">{a.name}</td>
                  <td className="px-4 py-2">{a.assetType}</td>
                  <td className="px-4 py-2">{a.serialNumber || '—'}</td>
                  <td className="px-4 py-2"><Badge label={a.status} color="indigo" /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </SectionCard>
  );
}

function SkillsTab({ employeeId }) {
  const { data: skillsData, isLoading: sl } = useQuery({
    queryKey: ['employee-skills', employeeId],
    queryFn: () => skillsApi.getSkills(employeeId),
    enabled: !!employeeId,
  });
  const { data: certsData, isLoading: cl } = useQuery({
    queryKey: ['employee-certs', employeeId],
    queryFn: () => skillsApi.getCertifications(employeeId),
    enabled: !!employeeId,
  });

  const skills = skillsData?.data?.data || [];
  const certs  = certsData?.data?.data  || [];

  if (sl || cl) return <div className="flex justify-center py-10"><Spinner /></div>;

  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <SectionCard title="Skills">
        {!skills.length ? (
          <p className="text-sm text-slate-400 text-center py-4">No skills added</p>
        ) : (
          <div className="space-y-2">
            {skills.map((s) => (
              <div key={s.id} className="flex items-center justify-between py-2 border-b border-slate-100 last:border-0">
                <div>
                  <p className="text-sm font-medium text-slate-700">{s.skillName}</p>
                  <p className="text-xs text-slate-400">{s.skillType} · {s.yearsOfExperience}y exp</p>
                </div>
                <Badge label={s.proficiencyLevel} color="indigo" />
              </div>
            ))}
          </div>
        )}
      </SectionCard>
      <SectionCard title="Certifications">
        {!certs.length ? (
          <p className="text-sm text-slate-400 text-center py-4">No certifications added</p>
        ) : (
          <div className="space-y-2">
            {certs.map((c) => (
              <div key={c.id} className="py-2 border-b border-slate-100 last:border-0">
                <p className="text-sm font-medium text-slate-700">{c.certificationName}</p>
                <p className="text-xs text-slate-400">{c.issuingOrganization} · Expires: {c.expiryDate || 'N/A'}</p>
              </div>
            ))}
          </div>
        )}
      </SectionCard>
    </div>
  );
}

function DocumentsTab({ employeeId }) {
  const { data, isLoading } = useQuery({
    queryKey: ['employee-docs', employeeId],
    queryFn: () => documentApi.getAll(employeeId),
    enabled: !!employeeId,
  });
  const docs = data?.data?.data?.content || [];

  if (isLoading) return <div className="flex justify-center py-10"><Spinner /></div>;

  return (
    <SectionCard title="Documents">
      {!docs.length ? (
        <p className="text-sm text-slate-400 text-center py-6">No documents uploaded</p>
      ) : (
        <div className="space-y-2">
          {docs.map((d) => (
            <div key={d.id} className="flex items-center justify-between py-2 border-b border-slate-100 last:border-0">
              <div className="flex items-center gap-3">
                <FileText size={16} className="text-indigo-400" />
                <div>
                  <p className="text-sm font-medium text-slate-700">{d.fileName}</p>
                  <p className="text-xs text-slate-400">{d.documentType} · Expires: {d.expiryDate || 'N/A'}</p>
                </div>
              </div>
              <Badge label={d.expiryDate ? 'Has Expiry' : 'No Expiry'} color={d.expiryDate ? 'yellow' : 'gray'} />
            </div>
          ))}
        </div>
      )}
    </SectionCard>
  );
}

function ComingSoonTab({ label }) {
  return (
    <SectionCard>
      <div className="flex flex-col items-center justify-center py-16 text-slate-400">
        <Activity size={40} className="mb-3 opacity-30" />
        <p className="text-sm font-medium">{label} — Coming Soon</p>
        <p className="text-xs mt-1">This section will be available once the module is built.</p>
      </div>
    </SectionCard>
  );
}

// ─── Main Component ───────────────────────────────────────────────────────────

export default function EmployeeDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('personal');

  const { data, isLoading } = useQuery({
    queryKey: ['employee', id],
    queryFn: () => employeeApi.getById(id),
    enabled: !!id,
  });

  const emp = data?.data?.data;

  if (isLoading) {
    return <div className="flex justify-center items-center h-64"><Spinner size="lg" /></div>;
  }

  if (!emp) {
    return (
      <div className="flex flex-col items-center justify-center h-64 text-slate-400">
        <p>Employee not found</p>
        <button onClick={() => navigate('/employees')} className="mt-3 text-indigo-500 text-sm hover:underline">
          Back to Employees
        </button>
      </div>
    );
  }

  const renderTab = () => {
    switch (activeTab) {
      case 'personal':   return <PersonalTab emp={emp} />;
      case 'work':       return <WorkTab emp={emp} />;
      case 'assets':     return <AssetsTab employeeId={id} />;
      case 'skills':     return <SkillsTab employeeId={id} />;
      case 'documents':  return <DocumentsTab employeeId={id} />;
      default:           return <ComingSoonTab label={TABS.find((t) => t.key === activeTab)?.label} />;
    }
  };

  return (
    <div className="space-y-4">
      {/* Back */}
      <button
        onClick={() => navigate('/employees')}
        className="flex items-center gap-2 text-sm text-slate-500 hover:text-indigo-600 transition-colors"
      >
        <ArrowLeft size={16} /> Back to Employees
      </button>

      {/* Profile Header Card */}
      <div className="bg-white rounded-xl border border-slate-200 p-6">
        <div className="flex items-start gap-5">
          {/* Avatar */}
          <div className="relative shrink-0">
            {emp.photoUrl ? (
              <img src={emp.photoUrl} alt="avatar" className="w-20 h-20 rounded-full object-cover border-2 border-indigo-100" />
            ) : (
              <div className="w-20 h-20 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600 text-2xl font-bold">
                {emp.firstName?.[0]}{emp.lastName?.[0]}
              </div>
            )}
            <button className="absolute bottom-0 right-0 w-6 h-6 bg-indigo-600 rounded-full flex items-center justify-center hover:bg-indigo-700 transition-colors">
              <Camera size={12} className="text-white" />
            </button>
          </div>

          {/* Info */}
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-3 flex-wrap">
              <h2 className="text-xl font-bold text-slate-800">{emp.firstName} {emp.lastName}</h2>
              <Badge
                label={emp.employmentStatus}
                color={EMPLOYMENT_STATUS_COLOR[emp.employmentStatus] || 'gray'}
              />
              <Badge label={emp.employmentType} color="indigo" />
            </div>
            <p className="text-sm text-slate-500 mt-0.5">{emp.email}</p>
            <div className="flex flex-wrap gap-4 mt-3 text-xs text-slate-500">
              <span className="flex items-center gap-1"><Briefcase size={12} /> {emp.designationId || 'No Designation'}</span>
              <span className="flex items-center gap-1"><Building2 size={12} /> {emp.departmentId || 'No Department'}</span>
              <span className="flex items-center gap-1"><span className="font-medium text-slate-600">ID:</span> {emp.employeeCode}</span>
              <span className="flex items-center gap-1"><span className="font-medium text-slate-600">Joined:</span> {emp.joiningDate}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="bg-white rounded-xl border border-slate-200 overflow-hidden">
        {/* Tab Bar */}
        <div className="flex overflow-x-auto border-b border-slate-200 bg-slate-50">
          {TABS.map(({ key, label, icon: Icon }) => (
            <button
              key={key}
              onClick={() => setActiveTab(key)}
              className={`flex items-center gap-2 px-4 py-3 text-sm font-medium whitespace-nowrap border-b-2 transition-colors ${
                activeTab === key
                  ? 'border-indigo-600 text-indigo-600 bg-white'
                  : 'border-transparent text-slate-500 hover:text-slate-700 hover:bg-white'
              }`}
            >
              <Icon size={14} />
              {label}
            </button>
          ))}
        </div>

        {/* Tab Content */}
        <div className="p-5">{renderTab()}</div>
      </div>
    </div>
  );
}

// needed for WorkTab icon
function Building2({ size, className }) {
  return (
    <svg width={size} height={size} className={className} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M6 22V4a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v18Z" /><path d="M6 12H4a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h2" /><path d="M18 9h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-2" /><path d="M10 6h4" /><path d="M10 10h4" /><path d="M10 14h4" /><path d="M10 18h4" />
    </svg>
  );
}
