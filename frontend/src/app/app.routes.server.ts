import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  // Rotas que dependem do navegador (sessão ou token na URL) renderizam só no cliente
  { path: 'inicio', renderMode: RenderMode.Client },
  { path: 'admin', renderMode: RenderMode.Client },
  { path: 'redefinir-senha', renderMode: RenderMode.Client },
  { path: 'verificar-email', renderMode: RenderMode.Client },
  { path: 'confirmar-email', renderMode: RenderMode.Client },
  { path: '**', renderMode: RenderMode.Prerender },
];
