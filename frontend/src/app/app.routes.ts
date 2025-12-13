import { Routes } from '@angular/router';
import { App } from './app';
import { Login } from './pages/auth/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { MainLayout } from './core/layout/main-layout/main-layout';
import { authGuard, publicGuard } from './core/guard/auth';

export const routes: Routes = [
  //{ path: '', redirectTo: '/login' },
  { path: 'login', component: Login, canActivate: [publicGuard] },
  {
    path: '',
    component: MainLayout, // <--- AQUÍ OCURRE LA MAGIA
    canActivate: [authGuard], // Aquí agregarás tu protección de rutas luego
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./pages/dashboard/dashboard').then((m) => m.Dashboard),
      },
      // Aquí irás agregando las futuras vistas fácilmente:
      /* { path: 'pacientes', loadComponent: () => import('./pages/pacientes/pacientes').then(m => m.Pacientes) },
      { path: 'citas', loadComponent: () => import('./pages/citas/citas').then(m => m.Citas) },
      */

      // Redirección por defecto si entran a la raíz y están logueados
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
    ],
  },

  // 3. CATCH-ALL (Si la ruta no existe, mandar al login)
  { path: '**', redirectTo: 'login' },
];
