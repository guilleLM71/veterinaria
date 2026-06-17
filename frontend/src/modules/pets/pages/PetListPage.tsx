import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Plus, Search, Edit, Trash2, Eye, Filter } from 'lucide-react';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Pet } from '@/core/types';
import toast from 'react-hot-toast';

export function PetListPage() {
  const [search, setSearch] = useState('');
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedPet, setSelectedPet] = useState<Pet | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: pets, isLoading } = useQuery({
    queryKey: ['pets', search],
    queryFn: async () => {
      const response = await api.get<Pet[]>(ENDPOINTS.PETS, { params: { search } });
      return response.data;
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.PETS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pets'] });
      toast.success('Mascota eliminada correctamente');
      setDeleteModalOpen(false);
      setSelectedPet(null);
    },
    onError: () => {
      toast.error('Error al eliminar la mascota');
    },
  });

  const handleDelete = (pet: Pet) => {
    setSelectedPet(pet);
    setDeleteModalOpen(true);
  };

  const confirmDelete = () => {
    if (selectedPet) {
      deleteMutation.mutate(selectedPet.id);
    }
  };

  const filteredPets = pets?.filter((pet) =>
    pet.name.toLowerCase().includes(search.toLowerCase()) ||
    pet.ownerName.toLowerCase().includes(search.toLowerCase()) ||
    pet.speciesName.toLowerCase().includes(search.toLowerCase())
  );

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Mascotas</h1>
        <Link to="/pets/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nueva Mascota
          </Button>
        </Link>
      </div>

      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                <Input
                  placeholder="Buscar por nombre, dueño o especie..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <Button variant="secondary" className="flex items-center gap-2">
              <Filter className="w-4 h-4" />
              Filtros
            </Button>
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Nombre', 'Especie', 'Raza', 'Dueño', 'Sexo', 'Estado', 'Acciones']}>
          {filteredPets && filteredPets.length > 0 ? (
            filteredPets.map((pet) => (
              <tr key={pet.id} className="hover:bg-gray-50">
                <td className="px-4 py-3">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center">
                      <span className="text-indigo-600 font-medium">{pet.name[0]}</span>
                    </div>
                    <span className="font-medium text-gray-900">{pet.name}</span>
                  </div>
                </td>
                <td className="px-4 py-3 text-gray-600">{pet.speciesName}</td>
                <td className="px-4 py-3 text-gray-600">{pet.breedName}</td>
                <td className="px-4 py-3 text-gray-600">{pet.ownerName}</td>
                <td className="px-4 py-3 text-gray-600">{pet.sex}</td>
                <td className="px-4 py-3">
                  <Badge variant={pet.sterilized ? 'success' : 'info'}>
                    {pet.sterilized ? 'Esterilizado' : 'Sin esterilizar'}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => navigate(`/pets/${pet.id}`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Eye className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => navigate(`/pets/${pet.id}/edit`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(pet)}
                      className="p-1 text-gray-500 hover:text-red-600 transition-colors"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </td>
              </tr>
            ))
          ) : (
            <tr>
              <td colSpan={7} className="px-4 py-8 text-center text-gray-500">
                No se encontraron mascotas
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Mascota"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Está seguro que desea eliminar a <strong>{selectedPet?.name}</strong>? Esta acción no se puede deshacer.
          </p>
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setDeleteModalOpen(false)}>
              Cancelar
            </Button>
            <Button variant="danger" onClick={confirmDelete} disabled={deleteMutation.isPending}>
              {deleteMutation.isPending ? 'Eliminando...' : 'Eliminar'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
