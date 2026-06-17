export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  phone: string;
  sex?: string;
  enabled: boolean;
  role: string;
  createdAt: string;
  updatedAt: string;
}

export interface Pet {
  id: number;
  name: string;
  speciesId: number;
  speciesName: string;
  breedId: number;
  breedName: string;
  birthDate: string;
  weight: number;
  sex: string;
  sterilized: boolean;
  photoUrl: string;
  ownerId: number;
  ownerName: string;
  createdAt: string;
  updatedAt: string;
}

export interface Appointment {
  id: number;
  petId: number;
  petName: string;
  veterinarianId: number;
  veterinarianName: string;
  appointmentDate: string;
  appointmentTime: string;
  reason: string;
  status: 'PENDING' | 'CONFIRMED' | 'CANCELLED' | 'COMPLETED';
  notes: string;
  createdAt: string;
  updatedAt: string;
}

export interface MedicalRecord {
  id: number;
  petId: number;
  veterinarianId: number;
  appointmentId: number;
  diagnosis: string;
  treatment: string;
  observations: string;
  createdAt: string;
}

export interface Vaccine {
  id: number;
  petId: number;
  name: string;
  applicationDate: string;
  nextDoseDate: string;
  lotNumber: string;
  veterinarianId: number;
  notes: string;
  createdAt: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  categoryId: number;
  categoryName: string;
  supplierId: number;
  supplierName: string;
  price: number;
  cost: number;
  stock: number;
  minStock: number;
  unit: string;
  barcode: string;
  expirationDate: string;
  lotNumber: string;
  active: boolean;
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  clientId: number;
  clientName: string;
  appointmentId: number | null;
  subtotal: number;
  tax: number;
  total: number;
  status: string;
  paymentMethod: string;
  createdAt: string;
}

export interface Species {
  id: number;
  name: string;
  description: string;
}

export interface Breed {
  id: number;
  name: string;
  speciesId: number;
  speciesName: string;
}

export interface DashboardStats {
  totalPets: number;
  totalAppointments: number;
  todayAppointments: number;
  totalVaccines: number;
  totalProducts: number;
  lowStockProducts: number;
  monthlyIncome: number;
  totalInvoices: number;
  monthlyChart?: { month: string; ingresos: number; citas: number }[];
  speciesChart?: { name: string; value: number }[];
}
