import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Save } from 'lucide-react';
import toast from 'react-hot-toast';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Supplier, useSuppliers } from '@/core/hooks/useSuppliers';

const supplierSchema = z.object({
  name: z.string().min(1, 'El nombre es requerido'),
  contactName: z.string().optional(),
  phone: z.string().optional(),
  email: z.string().email('Debe ser un email válido').optional().or(z.literal('')),
});

type SupplierFormData = z.infer<typeof supplierSchema>;

export function SupplierFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: suppliers, isLoading: suppliersLoading } = useSuppliers();
  const supplier = suppliers?.find(c => c.id === Number(id));

  const { register, handleSubmit, formState: { errors }, reset } = useForm<SupplierFormData>({
    resolver: zodResolver(supplierSchema),
    defaultValues: supplier ? {
      name: supplier.name,
      contactName: supplier.contactName,
    } : {
      name: '',
      contactName: '',
    },
  });

  useEffect(() => {
    if (supplier) {
      reset({
        name: supplier.name,
        contactName: supplier.contactName,
      });
    }
  }, [supplier, reset]);

  const createMutation = useMutation({
    mutationFn: (data: SupplierFormData) => api.post<Supplier>(ENDPOINTS.SUPPLIERS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['suppliers'] });
      toast.success('Proveedor creado correctamente');
      navigate('/inventory/suppliers');
    },
    onError: () => {
      toast.error('Error al crear el proveedor');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: SupplierFormData) => api.put<Supplier>(`${ENDPOINTS.SUPPLIERS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['suppliers'] });
      toast.success('Proveedor actualizado correctamente');
      navigate('/inventory/suppliers');
    },
    onError: () => {
      toast.error('Error al actualizar el proveedor');
    },
  });

  const onSubmit = (data: SupplierFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && suppliersLoading) {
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
          {isEdit ? 'Editar Proveedor' : 'Nuevo Proveedor'}
        </h1>
      </div>

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Información del Proveedor
          </h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <Input
                label="Nombre Empresa"
                placeholder="Ej. VetPharma"
                {...register('name')}
                error={errors.name?.message}
              />
              <Input
                label="Nombre Contacto"
                placeholder="Ej. Juan Pérez"
                {...register('contactName')}
                error={errors.contactName?.message}
              />
              <Input
                label="Teléfono"
                placeholder="Ej. 123456789"
                {...register('phone')}
                error={errors.phone?.message}
              />
              <Input
                label="Email"
                placeholder="Ej. juan@vetpharma.com"
                {...register('email')}
                error={errors.email?.message}
              />
            </div>

            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => navigate('/inventory/suppliers')}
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
                  : isEdit ? 'Actualizar' : 'Crear Proveedor'
                }
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
