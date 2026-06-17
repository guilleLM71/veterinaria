import { useState, type ComponentType } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import { cn } from '@/core/utils/cn';
import { LayoutDashboard, PawPrint, Calendar, Package, FileText, BarChart3, Users, UserCircle, ChevronDown, ChevronRight } from 'lucide-react';
import { useAuthStore } from '@/core/store/authStore';

type NavItem = {
  to?: string;
  label: string;
  icon: ComponentType<{ className?: string }>;
  roles: string[];
  children?: { to: string; label: string }[];
};

const navItems: NavItem[] = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'VETERINARIO', 'RECEPCIONISTA', 'INVENTARIO'] },
  {
    to: '/pets', label: 'Mascotas', icon: PawPrint, roles: ['ADMIN', 'VETERINARIO', 'RECEPCIONISTA'],
    children: [
      { to: '/pets/species', label: 'Especies' },
      { to: '/pets/breeds', label: 'Razas' },
    ],
  },
  { to: '/owners', label: 'Propietarios', icon: UserCircle, roles: ['ADMIN', 'VETERINARIO', 'RECEPCIONISTA'] },
  { to: '/appointments', label: 'Citas', icon: Calendar, roles: ['ADMIN', 'VETERINARIO', 'RECEPCIONISTA'] },
  { to: '/appointments/calendar', label: 'Calendario', icon: Calendar, roles: ['ADMIN', 'VETERINARIO'] },
  {
    label: 'Inventario', icon: Package, roles: ['ADMIN', 'INVENTARIO'],
    children: [
      { to: '/inventory', label: 'Productos' },
      { to: '/inventory/categories', label: 'Categorías' },
      { to: '/inventory/suppliers', label: 'Proveedores' },
    ],
  },
  { to: '/invoices', label: 'Facturación', icon: FileText, roles: ['ADMIN', 'RECEPCIONISTA'] },
  { to: '/cash-register', label: 'Caja', icon: FileText, roles: ['ADMIN', 'RECEPCIONISTA'] },
  { to: '/reports', label: 'Reportes', icon: BarChart3, roles: ['ADMIN'] },
  { to: '/users', label: 'Usuarios', icon: Users, roles: ['ADMIN'] },
];

function NavItemComponent({ item }: { item: NavItem }) {
  const location = useLocation();
  const isChildActive = item.children?.some((child) => location.pathname.startsWith(child.to));
  const [open, setOpen] = useState(isChildActive);

  if (item.children) {
    return (
      <div>
        {item.to ? (
          <div className="flex items-center">
            <NavLink
              to={item.to}
              end
              className={({ isActive }) =>
                cn(
                  'flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors flex-1',
                  isChildActive || isActive ? 'bg-indigo-50 text-indigo-700' : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
                )
              }
            >
              <item.icon className="h-5 w-5 flex-shrink-0" />
              {item.label}
            </NavLink>
            <button
              onClick={() => setOpen(!open)}
              className="p-2 text-gray-400 hover:text-gray-600"
            >
              {open ? <ChevronDown className="h-4 w-4" /> : <ChevronRight className="h-4 w-4" />}
            </button>
          </div>
        ) : (
          <button
            onClick={() => setOpen(!open)}
            className={cn(
              'flex items-center justify-between w-full gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors',
              isChildActive ? 'bg-indigo-50 text-indigo-700' : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
            )}
          >
            <div className="flex items-center gap-3">
              <item.icon className="h-5 w-5 flex-shrink-0" />
              {item.label}
            </div>
            {open ? <ChevronDown className="h-4 w-4" /> : <ChevronRight className="h-4 w-4" />}
          </button>
        )}
        {open && (
          <div className="ml-6 mt-1 space-y-1">
            {item.children.map((child) => (
              <NavLink
                key={child.to}
                to={child.to}
                end
                className={({ isActive }) =>
                  cn(
                    'block px-3 py-1.5 rounded-lg text-sm transition-colors',
                    isActive ? 'bg-indigo-50 text-indigo-700 font-medium' : 'text-gray-500 hover:text-gray-900 hover:bg-gray-50'
                  )
                }
              >
                {child.label}
              </NavLink>
            ))}
          </div>
        )}
      </div>
    );
  }

  return (
    <NavLink
      to={item.to!}
      end
      className={({ isActive }) =>
        cn(
          'flex items-center gap-3 px-3 py-2 rounded-lg text-sm font-medium transition-colors',
          isActive ? 'bg-indigo-50 text-indigo-700' : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
        )
      }
    >
      <item.icon className="h-5 w-5 flex-shrink-0" />
      {item.label}
    </NavLink>
  );
}

export function Sidebar() {
  const role = useAuthStore((state) => state.role);

  const filteredItems = navItems.filter(
    (item) => item.roles.includes(role || '')
  );

  return (
    <aside className="w-64 bg-white border-r border-gray-200 flex flex-col h-screen sticky top-0">
      <div className="p-4 border-b border-gray-200">
        <h1 className="text-xl font-bold text-indigo-600">VetSystem</h1>
        <p className="text-xs text-gray-500">Administración Veterinaria</p>
      </div>
      <nav className="flex-1 p-4 space-y-1 overflow-y-auto">
        {filteredItems.map((item, i) => (
          <NavItemComponent key={item.to || item.label + i} item={item} />
        ))}
      </nav>
    </aside>
  );
}
