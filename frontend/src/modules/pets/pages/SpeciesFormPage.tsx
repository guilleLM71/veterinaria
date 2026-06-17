import { useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import toast from 'react-hot-toast';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Species } from '@/core/types';

const schema = z.object({
  name: z.string().min(1, 'Nombre es requerido'),
  description: z.string().optional(),
});

type FormData = z.infer<typeof schema>;

export function SpeciesFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();
  const isEditing = Boolean(id);

  const { register, handleSubmit, reset, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  const { data: species } = useQuery({
    queryKey: ['species', id],
    queryFn: async () => {
      const response = await api.get<Species>(`${ENDPOINTS.SPECIES}/${id}`);
      return response.data;
    },
    enabled: isEditing,
  });

  useEffect(() => {
    if (species) reset({ name: species.name, description: species.description });
  }, [species, reset]);

  const mutation = useMutation({
    mutationFn: (data: FormData) =>
      isEditing ? api.put(`${ENDPOINTS.SPECIES}/${id}`, data) : api.post(ENDPOINTS.SPECIES, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['species'] });
      toast.success(isEditing ? 'Especie actualizada' : 'Especie creada');
      navigate('/pets/species');
    },
    onError: () => toast.error('Error al guardar'),
  });

  return (
    <div className="max-w-lg mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">{isEditing ? 'Editar Especie' : 'Nueva Especie'}</h1>
      <Card>
        <CardContent className="p-6">
          <form onSubmit={handleSubmit((data) => mutation.mutate(data))} className="space-y-4">
            <Input label="Nombre" {...register('name')} error={errors.name?.message} placeholder="Ej: Perro, Gato" />
            <Input label="Descripción" {...register('description')} placeholder="Descripción opcional" />
            <div className="flex justify-end gap-3 pt-4">
              <Button variant="secondary" type="button" onClick={() => navigate('/pets/species')}>Cancelar</Button>
              <Button type="submit" disabled={mutation.isPending}>
                {mutation.isPending ? 'Guardando...' : 'Guardar'}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
