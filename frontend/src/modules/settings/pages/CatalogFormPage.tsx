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
import { Catalog, useCatalogs } from '@/core/hooks/useCatalogs';

const catalogSchema = z.object({
  type: z.string().min(1, 'El tipo es requerido'),
  code: z.string().min(1, 'El código es requerido'),
  label: z.string().min(1, 'La etiqueta es requerida'),
  active: z.boolean().default(true),
});

type CatalogFormData = z.infer<typeof catalogSchema>;

export function CatalogFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: catalogs, isLoading: catalogsLoading } = useCatalogs();
  const catalog = catalogs?.find(c => c.id === Number(id));

  const { register, handleSubmit, formState: { errors }, reset } = useForm<CatalogFormData>({
    resolver: zodResolver(catalogSchema),
    defaultValues: catalog ? {
      type: catalog.type,
      code: catalog.code,
      label: catalog.label,
      active: catalog.active,
    } : {
      type: '',
      code: '',
      label: '',
      active: true,
    },
  });

  useEffect(() => {
    if (catalog) {
      reset({
        type: catalog.type,
        code: catalog.code,
        label: catalog.label,
        active: catalog.active,
      });
    }
  }, [catalog, reset]);

  const createMutation = useMutation({
    mutationFn: (data: CatalogFormData) => api.post<Catalog>(ENDPOINTS.CATALOGS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['catalogs'] });
      toast.success('Catálogo creado correctamente');
      navigate('/settings/catalogs');
    },
    onError: () => {
      toast.error('Error al crear el catálogo');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: CatalogFormData) => api.put<Catalog>(`${ENDPOINTS.CATALOGS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['catalogs'] });
      toast.success('Catálogo actualizado correctamente');
      navigate('/settings/catalogs');
    },
    onError: () => {
      toast.error('Error al actualizar el catálogo');
    },
  });

  const onSubmit = (data: CatalogFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && catalogsLoading) {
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
          {isEdit ? 'Editar Catálogo' : 'Nuevo Catálogo'}
        </h1>
      </div>

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Información del Catálogo
          </h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <Input
                label="Tipo"
                placeholder="Ej. UNIT, SERVICE, PAYMENT_METHOD"
                {...register('type')}
                error={errors.type?.message}
              />
              <Input
                label="Código"
                placeholder="Ej. un, CASH, PENDING"
                {...register('code')}
                error={errors.code?.message}
              />
              <Input
                label="Etiqueta"
                placeholder="Nombre para mostrar al usuario"
                {...register('label')}
                error={errors.label?.message}
              />
              <div className="flex items-center gap-3 pt-6">
                <input
                  type="checkbox"
                  id="active"
                  className="w-4 h-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                  {...register('active')}
                />
                <label htmlFor="active" className="text-sm font-medium text-gray-700">
                  Activo
                </label>
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => navigate('/settings/catalogs')}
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
                  : isEdit ? 'Actualizar' : 'Crear Catálogo'
                }
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
