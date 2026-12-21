import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, firstValueFrom } from 'rxjs';

interface TokenResponse {
  accessToken: string;
  tipo: string;
  expiraEmSegundos: number;
}

export interface UsuarioLogado {
  id: string;
  nome: string;
  email: string;
  emailVerificado: boolean;
  ultimoLoginEm: string | null;
  papel: 'USER' | 'ADMIN';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  // O access token fica SÓ na memória: nada de localStorage (protege contra XSS)
  private readonly token = signal<string | null>(null);
  private renovando: Promise<boolean> | null = null;

  readonly logado = computed(() => this.token() !== null);

  accessToken(): string | null {
    return this.token();
  }

  async login(email: string, senha: string): Promise<void> {
    const resposta = await firstValueFrom(
      this.http.post<TokenResponse>('/api/auth/login', { email, senha }),
    );
    this.token.set(resposta.accessToken);
  }

  /**
   * Usa o cookie HttpOnly para conseguir um access token novo.
   * Chamadas ao mesmo tempo compartilham UMA requisição: se duas fossem enviadas
   * com o mesmo refresh token, o backend acharia que é reuso e derrubaria a sessão.
   */
  renovar(): Promise<boolean> {
    if (!this.renovando) {
      this.renovando = firstValueFrom(this.http.post<TokenResponse>('/api/auth/refresh', {}))
        .then((resposta) => {
          this.token.set(resposta.accessToken);
          return true;
        })
        .catch(() => {
          this.token.set(null);
          return false;
        })
        .finally(() => {
          this.renovando = null;
        });
    }
    return this.renovando;
  }

  async logout(): Promise<void> {
    try {
      await firstValueFrom(this.http.post('/api/auth/logout', {}));
    } finally {
      this.token.set(null);
      await this.router.navigate(['/login']);
    }
  }

  me(): Observable<UsuarioLogado> {
    return this.http.get<UsuarioLogado>('/api/usuarios/me');
  }
}
