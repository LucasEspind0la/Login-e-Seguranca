import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';

type Step = 'credentials' | 'totp';

interface Provider {
  id: 'google' | 'microsoft' | 'github' | 'facebook' | 'apple';
  name: string;
  color: string;
}

const MAX_ATTEMPTS_BEFORE_CAPTCHA = 3;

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

  readonly appName = 'Portão';

  readonly providers: Provider[] = [
    { id: 'google', name: 'Google', color: '#4285F4' },
    { id: 'microsoft', name: 'Microsoft', color: '#00A4EF' },
    { id: 'github', name: 'GitHub', color: '#24292F' },
    { id: 'facebook', name: 'Facebook', color: '#1877F2' },
    { id: 'apple', name: 'Apple', color: '#000000' },
  ];

  // Estado da tela
  readonly step = signal<Step>('credentials');
  readonly showPassword = signal(false);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly attempts = signal(0);
  readonly lockRemaining = signal(0);
  readonly captchaToken = signal<string | null>(null);

  // Passkeys só aparecem se o navegador suportar WebAuthn
  readonly passkeySupported =
    typeof window !== 'undefined' && 'PublicKeyCredential' in window;

  readonly isLocked = computed(() => this.lockRemaining() > 0);
  readonly needsCaptcha = computed(() => this.attempts() >= MAX_ATTEMPTS_BEFORE_CAPTCHA);

  readonly credentialsForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.maxLength(128)]],
    rememberDevice: [false],
  });

  readonly totpForm = this.fb.nonNullable.group({
    code: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
  });

  togglePassword(): void {
    this.showPassword.update((v) => !v);
  }

  async submitCredentials(): Promise<void> {
    if (this.credentialsForm.invalid || this.loading() || this.isLocked()) {
      this.credentialsForm.markAllAsTouched();
      return;
    }
    if (this.needsCaptcha() && !this.captchaToken()) {
      this.error.set('Confirme que você não é um robô para continuar.');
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

  async submitTotp(): Promise<void> {
    if (this.totpForm.invalid || this.loading()) {
      this.totpForm.markAllAsTouched();
      return;
    }
    // 2FA entra na Fase 3 (POST /api/auth/2fa/verify)
    this.error.set('Verificação em duas etapas ainda não está disponível.');
  }

  backToCredentials(): void {
    this.step.set('credentials');
    this.totpForm.reset();
    this.error.set(null);
  }

  loginWithProvider(provider: Provider): void {
    // Fase 4: redirecionar para /oauth2/authorization/{provider.id}
    console.info('OAuth2 com', provider.id);
  }

  loginWithPasskey(): void {
    // Fase 3: fluxo WebAuthn com desafio vindo do backend
    console.info('Passkey');
  }

  sendMagicLink(): void {
    const email = this.credentialsForm.controls.email;
    if (email.invalid) {
      email.markAsTouched();
      this.error.set('Informe seu e-mail para receber o link de acesso.');
      return;
    }
    // Fase 3: POST /api/auth/magic-link
    this.error.set(null);
  }

  onCaptchaSolved(token: string): void {
    this.captchaToken.set(token);
    this.error.set(null);
  }

  private tratarErro(e: unknown): void {
    const status = e instanceof HttpErrorResponse ? e.status : -1;

    switch (status) {
      case 401:
        this.registerFailure();
        break;
      case 403:
        this.error.set('Confirme seu e-mail antes de entrar. Verifique sua caixa de entrada.');
        break;
      case 429: {
        // O backend diz quanto tempo esperar no header Retry-After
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

  // Mensagem genérica: nunca revelar se o e-mail existe
  private registerFailure(): void {
    this.attempts.update((n) => n + 1);
    this.error.set('E-mail ou senha inválidos.');
    this.credentialsForm.controls.password.reset();
    this.captchaToken.set(null);
  }

  private startLock(segundos: number): void {
    this.lockRemaining.set(segundos);
    const timer = setInterval(() => {
      this.lockRemaining.update((s) => s - 1);
      if (this.lockRemaining() <= 0) {
        clearInterval(timer);
        this.error.set(null);
      }
    }, 1000);
  }
}
