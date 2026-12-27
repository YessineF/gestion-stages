import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthUser, LoginRequest, Role } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly user = signal<AuthUser | null>(null);
  readonly ready = signal(false);
  readonly initializationError = signal<string | null>(null);
  readonly actionError = signal<string | null>(null);

  async initialize(): Promise<void> {
    try {
      await this.refreshCsrf();
      this.user.set(await firstValueFrom(this.http.get<AuthUser>('/api/auth/me')));
    } catch (error: unknown) {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.user.set(null);
      } else {
        this.initializationError.set(this.messageFor(error));
      }
    } finally {
      this.ready.set(true);
    }
  }

  async login(request: LoginRequest): Promise<AuthUser> {
    await this.refreshCsrf();
    const user = await firstValueFrom(
      this.http.post<AuthUser>('/api/auth/login', request));
    this.user.set(user);
    await this.refreshCsrf();
    return user;
  }

  async logout(): Promise<void> {
    this.actionError.set(null);
    try {
      await this.refreshCsrf();
      await firstValueFrom(this.http.post<void>('/api/auth/logout', {}));
      this.user.set(null);
      await this.router.navigate(['/connexion']);
    } catch (error: unknown) {
      this.actionError.set(this.messageFor(error));
    }
  }

  homeFor(role: Role): string {
    switch (role) {
      case 'ADMIN': return '/admin';
      case 'ENSEIGNANT': return '/enseignant';
      case 'ETUDIANT': return '/etudiant';
    }
  }

  messageFor(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body: unknown = error.error;
      if (body !== null && typeof body === 'object' && 'message' in body
          && typeof body.message === 'string') {
        return body.message;
      }
      if (error.status === 0) return 'Impossible de joindre le serveur.';
      return `La requête a échoué (HTTP ${error.status}).`;
    }
    return 'Une erreur inattendue est survenue.';
  }

  private async refreshCsrf(): Promise<void> {
    await firstValueFrom(this.http.get<{ token: string }>('/api/auth/csrf'));
  }
}
