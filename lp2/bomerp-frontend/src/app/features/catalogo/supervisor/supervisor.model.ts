export interface SupervisorEmpresa {
  id: number;
  usuarioId: string | null;
  empresaId: number | null;
  empresaNombre: string | null;
  nombres: string;
  apellidos: string | null;
  cargo: string | null;
  correoCorporativo: string;
  telefono: string | null;
  estado: string;
}

export interface SupervisorEmpresaRequest {
  empresaId: number | null;
  nombres: string;
  apellidos: string;
  cargo: string;
  correoCorporativo: string;
  telefono: string;
  estado: string;
  password: string | null;
}