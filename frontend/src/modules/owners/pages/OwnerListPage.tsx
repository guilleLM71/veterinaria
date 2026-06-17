import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Plus, Search, Edit, Trash2 } from 'lucide-react';
import { Card, CardContent } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Modal } from '@/shared/ui/Modal';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { User } from '@/core/types';
import toast from 'react-hot-toast';
import { format } from 'date-fns';



export function OwnerListPage() {
  const [search, setSearch] = useState('');
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedOwner, setSelectedOwner] = useState<User | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();

  const { data: owners, isLoading } = useQuery({
    queryKey: ['owners', search],
    queryFn: async () => {
      const response = await api.get<User[]>(ENDPOINTS.USERS);
      return response.data.filter((u) => u.role === 'CLIENTE');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.USERS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['owners'] });
      toast.success('Propietario eliminado correctamente');
      setDeleteModalOpen(false);
      setSelectedOwner(null);
    },
    onError: () => toast.error('Error al eliminar el propietario'),
  });

  const handleDelete = (owner: User) => {
    setSelectedOwner(owner);
    setDeleteModalOpen(true);
  };

  const filteredOwners = owners?.filter((o) => {
    if (!search) return true;
    const q = search.toLowerCase();
    return (
      o.firstName.toLowerCase().includes(q) ||
      o.lastName.toLowerCase().includes(q) ||
      o.email.toLowerCase().includes(q) ||
      o.phone?.toLowerCase().includes(q)
    );
  });

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Propietarios</h1>
          <p className="text-sm text-gray-500">Gestión de dueños de mascotas</p>
        </div>
        <Link to="/owners/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nuevo Propietario
          </Button>
        </Link>
      </div>

      <Card>
        <CardContent className="p-4">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
            <Input
              placeholder="Buscar por nombre, email o teléfono..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="pl-10"
            />
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Nombre Completo', 'Email', 'Teléfono', 'Registrado', 'Acciones']}>
          {filteredOwners && filteredOwners.length > 0 ? (
            filteredOwners.map((owner) => (
              <tr key={owner.id} className="hover:bg-gray-50">
                <td className="px-4 py-3">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center">
                      <span className="text-xs font-medium text-indigo-600">
                        {owner.firstName[0]}{owner.lastName[0]}
                      </span>
                    </div>
                    <span className="font-medium text-gray-900">
                      {owner.firstName} {owner.lastName}
                    </span>
                  </div>
                </td>
                <td className="px-4 py-3 text-gray-600">{owner.email}</td>
                <td className="px-4 py-3 text-gray-600">{owner.phone || '-'}</td>
                <td className="px-4 py-3 text-gray-500 text-sm">
                  {format(new Date(owner.createdAt), 'dd/MM/yyyy')}
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <Link
                      to={`/owners/${owner.id}/edit`}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </Link>
                    <button
                      onClick={() => handleDelete(owner)}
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
              <td colSpan={5} className="px-4 py-8 text-center text-gray-500">
                No se encontraron propietarios
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Propietario"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Eliminar al propietario <strong>{selectedOwner?.firstName} {selectedOwner?.lastName}</strong>?
            Esta acción no se puede deshacer.
          </p>
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setDeleteModalOpen(false)}>Cancelar</Button>
            <Button variant="danger" onClick={() => selectedOwner && deleteMutation.mutate(selectedOwner.id)} disabled={deleteMutation.isPending}>
              {deleteMutation.isPending ? 'Eliminando...' : 'Eliminar'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
