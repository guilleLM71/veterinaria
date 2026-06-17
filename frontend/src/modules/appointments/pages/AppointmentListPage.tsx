import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Plus, Search, Edit, Trash2, Calendar as CalendarIcon, CheckCircle, XCircle } from 'lucide-react';
import { format, parse } from 'date-fns';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Appointment } from '@/core/types';
import { useCatalogs } from '@/core/hooks/useCatalogs';
import toast from 'react-hot-toast';


const getStatusVariant = (status: string): 'success' | 'warning' | 'danger' | 'info' | 'default' => {
  switch (status) {
    case 'COMPLETED': return 'success';
    case 'PENDING': return 'warning';
    case 'CANCELLED': return 'danger';
    case 'CONFIRMED': return 'info';
    default: return 'default';
  }
};

const getStatusLabel = (status: string): string => {
  switch (status) {
    case 'PENDING': return 'Pendiente';
    case 'CONFIRMED': return 'Confirmado';
    case 'CANCELLED': return 'Cancelado';
    case 'COMPLETED': return 'Completado';
    default: return status;
  }
};

export function AppointmentListPage() {
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedAppointment, setSelectedAppointment] = useState<Appointment | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: statusCatalogs = [] } = useCatalogs('APPOINTMENT_STATUS');
  const statusOptions = [
    { value: '', label: 'Todos' },
    ...statusCatalogs.map(c => ({ value: c.code, label: c.label }))
  ];

  const { data: appointments, isLoading } = useQuery({
    queryKey: ['appointments', search, statusFilter],
    queryFn: async () => {
      const params: Record<string, string> = {};
      if (search) params.search = search;
      if (statusFilter) params.status = statusFilter;
      const response = await api.get<Appointment[]>(ENDPOINTS.APPOINTMENTS, { params });
      return response.data;
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.APPOINTMENTS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appointments'] });
      toast.success('Cita eliminada correctamente');
      setDeleteModalOpen(false);
      setSelectedAppointment(null);
    },
    onError: () => {
      toast.error('Error al eliminar la cita');
    },
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      api.put(`${ENDPOINTS.APPOINTMENTS}/${id}/status`, status, {
        headers: { 'Content-Type': 'text/plain' },
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['appointments'] });
      toast.success('Estado de la cita actualizado');
    },
    onError: () => {
      toast.error('Error al actualizar el estado');
    },
  });

  const handleDelete = (appointment: Appointment) => {
    setSelectedAppointment(appointment);
    setDeleteModalOpen(true);
  };

  const confirmDelete = () => {
    if (selectedAppointment) {
      deleteMutation.mutate(selectedAppointment.id);
    }
  };

  const filteredAppointments = appointments?.filter((appt) => {
    const matchesSearch = search
      ? appt.petName.toLowerCase().includes(search.toLowerCase()) ||
        appt.veterinarianName.toLowerCase().includes(search.toLowerCase()) ||
        appt.reason.toLowerCase().includes(search.toLowerCase())
      : true;
    const matchesStatus = statusFilter ? appt.status === statusFilter : true;
    return matchesSearch && matchesStatus;
  });

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Citas</h1>
        <div className="flex gap-3">
          <Link to="/appointments/calendar">
            <Button variant="secondary" className="flex items-center gap-2">
              <CalendarIcon className="w-4 h-4" />
              Calendario
            </Button>
          </Link>
          <Link to="/appointments/new">
            <Button className="flex items-center gap-2">
              <Plus className="w-4 h-4" />
              Nueva Cita
            </Button>
          </Link>
        </div>
      </div>

      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="flex-1">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400" />
                <Input
                  placeholder="Buscar por mascota, veterinario o motivo..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <div className="w-full sm:w-48">
              <Select
                options={statusOptions}
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Fecha', 'Hora', 'Mascota', 'Veterinario', 'Motivo', 'Estado', 'Acciones']}>
          {filteredAppointments && filteredAppointments.length > 0 ? (
            filteredAppointments.map((appt) => (
              <tr key={appt.id} className="hover:bg-gray-50">
                <td className="px-4 py-3 text-gray-600">
                  {format(parse(appt.appointmentDate, 'yyyy-MM-dd', new Date()), 'dd/MM/yyyy')}
                </td>
                <td className="px-4 py-3 text-gray-600">{appt.appointmentTime}</td>
                <td className="px-4 py-3 font-medium text-gray-900">{appt.petName}</td>
                <td className="px-4 py-3 text-gray-600">{appt.veterinarianName}</td>
                <td className="px-4 py-3 text-gray-600 max-w-xs truncate">{appt.reason}</td>
                <td className="px-4 py-3">
                  <Badge variant={getStatusVariant(appt.status)}>
                    {getStatusLabel(appt.status)}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-1">
                    {appt.status !== 'COMPLETED' && (
                      <button
                        onClick={() => statusMutation.mutate({ id: appt.id, status: 'COMPLETED' })}
                        disabled={statusMutation.isPending}
                        className="p-1 text-green-500 hover:text-green-700 transition-colors"
                        title="Marcar como atendido"
                      >
                        <CheckCircle className="w-4 h-4" />
                      </button>
                    )}
                    {appt.status !== 'CANCELLED' && (
                      <button
                        onClick={() => statusMutation.mutate({ id: appt.id, status: 'CANCELLED' })}
                        disabled={statusMutation.isPending}
                        className="p-1 text-red-400 hover:text-red-600 transition-colors"
                        title="Cancelar cita"
                      >
                        <XCircle className="w-4 h-4" />
                      </button>
                    )}
                    <button
                      onClick={() => navigate(`/appointments/${appt.id}/edit`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(appt)}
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
                No se encontraron citas
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Cita"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Está seguro que desea eliminar la cita de <strong>{selectedAppointment?.petName}</strong> el{' '}
            <strong>{selectedAppointment && format(parse(selectedAppointment.appointmentDate, 'yyyy-MM-dd', new Date()), 'dd/MM/yyyy')}</strong>?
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

