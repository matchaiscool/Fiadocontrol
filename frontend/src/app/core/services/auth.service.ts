import { Injectable, PLATFORM_ID, inject, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginRequest, RegisterRequest, Rol, UserProfile } from '../models/auth.model';

export function resolveApiBaseUrl(): string {
  if (typeof window !== 'undefined' && window.location.port === '4200') {
    return 'http://localhost:8080/api';
  }
  return '/api';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly platformId = inject(PLATFORM_ID);
  private readonly baseUrl = `${resolveApiBaseUrl()}/auth`;

  private readonly TOKEN_KEY = 'fc_token';
  private readonly USER_KEY = 'fc_user';

  readonly currentUser = signal<UserProfile | null>(this.loadStoredUser());

  login(payload: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/login`, payload).pipe(
      tap((res) => this.saveSession(res))
    );
  }

  register(payload: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/register`, payload).pipe(
      tap((res) => this.saveSession(res))
    );
  }

  logout(): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(this.TOKEN_KEY);
      localStorage.removeItem(this.USER_KEY);
    }
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    if (!isPlatformBrowser(this.platformId)) return null;
    return localStorage.getItem(this.TOKEN_KEY);
  }

  isAuthenticated(): boolean {
    return !!this.getToken() && !!this.currentUser();
  }

  hasRole(roles: Rol[]): boolean {
    const user = this.currentUser();
    return !!user && roles.includes(user.rol);
  }

  getDefaultRoute(): string {
    const rol = this.currentUser()?.rol;
    if (rol === 'ADMIN_SISTEMA') return '/tiendas';
    if (rol === 'CLIENTE') return '/mi-cuenta';
    return '/dashboard';
  }

  private saveSession(res: AuthResponse): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem(this.TOKEN_KEY, res.token);
      localStorage.setItem(this.USER_KEY, JSON.stringify(res.usuario));
    }
    this.currentUser.set(res.usuario);
  }

  private loadStoredUser(): UserProfile | null {
    if (!isPlatformBrowser(this.platformId)) return null;
    const raw = localStorage.getItem(this.USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UserProfile;
    } catch {
      return null;
    }
  }
}
