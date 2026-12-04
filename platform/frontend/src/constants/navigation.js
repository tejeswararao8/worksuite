import {
  LayoutDashboard, UserCircle, Clock, CalendarDays, Users, UserCog, ClipboardList, Building2, GitBranch,
  Briefcase, UsersRound, Building, Network, Timer, DollarSign, FileText, Target, TrendingUp, Star,
  ArrowLeftRight, UserCheck, UserX, Package, FolderKanban, Megaphone, Bell, MessageSquare, Headphones,
  Shield, ScrollText, BarChart2, Workflow, Receipt, Rocket, Layers, Wallet, Sparkles, LifeBuoy, Settings2,
} from 'lucide-react';

/**
 * Single source of truth for the authenticated app navigation.
 * - `to` values are the existing route paths (unchanged).
 * - Labels come from i18n: shell.groups.<group.id> and shell.nav.<item.id>.
 * - Optional `roles` on an item/group restricts visibility to those roles; none are set today
 *   because the app does not filter navigation by role (the API enforces access).
 * Groups with a single item render as a plain top-level link.
 */
export const NAV_CONFIG = [
  { id: 'workspace', icon: Sparkles, items: [
    { id: 'dashboard', to: '/dashboard', icon: LayoutDashboard },
    { id: 'profile', to: '/profile', icon: UserCircle },
    { id: 'myAttendance', to: '/attendance', icon: Clock },
    { id: 'myLeave', to: '/leave', icon: CalendarDays },
  ] },
  { id: 'people', icon: Users, items: [
    { id: 'employees', to: '/employees', icon: Users },
    { id: 'users', to: '/users', icon: UserCog },
    { id: 'skills', to: '/skills', icon: ClipboardList },
  ] },
  { id: 'organization', icon: Building2, items: [
    { id: 'departments', to: '/departments', icon: Building2 },
    { id: 'branches', to: '/branches', icon: GitBranch },
    { id: 'designations', to: '/designations', icon: Briefcase },
    { id: 'teams', to: '/teams', icon: UsersRound },
    { id: 'company', to: '/company', icon: Building },
    { id: 'orgChart', to: '/org-chart', icon: Network },
  ] },
  { id: 'recruitment', icon: Briefcase, items: [{ id: 'recruitment', to: '/recruitment', icon: Briefcase }] },
  { id: 'time', icon: Clock, items: [
    { id: 'attendance', to: '/attendance', icon: Clock },
    { id: 'overtime', to: '/overtime', icon: Timer },
  ] },
  { id: 'leave', icon: CalendarDays, items: [{ id: 'leave', to: '/leave', icon: CalendarDays }] },
  { id: 'payroll', icon: Wallet, items: [
    { id: 'payroll', to: '/payroll', icon: DollarSign },
    { id: 'payslips', to: '/payslips', icon: FileText },
  ] },
  { id: 'timesheet', icon: Layers, items: [{ id: 'timesheet', to: '/timesheet', icon: Layers }] },
  { id: 'expenses', icon: Receipt, items: [{ id: 'expenses', to: '/expenses', icon: Receipt }] },
  { id: 'performance', icon: Rocket, items: [
    { id: 'goals', to: '/goals', icon: Target },
    { id: 'appraisals', to: '/appraisals', icon: TrendingUp },
    { id: 'feedback', to: '/feedback', icon: Star },
    { id: 'okr', to: '/okr', icon: Target },
  ] },
  { id: 'lifecycle', icon: ArrowLeftRight, items: [
    { id: 'transfers', to: '/transfers', icon: ArrowLeftRight },
    { id: 'promotions', to: '/promotions', icon: TrendingUp },
    { id: 'probation', to: '/probation', icon: UserCheck },
    { id: 'onboarding', to: '/onboarding', icon: UserCheck },
    { id: 'offboarding', to: '/offboarding', icon: UserX },
    { id: 'separation', to: '/separation', icon: UserX },
  ] },
  { id: 'operations', icon: Package, items: [
    { id: 'assets', to: '/assets', icon: Package },
    { id: 'documents', to: '/documents', icon: FileText },
  ] },
  { id: 'projects', icon: FolderKanban, items: [{ id: 'projects', to: '/projects', icon: FolderKanban }] },
  { id: 'communication', icon: MessageSquare, items: [
    { id: 'announcements', to: '/announcements', icon: Megaphone },
    { id: 'reminders', to: '/reminders', icon: Bell },
    { id: 'calendar', to: '/calendar', icon: CalendarDays },
    { id: 'chat', to: '/chat', icon: MessageSquare },
    { id: 'notifications', to: '/notifications', icon: Bell },
  ] },
  { id: 'helpdesk', icon: LifeBuoy, items: [{ id: 'helpdesk', to: '/helpdesk', icon: Headphones }] },
  { id: 'admin', icon: Settings2, items: [
    { id: 'workflows', to: '/workflows', icon: Workflow },
    { id: 'roles', to: '/roles', icon: Shield },
    { id: 'audit', to: '/audit', icon: ScrollText },
    { id: 'reports', to: '/reports', icon: BarChart2 },
  ] },
];

/**
 * Visual sections of the sidebar. captionKey is an i18n key; the workspace section renders its group flat (no accordion).
 * Every group in NAV_CONFIG appears in exactly one section.
 */
export const NAV_SECTIONS = [
  { id: 'main', captionKey: 'shell.groups.workspace', groups: ['workspace'], flat: true },
  { id: 'people', captionKey: 'shell.sections.people', groups: ['people', 'organization', 'recruitment'] },
  { id: 'time', captionKey: 'shell.sections.time', groups: ['time', 'leave', 'payroll', 'timesheet', 'expenses'] },
  { id: 'talent', captionKey: 'shell.sections.talent', groups: ['performance', 'lifecycle'] },
  { id: 'workplace', captionKey: 'shell.sections.workplace', groups: ['operations', 'projects', 'communication', 'helpdesk'] },
  { id: 'system', captionKey: 'shell.sections.system', groups: ['admin'] },
];

/** True when an item/group has no role restriction or the user's role is listed. No item sets oles today. */
const allowed = (entry, user) => !entry.roles || entry.roles.includes(user?.role);

/** Sections with groups/items the user may see, groups resolved from NAV_CONFIG. */
export function getNavSections(user) {
  return NAV_SECTIONS.map((section) => ({
    ...section,
    groups: section.groups
      .map((id) => NAV_CONFIG.find((g) => g.id === id))
      .filter((g) => g && allowed(g, user))
      .map((g) => ({ ...g, items: g.items.filter((i) => allowed(i, user)) }))
      .filter((g) => g.items.length),
  })).filter((s) => s.groups.length);
}

/** Flattened list with group info, used by search, breadcrumbs and page titles. */
export const NAV_FLAT = NAV_CONFIG.flatMap((g) => g.items.map((item) => ({ ...item, groupId: g.id })));

/** Resolve the nav entry for a pathname (prefers `preferredId` when several items share a route). */
export function findNavItem(pathname, preferredId) {
  const matches = NAV_FLAT.filter((i) => pathname === i.to || pathname.startsWith(`${i.to}/`));
  if (!matches.length) return null;
  const exact = matches.filter((i) => i.to === pathname);
  const pool = exact.length ? exact : matches;
  return pool.find((i) => i.id === preferredId) || pool[0];
}