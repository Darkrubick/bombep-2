import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Estudiante } from '../../asistencia/estudiante/estudiante';
import { EstudianteHistorial } from '../historial/historial';

@Component({
  selector: 'app-estudiante-mis-asistencias',
  standalone: true,
  imports: [CommonModule, Estudiante, EstudianteHistorial],
  template: `
    <section class="mis-asistencias">
      <app-estudiante-asistencia></app-estudiante-asistencia>
      <app-estudiante-historial></app-estudiante-historial>
    </section>
  `,
  styles: [`.mis-asistencias { display: grid; gap: 1rem; }`],
})
export class EstudianteMisAsistencias {}