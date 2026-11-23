import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { environment } from '../../../../environments/environment';
import { PracticaService } from './practica-service';
import { Practica } from './practica.model';
import { DocumentoPracticaService } from './documento-practica-service';
import { SeguimientoPracticaService } from './seguimiento-practica-service';
import { DocumentoPractica, SeguimientoPractica } from './practica-detalle.model';
import mammoth from 'mammoth';

@Component({
  selector: 'app-practica-detalle',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  template: `
    <section class="detalle">
      <div class="nav-sup">
        <a routerLink="/practicas" class="volver">← Volver a Prácticas</a>
      </div>

      <header class="cabecera">
        <div class="cabecera-info">
          <span class="etiqueta">EXPEDIENTE DE PRÁCTICA PROFESIONAL</span>
          <h1>{{ practica()?.estudianteNombre || ('Práctica #' + practicaId) }}</h1>
          <p>{{ practica()?.carreraNombre ?? 'Carrera' }} | {{ practica()?.empresaNombre ?? 'Empresa por asignar' }}</p>
        </div>
        @if (practica()) {
          <div class="cabecera-estado">
            <span class="badge-estado badge-{{ (practica()?.estado || '').toLowerCase() }}">{{ practica()?.estado }}</span>
            <small>Código #{{ practicaId }}</small>
          </div>
        }
      </header>

      @if (mensaje()) { <div class="alerta ok">{{ mensaje() }}</div> }
      @if (error()) { <div class="alerta error">{{ error() }}</div> }

      @if (practica()) {
        <section class="tarjeta-resumen">
          <div class="resumen-grid">
            <div class="campo">
              <span class="etq">Estudiante</span>
              <strong>{{ practica()?.estudianteNombre }}</strong>
            </div>
            <div class="campo">
              <span class="etq">Carrera</span>
              <strong>{{ practica()?.carreraNombre ?? '—' }}</strong>
            </div>
            <div class="campo">
              <span class="etq">Empresa</span>
              <strong>{{ practica()?.empresaNombre ?? '—' }}</strong>
            </div>
            <div class="campo">
              <span class="etq">Supervisor Empresa</span>
              <strong>{{ practica()?.supervisor || 'No especificado' }}</strong>
            </div>
            <div class="campo">
              <span class="etq">Docente Tutor / Supervisor</span>
              <strong>{{ practica()?.docenteNombre ?? '—' }}</strong>
            </div>
            <div class="campo">
              <span class="etq">Periodo</span>
              <strong>{{ practica()?.fechaInicio | date:'dd/MM/yyyy' }} — {{ practica()?.fechaFin ? (practica()?.fechaFin | date:'dd/MM/yyyy') : 'En curso' }}</strong>
            </div>
          </div>

          <div class="progreso-horas">
            <div class="progreso-cab">
              <span>Horas Acumuladas</span>
              <strong>{{ practica()?.horasAcumuladas || 0 }} / {{ practica()?.horasRequeridas || 0 }} hrs ({{ porcentajeHoras() }}%)</strong>
            </div>
            <div class="barra-fondo">
              <div class="barra-relleno" [style.width.%]="porcentajeHoras()"></div>
            </div>
          </div>

          <div class="acciones-flujo">
            <span class="acciones-titulo">Acciones de ciclo de vida:</span>
            <div class="botones-grupo">
              @if (practica()?.estado === 'REGISTRADA') {
                <button type="button" class="btn btn-iniciar" (click)="iniciarPractica()">▶️ Iniciar Práctica</button>
              }
              @if (practica()?.estado === 'EN_CURSO') {
                <button type="button" class="btn btn-finalizar" (click)="finalizarPractica()">✅ Finalizar Práctica</button>
              }
              @if (practica()?.estado !== 'ANULADA' && practica()?.estado !== 'FINALIZADA') {
                <button type="button" class="btn btn-anular" (click)="anularPractica()">⚠️ Anular</button>
              }
              <button type="button" class="btn btn-pdf" (click)="generarPdf('carta')">📄 Carta de Presentación</button>
              <button type="button" class="btn btn-pdf" (click)="generarPdf('acta')">📑 Acta de Culminación</button>
              <button type="button" class="btn btn-pdf" (click)="generarPdf('constancia')">🎓 Constancia Oficial</button>
            </div>
          </div>
        </section>
      }

      <div class="paneles">
        <section class="panel">
          <div class="panel-titulo">
            <h2>Documentación de Práctica</h2>
            <span>{{ documentos().length }} documento(s)</span>
          </div>

          <form class="formulario" (ngSubmit)="crearDoc()">
            <label>Nombre del documento
              <input [(ngModel)]="docNombre" name="docNombre" placeholder="Ej. Carta de Aceptación, Plan de Trabajo" required />
            </label>
            <label>Estado de revisión
              <select [(ngModel)]="docEstado" name="docEstado">
                <option value="PENDIENTE">PENDIENTE</option>
                <option value="APROBADO">APROBADO</option>
                <option value="OBSERVADO">OBSERVADO</option>
              </select>
            </label>
            <label>Archivo adjunto
              <input type="file" (change)="onFile($event)" />
            </label>
            <button class="primario" type="submit" [disabled]="!docNombre.trim()">+ Agregar documento</button>
          </form>

          @if (documentos().length) {
            <ul class="lista">
              @for (d of documentos(); track d.id) {
                <li>
                  <button type="button" class="enlace" (click)="verDocumento(d.id)">📄 {{ d.nombre }}</button>
                  <span class="badge badge-doc-{{ (d.estado || '').toLowerCase() }}">{{ d.estado }}</span>
                  <button type="button" class="eliminar" (click)="eliminarDoc(d.id)" title="Eliminar documento">×</button>
                </li>
              }
            </ul>
          } @else {
            <p class="vacio">No hay documentos cargados para esta práctica.</p>
          }
        </section>

        <section class="panel">
          <div class="panel-titulo">
            <h2>Seguimiento y Tutoría</h2>
            <span>{{ seguimientos().length }} registro(s)</span>
          </div>

          <form class="formulario" (ngSubmit)="crearSeg()">
            <label>Estado del avance
              <select [(ngModel)]="segEstado" name="segEstado">
                <option value="EN_PROGRESO">EN_PROGRESO</option>
                <option value="SATISFACTORIO">SATISFACTORIO</option>
                <option value="OBSERVADO">OBSERVADO</option>
                <option value="COMPLETADO">COMPLETADO</option>
              </select>
            </label>
            <label>Observaciones del tutor
              <textarea [(ngModel)]="segObs" name="segObs" rows="2" placeholder="Notas sobre el desempeño del practicante"></textarea>
            </label>
            <button class="primario" type="submit">+ Registrar avance</button>
          </form>

          @if (seguimientos().length) {
            <ul class="lista">
              @for (s of seguimientos(); track s.id) {
                <li class="seguimiento-item">
                  <div class="seg-header">
                    <strong class="seg-badge">{{ s.estado }}</strong>
                    <small>{{ s.fecha | date:'dd/MM/yyyy HH:mm' }}</small>
                  </div>
                  @if (s.observaciones) { <p class="seg-obs">{{ s.observaciones }}</p> }
                </li>
              }
            </ul>
          } @else {
            <p class="vacio">Sin seguimientos registrados.</p>
          }
        </section>
      </div>

      @if (docModal() || docHtml()) {
        <div class="modal-overlay" (click)="cerrarDocumento()">
          <div class="modal-contenido" (click)="$event.stopPropagation()">
            <header class="modal-cab">
              <h3>Visor de Archivo</h3>
              <button type="button" class="modal-cerrar" (click)="cerrarDocumento()">×</button>
            </header>
            <div class="modal-body">
              @if (docHtml()) { <div class="modal-html" [innerHTML]="docHtml()"></div> }
              @else if (esImagen()) { <img [src]="docModal()" class="modal-imagen" alt="Vista previa"> }
              @else { <iframe [src]="docModal()" class="modal-frame"></iframe> }
            </div>
          </div>
        </div>
      }
    </section>
  `,
  styles: [`
    :host { display: block; color: #1e293b; }
    .detalle { max-width: 1100px; margin: 0 auto; padding: 1.5rem 1rem; }
    .nav-sup { margin-bottom: 1rem; }
    .volver { color: #1e40af; text-decoration: none; font-weight: 600; font-size: .9rem; display: inline-flex; align-items: center; gap: .4rem; }
    .volver:hover { text-decoration: underline; }

    .cabecera { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 1rem; padding: 24px 28px; border-radius: 14px; color: white; background: linear-gradient(115deg, #0f172a, #1e3a8a 60%, #0369a1); box-shadow: 0 10px 25px -5px rgba(15, 23, 42, .3); }
    .etiqueta { font-size: 11px; letter-spacing: .12em; font-weight: 700; color: #93c5fd; }
    .cabecera h1 { margin: 6px 0 4px; font-size: 1.7rem; }
    .cabecera p { margin: 0; color: #e2e8f0; font-size: .95rem; }
    .cabecera-estado { text-align: right; display: flex; flex-direction: column; align-items: flex-end; gap: .35rem; }
    .cabecera-estado small { color: #cbd5e1; }

    .badge-estado { padding: .35rem .85rem; border-radius: 9999px; font-size: .75rem; font-weight: 800; letter-spacing: .05em; text-transform: uppercase; }
    .badge-registrada { background: #dbeafe; color: #1e40af; }
    .badge-en_curso, .badge-en-curso { background: #dcfce7; color: #166534; }
    .badge-finalizada { background: #e0e7ff; color: #3730a3; }
    .badge-anulada { background: #fee2e2; color: #991b1b; }

    .alerta { padding: 1rem 1.25rem; border-radius: 10px; margin-top: 1rem; font-weight: 500; font-size: .92rem; }
    .alerta.ok { background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0; }
    .alerta.error { background: #fef2f2; color: #991b1b; border: 1px solid #fecaca; }

    .tarjeta-resumen { margin-top: 1.25rem; padding: 22px 26px; border: 1px solid #e2e8f0; border-radius: 14px; background: white; box-shadow: 0 4px 15px -1px rgba(0,0,0,.05); display: grid; gap: 1.25rem; }
    .resumen-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem; }
    .campo { display: flex; flex-direction: column; gap: .2rem; }
    .campo .etq { font-size: .75rem; color: #64748b; font-weight: 600; text-transform: uppercase; letter-spacing: .04em; }
    .campo strong { font-size: .95rem; color: #0f172a; }

    .progreso-horas { background: #f8fafc; padding: 1rem 1.25rem; border-radius: 10px; border: 1px solid #e2e8f0; }
    .progreso-cab { display: flex; justify-content: space-between; font-size: .88rem; margin-bottom: .5rem; }
    .progreso-cab span { color: #475569; font-weight: 600; }
    .barra-fondo { width: 100%; height: 10px; background: #e2e8f0; border-radius: 9999px; overflow: hidden; }
    .barra-relleno { height: 100%; background: linear-gradient(90deg, #2563eb, #10b981); border-radius: 9999px; transition: width .4s ease; }

    .acciones-flujo { display: flex; flex-direction: column; gap: .6rem; padding-top: .75rem; border-top: 1px solid #f1f5f9; }
    .acciones-titulo { font-size: .8rem; font-weight: 700; color: #475569; text-transform: uppercase; letter-spacing: .04em; }
    .botones-grupo { display: flex; flex-wrap: wrap; gap: .6rem; }
    .btn { padding: .55rem 1rem; border: 1px solid transparent; border-radius: 8px; font: inherit; font-size: .84rem; font-weight: 600; cursor: pointer; transition: all .15s ease; display: inline-flex; align-items: center; gap: .35rem; }
    .btn-iniciar { background: #10b981; color: white; }
    .btn-iniciar:hover { background: #059669; }
    .btn-finalizar { background: #2563eb; color: white; }
    .btn-finalizar:hover { background: #1d4ed8; }
    .btn-anular { background: #fff1f2; color: #be123c; border-color: #fecdd3; }
    .btn-anular:hover { background: #ffe4e6; }
    .btn-pdf { background: #f8fafc; color: #334155; border-color: #cbd5e1; }
    .btn-pdf:hover { background: #e2e8f0; color: #0f172a; }

    .paneles { display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 1.25rem; margin-top: 1.25rem; }
    .panel { padding: 22px; border: 1px solid #e2e8f0; border-radius: 14px; background: white; box-shadow: 0 4px 15px -1px rgba(0,0,0,.05); }
    .panel-titulo { display: flex; align-items: baseline; justify-content: space-between; gap: .75rem; padding-bottom: 12px; border-bottom: 1px solid #f1f5f9; }
    .panel-titulo h2 { margin: 0; color: #0f172a; font-size: 1.15rem; font-weight: 700; }
    .panel-titulo span { color: #64748b; font-size: .8rem; }

    .formulario { display: grid; gap: .75rem; margin: 16px 0 20px; }
    .formulario label { display: grid; gap: .35rem; font-size: .82rem; font-weight: 600; color: #334155; }
    .formulario input, .formulario select, .formulario textarea { box-sizing: border-box; width: 100%; padding: .6rem .75rem; border: 1px solid #cfdbe8; border-radius: 8px; font: inherit; font-size: .88rem; }
    .primario { padding: .65rem 1rem; border: 0; border-radius: 8px; background: #1e40af; color: white; font: inherit; font-weight: 600; cursor: pointer; transition: background .15s ease; }
    .primario:hover:not(:disabled) { background: #1e3a8a; }
    .primario:disabled { opacity: .5; cursor: not-allowed; }

    .lista { list-style: none; margin: 0; padding: 0; display: grid; gap: .5rem; }
    .lista li { display: flex; align-items: center; justify-content: space-between; gap: .6rem; padding: .65rem .85rem; border: 1px solid #f1f5f9; border-radius: 8px; background: #f8fafc; }
    .enlace { flex: 1; min-width: 0; padding: 0; border: 0; background: none; color: #1e40af; font: inherit; font-weight: 600; font-size: .88rem; text-align: left; cursor: pointer; }
    .enlace:hover { text-decoration: underline; }
    .badge { padding: .2rem .55rem; border-radius: 9999px; font-size: .72rem; font-weight: 700; white-space: nowrap; }
    .badge-doc-pendiente { background: #fef3c7; color: #92400e; }
    .badge-doc-aprobado { background: #dcfce7; color: #166534; }
    .badge-doc-observado { background: #fee2e2; color: #991b1b; }

    .eliminar { width: 28px; height: 28px; border: 1px solid #fecaca; border-radius: 6px; background: white; color: #dc2626; font-size: 1.1rem; line-height: 1; cursor: pointer; }
    .eliminar:hover { background: #fee2e2; }

    .seguimiento-item { display: flex; flex-direction: column !important; align-items: stretch !important; gap: .35rem; }
    .seg-header { display: flex; justify-content: space-between; align-items: center; }
    .seg-badge { font-size: .8rem; color: #1e40af; }
    .seg-obs { margin: 0; font-size: .85rem; color: #475569; }

    .vacio { margin: 0; padding: 1.5rem; text-align: center; color: #94a3b8; font-style: italic; background: #f8fafc; border-radius: 8px; }

    .modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,.6); backdrop-filter: blur(2px); display: grid; place-items: center; z-index: 1000; padding: 1rem; }
    .modal-contenido { background: white; border-radius: 12px; max-width: 900px; width: 100%; max-height: 90vh; display: flex; flex-direction: column; overflow: hidden; box-shadow: 0 25px 50px -12px rgba(0,0,0,.25); }
    .modal-cab { display: flex; justify-content: space-between; align-items: center; padding: 1rem 1.25rem; border-bottom: 1px solid #e2e8f0; }
    .modal-cab h3 { margin: 0; font-size: 1.1rem; color: #0f172a; }
    .modal-cerrar { background: none; border: 0; font-size: 1.5rem; color: #64748b; cursor: pointer; }
    .modal-body { padding: 1.25rem; overflow: auto; flex: 1; }
    .modal-frame { width: 100%; height: 70vh; border: 0; }
    .modal-imagen { max-width: 100%; max-height: 70vh; object-fit: contain; margin: 0 auto; display: block; }
  `]
})
export class PracticaDetalle implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly http = inject(HttpClient);
  private readonly practicaService = inject(PracticaService);
  private readonly docService = inject(DocumentoPracticaService);
  private readonly segService = inject(SeguimientoPracticaService);

  practicaId = 0;
  practica = signal<Practica | null>(null);
  documentos = signal<DocumentoPractica[]>([]);
  seguimientos = signal<SeguimientoPractica[]>([]);
  mensaje = signal('');
  error = signal('');

  docModal = signal('');
  docHtml = signal('');
  esImagen = signal(false);
  docNombre = '';
  docEstado = 'PENDIENTE';
  selectedFile: File | null = null;
  segEstado = 'EN_PROGRESO';
  segObs = '';

  ngOnInit() {
    this.practicaId = Number(this.route.snapshot.paramMap.get('id'));
    this.cargar();
  }

  onFile(event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files && input.files.length ? input.files[0] : null;
  }

  cargar() {
    this.practicaService.obtener(this.practicaId).subscribe({
      next: p => this.practica.set(p),
      error: () => this.error.set('No se pudo cargar la información de la práctica.')
    });
    this.docService.listar(this.practicaId).subscribe(d => this.documentos.set(d));
    this.segService.listar(this.practicaId).subscribe(s => this.seguimientos.set(s));
  }

  porcentajeHoras(): number {
    const p = this.practica();
    if (!p || !p.horasRequeridas) return 0;
    return Math.min(100, Math.round(((p.horasAcumuladas || 0) * 100) / p.horasRequeridas));
  }

  iniciarPractica() {
    this.practicaService.iniciar(this.practicaId).subscribe({
      next: () => { this.mensaje.set('Práctica iniciada formalmente.'); setTimeout(() => this.mensaje.set(''), 4000); this.cargar(); },
      error: e => this.error.set(e?.error?.message || 'No se pudo iniciar la práctica.')
    });
  }

  finalizarPractica() {
    this.practicaService.finalizar(this.practicaId).subscribe({
      next: () => { this.mensaje.set('Práctica marcada como finalizada.'); setTimeout(() => this.mensaje.set(''), 4000); this.cargar(); },
      error: e => this.error.set(e?.error?.message || 'No se pudo finalizar la práctica.')
    });
  }

  anularPractica() {
    this.practicaService.anular(this.practicaId).subscribe({
      next: () => { this.mensaje.set('Práctica anulada.'); setTimeout(() => this.mensaje.set(''), 4000); this.cargar(); },
      error: e => this.error.set(e?.error?.message || 'No se pudo anular la práctica.')
    });
  }

  generarPdf(tipo: 'carta' | 'acta' | 'constancia') {
    const fn = tipo === 'carta'
      ? this.practicaService.generarCartaPdf(this.practicaId)
      : (tipo === 'acta' ? this.practicaService.generarActaPdf(this.practicaId) : this.practicaService.generarConstanciaPdf(this.practicaId));

    fn.subscribe({
      next: res => {
        const fullUrl = `${environment.apiBaseUrl}/api/v1/archivos/${res.archivoUrl}`;
        window.open(fullUrl, '_blank');
        this.mensaje.set(`Documento PDF (${res.nombre}) generado con éxito.`);
        setTimeout(() => this.mensaje.set(''), 4000);
      },
      error: e => this.error.set(e?.error?.message || 'Error al generar el documento PDF.')
    });
  }

  crearDoc() {
    if (this.selectedFile) {
      this.docService.subir(this.practicaId, this.docNombre, '', this.docEstado, this.selectedFile).subscribe(() => { this.docNombre=''; this.selectedFile=null; this.cargar(); });
    } else {
      this.docService.crear(this.practicaId, { nombre: this.docNombre, estado: this.docEstado }).subscribe(() => { this.docNombre=''; this.cargar(); });
    }
  }

  eliminarDoc(id: number) {
    this.docService.eliminar(this.practicaId, id).subscribe(() => this.cargar());
  }

  async verDocumento(docId: number) {
    const doc = this.documentos().find(d => d.id === docId);
    this.http.get(`${environment.apiBaseUrl}/api/v1/practicas/${this.practicaId}/documentos/${docId}/archivo`, { responseType: 'blob' }).subscribe({
      next: async blob => {
        if (this.docModal()) URL.revokeObjectURL(this.docModal());
        this.docModal.set('');
        this.docHtml.set('');
        this.esImagen.set(false);
        const nombre = doc?.archivoNombre?.toLowerCase() ?? '';
        if (nombre.endsWith('.docx')) {
          const buffer = await blob.arrayBuffer();
          const result = await mammoth.convertToHtml({ arrayBuffer: buffer });
          this.docHtml.set(result.value);
        } else if (/\.(png|jpe?g|gif|webp|bmp)$/i.test(nombre)) {
          this.esImagen.set(true);
          this.docModal.set(URL.createObjectURL(blob));
        } else {
          this.docModal.set(URL.createObjectURL(blob));
        }
      },
      error: () => this.error.set('No se pudo visualizar el archivo seleccionado.')
    });
  }

  cerrarDocumento() {
    if (this.docModal()) { URL.revokeObjectURL(this.docModal()); this.docModal.set(''); }
    this.docHtml.set('');
    this.esImagen.set(false);
  }

  crearSeg() {
    this.segService.crear(this.practicaId, { estado: this.segEstado, observaciones: this.segObs }).subscribe(() => { this.segObs=''; this.cargar(); });
  }
}
