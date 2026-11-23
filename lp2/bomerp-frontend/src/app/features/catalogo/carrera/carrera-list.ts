import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Carrera } from './carrera.model';
import { CarreraService } from './carrera-service';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-carrera-list',
  imports: [RouterLink],
  templateUrl: './carrera-list.html',
  styleUrl: './carrera-list.css',
})
export class CarreraList {
  private readonly service = inject(CarreraService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly carreras = signal<Carrera[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');

  constructor() {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set('');

    this.service.listar().subscribe({
      next: (datos) => {
        this.carreras.set(datos);
        this.cargando.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las carreras.');
        this.cargando.set(false);
      },
    });
  }

  protected async eliminar(carrera: Carrera): Promise<void> {
    if (!(await this.confirmacion.confirmar('la carrera', carrera.nombre))) return;

    this.service.eliminar(carrera.id).subscribe({
      next: () => this.cargar(),
      error: () => this.error.set('No se pudo eliminar la carrera.'),
    });
  }
}
