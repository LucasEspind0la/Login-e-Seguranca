import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ContaService } from '../auth/conta.service';

@Component({
  selector: 'app-cadastro',
  imports: [ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao">
        <h1>Criar conta</h1>

        @if (enviado()) {
          <p class="alerta alerta--ok" role="status">
            Quase lá! Se este e-mail puder ser usado, você vai receber um link para ativar a conta.
            O link vale por 24 horas.
          </p>
          <a routerLink="/login" class="botao">Ir para o login</a>
        } @else {
          <p class="sub">Preencha seus dados para criar a conta.</p>

          @if (erro()) {
            <p class="alerta alerta--erro" role="alert">{{ erro() }}</p>
          }

          <form [formGroup]="form" (ngSubmit)="cadastrar()" novalidate>
            <div class="campo">
              <label for="nome">Nome</label>
              <input id="nome" type="text" formControlName="nome" autocomplete="name" />
              @if (form.controls.nome.touched && form.controls.nome.invalid) {
                <small class="erro-campo">Informe seu nome.</small>
              }
            </div>

            <div class="campo">
              <label for="email">E-mail</label>
              <input id="email" type="email" formControlName="email" autocomplete="email" />
              @if (form.controls.email.touched && form.controls.email.invalid) {
                <small class="erro-campo">Informe um e-mail válido.</small>
              }
            </div>

            <div class="campo">
              <label for="senha">Senha</label>
              <input id="senha" type="password" formControlName="senha" autocomplete="new-password" />
              @if (form.controls.senha.touched && form.controls.senha.invalid) {
                <small class="erro-campo">A senha precisa ter entre 12 e 128 caracteres.</small>
              } @else {
                <small class="dica">Pelo menos 12 caracteres. Uma frase longa é uma ótima senha.</small>
              }
            </div>

            <div class="campo">
              <label for="confirmacao">Confirme a senha</label>
              <input id="confirmacao" type="password" formControlName="confirmacao" autocomplete="new-password" />
            </div>

            <button type="submit" [disabled]="carregando()">
              {{ carregando() ? 'Criando...' : 'Criar conta' }}
            </button>
          </form>
        }

        <a routerLink="/login" class="voltar">Já tenho conta</a>
      </section>
    </main>
  `,
})
export class CadastroComponent {
  private readonly fb = inject(FormBuilder);
  private readonly contaService = inject(ContaService);

  readonly carregando = signal(false);
  readonly enviado = signal(false);
  readonly erro = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    senha: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(128)]],
    confirmacao: ['', [Validators.required]],
  });

  async cadastrar(): Promise<void> {
    if (this.form.invalid || this.carregando()) {
      this.form.markAllAsTouched();
      return;
    }
    const { nome, email, senha, confirmacao } = this.form.getRawValue();
    if (senha !== confirmacao) {
      this.erro.set('As senhas não conferem.');
      return;
    }

    this.carregando.set(true);
    this.erro.set(null);
    try {
      await this.contaService.cadastrar(nome, email, senha);
      // Mesma mensagem exista ou não a conta: a tela não revela quem tem cadastro
      this.enviado.set(true);
    } catch (e) {
      const status = e instanceof HttpErrorResponse ? e.status : -1;
      this.erro.set(
        status === 400 ? 'Confira os dados informados.'
        : status === 429 ? 'Muitos cadastros a partir desta rede. Tente de novo mais tarde.'
        : status === 0 ? 'Não foi possível conectar ao servidor.'
        : 'Erro inesperado. Tente novamente.',
      );
    } finally {
      this.carregando.set(false);
    }
  }
}
