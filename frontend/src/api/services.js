import apiClient from './client';

export const authApi = {
  register: (payload) => apiClient.post('/auth/register', payload).then((r) => r.data.data),
  login: (payload) => apiClient.post('/auth/login', payload).then((r) => r.data.data),
};

export const dashboardApi = {
  getStats: () => apiClient.get('/dashboard/stats').then((r) => r.data.data),
  getMonthlyActivity: () => apiClient.get('/dashboard/monthly-activity').then((r) => r.data.data),
  getStatusDistribution: () => apiClient.get('/dashboard/status-distribution').then((r) => r.data.data),
};

export const applicationsApi = {
  getAll: (params) => apiClient.get('/applications', { params }).then((r) => r.data.data),
  getById: (id) => apiClient.get(`/applications/${id}`).then((r) => r.data.data),
  create: (payload) => apiClient.post('/applications', payload).then((r) => r.data.data),
  update: (id, payload) => apiClient.put(`/applications/${id}`, payload).then((r) => r.data.data),
  remove: (id) => apiClient.delete(`/applications/${id}`).then((r) => r.data),
};

export const interviewsApi = {
  getAll: (params) => apiClient.get('/interviews', { params }).then((r) => r.data.data),
  getById: (id) => apiClient.get(`/interviews/${id}`).then((r) => r.data.data),
  create: (payload) => apiClient.post('/interviews', payload).then((r) => r.data.data),
  update: (id, payload) => apiClient.put(`/interviews/${id}`, payload).then((r) => r.data.data),
  remove: (id) => apiClient.delete(`/interviews/${id}`).then((r) => r.data),
};

export const companiesApi = {
  getAll: (params) => apiClient.get('/companies', { params }).then((r) => r.data.data),
  getAllSimple: () => apiClient.get('/companies/all').then((r) => r.data.data),
  getById: (id) => apiClient.get(`/companies/${id}`).then((r) => r.data.data),
  create: (payload) => apiClient.post('/companies', payload).then((r) => r.data.data),
  update: (id, payload) => apiClient.put(`/companies/${id}`, payload).then((r) => r.data.data),
  remove: (id) => apiClient.delete(`/companies/${id}`).then((r) => r.data),
};

export const profileApi = {
  get: () => apiClient.get('/profile').then((r) => r.data.data),
  update: (payload) => apiClient.put('/profile', payload).then((r) => r.data.data),
};

export const analyzerApi = {
  analyze: (jobDescription) =>
    apiClient.post('/analyzer/analyze', { jobDescription }).then((r) => r.data.data),
};
