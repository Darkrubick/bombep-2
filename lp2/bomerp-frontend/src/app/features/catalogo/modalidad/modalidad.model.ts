export interface ModalidadPractica {
  id: number;
  nombre: string;
  descripcion: string | null;
  horasMinimasRequeridas: number;
  estado: string;
}

export interface ModalidadPracticaRequest {
  nombre: string;
  descripcion: string;
  horasMinimasRequeridas: number;
  estado: string;
}