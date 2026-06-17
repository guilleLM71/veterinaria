import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, Search, ArrowUpRight, ArrowDownRight, Filter } from 'lucide-react';
import { format } from 'date-fns';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { useCatalogs } from '@/core/hooks/useCatalogs';

interface InventoryMovement {
  id: number;
  productId: number;
  productName: string;
  type: 'IN' | 'OUT' | 'ADJUSTMENT';
  quantity: number;
  previousStock: number;
  newStock: number;
  referenceType: string;
  referenceId: number | null;
  notes: string;
  createdBy: string;
  createdAt: string;
}

export function InventoryMovementsPage() {
  const [search, setSearch] = useState('');
  const [typeFilter, setTypeFilter] = useState('');
  const navigate = useNavigate();
  const api = useApi();

  const { data: movementTypeCatalogs } = useCatalogs('MOVEMENT_TYPE');
  const typeOptions = [
    { value: '', label: 'Todos los tipos' },
    ...(movementTypeCatalogs?.map(c => ({ value: c.code, label: c.label })) || [])
  ];

  const { data: movements, isLoading } = useQuery({
    queryKey: ['inventory-movements'],
    queryFn: async () => {
      const response = await api.get<InventoryMovement[]>(ENDPOINTS.INVENTORY);
      return response.data;
    },
  });

  const filteredMovements = movements?.filter((m) => {
    const matchesSearch = search
      ? m.productName.toLowerCase().includes(search.toLowerCase())
      : true;
    const matchesType = typeFilter ? m.type === typeFilter : true;
    return matchesSearch && matchesType;
  });

  const getTypeIcon = (type: string) => {
    switch (type) {
      case 'IN': return <ArrowDownRight className="w-4 h-4 text-green-600" />;
      case 'OUT': return <ArrowUpRight className="w-4 h-4 text-red-600" />;
      case 'ADJUSTMENT': return <Filter className="w-4 h-4 text-yellow-600" />;
      default: return null;
    }
  };

  const getTypeLabel = (type: string) => {
    switch (type) {
      case 'IN': return 'Entrada';
      case 'OUT': return 'Salida';
      case 'ADJUSTMENT': return 'Ajuste';
      default: return type;
    }
  };

  const getTypeVariant = (type: string): 'success' | 'danger' | 'warning' | 'info' => {
    switch (type) {
      case 'IN': return 'success';
      case 'OUT': return 'danger';
      case 'ADJUSTMENT': return 'warning';
      default: return 'info';
    }
  };

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button
          onClick={() => navigate('/inventory')}
          className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
        >
          <ArrowLeft className="w-5 h-5 text-gray-600" />
        </button>
        <h1 className="text-2xl font-bold text-gray-900">Movimientos de Inventario</h1>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center">
                <ArrowDownRight className="w-5 h-5 text-green-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Entradas</p>
                <p className="text-lg font-bold text-gray-900">
                  {movements?.filter(m => m.type === 'IN').length || 0}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-red-100 flex items-center justify-center">
                <ArrowUpRight className="w-5 h-5 text-red-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Salidas</p>
                <p className="text-lg font-bold text-gray-900">
                  {movements?.filter(m => m.type === 'OUT').length || 0}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-yellow-100 flex items-center justify-center">
                <Filter className="w-5 h-5 text-yellow-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Ajustes</p>
                <p className="text-lg font-bold text-gray-900">
                  {movements?.filter(m => m.type === 'ADJUSTMENT').length || 0}
                </p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                <Input
                  placeholder="Buscar por producto..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <div className="w-full sm:w-48">
              <Select
                options={typeOptions}
                value={typeFilter}
                onChange={(e) => setTypeFilter(e.target.value)}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Fecha', 'Producto', 'Tipo', 'Cantidad', 'Stock Anterior', 'Stock Nuevo', 'Referencia', 'Notas', 'Usuario']}>
          {filteredMovements && filteredMovements.length > 0 ? (
            filteredMovements
              .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
              .map((movement) => (
                <tr key={movement.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 text-gray-600 text-sm">
                    {format(new Date(movement.createdAt), 'dd/MM/yyyy HH:mm')}
                  </td>
                  <td className="px-4 py-3 font-medium text-gray-900">{movement.productName}</td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {getTypeIcon(movement.type)}
                      <Badge variant={getTypeVariant(movement.type)}>
                        {getTypeLabel(movement.type)}
                      </Badge>
                    </div>
                  </td>
                  <td className={`px-4 py-3 font-medium ${
                    movement.type === 'IN' ? 'text-green-600' :
                    movement.type === 'OUT' ? 'text-red-600' :
                    movement.quantity < 0 ? 'text-red-600' : 'text-yellow-600'
                  }`}>
                    {movement.type === 'OUT' ? '-' : ''}{Math.abs(movement.quantity)}
                  </td>
                  <td className="px-4 py-3 text-gray-600">{movement.previousStock}</td>
                  <td className="px-4 py-3 font-medium text-gray-900">{movement.newStock}</td>
                  <td className="px-4 py-3 text-gray-600 text-sm">
                    {movement.referenceType}
                    {movement.referenceId && ` #${movement.referenceId}`}
                  </td>
                  <td className="px-4 py-3 text-gray-600 text-sm max-w-xs truncate">{movement.notes || '-'}</td>
                  <td className="px-4 py-3 text-gray-600 text-sm">{movement.createdBy}</td>
                </tr>
              ))
          ) : (
            <tr>
              <td colSpan={9} className="px-4 py-8 text-center text-gray-500">
                No se encontraron movimientos
              </td>
            </tr>
          )}
        </Table>
      </Card>
    </div>
  );
}
