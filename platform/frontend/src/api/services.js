import api from './axios';

// ─── Auth (Keycloak direct) ───────────────────────────────────────────────────
// Allowlist of trusted Keycloak origins — prevents SSRF via env var manipulation
const ALLOWED_KC_ORIGINS = ['http://localhost:8080', 'https://auth.yourdomain.com'];
const KC_URL = process.env.REACT_APP_KC_URL || 'http://localhost:8080';
const KC_REALM = process.env.REACT_APP_KC_REALM || 'vve-platform';

if (!ALLOWED_KC_ORIGINS.includes(KC_URL)) {
  throw new Error(`Untrusted Keycloak URL: ${KC_URL}`);
}

const KEYCLOAK_TOKEN_URL = `${KC_URL}/realms/${KC_REALM}/protocol/openid-connect/token`;
const KC_CLIENT_ID = process.env.REACT_APP_KC_CLIENT_ID;
const KC_CLIENT_SECRET = process.env.REACT_APP_KC_CLIENT_SECRET;

export const authApi = {
  login: ({ email, password }) => {
    const params = new URLSearchParams();
    params.append('grant_type', 'password');
    params.append('client_id', KC_CLIENT_ID);
    params.append('client_secret', KC_CLIENT_SECRET);
    params.append('username', email);
    params.append('password', password);
    return import('axios').then(({ default: axios }) =>
      axios.post(KEYCLOAK_TOKEN_URL, params, {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      })
    );
  },
  refresh: ({ refreshToken }) => {
    const params = new URLSearchParams();
    params.append('grant_type', 'refresh_token');
    params.append('client_id', KC_CLIENT_ID);
    params.append('client_secret', KC_CLIENT_SECRET);
    params.append('refresh_token', refreshToken);
    return import('axios').then(({ default: axios }) =>
      axios.post(KEYCLOAK_TOKEN_URL, params, {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      })
    );
  },
  // Keycloak-backed: the backend verifies the current password and applies the realm policy.
  changePassword: (data) => api.post('/me/change-password', data),
};

// ─── Employee ─────────────────────────────────────────────────────────────────
export const employeeApi = {
  create:      (data)     => api.post('/hr/employees', data),
  getById:     (id)       => api.get(`/hr/employees/${id}`),
  search:      (params)   => api.get('/hr/employees', { params }),
  update:      (id, data) => api.put(`/hr/employees/${id}`, data),
  delete:      (id)       => api.delete(`/hr/employees/${id}`),
  uploadPhoto: (id, file) => {
    const form = new FormData();
    form.append('file', file);
    return api.post(`/hr/employees/${id}/photo`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// ─── Department ───────────────────────────────────────────────────────────────
export const departmentApi = {
  create:  (data)     => api.post('/hr/departments', data),
  getAll:  (params)   => api.get('/hr/departments', { params }),
  getById: (id)       => api.get(`/hr/departments/${id}`),
  update:  (id, data) => api.put(`/hr/departments/${id}`, data),
  delete:  (id)       => api.delete(`/hr/departments/${id}`),
};

// ─── Branch ───────────────────────────────────────────────────────────────────
export const branchApi = {
  create:  (data)     => api.post('/hr/branches', data),
  getAll:  (params)   => api.get('/hr/branches', { params }),
  getById: (id)       => api.get(`/hr/branches/${id}`),
  update:  (id, data) => api.put(`/hr/branches/${id}`, data),
  delete:  (id)       => api.delete(`/hr/branches/${id}`),
};

// ─── Designation ──────────────────────────────────────────────────────────────
export const designationApi = {
  create:  (data)     => api.post('/hr/designations', data),
  getAll:  (params)   => api.get('/hr/designations', { params }),
  getById: (id)       => api.get(`/hr/designations/${id}`),
  update:  (id, data) => api.put(`/hr/designations/${id}`, data),
  delete:  (id)       => api.delete(`/hr/designations/${id}`),
};

// ─── Team ─────────────────────────────────────────────────────────────────────
export const teamApi = {
  create:  (data)     => api.post('/hr/teams', data),
  getAll:  (params)   => api.get('/hr/teams', { params }),
  getById: (id)       => api.get(`/hr/teams/${id}`),
  update:  (id, data) => api.put(`/hr/teams/${id}`, data),
  delete:  (id)       => api.delete(`/hr/teams/${id}`),
};

// ─── Asset ────────────────────────────────────────────────────────────────────
export const assetApi = {
  create:        (data)     => api.post('/hr/assets', data),
  getAll:        (params)   => api.get('/hr/assets', { params }),
  getById:       (id)       => api.get(`/hr/assets/${id}`),
  getByEmployee: (empId)    => api.get(`/hr/assets/employee/${empId}`),
  update:        (id, data) => api.put(`/hr/assets/${id}`, data),
  delete:        (id)       => api.delete(`/hr/assets/${id}`),
  assign:        (id, data) => api.post(`/hr/assets/${id}/assign`, data),
  returnAsset:   (id, data) => api.put(`/hr/assets/${id}/return`, data),
  sendToRepair:  (id, data) => api.put(`/hr/assets/${id}/repair`, data),
  markRepaired:  (id, notes) => api.put(`/hr/assets/${id}/repaired`, null, { params: { notes } }),
  getHistory:    (id)       => api.get(`/hr/assets/${id}/history`),
  retire:        (id)       => api.delete(`/hr/assets/${id}/retire`),
};

// ─── Document ─────────────────────────────────────────────────────────────────
export const documentApi = {
  upload:   (empId, data)   => api.post(`/documents/entity/${empId}`, data, { headers: { 'Content-Type': 'multipart/form-data' } }),
  getAll:   (empId, params) => api.get(`/documents/entity/${empId}`, { params }),
  download: (id)            => api.get(`/documents/${id}/download`, { responseType: 'blob' }),
  delete:   (id)            => api.delete(`/documents/${id}`),
};

// ─── Skills & Certifications ──────────────────────────────────────────────────
export const skillsApi = {
  addSkill:            (empId, data)    => api.post(`/hr/employees/${empId}/skills`, data),
  getSkills:           (empId)          => api.get(`/hr/employees/${empId}/skills`),
  removeSkill:         (empId, skillId) => api.delete(`/hr/employees/${empId}/skills/${skillId}`),
  addCertification:    (empId, data)    => api.post(`/hr/employees/${empId}/certifications`, data),
  getCertifications:   (empId)          => api.get(`/hr/employees/${empId}/certifications`),
  removeCertification: (empId, certId)  => api.delete(`/hr/employees/${empId}/certifications/${certId}`),
};

// ─── User ─────────────────────────────────────────────────────────────────────
export const userApi = {
  create:        (data)     => api.post('/users', data),
  getById:       (id)       => api.get(`/users/${id}`),
  changeRole:    (id, data) => api.put(`/users/${id}/role`, data),
  deactivate:    (id)       => api.put(`/users/${id}/deactivate`),
  activate:      (id)       => api.put(`/users/${id}/activate`),
  resetPassword: (id)       => api.post(`/users/${id}/reset-password`),
};

// ─── Role ─────────────────────────────────────────────────────────────────────
export const roleApi = {
  create:            (data)     => api.post('/roles', data),
  getAll:            ()         => api.get('/roles'),
  getById:           (id)       => api.get(`/roles/${id}`),
  updatePermissions: (id, data) => api.put(`/roles/${id}/permissions`, data),
  listPermissions:   ()         => api.get('/roles/permissions'),
};

// ─── Transfer ─────────────────────────────────────────────────────────────────
export const transferApi = {
  initiate:      (data)     => api.post('/hr/transfers', data),
  getAll:        (params)   => api.get('/hr/transfers', { params }),
  getByEmployee: (empId)    => api.get(`/hr/transfers/employee/${empId}`),
  approve:       (id)       => api.post(`/hr/transfers/${id}/approve`),
  reject:        (id, data) => api.post(`/hr/transfers/${id}/reject`, data),
};

// ─── Promotion ────────────────────────────────────────────────────────────────
export const promotionApi = {
  initiate:      (data)     => api.post('/hr/promotions', data),
  getAll:        (params)   => api.get('/hr/promotions', { params }),
  getByEmployee: (empId)    => api.get(`/hr/promotions/employee/${empId}`),
  approve:       (id)       => api.post(`/hr/promotions/${id}/approve`),
  reject:        (id, data) => api.post(`/hr/promotions/${id}/reject`, data),
};

// ─── Probation ────────────────────────────────────────────────────────────────
export const probationApi = {
  initiate:      (data)     => api.post('/hr/probations', data),
  getByEmployee: (empId)    => api.get(`/hr/probations/employee/${empId}`),
  confirm:       (id)       => api.post(`/hr/probations/${id}/confirm`),
  extend:        (id, data) => api.post(`/hr/probations/${id}/extend`, data),
  reject:        (id, data) => api.post(`/hr/probations/${id}/reject`, data),
};

// ─── Onboarding ───────────────────────────────────────────────────────────────
export const onboardingApi = {
  initiate:     (empId)       => api.post(`/hr/onboarding/employee/${empId}/initiate`),
  getChecklist: (empId)       => api.get(`/hr/onboarding/employee/${empId}`),
  completeTask: (taskId)      => api.put(`/hr/onboarding/tasks/${taskId}/complete`),
  addTask:      (empId, data) => api.post(`/hr/onboarding/employee/${empId}/tasks`, data),
};

// ─── Offboarding ──────────────────────────────────────────────────────────────
export const offboardingApi = {
  initiate:     (empId, data) => api.post(`/hr/offboarding/employee/${empId}/initiate`, data),
  getChecklist: (empId)       => api.get(`/hr/offboarding/employee/${empId}`),
  completeTask: (taskId)      => api.put(`/hr/offboarding/tasks/${taskId}/complete`),
  complete:     (empId)       => api.post(`/hr/offboarding/employee/${empId}/complete`),
};

// ─── Notification ─────────────────────────────────────────────────────────────
export const notificationApi = {
  getAll:         (params) => api.get('/notifications', { params }),
  getUnreadCount: ()       => api.get('/notifications/unread-count'),
  markRead:       (id)     => api.post(`/notifications/${id}/read`),
  markAllRead:    ()       => api.post('/notifications/read-all'),
  remove:         (id)     => api.delete(`/notifications/${id}`),
};

// ─── Dashboard ────────────────────────────────────────────────────────────────
export const dashboardApi = {
  getStats: () => api.get('/hr/dashboard/stats'),
  // Analytics endpoints (ReportAnalyticsController)
  headcountByDepartment: () => api.get('/hr/reports/analytics/headcount/by-department'),
  headcountByBranch:     () => api.get('/hr/reports/analytics/headcount/by-branch'),
  joiningTrend:          (months = 12) => api.get('/hr/reports/analytics/headcount/trend', { params: { months } }),
  attendanceSummary:     (year, month) => api.get('/hr/reports/analytics/attendance/summary', { params: { year, month } }),
};

// ─── Reports ──────────────────────────────────────────────────────────────────
export const reportApi = {
  employees:   (params) => api.get('/hr/reports/employees',   { params, responseType: 'blob' }),
  departments: (params) => api.get('/hr/reports/departments', { params, responseType: 'blob' }),
  branches:    (params) => api.get('/hr/reports/branches',    { params, responseType: 'blob' }),
  assets:      (params) => api.get('/hr/reports/assets',      { params, responseType: 'blob' }),
  transfers:   (params) => api.get('/hr/reports/transfers',   { params, responseType: 'blob' }),
  promotions:  (params) => api.get('/hr/reports/promotions',  { params, responseType: 'blob' }),
};

// ─── Company ──────────────────────────────────────────────────────────────────
export const companyApi = {
  getById: (id)       => api.get(`/companies/${id}`),
  update:  (id, data) => api.put(`/companies/${id}`, data),
};

// ─── Chat ─────────────────────────────────────────────────────────────────────
export const chatApi = {
  getConversations:    ()             => api.get('/chat/conversations'),
  createDirect:        (data)         => api.post('/chat/conversations/direct', data),
  createGroup:         (data)         => api.post('/chat/conversations/group', data),
  updateGroup:         (id, data)     => api.put(`/chat/conversations/${id}`, data),
  addMembers:          (id, data)     => api.post(`/chat/conversations/${id}/members`, data),
  removeMember:        (id, userId)   => api.delete(`/chat/conversations/${id}/members/${userId}`),
  leaveGroup:          (id)           => api.post(`/chat/conversations/${id}/leave`),
  markRead:            (id)           => api.post(`/chat/conversations/${id}/read`),
  getMessages:         (convId, p)    => api.get(`/chat/conversations/${convId}/messages`, { params: p }),
  sendMessage:         (convId, data) => api.post(`/chat/conversations/${convId}/messages`, data),
  editMessage:         (msgId, data)  => api.put(`/chat/messages/${msgId}`, data),
  deleteMessage:       (msgId, data)  => api.delete(`/chat/messages/${msgId}`, { data }),
  pinMessage:          (msgId, data)  => api.post(`/chat/messages/${msgId}/pin`, data),
  forwardMessage:      (msgId, data)  => api.post(`/chat/messages/${msgId}/forward`, data),
  reactToMessage:      (msgId, data)  => api.post(`/chat/messages/${msgId}/reactions`, data),
  getPinnedMessages:   (convId)       => api.get(`/chat/conversations/${convId}/pinned`),
  uploadFile:          (convId, form) => api.post(`/chat/conversations/${convId}/files`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }),
  searchMessages:      (params)       => api.get('/chat/search/messages', { params }),
  searchConversations: (params)       => api.get('/chat/search/conversations', { params }),
  getChannels:         ()             => api.get('/chat/channels'),
  createChannel:       (data)         => api.post('/chat/channels', data),
  updateChannel:       (id, data)     => api.put(`/chat/channels/${id}`, data),
  deleteChannel:       (id)           => api.delete(`/chat/channels/${id}`),
  updatePresence:      (data)         => api.post('/chat/presence', data),
  getSavedMessages:    ()             => api.get('/chat/saved-messages'),
  saveMessage:         (messageId)    => api.post(`/chat/saved-messages/${messageId}`),
  unsaveMessage:       (messageId)    => api.delete(`/chat/saved-messages/${messageId}`),
  getScheduledMessages:(convId)       => api.get(`/chat/conversations/${convId}/scheduled`),
  cancelScheduled:     (msgId)        => api.delete(`/chat/messages/${msgId}/scheduled`),
};

// ─── Audit Logs ───────────────────────────────────────────────────────────────
export const auditApi = {
  getAll:      (params)             => api.get('/audit-logs', { params }),
  getByEntity: (entityName, params) => api.get(`/audit-logs/entity/${entityName}`, { params }),
  getByRecord: (entityId, params)   => api.get(`/audit-logs/record/${entityId}`, { params }),
};

// ─── Attendance ───────────────────────────────────────────────────────────────
export const attendanceApi = {
  clockIn:    ()               => api.post('/attendance/clock-in'),
  clockOut:   ()               => api.post('/attendance/clock-out'),
  getToday:   ()               => api.get('/attendance/today'),
  getMonthly: (params)         => api.get('/attendance/monthly', { params }),
  markManual: (data)           => api.post('/attendance/manual', data),
  getEmployeeMonthly:        (empId, params) => api.get(`/attendance/employee/${empId}/monthly`, { params }),
  getHistory:                (params)       => api.get('/attendance/history', { params }),
  getShifts:                 ()             => api.get('/attendance/shifts'),
  createShift:               (data)         => api.post('/attendance/shifts', data),
  updateShift:               (id, data)     => api.put(`/attendance/shifts/${id}`, data),
  deleteShift:               (id)           => api.delete(`/attendance/shifts/${id}`),
  // Attendance corrections (served at /attendance/corrections; /regularizations kept as an alias)
  applyRegularization:       (data)         => api.post('/attendance/corrections', data),
  getMyRegularizations:      (params)       => api.get('/attendance/corrections/my', { params }),
  getRegularization:         (id)           => api.get(`/attendance/corrections/${id}`),
  getPendingRegularizations: (params)       => api.get('/attendance/corrections/pending', { params }),
  approveRegularization:     (id, data)     => api.post(`/attendance/corrections/${id}/approve`, data || {}),
  rejectRegularization:      (id, data)     => api.post(`/attendance/corrections/${id}/reject`, data),
};

// ─── Leave ────────────────────────────────────────────────────────────────────
export const leaveApi = {
  getLeaveTypes:       ()         => api.get('/leave/types'),
  createLeaveType:     (data)     => api.post('/leave/types', data),
  updateLeaveType:     (id, data) => api.put(`/leave/types/${id}`, data),
  deleteLeaveType:     (id)       => api.delete(`/leave/types/${id}`),
  apply:               (data)     => api.post('/leave/requests', data),
  getRequest:          (id)       => api.get(`/leave/requests/${id}`),
  updateRequest:       (id, data) => api.put(`/leave/requests/${id}`, data),
  withdrawRequest:     (id)       => api.delete(`/leave/requests/${id}`),
  getMyRequests:       (params)   => api.get('/leave/requests/my', { params }),
  getPendingApprovals: (params)   => api.get('/leave/requests/pending-approvals', { params }),
  approve:             (id)       => api.post(`/leave/requests/${id}/approve`, {}),
  reject:              (id, data) => api.post(`/leave/requests/${id}/reject`, data),
  cancel:              (id)       => api.post(`/leave/requests/${id}/cancel`, {}),
  getMyBalance:        ()         => api.get('/leave/balance/my'),
  getEmployeeBalance:  (empId)    => api.get(`/leave/balance/${empId}`),
  adjustBalance:       (empId, data) => api.post(`/leave/balance/${empId}/adjustments`, data),
  initializeBalance:   (empId)    => api.post(`/leave/balance/initialize/${empId}`),
  getHolidays:         (year, branchId) => api.get('/leave/holidays', { params: { year, branchId } }),
  createHoliday:       (data)     => api.post('/leave/holidays', data),
  updateHoliday:       (id, data) => api.put(`/leave/holidays/${id}`, data),
  deleteHoliday:       (id)       => api.delete(`/leave/holidays/${id}`),
};

// ─── Recruitment ──────────────────────────────────────────────────────────────
export const recruitmentApi = {
  createJob:         (data)     => api.post('/recruitment/jobs', data),
  listJobs:          (params)   => api.get('/recruitment/jobs', { params }),
  getJob:            (id)       => api.get(`/recruitment/jobs/${id}`),
  publishJob:        (id)       => api.put(`/recruitment/jobs/${id}/publish`),
  closeJob:          (id)       => api.put(`/recruitment/jobs/${id}/close`),
  deleteJob:         (id)       => api.delete(`/recruitment/jobs/${id}`),
  apply:             (data)     => api.post('/recruitment/applications', data),
  listByJob:         (jobId, p) => api.get(`/recruitment/applications/job/${jobId}`, { params: p }),
  getApplication:    (id)       => api.get(`/recruitment/applications/${id}`),
  moveStage:         (id, data) => api.put(`/recruitment/applications/${id}/stage`, data),
  scheduleInterview: (data)     => api.post('/recruitment/interviews', data),
  listInterviews:    (appId)    => api.get(`/recruitment/interviews/application/${appId}`),
  submitFeedback:    (id, data) => api.put(`/recruitment/interviews/${id}/feedback`, data),
  cancelInterview:   (id)       => api.put(`/recruitment/interviews/${id}/cancel`),
};

// ─── Performance ──────────────────────────────────────────────────────────────
export const performanceApi = {
  createGoal:      (data)     => api.post('/performance/goals', data),
  listGoals:       (empId, p) => api.get(`/performance/goals/employee/${empId}`, { params: p }),
  updateProgress:  (id, data) => api.put(`/performance/goals/${id}/progress`, data),
  deleteGoal:      (id)       => api.delete(`/performance/goals/${id}`),
  createAppraisal: (data)     => api.post('/performance/appraisals', data),
  listAppraisals:  (params)   => api.get('/performance/appraisals', { params }),
  selfReview:      (id, data) => api.put(`/performance/appraisals/${id}/self-review`, data),
  managerReview:   (id, data) => api.put(`/performance/appraisals/${id}/manager-review`, data),
};

// ─── Projects ─────────────────────────────────────────────────────────────────
export const projectsApi = {
  createProject:    (data)      => api.post('/projects', data),
  listProjects:     (params)    => api.get('/projects', { params }),
  getProject:       (id)        => api.get(`/projects/${id}`),
  updateStatus:     (id, s)     => api.put(`/projects/${id}/status`, null, { params: { status: s } }),
  deleteProject:    (id)        => api.delete(`/projects/${id}`),
  createTask:       (data)      => api.post('/projects/tasks', data),
  listTasks:        (projId, p) => api.get(`/projects/tasks/project/${projId}`, { params: p }),
  updateTaskStatus: (id, data)  => api.put(`/projects/tasks/${id}/status`, data),
  logHours:         (id, data)  => api.put(`/projects/tasks/${id}/log-hours`, data),
  deleteTask:       (id)        => api.delete(`/projects/tasks/${id}`),
};

// ─── Helpdesk ─────────────────────────────────────────────────────────────────
export const helpdeskApi = {
  createTicket:  (data)     => api.post('/helpdesk/tickets', data),
  listTickets:   (params)   => api.get('/helpdesk/tickets', { params }),
  myTickets:     (params)   => api.get('/helpdesk/tickets/my', { params }),
  assignTicket:  (id, data) => api.put(`/helpdesk/tickets/${id}/assign`, data),
  resolveTicket: (id, data) => api.put(`/helpdesk/tickets/${id}/resolve`, data),
  closeTicket:   (id)       => api.put(`/helpdesk/tickets/${id}/close`),
  addComment:    (data)     => api.post('/helpdesk/comments', data),
  listComments:  (ticketId) => api.get(`/helpdesk/comments/ticket/${ticketId}`),
};

// ─── Timesheet ────────────────────────────────────────────────────────────────
export const timesheetApi = {
  logTime:          (data)        => api.post('/timesheet/logs', data),
  getByWeek:        (empId, f, t) => api.get(`/timesheet/logs/employee/${empId}/week`, { params: { from: f, to: t } }),
  listLogs:         (empId, p)    => api.get(`/timesheet/logs/employee/${empId}`, { params: p }),
  submitLog:        (id)          => api.put(`/timesheet/logs/${id}/submit`),
  deleteLog:        (id)          => api.delete(`/timesheet/logs/${id}`),
  submitWeek:       (data)        => api.post('/timesheet/approvals', data),
  pendingApprovals: (params)      => api.get('/timesheet/approvals/pending', { params }),
  reviewTimesheet:  (id, data)    => api.put(`/timesheet/approvals/${id}/review`, data),
};

// ─── Expense ──────────────────────────────────────────────────────────────────
export const expenseApi = {
  createExpense:    (data)     => api.post('/expenses', data),
  myExpenses:       (empId, p) => api.get(`/expenses/my/${empId}`, { params: p }),
  pendingApprovals: (params)   => api.get('/expenses/pending', { params }),
  approveExpense:   (id)       => api.put(`/expenses/${id}/approve`),
  rejectExpense:    (id, data) => api.put(`/expenses/${id}/reject`, data),
  reimburse:        (id)       => api.put(`/expenses/${id}/reimburse`),
  // Categories
  getCategories:    ()         => api.get('/expenses/categories'),
  createCategory:   (data)     => api.post('/expenses/categories', data),
  updateCategory:   (id, data) => api.put(`/expenses/categories/${id}`, data),
  deleteCategory:   (id)       => api.delete(`/expenses/categories/${id}`),
};

// ─── Announcements ────────────────────────────────────────────────────────────
export const announcementsApi = {
  create:  (data)   => api.post('/announcements', data),
  list:    (params) => api.get('/announcements', { params }),
  getById: (id)     => api.get(`/announcements/${id}`),
  delete:  (id)     => api.delete(`/announcements/${id}`),
};

// ─── Reminders ────────────────────────────────────────────────────────────────
export const remindersApi = {
  create:   (data)            => api.post('/reminders', data),
  listMine: (ownerId, params) => api.get(`/reminders/my/${ownerId}`, { params }),
  delete:   (id)              => api.delete(`/reminders/${id}`),
};

// ─── Calendar ─────────────────────────────────────────────────────────────────
export const calendarApi = {
  create:      (data)     => api.post('/calendar/events', data),
  getByRange:  (from, to) => api.get('/calendar/events', { params: { from, to } }),
  getHolidays: ()         => api.get('/calendar/events/holidays'),
  delete:      (id)       => api.delete(`/calendar/events/${id}`),
};

// ─── Comp-Off ─────────────────────────────────────────────────────────────────
export const compOffApi = {
  request:    (data) => api.post('/leave/comp-off', data),
  getMy:      ()     => api.get('/leave/comp-off/my'),
  getPending: ()     => api.get('/leave/comp-off/pending'),
  approve:    (id)   => api.post(`/leave/comp-off/${id}/approve`),
  reject:     (id, data) => api.post(`/leave/comp-off/${id}/reject`, data),
};

// ─── Leave Encashment ─────────────────────────────────────────────────────────
export const encashmentApi = {
  request:      (data) => api.post('/leave/encashments', data),
  getMy:        ()     => api.get('/leave/encashments/my'),
  getPending:   ()     => api.get('/leave/encashments/pending'),
  approve:      (id)   => api.post(`/leave/encashments/${id}/approve`),
  reject:       (id, data) => api.post(`/leave/encashments/${id}/reject`, data),
  markProcessed:(id)   => api.post(`/leave/encashments/${id}/process`),
};

// ─── Approvals Inbox ─────────────────────────────────────────────────────────
export const approvalsApi = {
  summary:    ()       => api.get('/approvals/inbox/summary'),
  leave:      (params) => api.get('/approvals/inbox/leave',      { params }),
  attendance: (params) => api.get('/approvals/inbox/attendance', { params }),
  timesheet:  (params) => api.get('/approvals/inbox/timesheet',  { params }),
  expense:    (params) => api.get('/approvals/inbox/expense',    { params }),
  overtime:   (params) => api.get('/approvals/inbox/overtime',   { params }),
};

// ─── Analytics ────────────────────────────────────────────────────────────────
export const analyticsApi = {
  kpiSummary:           ()        => api.get('/hr/reports/analytics/kpi-summary'),
  headcountByDepartment:()        => api.get('/hr/reports/analytics/headcount/by-department'),
  headcountByBranch:    ()        => api.get('/hr/reports/analytics/headcount/by-branch'),
  headcountTrend:       (months)  => api.get('/hr/reports/analytics/headcount/trend', { params: { months } }),
  attritionTrend:       (months)  => api.get('/hr/reports/analytics/attrition/trend', { params: { months } }),
  genderDiversity:      ()        => api.get('/hr/reports/analytics/diversity/gender'),
  ageDiversity:         ()        => api.get('/hr/reports/analytics/diversity/age'),
  attendanceSummary:    (y, m)    => api.get('/hr/reports/analytics/attendance/summary', { params: { year: y, month: m } }),
  lateArrivalTrend:     (months)  => api.get('/hr/reports/analytics/attendance/late-trend', { params: { months } }),
  leaveUtilization:     (year)    => api.get('/hr/reports/analytics/leave/utilization', { params: { year } }),
  leaveTrend:           (months)  => api.get('/hr/reports/analytics/leave/trend', { params: { months } }),
  expenseByCategory:    (p)       => api.get('/hr/reports/analytics/expense/by-category', { params: p }),
  expenseTrend:         (months)  => api.get('/hr/reports/analytics/expense/trend', { params: { months } }),
  recruitmentFunnel:    ()        => api.get('/hr/reports/analytics/recruitment/funnel'),
  timeToHire:           (months)  => api.get('/hr/reports/analytics/recruitment/time-to-hire', { params: { months } }),
  timesheetUtilization: (p)       => api.get('/hr/reports/analytics/timesheet/utilization', { params: p }),
  ratingDistribution:   (year)    => api.get('/hr/reports/analytics/performance/rating-distribution', { params: { year } }),
};

// ─── Overtime ────────────────────────────────────────────────────────────────
export const overtimeApi = {
  create:         (data)     => api.post('/attendance/overtime', data),
  list:           (params)   => api.get('/attendance/overtime', { params }),
  listByEmployee: (empId)    => api.get(`/attendance/overtime/employees/${empId}`),
  approve:        (id, data) => api.put(`/attendance/overtime/${id}/approve`, data),
};

// ─── Separation & Exit ────────────────────────────────────────────────────────
export const separationApi = {
  create:        (data)     => api.post('/hr/separation', data),
  list:          (params)   => api.get('/hr/separation', { params }),
  approve:       (id, data) => api.put(`/hr/separation/${id}/approve`, data),
  exitInterview: (id, data) => api.put(`/hr/separation/${id}/exit-interview`, data),
  processFnF:    (id, data) => api.put(`/hr/separation/${id}/fnf`, data),
};

// ─── 360° Feedback ────────────────────────────────────────────────────────────
export const feedbackApi = {
  createCycle:    (data)              => api.post('/performance/feedback/cycles', data),
  listCycles:     (params)            => api.get('/performance/feedback/cycles', { params }),
  assignReviewers:(data)              => api.post('/performance/feedback/assign', data),
  submitFeedback: (id, data)          => api.put(`/performance/feedback/${id}/submit`, data),
  getSummary:     (cycleId, subjectId)=> api.get('/performance/feedback/summary', { params: { cycleId, subjectId } }),
  myPending:      (reviewerId)        => api.get('/performance/feedback/my-pending'),
};

// ─── Org Chart ────────────────────────────────────────────────────────────────
export const orgChartApi = {
  getTree:         ()          => api.get('/hr/org-chart/tree'),
  getFlat:         ()          => api.get('/hr/org-chart/flat'),
  getDirectReports:(managerId) => api.get(`/hr/org-chart/direct-reports/${managerId}`),
};

// ─── OKR ──────────────────────────────────────────────────────────────────────
export const okrApi = {
  createObjective: (data)          => api.post('/performance/okr/objectives', data),
  list:            (params)        => api.get('/performance/okr/objectives', { params }),
  listByOwner:     (ownerId)       => api.get(`/performance/okr/objectives/owner/${ownerId}`),
  addKeyResult:    (objectiveId, data) => api.post(`/performance/okr/objectives/${objectiveId}/key-results`, data),
  updateProgress:  (keyResultId, data) => api.put(`/performance/okr/key-results/${keyResultId}/progress`, data),
};

// ─── Self-Service Portal ─────────────────────────────────────────────────────
export const selfServiceApi = {
  getProfile:      ()         => api.get('/me/profile'),
  updateProfile:   (data)     => api.put('/me/profile', data),
  getEmployment:   ()         => api.get('/me/employment'),
  getDashboard:    ()         => api.get('/me/dashboard'),
  // bank details: account number and IBAN always come back masked
  getBankDetails:  ()         => api.get('/me/bank-details'),
  addBankDetail:   (data)     => api.post('/me/bank-details', data),
  updateBankDetail:(id, data) => api.put(`/me/bank-details/${id}`, data),
  deleteBankDetail:(id)       => api.delete(`/me/bank-details/${id}`),
  getEmergencyContacts:   ()         => api.get('/me/emergency-contacts'),
  addEmergencyContact:    (data)     => api.post('/me/emergency-contacts', data),
  updateEmergencyContact: (id, data) => api.put(`/me/emergency-contacts/${id}`, data),
  deleteEmergencyContact: (id)       => api.delete(`/me/emergency-contacts/${id}`),
  getDocuments:    ()         => api.get('/me/documents'),
  uploadDocument:  (formData, onUploadProgress) =>
    api.post('/me/documents', formData, { headers: { 'Content-Type': 'multipart/form-data' }, onUploadProgress }),
  downloadDocument:(id)       => api.get(`/me/documents/${id}/download`, { responseType: 'blob' }),
  deleteDocument:  (id)       => api.delete(`/me/documents/${id}`),
};

// ─── Position Management ──────────────────────────────────────────────────────
export const positionApi = {
  create:   (data)     => api.post('/hr/positions', data),
  list:     (params)   => api.get('/hr/positions', { params }),
  listOpen: ()         => api.get('/hr/positions/open'),
  update:   (id, data) => api.put(`/hr/positions/${id}`, data),
  fill:     (id, data) => api.put(`/hr/positions/${id}/fill`, data),
  delete:   (id)       => api.delete(`/hr/positions/${id}`),
};

// ─── Attendance Policy ────────────────────────────────────────────────────────
export const attendancePolicyApi = {
  create:     (data)     => api.post('/attendance/policies', data),
  list:       ()         => api.get('/attendance/policies'),
  getDefault: ()         => api.get('/attendance/policies/default'),
  update:     (id, data) => api.put(`/attendance/policies/${id}`, data),
};

// ─── Leave Policy ─────────────────────────────────────────────────────────────
export const leavePolicyApi = {
  create:     (data)     => api.post('/leave/policies', data),
  list:       ()         => api.get('/leave/policies'),
  getDefault: ()         => api.get('/leave/policies/default'),
  update:     (id, data) => api.put(`/leave/policies/${id}`, data),
};

// ─── Shift Roster ─────────────────────────────────────────────────────────────
export const rosterApi = {
  assign:           (data)       => api.post('/attendance/roster/assign', data),
  bulkAssign:       (data)       => api.post('/attendance/roster/bulk-assign', data),
  getWeekRoster:    (weekStart)  => api.get('/attendance/roster/week', { params: { weekStartDate: weekStart } }),
  getEmployeeRoster:(empId, from, to) => api.get(`/attendance/roster/employees/${empId}`, { params: { from, to } }),
  requestSwap:      (data)       => api.post('/attendance/roster/swap', data),
  approveSwap:      (id, data)   => api.put(`/attendance/roster/swap/${id}/approve`, data),
};

// ─── Org Documents ───────────────────────────────────────────────────────────
export const orgDocumentApi = {
  upload:   (formData) => api.post('/hr/org-documents', formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
  list:     (params)   => api.get('/hr/org-documents', { params }),
  viewUrl:  (id)       => api.get(`/hr/org-documents/${id}/view-url`),
  delete:   (id)       => api.delete(`/hr/org-documents/${id}`),
};

// ─── Workflow ─────────────────────────────────────────────────────────────────
export const workflowApi = {
  create:          (data)     => api.post('/workflow/definitions', data),
  update:          (id, data) => api.put(`/workflow/definitions/${id}`, data),
  listAll:         ()         => api.get('/workflow/definitions'),
  getByEntityType: (type)     => api.get(`/workflow/definitions/entity/${type}`),
  delete:          (id)       => api.delete(`/workflow/definitions/${id}`),
  startInstance:   (entityType, entityId) => api.post('/workflow/instances/start', null, { params: { entityType, entityId } }),
  approve:         (id, data) => api.post(`/workflow/instances/${id}/approve`, data),
  reject:          (id, data) => api.post(`/workflow/instances/${id}/reject`, data),
  delegate:        (id, data) => api.post(`/workflow/instances/${id}/delegate`, data),
  myApprovals:     ()         => api.get('/workflow/instances/my-approvals'),
  getByEntity:     (entityType, entityId) => api.get('/workflow/instances/entity', { params: { entityType, entityId } }),
};
