import { Location } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { SenhaService, mensagemDeErro } from '../auth/senha.service';

@Component({
  selector: 'app-redefinir-senha',
  imports: [ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao">
        <h1>Criar nova senha</h1>

        @if (!token) {
          <p class="alerta alerta--erro" role="alert">Link inválido. Peça um novo link de redefinição.</p>
          <a routerLink="/esqueci-a-senha" class="botao">Pedir novo link</a>
        } @else if (concluido()) {
          <p class="alerta alerta--ok" role="status">
            Senha alterada. Por segurança, todas as sessões abertas foram encerradas.
          </p>
          <a routerLink="/login" class="botao">Ir para o login</a>
        } @else {
          <p class="sub">Escolha uma senha nova com pelo menos 12 caracteres.</p>

          @if (erro()) {
            <p class="alerta alerta--erro" role="alert">{{ erro() }}</p>
          }

          <form [formGroup]="form" (ngSubmit)="salvar()" novalidate>
            <div class="campo">
              <label for="novaSenha">Nova senha</label>
              <input id="novaSenha" type="password" formControlName="novaSenha" autocomplete="new-password" />
              @if (form.controls.novaSenha.touched && form.controls.novaSenha.invalid) {
                <small class="erro-campo">A senha precisa ter entre 12 e 128 caracteres.</small>
              } @else {
                <small class="dica">Dica: uma frase longa é mais forte e mais fácil de lembrar.</small>
              }
            </div>
            <div class="campo">
              <label for="confirmacao">Confirme a nova senha</label>
              <input id="confirmacao" type="password" formControlName="confirmacao" autocomplete="new-password" />
            </div>
            <button type="submit" [disabled]="carregando()">
              {{ carregando() ? 'Salvando...' : 'Salvar nova senha' }}
            </button>
          </form>
        }

        <a routerLink="/login" class="voltar">Voltar para o login</a>
      </section>
    </main>
  `,
})
export class RedefinirSenhaComponent {
  private readonly fb = inject(FormBuilder);
  private readonly senhaService = inject(SenhaService);
  private readonly location = inject(Location);

  // O token é lido uma vez e retirado da barra de endereço, para não ficar no histórico do navegador
  readonly token = inject(ActivatedRoute).snapshot.queryParamMap.get('token');

  readonly carregando = signal(false);
  readonly concluido = signal(false);
  readonly erro = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    novaSenha: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(128)]],
    confirmacao: ['', [Validators.required]],
  });

  constructor() {
    if (this.token) {
      this.location.replaceState('/redefinir-senha');
    }
  }

  async salvar(): Promise<void> {
    if (this.form.invalid || this.carregando() || !this.token) {
      this.form.markAllAsTouched();
      return;
    }
    const { novaSenha, confirmacao } = this.form.getRawValue();
    if (novaSenha !== confirmacao) {
      this.erro.set('As senhas não conferem.');
      return;
    }

    this.carregando.set(true);
    this.erro.set(null);
    try {
      await this.senhaService.redefinir(this.token, novaSenha);
      this.concluido.set(true);
    } catch (e) {
      this.erro.set(mensagemDeErro(e));
    } finally {
      this.carregando.set(false);
    }
  }
}
