import { HttpErrorResponse } from '@angular/common/http';
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        auth.iniciarSesion();
      } else if (error.status === 403) {
        console.warn('Acceso denegado:', req.url);
      } else if (error.status >= 500) {
        console.error('Error de servidor:', error.message);
      }
      return throwError(() => error);
    }),
  );
};
