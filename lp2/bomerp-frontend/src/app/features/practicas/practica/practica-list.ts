import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { PracticaService } from './practica-service';
import { Practica } from './practica.model';
import { EstudianteService } from '../../catalogo/estudiante/estudiante-service';
import { CarreraService } from '../../catalogo/carrera/carrera-service';
import { DocenteService } from '../../catalogo/docente/docente-service';
import { EmpresaService } from '../../catalogo/empresa/empresa-service';
import { ModalidadPracticaService } from '../../catalogo/modalidad/modalidad-service';
import { ModalidadPractica } from '../../catalogo/modalidad/modalidad.model';
import { Estudiante } from '../../catalogo/estudiante/estudiante.model';
import { Carrera } from '../../catalogo/carrera/carrera.model';
import { Docente } from '../../catalogo/docente/docente.model';
import { Empresa } from '../../catalogo/empresa/empresa.model';
import { ConfirmarEliminacionService } from '../../../shared/confirmar-eliminacion/confirmar-eliminacion';

@Component({
  selector: 'app-practica-list',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './practica-list.html',
  styleUrl: './practica-list.css',
})
export class PracticaList {
  private readonly service = inject(PracticaService);
  private readonly estudianteService = inject(EstudianteService);
  private readonly carreraService = inject(CarreraService);
  private readonly docenteService = inject(DocenteService);
  private readonly empresaService = inject(EmpresaService);
  private readonly modalidadService = inject(ModalidadPracticaService);
  private readonly confirmacion = inject(ConfirmarEliminacionService);

  protected readonly practicas = signal<Practica[]>([]);
  protected readonly estudiantes = signal<Estudiante[]>([]);
  protected readonly carreras = signal<Carrera[]>([]);
  protected readonly docentes = signal<Docente[]>([]);
  protected readonly empresas = signal<Empresa[]>([]);
  protected readonly modalidades = signal<ModalidadPractica[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly mensaje = signal('');
  protected readonly filtroTexto = signal('');
  protected readonly filtroEstado = signal('');
  protected readonly modalAbierto = signal(false);
  protected readonly guardando = signal(false);

  protected form = {
    estudianteId: null as number | null,
    carreraId: null as number | null,
    empresaId: null as number | null,
    modalidadId: null as number | null,
    docenteId: null as number | null,
    fechaInicio: '',
    fechaFin: null as string | null,
    supervisor: '',
    observaciones: '',
  };

  protected readonly resumen = computed(() => {
    const p = this.practicas();
    return {
      total: p.length,
      registradas: p.filter(x => x.estado === 'REGISTRADA').length,
      enCurso: p.filter(x => x.estado === 'EN_CURSO').length,
      finalizadas: p.filter(x => x.estado === 'FINALIZADA').length,
      anuladas: p.filter(x => x.estado === 'ANULADA').length,
    };
  });

  protected readonly filtradas = computed(() => {
    const q = this.filtroTexto().trim().toLowerCase();
    const est = this.filtroEstado();
    return this.practicas().filter(p => {
      if (est && p.estado !== est) return false;
      if (q) {
        const en = (p.estudianteNombre ?? '').toLowerCase();
        const cn = (p.carreraNombre ?? '').toLowerCase();
        const sup = (p.supervisor ?? '').toLowerCase();
        if (!en.includes(q) && !cn.includes(q) && !sup.includes(q)) return false;
      }
      return true;
    });
  });

  constructor() {
    this.cargar();
    this.estudianteService.listar().subscribe({ next: e => this.estudiantes.set(e) });
    this.carreraService.listar().subscribe({ next: c => this.carreras.set(c) });
    this.docenteService.listar().subscribe({ next: d => this.docentes.set(d.filter(x => x.estado === 'ACTIVO')) });
    this.empresaService.listar().subscribe({ next: e => this.empresas.set(e.filter(x => x.estado === 'ACTIVO')) });
    this.modalidadService.listar().subscribe({ next: m => this.modalidades.set(m.filter(x => x.estado === 'ACTIVO')) });
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set('');
    this.service.listar().subscribe({
      next: d => { this.practicas.set(d); this.cargando.set(false); },
      error: () => { this.error.set('No se pudieron cargar las prácticas.'); this.cargando.set(false); },
    });
  }

  protected abrirNueva(): void {
    this.form = {
      estudianteId: null, carreraId: null, empresaId: null, modalidadId: null, docenteId: null,
      fechaInicio: new Date().toISOString().substring(0, 10),
      fechaFin: null, supervisor: '', observaciones: '',
    };
    this.modalAbierto.set(true);
  }

  protected cerrar(): void { this.modalAbierto.set(false); }

  protected guardar(): void {
    if (this.guardando()) return;
    if (!this.form.estudianteId || !this.form.carreraId || !this.form.fechaInicio) {
      this.error.set('Estudiante, carrera y fecha de inicio son obligatorios.');
      return;
    }
    this.guardando.set(true);
    this.error.set('');
    const req = { ...this.form, detalles: [] } as any;
    this.service.crear(req).subscribe({
      next: () => {
        this.guardando.set(false);
        this.modalAbierto.set(false);
        this.mensaje.set('Práctica registrada.');
        setTimeout(() => this.mensaje.set(''), 3000);
        this.cargar();
      },
      error: e => {
        this.guardando.set(false);
        this.error.set(e?.error?.message ?? 'No se pudo registrar la práctica.');
      },
    });
  }

  protected async finalizar(p: Practica): Promise<void> {
    const ok = await this.confirmacion.confirmar('práctica', `${p.estudianteNombre} — finalizar`);
    if (!ok) return;
    this.service.finalizar(p.id).subscribe({
      next: () => { this.mensaje.set('Práctica finalizada.'); setTimeout(() => this.mensaje.set(''), 3000); this.cargar(); },
      error: e => this.error.set(e?.error?.message ?? 'No se pudo finalizar.'),
    });
  }

  protected async anular(p: Practica): Promise<void> {
    const ok = await this.confirmacion.confirmar('práctica', `${p.estudianteNombre} — anular`);
    if (!ok) return;
    this.service.anular(p.id).subscribe({
      next: () => { this.mensaje.set('Práctica anulada.'); setTimeout(() => this.mensaje.set(''), 3000); this.cargar(); },
      error: e => this.error.set(e?.error?.message ?? 'No se pudo anular.'),
    });
  }

  protected imprimirConstancia(p: Practica): void {
    const ventana = window.open('', '_blank');
    if (!ventana) return;
    ventana.document.write(`
      <html><head><title>Constancia de Culminación</title></head><body>
      <h1>Constancia de Culminación de Prácticas Preprofesionales</h1>
      <p>Se certifica que <strong>${p.estudianteNombre ?? ''}</strong> ha culminado satisfactoriamente
      su práctica preprofesional en <strong>${p.empresaNombre ?? 'la empresa asignada'}</strong>,
      carrera <strong>${p.carreraNombre ?? ''}</strong>, supervisor ${p.supervisor ?? '—'}.</p>
      <p>Horas acumuladas: ${p.horasAcumuladas ?? 0} / ${p.horasRequeridas ?? '—'}.</p>
      <p>Estado: ${p.estado}</p>
      </body></html>`);
    ventana.document.close();
    ventana.print();
  }

  protected claseEstado(estado: string): string {
    return estado.toLowerCase().replace('_', '-');
  }
}
