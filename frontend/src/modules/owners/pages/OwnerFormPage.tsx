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
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { User } from '@/core/types';

const ownerSchema = z.object({
  firstName: z.string().min(1, 'El nombre es requerido'),
  lastName: z.string().min(1, 'El apellido es requerido'),
  email: z.string().email('Email inválido'),
  phone: z.string().optional(),
});

type OwnerFormData = z.infer<typeof ownerSchema>;

export function OwnerFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: owner, isLoading } = useQuery({
    queryKey: ['owner', id],
    queryFn: async () => {
      if (!isEdit) return null;
      const response = await api.get<User>(`${ENDPOINTS.USERS}/${id}`);
      return response.data;
    },
    enabled: isEdit,
  });

  const { register, handleSubmit, formState: { errors }, reset } = useForm<OwnerFormData>({
    resolver: zodResolver(ownerSchema),
    defaultValues: {
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
    },
  });

  useEffect(() => {
    if (owner) {
      reset({
        firstName: owner.firstName,
        lastName: owner.lastName,
        email: owner.email,
        phone: owner.phone || '',
      });
    }
  }, [owner, reset]);

  const createMutation = useMutation({
    mutationFn: (data: OwnerFormData) => {
      const username = data.email.split('@')[0].replace(/[^a-zA-Z0-9]/g, '.').toLowerCase();
      return api.post<User>(ENDPOINTS.USERS, {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        phone: data.phone || '',
        username,
        role: 'CLIENTE',
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['owners'] });
      toast.success('Propietario creado correctamente');
      navigate('/owners');
    },
    onError: () => toast.error('Error al crear el propietario'),
  });

  const updateMutation = useMutation({
    mutationFn: (data: OwnerFormData) => {
      const payload: Record<string, unknown> = {
        firstName: data.firstName,
        lastName: data.lastName,
        email: data.email,
        phone: data.phone || null,
        role: 'CLIENTE',
      };
      return api.put<User>(`${ENDPOINTS.USERS}/${id}`, payload);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['owners'] });
      toast.success('Propietario actualizado correctamente');
      navigate('/owners');
    },
    onError: () => toast.error('Error al actualizar el propietario'),
  });

  const onSubmit = (data: OwnerFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button onClick={() => navigate(-1)} className="p-2 hover:bg-gray-100 rounded-lg transition-colors">
          <ArrowLeft className="w-5 h-5 text-gray-600" />
        </button>
        <h1 className="text-2xl font-bold text-gray-900">
          {isEdit ? 'Editar Propietario' : 'Nuevo Propietario'}
        </h1>
      </div>

      <div className="max-w-2xl">
        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-900">Información del Propietario</h2>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <Input
                  label="Nombre"
                  placeholder="Nombre"
                  {...register('firstName')}
                  error={errors.firstName?.message}
                />
                <Input
                  label="Apellido"
                  placeholder="Apellido"
                  {...register('lastName')}
                  error={errors.lastName?.message}
                />
                <Input
                  label="Email"
                  type="email"
                  placeholder="correo@ejemplo.com"
                  {...register('email')}
                  error={errors.email?.message}
                />
                <Input
                  label="Teléfono"
                  placeholder="555-0000"
                  {...register('phone')}
                  error={errors.phone?.message}
                />
              </div>

              <div className="flex justify-end gap-3 pt-4">
                <Button type="button" variant="secondary" onClick={() => navigate('/owners')}>
                  Cancelar
                </Button>
                <Button type="submit" disabled={createMutation.isPending || updateMutation.isPending} className="flex items-center gap-2">
                  <Save className="w-4 h-4" />
                  {createMutation.isPending || updateMutation.isPending
                    ? 'Guardando...'
                    : isEdit ? 'Actualizar Propietario' : 'Crear Propietario'
                  }
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
