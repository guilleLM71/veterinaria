import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';

export interface Species {
  id: number;
  name: string;
  description?: string;
}

export function useSpecies() {
  const api = useApi();
  return useQuery({
    queryKey: ['species'],
    queryFn: async () => {
      const response = await api.get<Species[]>(ENDPOINTS.SPECIES);
      return response.data;
    },
    staleTime: 1000 * 60 * 60,
  });
}
