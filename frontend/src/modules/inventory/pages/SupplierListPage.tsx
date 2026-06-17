import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Plus, Edit, Trash2 } from 'lucide-react';
import { Card, CardContent } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Table } from '@/shared/ui/Table';
import { Modal } from '@/shared/ui/Modal';
import { useApi } from '@/core/hooks/useApi';
import { Supplier, useSuppliers } from '@/core/hooks/useSuppliers';
import toast from 'react-hot-toast';
import { ENDPOINTS } from '@/core/api/endpoints';

export function SupplierListPage() {
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedSupplier, setSelectedSupplier] = useState<Supplier | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: suppliers, isLoading } = useSuppliers();

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.SUPPLIERS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['suppliers'] });
      toast.success('Proveedor eliminado correctamente');
      setDeleteModalOpen(false);
      setSelectedSupplier(null);
    },
    onError: () => {
      toast.error('Error al eliminar el proveedor.');
    },
  });

  const handleDelete = (supplier: Supplier) => {
    setSelectedSupplier(supplier);
    setDeleteModalOpen(true);
  };

  const confirmDelete = () => {
    if (selectedSupplier) {
      deleteMutation.mutate(selectedSupplier.id);
    }
  };

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Proveedores</h1>
        <Link to="/inventory/suppliers/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nuevo Proveedor
          </Button>
        </Link>
      </div>

      <Card>
        <Table headers={['Nombre', 'Contacto', 'Acciones']}>
          {suppliers && suppliers.length > 0 ? (
            suppliers.map((supplier) => (
              <tr key={supplier.id} className="hover:bg-gray-50">
                <td className="px-4 py-3 font-medium text-gray-900">{supplier.name}</td>
                <td className="px-4 py-3 text-gray-600">{supplier.contactName}</td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => navigate(`/inventory/suppliers/${supplier.id}/edit`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(supplier)}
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
              <td colSpan={3} className="px-4 py-8 text-center text-gray-500">
                No se encontraron proveedores
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Proveedor"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Está seguro que desea eliminar el proveedor <strong>{selectedSupplier?.name}</strong>?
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
