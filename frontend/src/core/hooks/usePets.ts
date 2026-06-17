import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Pet } from '@/core/types';

export function usePets() {
  const api = useApi();
  return useQuery({
    queryKey: ['pets'],
    queryFn: async () => {
      const response = await api.get<Pet[]>(ENDPOINTS.PETS);
      return response.data;
    },
    staleTime: 1000 * 60 * 5,
  });
}
