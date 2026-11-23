import { Routes } from '@angular/router';
import { accesoDocente, accesoEstudiante, accesoGeneral } from './core/auth/role-guards';

export const routes: Routes = [
  {
    path: 'docente',
    canActivate: [accesoDocente],
    canActivateChild: [accesoDocente],
    loadComponent: () => import('./features/docente/layout/docente-layout').then(m => m.DocenteLayout),
    children: [
      { path: '', loadComponent: () => import('./features/docente/inicio/inicio').then(m => m.DocenteInicio) },
      { path: 'practicantes', loadComponent: () => import('./features/docente/practicantes/practicantes').then(m => m.DocentePracticantes) },
      { path: 'justificaciones', loadComponent: () => import('./features/docente/justificaciones/justificaciones').then(m => m.DocenteJustificaciones) },
      { path: 'evaluaciones', loadComponent: () => import('./features/docente/evaluaciones/evaluaciones').then(m => m.DocenteEvaluaciones) },
      { path: 'asistencias', loadComponent: () => import('./features/docente/asistencias/asistencias').then(m => m.DocenteAsistencias) },
      { path: 'asistencias/aprobar', loadComponent: () => import('./features/asistencia/aprobacion').then(m => m.Aprobacion) },
      { path: 'asistencias/reporte', loadComponent: () => import('./features/asistencia/reporte').then(m => m.ReporteAsistencias) },
      { path: 'seguimiento', loadComponent: () => import('./features/practicas/seguimiento/seguimiento').then(m => m.Seguimiento) },
      { path: 'documentacion', loadComponent: () => import('./features/practicas/documentacion/documentacion').then(m => m.Documentacion) },
    ],
  },
  {
    path: 'estudiante',
    canActivate: [accesoEstudiante],
    canActivateChild: [accesoEstudiante],
    loadComponent: () => import('./features/estudiante/layout/estudiante-layout').then(m => m.EstudianteLayout),
    children: [
      { path: '', loadComponent: () => import('./features/estudiante/inicio/inicio').then(m => m.EstudianteInicio) },
      { path: 'mi-practica', loadComponent: () => import('./features/estudiante/mi-practica/mi-practica').then(m => m.EstudianteMiPractica) },
      { path: 'asistencia', loadComponent: () => import('./features/asistencia/estudiante/estudiante').then(m => m.Estudiante) },
      { path: 'historial', loadComponent: () => import('./features/estudiante/historial/historial').then(m => m.EstudianteHistorial) },
      { path: 'mis-asistencias', loadComponent: () => import('./features/estudiante/mis-asistencias/mis-asistencias').then(m => m.EstudianteMisAsistencias) },
      { path: 'justificaciones', loadComponent: () => import('./features/estudiante/justificaciones/justificaciones').then(m => m.EstudianteJustificaciones) },
      { path: 'documentacion', loadComponent: () => import('./features/estudiante/documentacion/documentacion').then(m => m.EstudianteDocumentacion) },
      { path: 'evaluaciones', loadComponent: () => import('./features/estudiante/evaluaciones/evaluaciones').then(m => m.EstudianteEvaluaciones) },
    ],
  },
  {
    path: '',
    canActivate: [accesoGeneral],
    canActivateChild: [accesoGeneral],
    loadComponent: () => import('./core/layout/layout').then((m) => m.Layout),
    children: [
      { path: '', loadComponent: () => import('./core/inicio/inicio').then((m) => m.Inicio) },

      { path: 'asistencias', loadComponent: () => import('./features/asistencia/asistencia').then(m => m.Asistencia) },
      { path: 'control-asistencias', loadComponent: () => import('./features/admin/control-asistencias/control-asistencias').then(m => m.ControlAsistencias) },
      {
        path: 'asistencias/aprobar',
        canActivate: [accesoDocente],
        loadComponent: () => import('./features/asistencia/aprobacion').then(m => m.Aprobacion),
      },
      {
        path: 'asistencias/reporte',
        canActivate: [accesoDocente],
        loadComponent: () => import('./features/asistencia/reporte').then(m => m.ReporteAsistencias),
      },

      { path: 'practicas/seguimiento', loadComponent: () => import('./features/practicas/seguimiento/seguimiento').then(m => m.Seguimiento) },
      { path: 'practicas/documentacion', loadComponent: () => import('./features/practicas/documentacion/documentacion').then(m => m.Documentacion) },
      { path: 'practicas/expedientes', loadComponent: () => import('./features/practicas/expediente/expediente').then(m => m.ExpedienteComponent) },
      { path: 'practicas/evaluaciones', loadComponent: () => import('./features/practicas/evaluacion/evaluacion').then(m => m.EvaluacionComponent) },
      { path: 'practicas/convocatorias', loadComponent: () => import('./features/practicas/convocatoria/convocatoria').then(m => m.ConvocatoriaComponent) },

      { path: 'catalogo/carreras', loadComponent: () => import('./features/catalogo/carrera/carrera-list').then(m => m.CarreraList) },
      { path: 'catalogo/carreras/nueva', loadComponent: () => import('./features/catalogo/carrera/carrera-form').then(m => m.CarreraForm) },
      { path: 'catalogo/carreras/:id/editar', loadComponent: () => import('./features/catalogo/carrera/carrera-form').then(m => m.CarreraForm) },

      { path: 'catalogo/estudiantes', loadComponent: () => import('./features/catalogo/estudiante/estudiante-list').then((m) => m.EstudianteList) },
      { path: 'catalogo/docentes', loadComponent: () => import('./features/catalogo/docente/docente-list').then((m) => m.DocenteList) },
      { path: 'catalogo/empresas', loadComponent: () => import('./features/catalogo/empresa/empresa-list').then((m) => m.EmpresaList) },
      { path: 'catalogo/periodos', loadComponent: () => import('./features/catalogo/periodo/periodo-list').then((m) => m.PeriodoList) },
      { path: 'catalogo/modalidades', loadComponent: () => import('./features/catalogo/modalidad/modalidad-list').then((m) => m.ModalidadList) },
      { path: 'catalogo/criterios', loadComponent: () => import('./features/catalogo/criterio/criterio-list').then((m) => m.CriterioList) },

      { path: 'practicas', loadComponent: () => import('./features/practicas/practica/practica-list').then((m) => m.PracticaList) },
      { path: 'practicas/:id', loadComponent: () => import('./features/practicas/practica/practica-detalle').then((m) => m.PracticaDetalle) },
    ],
  },
  { path: '**', redirectTo: '' },
];
