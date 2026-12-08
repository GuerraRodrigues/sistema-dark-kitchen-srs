import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse, Usuario, normalizePerfil, pick } from './models';

const TOKEN_KEY = 'dk_token';
const USER_KEY = 'dk_usuario';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private userSubject = new BehaviorSubject<Usuario | null>(this.readUser());
  readonly usuario$ = this.userSubject.asObservable();

  constructor(private http: HttpClient) {}

  get token(): string | null {
    try { return localStorage.getItem(TOKEN_KEY); } catch { return null; }
  }
  get usuario(): Usuario | null { return this.userSubject.value; }
  get autenticado(): boolean { return !!this.token; }
  get perfil(): string { return normalizePerfil(pick(this.usuario, 'perfil', 'role', 'tipo')); }

  hasRole(...roles: string[]): boolean {
    return this.autenticado && roles.map(r => normalizePerfil(r)).includes(this.perfil);
  }
  get isStaff(): boolean { return this.hasRole('ADMIN', 'GERENTE', 'COZINHEIRO'); }

  login(email: string, senha: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/api/auth/login`, { email, senha })
      .pipe(tap(r => this.save(r)));
  }

  register(nome: string, email: string, senha: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/api/auth/register`, { nome, email, senha })
      .pipe(tap(r => this.save(r)));
  }

  logout(): void {
    try { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); } catch { /* noop */ }
    this.userSubject.next(null);
  }

  private save(r: AuthResponse): void {
    const token = pick(r, 'token', 'accessToken', 'jwt');
    const usuario = pick(r, 'usuario', 'user') ?? {};
    if (token) { try { localStorage.setItem(TOKEN_KEY, token); } catch { /* noop */ } }
    try { localStorage.setItem(USER_KEY, JSON.stringify(usuario)); } catch { /* noop */ }
    this.userSubject.next(usuario);
  }

  private readUser(): Usuario | null {
    try {
      const raw = localStorage.getItem(USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch { return null; }
  }
}
