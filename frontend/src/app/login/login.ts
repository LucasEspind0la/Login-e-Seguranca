import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
 
type Step = 'credentials' | 'totp';
 
interface Provider {
  id: 'google' | 'microsoft' | 'github' | 'facebook' | 'apple';
  name: string;
  color: string;
}
 
const MAX_ATTEMPTS_BEFORE_CAPTCHA = 3;
const MAX_ATTEMPTS_BEFORE_LOCK = 5;
const LOCK_SECONDS = 30;
 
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
      // Integração com a API (próximo passo): trocar pelo AuthService -> POST /api/auth/login
      const result = await this.mockLogin();
      if (result.requires2fa) {
        this.step.set('totp');
      }
      // Sem 2FA: o redirecionamento para a área logada entra junto com a integração da API
    } catch {
      this.registerFailure();
    } finally {
      this.loading.set(false);
    }
  }
 
  async submitTotp(): Promise<void> {
    if (this.totpForm.invalid || this.loading()) {
      this.totpForm.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    try {
      // Integração com a API (próximo passo): POST /api/auth/2fa/verify
      await this.mockLogin();
    } catch {
      this.error.set('Código inválido ou expirado. Tente novamente.');
    } finally {
      this.loading.set(false);
    }
  }
 
  backToCredentials(): void {
    this.step.set('credentials');
    this.totpForm.reset();
    this.error.set(null);
  }
 
  loginWithProvider(provider: Provider): void {
    // Integração com a API (próximo passo): redirecionar para /oauth2/authorization/{provider.id}
    console.info('OAuth2 com', provider.id);
  }
 
  loginWithPasskey(): void {
    // Passkeys entram na segunda rodada do projeto (fluxo WebAuthn com desafio vindo do backend).
    // Quando existir, esta função volta a ser async por causa do await navigator.credentials.get(...)
    console.info('Passkey');
  }
 
  sendMagicLink(): void {
    const email = this.credentialsForm.controls.email;
    if (email.invalid) {
      email.markAsTouched();
      this.error.set('Informe seu e-mail para receber o link de acesso.');
      return;
    }
    // Segunda rodada: POST /api/auth/magic-link
    this.error.set(null);
  }
 
  onCaptchaSolved(token: string): void {
    this.captchaToken.set(token);
    this.error.set(null);
  }
 
  // Mensagem genérica: nunca revelar se o e-mail existe
  private registerFailure(): void {
    const total = this.attempts() + 1;
    this.attempts.set(total);
    this.error.set('E-mail ou senha inválidos.');
    this.credentialsForm.controls.password.reset();
    this.captchaToken.set(null);
 
    if (total >= MAX_ATTEMPTS_BEFORE_LOCK) {
      this.startLock();
    }
  }
 
  private startLock(): void {
    this.lockRemaining.set(LOCK_SECONDS);
    const timer = setInterval(() => {
      this.lockRemaining.update((s) => s - 1);
      if (this.lockRemaining() <= 0) {
        clearInterval(timer);
        this.attempts.set(MAX_ATTEMPTS_BEFORE_CAPTCHA);
        this.error.set(null);
      }
    }, 1000);
  }
 
  // Simulação enquanto o backend não está integrado: sempre falha
  private mockLogin(): Promise<{ requires2fa: boolean }> {
    return new Promise((_, reject) => setTimeout(() => reject(new Error('mock')), 700));
  }
}
 