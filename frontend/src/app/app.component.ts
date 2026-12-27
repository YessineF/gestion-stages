import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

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
          <nav class="nav nav-pills gap-1" aria-label="Espaces">
            <a class="nav-link" routerLink="/" [routerLinkActiveOptions]="{ exact: true }"
              routerLinkActive="active" ariaCurrentWhenActive="page">Accueil</a>
            <a class="nav-link" routerLink="/admin" routerLinkActive="active"
              ariaCurrentWhenActive="page">Administrateur</a>
            <a class="nav-link" routerLink="/enseignant" routerLinkActive="active"
              ariaCurrentWhenActive="page">Enseignant</a>
            <a class="nav-link" routerLink="/etudiant" routerLinkActive="active"
              ariaCurrentWhenActive="page">Étudiant</a>
          </nav>
        </div>
      </div>
    </header>
    <main>
      <router-outlet></router-outlet>
    </main>
    <footer class="container py-4 small text-secondary">
      Gestion des stages · Espace numérique de suivi
    </footer>
  `,
})
export class AppComponent {}
