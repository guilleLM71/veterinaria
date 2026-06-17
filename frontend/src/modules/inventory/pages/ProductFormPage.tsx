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
import { Product } from '@/core/types';
import { useCategories } from '@/core/hooks/useCategories';
import { useSuppliers } from '@/core/hooks/useSuppliers';

const productSchema = z.object({
  name: z.string().min(1, 'El nombre es requerido'),
  description: z.string().optional(),
  categoryId: z.coerce.number().min(1, 'La categoría es requerida'),
  supplierId: z.coerce.number().optional(),
  price: z.coerce.number().min(0, 'El precio debe ser positivo'),
  cost: z.coerce.number().min(0, 'El costo debe ser positivo'),
  stock: z.coerce.number().min(0, 'El stock debe ser positivo'),
  minStock: z.coerce.number().min(0, 'El stock mínimo debe ser positivo'),
  unit: z.string().min(1, 'La unidad es requerida'),
  barcode: z.string().optional(),
  expirationDate: z.string().optional(),
  lotNumber: z.string().optional(),
  active: z.boolean().default(true),
});

type ProductFormData = z.infer<typeof productSchema>;


export function ProductFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: categories = [] } = useCategories();
  const { data: suppliers = [] } = useSuppliers();

  const categoryOptions = categories.map(c => ({ value: String(c.id), label: c.name }));
  const supplierOptions = suppliers.map(s => ({ value: String(s.id), label: s.name }));
  const unitOptions = [
    { value: 'un', label: 'Unidad' },
    { value: 'kg', label: 'Kilogramo' },
    { value: 'g', label: 'Gramo' },
    { value: 'lb', label: 'Libra' },
    { value: 'l', label: 'Litro' },
    { value: 'ml', label: 'Mililitro' },
    { value: 'caja', label: 'Caja' },
    { value: 'paq', label: 'Paquete' },
    { value: 'bot', label: 'Botella' },
    { value: 'tbl', label: 'Tableta' },
    { value: 'amp', label: 'Ampolleta' },
    { value: 'tubo', label: 'Tubo' },
    { value: 'm', label: 'Metro' },
    { value: 'cm', label: 'Centímetro' },
    { value: 'm2', label: 'Metro cuadrado' },
  ];

  const { data: product, isLoading: productLoading } = useQuery({
    queryKey: ['product', id],
    queryFn: async () => {
      if (!isEdit) return null;
      const response = await api.get<Product>(`${ENDPOINTS.PRODUCTS}/${id}`);
      return response.data;
    },
    enabled: isEdit,
  });

  const { register, handleSubmit, reset, formState: { errors } } = useForm<ProductFormData>({
    resolver: zodResolver(productSchema),
    defaultValues: {
      name: '',
      description: '',
      categoryId: 0,
      supplierId: 0,
      price: 0,
      cost: 0,
      stock: 0,
      minStock: 5,
      unit: 'un',
      barcode: '',
      expirationDate: '',
      lotNumber: '',
      active: true,
    },
  });

  useEffect(() => {
    if (product) {
      reset({
        name: product.name,
        description: product.description || '',
        categoryId: product.categoryId,
        supplierId: product.supplierId || 0,
        price: product.price,
        cost: product.cost,
        stock: product.stock,
        minStock: product.minStock,
        unit: product.unit,
        barcode: product.barcode || '',
        expirationDate: product.expirationDate || '',
        lotNumber: product.lotNumber || '',
        active: product.active,
      });
    }
  }, [product, reset]);

  const createMutation = useMutation({
    mutationFn: (data: ProductFormData) => api.post<Product>(ENDPOINTS.PRODUCTS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] });
      toast.success('Producto creado correctamente');
      navigate('/inventory');
    },
    onError: () => {
      toast.error('Error al crear el producto');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: ProductFormData) => api.put<Product>(`${ENDPOINTS.PRODUCTS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['products'] });
      toast.success('Producto actualizado correctamente');
      navigate('/inventory');
    },
    onError: () => {
      toast.error('Error al actualizar el producto');
    },
  });

  const onSubmit = (data: ProductFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && productLoading) {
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
          {isEdit ? 'Editar Producto' : 'Nuevo Producto'}
        </h1>
      </div>

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Información del Producto
          </h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="md:col-span-2">
                <Input
                  label="Nombre del Producto"
                  placeholder="Nombre del producto"
                  {...register('name')}
                  error={errors.name?.message}
                />
              </div>

              <div className="md:col-span-2">
                <div className="space-y-1">
                  <label className="block text-sm font-medium text-gray-700">Descripción</label>
                  <textarea
                    {...register('description')}
                    rows={3}
                    className="block w-full rounded-lg border border-gray-300 px-3 py-2 text-sm shadow-sm transition-colors focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                    placeholder="Descripción del producto..."
                  />
                </div>
              </div>

              <FormField label="Categoría" error={errors.categoryId?.message}>
                <Select
                  options={categoryOptions}
                  {...register('categoryId')}
                  error={errors.categoryId?.message}
                />
              </FormField>

              <FormField label="Proveedor" error={errors.supplierId?.message}>
                <Select
                  options={supplierOptions}
                  {...register('supplierId')}
                />
              </FormField>

              <Input
                label="Código de Barras"
                placeholder="Código de barras"
                {...register('barcode')}
              />

              <FormField label="Unidad de Medida" error={errors.unit?.message}>
                <Select
                  options={unitOptions}
                  {...register('unit')}
                  error={errors.unit?.message}
                />
              </FormField>

              <Input
                label="Costo ($)"
                type="number"
                step="0.01"
                placeholder="0.00"
                {...register('cost')}
                error={errors.cost?.message}
              />

              <Input
                label="Precio de Venta ($)"
                type="number"
                step="0.01"
                placeholder="0.00"
                {...register('price')}
                error={errors.price?.message}
              />

              <Input
                label="Stock Actual"
                type="number"
                placeholder="0"
                {...register('stock')}
                error={errors.stock?.message}
              />

              <Input
                label="Stock Mínimo"
                type="number"
                placeholder="0"
                {...register('minStock')}
                error={errors.minStock?.message}
              />

              <Input
                label="Fecha de Expiración"
                type="date"
                {...register('expirationDate')}
              />

              <Input
                label="Número de Lote"
                placeholder="Número de lote"
                {...register('lotNumber')}
              />
            </div>

            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => navigate('/inventory')}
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
                  : isEdit ? 'Actualizar' : 'Crear Producto'
                }
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}

