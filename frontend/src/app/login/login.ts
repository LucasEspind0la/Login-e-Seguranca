import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';

interface Provedor {
  id: 'google' | 'github';
  nome: string;
}

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly provedores: Provedor[] = [
    { id: 'google', nome: 'Google' },
    { id: 'github', nome: 'GitHub' },
  ];

  readonly showPassword = signal(false);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  // Bloqueio vindo do backend (429 + Retry-After): o front só mostra a contagem
  readonly lockRemaining = signal(0);
  readonly isLocked = computed(() => this.lockRemaining() > 0);

  readonly credentialsForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.maxLength(128)]],
  });

  constructor() {
    // O backend manda para /login?erro=social quando o login pelo provedor não deu certo
    if (inject(ActivatedRoute).snapshot.queryParamMap.get('erro') === 'social') {
      this.error.set('Não foi possível entrar com a conta externa. Tente de novo ou use e-mail e senha.');
    }
  }

  togglePassword(): void {
    this.showPassword.update((v) => !v);
  }

  entrarCom(p: Provedor): void {
    if (p.id === 'google') {
      // Navegação de página inteira (não é chamada HTTP): o Google precisa mostrar a tela dele
      window.location.assign('/oauth2/authorization/google');
      return;
    }
    this.error.set(`Entrar com ${p.nome} estará disponível em breve.`);
  }

  async submitCredentials(): Promise<void> {
    if (this.credentialsForm.invalid || this.loading() || this.isLocked()) {
      this.credentialsForm.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.error.set(null);

    try {
      const { email, password } = this.credentialsForm.getRawValue();
      await this.auth.login(email, password);
      await this.router.navigate(['/inicio']);
    } catch (e) {
      this.tratarErro(e);
    } finally {
      this.loading.set(false);
    }
  }

  private tratarErro(e: unknown): void {
    const status = e instanceof HttpErrorResponse ? e.status : -1;

    switch (status) {
      case 401:
        // Mensagem genérica: nunca revelar se o e-mail existe
        this.error.set('E-mail ou senha inválidos.');
        this.credentialsForm.controls.password.reset();
        break;
      case 403:
        this.error.set('Confirme seu e-mail antes de entrar. Verifique sua caixa de entrada.');
        break;
      case 429: {
        const segundos = Number((e as HttpErrorResponse).headers.get('Retry-After')) || 60;
        this.error.set(null);
        this.startLock(segundos);
        break;
      }
      case 0:
        this.error.set('Não foi possível conectar ao servidor. Verifique se a API está rodando.');
        break;
      default:
        this.error.set('Erro inesperado. Tente novamente em instantes.');
    }
  }

  private startLock(segundos: number): void {
    this.lockRemaining.set(segundos);
    const timer = setInterval(() => {
      this.lockRemaining.update((s) => s - 1);
      if (this.lockRemaining() <= 0) {
        clearInterval(timer);
      }
    }, 1000);
  }
}
