import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { InicioComponent } from './inicio/inicio';
import { LoginComponent } from './login/login';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: 'login', component: LoginComponent },
  { path: 'inicio', component: InicioComponent, canActivate: [authGuard] },
];
