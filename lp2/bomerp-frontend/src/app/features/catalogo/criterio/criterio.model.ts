export interface CriterioEvaluacion {
  id: number;
  codigo: string | null;
  nombre: string | null;
  nombreCriterio: string | null;
  descripcion: string | null;
  modalidadId: number | null;
  modalidadNombre: string | null;
  evaluadorRol: string | null;
  puntajeMaximo: number | null;
  pesoPorcentual: number | null;
  estado: string | null;
}

export interface CriterioEvaluacionRequest {
  codigo: string;
  nombre: string;
  nombreCriterio: string;
  descripcion: string;
  modalidadId: number | null;
  evaluadorRol: string;
  puntajeMaximo: number;
  pesoPorcentual: number;
  estado: string;
}