export interface Estudiante {
  id: number;
  codigo: string;
  nombre: string;
  apellidos: string | null;
  documentoIdentidad: string | null;
  email: string | null;
  telefono: string | null;
  carreraId: number | null;
  carreraNombre: string | null;
  cicloActual: number | null;
  estado: string;
}

export interface EstudianteRequest {
  codigo?: string | null;
  nombre: string;
  apellidos?: string | null;
  documentoIdentidad?: string | null;
  email: string;
  telefono?: string | null;
  carreraId: number | null;
  cicloActual?: number | null;
  estado: string;
  password?: string | null;
}
