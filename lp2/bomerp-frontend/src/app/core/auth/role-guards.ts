import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { keycloak } from './keycloak';

export const esAdmin = (): boolean => keycloak.hasRealmRole('ADMIN');
export const esDocente = (): boolean => keycloak.hasRealmRole('DOCENTE');
export const esEstudiante = (): boolean => keycloak.hasRealmRole('ESTUDIANTE');

export const accesoGeneral: CanActivateFn = () => {
  const router = inject(Router);
  if (esEstudiante() && !esAdmin()) {
    return router.parseUrl('/estudiante');
  }
  if (esDocente() && !esAdmin()) {
    return router.parseUrl('/docente');
  }
  return true;
};

export const accesoEstudiante: CanActivateFn = () => {
  const router = inject(Router);
  if (esEstudiante()) return true;
  return router.parseUrl(esDocente() && !esAdmin() ? '/docente' : '/asistencias');
};

export const accesoAdmin: CanActivateFn = () => {
  const router = inject(Router);
  return esAdmin() ? true : router.parseUrl('/');
};

export const accesoDocente: CanActivateFn = () => {
  const router = inject(Router);
  if (esDocente() || esAdmin()) return true;
  return router.parseUrl(esEstudiante() ? '/estudiante' : '/');
};
