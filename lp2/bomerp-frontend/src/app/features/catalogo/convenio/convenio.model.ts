export interface Convenio {
  id: number;
  codigoConvenio: string;
  empresaId: number | null;
  empresaNombre: string | null;
  tipoConvenio: string;
  fechaInicio: string;
  fechaVencimiento: string;
  archivoUrl: string | null;
  estado: string;
}

export interface ConvenioRequest {
  codigoConvenio?: string | null;
  empresaId: number | null;
  tipoConvenio: string;
  fechaInicio: string;
  fechaVencimiento: string;
  archivoUrl: string;
  estado: string;
}