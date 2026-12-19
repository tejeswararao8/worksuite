import {
  LayoutDashboard, UserCircle, Clock, CalendarDays, Users, UserCog, ClipboardList, Building2, GitBranch,
  Briefcase, UsersRound, Building, Network, Timer, DollarSign, FileText, Target, TrendingUp, Star,
  ArrowLeftRight, UserCheck, UserX, Package, FolderKanban, Megaphone, Bell, MessageSquare,
  Shield, ScrollText, BarChart2, Workflow, Receipt, Layers, RefreshCw, BriefcaseBusiness, MessagesSquare,
  ShieldCheck, Goal, CheckCircle,
} from 'lucide-react';

/**
 * Single source of truth for the authenticated navigation (two levels):
 *   level 1: modules (main navbar)   level 2: items (contextual sidebar)
 *
 * - `to` values are the existing route paths and are not changed here.
 * - Labels come from i18n: shell.modules.<module.id> and shell.nav.<item.id>.
 * - `alias: true` marks a second entry for a route that is already owned by another module
 *   (My Attendance / My Leave point at the same pages as Attendance / Leave Requests).
 *   A direct URL always resolves to the non-alias owner; an alias is used when it was clicked
 *   (the clicked entry is remembered in router history state, so back/forward and refresh keep it).
 * - Optional `roles` on a module/item restricts visibility to those roles. None are set today:
 *   the app has never filtered navigation by role (the API enforces access).
 */
const HR_ROLES = ['HR_ADMIN', 'HR_MANAGER', 'TENANT_ADMIN'];
const HR_ADMIN_ROLES = ['HR_ADMIN', 'TENANT_ADMIN'];
const MANAGER_UP = ['HR_ADMIN', 'HR_MANAGER', 'MANAGER', 'TENANT_ADMIN'];
const FINANCE_ROLES = ['FINANCE_ADMIN', 'HR_ADMIN', 'TENANT_ADMIN'];
const ALL_STAFF = ['HR_ADMIN', 'HR_MANAGER', 'MANAGER', 'FINANCE_ADMIN', 'EMPLOYEE', 'TENANT_ADMIN'];

export const NAV_MODULES = [
  { id: 'workspace', icon: LayoutDashboard, items: [
    { id: 'dashboard',    to: '/dashboard',  icon: LayoutDashboard },
    { id: 'profile',      to: '/profile',    icon: UserCircle },
    { id: 'myAttendance', to: '/attendance', icon: Clock,        alias: true },
    { id: 'myLeave',      to: '/leave',      icon: CalendarDays, alias: true },
  ] },
  { id: 'people', icon: Users, roles: HR_ROLES, items: [
    { id: 'employees', to: '/employees', icon: Users },
    { id: 'users',     to: '/users',     icon: UserCog,      roles: HR_ADMIN_ROLES },
    { id: 'skills',    to: '/skills',    icon: ClipboardList },
  ] },
  { id: 'organization', icon: Building2, roles: HR_ROLES, items: [
    { id: 'departments',  to: '/departments',  icon: Building2 },
    { id: 'branches',     to: '/branches',     icon: GitBranch },
    { id: 'designations', to: '/designations', icon: Briefcase },
    { id: 'teams',        to: '/teams',        icon: UsersRound },
    { id: 'company',      to: '/company',      icon: Building,  roles: HR_ADMIN_ROLES },
    { id: 'orgChart',     to: '/org-chart',    icon: Network },
  ] },
  { id: 'time', icon: Clock, items: [
    { id: 'attendance',  to: '/attendance', icon: Clock },
    { id: 'overtime',    to: '/overtime',   icon: Timer },
    { id: 'leave',       to: '/leave',      icon: CalendarDays },
    { id: 'payroll',     to: '/payroll',    icon: DollarSign,  roles: FINANCE_ROLES },
    { id: 'payslips',    to: '/payslips',   icon: FileText },
    { id: 'timesheet',   to: '/timesheet',  icon: Layers },
    { id: 'expenses',    to: '/expenses',   icon: Receipt },
  ] },
  { id: 'talent', icon: Target, items: [
    { id: 'recruitment', to: '/recruitment', icon: Briefcase,  roles: HR_ROLES },
    { id: 'goals',       to: '/goals',       icon: Goal },
    { id: 'appraisals',  to: '/appraisals',  icon: TrendingUp },
    { id: 'feedback',    to: '/feedback',    icon: Star },
    { id: 'okr',         to: '/okr',         icon: Target },
  ] },
  { id: 'lifecycle', icon: RefreshCw, roles: HR_ROLES, items: [
    { id: 'transfers',   to: '/transfers',   icon: ArrowLeftRight },
    { id: 'promotions',  to: '/promotions',  icon: TrendingUp },
    { id: 'probation',   to: '/probation',   icon: UserCheck },
    { id: 'onboarding',  to: '/onboarding',  icon: UserCheck },
    { id: 'offboarding', to: '/offboarding', icon: UserX },
    { id: 'separation',  to: '/separation',  icon: UserX },
  ] },
  { id: 'operations', icon: BriefcaseBusiness, items: [
    { id: 'assets',    to: '/assets',    icon: Package },
    { id: 'documents', to: '/documents', icon: FileText },
  ] },
  { id: 'projects', icon: FolderKanban, items: [
    { id: 'projects', to: '/projects', icon: FolderKanban },
  ] },
  { id: 'communication', icon: MessagesSquare, items: [
    { id: 'announcements', to: '/announcements', icon: Megaphone },
    { id: 'reminders',     to: '/reminders',     icon: Bell },
    { id: 'calendar',      to: '/calendar',       icon: CalendarDays },
    { id: 'chat',          to: '/chat',           icon: MessageSquare },
    { id: 'notifications', to: '/notifications',  icon: Bell },
  ] },
  { id: 'admin', icon: ShieldCheck, roles: MANAGER_UP, items: [
    { id: 'approvals', to: '/approvals', icon: CheckCircle },
    { id: 'workflows', to: '/workflows', icon: Workflow,   roles: HR_ADMIN_ROLES },
    { id: 'roles',     to: '/roles',     icon: Shield,     roles: HR_ADMIN_ROLES },
    { id: 'audit',     to: '/audit',     icon: ScrollText, roles: HR_ADMIN_ROLES },
    { id: 'reports',   to: '/reports',   icon: BarChart2,  roles: HR_ADMIN_ROLES },
  ] },
];

/** Flat list of every item with its module id. */
export const NAV_FLAT = NAV_MODULES.flatMap((m) => m.items.map((item) => ({ ...item, moduleId: m.id })));

/** True when `pathname` is the item's route or a child of it (e.g. /employees/123). */
export const isRouteMatch = (pathname, to) => pathname === to || pathname.startsWith(`${to}/`);

/**
 * Resolve the navigation entry for a pathname. The URL is the source of truth;
 * `preferredId` (from router state) only disambiguates entries that share a route.
 */
export function findNavItem(pathname, preferredId) {
  const matches = NAV_FLAT.filter((i) => isRouteMatch(pathname, i.to));
  if (!matches.length) return null;
  const exact = matches.filter((i) => i.to === pathname);
  const pool = exact.length ? exact : matches;
  return pool.find((i) => i.id === preferredId) || pool.find((i) => !i.alias) || pool[0];
}

const allowed = (entry, user) => {
  if (!entry.roles) return true;
  if (!user) return false;
  const userRoles = user.roles || (user.role ? [user.role] : []);
  return entry.roles.some((r) => userRoles.includes(r));
};

/** Modules (and items) the user may see; modules without visible items are dropped. */
export function getVisibleModules(user) {
  return NAV_MODULES
    .filter((m) => allowed(m, user))
    .map((m) => ({ ...m, items: m.items.filter((i) => allowed(i, user)) }))
    .filter((m) => m.items.length);
}