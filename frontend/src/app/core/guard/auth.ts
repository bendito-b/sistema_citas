import { inject } from '@angular/core';
import { Router, type CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Asumiendo que tienes una forma de saber si hay usuario (ej. verificando si currentUser no es null)
  // O si tienes un método específico como authService.isLoggedIn()
  if (authService.currentUser()) {
    return true; // ¡Adelante!
  }

  // Si no está logueado, lo mandamos al login
  router.navigate(['/login']);
  return false;
};

export const publicGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Si YA existe un usuario logueado...
  if (authService.currentUser()) {
    // ... lo mandamos al dashboard y BLOQUEAMOS la entrada al login
    router.navigate(['/dashboard']);
    return false;
  }

  // Si no hay usuario, dejamos que vea el login tranquilamente
  return true;
};
