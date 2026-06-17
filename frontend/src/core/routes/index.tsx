import { createBrowserRouter, Navigate } from 'react-router-dom';
import { MainLayout } from '@/shared/layouts/MainLayout';
import { AuthLayout } from '@/shared/layouts/AuthLayout';
import { ErrorPage } from '@/shared/components/ErrorPage';
import { LoginPage } from '@/modules/auth/pages/LoginPage';
import { DashboardPage } from '@/modules/dashboard/pages/DashboardPage';
import { PetListPage } from '@/modules/pets/pages/PetListPage';
import { PetFormPage } from '@/modules/pets/pages/PetFormPage';
import { PetDetailPage } from '@/modules/pets/pages/PetDetailPage';
import { SpeciesListPage } from '@/modules/pets/pages/SpeciesListPage';
import { SpeciesFormPage } from '@/modules/pets/pages/SpeciesFormPage';
import { BreedListPage } from '@/modules/pets/pages/BreedListPage';
import { BreedFormPage } from '@/modules/pets/pages/BreedFormPage';
import { OwnerListPage } from '@/modules/owners/pages/OwnerListPage';
import { OwnerFormPage } from '@/modules/owners/pages/OwnerFormPage';
import { AppointmentListPage } from '@/modules/appointments/pages/AppointmentListPage';
import { AppointmentFormPage } from '@/modules/appointments/pages/AppointmentFormPage';
import { AppointmentCalendarPage } from '@/modules/appointments/pages/AppointmentCalendarPage';
import { ProductListPage } from '@/modules/inventory/pages/ProductListPage';
import { ProductFormPage } from '@/modules/inventory/pages/ProductFormPage';
import { InventoryMovementsPage } from '@/modules/inventory/pages/InventoryMovementsPage';
import { InvoiceListPage } from '@/modules/billing/pages/InvoiceListPage';
import { InvoiceFormPage } from '@/modules/billing/pages/InvoiceFormPage';
import { CashRegisterPage } from '@/modules/billing/pages/CashRegisterPage';
import { ReportsPage } from '@/modules/reports/pages/ReportsPage';
import { UserListPage } from '@/modules/users/pages/UserListPage';
import { UserFormPage } from '@/modules/users/pages/UserFormPage';
import { ProtectedRoute } from '@/core/routes/ProtectedRoute';

// New CRUD pages
import { CatalogListPage } from '@/modules/settings/pages/CatalogListPage';
import { CatalogFormPage } from '@/modules/settings/pages/CatalogFormPage';
import { CategoryListPage } from '@/modules/inventory/pages/CategoryListPage';
import { CategoryFormPage } from '@/modules/inventory/pages/CategoryFormPage';
import { SupplierListPage } from '@/modules/inventory/pages/SupplierListPage';
import { SupplierFormPage } from '@/modules/inventory/pages/SupplierFormPage';

export const router = createBrowserRouter([
  {
    path: '/',
    element: <Navigate to="/dashboard" replace />,
  },
  {
    element: <AuthLayout />,
    children: [
      { path: '/login', element: <LoginPage /> },
    ],
  },
  {
    element: <ProtectedRoute><MainLayout /></ProtectedRoute>,
    errorElement: <ErrorPage />,
    children: [
      { path: '/dashboard', element: <DashboardPage /> },
      { path: '/pets', element: <PetListPage /> },
      { path: '/pets/new', element: <PetFormPage /> },
      { path: '/pets/:id', element: <PetDetailPage /> },
      { path: '/pets/:id/edit', element: <PetFormPage /> },
      { path: '/appointments', element: <AppointmentListPage /> },
      { path: '/appointments/calendar', element: <AppointmentCalendarPage /> },
      { path: '/appointments/new', element: <AppointmentFormPage /> },
      { path: '/appointments/:id/edit', element: <AppointmentFormPage /> },
      { path: '/inventory', element: <ProductListPage /> },
      { path: '/inventory/new', element: <ProductFormPage /> },
      { path: '/inventory/:id/edit', element: <ProductFormPage /> },
      { path: '/inventory/movements', element: <InventoryMovementsPage /> },
      { path: '/pets/species', element: <SpeciesListPage /> },
      { path: '/pets/species/new', element: <SpeciesFormPage /> },
      { path: '/pets/species/:id/edit', element: <SpeciesFormPage /> },
      { path: '/pets/breeds', element: <BreedListPage /> },
      { path: '/pets/breeds/new', element: <BreedFormPage /> },
      { path: '/pets/breeds/:id/edit', element: <BreedFormPage /> },
      { path: '/invoices', element: <InvoiceListPage /> },
      { path: '/invoices/new', element: <InvoiceFormPage /> },
      { path: '/cash-register', element: <CashRegisterPage /> },
      { path: '/reports', element: <ReportsPage /> },
      { path: '/users', element: <UserListPage /> },
      { path: '/users/new', element: <UserFormPage /> },
      { path: '/users/:id/edit', element: <UserFormPage /> },
      { path: '/owners', element: <OwnerListPage /> },
      { path: '/owners/new', element: <OwnerFormPage /> },
      { path: '/owners/:id/edit', element: <OwnerFormPage /> },
      
      // Settings / Catalogs
      { path: '/settings/catalogs', element: <CatalogListPage /> },
      { path: '/settings/catalogs/new', element: <CatalogFormPage /> },
      { path: '/settings/catalogs/:id/edit', element: <CatalogFormPage /> },
      
      // Inventory specific
      { path: '/inventory/categories', element: <CategoryListPage /> },
      { path: '/inventory/categories/new', element: <CategoryFormPage /> },
      { path: '/inventory/categories/:id/edit', element: <CategoryFormPage /> },
      { path: '/inventory/suppliers', element: <SupplierListPage /> },
      { path: '/inventory/suppliers/new', element: <SupplierFormPage /> },
      { path: '/inventory/suppliers/:id/edit', element: <SupplierFormPage /> },
    ],
  },
]);
