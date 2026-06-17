import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';

export interface Role {
  id: number;
  name: string;
  description: string;
}

export function useRoles() {
  const api = useApi();
  return useQuery({
    queryKey: ['roles'],
    queryFn: async () => {
      // Endpoint is /api/v1/roles (not defined in ENDPOINTS, so adding it directly)
      const response = await api.get<Role[]>('/roles');
      return response.data;
    },
    staleTime: 1000 * 60 * 60 * 24, // Roles rarely change
  });
}
