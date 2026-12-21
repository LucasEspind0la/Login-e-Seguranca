import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface UsuarioAdmin {
  id: string;
  nome: string;
  email: string;
  status: 'PENDENTE' | 'ATIVO' | 'BLOQUEADO' | 'EXCLUIDO';
  papel: 'USER' | 'ADMIN';
  emailVerificado: boolean;
  ultimoLoginEm: string | null;
  criadoEm: string;
}

export interface PaginaUsuarios {
  itens: UsuarioAdmin[];
  pagina: number;
  totalPaginas: number;
  total: number;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/admin/usuarios';

  listar(busca: string, pagina: number): Promise<PaginaUsuarios> {
    const params = new HttpParams().set('busca', busca).set('pagina', pagina);
    return firstValueFrom(this.http.get<PaginaUsuarios>(this.base, { params }));
  }

  bloquear(id: string): Promise<UsuarioAdmin> {
    return firstValueFrom(this.http.put<UsuarioAdmin>(`${this.base}/${id}/bloquear`, {}));
  }

  desbloquear(id: string): Promise<UsuarioAdmin> {
    return firstValueFrom(this.http.put<UsuarioAdmin>(`${this.base}/${id}/desbloquear`, {}));
  }

  alterarPapel(id: string, papel: 'USER' | 'ADMIN'): Promise<UsuarioAdmin> {
    return firstValueFrom(this.http.put<UsuarioAdmin>(`${this.base}/${id}/papel`, { papel }));
  }

  reenviarVerificacao(id: string): Promise<unknown> {
    return firstValueFrom(this.http.post(`${this.base}/${id}/reenviar-verificacao`, {}));
  }
}
