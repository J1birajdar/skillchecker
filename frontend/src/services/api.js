const TOKEN_KEY = 'skillchecker_token';
const API_BASE = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/+$/, '');

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

async function request(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(token && !options.publicApi ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (res.status === 204) return null;

  const contentType = res.headers.get('content-type') || '';
  const data = contentType.includes('application/json') ? await res.json().catch(() => null) : await res.text();

  if (!res.ok) {
    const err = new Error(data?.message || `Request failed (${res.status})`);
    err.status = res.status;
    err.validationErrors = data?.validationErrors || null;
    throw err;
  }
  return data;
}

export const api = {
  auth: {
    register: (body) => request('/auth/register', { method: 'POST', body: JSON.stringify(body), publicApi: true }),
    login: (body) => request('/auth/login', { method: 'POST', body: JSON.stringify(body), publicApi: true }),
    me: () => request('/auth/me'),
  },
  dashboard: {
    stats: () => request('/dashboard/stats'),
  },
  employees: {
    list: () => request('/employees'),
    create: (body) => request('/employees', { method: 'POST', body: JSON.stringify(body) }),
    regenerateAssessment: (id) => request(`/employees/${id}/assessments`, { method: 'POST' }),
    remove: (id) => request(`/employees/${id}`, { method: 'DELETE' }),
  },
  problems: {
    list: () => request('/problems'),
    create: (body) => request('/problems', { method: 'POST', body: JSON.stringify(body) }),
    remove: (id) => request(`/problems/${id}`, { method: 'DELETE' }),
  },
  assessments: {
    list: () => request('/assessments'),
    get: (id) => request(`/assessments/${id}`),
  },
  publicAssessments: {
    load: (code) => request(`/public/assessments/${encodeURIComponent(code)}`, { publicApi: true }),
    runSamples: (code, taskId, sourceCode) =>
      request(`/public/assessments/${encodeURIComponent(code)}/run`, {
        method: 'POST',
        body: JSON.stringify({ taskId, sourceCode }),
        publicApi: true,
      }),
    submit: (code, taskId, sourceCode) =>
      request(`/public/assessments/${encodeURIComponent(code)}/submit`, {
        method: 'POST',
        body: JSON.stringify({ taskId, sourceCode }),
        publicApi: true,
      }),
  },
};
