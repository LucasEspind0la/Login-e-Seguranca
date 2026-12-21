import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class SenhaService {
  private readonly http = inject(HttpClient);

  solicitarRedefinicao(email: string): Promise<unknown> {
    return firstValueFrom(this.http.post('/api/auth/esqueci-senha', { email }));
  }

  redefinir(token: string, novaSenha: string): Promise<unknown> {
    return firstValueFrom(this.http.post('/api/auth/redefinir-senha', { token, novaSenha }));
  }
}

export function mensagemDeErro(e: unknown): string {
  const status = e instanceof HttpErrorResponse ? e.status : -1;
  switch (status) {
    case 400:
      return 'Link inválido ou expirado. Peça um novo link.';
    case 429:
      return 'Muitas tentativas. Aguarde um pouco e tente de novo.';
    case 0:
      return 'Não foi possível conectar ao servidor.';
    default:
      return 'Erro inesperado. Tente novamente.';
  }
}
