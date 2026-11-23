export interface DetallePracticaRequest {
  recursoId: number;
  cantidad: number;
}

export interface PracticaRequest {
  estudianteId: number;
  carreraId: number;
  periodoId?: number | null;
  modalidadId?: number | null;
  empresaId: number | null;
  docenteId: number | null;
  fechaInicio: string;
  fechaFin: string | null;
  supervisor: string;
  observaciones: string;
  detalles: DetallePracticaRequest[];
}

export interface Practica {
  id: number;
  estudianteId: number;
  estudianteNombre: string | null;
  carreraId: number;
  carreraNombre: string | null;
  empresaId: number | null;
  empresaNombre: string | null;
  docenteId: number | null;
  docenteNombre: string | null;
  fechaInicio: string;
  fechaFin: string | null;
  estado: string;
  supervisor: string | null;
  observaciones: string | null;
  etapa: string | null;
  horasRequeridas: number | null;
  horasAcumuladas: number | null;
  detalles: any[];
}