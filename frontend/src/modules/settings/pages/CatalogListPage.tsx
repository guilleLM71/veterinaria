import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Plus, Edit, Trash2 } from 'lucide-react';
import { Card, CardContent } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { useApi } from '@/core/hooks/useApi';
import { Catalog, useCatalogs } from '@/core/hooks/useCatalogs';
import toast from 'react-hot-toast';
import { ENDPOINTS } from '@/core/api/endpoints';

export function CatalogListPage() {
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedCatalog, setSelectedCatalog] = useState<Catalog | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: catalogs, isLoading } = useCatalogs();

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.CATALOGS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['catalogs'] });
      toast.success('Catálogo eliminado correctamente');
      setDeleteModalOpen(false);
      setSelectedCatalog(null);
    },
    onError: () => {
      toast.error('Error al eliminar el catálogo');
    },
  });

  const handleDelete = (catalog: Catalog) => {
    setSelectedCatalog(catalog);
    setDeleteModalOpen(true);
  };

  const confirmDelete = () => {
    if (selectedCatalog) {
      deleteMutation.mutate(selectedCatalog.id);
    }
  };

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Catálogos</h1>
        <Link to="/settings/catalogs/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nuevo Catálogo
          </Button>
        </Link>
      </div>

      <Card>
        <Table headers={['Tipo', 'Código', 'Etiqueta', 'Estado', 'Acciones']}>
          {catalogs && catalogs.length > 0 ? (
            catalogs.map((catalog) => (
              <tr key={catalog.id} className="hover:bg-gray-50">
                <td className="px-4 py-3 font-medium text-gray-900">{catalog.type}</td>
                <td className="px-4 py-3 text-gray-600">{catalog.code}</td>
                <td className="px-4 py-3 text-gray-600">{catalog.label}</td>
                <td className="px-4 py-3">
                  <Badge variant={catalog.active ? 'success' : 'default'}>
                    {catalog.active ? 'Activo' : 'Inactivo'}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => navigate(`/settings/catalogs/${catalog.id}/edit`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(catalog)}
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
                No se encontraron catálogos
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Catálogo"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Está seguro que desea eliminar el catálogo <strong>{selectedCatalog?.label}</strong> ({selectedCatalog?.type})?
            Esta acción no se puede deshacer.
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
