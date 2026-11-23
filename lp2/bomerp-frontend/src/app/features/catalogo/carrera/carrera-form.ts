import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CarreraService } from './carrera-service';

@Component({
  selector: 'app-carrera-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './carrera-form.html',
  styleUrl: './carrera-form.css',
})
export class CarreraForm {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(CarreraService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly error = signal('');
  protected readonly guardando = signal(false);
  protected readonly id = Number(this.route.snapshot.paramMap.get('id'));
  protected readonly editando = this.id > 0;

  protected readonly form = this.fb.nonNullable.group({
    codigo: ['', Validators.maxLength(20)],
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: ['', Validators.maxLength(200)],
    estado: ['ACTIVO', Validators.required],
  });

  constructor() {
    if (this.editando) {
      this.service.obtener(this.id).subscribe({
        next: (carrera) => this.form.patchValue({
          codigo: carrera.codigo,
          nombre: carrera.nombre,
          descripcion: carrera.descripcion ?? '',
          estado: carrera.estado,
        }),
        error: () => this.error.set('No se pudo cargar la carrera.'),
      });
    }
  }

  protected guardar(): void {
    if (this.form.invalid || this.guardando()) {
      this.form.markAllAsTouched();
      return;
    }

    this.guardando.set(true);
    this.error.set('');

    const datos = this.form.getRawValue();
    const solicitud = this.editando
      ? this.service.actualizar(this.id, datos)
      : this.service.crear(datos);

    solicitud.subscribe({
      next: () => this.router.navigate(['/catalogo/carreras']),
      error: (err) => {
        this.error.set(
          err.status === 409
            ? 'Ya existe una carrera con ese cÃ³digo.'
            : 'No se pudo guardar la carrera.'
        );
        this.guardando.set(false);
      },
    });
  }
}