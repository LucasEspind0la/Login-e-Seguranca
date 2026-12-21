import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminService, PaginaUsuarios, UsuarioAdmin } from '../auth/admin.service';
import { AuthService } from '../auth/auth.service';

type Aviso = { tipo: 'ok' | 'erro'; texto: string } | null;
type Acao = 'bloquear' | 'desbloquear' | 'tornarAdmin' | 'tornarUsuario' | 'reenviar';

function mensagemDoServidor(e: unknown, padrao: string): string {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) return 'Não foi possível conectar ao servidor.';
    if (e.status === 403) return 'Você não tem permissão para isso.';
    if (typeof e.error?.mensagem === 'string') return e.error.mensagem;
  }
  return padrao;
}

@Component({
  selector: 'app-admin',
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  styleUrl: '../shared/cartao.scss',
  template: `
    <main class="pagina">
      <section class="cartao cartao--largo">
        <h1>Painel administrativo</h1>
        <p class="sub">Gerencie os usuários do Portão.</p>

        @if (aviso(); as a) {
          <p class="alerta" [class.alerta--ok]="a.tipo === 'ok'" [class.alerta--erro]="a.tipo === 'erro'">{{ a.texto }}</p>
        }

        <form class="busca" [formGroup]="formBusca" (ngSubmit)="buscar()">
          <input type="search" formControlName="termo" placeholder="Buscar por nome ou e-mail" aria-label="Buscar usuários" />
          <button type="submit">Buscar</button>
        </form>

        @if (pagina(); as p) {
          <table class="tabela">
            <thead>
              <tr>
                <th>Nome</th>
                <th>E-mail</th>
                <th>Situação</th>
                <th>Papel</th>
                <th>Último login</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              @for (u of p.itens; track u.id) {
                <tr>
                  <td>{{ u.nome }}</td>
                  <td>{{ u.email }}</td>
                  <td><span class="selo" [class.selo--bloqueado]="u.status === 'BLOQUEADO'">{{ u.status }}</span></td>
                  <td><span class="selo" [class.selo--admin]="u.papel === 'ADMIN'">{{ u.papel }}</span></td>
                  <td>{{ u.ultimoLoginEm ? (u.ultimoLoginEm | date: 'dd/MM/yyyy HH:mm') : '-' }}</td>
                  <td>
                    @if (u.id === meuId()) {
                      <small class="dica">Você</small>
                    } @else {
                      <div class="acoes">
                        @if (u.status === 'BLOQUEADO') {
                          <button type="button" (click)="executar(u, 'desbloquear')" [disabled]="ocupado()">Desbloquear</button>
                        } @else {
                          <button type="button" class="botao-secundario" (click)="executar(u, 'bloquear')" [disabled]="ocupado()">Bloquear</button>
                        }
                        @if (u.papel === 'ADMIN') {
                          <button type="button" class="botao-secundario" (click)="executar(u, 'tornarUsuario')" [disabled]="ocupado()">Tornar usuário</button>
                        } @else {
                          <button type="button" class="botao-secundario" (click)="executar(u, 'tornarAdmin')" [disabled]="ocupado()">Tornar admin</button>
                        }
                        @if (u.status === 'PENDENTE') {
                          <button type="button" class="botao-secundario" (click)="executar(u, 'reenviar')" [disabled]="ocupado()">Reenviar verificação</button>
                        }
                      </div>
                    }
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="6">Nenhum usuário encontrado.</td></tr>
              }
            </tbody>
          </table>

          <div class="paginacao">
            <button type="button" class="botao-secundario" (click)="irPara(p.pagina - 1)" [disabled]="p.pagina === 0">Anterior</button>
            <span>Página {{ p.pagina + 1 }} de {{ p.totalPaginas || 1 }} ({{ p.total }} usuários)</span>
            <button type="button" class="botao-secundario" (click)="irPara(p.pagina + 1)" [disabled]="p.pagina + 1 >= p.totalPaginas">Próxima</button>
          </div>
        } @else {
          <p>Carregando...</p>
        }

        <a routerLink="/inicio" class="voltar">Voltar para o perfil</a>
      </section>
    </main>
  `,
})
export class AdminComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly admin = inject(AdminService);
  private readonly auth = inject(AuthService);

  readonly pagina = signal<PaginaUsuarios | null>(null);
  readonly meuId = signal<string | null>(null);
  readonly aviso = signal<Aviso>(null);
  readonly ocupado = signal(false);

  readonly formBusca = this.fb.nonNullable.group({ termo: [''] });
  private paginaAtual = 0;

  ngOnInit(): void {
    this.auth.me().subscribe({ next: (u) => this.meuId.set(u.id) });
    void this.carregar();
  }

  buscar(): void {
    this.paginaAtual = 0;
    void this.carregar();
  }

  irPara(numero: number): void {
    this.paginaAtual = numero;
    void this.carregar();
  }

  async executar(u: UsuarioAdmin, acao: Acao): Promise<void> {
    const confirmacoes: Partial<Record<Acao, string>> = {
      bloquear: `Bloquear ${u.email}? A pessoa será desconectada de todos os dispositivos.`,
      tornarAdmin: `Dar acesso de administrador para ${u.email}?`,
      tornarUsuario: `Remover o acesso de administrador de ${u.email}?`,
    };
    const pergunta = confirmacoes[acao];
    if (pergunta && !confirm(pergunta)) {
      return;
    }

    this.ocupado.set(true);
    this.aviso.set(null);
    try {
      switch (acao) {
        case 'bloquear':
          await this.admin.bloquear(u.id);
          break;
        case 'desbloquear':
          await this.admin.desbloquear(u.id);
          break;
        case 'tornarAdmin':
          await this.admin.alterarPapel(u.id, 'ADMIN');
          break;
        case 'tornarUsuario':
          await this.admin.alterarPapel(u.id, 'USER');
          break;
        case 'reenviar':
          await this.admin.reenviarVerificacao(u.id);
          break;
      }
      const textos: Record<Acao, string> = {
        bloquear: 'usuário bloqueado.',
        desbloquear: 'usuário desbloqueado.',
        tornarAdmin: 'agora é administrador.',
        tornarUsuario: 'agora é usuário comum.',
        reenviar: 'e-mail de verificação reenviado.',
      };
      this.aviso.set({ tipo: 'ok', texto: `${u.email}: ${textos[acao]}` });
      await this.carregar();
    } catch (e) {
      this.aviso.set({ tipo: 'erro', texto: mensagemDoServidor(e, 'Não foi possível concluir a ação.') });
    } finally {
      this.ocupado.set(false);
    }
  }

  private async carregar(): Promise<void> {
    try {
      this.pagina.set(await this.admin.listar(this.formBusca.getRawValue().termo, this.paginaAtual));
    } catch (e) {
      this.aviso.set({ tipo: 'erro', texto: mensagemDoServidor(e, 'Não foi possível carregar os usuários.') });
    }
  }
}
