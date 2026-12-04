import {
  Users, Clock, CalendarCheck, Wallet, Target, UserPlus, ShieldCheck, Workflow, UserCog, UserRound, Building2, Sparkles,
  Network, FileText, BarChart3, ClipboardCheck, LayoutGrid, Fingerprint, KeyRound, ScrollText, Boxes, Rocket, Landmark,
} from 'lucide-react';

/**
 * Mega menus. Text comes from i18n at landing.mega.<menu>.items.<key> and landing.mega.<menu>.groups.<group>.
 * `to` is the in-page section id the item scrolls to. Only modules that exist in the product are listed.
 */
export const MEGA_PRODUCT = [
  { key: 'people', items: [
    { key: 'coreHr', icon: Network, to: 'overview' },
    { key: 'employees', icon: Users, to: 'overview' },
    { key: 'ess', icon: UserRound, to: 'experience' },
  ] },
  { key: 'timePay', items: [
    { key: 'attendance', icon: Clock, to: 'overview' },
    { key: 'leave', icon: CalendarCheck, to: 'overview' },
    { key: 'payroll', icon: Wallet, to: 'overview' },
  ] },
  { key: 'talent', items: [
    { key: 'performance', icon: Target, to: 'overview' },
    { key: 'recruitment', icon: UserPlus, to: 'overview' },
    { key: 'analytics', icon: BarChart3, to: 'showcase' },
  ] },
];

export const MEGA_SOLUTIONS = [
  { key: 'teams', items: [
    { key: 'hr', icon: Building2, to: 'roles' },
    { key: 'managers', icon: UserCog, to: 'roles' },
    { key: 'employees', icon: UserRound, to: 'roles' },
  ] },
  { key: 'orgs', items: [
    { key: 'growing', icon: Rocket, to: 'overview' },
    { key: 'enterprise', icon: Landmark, to: 'security' },
  ] },
];

export const RESOURCES_MENU = [
  { key: 'experience', icon: Sparkles, to: 'experience' },
  { key: 'automation', icon: Workflow, to: 'automation' },
  { key: 'security', icon: ShieldCheck, to: 'security' },
];

/** Product overview: four groups, each listing i18n module keys (landing.overview.modules.<key>). */
export const OVERVIEW_GROUPS = [
  { key: 'core', modules: [['coreHr', Network], ['employees', Users], ['onboarding', ClipboardCheck]] },
  { key: 'time', modules: [['attendance', Clock], ['leave', CalendarCheck], ['payroll', Wallet]] },
  { key: 'talent', modules: [['performance', Target], ['recruitment', UserPlus], ['workflow', Workflow]] },
  { key: 'experience', modules: [['ess', UserRound], ['mss', UserCog], ['reports', BarChart3]] },
];

export const TRUST_ICONS = [LayoutGrid, UserRound, Fingerprint, Workflow, BarChart3];
export const EXPERIENCE_ICONS = [UserRound, CalendarCheck, Clock, Users, ClipboardCheck, FileText, Sparkles, Boxes];
export const SECURITY_ICONS = [KeyRound, ShieldCheck, Building2, ScrollText, Boxes];