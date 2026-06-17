import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, Plus, Minus, DollarSign, ArrowUpRight, ArrowDownRight, Printer, Save } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { format } from 'date-fns';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { useAuthStore } from '@/core/store/authStore';
import toast from 'react-hot-toast';

interface CashRegisterApiResponse {
  id: number;
  openingDate: string;
  closingDate: string | null;
  initialAmount: number;
  finalAmount: number | null;
  status: 'OPEN' | 'CLOSED';
  createdBy: string;
}

interface CashRegisterState {
  id: number;
  openedAt: string;
  closedAt: string | null;
  initialCash: number;
  currentCash: number;
  cashSales: number;
  cardSales: number;
  transferSales: number;
  expenses: number;
  status: 'OPEN' | 'CLOSED';
  openedBy: string;
}

interface CashMovement {
  id: number;
  type: 'SALE' | 'EXPENSE' | 'WITHDRAWAL' | 'DEPOSIT';
  amount: number;
  paymentMethod: string;
  description: string;
  reference: string | null;
  createdAt: string;
  createdBy: string;
}

const movementTypeOptions = [
  { value: 'EXPENSE', label: 'Gasto' },
  { value: 'WITHDRAWAL', label: 'Retiro' },
  { value: 'DEPOSIT', label: 'Depósito' },
];

const paymentMethodOptions = [
  { value: 'CASH', label: 'Efectivo' },
  { value: 'CARD', label: 'Tarjeta' },
  { value: 'TRANSFER', label: 'Transferencia' },
];

export function CashRegisterPage() {
  const navigate = useNavigate();
  const api = useApi();
  const queryClient = useQueryClient();
  const [movementModalOpen, setMovementModalOpen] = useState(false);
  const [closeModalOpen, setCloseModalOpen] = useState(false);
  const [openModalOpen, setOpenModalOpen] = useState(false);
  const [movementType, setMovementType] = useState('EXPENSE');
  const [movementAmount, setMovementAmount] = useState('');
  const [movementDescription, setMovementDescription] = useState('');
  const [movementPaymentMethod, setMovementPaymentMethod] = useState('CASH');
  const [initialCash, setInitialCash] = useState('500.00');
  const [closeCashAmount, setCloseCashAmount] = useState('');

  const { data: cashRegister, isLoading: registerLoading } = useQuery({
    queryKey: ['cash-register'],
    queryFn: async () => {
      const response = await api.get<CashRegisterApiResponse>(ENDPOINTS.CASH_REGISTER + '/current');
      const data = response.data;
      return {
        id: data.id,
        openedAt: data.openingDate,
        closedAt: data.closingDate,
        initialCash: Number(data.initialAmount),
        currentCash: Number(data.finalAmount ?? data.initialAmount),
        cashSales: 0,
        cardSales: 0,
        transferSales: 0,
        expenses: 0,
        status: data.status,
        openedBy: data.createdBy,
      } as CashRegisterState;
    },
  });

  const { data: movements } = useQuery({
    queryKey: ['cash-movements'],
    queryFn: async () => {
      const response = await api.get<CashMovement[]>(ENDPOINTS.CASH_REGISTER + '/movements');
      return response.data;
    },
  });

  const username = useAuthStore((s) => s.username);

  const openRegisterMutation = useMutation({
    mutationFn: (amount: number) => api.post(ENDPOINTS.CASH_REGISTER + '/open', {
      initialAmount: amount,
      createdBy: username || 'admin',
    }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['cash-register'] });
      toast.success('Caja abierta correctamente');
      setOpenModalOpen(false);
    },
  });

  const closeRegisterMutation = useMutation({
    mutationFn: (registerId: number) => api.put(`${ENDPOINTS.CASH_REGISTER}/${registerId}/close`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['cash-register'] });
      toast.success('Caja cerrada correctamente');
      setCloseModalOpen(false);
    },
  });

  const movementMutation = useMutation({
    mutationFn: (data: { type: string; amount: number; description: string; paymentMethod: string; cashRegisterId: number }) =>
      api.post(ENDPOINTS.CASH_REGISTER + '/movement', data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['cash-register', 'cash-movements'] });
      toast.success('Movimiento registrado correctamente');
      setMovementModalOpen(false);
      setMovementAmount('');
      setMovementDescription('');
    },
  });

  const handleOpenRegister = () => {
    const amount = parseFloat(initialCash);
    if (!isNaN(amount) && amount >= 0) {
      openRegisterMutation.mutate(amount);
    }
  };

  const handleRegisterMovement = () => {
    const amount = parseFloat(movementAmount);
    if (!isNaN(amount) && amount > 0 && movementDescription.trim() && cashRegister?.id) {
      movementMutation.mutate({
        type: movementType,
        amount,
        description: movementDescription,
        paymentMethod: movementPaymentMethod,
        cashRegisterId: cashRegister.id,
      });
    }
  };

  const getTypeIcon = (type: string) => {
    switch (type) {
      case 'SALE': case 'DEPOSIT': return <ArrowDownRight className="w-4 h-4 text-green-600" />;
      case 'EXPENSE': case 'WITHDRAWAL': return <ArrowUpRight className="w-4 h-4 text-red-600" />;
      default: return null;
    }
  };

  const getTypeLabel = (type: string) => {
    switch (type) {
      case 'SALE': return 'Venta';
      case 'EXPENSE': return 'Gasto';
      case 'WITHDRAWAL': return 'Retiro';
      case 'DEPOSIT': return 'Depósito';
      default: return type;
    }
  };

  const getTypeVariant = (type: string): 'success' | 'danger' | 'info' => {
    switch (type) {
      case 'SALE': case 'DEPOSIT': return 'success';
      case 'EXPENSE': case 'WITHDRAWAL': return 'danger';
      default: return 'info';
    }
  };

  const isOpen = cashRegister?.status === 'OPEN';
  const totalSales = (cashRegister?.cashSales || 0) + (cashRegister?.cardSales || 0) + (cashRegister?.transferSales || 0);
  const expectedCash = (cashRegister?.initialCash || 0) + (cashRegister?.cashSales || 0) - (cashRegister?.expenses || 0);

  if (registerLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate('/dashboard')}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeft className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <h1 className="text-2xl font-bold text-gray-900">Caja</h1>
            <p className="text-sm text-gray-500">
              {isOpen ? 'Caja abierta desde ' + format(new Date(cashRegister?.openedAt || ''), 'dd/MM/yyyy HH:mm') : 'Caja cerrada'}
            </p>
          </div>
        </div>
        <div className="flex gap-3">
          <Badge variant={isOpen ? 'success' : 'danger'}>
            {isOpen ? 'ABIERTA' : 'CERRADA'}
          </Badge>
          {isOpen ? (
            <>
              <Button onClick={() => setMovementModalOpen(true)} className="flex items-center gap-2">
                <Plus className="w-4 h-4" />
                Movimiento
              </Button>
              <Button variant="secondary" onClick={() => setCloseModalOpen(true)}>
                Cerrar Caja
              </Button>
            </>
          ) : (
            <Button onClick={() => setOpenModalOpen(true)}>Abrir Caja</Button>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-4">
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                <DollarSign className="w-5 h-5 text-indigo-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Fondo Inicial</p>
                <p className="text-lg font-bold text-gray-900">${(cashRegister?.initialCash || 0).toFixed(2)}</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center">
                <ArrowDownRight className="w-5 h-5 text-green-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Ventas</p>
                <p className="text-lg font-bold text-green-600">${totalSales.toFixed(2)}</p>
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
                <p className="text-xs text-gray-500">Gastos</p>
                <p className="text-lg font-bold text-red-600">${(cashRegister?.expenses || 0).toFixed(2)}</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center">
                <div className="w-5 h-5 text-blue-600 font-bold">$</div>
              </div>
              <div>
                <p className="text-xs text-gray-500">Esperado en Caja</p>
                <p className="text-lg font-bold text-blue-600">${expectedCash.toFixed(2)}</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-yellow-100 flex items-center justify-center">
                <DollarSign className="w-5 h-5 text-yellow-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Efectivo Actual</p>
                <p className="text-lg font-bold text-yellow-600">${(cashRegister?.currentCash || 0).toFixed(2)}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {isOpen && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Card>
            <CardContent className="p-4 text-center">
              <p className="text-sm text-gray-500 mb-1">Ventas en Efectivo</p>
              <p className="text-2xl font-bold text-green-600">${(cashRegister?.cashSales || 0).toFixed(2)}</p>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4 text-center">
              <p className="text-sm text-gray-500 mb-1">Ventas con Tarjeta</p>
              <p className="text-2xl font-bold text-blue-600">${(cashRegister?.cardSales || 0).toFixed(2)}</p>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4 text-center">
              <p className="text-sm text-gray-500 mb-1">Ventas por Transferencia</p>
              <p className="text-2xl font-bold text-indigo-600">${(cashRegister?.transferSales || 0).toFixed(2)}</p>
            </CardContent>
          </Card>
        </div>
      )}

      <Card>
        <CardHeader>
          <h2 className="text-lg font-semibold text-gray-900">Movimientos del Día</h2>
        </CardHeader>
        <Table headers={['Fecha', 'Tipo', 'Descripción', 'Método', 'Monto', 'Usuario']}>
          {movements && movements.length > 0 ? (
            movements
              .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
              .map((movement) => (
                <tr key={movement.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 text-gray-600 text-sm">
                    {format(new Date(movement.createdAt), 'dd/MM/yyyy HH:mm')}
                  </td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-2">
                      {getTypeIcon(movement.type)}
                      <Badge variant={getTypeVariant(movement.type)}>
                        {getTypeLabel(movement.type)}
                      </Badge>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-gray-900">{movement.description}</td>
                  <td className="px-4 py-3 text-gray-600 text-sm">{movement.paymentMethod}</td>
                  <td className={`px-4 py-3 font-medium ${
                    ['SALE', 'DEPOSIT'].includes(movement.type) ? 'text-green-600' : 'text-red-600'
                  }`}>
                    {['SALE', 'DEPOSIT'].includes(movement.type) ? '+' : '-'}$${movement.amount.toFixed(2)}
                  </td>
                  <td className="px-4 py-3 text-gray-600 text-sm">{movement.createdBy}</td>
                </tr>
              ))
          ) : (
            <tr>
              <td colSpan={6} className="px-4 py-8 text-center text-gray-500">
                No hay movimientos registrados
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={openModalOpen}
        onClose={() => setOpenModalOpen(false)}
        title="Abrir Caja"
      >
        <div className="space-y-4">
          <Input
            label="Fondo Inicial ($)"
            type="number"
            step="0.01"
            value={initialCash}
            onChange={(e) => setInitialCash(e.target.value)}
            placeholder="0.00"
          />
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setOpenModalOpen(false)}>
              Cancelar
            </Button>
            <Button onClick={handleOpenRegister} disabled={openRegisterMutation.isPending}>
              {openRegisterMutation.isPending ? 'Abriendo...' : 'Abrir Caja'}
            </Button>
          </div>
        </div>
      </Modal>

      <Modal
        isOpen={movementModalOpen}
        onClose={() => setMovementModalOpen(false)}
        title="Registrar Movimiento"
      >
        <div className="space-y-4">
          <Select
            label="Tipo de Movimiento"
            options={movementTypeOptions}
            value={movementType}
            onChange={(e) => setMovementType(e.target.value)}
          />
          <Input
            label="Monto ($)"
            type="number"
            step="0.01"
            value={movementAmount}
            onChange={(e) => setMovementAmount(e.target.value)}
            placeholder="0.00"
          />
          <Select
            label="Método de Pago"
            options={paymentMethodOptions}
            value={movementPaymentMethod}
            onChange={(e) => setMovementPaymentMethod(e.target.value)}
          />
          <div className="space-y-1">
            <label className="block text-sm font-medium text-gray-700">Descripción</label>
            <textarea
              rows={2}
              value={movementDescription}
              onChange={(e) => setMovementDescription(e.target.value)}
              className="block w-full rounded-lg border border-gray-300 px-3 py-2 text-sm shadow-sm transition-colors focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
              placeholder="Descripción del movimiento..."
            />
          </div>
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setMovementModalOpen(false)}>
              Cancelar
            </Button>
            <Button onClick={handleRegisterMovement} disabled={movementMutation.isPending}>
              {movementMutation.isPending ? 'Registrando...' : 'Registrar'}
            </Button>
          </div>
        </div>
      </Modal>

      <Modal
        isOpen={closeModalOpen}
        onClose={() => setCloseModalOpen(false)}
        title="Cerrar Caja"
      >
        <div className="space-y-4">
          <div className="bg-gray-50 p-4 rounded-lg space-y-2">
            <div className="flex justify-between text-sm">
              <span className="text-gray-500">Fondo Inicial:</span>
              <span className="font-medium">${(cashRegister?.initialCash || 0).toFixed(2)}</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-gray-500">Ventas Efectivo:</span>
              <span className="font-medium">${(cashRegister?.cashSales || 0).toFixed(2)}</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-gray-500">Gastos:</span>
              <span className="font-medium">${(cashRegister?.expenses || 0).toFixed(2)}</span>
            </div>
            <div className="border-t border-gray-200 pt-2 flex justify-between">
              <span className="font-medium">Esperado:</span>
              <span className="font-bold text-indigo-600">${expectedCash.toFixed(2)}</span>
            </div>
          </div>
          <Input
            label="Conteo Real de Efectivo ($)"
            type="number"
            step="0.01"
            value={closeCashAmount}
            onChange={(e) => setCloseCashAmount(e.target.value)}
            placeholder="Ingrese el conteo real"
          />
          <div className="flex justify-end gap-3">
            <Button variant="secondary" onClick={() => setCloseModalOpen(false)}>
              Cancelar
            </Button>
            <Button variant="danger" onClick={() => cashRegister?.id && closeRegisterMutation.mutate(cashRegister.id)} disabled={closeRegisterMutation.isPending}>
              {closeRegisterMutation.isPending ? 'Cerrando...' : 'Confirmar Cierre'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
