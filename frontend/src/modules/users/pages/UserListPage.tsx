import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { Plus, Search, Edit, Trash2, User as UserIcon, Shield } from 'lucide-react';
import { Card, CardContent, CardHeader } from '@/shared/ui/Card';
import { Button } from '@/shared/ui/Button';
import { Input } from '@/shared/ui/Input';
import { Table } from '@/shared/ui/Table';
import { Badge } from '@/shared/ui/Badge';
import { Modal } from '@/shared/ui/Modal';
import { Select } from '@/shared/ui/Select';
import { useApi } from '@/core/hooks/useApi';
import { ENDPOINTS } from '@/core/api/endpoints';
import { User } from '@/core/types';
import toast from 'react-hot-toast';
import { format } from 'date-fns';

const roleOptions = [
  { value: '', label: 'Todos los roles' },
  { value: 'ADMIN', label: 'Administrador' },
  { value: 'VETERINARIO', label: 'Veterinario' },
  { value: 'RECEPCIONISTA', label: 'Recepcionista' },
  { value: 'INVENTARIO', label: 'Inventario' },
];

const getRoleBadgeVariant = (role: string): 'success' | 'warning' | 'info' | 'default' => {
  switch (role) {
    case 'ADMIN': return 'warning';
    case 'VETERINARIO': return 'success';
    case 'RECEPCIONISTA': return 'info';
    case 'INVENTARIO': return 'default';
    default: return 'default';
  }
};

const getRoleLabel = (role: string): string => {
  switch (role) {
    case 'ADMIN': return 'Administrador';
    case 'VETERINARIO': return 'Veterinario';
    case 'RECEPCIONISTA': return 'Recepcionista';
    case 'INVENTARIO': return 'Inventario';
    default: return role;
  }
};

export function UserListPage() {
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('');
  const [deleteModalOpen, setDeleteModalOpen] = useState(false);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const api = useApi();
  const queryClient = useQueryClient();
  const navigate = useNavigate();

  const { data: users, isLoading } = useQuery({
    queryKey: ['users', search, roleFilter],
    queryFn: async () => {
      const params: Record<string, string> = {};
      if (search) params.search = search;
      if (roleFilter) params.role = roleFilter;
      const response = await api.get<User[]>(ENDPOINTS.USERS, { params });
      return response.data;
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: number) => api.delete(`${ENDPOINTS.USERS}/${id}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      toast.success('Usuario eliminado correctamente');
      setDeleteModalOpen(false);
      setSelectedUser(null);
    },
    onError: () => {
      toast.error('Error al eliminar el usuario');
    },
  });

  const handleDelete = (user: User) => {
    setSelectedUser(user);
    setDeleteModalOpen(true);
  };

  const confirmDelete = () => {
    if (selectedUser) {
      deleteMutation.mutate(selectedUser.id);
    }
  };

  const filteredUsers = users?.filter((user) => {
    const matchesSearch = search
      ? user.username.toLowerCase().includes(search.toLowerCase()) ||
        user.email.toLowerCase().includes(search.toLowerCase()) ||
        user.firstName.toLowerCase().includes(search.toLowerCase()) ||
        user.lastName.toLowerCase().includes(search.toLowerCase())
      : true;
    const matchesRole = roleFilter ? user.role === roleFilter : true;
    return matchesSearch && matchesRole;
  });

  const roleCounts = {
    total: users?.length || 0,
    admin: users?.filter(u => u.role === 'ADMIN').length || 0,
    veterinarians: users?.filter(u => u.role === 'VETERINARIO').length || 0,
    active: users?.filter(u => u.enabled).length || 0,
  };

  if (isLoading) {
    return <div className="flex items-center justify-center h-full">Cargando...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Usuarios</h1>
        <Link to="/users/new">
          <Button className="flex items-center gap-2">
            <Plus className="w-4 h-4" />
            Nuevo Usuario
          </Button>
        </Link>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-indigo-100 flex items-center justify-center">
                <UserIcon className="w-5 h-5 text-indigo-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Total Usuarios</p>
                <p className="text-lg font-bold text-gray-900">{roleCounts.total}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-yellow-100 flex items-center justify-center">
                <Shield className="w-5 h-5 text-yellow-600" />
              </div>
              <div>
                <p className="text-xs text-gray-500">Administradores</p>
                <p className="text-lg font-bold text-yellow-600">{roleCounts.admin}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center">
                <div className="w-5 h-5 text-green-600 font-bold text-sm">Dr</div>
              </div>
              <div>
                <p className="text-xs text-gray-500">Veterinarios</p>
                <p className="text-lg font-bold text-green-600">{roleCounts.veterinarians}</p>
              </div>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center">
                <div className="w-5 h-5 text-blue-600 font-bold text-sm">✓</div>
              </div>
              <div>
                <p className="text-xs text-gray-500">Activos</p>
                <p className="text-lg font-bold text-blue-600">{roleCounts.active}</p>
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
                  placeholder="Buscar por usuario, email o nombre..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="pl-10"
                />
              </div>
            </div>
            <div className="w-full sm:w-48">
              <Select
                options={roleOptions}
                value={roleFilter}
                onChange={(e) => setRoleFilter(e.target.value)}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card>
        <Table headers={['Usuario', 'Nombre Completo', 'Email', 'Teléfono', 'Rol', 'Estado', 'Creado', 'Acciones']}>
          {filteredUsers && filteredUsers.length > 0 ? (
            filteredUsers.map((user) => (
              <tr key={user.id} className="hover:bg-gray-50">
                <td className="px-4 py-3">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center">
                      <span className="text-xs font-medium text-indigo-600">
                        {user.firstName[0]}{user.lastName[0]}
                      </span>
                    </div>
                    <span className="font-medium text-gray-900">{user.username}</span>
                  </div>
                </td>
                <td className="px-4 py-3 text-gray-600">
                  {user.firstName} {user.lastName}
                </td>
                <td className="px-4 py-3 text-gray-600">{user.email}</td>
                <td className="px-4 py-3 text-gray-600">{user.phone || '-'}</td>
                <td className="px-4 py-3">
                  <Badge variant={getRoleBadgeVariant(user.role)}>
                    {getRoleLabel(user.role)}
                  </Badge>
                </td>
                <td className="px-4 py-3">
                  <Badge variant={user.enabled ? 'success' : 'danger'}>
                    {user.enabled ? 'Activo' : 'Inactivo'}
                  </Badge>
                </td>
                <td className="px-4 py-3 text-gray-500 text-sm">
                  {format(new Date(user.createdAt), 'dd/MM/yyyy')}
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => navigate(`/users/${user.id}/edit`)}
                      className="p-1 text-gray-500 hover:text-indigo-600 transition-colors"
                    >
                      <Edit className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => handleDelete(user)}
                      className="p-1 text-gray-500 hover:text-red-600 transition-colors"
                      disabled={user.role === 'ADMIN'}
                    >
                      <Trash2 className={`w-4 h-4 ${user.role === 'ADMIN' ? 'opacity-50 cursor-not-allowed' : ''}`} />
                    </button>
                  </div>
                </td>
              </tr>
            ))
          ) : (
            <tr>
              <td colSpan={8} className="px-4 py-8 text-center text-gray-500">
                No se encontraron usuarios
              </td>
            </tr>
          )}
        </Table>
      </Card>

      <Modal
        isOpen={deleteModalOpen}
        onClose={() => setDeleteModalOpen(false)}
        title="Eliminar Usuario"
      >
        <div className="space-y-4">
          <p className="text-gray-600">
            ¿Está seguro que desea eliminar al usuario <strong>@{selectedUser?.username}</strong> ({selectedUser?.firstName} {selectedUser?.lastName})?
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
