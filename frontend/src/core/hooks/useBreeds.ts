import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';

export interface Breed {
  id: number;
  name: string;
  speciesId: number;
}

export function useBreeds(speciesId?: number) {
  const api = useApi();
  return useQuery({
    queryKey: ['breeds', speciesId],
    queryFn: async () => {
      const url = speciesId
        ? `${ENDPOINTS.BREEDS}/species/${speciesId}`
        : ENDPOINTS.BREEDS;
      const response = await api.get<Breed[]>(url);
      return response.data;
    },
    enabled: speciesId === undefined || speciesId > 0,
    staleTime: 1000 * 60 * 60,
  });
}
