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
import { Pet } from '@/core/types';
import { useSpecies } from '@/core/hooks/useSpecies';
import { useBreeds } from '@/core/hooks/useBreeds';
import { useOwners } from '@/core/hooks/useOwners';

const petSchema = z.object({
  name: z.string().min(1, 'El nombre es requerido'),
  speciesId: z.coerce.number().min(1, 'La especie es requerida'),
  breedId: z.coerce.number().min(1, 'La raza es requerida'),
  birthDate: z.string().min(1, 'La fecha de nacimiento es requerida'),
  weight: z.coerce.number().min(0, 'El peso debe ser positivo'),
  sex: z.string().min(1, 'El sexo es requerido'),
  sterilized: z.boolean().default(false),
  ownerId: z.coerce.number().min(1, 'El dueño es requerido'),
});

type PetFormData = z.infer<typeof petSchema>;

export function PetFormPage() {
  const { id } = useParams();
  const isEdit = !!id;
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();
  const { data: speciesList } = useSpecies();
  const { data: owners } = useOwners();

  const { data: pet, isLoading: petLoading } = useQuery({
    queryKey: ['pet', id],
    queryFn: async () => {
      if (!isEdit) return null;
      const response = await api.get<Pet>(`${ENDPOINTS.PETS}/${id}`);
      return response.data;
    },
    enabled: isEdit,
  });

  const { register, handleSubmit, watch, formState: { errors }, reset } = useForm<PetFormData>({
    resolver: zodResolver(petSchema),
    defaultValues: pet ? {
      name: pet.name,
      speciesId: pet.speciesId,
      breedId: pet.breedId,
      birthDate: pet.birthDate,
      weight: pet.weight,
      sex: pet.sex,
      sterilized: pet.sterilized,
      ownerId: pet.ownerId,
    } : {
      name: '',
      speciesId: 0,
      breedId: 0,
      birthDate: '',
      weight: 0,
      sex: '',
      sterilized: false,
      ownerId: 0,
    },
  });

  const speciesId = watch('speciesId');
  const { data: breeds } = useBreeds(speciesId ? Number(speciesId) : undefined);

  useEffect(() => {
    if (pet) {
      reset({
        name: pet.name,
        speciesId: pet.speciesId,
        breedId: pet.breedId,
        birthDate: pet.birthDate,
        weight: pet.weight,
        sex: pet.sex,
        sterilized: pet.sterilized,
        ownerId: pet.ownerId,
      });
    }
  }, [pet, reset]);

  const speciesOptions = (speciesList ?? []).map((s) => ({
    value: String(s.id),
    label: s.name,
  }));

  const breedOptions = (breeds ?? []).map((b) => ({
    value: String(b.id),
    label: b.name,
  }));

  const ownerOptions = (owners ?? []).map((o) => ({
    value: String(o.id),
    label: `${o.firstName} ${o.lastName}`,
  }));

  const sexOptions = [
    { value: 'Macho', label: 'Macho' },
    { value: 'Hembra', label: 'Hembra' },
  ];

  const createMutation = useMutation({
    mutationFn: (data: PetFormData) => api.post<Pet>(ENDPOINTS.PETS, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pets'] });
      toast.success('Mascota creada correctamente');
      navigate('/pets');
    },
    onError: () => {
      toast.error('Error al crear la mascota');
    },
  });

  const updateMutation = useMutation({
    mutationFn: (data: PetFormData) => api.put<Pet>(`${ENDPOINTS.PETS}/${id}`, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pets'] });
      toast.success('Mascota actualizada correctamente');
      navigate('/pets');
    },
    onError: () => {
      toast.error('Error al actualizar la mascota');
    },
  });

  const onSubmit = (data: PetFormData) => {
    if (isEdit) {
      updateMutation.mutate(data);
    } else {
      createMutation.mutate(data);
    }
  };

  if (isEdit && petLoading) {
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
          {isEdit ? 'Editar Mascota' : 'Nueva Mascota'}
        </h1>
      </div>

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">
            Información de la Mascota
          </h2>
        </CardHeader>
        <CardContent>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <Input
                label="Nombre"
                placeholder="Nombre de la mascota"
                {...register('name')}
                error={errors.name?.message}
              />

              <FormField label="Dueño" error={errors.ownerId?.message}>
                <Select
                  options={ownerOptions}
                  {...register('ownerId')}
                  error={errors.ownerId?.message}
                />
              </FormField>

              <FormField label="Especie" error={errors.speciesId?.message}>
                <Select
                  options={speciesOptions}
                  {...register('speciesId')}
                  error={errors.speciesId?.message}
                />
              </FormField>

              <FormField label="Raza" error={errors.breedId?.message}>
                <Select
                  options={breedOptions}
                  {...register('breedId')}
                  error={errors.breedId?.message}
                />
              </FormField>

              <Input
                label="Fecha de Nacimiento"
                type="date"
                {...register('birthDate')}
                error={errors.birthDate?.message}
              />

              <Input
                label="Peso (kg)"
                type="number"
                step="0.1"
                placeholder="0.0"
                {...register('weight')}
                error={errors.weight?.message}
              />

              <FormField label="Sexo" error={errors.sex?.message}>
                <Select
                  options={sexOptions}
                  {...register('sex')}
                  error={errors.sex?.message}
                />
              </FormField>

              <div className="flex items-center gap-3 pt-6">
                <input
                  type="checkbox"
                  id="sterilized"
                  className="w-4 h-4 rounded border-gray-300 text-indigo-600 focus:ring-indigo-500"
                  {...register('sterilized')}
                />
                <label htmlFor="sterilized" className="text-sm font-medium text-gray-700">
                  Esterilizado/a
                </label>
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-4">
              <Button
                type="button"
                variant="secondary"
                onClick={() => navigate('/pets')}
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
                  : isEdit ? 'Actualizar' : 'Crear Mascota'
                }
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}

