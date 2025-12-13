import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, lastValueFrom, map, Observable, of, switchMap, tap, throwError } from 'rxjs';
import { jwtDecode } from 'jwt-decode';
import { Router } from '@angular/router';

export interface LoginResponse {
  token: string;
  //uuid: string;
  roles: string[];
}

export interface UserProfile {
  id: number;
  uuid: string;
  username: string;
  names: string;
  surnames: string;
  email: string | null;
  authorities: { authority: string }[];
  person: {
    documentNumber: string;
    documentType: string;
    gender: string;
    id: number;
    names: string;
    phone: string;
    surnames: string;
  };
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  currentUser = signal<UserProfile | null>(null);
  private router = inject(Router);

  private http = inject(HttpClient);

  // URLs base
  private readonly AUTH_URL = 'http://192.168.1.9:8080/api/auth/login';
  private readonly USERS_URL = 'http://192.168.1.9:8080/api/v1/users';

  /**
   * Este método se llamará ANTES de que la app arranque visualmente.
   * Devuelve una Promesa. Angular espera a que termine.
   */
  checkAuthStatus(): Promise<boolean> {
    const token = localStorage.getItem('jwt_token');

    // 1. Si no hay token, no hacemos nada, dejamos arrancar la app (el Guard se encargará)
    if (!token) {
      return Promise.resolve(false);
    }

    // 2. Verificar expiración localmente para ahorrar una llamada a la API
    if (this.isTokenExpired(token)) {
      this.logout();
      return Promise.resolve(false);
    }

    // 3. Si hay token, intentamos obtener el usuario de la API
    try {
      const decoded: any = jwtDecode(token);
      const uuid = decoded.uid;
      const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });

      // Convertimos el Observable a Promesa con lastValueFrom
      return lastValueFrom(
        this.http.get<any>(`${this.USERS_URL}/${uuid}`, { headers }).pipe(
          tap((user) => this.currentUser.set(user)), // Éxito: Seteamos usuario
          map(() => true), // Retornamos true
          catchError(() => {
            // Si el token era "válido" en formato pero el servidor lo rechaza (ej: usuario baneado)
            this.logout();
            return of(false);
          })
        )
      );
    } catch (error) {
      this.logout();
      return Promise.resolve(false);
    }
  }
  loginAndFetchUser(credentials: { username: string; password: string }): Observable<UserProfile> {
    return this.http.post<LoginResponse>(this.AUTH_URL, credentials).pipe(
      tap((response) => {
        localStorage.setItem('jwt_token', response.token);
        //localStorage.setItem('user_uuid', response.uuid);
      }),
      switchMap((response) => {
        const token = response.token;
        const decodedToken: any = jwtDecode(token);
        const uuid = decodedToken.uid;
        localStorage.setItem('user_uuid', uuid);
        const headers = new HttpHeaders({
          Authorization: `Bearer ${token}`,
        });
        return this.fetchUserProfile(uuid, token);
      }),
      catchError(this.handleError)
    );
  }

  /**
   * Método privado reutilizable para traer datos del usuario
   */
  private fetchUserProfile(uuid: string, token: string): Observable<UserProfile> {
    const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });

    return this.http.get<UserProfile>(`${this.USERS_URL}/${uuid}`, { headers }).pipe(
      tap((userProfile) => {
        // Aquí es donde se "revive" la memoria RAM
        this.currentUser.set(userProfile);
      })
    );
  }

  private handleError(error: HttpErrorResponse) {
    let errorMessage = 'Error de conexión con el servidor.';
    if (error.status === 0) {
      errorMessage = 'No se pudo conectar al servidor. Verifique su red.';
    } else if (error.status === 401 || error.status === 403) {
      errorMessage = 'Credenciales inválidas. Intente nuevamente.';
    } else if (error.status === 404) {
      errorMessage = 'Usuario no encontrado en el sistema.';
    }
    return throwError(() => new Error(errorMessage));
  }

  logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_uuid');
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  // Utilidad para chequear expiración (seguridad básica en frontend)
  private isTokenExpired(token: string): boolean {
    try {
      const decoded: any = jwtDecode(token);
      const currentTime = Math.floor(Date.now() / 1000);
      return decoded.exp < currentTime;
    } catch (e) {
      return true;
    }
  }
}
