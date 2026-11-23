import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Asistencia } from '../../asistencia/asistencia';
import { Aprobacion } from '../../asistencia/aprobacion';

@Component({
  selector: 'app-docente-asistencias',
  standalone: true,
  imports: [CommonModule, Asistencia, Aprobacion],
  template: `
    <section>
      <div class="tabs">
        <button (click)="tab='porAprobar'">Por aprobar</button>
        <button (click)="tab='historial'">Historial</button>
      </div>
      @if (tab === 'porAprobar') { <app-aprobacion></app-aprobacion> } @else { <app-asistencia></app-asistencia> }
    </section>
  `,
  styles: [`.tabs { display: flex; gap: .5rem; margin-bottom: 1rem; } button { padding: .5rem 1rem; }`],
})
export class DocenteAsistencias {
  tab = 'porAprobar';
}