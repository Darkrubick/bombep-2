export interface EvaluacionDetalleRequest { criterioId: number; peso: number; puntajeObtenido: number; comentario?: string | null; }
export interface EvaluacionRequest { practicaId: number; detalles: EvaluacionDetalleRequest[]; }
export interface EvaluacionDetalle { id?: number; criterioId: number; peso: number; puntajeObtenido: number; puntajePonderado?: number; comentario?: string | null; }
export interface Evaluacion { id: number; practicaId: number; docenteId: number | null; fechaEvaluacion: string; notaFinal: number; condicion: string; estado: string; detalles: EvaluacionDetalle[]; }