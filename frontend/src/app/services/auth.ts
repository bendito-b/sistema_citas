import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, Observable, switchMap, tap, throwError } from 'rxjs';
import { jwtDecode } from "jwt-decode";

export interface LoginResponse {
  token: string;
  //uuid: string;
  roles: string[];
}

export interface UserProfile {
  uuid: string;
  names: string;
  surnames: string;
  email: string;
  avatarUrl?: string;
  dni?: string;
  specialty?: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  currentUser = signal<UserProfile | null>(null);
  
  private http = inject(HttpClient);
  
  // URLs base
  private readonly AUTH_URL = 'http://localhost:8080/api/auth/login';
  private readonly USERS_URL = 'http://localhost:8080/api/v1/users';

  loginAndFetchUser(credentials: { username: string; password: string }): Observable<UserProfile> {
    return this.http.post<LoginResponse>(this.AUTH_URL, credentials).pipe(
      tap(response => {
        localStorage.setItem('jwt_token', response.token);
        //localStorage.setItem('user_uuid', response.uuid);
      }),
      switchMap(response => {
        const token = response.token;
        const decodedToken: any= jwtDecode(token);
        const uuid = decodedToken.uid;
        localStorage.setItem('user_uuid', uuid);
        const headers = new HttpHeaders({
          'Authorization': `Bearer ${token}`
        });
        return this.http.get<UserProfile>(`${this.USERS_URL}/${uuid}`, { headers });
      }),
      tap(userProfile => {
        // 2. Actualizamos la señal GLOBAL
        this.currentUser.set(userProfile); 
      }),
      catchError(this.handleError)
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
  }
}
