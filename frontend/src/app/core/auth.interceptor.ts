import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, finalize, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { UiService } from './ui.service';

/**
 * Interceptor funcional:
 * - anexa Authorization: Bearer <token> quando logado;
 * - controla o indicador global de loading;
 * - em 401 (fora das rotas de auth) limpa a sessao e redireciona ao login
 *   preservando a URL atual em ?returnUrl=.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const ui = inject(UiService);
  const router = inject(Router);
  const isAuthCall = /\/api\/auth\/(login|register)/.test(req.url);

  const token = auth.token;
  const request = token && !isAuthCall
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  ui.startLoading();
  return next(request).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 && !isAuthCall) {
        auth.logout();
        const returnUrl = router.url && router.url !== '/login' ? router.url : undefined;
        router.navigate(['/login'], { queryParams: returnUrl ? { returnUrl } : {} });
        ui.warning('Sessao expirada. Faca login novamente.');
      }
      return throwError(() => err);
    }),
    finalize(() => ui.stopLoading())
  );
};
