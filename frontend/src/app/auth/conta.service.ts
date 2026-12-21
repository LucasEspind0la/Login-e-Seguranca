import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ContaService {
  private readonly http = inject(HttpClient);

  cadastrar(nome: string, email: string, senha: string): Promise<unknown> {
    return firstValueFrom(this.http.post('/api/auth/cadastro', { nome, email, senha }));
  }

  verificarEmail(token: string): Promise<unknown> {
    return firstValueFrom(this.http.post('/api/auth/verificar-email', { token }));
  }

  confirmarTrocaEmail(token: string): Promise<unknown> {
    return firstValueFrom(this.http.post('/api/auth/confirmar-troca-email', { token }));
  }
}
