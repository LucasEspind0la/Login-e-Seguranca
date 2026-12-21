import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

function comToken(req: HttpRequest<unknown>, token: string | null): HttpRequest<unknown> {
  return token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const ehRotaDeAuth = req.url.startsWith('/api/auth/');

  // As rotas de auth não levam o Bearer (usam corpo JSON ou o cookie)
  const requisicao = ehRotaDeAuth ? req : comToken(req, auth.accessToken());

  return next(requisicao).pipe(
    catchError((erro: HttpErrorResponse) => {
      if (erro.status !== 401 || ehRotaDeAuth) {
        return throwError(() => erro);
      }
      // Token expirou: renova uma vez e repete a requisição original
      return from(auth.renovar()).pipe(
        switchMap((ok) => (ok ? next(comToken(req, auth.accessToken())) : throwError(() => erro))),
      );
    }),
  );
};
