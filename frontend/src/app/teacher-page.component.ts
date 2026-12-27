import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { StageApiService } from './api.service';
import {
  Enseignant,
  Etape,
  EtudiantEnseignant,
  Livrable,
  Observation,
  Reunion,
  StageEnseignant,
} from './models';

@Component({
  selector: 'app-teacher-page',
  standalone: true,
  imports: [DatePipe, FormsModule],
  template: `
    <div class="container py-4 py-lg-5">
      <p class="text-uppercase small fw-semibold text-secondary mb-1">Espace enseignant</p>
      <h2 class="h3 mb-4">Suivi des stages encadrés</h2>
      @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
      @if (success()) { <div class="alert alert-success" role="status">{{ success() }}</div> }

      <section class="card section-card mb-4"><div class="card-body p-4">
        <label for="teacher" class="form-label fw-semibold">Choisir mon nom</label>
        @if (loadingTeachers()) {
          <div class="text-secondary" role="status">Chargement des enseignants…</div>
        } @else if (teachers().length === 0) {
          <p class="text-secondary mb-0">Aucun enseignant n'est disponible.</p>
        } @else {
          <select id="teacher" class="form-select" [ngModel]="selectedTeacherId()"
            (ngModelChange)="selectTeacher($event)" name="teacher">
            <option [ngValue]="null">Sélectionnez votre nom</option>
            @for (teacher of teachers(); track teacher.id) {
              <option [ngValue]="teacher.id">{{ teacher.nom }} — {{ teacher.email }}</option>
            }
          </select>
        }
      </div></section>

      @if (selectedTeacherId() !== null && loadingStudents()) {
        <div class="text-center text-secondary py-4" role="status">
          <span class="spinner-border spinner-border-sm text-primary" aria-hidden="true"></span>
          Chargement des étudiants…
        </div>
      } @else if (selectedTeacherId() !== null && students().length === 0) {
        <div class="alert alert-light border" role="status">
          Aucun étudiant ne vous est affecté pour le moment.
        </div>
      } @else if (students().length > 0) {
        <section class="card section-card mb-4"><div class="card-body p-4">
          <label for="stage" class="form-label fw-semibold">Choisir un stage</label>
          <select id="stage" class="form-select" [ngModel]="selectedStageId()"
            (ngModelChange)="selectStage($event)" name="stage">
            <option [ngValue]="null">Sélectionnez un étudiant et son stage</option>
            @for (student of students(); track student.id) {
              <optgroup [label]="student.nom + ' — ' + student.classe">
                @for (stage of student.stages; track stage.id) {
                  <option [ngValue]="stage.id">{{ stage.sujet }}</option>
                }
              </optgroup>
            }
          </select>
          @if (studentCountWithoutStage() > 0) {
            <p class="form-text mb-0">{{ studentCountWithoutStage() }} étudiant(s) sans stage enregistré.</p>
          }
        </div></section>
      }

      @if (loadingStage()) {
        <div class="text-center text-secondary py-5" role="status">
          <span class="spinner-border text-primary" aria-hidden="true"></span>
          <p class="mt-3 mb-0">Chargement du stage…</p>
        </div>
      } @else if (stage(); as currentStage) {
        <section class="card section-card mb-4"><div class="card-body p-4">
          <div class="d-flex flex-wrap justify-content-between gap-3">
            <div>
              <p class="text-uppercase small fw-semibold text-secondary mb-1">Stage encadré</p>
              <h3 class="h4 mb-2">{{ currentStage.sujet }}</h3>
              <p class="mb-1">{{ currentStage.etudiantNom }} · {{ currentStage.etudiantClasse }}</p>
              <p class="text-secondary mb-0">{{ currentStage.entreprise }}</p>
            </div>
            <span class="badge rounded-pill text-bg-primary align-self-start px-3 py-2">
              {{ currentStage.statut }}
            </span>
          </div>
          <p class="small text-secondary mt-3 mb-0">
            {{ currentStage.dateDebut | date:'dd/MM/yyyy' }} – {{ currentStage.dateFin | date:'dd/MM/yyyy' }}
          </p>
        </div></section>

        <section class="card section-card mb-4"><div class="card-body p-4">
          <h3 class="h5 mb-3">Réunions</h3>
          @if (reunions().length === 0) {
            <p class="text-secondary">Aucune réunion enregistrée pour ce stage.</p>
          } @else {
            <div class="table-responsive mb-4"><table class="table table-hover align-middle">
              <thead><tr><th>Date</th><th>Compte rendu</th><th>Actions</th></tr></thead>
              <tbody>@for (meeting of reunions(); track meeting.id) {
                <tr>
                  <td class="text-nowrap">{{ meeting.date | date:'dd/MM/yyyy' }}</td>
                  <td class="text-break">{{ meeting.compteRendu }}</td>
                  <td class="text-nowrap">
                    <button class="btn btn-sm btn-outline-primary me-2" type="button"
                      (click)="editMeeting(meeting)">Modifier</button>
                    <button class="btn btn-sm btn-outline-danger" type="button"
                      (click)="deleteMeeting(meeting)">Supprimer</button>
                  </td>
                </tr>
              }</tbody>
            </table></div>
          }
          <h4 class="h6">{{ meetingForm.id ? 'Modifier la réunion' : 'Ajouter une réunion' }}</h4>
          <form #meetingEditor="ngForm" (ngSubmit)="saveMeeting(meetingEditor)">
            <div class="row g-3">
              <div class="col-12 col-md-3">
                <label for="meeting-date" class="form-label">Date</label>
                <input id="meeting-date" class="form-control" type="date" name="meetingDate" required
                  [(ngModel)]="meetingForm.date">
              </div>
              <div class="col-12 col-md-9">
                <label for="meeting-report" class="form-label">Compte rendu</label>
                <textarea id="meeting-report" class="form-control" name="meetingReport"
                  rows="2" maxlength="2000" required [(ngModel)]="meetingForm.compteRendu"></textarea>
              </div>
            </div>
            <div class="d-flex gap-2 mt-3">
              <button class="btn btn-primary" type="submit"
                [disabled]="meetingEditor.invalid || loading()">
                {{ meetingForm.id ? 'Enregistrer la réunion' : 'Ajouter la réunion' }}
              </button>
              @if (meetingForm.id) {
                <button class="btn btn-outline-secondary" type="button" (click)="resetMeeting()">Annuler</button>
              }
            </div>
          </form>
        </div></section>

        <section class="card section-card mb-4"><div class="card-body p-4">
          <h3 class="h5 mb-3">Observations et recommandations</h3>
          @if (observations().length === 0) {
            <p class="text-secondary">Aucune observation pour ce stage.</p>
          } @else {
            <div class="d-grid gap-3 mb-4">
              @for (observation of observations(); track observation.id) {
                <article class="border-start border-3 border-primary ps-3">
                  <p class="small text-secondary mb-1">{{ observation.date | date:'dd/MM/yyyy' }}</p>
                  <p class="mb-1">{{ observation.texte }}</p>
                  @if (observation.recommandation) {
                    <p class="small mb-0"><span class="fw-semibold">Recommandation :</span>
                      {{ observation.recommandation }}</p>
                  }
                </article>
              }
            </div>
          }
          <form #observationEditor="ngForm" (ngSubmit)="addObservation(observationEditor)">
            <div class="row g-3">
              <div class="col-12 col-md-6">
                <label for="observation-text" class="form-label">Observation</label>
                <textarea id="observation-text" class="form-control" name="observationText"
                  rows="2" maxlength="2000" required [(ngModel)]="observationForm.texte"></textarea>
              </div>
              <div class="col-12 col-md-6">
                <label for="observation-recommendation" class="form-label">Recommandation</label>
                <textarea id="observation-recommendation" class="form-control" name="recommendation"
                  rows="2" maxlength="2000" [(ngModel)]="observationForm.recommandation"></textarea>
              </div>
            </div>
            <button class="btn btn-primary mt-3" type="submit"
              [disabled]="observationEditor.invalid || loading()">Ajouter l'observation</button>
          </form>
        </div></section>

        <section class="card section-card mb-4"><div class="card-body p-4">
          <h3 class="h5 mb-3">Étapes</h3>
          @if (etapes().length === 0) {
            <p class="text-secondary">Aucune étape définie pour ce stage.</p>
          } @else {
            <div class="table-responsive mb-4"><table class="table table-hover align-middle">
              <thead><tr><th>Étape</th><th>Avancement</th><th>Travaux</th><th>Statut</th><th></th></tr></thead>
              <tbody>@for (step of etapes(); track step.id) {
                <tr>
                  <td>{{ step.titre }}</td>
                  <td><div class="progress" role="progressbar"
                    [attr.aria-valuenow]="step.avancement" aria-valuemin="0" aria-valuemax="100">
                    <div class="progress-bar" [style.width.%]="step.avancement">
                      {{ step.avancement }}%
                    </div>
                  </div></td>
                  <td>{{ step.travaux || '—' }}</td>
                  <td><span class="badge" [class.text-bg-success]="step.statut === 'VALIDEE'"
                    [class.text-bg-info]="step.statut === 'DECLAREE'"
                    [class.text-bg-secondary]="step.statut === 'A_FAIRE'">{{ stepLabel(step) }}</span></td>
                  <td>
                    @if (step.statut === 'DECLAREE') {
                      <button class="btn btn-sm btn-outline-success" type="button"
                        (click)="validateStep(step)">Valider</button>
                    }
                  </td>
                </tr>
              }</tbody>
            </table></div>
          }
          <form #stepEditor="ngForm" (ngSubmit)="addStep(stepEditor)" class="row g-2">
            <div class="col-12 col-md-9">
              <label for="step-title" class="form-label">Titre de la nouvelle étape</label>
              <input id="step-title" class="form-control" name="stepTitle" required
                [(ngModel)]="stepTitle">
            </div>
            <div class="col-12 col-md-3 d-grid">
              <span class="form-label d-none d-md-block" aria-hidden="true">&nbsp;</span>
              <button class="btn btn-primary" type="submit"
                [disabled]="stepEditor.invalid || loading()">Ajouter une étape</button>
            </div>
          </form>
        </div></section>

        <section class="card section-card"><div class="card-body p-4">
          <h3 class="h5 mb-3">Livrables déposés</h3>
          @if (livrables().length === 0) {
            <p class="text-secondary mb-0">Aucun livrable déposé pour ce stage.</p>
          } @else {
            <ul class="list-group list-group-flush">
              @for (deliverable of livrables(); track deliverable.id) {
                <li class="list-group-item px-0 d-flex flex-wrap justify-content-between gap-2">
                  <a [href]="deliverable.url" target="_blank" rel="noopener noreferrer">
                    {{ deliverable.titre }} ↗
                  </a>
                  <span class="small text-secondary">{{ deliverable.dateDepot | date:'dd/MM/yyyy' }}</span>
                </li>
              }
            </ul>
          }
        </div></section>
      }
    </div>
  `,
})
export class TeacherPageComponent implements OnInit {
  private readonly api = inject(StageApiService);

  readonly teachers = signal<Enseignant[]>([]);
  readonly students = signal<EtudiantEnseignant[]>([]);
  readonly stage = signal<StageEnseignant | null>(null);
  readonly reunions = signal<Reunion[]>([]);
  readonly observations = signal<Observation[]>([]);
  readonly etapes = signal<Etape[]>([]);
  readonly livrables = signal<Livrable[]>([]);
  readonly selectedTeacherId = signal<number | null>(null);
  readonly selectedStageId = signal<number | null>(null);
  readonly loadingTeachers = signal(true);
  readonly loadingStudents = signal(false);
  readonly loadingStage = signal(false);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  meetingForm = { id: null as number | null, date: '', compteRendu: '' };
  observationForm = { texte: '', recommandation: '' };
  stepTitle = '';

  ngOnInit(): void {
    void this.loadTeachers();
  }

  studentCountWithoutStage(): number {
    return this.students().filter((student) => student.stages.length === 0).length;
  }

  stepLabel(step: Etape): string {
    return step.statut === 'VALIDEE' ? 'Validée' : step.statut === 'DECLAREE' ? 'Déclarée' : 'À faire';
  }

  async selectTeacher(id: number | null): Promise<void> {
    this.selectedTeacherId.set(id);
    this.selectedStageId.set(null);
    this.stage.set(null);
    this.students.set([]);
    if (id === null) return;
    this.loadingStudents.set(true);
    this.clearMessages();
    try {
      this.students.set(await firstValueFrom(this.api.getEtudiantsEncadres(id)));
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
    } finally {
      this.loadingStudents.set(false);
    }
  }

  async selectStage(id: number | null): Promise<void> {
    this.selectedStageId.set(id);
    this.stage.set(null);
    this.clearMessages();
    if (id === null) return;
    try {
      await this.loadStage();
    } catch {
      // loadStage already exposes the API error in the page.
    }
  }

  editMeeting(meeting: Reunion): void {
    this.meetingForm = { id: meeting.id, date: meeting.date, compteRendu: meeting.compteRendu };
  }

  resetMeeting(): void {
    this.meetingForm = { id: null, date: '', compteRendu: '' };
  }

  async saveMeeting(form: NgForm): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    if (teacherId === null || stageId === null) return;
    const request = {
      date: this.meetingForm.date,
      compteRendu: this.meetingForm.compteRendu.trim(),
    };
    const meetingId = this.meetingForm.id;
    await this.perform(async () => {
      if (meetingId === null) {
        await firstValueFrom(this.api.createReunion(teacherId, stageId, request));
      } else {
        await firstValueFrom(this.api.updateReunion(teacherId, stageId, meetingId, request));
      }
      this.resetMeeting();
      form.resetForm();
    }, 'Réunion enregistrée.');
  }

  async deleteMeeting(meeting: Reunion): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    if (teacherId === null || stageId === null
        || !confirm(`Supprimer la réunion du ${meeting.date} ?`)) return;
    await this.perform(
      () => firstValueFrom(this.api.deleteReunion(teacherId, stageId, meeting.id)),
      'Réunion supprimée.');
  }

  async addObservation(form: NgForm): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    if (teacherId === null || stageId === null) return;
    const request = {
      texte: this.observationForm.texte.trim(),
      recommandation: this.observationForm.recommandation.trim(),
    };
    await this.perform(async () => {
      await firstValueFrom(this.api.createObservation(teacherId, stageId, request));
      this.observationForm = { texte: '', recommandation: '' };
      form.resetForm();
    }, 'Observation ajoutée.');
  }

  async addStep(form: NgForm): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    const titre = this.stepTitle.trim();
    if (teacherId === null || stageId === null || !titre) return;
    await this.perform(async () => {
      await firstValueFrom(this.api.createEtape(teacherId, stageId, { titre }));
      this.stepTitle = '';
      form.resetForm();
    }, 'Étape ajoutée.');
  }

  async validateStep(step: Etape): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    if (teacherId === null || stageId === null
        || !confirm(`Valider l’étape « ${step.titre} » ?`)) return;
    await this.perform(
      () => firstValueFrom(this.api.validateEtape(teacherId, stageId, step.id)),
      'Étape validée.');
  }

  private async loadTeachers(): Promise<void> {
    this.loadingTeachers.set(true);
    try {
      this.teachers.set(await firstValueFrom(this.api.getEnseignants()));
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
    } finally {
      this.loadingTeachers.set(false);
    }
  }

  private async loadStage(): Promise<void> {
    const teacherId = this.selectedTeacherId();
    const stageId = this.selectedStageId();
    if (teacherId === null || stageId === null) return;
    this.loadingStage.set(true);
    try {
      const [stage, reunions, observations, etapes, livrables] = await Promise.all([
        firstValueFrom(this.api.getStageEnseignant(teacherId, stageId)),
        firstValueFrom(this.api.getReunions(teacherId, stageId)),
        firstValueFrom(this.api.getObservationsEnseignant(teacherId, stageId)),
        firstValueFrom(this.api.getEtapesEnseignant(teacherId, stageId)),
        firstValueFrom(this.api.getLivrablesEnseignant(teacherId, stageId)),
      ]);
      this.stage.set(stage);
      this.reunions.set(reunions);
      this.observations.set(observations);
      this.etapes.set(etapes);
      this.livrables.set(livrables);
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
      throw error;
    } finally {
      this.loadingStage.set(false);
    }
  }

  private async perform(action: () => Promise<unknown>, message: string): Promise<void> {
    this.clearMessages();
    this.loading.set(true);
    try {
      await action();
      await this.loadStage();
      if (this.stage() !== null) this.success.set(message);
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  private clearMessages(): void {
    this.error.set(null);
    this.success.set(null);
  }

  private errorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body: unknown = error.error;
      if (body !== null && typeof body === 'object' && 'message' in body
          && typeof body.message === 'string') return body.message;
      if (error.status === 0) return 'Serveur indisponible. Vérifiez le backend.';
      return `La requête a échoué (HTTP ${error.status}).`;
    }
    return 'Une erreur inattendue est survenue.';
  }
}
