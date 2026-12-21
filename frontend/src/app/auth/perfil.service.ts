import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { AuthService, UsuarioLogado } from './auth.service';

@Injectable({ providedIn: 'root' })
export class PerfilService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  alterarNome(nome: string): Promise<UsuarioLogado> {
    return firstValueFrom(this.http.put<UsuarioLogado>('/api/usuarios/me/nome', { nome }));
  }

  async alterarSenha(senhaAtual: string, novaSenha: string): Promise<void> {
    await firstValueFrom(this.http.put('/api/usuarios/me/senha', { senhaAtual, novaSenha }));
    // O backend encerrou as outras sessões e mandou um cookie novo para este dispositivo
    await this.auth.renovar();
  }

  trocarEmail(novoEmail: string, senhaAtual: string): Promise<unknown> {
    return firstValueFrom(this.http.put('/api/usuarios/me/email', { novoEmail, senhaAtual }));
  }
}
