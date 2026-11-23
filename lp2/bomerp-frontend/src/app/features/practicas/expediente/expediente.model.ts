export interface ExpedienteDetalleRequest {
  tipoDocumentoId: number;
  archivoUrl?: string | null;
  pesoPorcentual: number;
  estadoItem?: string | null;
  observacionDocente?: string | null;
}
export interface ExpedienteRequest {
  practicaId: number | null;
  codigoExpediente?: string | null;
  detalles: ExpedienteDetalleRequest[];
}
export interface ExpedienteDetalle {
  id?: number;
  tipoDocumentoId: number;
  archivoUrl?: string | null;
  pesoPorcentual: number;
  estadoItem?: string | null;
  observacionDocente?: string | null;
}
export interface Expediente {
  id: number;
  codigoExpediente: string;
  practicaId: number | null;
  fechaCreacion?: string;
  totalItems: number;
  itemsAprobados: number;
  porcentajeCumplimiento: number;
  estado: string;
  detalles: ExpedienteDetalle[];
}