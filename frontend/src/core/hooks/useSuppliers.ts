import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';

export interface Supplier {
  id: number;
  name: string;
  contactName: string;
}

export function useSuppliers() {
  const api = useApi();
  return useQuery({
    queryKey: ['suppliers'],
    queryFn: async () => {
      const response = await api.get<Supplier[]>(ENDPOINTS.SUPPLIERS);
      return response.data;
    },
    staleTime: 1000 * 60 * 60,
  });
}
