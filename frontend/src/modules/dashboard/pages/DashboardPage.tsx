import { useQuery } from '@tanstack/react-query';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar, PieChart, Pie, Cell } from 'recharts';
import { PawPrint, Calendar, Package, DollarSign, TrendingUp, AlertTriangle } from 'lucide-react';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Badge } from '@/shared/ui/Badge';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { DashboardStats } from '@/core/types';
import { cn } from '@/core/utils/cn';

const COLORS = ['#4f46e5', '#10b981', '#f59e0b', '#ef4444'];

export function DashboardPage() {
  const api = useApi();

  const { data: stats, isLoading } = useQuery({
    queryKey: ['dashboard-stats'],
    queryFn: async () => {
      const response = await api.get<DashboardStats>(ENDPOINTS.DASHBOARD);
      return response.data;
    },
  });

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  const monthlyChartData = (stats?.monthlyChart ?? []).map((m) => ({
    month: m.month,
    ingresos: Number(m.ingresos),
    citas: m.citas,
  }));

  const speciesChartData = stats?.speciesChart ?? [];

  const statCards = [
    { title: 'Total Mascotas', value: stats?.totalPets || 0, icon: PawPrint, color: 'indigo', format: false },
    { title: 'Citas Hoy', value: stats?.todayAppointments || 0, icon: Calendar, color: 'green', format: false },
    { title: 'Productos Bajo Stock', value: stats?.lowStockProducts || 0, icon: AlertTriangle, color: 'yellow', format: false },
    { title: 'Ingresos del Mes', value: Number(stats?.monthlyIncome) || 0, icon: DollarSign, color: 'blue', format: true },
  ];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {statCards.map((card) => (
          <Card key={card.title}>
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-500">{card.title}</p>
                  <p className="text-2xl font-bold text-gray-900 mt-1">
                    {card.format ? `$${card.value?.toLocaleString()}` : card.value}
                  </p>
                </div>
                <div className={cn(
                  'w-12 h-12 rounded-full flex items-center justify-center',
                  {
                    'bg-indigo-100': card.color === 'indigo',
                    'bg-green-100': card.color === 'green',
                    'bg-yellow-100': card.color === 'yellow',
                    'bg-blue-100': card.color === 'blue',
                  }
                )}>
                  <card.icon className={cn(
                    'w-6 h-6',
                    {
                      'text-indigo-600': card.color === 'indigo',
                      'text-green-600': card.color === 'green',
                      'text-yellow-600': card.color === 'yellow',
                      'text-blue-600': card.color === 'blue',
                    }
                  )} />
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <Card>
          <CardHeader>
            <h3 className="text-lg font-semibold text-gray-900">Ingresos Mensuales</h3>
          </CardHeader>
          <CardContent>
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={monthlyChartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip formatter={(value) => [`$${value}`, 'Ingresos']} />
                <Line type="monotone" dataKey="ingresos" stroke="#4f46e5" strokeWidth={2} dot={{ fill: '#4f46e5' }} />
              </LineChart>
            </ResponsiveContainer>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <h3 className="text-lg font-semibold text-gray-900">Citas por Mes</h3>
          </CardHeader>
          <CardContent>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={monthlyChartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="month" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="citas" fill="#10b981" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </CardContent>
        </Card>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <Card>
          <CardHeader>
            <h3 className="text-lg font-semibold text-gray-900">Distribución por Especie</h3>
          </CardHeader>
          <CardContent>
            <ResponsiveContainer width="100%" height={250}>
              <PieChart>
                <Pie
                  data={speciesChartData}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={80}
                  paddingAngle={5}
                  dataKey="value"
                >
                  {speciesChartData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
            <div className="flex flex-wrap gap-2 justify-center mt-4">
              {speciesChartData.map((item, index) => (
                <div key={item.name} className="flex items-center gap-2">
                  <div className="w-3 h-3 rounded-full" style={{ backgroundColor: COLORS[index] }} />
                  <span className="text-sm text-gray-600">{item.name}</span>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>

        <Card className="lg:col-span-2">
          <CardHeader>
            <h3 className="text-lg font-semibold text-gray-900">Resumen Rápido</h3>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-2 gap-4">
              <div className="p-4 bg-gray-50 rounded-lg">
                <p className="text-sm text-gray-500">Total Citas</p>
                <p className="text-xl font-bold text-gray-900">{stats?.totalAppointments?.toLocaleString()}</p>
              </div>
              <div className="p-4 bg-gray-50 rounded-lg">
                <p className="text-sm text-gray-500">Total Vacunas</p>
                <p className="text-xl font-bold text-gray-900">{stats?.totalVaccines?.toLocaleString()}</p>
              </div>
              <div className="p-4 bg-gray-50 rounded-lg">
                <p className="text-sm text-gray-500">Productos Activos</p>
                <p className="text-xl font-bold text-gray-900">{stats?.totalProducts}</p>
              </div>
              <div className="p-4 bg-gray-50 rounded-lg">
                <p className="text-sm text-gray-500">Total Facturas</p>
                <p className="text-xl font-bold text-gray-900">{stats?.totalInvoices?.toLocaleString()}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

