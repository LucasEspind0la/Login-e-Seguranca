import { Location } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ContaService } from '../auth/conta.service';

@Component({
  selector: 'app-confirmar-email',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao">
        <h1>Confirmar novo e-mail</h1>

        @if (!token) {
          <p class="alerta alerta--erro" role="alert">Link inválido.</p>
        } @else if (confirmado()) {
          <p class="alerta alerta--ok" role="status">
            E-mail alterado! Por segurança, todas as sessões foram encerradas. Entre de novo com o novo e-mail.
          </p>
          <a routerLink="/login" class="botao">Ir para o login</a>
        } @else {
          <p class="sub">Clique no botão abaixo para confirmar o novo e-mail da sua conta.</p>

          @if (erro()) {
            <p class="alerta alerta--erro" role="alert">{{ erro() }}</p>
          }

          <button type="button" (click)="confirmar()" [disabled]="carregando()">
            {{ carregando() ? 'Confirmando...' : 'Confirmar novo e-mail' }}
          </button>
        }

        <a routerLink="/login" class="voltar">Voltar para o login</a>
      </section>
    </main>
  `,
})
export class ConfirmarEmailComponent {
  private readonly contaService = inject(ContaService);
  private readonly location = inject(Location);

  // Lido uma vez e retirado da barra de endereço
  readonly token = inject(ActivatedRoute).snapshot.queryParamMap.get('token');

  readonly carregando = signal(false);
  readonly confirmado = signal(false);
  readonly erro = signal<string | null>(null);

  constructor() {
    if (this.token) {
      this.location.replaceState('/confirmar-email');
    }
  }

  async confirmar(): Promise<void> {
    if (!this.token || this.carregando()) {
      return;
    }
    this.carregando.set(true);
    this.erro.set(null);
    try {
      await this.contaService.confirmarTrocaEmail(this.token);
      this.confirmado.set(true);
    } catch (e) {
      const status = e instanceof HttpErrorResponse ? e.status : -1;
      this.erro.set(
        status === 400 ? 'Link inválido ou expirado. Peça a troca de novo pelo seu perfil.'
        : status === 429 ? 'Muitas tentativas. Aguarde um pouco e tente de novo.'
        : status === 0 ? 'Não foi possível conectar ao servidor.'
        : 'Erro inesperado. Tente novamente.',
      );
    } finally {
      this.carregando.set(false);
    }
  }
}
