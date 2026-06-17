import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Plus, Edit, Trash2 } from 'lucide-react';
import { Card, CardContent } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Breed, Species } from '@/core/types';
import toast from 'react-hot-toast';

export function BreedListPage() {
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selected, setSelected] = useState<Breed | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: breeds, isLoading } = useQuery({
    queryKey: ['breeds'],
    queryFn: async () => {
      const response = await api.get<Breed[]>(ENDPOINTS.BREEDS);
      return response.data;
    },
  });

  const { data: species } = useQuery({
    queryKey: ['species'],
    queryFn: async () => {
      const response = await api.get<Species[]>(ENDPOINTS.SPECIES);
      return response.data;
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.BREEDS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['breeds'] });
      toast.success('Raza eliminada correctamente');
      setDeleteModalOpen(false);
      setSelected(null);
    },
    onError: () => toast.error('Error al eliminar la raza'),
  });

  const handleDelete = (item: Breed) => {
    setSelected(item);
    setDeleteModalOpen(true);
  };

  const getSpeciesName = (id: number) => species?.find((s) => s.id === id)?.name || '-';

  if (isLoading) return <div className="flex items-center justify-center h-full">Cargando...</div>;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Razas</h1>
          <p className="text-sm text-gray-500">Catálogo de razas por especie</p>
        </div>
        <Link to="/pets/breeds/new">
          <Button className="flex items-center gap-2"><Plus className="w-4 h-4" />Nueva Raza</Button>
        </Link>
      </div>
      <Card>
        <CardContent className="p-0">
          <Table headers={['Nombre', 'Especie', 'Acciones']}>
            {breeds && breeds.length > 0 ? breeds.map((item) => (
              <tr key={item.id} className="hover:bg-gray-50">
                <td className="px-4 py-3 font-medium text-gray-900">{item.name}</td>
                <td className="px-4 py-3"><Badge variant="info">{getSpeciesName(item.speciesId)}</Badge></td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <Link to={`/pets/breeds/${item.id}/edit`} className="p-1 text-gray-500 hover:text-indigo-600">
                      <Edit className="w-4 h-4" />
                    </Link>
                    <button onClick={() => handleDelete(item)} className="p-1 text-gray-500 hover:text-red-600">
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </td>
              </tr>
            )) : (
              <tr><td colSpan={3} className="px-4 py-8 text-center text-gray-500">No hay razas registradas</td></tr>
            )}
          </Table>
        </CardContent>
      </Card>
      <Modal isOpen={deleteModalOpen} onClose={() => setDeleteModalOpen(false)} title="Eliminar Raza">
        <div className="space-y-4">
          <p className="text-gray-600">¿Eliminar la raza <strong>{selected?.name}</strong>?</p>
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setDeleteModalOpen(false)}>Cancelar</Button>
            <Button variant="danger" onClick={() => selected && deleteMutation.mutate(selected.id)} disabled={deleteMutation.isPending}>
              {deleteMutation.isPending ? 'Eliminando...' : 'Eliminar'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
