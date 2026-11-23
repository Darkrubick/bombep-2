export interface DocumentoPractica {
  id: number;
  practicaId: number;
  nombre: string;
  descripcion: string | null;
  archivoNombre: string | null;
  estado: string;
  fecha: string;
}

export interface SeguimientoPractica {
  id: number;
  practicaId: number;
  fecha: string;
  estado: string;
  observaciones: string | null;
  supervisor: string | null;
}