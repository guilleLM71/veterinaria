import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Plus, Clock } from 'lucide-react';
import { format, parse, startOfMonth, endOfMonth, eachDayOfInterval, addMonths, subMonths, isSameMonth, isSameDay, isToday } from 'date-fns';
import { es } from 'date-fns/locale';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Badge } from '@/shared/ui/Badge';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { Appointment } from '@/core/types';

const getStatusVariant = (status: string): 'success' | 'warning' | 'danger' | 'info' | 'default' => {
  switch (status) {
    case 'COMPLETED': return 'success';
    case 'PENDING': return 'warning';
    case 'CANCELLED': return 'danger';
    case 'CONFIRMED': return 'info';
    default: return 'default';
  }
};

export function AppointmentCalendarPage() {
  const [currentDate, setCurrentDate] = useState(new Date());
  const [selectedDate, setSelectedDate] = useState<Date | null>(null);
  const api = useApi();

  const { data: appointments, isLoading } = useQuery({
    queryKey: ['appointments-calendar'],
    queryFn: async () => {
      const response = await api.get<Appointment[]>(ENDPOINTS.APPOINTMENTS);
      return response.data;
    },
  });

  const monthStart = startOfMonth(currentDate);
  const monthEnd = endOfMonth(currentDate);
  const days = eachDayOfInterval({ start: monthStart, end: monthEnd });

  const getAppointmentsForDay = (day: Date) => {
    return appointments?.filter((appt) =>
      isSameDay(parse(appt.appointmentDate, 'yyyy-MM-dd', new Date()), day)
    ) || [];
  };

  const selectedDateAppointments = selectedDate ? getAppointmentsForDay(selectedDate) : [];

  const weekDays = ['Dom', 'Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb'];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Calendario de Citas</h1>
        <Link to="/appointments/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nueva Cita
          </Button>
        </Link>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card className="lg:col-span-2">
          <CardHeader>
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-semibold text-gray-900 capitalize">
                {format(currentDate, 'MMMM yyyy', { locale: es })}
              </h2>
              <div className="flex gap-2">
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setCurrentDate(subMonths(currentDate, 1))}
                >
                  <ChevronLeft className="w-5 h-5" />
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setCurrentDate(new Date())}
                >
                  Hoy
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setCurrentDate(addMonths(currentDate, 1))}
                >
                  <ChevronRight className="w-5 h-5" />
                </Button>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-7 gap-1">
              {weekDays.map((day) => (
                <div
                  key={day}
                  className="text-center text-sm font-medium text-gray-500 py-2"
                >
                  {day}
                </div>
              ))}

              {days.map((day, idx) => {
                const dayAppointments = getAppointmentsForDay(day);
                const isCurrentMonth = isSameMonth(day, currentDate);
                const isSelected = selectedDate && isSameDay(day, selectedDate);
                const isTodayDate = isToday(day);

                return (
                  <button
                    key={idx}
                    onClick={() => setSelectedDate(day)}
                    className={`
                      min-h-24 p-2 rounded-lg text-left transition-colors
                      ${isCurrentMonth ? 'bg-white' : 'bg-gray-50'}
                      ${isSelected ? 'ring-2 ring-indigo-500 bg-indigo-50' : ''}
                      ${!isSelected && isCurrentMonth ? 'hover:bg-gray-50' : ''}
                    `}
                  >
                    <div className="flex items-center justify-between">
                      <span
                        className={`
                          text-sm font-medium w-7 h-7 flex items-center justify-center rounded-full
                          ${isTodayDate ? 'bg-indigo-600 text-white' : ''}
                          ${!isCurrentMonth ? 'text-gray-400' : 'text-gray-700'}
                        `}
                      >
                        {format(day, 'd')}
                      </span>
                      {dayAppointments.length > 0 && (
                        <span className="text-xs bg-indigo-100 text-indigo-700 px-1.5 py-0.5 rounded-full">
                          {dayAppointments.length}
                        </span>
                      )}
                    </div>
                    <div className="mt-1 space-y-1">
                      {dayAppointments.slice(0, 2).map((appt) => (
                        <div
                          key={appt.id}
                          className="text-xs p-1 rounded bg-gray-100 truncate"
                        >
                          {appt.appointmentTime} {appt.petName}
                        </div>
                      ))}
                      {dayAppointments.length > 2 && (
                        <div className="text-xs text-gray-500">
                          +{dayAppointments.length - 2} más
                        </div>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <h2 className="text-lg font-semibold text-gray-900">
              {selectedDate
                ? format(selectedDate, "EEEE, dd 'de' MMMM", { locale: es })
                : 'Seleccione un día'}
            </h2>
          </CardHeader>
          <CardContent>
            {selectedDate ? (
              selectedDateAppointments.length > 0 ? (
                <div className="space-y-3">
                  {selectedDateAppointments
                    .sort((a, b) => a.appointmentTime.localeCompare(b.appointmentTime))
                    .map((appt) => (
                      <div
                        key={appt.id}
                        className="p-3 bg-gray-50 rounded-lg border border-gray-100"
                      >
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <Clock className="w-4 h-4 text-gray-500" />
                            <span className="text-sm font-medium text-gray-900">
                              {appt.appointmentTime}
                            </span>
                          </div>
                          <Badge variant={getStatusVariant(appt.status)}>
                            {appt.status}
                          </Badge>
                        </div>
                        <div className="mt-2">
                          <p className="font-medium text-gray-900">{appt.petName}</p>
                          <p className="text-sm text-gray-500">{appt.veterinarianName}</p>
                          <p className="text-sm text-gray-600 mt-1">{appt.reason}</p>
                        </div>
                      </div>
                    ))}
                </div>
              ) : (
                <div className="text-center py-8 text-gray-500">
                  <p>No hay citas para este día</p>
                  <Link to="/appointments/new">
                    <Button variant="ghost" size="sm" className="mt-2">
                      Agregar cita
                    </Button>
                  </Link>
                </div>
              )
            ) : (
              <div className="text-center py-8 text-gray-500">
                <p>Haga clic en un día del calendario para ver las citas</p>
              </div>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

