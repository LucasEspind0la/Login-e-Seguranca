import { Routes } from '@angular/router';
import { AdminComponent } from './admin/admin';
import { adminGuard } from './auth/admin.guard';
import { authGuard } from './auth/auth.guard';
import { CadastroComponent } from './conta/cadastro';
import { ConfirmarEmailComponent } from './conta/confirmar-email';
import { VerificarEmailComponent } from './conta/verificar-email';
import { InicioComponent } from './inicio/inicio';
import { LoginComponent } from './login/login';
import { EsqueciSenhaComponent } from './senha/esqueci-senha';
import { RedefinirSenhaComponent } from './senha/redefinir-senha';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: LoginComponent },
  { path: 'cadastro', component: CadastroComponent },
  { path: 'verificar-email', component: VerificarEmailComponent },
  { path: 'confirmar-email', component: ConfirmarEmailComponent },
  { path: 'esqueci-a-senha', component: EsqueciSenhaComponent },
  { path: 'redefinir-senha', component: RedefinirSenhaComponent },
  { path: 'inicio', component: InicioComponent, canActivate: [authGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [adminGuard] },
];
