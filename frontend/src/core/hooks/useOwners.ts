import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { User } from '@/core/types';

export function useOwners() {
  const api = useApi();
  return useQuery({
    queryKey: ['owners'],
    queryFn: async () => {
      const response = await api.get<User[]>(ENDPOINTS.USERS);
      return response.data.filter((u) => u.role === 'CLIENTE');
    },
    staleTime: 1000 * 60 * 5,
  });
}

export function useVeterinarians() {
  const api = useApi();
  return useQuery({
    queryKey: ['veterinarians'],
    queryFn: async () => {
      const response = await api.get<User[]>(ENDPOINTS.USERS);
      return response.data.filter((u) => u.role === 'VETERINARIO');
    },
    staleTime: 1000 * 60 * 5,
  });
}
