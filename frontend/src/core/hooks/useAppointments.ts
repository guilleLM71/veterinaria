import { useQuery } from '@tanstack/react-query';
import { useApi } from './useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Appointment } from '@/core/types';

export function useAppointments() {
  const api = useApi();
  return useQuery({
    queryKey: ['appointments'],
    queryFn: async () => {
      const response = await api.get<Appointment[]>(ENDPOINTS.APPOINTMENTS);
      return response.data;
    },
    staleTime: 1000 * 60 * 5,
  });
}
