import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { InicioComponent } from './inicio/inicio';
import { LoginComponent } from './login/login';
import { EsqueciSenhaComponent } from './senha/esqueci-senha';
import { RedefinirSenhaComponent } from './senha/redefinir-senha';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: LoginComponent },
  { path: 'esqueci-a-senha', component: EsqueciSenhaComponent },
  { path: 'redefinir-senha', component: RedefinirSenhaComponent },
  { path: 'inicio', component: InicioComponent, canActivate: [authGuard] },
];
