import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Plus, Search, Eye, FileText, Filter } from 'lucide-react';
import { format } from 'date-fns';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Invoice } from '@/core/types';
import { useCatalogs } from '@/core/hooks/useCatalogs';


const getStatusVariant = (status: string): 'success' | 'warning' | 'danger' | 'info' | 'default' => {
  switch (status) {
    case 'PAID': return 'success';
    case 'PENDING': return 'warning';
    case 'CANCELLED': return 'danger';
    default: return 'default';
  }
};

const getStatusLabel = (status: string): string => {
  switch (status) {
    case 'PENDING': return 'Pendiente';
    case 'PAID': return 'Pagado';
    case 'CANCELLED': return 'Cancelado';
    default: return status;
  }
};

const getPaymentMethodLabel = (method: string): string => {
  switch (method) {
    case 'QR': return 'QR';
    case 'TARJETA': return 'Tarjeta';
    case 'OTROS': return 'Otros';
    default: return method || '-';
  }
};

export function InvoiceListPage() {
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [paymentFilter, setPaymentFilter] = useState('');
  const api = useApi();

  const { data: statusCatalogs = [] } = useCatalogs('INVOICE_STATUS');

  const statusOptions = [
    { value: '', label: 'Todos los estados' },
    ...statusCatalogs.map(c => ({ value: c.code, label: c.label }))
  ];

  const paymentMethodOptions = [
    { value: '', label: 'Todos los métodos' },
    { value: 'QR', label: 'QR' },
    { value: 'TARJETA', label: 'Tarjeta' },
    { value: 'OTROS', label: 'Otros' },
  ];

  const { data: invoices, isLoading } = useQuery({
    queryKey: ['invoices'],
    queryFn: async () => {
      const response = await api.get<Invoice[]>(ENDPOINTS.INVOICES);
      return response.data;
    },
  });

  const filteredInvoices = invoices?.filter((inv) => {
    const matchesSearch = search
      ? inv.invoiceNumber.toLowerCase().includes(search.toLowerCase()) ||
        inv.clientName.toLowerCase().includes(search.toLowerCase())
      : true;
    const matchesStatus = statusFilter ? inv.status === statusFilter : true;
    const matchesPayment = paymentFilter ? inv.paymentMethod === paymentFilter : true;
    return matchesSearch && matchesStatus && matchesPayment;
  });

  const totalPaid = invoices?.filter(i => i.status === 'PAID').reduce((sum, i) => sum + i.total, 0) || 0;
  const totalPending = invoices?.filter(i => i.status === 'PENDING').reduce((sum, i) => sum + i.total, 0) || 0;

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Facturación</h1>
        <Link to="/invoices/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nueva Factura
          </Button>
        </Link>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                <FileText className="w-5 h-5 text-indigo-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Facturas</p>
                <p className="text-lg font-bold text-gray-900">{invoices?.length || 0}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center">
                <div className="w-5 h-5 text-green-600 font-bold text-sm">$</div>
              </div>
              <div>
                <p className="text-xs text-gray-500">Pagado</p>
                <p className="text-lg font-bold text-green-600">${totalPaid.toFixed(2)}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-yellow-100 flex items-center justify-center">
                <div className="w-5 h-5 text-yellow-600 font-bold text-sm">$</div>
              </div>
              <div>
                <p className="text-xs text-gray-500">Pendiente</p>
                <p className="text-lg font-bold text-yellow-600">${totalPending.toFixed(2)}</p>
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
                  placeholder="Buscar por número o cliente..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <div className="w-full sm:w-40">
              <Select
                options={statusOptions}
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
              />
            </div>
            <div className="w-full sm:w-40">
              <Select
                options={paymentMethodOptions}
                value={paymentFilter}
                onChange={(e) => setPaymentFilter(e.target.value)}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Número', 'Fecha', 'Cliente', 'Subtotal', 'Impuesto', 'Total', 'Estado', 'Pago', 'Acciones']}>
          {filteredInvoices && filteredInvoices.length > 0 ? (
            filteredInvoices
              .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
              .map((invoice) => (
                <tr key={invoice.id} className="hover:bg-gray-50">
                  <td className="px-4 py-3 font-mono text-sm font-medium text-indigo-600">
                    {invoice.invoiceNumber}
                  </td>
                  <td className="px-4 py-3 text-gray-600">
                    {format(new Date(invoice.createdAt), 'dd/MM/yyyy HH:mm')}
                  </td>
                  <td className="px-4 py-3 font-medium text-gray-900">{invoice.clientName}</td>
                  <td className="px-4 py-3 text-gray-600">${invoice.subtotal.toFixed(2)}</td>
                  <td className="px-4 py-3 text-gray-600">${invoice.tax.toFixed(2)}</td>
                  <td className="px-4 py-3 font-bold text-gray-900">${invoice.total.toFixed(2)}</td>
                  <td className="px-4 py-3">
                    <Badge variant={getStatusVariant(invoice.status)}>
                      {getStatusLabel(invoice.status)}
                    </Badge>
                  </td>
                  <td className="px-4 py-3 text-gray-600 text-sm">
                    {getPaymentMethodLabel(invoice.paymentMethod)}
                  </td>
                  <td className="px-4 py-3">
                    <button className="p-1 text-gray-500 hover:text-indigo-600 transition-colors">
                      <Eye className="w-4 h-4" />
                    </button>
                  </td>
                </tr>
              ))
          ) : (
            <tr>
              <td colSpan={9} className="px-4 py-8 text-center text-gray-500">
                No se encontraron facturas
              </td>
            </tr>
          )}
        </Table>
      </Card>
    </div>
  );
}
