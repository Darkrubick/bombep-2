export interface PeriodoAcademico {
  id: number;
  codigo: string;
  nombre: string;
  fechaInicio: string;
  fechaFin: string;
  esActual: boolean;
  estado: string;
}

export interface PeriodoAcademicoRequest {
  codigo?: string | null;
  nombre: string;
  fechaInicio: string;
  fechaFin: string;
  esActual: boolean;
  estado: string;
}