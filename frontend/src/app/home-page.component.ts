import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="container py-5">
      <div class="mb-5">
        <p class="text-uppercase small fw-semibold text-secondary mb-1">Gestion des stages</p>
        <h2 class="display-6 fw-semibold">Bienvenue</h2>
        <p class="text-secondary">Choisissez votre espace pour poursuivre.</p>
      </div>
      <div class="row g-4">
        <div class="col-12 col-md-4">
          <a class="role-link" routerLink="/admin">
            <section class="card section-card h-100"><div class="card-body p-4">
              <span class="badge text-bg-primary mb-3">Administration</span>
              <h3 class="h5">Gérer les stages</h3>
              <p class="text-secondary mb-0">Étudiants, encadrants, entreprises et affectations.</p>
            </div></section>
          </a>
        </div>
        <div class="col-12 col-md-4">
          <a class="role-link" routerLink="/enseignant">
            <section class="card section-card h-100"><div class="card-body p-4">
              <span class="badge text-bg-info mb-3">Enseignant</span>
              <h3 class="h5">Suivre mes étudiants</h3>
              <p class="text-secondary mb-0">Réunions, observations et validation des étapes.</p>
            </div></section>
          </a>
        </div>
        <div class="col-12 col-md-4">
          <a class="role-link" routerLink="/etudiant">
            <section class="card section-card h-100"><div class="card-body p-4">
              <span class="badge text-bg-success mb-3">Étudiant</span>
              <h3 class="h5">Consulter mon stage</h3>
              <p class="text-secondary mb-0">Déclarer l'avancement et déposer des livrables.</p>
            </div></section>
          </a>
        </div>
      </div>
    </div>
  `,
})
export class HomePageComponent {}
