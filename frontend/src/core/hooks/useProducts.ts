import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Product } from '@/core/types';

export function useProducts() {
  const api = useApi();
  return useQuery({
    queryKey: ['products'],
    queryFn: async () => {
      const response = await api.get<Product[]>(ENDPOINTS.PRODUCTS);
      return response.data;
    },
    staleTime: 1000 * 60 * 5,
  });
}
