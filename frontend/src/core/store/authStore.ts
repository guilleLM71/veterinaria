import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface AuthState {
  token: string | null;
  refreshToken: string | null;
  userId: number | null;
  username: string | null;
  email: string | null;
  role: string | null;
  isAuthenticated: boolean;
  login: (token: string, refreshToken: string, userId: number, username: string, email: string, role: string) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      refreshToken: null,
      userId: null,
      username: null,
      email: null,
      role: null,
      isAuthenticated: false,
      login: (token, refreshToken, userId, username, email, role) =>
        set({ token, refreshToken, userId, username, email, role, isAuthenticated: true }),
      logout: () =>
        set({ token: null, refreshToken: null, userId: null, username: null, email: null, role: null, isAuthenticated: false }),
    }),
    { name: 'vet-auth' }
  )
);
