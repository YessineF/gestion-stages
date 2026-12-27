import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { AvancementRequest, Etape, Etudiant, Livrable, Observation, Stage } from './models';
import { StageCardComponent } from './stage-card.component';
import { StepCardComponent } from './step-card.component';
import { StageApiService } from './api.service';

@Component({
  selector: 'app-student-page',
  standalone: true,
  imports: [DatePipe, FormsModule, StageCardComponent, StepCardComponent],
  template: `
    <div class="container py-4 py-lg-5">
      @if (error()) {
        <div class="alert alert-danger" role="alert">{{ error() }}</div>
      }
      @if (success()) {
        <div class="alert alert-success" role="status">{{ success() }}</div>
      }

      <section class="card section-card mb-4">
        <div class="card-body p-4">
          <label for="student" class="form-label fw-semibold">Choisir mon nom</label>
          @if (loadingStudents()) {
            <div class="d-flex align-items-center gap-2 text-secondary" role="status">
              <span class="spinner-border spinner-border-sm" aria-hidden="true"></span>
              Chargement des étudiants…
            </div>
          } @else if (students().length === 0) {
            <p class="text-secondary mb-0">Aucun étudiant n'est disponible.</p>
          } @else {
            <select id="student" class="form-select" [ngModel]="selectedStudentId()"
              (ngModelChange)="selectStudent($event)" name="student">
              <option [ngValue]="null">Sélectionnez votre nom</option>
              @for (student of students(); track student.id) {
                <option [ngValue]="student.id">{{ student.nom }} ({{ student.classe }})</option>
              }
            </select>
            <div class="form-text">Aucun compte ni mot de passe n'est requis.</div>
          }
        </div>
      </section>

      @if (loadingDashboard()) {
        <div class="text-center text-secondary py-5" role="status">
          <span class="spinner-border text-primary" aria-hidden="true"></span>
          <p class="mt-3 mb-0">Chargement de votre espace…</p>
        </div>
      } @else if (stage(); as currentStage) {
        <app-stage-card [stage]="currentStage"></app-stage-card>

        <section class="card section-card mb-4">
          <div class="card-body p-4">
            <div class="d-flex justify-content-between align-items-start gap-3 mb-3">
              <div>
                <p class="text-uppercase small fw-semibold text-secondary mb-1">Suivi</p>
                <h2 class="h5 mb-0">Avancement de mes travaux</h2>
              </div>
            </div>
            @if (etapes().length === 0) {
              <p class="text-secondary mb-0">Aucune étape n'a encore été définie pour ce stage.</p>
            } @else {
              <div class="d-grid gap-3">
                @for (etape of etapes(); track etape.id) {
                  <app-step-card [etape]="etape" [saving]="savingStepId() === etape.id"
                    (save)="saveStep(etape, $event)"></app-step-card>
                }
              </div>
            }
          </div>
        </section>

        <section class="card section-card mb-4">
          <div class="card-body p-4">
            <p class="text-uppercase small fw-semibold text-secondary mb-1">Ressources</p>
            <h2 class="h5 mb-3">Mes livrables</h2>
            @if (livrables().length === 0) {
              <p class="text-secondary">Vous n'avez pas encore déposé de livrable.</p>
            } @else {
              <ul class="list-group list-group-flush mb-4">
                @for (livrable of livrables(); track livrable.id) {
                  <li class="list-group-item px-0 d-flex flex-wrap justify-content-between gap-2">
                    <a [href]="livrable.url" target="_blank" rel="noopener noreferrer">
                      {{ livrable.titre }} <span aria-hidden="true">↗</span>
                    </a>
                    <span class="small text-secondary">
                      Déposé le {{ livrable.dateDepot | date:'dd/MM/yyyy' }}
                    </span>
                  </li>
                }
              </ul>
            }

            <form #livrableForm="ngForm" (ngSubmit)="addLivrable(livrableForm)">
              <div class="row g-3 align-items-start">
                <div class="col-12 col-md-4">
                  <label for="title" class="form-label">Titre du livrable</label>
                  <input id="title" class="form-control" name="titre" required
                    [(ngModel)]="livrableTitre" #title="ngModel"
                    [class.is-invalid]="title.invalid && (title.touched || livrableForm.submitted)">
                  @if (title.invalid && (title.touched || livrableForm.submitted)) {
                    <div class="invalid-feedback">Saisissez un titre.</div>
                  }
                </div>
                <div class="col-12 col-md-6">
                  <label for="url" class="form-label">Lien du livrable</label>
                  <input id="url" class="form-control" name="url" type="url" required
                    pattern="https?://.+" placeholder="https://…" [(ngModel)]="livrableUrl"
                    #url="ngModel"
                    [class.is-invalid]="url.invalid && (url.touched || livrableForm.submitted)">
                  @if (url.invalid && (url.touched || livrableForm.submitted)) {
                    <div class="invalid-feedback">Entrez une URL valide commençant par http:// ou https://.</div>
                  }
                </div>
                <div class="col-12 col-md-2 d-grid">
                  <span class="form-label d-none d-md-block" aria-hidden="true">&nbsp;</span>
                  <button class="btn btn-primary" type="submit"
                    [disabled]="livrableForm.invalid || depositing()">
                    @if (depositing()) {
                      <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                    }
                    Déposer
                  </button>
                </div>
              </div>
            </form>
          </div>
        </section>

        <section class="card section-card mb-4">
          <div class="card-body p-4">
            <p class="text-uppercase small fw-semibold text-secondary mb-1">Retours</p>
            <h2 class="h5 mb-3">Observations de mon encadrant</h2>
            @if (observations().length === 0) {
              <p class="text-secondary mb-0">Aucune observation pour le moment.</p>
            } @else {
              <div class="d-grid gap-3">
                @for (observation of observations(); track observation.id) {
                  <article class="border-start border-3 border-primary ps-3">
                    <p class="small text-secondary mb-1">{{ observation.date | date:'dd/MM/yyyy' }}</p>
                    <p class="mb-1">{{ observation.texte }}</p>
                    @if (observation.recommandation) {
                      <p class="small mb-0">
                        <span class="fw-semibold">Recommandation :</span>
                        {{ observation.recommandation }}
                      </p>
                    }
                  </article>
                }
              </div>
            }
          </div>
        </section>
      } @else if (selectedStudentId() !== null) {
        <div class="alert alert-light border" role="status">
          Les informations du stage apparaîtront ici dès qu'elles seront disponibles.
        </div>
      }
    </div>
  `,
})
export class StudentPageComponent implements OnInit {
  private readonly api = inject(StageApiService);
  private dashboardRequestId = 0;

  readonly students = signal<Etudiant[]>([]);
  readonly selectedStudentId = signal<number | null>(null);
  readonly stage = signal<Stage | null>(null);
  readonly etapes = signal<Etape[]>([]);
  readonly livrables = signal<Livrable[]>([]);
  readonly observations = signal<Observation[]>([]);
  readonly loadingStudents = signal(true);
  readonly loadingDashboard = signal(false);
  readonly depositing = signal(false);
  readonly savingStepId = signal<number | null>(null);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  livrableTitre = '';
  livrableUrl = '';

  ngOnInit(): void {
    void this.loadStudents();
  }

  async loadStudents(): Promise<void> {
    this.error.set(null);
    this.loadingStudents.set(true);
    try {
      this.students.set(await firstValueFrom(this.api.getEtudiants()));
    } catch (error: unknown) {
      this.error.set(this.messageFor(error));
    } finally {
      this.loadingStudents.set(false);
    }
  }

  async selectStudent(value: number | null): Promise<void> {
    const requestId = ++this.dashboardRequestId;
    this.error.set(null);
    this.success.set(null);
    this.selectedStudentId.set(value);
    this.stage.set(null);
    this.etapes.set([]);
    this.livrables.set([]);
    this.observations.set([]);
    if (value === null) {
      this.loadingDashboard.set(false);
      return;
    }

    this.loadingDashboard.set(true);
    try {
      const currentStage = await firstValueFrom(this.api.getStage(value));
      const [etapes, livrables, observations] = await Promise.all([
        firstValueFrom(this.api.getEtapes(currentStage.id)),
        firstValueFrom(this.api.getLivrables(currentStage.id)),
        firstValueFrom(this.api.getObservations(currentStage.id)),
      ]);
      if (requestId !== this.dashboardRequestId) {
        return;
      }
      this.stage.set(currentStage);
      this.etapes.set(etapes);
      this.livrables.set(livrables);
      this.observations.set(observations);
    } catch (error: unknown) {
      if (requestId === this.dashboardRequestId) {
        this.error.set(this.messageFor(error));
      }
    } finally {
      if (requestId === this.dashboardRequestId) {
        this.loadingDashboard.set(false);
      }
    }
  }

  async saveStep(etape: Etape, request: AvancementRequest): Promise<void> {
    this.error.set(null);
    this.success.set(null);
    this.savingStepId.set(etape.id);
    try {
      const updated = await firstValueFrom(this.api.updateAvancement(etape.id, request));
      this.etapes.update((items) => items.map((item) => item.id === updated.id ? updated : item));
      this.success.set('Avancement enregistré.');
    } catch (error: unknown) {
      this.error.set(this.messageFor(error));
    } finally {
      this.savingStepId.set(null);
    }
  }

  async addLivrable(form: NgForm): Promise<void> {
    const currentStage = this.stage();
    const titre = this.livrableTitre.trim();
    const url = this.livrableUrl.trim();
    if (currentStage === null || form.invalid || !titre || !/^https?:\/\/.+/.test(url)) {
      return;
    }

    this.error.set(null);
    this.success.set(null);
    this.depositing.set(true);
    try {
      const created = await firstValueFrom(this.api.addLivrable(currentStage.id, { titre, url }));
      this.livrables.update((items) => [...items, created]);
      this.livrableTitre = '';
      this.livrableUrl = '';
      form.resetForm();
      this.success.set('Livrable déposé avec succès.');
    } catch (error: unknown) {
      this.error.set(this.messageFor(error));
    } finally {
      this.depositing.set(false);
    }
  }

  private messageFor(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body: unknown = error.error;
      if (body !== null && typeof body === 'object' && 'message' in body
          && typeof body.message === 'string') {
        return body.message;
      }
      if (error.status === 0) {
        return 'Impossible de joindre le serveur. Vérifiez que le backend est démarré.';
      }
      return `La requête a échoué (HTTP ${error.status}).`;
    }
    return 'Une erreur inattendue est survenue.';
  }
}
