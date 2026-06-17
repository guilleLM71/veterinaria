import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Save } from 'lucide-react';
import toast from 'react-hot-toast';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Select } from '@/shared/ui/Select';
import { FormField } from '@/shared/forms/FormField';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Appointment } from '@/core/types';
import { usePets } from '@/core/hooks/usePets';
import { useVeterinarians } from '@/core/hooks/useOwners';

const appointmentSchema = z.object({
  petId: z.coerce.number().min(1, 'La mascota es requerida'),
  veterinarianId: z.coerce.number().min(1, 'El veterinario es requerido'),
  appointmentDate: z.string().min(1, 'La fecha es requerida'),
  appointmentTime: z.string().min(1, 'La hora es requerida'),
  reason: z.string().min(1, 'El motivo es requerido'),
  status: z.enum(['PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED']).default('PENDING'),
  notes: z.string().optional(),
});

type AppointmentFormData = z.infer<typeof appointmentSchema>;


export function AppointmentFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: pets = [] } = usePets();
  const { data: veterinarians = [] } = useVeterinarians();

  const petOptions = pets.map(p => ({ value: String(p.id), label: `${p.name} - ${p.breedName}` }));
  const veterinarianOptions = veterinarians.map(v => ({ value: String(v.id), label: `Dr/a. ${v.firstName} ${v.lastName}` }));
  const statusOptions = [
    { value: 'PENDING', label: 'Pendiente' },
    { value: 'CONFIRMED', label: 'Confirmado' },
    { value: 'COMPLETED', label: 'Atendido' },
    { value: 'CANCELLED', label: 'Cancelado' },
  ];

  const { data: appointment, isLoading: appointmentLoading, isError: appointmentError } = useQuery({
    queryKey: ['appointment', id],
    queryFn: async () => {
      if (!isEdit) return null;
      const response = await api.get<Appointment>(`${ENDPOINTS.APPOINTMENTS}/${id}`);
      return response.data;
    },
    enabled: isEdit,
    retry: 1,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm<AppointmentFormData>({
    resolver: zodResolver(appointmentSchema),
    defaultValues: {
      petId: 0,
      veterinarianId: 0,
      appointmentDate: '',
      appointmentTime: '',
      reason: '',
      status: 'PENDING',
      notes: '',
    },
  });

  useEffect(() => {
    if (appointment) {
      reset({
        petId: appointment.petId,
        veterinarianId: appointment.veterinarianId,
        appointmentDate: appointment.appointmentDate,
        appointmentTime: appointment.appointmentTime,
        reason: appointment.reason,
        status: appointment.status,
        notes: appointment.notes || '',
      });
    }
  }, [appointment, reset]);

  const createMutation = useMutation({
    mutationFn: (data: AppointmentFormData) => api.post<Appointment>(ENDPOINTS.APPOINTMENTS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appointments'] });
      toast.success('Cita creada correctamente');
      navigate('/appointments');
    },
    onError: () => {
      toast.error('Error al crear la cita');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: AppointmentFormData) => api.put<Appointment>(`${ENDPOINTS.APPOINTMENTS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appointments'] });
      toast.success('Cita actualizada correctamente');
      navigate('/appointments');
    },
    onError: () => {
      toast.error('Error al actualizar la cita');
    },
  });

  const onSubmit = (data: AppointmentFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && appointmentError) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <button onClick={() => navigate('/appointments')} className="p-2 hover:bg-gray-100 rounded-lg transition-colors">
            <ArrowLeft className="w-5 h-5 text-gray-600" />
          </button>
          <h1 className="text-2xl font-bold text-gray-900">Editar Cita</h1>
        </div>
        <Card>
          <CardContent className="p-12 text-center">
            <p className="text-red-500 text-lg mb-4">Error al cargar la cita</p>
            <p className="text-gray-500 mb-6">No se pudo obtener la información de la cita. Intente de nuevo más tarde.</p>
            <Button onClick={() => navigate('/appointments')}>
              Volver a citas
            </Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  if (isEdit && appointmentLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button
          onClick={() => navigate(-1)}
          className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
        >
          <ArrowLeft className="w-5 h-5 text-gray-600" />
        </button>
        <h1 className="text-2xl font-bold text-gray-900">
          {isEdit ? 'Editar Cita' : 'Nueva Cita'}
        </h1>
      </div>

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Información de la Cita
          </h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {!isEdit && (
                <>
                  <FormField label="Mascota" error={errors.petId?.message}>
                    <Select
                      options={petOptions}
                      {...register('petId')}
                      error={errors.petId?.message}
                    />
                  </FormField>

                  <FormField label="Veterinario" error={errors.veterinarianId?.message}>
                    <Select
                      options={veterinarianOptions}
                      {...register('veterinarianId')}
                      error={errors.veterinarianId?.message}
                    />
                  </FormField>
                </>
              )}

              <Input
                label="Fecha"
                type="date"
                {...register('appointmentDate')}
                error={errors.appointmentDate?.message}
              />

              <Input
                label="Hora"
                type="time"
                {...register('appointmentTime')}
                error={errors.appointmentTime?.message}
              />

              {isEdit && (
                <FormField label="Estado" error={errors.status?.message}>
                  <Select
                    options={statusOptions}
                    {...register('status')}
                    error={errors.status?.message}
                  />
                </FormField>
              )}

              {!isEdit && (
                <>
                  <div className="md:col-span-2">
                    <Input
                      label="Motivo"
                      placeholder="Motivo de la cita"
                      {...register('reason')}
                      error={errors.reason?.message}
                    />
                  </div>

                  <div className="md:col-span-2">
                    <div className="space-y-1">
                      <label className="block text-sm font-medium text-gray-700">Notas</label>
                      <textarea
                        {...register('notes')}
                        rows={4}
                        className="block w-full rounded-lg border border-gray-300 px-3 py-2 text-sm shadow-sm transition-colors focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                        placeholder="Notas adicionales..."
                      />
                    </div>
                  </div>
                </>
              )}
            </div>

            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => navigate('/appointments')}
              >
                Cancelar
              </Button>
              <Button
                type="submit"
                disabled={createMutation.isPending || updateMutation.isPending}
                className="flex items-center gap-2"
              >
                <Save className="w-4 h-4" />
                {createMutation.isPending || updateMutation.isPending
                  ? 'Guardando...'
                  : isEdit ? 'Actualizar' : 'Crear Cita'
                }
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}

