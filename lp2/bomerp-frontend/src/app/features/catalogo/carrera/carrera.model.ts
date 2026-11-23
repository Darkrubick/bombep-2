export interface Carrera {
  id: number;
  nombre: string;
  codigo: string;
  descripcion: string | null;
  facultad: string | null;
  horasTotalesGraduacion: number | null;
  estado: string;
}

export interface CarreraRequest {
  nombre: string;
  codigo: string;
  descripcion: string;
  estado: string;
}