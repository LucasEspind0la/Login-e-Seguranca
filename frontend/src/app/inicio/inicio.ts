import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { AuthService, UsuarioLogado } from '../auth/auth.service';

@Component({
  selector: 'app-inicio',
  imports: [DatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <main class="inicio">
      <section class="cartao">
        @if (usuario(); as u) {
          <h1>Olá, {{ u.nome }}</h1>
          <dl>
            <dt>E-mail</dt>
            <dd>{{ u.email }}</dd>
            <dt>E-mail verificado</dt>
            <dd>{{ u.emailVerificado ? 'Sim' : 'Não' }}</dd>
            <dt>Último login</dt>
            <dd>{{ u.ultimoLoginEm | date: 'dd/MM/yyyy HH:mm' }}</dd>
          </dl>
          <button type="button" (click)="sair()">Sair</button>
        } @else if (erro()) {
          <p class="erro">{{ erro() }}</p>
        } @else {
          <p>Carregando...</p>
        }
      </section>
    </main>
  `,
  styles: `
    .inicio { min-height: 100vh; display: grid; place-items: center; background: #f4f7f5; font-family: system-ui, sans-serif; }
    .cartao { background: #fff; padding: 2rem 2.5rem; border-radius: 12px; box-shadow: 0 4px 20px rgb(0 0 0 / 8%); min-width: 320px; }
    h1 { margin: 0 0 1.25rem; color: #1f4d3a; }
    dl { display: grid; grid-template-columns: auto 1fr; gap: .5rem 1rem; margin: 0 0 1.5rem; }
    dt { color: #5b6b63; }
    dd { margin: 0; font-weight: 600; }
    button { width: 100%; padding: .75rem; border: 0; border-radius: 8px; background: #1f4d3a; color: #fff; font-weight: 600; cursor: pointer; }
    .erro { color: #b3261e; }
  `,
})
export class InicioComponent implements OnInit {
  private readonly auth = inject(AuthService);

  readonly usuario = signal<UsuarioLogado | null>(null);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.auth.me().subscribe({
      next: (u) => this.usuario.set(u),
      error: () => this.erro.set('Não foi possível carregar seus dados.'),
    });
  }

  sair(): void {
    void this.auth.logout();
  }
}
