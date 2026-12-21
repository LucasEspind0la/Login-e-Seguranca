import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService, UsuarioLogado } from '../auth/auth.service';
import { PerfilService } from '../auth/perfil.service';
import { TrocarEmailComponent } from './trocar-email';

type Aviso = { tipo: 'ok' | 'erro'; texto: string } | null;

function mensagemDoServidor(e: unknown, padrao: string): string {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) {
      return 'Não foi possível conectar ao servidor.';
    }
    if (typeof e.error?.mensagem === 'string') {
      return e.error.mensagem;
    }
  }
  return padrao;
}

@Component({
  selector: 'app-inicio',
  imports: [DatePipe, ReactiveFormsModule, RouterLink, TrocarEmailComponent],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao">
        @if (usuario(); as u) {
          <h1>Olá, {{ u.nome }}</h1>

          @if (u.papel === 'ADMIN') {
            <a routerLink="/admin" class="botao atalho-admin">Painel administrativo</a>
          }

          <dl class="dados">
            <dt>E-mail</dt>
            <dd>{{ u.email }}</dd>
            <dt>E-mail verificado</dt>
            <dd>{{ u.emailVerificado ? 'Sim' : 'Não' }}</dd>
            <dt>Papel</dt>
            <dd>{{ u.papel === 'ADMIN' ? 'Administrador' : 'Usuário' }}</dd>
            <dt>Último login</dt>
            <dd>{{ u.ultimoLoginEm | date: 'dd/MM/yyyy HH:mm' }}</dd>
          </dl>

          <h2>Alterar nome</h2>
          @if (avisoNome(); as a) {
            <p class="alerta" [class.alerta--ok]="a.tipo === 'ok'" [class.alerta--erro]="a.tipo === 'erro'">{{ a.texto }}</p>
          }
          <form [formGroup]="formNome" (ngSubmit)="salvarNome()" novalidate>
            <div class="campo">
              <label for="nome">Nome</label>
              <input id="nome" type="text" formControlName="nome" autocomplete="name" />
              @if (formNome.controls.nome.touched && formNome.controls.nome.invalid) {
                <small class="erro-campo">Informe seu nome.</small>
              }
            </div>
            <button type="submit" [disabled]="salvandoNome()">
              {{ salvandoNome() ? 'Salvando...' : 'Salvar nome' }}
            </button>
          </form>

          <h2>Alterar senha</h2>
          @if (avisoSenha(); as a) {
            <p class="alerta" [class.alerta--ok]="a.tipo === 'ok'" [class.alerta--erro]="a.tipo === 'erro'">{{ a.texto }}</p>
          }
          <form [formGroup]="formSenha" (ngSubmit)="salvarSenha()" novalidate>
            <div class="campo">
              <label for="senhaAtual">Senha atual</label>
              <input id="senhaAtual" type="password" formControlName="senhaAtual" autocomplete="current-password" />
            </div>
            <div class="campo">
              <label for="novaSenha">Nova senha</label>
              <input id="novaSenha" type="password" formControlName="novaSenha" autocomplete="new-password" />
              @if (formSenha.controls.novaSenha.touched && formSenha.controls.novaSenha.invalid) {
                <small class="erro-campo">A senha precisa ter entre 12 e 128 caracteres.</small>
              }
            </div>
            <div class="campo">
              <label for="confirmacao">Confirme a nova senha</label>
              <input id="confirmacao" type="password" formControlName="confirmacao" autocomplete="new-password" />
            </div>
            <button type="submit" [disabled]="salvandoSenha()">
              {{ salvandoSenha() ? 'Salvando...' : 'Alterar senha' }}
            </button>
          </form>

          <app-trocar-email />

          <button type="button" class="sair" (click)="sair()">Sair</button>
        } @else if (erro()) {
          <p class="alerta alerta--erro">{{ erro() }}</p>
        } @else {
          <p>Carregando...</p>
        }
      </section>
    </main>
  `,
})
export class InicioComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly perfil = inject(PerfilService);

  readonly usuario = signal<UsuarioLogado | null>(null);
  readonly erro = signal<string | null>(null);

  readonly avisoNome = signal<Aviso>(null);
  readonly avisoSenha = signal<Aviso>(null);
  readonly salvandoNome = signal(false);
  readonly salvandoSenha = signal(false);

  readonly formNome = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(120)]],
  });

  readonly formSenha = this.fb.nonNullable.group({
    senhaAtual: ['', [Validators.required, Validators.maxLength(128)]],
    novaSenha: ['', [Validators.required, Validators.minLength(12), Validators.maxLength(128)]],
    confirmacao: ['', [Validators.required]],
  });

  ngOnInit(): void {
    this.auth.me().subscribe({
      next: (u) => {
        this.usuario.set(u);
        this.formNome.setValue({ nome: u.nome });
      },
      error: () => this.erro.set('Não foi possível carregar seus dados.'),
    });
  }

  async salvarNome(): Promise<void> {
    if (this.formNome.invalid || this.salvandoNome()) {
      this.formNome.markAllAsTouched();
      return;
    }
    this.salvandoNome.set(true);
    this.avisoNome.set(null);
    try {
      const atualizado = await this.perfil.alterarNome(this.formNome.getRawValue().nome);
      this.usuario.set(atualizado);
      this.avisoNome.set({ tipo: 'ok', texto: 'Nome atualizado.' });
    } catch (e) {
      this.avisoNome.set({ tipo: 'erro', texto: mensagemDoServidor(e, 'Não foi possível salvar o nome.') });
    } finally {
      this.salvandoNome.set(false);
    }
  }

  async salvarSenha(): Promise<void> {
    if (this.formSenha.invalid || this.salvandoSenha()) {
      this.formSenha.markAllAsTouched();
      return;
    }
    const { senhaAtual, novaSenha, confirmacao } = this.formSenha.getRawValue();
    if (novaSenha !== confirmacao) {
      this.avisoSenha.set({ tipo: 'erro', texto: 'As senhas novas não conferem.' });
      return;
    }

    this.salvandoSenha.set(true);
    this.avisoSenha.set(null);
    try {
      await this.perfil.alterarSenha(senhaAtual, novaSenha);
      this.formSenha.reset();
      this.avisoSenha.set({ tipo: 'ok', texto: 'Senha alterada. Os outros dispositivos foram desconectados.' });
    } catch (e) {
      this.formSenha.controls.senhaAtual.reset();
      this.avisoSenha.set({ tipo: 'erro', texto: mensagemDoServidor(e, 'Não foi possível alterar a senha.') });
    } finally {
      this.salvandoSenha.set(false);
    }
  }

  sair(): void {
    void this.auth.logout();
  }
}
