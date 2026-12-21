import { isPlatformBrowser } from '@angular/common';
import { PLATFORM_ID, inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const noNavegador = isPlatformBrowser(inject(PLATFORM_ID));

  // No servidor (SSR) não existe o cookie do usuário: a decisão fica para o navegador
  if (!noNavegador) {
    return true;
  }

  // Já tem token na memória, ou consegue recuperar a sessão pelo cookie (ex.: depois de um F5)
  if (auth.logado() || (await auth.renovar())) {
    return true;
  }
  return router.createUrlTree(['/login']);
};
