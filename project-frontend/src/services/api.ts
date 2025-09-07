import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api', // Ensure no trailing slash
  withCredentials: true, // For cookies/sessions
  timeout: 10000,
});

// Request interceptor
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      // Server responded with non-2xx status
      console.error('API Error:', {
        status: error.response.status,
        data: error.response.data,
      });
    } else if (error.request) {
      // Request made but no response
      console.error('No response:', error.request);
    } else {
      // Other errors
      console.error('Request error:', error.message);
    }
    return Promise.reject(error);
  }
);

export default api;