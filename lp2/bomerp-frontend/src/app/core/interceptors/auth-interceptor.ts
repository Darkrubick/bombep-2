import { environment } from '../../../environments/environment';
import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap } from 'rxjs';
import { inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';

const BACKEND_DEV = environment.apiBaseUrl;

function urlDelBackend(url: string): string {
  if (location.protocol === 'https:' && url.startsWith(`${BACKEND_DEV}/`)) {
    return url.slice(BACKEND_DEV.length);
  }
  return url;
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const url = urlDelBackend(req.url);

  if (!url.startsWith('/api/') && !url.startsWith(`${BACKEND_DEV}/`)) {
    return next(req);
  }

  const request = url === req.url ? req : req.clone({ url });

  return from(auth.actualizarToken()).pipe(
    switchMap((token) => {
      const conToken = token
        ? request.clone({
            setHeaders: {
              Authorization: `Bearer ${token}`,
            },
          })
        : request;

      return next(conToken);
    }),
  );
};
