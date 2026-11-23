export interface Empresa {
  id: number;
  codigo: string;
  nombre: string;
  razonSocial: string | null;
  nombreComercial: string | null;
  ruc: string | null;
  email: string | null;
  telefono: string | null;
  direccion: string | null;
  ciudad: string | null;
  rubro: string | null;
  personaContacto: string | null;
  webUrl: string | null;
  codigoConvenio: string | null;
  tipoConvenio: string | null;
  fechaInicioConvenio: string | null;
  fechaFinConvenio: string | null;
  archivoConvenioUrl: string | null;
  vacantesTotales: number | null;
  vacantesDisponibles: number | null;
  estado: string;
}

export interface EmpresaRequest {
  codigo?: string | null;
  nombre: string;
  razonSocial?: string | null;
  nombreComercial?: string | null;
  ruc: string;
  email: string;
  telefono: string;
  direccion: string;
  ciudad?: string | null;
  rubro: string;
  personaContacto?: string | null;
  webUrl?: string | null;
  codigoConvenio?: string | null;
  tipoConvenio?: string | null;
  fechaInicioConvenio?: string | null;
  fechaFinConvenio?: string | null;
  archivoConvenioUrl?: string | null;
  vacantesTotales?: number | null;
  vacantesDisponibles?: number | null;
  estado: string;
}
