import axios from 'axios';

/**
 * Axios API Client Layer for Appointment & Booking Scheduler
 * Configured with base URL, timeout, request/response interceptors, and error normalization
 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

export class ApiError extends Error {
  constructor(message, status, data = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.data = data;
  }
}

// Create dedicated Axios instance
const apiClient = axios.create({
  baseURL: BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Response Interceptor: unwrap response data and normalize error structures
apiClient.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    if (error.response) {
      const status = error.response.status;
      const data = error.response.data;
      const message =
        (data && data.message) ||
        (typeof data === 'string' && data) ||
        `Request failed with status code ${status}`;
      return Promise.reject(new ApiError(message, status, data));
    } else if (error.request) {
      return Promise.reject(
        new ApiError('Network error: Unable to connect to API server. Please check your connection.', 0)
      );
    } else {
      return Promise.reject(new ApiError(error.message || 'Unknown request error', 0));
    }
  }
);

export const api = {
  // Underlying axios instance for direct access if needed
  client: apiClient,

  // Health checks
  getHealth: () => apiClient.get('/health'),
  checkHealth: () => apiClient.get('/health'),

  // Dashboard Metrics
  getDashboardStats: () => apiClient.get('/dashboard/stats'),

  // Services Catalog
  getServices: (params = {}) => apiClient.get('/services', { params }),
  getServiceById: (id) => apiClient.get(`/services/${id}`),
  createService: (data) => apiClient.post('/services', data),
  updateService: (id, data) => apiClient.put(`/services/${id}`, data),
  deleteService: (id) => apiClient.delete(`/services/${id}`),

  // Clients Directory
  getClients: (searchOrParams = '') => {
    const params = typeof searchOrParams === 'string'
      ? (searchOrParams ? { search: searchOrParams } : {})
      : searchOrParams;
    return apiClient.get('/clients', { params });
  },
  getClientById: (id) => apiClient.get(`/clients/${id}`),
  getClientAppointments: (id) => apiClient.get(`/clients/${id}/appointments`),
  getClientHistory: (id) => apiClient.get(`/clients/${id}/appointments`),
  createClient: (data) => apiClient.post('/clients', data),
  updateClient: (id, data) => apiClient.put(`/clients/${id}`, data),
  deleteClient: (id) => apiClient.delete(`/clients/${id}`),

  // Appointments Manager
  getAppointments: (params = {}) => {
    // Filter out empty or 'All' filter keys
    const cleanParams = {};
    Object.entries(params).forEach(([key, val]) => {
      if (val !== undefined && val !== null && val !== '' && val !== 'All') {
        cleanParams[key] = val;
      }
    });
    return apiClient.get('/appointments', { params: cleanParams });
  },
  getAppointmentById: (id) => apiClient.get(`/appointments/${id}`),
  createAppointment: (data) => apiClient.post('/appointments', data),
  updateAppointment: (id, data) => apiClient.put(`/appointments/${id}`, data),
  updateAppointmentStatus: (id, status) =>
    apiClient.patch(`/appointments/${id}/status`, { status }),
  deleteAppointment: (id) => apiClient.delete(`/appointments/${id}`),
};

export default api;
