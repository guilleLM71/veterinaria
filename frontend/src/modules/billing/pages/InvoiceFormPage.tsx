import { useForm, useFieldArray } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Save, Plus, Trash2 } from 'lucide-react';
import toast from 'react-hot-toast';
import { useState } from 'react';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Select } from '@/shared/ui/Select';
import { FormField } from '@/shared/forms/FormField';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { useOwners } from '@/core/hooks/useOwners';
import { useAppointments } from '@/core/hooks/useAppointments';
import { useProducts } from '@/core/hooks/useProducts';
import { useCatalogs } from '@/core/hooks/useCatalogs';

const invoiceItemSchema = z.object({
  productId: z.coerce.number().optional(),
  serviceName: z.string().min(1, 'El concepto es requerido'),
  quantity: z.coerce.number().min(1, 'La cantidad debe ser al menos 1'),
  unitPrice: z.coerce.number().min(0, 'El precio debe ser positivo'),
});

const PAYMENT_METHODS = [
  { value: 'QR', label: 'QR' },
  { value: 'TARJETA', label: 'Tarjeta' },
  { value: 'OTROS', label: 'Otros' },
] as const;

const invoiceSchema = z.object({
  clientId: z.coerce.number().min(1, 'El cliente es requerido'),
  appointmentId: z.coerce.number().optional(),
  items: z.array(invoiceItemSchema).min(1, 'Debe agregar al menos un item'),
  paymentMethod: z.string().optional(),
  notes: z.string().optional(),
});

type InvoiceFormData = z.infer<typeof invoiceSchema>;


export function InvoiceFormPage() {
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();
  const [showSuggestions, setShowSuggestions] = useState<number | null>(null);

  const { data: clients = [] } = useOwners();
  const { data: appointments = [] } = useAppointments();
  const { data: products = [] } = useProducts();
  const { data: services = [] } = useCatalogs('SERVICE');

  const clientOptions = clients.map(c => ({ value: String(c.id), label: `${c.firstName} ${c.lastName}` }));
  const appointmentOptions = [
    { value: '', label: 'Sin cita asociada' },
    ...appointments.map(a => ({ value: String(a.id), label: `Cita #${a.id} - ${a.appointmentDate}` }))
  ];
  const paymentMethodOptions = [...PAYMENT_METHODS];
  const productOptions = [
    { value: '', label: 'Servicio / Concepto manual' },
    ...products.map(p => ({ value: String(p.id), label: `${p.name} - $${p.price.toFixed(2)}` }))
  ];
  const serviceSuggestions = services.map(s => s.label);

  const { register, handleSubmit, formState: { errors }, control, watch, setValue } = useForm<InvoiceFormData>({
    resolver: zodResolver(invoiceSchema),
    defaultValues: {
      clientId: 0,
      appointmentId: 0,
      items: [{ serviceName: '', quantity: 1, unitPrice: 0 }],
      paymentMethod: 'QR',
      notes: '',
    },
  });

  const { fields, append, remove } = useFieldArray({
    control,
    name: 'items',
  });

  const items = watch('items');
  const subtotal = items.reduce((sum, item) => sum + (item.quantity * item.unitPrice), 0);
  const tax = subtotal * 0.16;
  const total = subtotal + tax;

  const createMutation = useMutation({
    mutationFn: (data: InvoiceFormData) => api.post(ENDPOINTS.INVOICES, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['invoices'] });
      toast.success('Factura creada correctamente');
      navigate('/invoices');
    },
    onError: () => {
      toast.error('Error al crear la factura');
    },
  });

  const onSubmit = (data: InvoiceFormData) => {
    const selectedClient = clients.find(c => c.id === data.clientId);
    const payload = {
      clientId: data.clientId,
      clientName: selectedClient ? `${selectedClient.firstName} ${selectedClient.lastName}` : '',
      appointmentId: data.appointmentId || null,
      paymentMethod: data.paymentMethod || 'OTROS',
      details: data.items.map(item => ({
        productId: item.productId || null,
        description: item.serviceName,
        quantity: item.quantity,
        unitPrice: item.unitPrice,
      })),
    };
    createMutation.mutate(payload);
  };

  const handleProductSelect = (index: number, productId: string) => {
    if (productId) {
      const selectedProduct = productOptions.find(p => p.value === productId);
      if (selectedProduct) {
        const priceMatch = selectedProduct.label.match(/-\s*\$([\d.]+)/);
        const price = priceMatch ? parseFloat(priceMatch[1]) : 0;
        setValue(`items.${index}.serviceName`, selectedProduct.label.split(' - ')[0]);
        setValue(`items.${index}.unitPrice`, price);
      }
    }
  };

  const applySuggestion = (index: number, suggestion: string) => {
    setValue(`items.${index}.serviceName`, suggestion);
    setShowSuggestions(null);
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button
          onClick={() => navigate(-1)}
          className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
        >
          <ArrowLeft className="w-5 h-5 text-gray-600" />
        </button>
        <h1 className="text-2xl font-bold text-gray-900">Nueva Factura</h1>
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-6">
            <Card>
              <CardHeader>
                <h2 className="text-lg font-semibold text-gray-900">Información General</h2>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <FormField label="Cliente" error={errors.clientId?.message}>
                    <Select
                      options={clientOptions}
                      {...register('clientId')}
                      error={errors.clientId?.message}
                    />
                  </FormField>

                  <FormField label="Cita Asociada">
                    <Select
                      options={appointmentOptions}
                      {...register('appointmentId')}
                    />
                  </FormField>

                  <FormField label="Método de Pago">
                    <Select
                      options={paymentMethodOptions}
                      {...register('paymentMethod')}
                    />
                  </FormField>
                </div>

                <div className="mt-4">
                  <div className="space-y-1">
                    <label className="block text-sm font-medium text-gray-700">Notas</label>
                    <textarea
                      {...register('notes')}
                      rows={2}
                      className="block w-full rounded-lg border border-gray-300 px-3 py-2 text-sm shadow-sm transition-colors focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                      placeholder="Notas adicionales..."
                    />
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <h2 className="text-lg font-semibold text-gray-900">Items de la Factura</h2>
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={() => append({ serviceName: '', quantity: 1, unitPrice: 0 })}
                  className="flex items-center gap-1"
                >
                  <Plus className="w-4 h-4" />
                  Agregar Item
                </Button>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {fields.map((field, index) => (
                    <div key={field.id} className="p-4 bg-gray-50 rounded-lg">
                      <div className="grid grid-cols-12 gap-3">
                        <div className="col-span-3">
                          <FormField label="Producto">
                            <Select
                              options={productOptions}
                              onChange={(e) => handleProductSelect(index, e.target.value)}
                            />
                          </FormField>
                        </div>
                        <div className="col-span-4">
                          <div className="relative">
                            <Input
                              label="Concepto"
                              placeholder="Descripción del servicio o producto"
                              {...register(`items.${index}.serviceName`)}
                              error={errors.items?.[index]?.serviceName?.message}
                              onFocus={() => setShowSuggestions(index)}
                            />
                            {showSuggestions === index && (
                              <div className="absolute z-10 w-full mt-1 bg-white border border-gray-200 rounded-lg shadow-lg">
                                {serviceSuggestions.map((s) => (
                                  <button
                                    key={s}
                                    type="button"
                                    onClick={() => applySuggestion(index, s)}
                                    className="w-full text-left px-3 py-2 text-sm hover:bg-indigo-50 first:rounded-t-lg last:rounded-b-lg"
                                  >
                                    {s}
                                  </button>
                                ))}
                              </div>
                            )}
                          </div>
                        </div>
                        <div className="col-span-2">
                          <Input
                            label="Cantidad"
                            type="number"
                            min="1"
                            {...register(`items.${index}.quantity`)}
                            error={errors.items?.[index]?.quantity?.message}
                          />
                        </div>
                        <div className="col-span-2">
                          <Input
                            label="Precio Unit."
                            type="number"
                            step="0.01"
                            min="0"
                            {...register(`items.${index}.unitPrice`)}
                            error={errors.items?.[index]?.unitPrice?.message}
                          />
                        </div>
                        <div className="col-span-1 flex items-end justify-center pb-1">
                          {fields.length > 1 && (
                            <button
                              type="button"
                              onClick={() => remove(index)}
                              className="p-2 text-red-500 hover:bg-red-50 rounded-lg transition-colors"
                            >
                              <Trash2 className="w-4 h-4" />
                            </button>
                          )}
                        </div>
                      </div>
                      <div className="text-right mt-2 text-sm text-gray-600">
                        Subtotal: <span className="font-medium">${(items[index]?.quantity * items[index]?.unitPrice).toFixed(2)}</span>
                      </div>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          </div>

          <div className="lg:col-span-1">
            <Card>
              <CardHeader>
                <h2 className="text-lg font-semibold text-gray-900">Resumen</h2>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex justify-between text-gray-600">
                  <span>Subtotal:</span>
                  <span className="font-medium">${subtotal.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-gray-600">
                  <span>Impuesto (16%):</span>
                  <span className="font-medium">${tax.toFixed(2)}</span>
                </div>
                <div className="border-t border-gray-200 pt-4">
                  <div className="flex justify-between text-lg font-bold text-gray-900">
                    <span>Total:</span>
                    <span className="text-indigo-600">${total.toFixed(2)}</span>
                  </div>
                </div>

                <div className="pt-6 space-y-3">
                  <Button
                    type="submit"
                    className="w-full flex items-center justify-center gap-2"
                    disabled={createMutation.isPending}
                  >
                    <Save className="w-4 h-4" />
                    {createMutation.isPending ? 'Guardando...' : 'Crear Factura'}
                  </Button>
                  <Button
                    type="button"
                    variant="secondary"
                    className="w-full"
                    onClick={() => navigate('/invoices')}
                  >
                    Cancelar
                  </Button>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      </form>
    </div>
  );
}
