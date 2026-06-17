import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';

export interface Catalog {
  id: number;
  type: string;
  code: string;
  label: string;
  active: boolean;
}

export function useCatalogs(type?: string) {
  const api = useApi();

  return useQuery({
    queryKey: ['catalogs', type],
    queryFn: async () => {
      const url = type ? `/catalogs/type/${type}` : '/catalogs';
      const response = await api.get(url); // baseURL /api/v1
      return response.data as Catalog[];
    },
    staleTime: 1000 * 60 * 60, // 1 hour
  });
}
