const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api';

async function request(endpoint, options = {}) {
  const url = `${API_BASE}${endpoint}`;
  const config = {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  };

  // Don't set Content-Type for FormData
  if (options.body instanceof FormData) {
    delete config.headers['Content-Type'];
  }

  const response = await fetch(url, config);
  if (!response.ok) {
    const error = await response.text();
    throw new Error(error || `Request failed: ${response.status}`);
  }
  return response.json();
}

export const api = {
  // Customers
  getCustomers: (params) => {
    const qs = new URLSearchParams(params).toString();
    return request(`/customers${qs ? '?' + qs : ''}`);
  },
  getCustomerCount: () => request('/customers/count'),
  getFilterOptions: () => request('/customers/filters'),
  uploadCustomers: (file) => {
    const form = new FormData();
    form.append('file', file);
    return request('/customers/upload', { method: 'POST', body: form });
  },

  // Segments
  getSegments: () => request('/segments'),
  getSegment: (id) => request(`/segments/${id}`),
  getSegmentCustomers: (id) => request(`/segments/${id}/customers`),
  createSegment: (data) => request('/segments', { method: 'POST', body: JSON.stringify(data) }),
  deleteSegment: (id) => request(`/segments/${id}`, { method: 'DELETE' }),
  aiSuggestSegments: () => request('/segments/ai-suggest', { method: 'POST' }),

  // Campaigns
  getCampaigns: () => request('/campaigns'),
  getCampaign: (id) => request(`/campaigns/${id}`),
  createCampaign: (data) => request('/campaigns', { method: 'POST', body: JSON.stringify(data) }),
  updateMessage: (id, message) => request(`/campaigns/${id}/message`, { method: 'PUT', body: JSON.stringify({ message }) }),
  sendCampaign: (id) => request(`/campaigns/${id}/send`, { method: 'POST' }),
  aiDraftMessage: (id) => request(`/campaigns/${id}/ai-message`, { method: 'POST' }),
  aiRecommendProducts: (id) => request(`/campaigns/${id}/ai-recommend`, { method: 'POST' }),
  getCampaignStats: (id) => request(`/campaigns/${id}/stats`),

  // Analytics
  getDashboard: () => request('/analytics/dashboard'),
};
