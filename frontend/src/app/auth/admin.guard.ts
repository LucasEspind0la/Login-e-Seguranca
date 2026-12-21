import { isPlatformBrowser } from '@angular/common';
import { PLATFORM_ID, inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Esconde a área /admin de quem não é ADMIN.
 * É só conforto visual: quem protege de verdade é o backend (403 em /api/admin/**).
 */
export const adminGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const noNavegador = isPlatformBrowser(inject(PLATFORM_ID));

  if (!noNavegador) {
    return true;
  }
  if (!auth.logado() && !(await auth.renovar())) {
    return router.createUrlTree(['/login']);
  }
  try {
    const usuario = await firstValueFrom(auth.me());
    return usuario.papel === 'ADMIN' ? true : router.createUrlTree(['/inicio']);
  } catch {
    return router.createUrlTree(['/login']);
  }
};
