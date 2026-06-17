import api from '@/core/api/axios';
import { AxiosRequestConfig } from 'axios';

export function useApi() {
  return {
    get: <T>(url: string, config?: AxiosRequestConfig) => api.get<T>(url, config),
    post: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) => api.post<T>(url, data, config),
    put: <T>(url: string, data?: unknown, config?: AxiosRequestConfig) => api.put<T>(url, data, config),
    delete: <T>(url: string, config?: AxiosRequestConfig) => api.delete<T>(url, config),
  };
}
