import { useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import toast from 'react-hot-toast';
import { Card, CardContent } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Breed, Species } from '@/core/types';

const schema = z.object({
  name: z.string().min(1, 'Nombre es requerido'),
  speciesId: z.string().min(1, 'Seleccione una especie'),
});

type FormData = z.infer<typeof schema>;

export function BreedFormPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();
  const isEditing = Boolean(id);

  const { register, handleSubmit, reset, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  });

  const { data: breed } = useQuery({
    queryKey: ['breeds', id],
    queryFn: async () => {
      const response = await api.get<Breed>(`${ENDPOINTS.BREEDS}/${id}`);
      return response.data;
    },
    enabled: isEditing,
  });

  const { data: species } = useQuery({
    queryKey: ['species'],
    queryFn: async () => {
      const response = await api.get<Species[]>(ENDPOINTS.SPECIES);
      return response.data;
    },
  });

  useEffect(() => {
    if (breed) reset({ name: breed.name, speciesId: String(breed.speciesId) });
  }, [breed, reset]);

  const mutation = useMutation({
    mutationFn: (data: FormData) => {
      const payload = { name: data.name, speciesId: parseInt(data.speciesId) };
      return isEditing ? api.put(`${ENDPOINTS.BREEDS}/${id}`, payload) : api.post(ENDPOINTS.BREEDS, payload);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['breeds'] });
      toast.success(isEditing ? 'Raza actualizada' : 'Raza creada');
      navigate('/pets/breeds');
    },
    onError: () => toast.error('Error al guardar'),
  });

  const speciesOptions = (species || []).map((s) => ({ value: String(s.id), label: s.name }));

  return (
    <div className="max-w-lg mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">{isEditing ? 'Editar Raza' : 'Nueva Raza'}</h1>
      <Card>
        <CardContent className="p-6">
          <form onSubmit={handleSubmit((data) => mutation.mutate(data))} className="space-y-4">
            <Input label="Nombre" {...register('name')} error={errors.name?.message} placeholder="Ej: Labrador, Persa" />
            <Select label="Especie" {...register('speciesId')} error={errors.speciesId?.message} options={speciesOptions} />
            <div className="flex justify-end gap-3 pt-4">
              <Button variant="secondary" type="button" onClick={() => navigate('/pets/breeds')}>Cancelar</Button>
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
