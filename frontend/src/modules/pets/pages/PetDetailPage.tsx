import { useParams, useNavigate, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, Edit, Calendar, FileText, Syringe } from 'lucide-react';
import { format } from 'date-fns';
import { es } from 'date-fns/locale';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Badge } from '@/shared/ui/Badge';
import { Table } from '@/shared/ui/Table';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Pet, Appointment, MedicalRecord, Vaccine } from '@/core/types';

export function PetDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const api = useApi();

  const { data: pet, isLoading: petLoading } = useQuery({
    queryKey: ['pet', id],
    queryFn: async () => {
      const response = await api.get<Pet>(`${ENDPOINTS.PETS}/${id}`);
      return response.data;
    },
  });

  const { data: appointments } = useQuery({
    queryKey: ['pet-appointments', id],
    queryFn: async () => {
      const response = await api.get<Appointment[]>(`${ENDPOINTS.APPOINTMENTS}/pet/${id}`);
      return response.data;
    },
    enabled: !!id,
  });

  const { data: medicalRecords } = useQuery({
    queryKey: ['pet-medical-records', id],
    queryFn: async () => {
      const response = await api.get<MedicalRecord[]>(`${ENDPOINTS.MEDICAL_RECORDS}/pet/${id}`);
      return response.data;
    },
    enabled: !!id,
  });

  const { data: vaccines } = useQuery({
    queryKey: ['pet-vaccines', id],
    queryFn: async () => {
      const response = await api.get<Vaccine[]>(`${ENDPOINTS.VACCINES}/pet/${id}`);
      return response.data;
    },
    enabled: !!id,
  });

  if (petLoading || !pet) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate(-1)}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeft className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <h1 className="text-2xl font-bold text-gray-900">{pet.name}</h1>
            <p className="text-gray-500">{pet.speciesName} - {pet.breedName}</p>
          </div>
        </div>
        <Link to={`/pets/${id}/edit`}>
          <Button variant="secondary" className="flex items-center gap-2">
            <Edit className="w-4 h-4" />
            Editar
          </Button>
        </Link>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card className="lg:col-span-1">
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-900">Información General</h2>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex items-center justify-center mb-6">
              <div className="w-32 h-32 rounded-full bg-indigo-100 flex items-center justify-center">
                <span className="text-4xl font-bold text-indigo-600">{pet.name[0]}</span>
              </div>
            </div>

            <div className="space-y-3">
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Especie</span>
                <span className="font-medium text-gray-900">{pet.speciesName}</span>
              </div>
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Raza</span>
                <span className="font-medium text-gray-900">{pet.breedName}</span>
              </div>
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Sexo</span>
                <span className="font-medium text-gray-900">{pet.sex}</span>
              </div>
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Estado</span>
                <Badge variant={pet.sterilized ? 'success' : 'info'}>
                  {pet.sterilized ? 'Esterilizado' : 'Sin esterilizar'}
                </Badge>
              </div>
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Fecha Nac.</span>
                <span className="font-medium text-gray-900">
                  {format(new Date(pet.birthDate), 'dd MMM yyyy', { locale: es })}
                </span>
              </div>
              <div className="flex justify-between py-2 border-b border-gray-100">
                <span className="text-gray-500">Peso</span>
                <span className="font-medium text-gray-900">{pet.weight} kg</span>
              </div>
              <div className="flex justify-between py-2">
                <span className="text-gray-500">Dueño</span>
                <span className="font-medium text-gray-900">{pet.ownerName}</span>
              </div>
            </div>
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-6">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div className="flex items-center gap-2">
                <Calendar className="w-5 h-5 text-indigo-600" />
                <h2 className="text-lg font-semibold text-gray-900">Citas</h2>
              </div>
              <Button variant="ghost" size="sm">Ver todas</Button>
            </CardHeader>
            <Table headers={['Fecha', 'Hora', 'Veterinario', 'Motivo', 'Estado']}>
              {appointments && appointments.length > 0 ? (
                appointments.slice(0, 3).map((appt) => (
                  <tr key={appt.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 text-gray-600">
                      {format(new Date(appt.appointmentDate), 'dd/MM/yyyy')}
                    </td>
                    <td className="px-4 py-3 text-gray-600">{appt.appointmentTime}</td>
                    <td className="px-4 py-3 text-gray-600">{appt.veterinarianName}</td>
                    <td className="px-4 py-3 text-gray-600 max-w-xs truncate">{appt.reason}</td>
                    <td className="px-4 py-3">
                      <Badge
                        variant={
                          appt.status === 'COMPLETED' ? 'success' :
                          appt.status === 'CANCELLED' ? 'danger' :
                          appt.status === 'CONFIRMED' ? 'info' : 'warning'
                        }
                      >
                        {appt.status}
                      </Badge>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={5} className="px-4 py-4 text-center text-gray-500">
                    No hay citas registradas
                  </td>
                </tr>
              )}
            </Table>
          </Card>

          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div className="flex items-center gap-2">
                <Syringe className="w-5 h-5 text-green-600" />
                <h2 className="text-lg font-semibold text-gray-900">Vacunas</h2>
              </div>
            </CardHeader>
            <Table headers={['Nombre', 'Fecha Aplicación', 'Próxima Dosis', 'Lote']}>
              {vaccines && vaccines.length > 0 ? (
                vaccines.map((vaccine) => (
                  <tr key={vaccine.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 font-medium text-gray-900">{vaccine.name}</td>
                    <td className="px-4 py-3 text-gray-600">
                      {format(new Date(vaccine.applicationDate), 'dd/MM/yyyy')}
                    </td>
                    <td className="px-4 py-3 text-gray-600">
                      {vaccine.nextDoseDate
                        ? format(new Date(vaccine.nextDoseDate), 'dd/MM/yyyy')
                        : '-'}
                    </td>
                    <td className="px-4 py-3 text-gray-600">{vaccine.lotNumber || '-'}</td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={4} className="px-4 py-4 text-center text-gray-500">
                    No hay vacunas registradas
                  </td>
                </tr>
              )}
            </Table>
          </Card>
        </div>
      </div>
    </div>
  );
}

