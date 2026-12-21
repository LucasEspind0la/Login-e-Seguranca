import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  // Página protegida: renderiza só no navegador (o servidor não tem a sessão do usuário)
  { path: 'inicio', renderMode: RenderMode.Client },
  { path: '**', renderMode: RenderMode.Prerender },
];
