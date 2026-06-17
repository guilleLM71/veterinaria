import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';

export interface Category {
  id: number;
  name: string;
  description: string;
}

export function useCategories() {
  const api = useApi();
  return useQuery({
    queryKey: ['categories'],
    queryFn: async () => {
      const response = await api.get<Category[]>(ENDPOINTS.CATEGORIES);
      return response.data;
    },
    staleTime: 1000 * 60 * 60, // 1 hour
  });
}
