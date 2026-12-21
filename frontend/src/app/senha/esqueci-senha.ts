import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { SenhaService, mensagemDeErro } from '../auth/senha.service';

@Component({
  selector: 'app-esqueci-senha',
  imports: [ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao">
        <h1>Esqueci a senha</h1>

        @if (enviado()) {
          <p class="alerta alerta--ok" role="status">
            Se existir uma conta com este e-mail, você vai receber um link para criar uma nova senha.
            O link vale por 30 minutos.
          </p>
        } @else {
          <p class="sub">Informe o e-mail da sua conta. Vamos enviar um link para criar uma nova senha.</p>

          @if (erro()) {
            <p class="alerta alerta--erro" role="alert">{{ erro() }}</p>
          }

          <form [formGroup]="form" (ngSubmit)="enviar()" novalidate>
            <div class="campo">
              <label for="email">E-mail</label>
              <input id="email" type="email" formControlName="email" autocomplete="username" />
              @if (form.controls.email.touched && form.controls.email.invalid) {
                <small class="erro-campo">Informe um e-mail válido.</small>
              }
            </div>
            <button type="submit" [disabled]="carregando()">
              {{ carregando() ? 'Enviando...' : 'Enviar link' }}
            </button>
          </form>
        }

        <a routerLink="/login" class="voltar">Voltar para o login</a>
      </section>
    </main>
  `,
})
export class EsqueciSenhaComponent {
  private readonly fb = inject(FormBuilder);
  private readonly senhaService = inject(SenhaService);

  readonly carregando = signal(false);
  readonly enviado = signal(false);
  readonly erro = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
  });

  async enviar(): Promise<void> {
    if (this.form.invalid || this.carregando()) {
      this.form.markAllAsTouched();
      return;
    }
    this.carregando.set(true);
    this.erro.set(null);
    try {
      await this.senhaService.solicitarRedefinicao(this.form.getRawValue().email);
      // Mesma mensagem exista ou não a conta: a tela também não revela quem tem cadastro
      this.enviado.set(true);
    } catch (e) {
      this.erro.set(mensagemDeErro(e));
    } finally {
      this.carregando.set(false);
    }
  }
}
