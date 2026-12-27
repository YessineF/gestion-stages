import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header class="app-header text-white">
      <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 py-3">
          <a class="brand-link fw-semibold" routerLink="/">
            <span class="brand-mark me-2">GS</span>
            Gestion des stages
          </a>
          <nav class="nav nav-pills gap-1 align-items-center" aria-label="Navigation principale">
            <a class="nav-link" routerLink="/" [routerLinkActiveOptions]="{ exact: true }"
              routerLinkActive="active">Accueil</a>
            @if (auth.user(); as user) {
              @if (user.role === 'ADMIN') {
                <a class="nav-link" routerLink="/admin" routerLinkActive="active">Administration</a>
              } @else if (user.role === 'ENSEIGNANT') {
                <a class="nav-link" routerLink="/enseignant" routerLinkActive="active">Mon espace enseignant</a>
              } @else {
                <a class="nav-link" routerLink="/etudiant" routerLinkActive="active">Mon stage</a>
              }
              <span class="navbar-text text-white ms-2">{{ user.nom }}</span>
              <button class="btn btn-outline-light btn-sm ms-2" type="button" (click)="auth.logout()">
                Déconnexion
              </button>
            } @else {
              <a class="nav-link" routerLink="/connexion">Connexion</a>
            }
          </nav>
        </div>
      </div>
    </header>
    @if (auth.initializationError(); as startupError) {
      <div class="container pt-3"><div class="alert alert-warning" role="alert">{{ startupError }}</div></div>
    }
    @if (auth.actionError(); as actionError) {
      <div class="container pt-3"><div class="alert alert-danger" role="alert">{{ actionError }}</div></div>
    }
    <main>
      <router-outlet></router-outlet>
    </main>
    <footer class="container py-4 small text-secondary">
      Gestion des stages · Espace numérique de suivi
    </footer>
  `,
})
export class AppComponent {
  readonly auth = inject(AuthService);
}
