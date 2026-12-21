import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { PerfilService } from '../auth/perfil.service';

type Aviso = { tipo: 'ok' | 'erro'; texto: string } | null;

@Component({
  selector: 'app-trocar-email',
  imports: [ReactiveFormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <h2>Alterar e-mail</h2>
    @if (aviso(); as a) {
      <p class="alerta" [class.alerta--ok]="a.tipo === 'ok'" [class.alerta--erro]="a.tipo === 'erro'">{{ a.texto }}</p>
    }
    <form [formGroup]="form" (ngSubmit)="salvar()" novalidate>
      <div class="campo">
        <label for="novoEmail">Novo e-mail</label>
        <input id="novoEmail" type="email" formControlName="novoEmail" autocomplete="email" />
        @if (form.controls.novoEmail.touched && form.controls.novoEmail.invalid) {
          <small class="erro-campo">Informe um e-mail válido.</small>
        }
      </div>
      <div class="campo">
        <label for="senhaAtualEmail">Senha atual</label>
        <input id="senhaAtualEmail" type="password" formControlName="senhaAtual" autocomplete="current-password" />
      </div>
      <button type="submit" [disabled]="salvando()">
        {{ salvando() ? 'Enviando...' : 'Enviar link de confirmação' }}
      </button>
    </form>
  `,
})
export class TrocarEmailComponent {
  private readonly fb = inject(FormBuilder);
  private readonly perfil = inject(PerfilService);

  readonly aviso = signal<Aviso>(null);
  readonly salvando = signal(false);

  readonly form = this.fb.nonNullable.group({
    novoEmail: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    senhaAtual: ['', [Validators.required, Validators.maxLength(128)]],
  });

  async salvar(): Promise<void> {
    if (this.form.invalid || this.salvando()) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.aviso.set(null);
    try {
      const { novoEmail, senhaAtual } = this.form.getRawValue();
      await this.perfil.trocarEmail(novoEmail, senhaAtual);
      this.form.reset();
      this.aviso.set({
        tipo: 'ok',
        texto: 'Enviamos um link para o novo e-mail. A troca só vale depois da confirmação.',
      });
    } catch (e) {
      this.form.controls.senhaAtual.reset();
      const texto =
        e instanceof HttpErrorResponse && typeof e.error?.mensagem === 'string'
          ? e.error.mensagem
          : 'Não foi possível pedir a troca de e-mail.';
      this.aviso.set({ tipo: 'erro', texto });
    } finally {
      this.salvando.set(false);
    }
  }
}
