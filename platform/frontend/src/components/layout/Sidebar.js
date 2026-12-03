import { NavLink } from 'react-router-dom';
import {
  LogOut, ChevronLeft, ChevronRight, UserCircle, ChevronDown, ChevronUp,
  LayoutDashboard, Users, Building2, GitBranch, Briefcase, UsersRound,
  Building, Package, FileText, ArrowLeftRight, TrendingUp, UserCheck,
  UserX, ClipboardList, UserCog, Shield, ScrollText, BarChart2, Bell,
  MessageSquare, Clock, CalendarDays, DollarSign, Target, Headphones,
  FolderKanban, Megaphone, Network, Timer, Star,
} from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { useState } from 'react';

const NAV_GROUPS = [
  {
    group: 'My Space',
    items: [
      { to: '/dashboard',   icon: LayoutDashboard, label: 'Dashboard' },
      { to: '/profile',     icon: UserCircle,      label: 'My Profile' },
      { to: '/attendance',  icon: Clock,           label: 'My Attendance' },
      { to: '/leave',       icon: CalendarDays,    label: 'My Leave' },
    ],
  },
  {
    group: 'People',
    items: [
      { to: '/employees',   icon: Users,           label: 'Employees' },
      { to: '/users',       icon: UserCog,         label: 'Users' },
      { to: '/skills',      icon: ClipboardList,   label: 'Skills & Certs' },
    ],
  },
  {
    group: 'Organization',
    items: [
      { to: '/departments',  icon: Building2,      label: 'Departments' },
      { to: '/branches',     icon: GitBranch,      label: 'Branches' },
      { to: '/designations', icon: Briefcase,      label: 'Designations' },
      { to: '/teams',        icon: UsersRound,     label: 'Teams' },
      { to: '/company',      icon: Building,       label: 'Company' },
      { to: '/org-chart',    icon: Network,        label: 'Org Chart' },
    ],
  },
  {
    group: 'Recruitment',
    items: [
      { to: '/recruitment',   icon: Briefcase,      label: 'Recruitment ATS' },
    ],
  },
  {
    group: 'Time & Attendance',
    items: [
      { to: '/attendance',   icon: Clock,          label: 'Attendance' },
      { to: '/overtime',     icon: Timer,          label: 'Overtime' },
    ],
  },
  {
    group: 'Leave',
    items: [
      { to: '/leave',        icon: CalendarDays,   label: 'Leave Requests' },
    ],
  },
  {
    group: 'Payroll',
    items: [
      { to: '/payroll',      icon: DollarSign,     label: 'Payroll Runs' },
      { to: '/payslips',     icon: FileText,       label: 'Payslips' },
    ],
  },
  {
    group: 'Timesheet',
    items: [
      { to: '/timesheet',    icon: Clock,          label: 'Timesheet' },
    ],
  },
  {
    group: 'Expense',
    items: [
      { to: '/expenses',     icon: DollarSign,     label: 'Expenses' },
    ],
  },
  {
    group: 'Performance',
    items: [
      { to: '/goals',        icon: Target,         label: 'Goals' },
      { to: '/appraisals',   icon: TrendingUp,     label: 'Appraisals' },
      { to: '/feedback',     icon: Star,           label: '360° Feedback' },
      { to: '/okr',          icon: Target,         label: 'OKR' },
    ],
  },
  {
    group: 'Lifecycle',
    items: [
      { to: '/transfers',    icon: ArrowLeftRight, label: 'Transfers' },
      { to: '/promotions',   icon: TrendingUp,     label: 'Promotions' },
      { to: '/probation',    icon: UserCheck,      label: 'Probation' },
      { to: '/onboarding',   icon: UserCheck,      label: 'Onboarding' },
      { to: '/offboarding',  icon: UserX,          label: 'Offboarding' },
      { to: '/separation',   icon: UserX,          label: 'Separation & Exit' },
    ],
  },
  {
    group: 'Operations',
    items: [
      { to: '/assets',       icon: Package,        label: 'Assets' },
      { to: '/documents',    icon: FileText,       label: 'Documents' },
    ],
  },
  {
    group: 'Projects',
    items: [
      { to: '/projects',     icon: FolderKanban,   label: 'Projects & Tasks' },
    ],
  },
  {
    group: 'Communication',
    items: [
      { to: '/announcements',icon: Megaphone,      label: 'Announcements' },
      { to: '/reminders',    icon: Bell,           label: 'Reminders' },
      { to: '/calendar',     icon: CalendarDays,   label: 'Calendar' },
      { to: '/chat',         icon: MessageSquare,  label: 'Chat' },
      { to: '/notifications',icon: Bell,           label: 'Notifications' },
    ],
  },
  {
    group: 'Helpdesk',
    items: [
      { to: '/helpdesk',     icon: Headphones,     label: 'Support Tickets' },
    ],
  },
  {
    group: 'Admin',
    items: [
      { to: '/workflows',    icon: GitBranch,      label: 'Workflow Engine' },
      { to: '/roles',        icon: Shield,         label: 'Roles & Permissions' },
      { to: '/audit',        icon: ScrollText,     label: 'Audit Logs' },
      { to: '/reports',      icon: BarChart2,      label: 'Reports' },
    ],
  },
];

function NavGroup({ group, items, collapsed }) {
  const [open, setOpen] = useState(true);

  return (
    <div>
      {!collapsed && (
        <button
          onClick={() => setOpen(!open)}
          className="flex items-center justify-between w-full px-3 py-1.5 text-xs font-semibold text-slate-400 uppercase tracking-wider hover:text-slate-200 transition-colors"
        >
          <span>{group}</span>
          {open ? <ChevronUp size={12} /> : <ChevronDown size={12} />}
        </button>
      )}
      {(open || collapsed) && (
        <div className="space-y-0.5 mt-0.5">
          {items.map(({ to, icon: Icon, label }) => (
            <NavLink
              key={to}
              to={to}
              title={collapsed ? label : undefined}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-indigo-600 text-white'
                    : 'text-slate-300 hover:bg-slate-700/70 hover:text-white'
                }`
              }
            >
              <Icon size={16} className="shrink-0" />
              {!collapsed && <span className="truncate">{label}</span>}
            </NavLink>
          ))}
        </div>
      )}
    </div>
  );
}

export default function Sidebar() {
  const { user, logout } = useAuth();
  const [collapsed, setCollapsed] = useState(false);

  return (
    <aside
      className={`flex flex-col bg-slate-900 text-white transition-all duration-300 ${
        collapsed ? 'w-16' : 'w-60'
      } min-h-screen shrink-0`}
    >
      {/* Logo */}
      <div className="flex items-center justify-between px-4 py-4 border-b border-slate-700/60">
        {!collapsed && (
          <div className="flex items-center gap-2">
            <div className="w-7 h-7 bg-indigo-500 rounded-lg flex items-center justify-center">
              <span className="text-white text-xs font-bold">W</span>
            </div>
            <span className="text-base font-bold text-white">WorkSuite</span>
          </div>
        )}
        <button
          onClick={() => setCollapsed(!collapsed)}
          className="p-1.5 rounded-lg hover:bg-slate-700 ml-auto text-slate-400 hover:text-white transition-colors"
        >
          {collapsed ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
        </button>
      </div>

      {/* User avatar strip */}
      {!collapsed && (
        <div className="flex items-center gap-3 px-4 py-3 border-b border-slate-700/60">
          <div className="w-8 h-8 rounded-full bg-indigo-500 flex items-center justify-center text-white text-xs font-bold shrink-0">
            {user?.email?.[0]?.toUpperCase() ?? 'U'}
          </div>
          <div className="min-w-0">
            <p className="text-xs font-semibold text-white truncate">{user?.email}</p>
            <p className="text-xs text-indigo-300 truncate">{user?.role}</p>
          </div>
        </div>
      )}

      {/* Nav Groups */}
      <nav className="flex-1 overflow-y-auto py-3 px-2 space-y-3 scrollbar-thin scrollbar-thumb-slate-700">
        {NAV_GROUPS.map(({ group, items }) => (
          <NavGroup key={group} group={group} items={items} collapsed={collapsed} />
        ))}
      </nav>

      {/* Logout */}
      <div className="border-t border-slate-700/60 p-2">
        <button
          onClick={logout}
          title={collapsed ? 'Logout' : undefined}
          className="flex items-center gap-3 w-full px-3 py-2 rounded-lg text-sm text-slate-400 hover:bg-red-600/80 hover:text-white transition-colors"
        >
          <LogOut size={16} className="shrink-0" />
          {!collapsed && <span>Logout</span>}
        </button>
      </div>
    </aside>
  );
}
