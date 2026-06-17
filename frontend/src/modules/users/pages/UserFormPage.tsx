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
import { User } from '@/core/types';
import { useRoles } from '@/core/hooks/useRoles';

const userSchema = z.object({
  username: z.string().min(3, 'El usuario debe tener al menos 3 caracteres'),
  email: z.string().email('Email inválido'),
  firstName: z.string().min(1, 'El nombre es requerido'),
  lastName: z.string().min(1, 'El apellido es requerido'),
  phone: z.string().optional(),
  sex: z.string().optional(),
  role: z.string().min(1, 'El rol es requerido'),
  enabled: z.boolean().default(true),
  password: z.string().min(6, 'La contraseña debe tener al menos 6 caracteres').optional().or(z.literal('')),
  confirmPassword: z.string().optional(),
}).refine((data) => {
  if (data.password && data.password !== data.confirmPassword) {
    return false;
  }
  return true;
}, {
  message: 'Las contraseñas no coinciden',
  path: ['confirmPassword'],
});

type UserFormData = z.infer<typeof userSchema>;


export function UserFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: roles = [] } = useRoles();
  const roleOptions = roles.map(r => ({ value: r.name, label: r.name }));

  const { data: user, isLoading: userLoading } = useQuery({
    queryKey: ['user', id],
    queryFn: async () => {
      if (!isEdit) return null;
      const response = await api.get<User>(`${ENDPOINTS.USERS}/${id}`);
      return response.data;
    },
    enabled: isEdit,
  });

  const { register, handleSubmit, formState: { errors }, watch } = useForm<UserFormData>({
    resolver: zodResolver(userSchema),
    defaultValues: user ? {
      username: user.username,
      email: user.email,
      firstName: user.firstName,
      lastName: user.lastName,
       phone: user.phone,
       sex: user.sex || '',
       role: user.role as UserFormData['role'],
      enabled: user.enabled,
      password: '',
      confirmPassword: '',
    } : {
      username: '',
      email: '',
      firstName: '',
      lastName: '',
       phone: '',
       sex: '',
       role: 'RECEPCIONISTA',
      enabled: true,
      password: '',
      confirmPassword: '',
    },
  });

  const createMutation = useMutation({
    mutationFn: (data: UserFormData) => api.post<User>(ENDPOINTS.USERS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      toast.success('Usuario creado correctamente');
      navigate('/users');
    },
    onError: () => {
      toast.error('Error al crear el usuario');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: UserFormData) => api.put<User>(`${ENDPOINTS.USERS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      toast.success('Usuario actualizado correctamente');
      navigate('/users');
    },
    onError: () => {
      toast.error('Error al actualizar el usuario');
    },
  });

  const onSubmit = (data: UserFormData) => {
    const submitData = { ...data };
    if (!submitData.password) {
      delete (submitData as Partial<UserFormData>).password;
      delete (submitData as Partial<UserFormData>).confirmPassword;
    }
    if (isEdit) {
      updateMutation.mutate(submitData);
    } else {
      createMutation.mutate(submitData);
    }
  };

  if (isEdit && userLoading) {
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
          {isEdit ? 'Editar Usuario' : 'Nuevo Usuario'}
        </h1>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card className="lg:col-span-2">
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-900">
              Información del Usuario
            </h2>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <Input
                  label="Usuario"
                  placeholder="Nombre de usuario"
                  {...register('username')}
                  error={errors.username?.message}
                />

                <Input
                  label="Email"
                  type="email"
                  placeholder="usuario@ejemplo.com"
                  {...register('email')}
                  error={errors.email?.message}
                />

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
                  label="Teléfono"
                  placeholder="555-0000"
                  {...register('phone')}
                  error={errors.phone?.message}
                />

                <FormField label="Sexo" error={errors.sex?.message}>
                  <Select
                    options={[
                      { value: '', label: 'Seleccionar...' },
                      { value: 'Masculino', label: 'Masculino' },
                      { value: 'Femenino', label: 'Femenino' },
                    ]}
                    {...register('sex')}
                    error={errors.sex?.message}
                  />
                </FormField>

                <FormField label="Rol" error={errors.role?.message}>
                  <Select
                    options={roleOptions}
                    {...register('role')}
                    error={errors.role?.message}
                  />
                </FormField>
              </div>

              <div className="border-t border-gray-200 pt-6">
                <h3 className="text-md font-semibold text-gray-900 mb-4">
                  {isEdit ? 'Cambiar Contraseña (dejar vacío para mantener)' : 'Contraseña'}
                </h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <Input
                    label="Contraseña"
                    type="password"
                    placeholder={isEdit ? 'Nueva contraseña' : 'Contraseña'}
                    {...register('password')}
                    error={errors.password?.message}
                  />

                  <Input
                    label="Confirmar Contraseña"
                    type="password"
                    placeholder="Repetir contraseña"
                    {...register('confirmPassword')}
                    error={errors.confirmPassword?.message}
                  />
                </div>
              </div>

              {isEdit && (
                <div className="flex items-center gap-3 pt-4">
                  <input
                    type="checkbox"
                    id="enabled"
                    className="w-4 h-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                    {...register('enabled')}
                  />
                  <label htmlFor="enabled" className="text-sm font-medium text-gray-700">
                    Usuario habilitado
                  </label>
                </div>
              )}

              <div className="flex justify-end gap-3 pt-4">
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => navigate('/users')}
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
                    : isEdit ? 'Actualizar Usuario' : 'Crear Usuario'
                  }
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>

        <div className="space-y-6">
          <Card>
            <CardHeader>
              <h3 className="text-lg font-semibold text-gray-900">Roles</h3>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="p-3 bg-yellow-50 rounded-lg border border-yellow-100">
                <p className="font-medium text-yellow-800">Administrador</p>
                <p className="text-xs text-yellow-600 mt-1">Acceso completo a todas las funcionalidades</p>
              </div>
              <div className="p-3 bg-green-50 rounded-lg border border-green-100">
                <p className="font-medium text-green-800">Veterinario</p>
                <p className="text-xs text-green-600 mt-1">Gestión de mascotas, citas e historial médico</p>
              </div>
              <div className="p-3 bg-blue-50 rounded-lg border border-blue-100">
                <p className="font-medium text-blue-800">Recepcionista</p>
                <p className="text-xs text-blue-600 mt-1">Gestión de citas, facturación y caja</p>
              </div>
              <div className="p-3 bg-gray-50 rounded-lg border border-gray-200">
                <p className="font-medium text-gray-800">Inventario</p>
                <p className="text-xs text-gray-600 mt-1">Gestión de productos e inventario</p>
              </div>
            </CardContent>
          </Card>

          {isEdit && user && (
            <Card>
              <CardHeader>
                <h3 className="text-lg font-semibold text-gray-900">Información</h3>
              </CardHeader>
              <CardContent className="space-y-2">
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Creado:</span>
                  <span className="text-gray-900">
                    {new Date(user.createdAt).toLocaleDateString()}
                  </span>
                </div>
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">Actualizado:</span>
                  <span className="text-gray-900">
                    {new Date(user.updatedAt).toLocaleDateString()}
                  </span>
                </div>
              </CardContent>
            </Card>
          )}
        </div>
      </div>
    </div>
  );
}
