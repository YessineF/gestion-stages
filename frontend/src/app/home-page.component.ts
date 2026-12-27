import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container py-5">
      <div class="mb-5">
        <p class="text-uppercase small fw-semibold text-secondary mb-1">Gestion des stages</p>
        <h2 class="display-6 fw-semibold">Bienvenue</h2>
        <p class="text-secondary">
          @if (auth.user(); as user) { Connecté en tant que {{ user.nom }}. }
          @else { Connectez-vous pour accéder à votre espace. }
        </p>
      </div>
      @if (auth.user() === null) {
        <a class="btn btn-primary" routerLink="/connexion">Se connecter</a>
      } @else if (auth.user()?.role === 'ADMIN') {
        <a class="role-link" routerLink="/admin">
          <section class="card section-card"><div class="card-body p-4">
            <span class="badge text-bg-primary mb-3">Administration</span>
            <h3 class="h5">Gérer les stages</h3>
            <p class="text-secondary mb-0">Étudiants, encadrants, entreprises et affectations.</p>
          </div></section>
        </a>
      } @else if (auth.user()?.role === 'ENSEIGNANT') {
        <a class="role-link" routerLink="/enseignant">
          <section class="card section-card"><div class="card-body p-4">
            <span class="badge text-bg-info mb-3">Enseignant</span>
            <h3 class="h5">Suivre mes étudiants</h3>
            <p class="text-secondary mb-0">Réunions, observations et validation des étapes.</p>
          </div></section>
        </a>
      } @else {
        <a class="role-link" routerLink="/etudiant">
          <section class="card section-card"><div class="card-body p-4">
            <span class="badge text-bg-success mb-3">Étudiant</span>
            <h3 class="h5">Consulter mon stage</h3>
            <p class="text-secondary mb-0">Déclarer l'avancement et déposer des livrables.</p>
          </div></section>
        </a>
      }
    </div>
  `,
})
export class HomePageComponent {
  readonly auth = inject(AuthService);
}
