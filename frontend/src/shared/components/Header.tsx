import { useAuthStore } from '@/core/store/authStore';
import { LogOut } from 'lucide-react';

export function Header() {
  const { username, role, logout } = useAuthStore();

  return (
    <header className="bg-white border-b border-gray-200 px-6 py-3 flex items-center justify-between">
      <h2 className="text-lg font-semibold text-gray-800">
        Bienvenido, {username}
      </h2>
      <div className="flex items-center gap-4">
        <span className="text-sm text-gray-500 bg-gray-100 px-3 py-1 rounded-full">
          {role}
        </span>
        <button
          onClick={logout}
          className="flex items-center gap-2 text-sm text-gray-600 hover:text-red-600 transition-colors"
        >
          <LogOut className="h-4 w-4" />
          Salir
        </button>
      </div>
    </header>
  );
}
