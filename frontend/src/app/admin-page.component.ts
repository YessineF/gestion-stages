import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import {
  AdminEtudiant,
  AdminStage,
  Enseignant,
  Entreprise,
  EtudiantRequest,
  EnseignantRequest,
  EntrepriseRequest,
  StageRequest,
  Statistiques,
} from './models';
import { StageApiService } from './api.service';

type AdminSection = 'etudiants' | 'enseignants' | 'entreprises' | 'stages';

@Component({
  selector: 'app-admin-page',
  standalone: true,
  imports: [DatePipe, FormsModule],
  template: `
    <div class="container py-4 py-lg-5">
      <p class="text-uppercase small fw-semibold text-secondary mb-1">Administration</p>
      <h2 class="h3 mb-4">Gérer les stages et les utilisateurs</h2>
      @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
      @if (success()) { <div class="alert alert-success" role="status">{{ success() }}</div> }

      <div class="row g-3 mb-4">
        <div class="col-12 col-sm-4">
          <div class="card section-card h-100"><div class="card-body">
            <div class="small text-secondary">En attente</div>
            <div class="display-6">{{ statistiques().enAttente }}</div>
          </div></div>
        </div>
        <div class="col-12 col-sm-4">
          <div class="card section-card h-100"><div class="card-body">
            <div class="small text-secondary">En cours</div>
            <div class="display-6 text-primary">{{ statistiques().enCours }}</div>
          </div></div>
        </div>
        <div class="col-12 col-sm-4">
          <div class="card section-card h-100"><div class="card-body">
            <div class="small text-secondary">Terminés</div>
            <div class="display-6 text-success">{{ statistiques().termine }}</div>
          </div></div>
        </div>
      </div>

      <nav class="nav nav-pills gap-2 mb-4" aria-label="Rubriques d'administration">
        <button class="nav-link" [class.active]="section() === 'etudiants'"
          (click)="section.set('etudiants')">Étudiants</button>
        <button class="nav-link" [class.active]="section() === 'enseignants'"
          (click)="section.set('enseignants')">Enseignants</button>
        <button class="nav-link" [class.active]="section() === 'entreprises'"
          (click)="section.set('entreprises')">Entreprises</button>
        <button class="nav-link" [class.active]="section() === 'stages'"
          (click)="section.set('stages')">Stages</button>
      </nav>

      @if (loading()) {
        <div class="text-center text-secondary py-5" role="status">
          <span class="spinner-border text-primary" aria-hidden="true"></span>
          <p class="mt-3 mb-0">Chargement des données…</p>
        </div>
      } @else {
        @if (section() === 'etudiants') {
          <section class="card section-card mb-4">
            <div class="card-body p-4">
              <h3 class="h5">{{ studentForm.id ? 'Modifier l’étudiant' : 'Ajouter un étudiant' }}</h3>
              <form #studentEditor="ngForm" (ngSubmit)="saveStudent(studentEditor)">
                <div class="row g-3">
                  <div class="col-12 col-md-4">
                    <label class="form-label" for="student-name">Nom</label>
                    <input id="student-name" class="form-control" name="studentName" required
                      [(ngModel)]="studentForm.nom">
                  </div>
                  <div class="col-12 col-md-4">
                    <label class="form-label" for="student-email">E-mail</label>
                    <input id="student-email" class="form-control" name="studentEmail" type="email"
                      required [(ngModel)]="studentForm.email">
                  </div>
                  <div class="col-12 col-md-4">
                    <label class="form-label" for="student-class">Classe</label>
                    <input id="student-class" class="form-control" name="studentClass" required
                      [(ngModel)]="studentForm.classe">
                  </div>
                  @if (studentForm.id === null) {
                    <div class="col-12 col-md-4">
                      <label class="form-label" for="student-password">Mot de passe initial</label>
                      <input id="student-password" class="form-control" name="studentPassword"
                        type="password" autocomplete="new-password" required minlength="10" maxlength="72"
                        [(ngModel)]="studentForm.motDePasse" #studentPassword="ngModel"
                        [class.is-invalid]="studentPassword.invalid && studentPassword.touched">
                      @if (studentPassword.invalid && studentPassword.touched) {
                        <div class="invalid-feedback">Au moins 10 caractères sont requis.</div>
                      }
                      <div class="form-text">À transmettre à l’étudiant de façon sécurisée.</div>
                    </div>
                  }
                </div>
                <div class="d-flex gap-2 mt-3">
                  <button class="btn btn-primary" type="submit"
                    [disabled]="studentEditor.invalid || loading()">
                    {{ studentForm.id ? 'Enregistrer' : 'Ajouter' }}
                  </button>
                  @if (studentForm.id) {
                    <button class="btn btn-outline-secondary" type="button" (click)="resetStudent()">
                      Annuler
                    </button>
                  }
                </div>
              </form>
            </div>
          </section>
          <section class="card section-card"><div class="card-body p-4">
            <h3 class="h5">Étudiants inscrits</h3>
            @if (etudiants().length === 0) {
              <p class="text-secondary mb-0">Aucun étudiant enregistré.</p>
            } @else {
              <div class="table-responsive">
                <table class="table table-hover align-middle">
                  <thead><tr><th>Nom</th><th>E-mail</th><th>Classe</th><th>Encadrant</th><th>Actions</th></tr></thead>
                  <tbody>
                    @for (student of etudiants(); track student.id) {
                      <tr>
                        <td>{{ student.nom }}</td><td>{{ student.email }}</td><td>{{ student.classe }}</td>
                        <td>
                          <select class="form-select form-select-sm" [name]="'teacher-' + student.id"
                            [ngModel]="student.encadrantId"
                            (ngModelChange)="assignTeacher(student, $event)">
                            <option [ngValue]="null">Affecter…</option>
                            @for (teacher of enseignants(); track teacher.id) {
                              <option [ngValue]="teacher.id">{{ teacher.nom }}</option>
                            }
                          </select>
                          @if (student.encadrantNom) {
                            <span class="small text-secondary">{{ student.encadrantNom }}</span>
                          }
                        </td>
                        <td class="text-nowrap">
                          <button class="btn btn-sm btn-outline-primary me-2" type="button"
                            (click)="editStudent(student)">Modifier</button>
                          <button class="btn btn-sm btn-outline-danger" type="button"
                            (click)="deleteStudent(student)">Supprimer</button>
                        </td>
                      </tr>
                    }
                  </tbody>
                </table>
              </div>
            }
          </div></section>
        }

        @if (section() === 'enseignants') {
          <section class="card section-card mb-4"><div class="card-body p-4">
            <h3 class="h5">{{ teacherForm.id ? 'Modifier l’enseignant' : 'Ajouter un enseignant' }}</h3>
            <form #teacherEditor="ngForm" (ngSubmit)="saveTeacher(teacherEditor)">
              <div class="row g-3">
                <div class="col-12 col-md-4">
                  <label class="form-label" for="teacher-name">Nom</label>
                  <input id="teacher-name" class="form-control" name="teacherName" required
                    [(ngModel)]="teacherForm.nom">
                </div>
                <div class="col-12 col-md-4">
                  <label class="form-label" for="teacher-email">E-mail</label>
                  <input id="teacher-email" class="form-control" name="teacherEmail" type="email"
                    required [(ngModel)]="teacherForm.email">
                </div>
                @if (teacherForm.id === null) {
                  <div class="col-12 col-md-4">
                    <label class="form-label" for="teacher-password">Mot de passe initial</label>
                    <input id="teacher-password" class="form-control" name="teacherPassword"
                      type="password" autocomplete="new-password" required minlength="10" maxlength="72"
                      [(ngModel)]="teacherForm.motDePasse" #teacherPassword="ngModel"
                      [class.is-invalid]="teacherPassword.invalid && teacherPassword.touched">
                    @if (teacherPassword.invalid && teacherPassword.touched) {
                      <div class="invalid-feedback">Au moins 10 caractères sont requis.</div>
                    }
                    <div class="form-text">À transmettre à l’enseignant de façon sécurisée.</div>
                  </div>
                }
              </div>
              <div class="d-flex gap-2 mt-3">
                <button class="btn btn-primary" type="submit"
                  [disabled]="teacherEditor.invalid || loading()">
                  {{ teacherForm.id ? 'Enregistrer' : 'Ajouter' }}
                </button>
                @if (teacherForm.id) {
                  <button class="btn btn-outline-secondary" type="button" (click)="resetTeacher()">Annuler</button>
                }
              </div>
            </form>
          </div></section>
          <section class="card section-card"><div class="card-body p-4">
            <h3 class="h5">Enseignants encadrants</h3>
            @if (enseignants().length === 0) {
              <p class="text-secondary mb-0">Aucun enseignant enregistré.</p>
            } @else {
              <div class="table-responsive"><table class="table table-hover align-middle">
                <thead><tr><th>Nom</th><th>E-mail</th><th>Actions</th></tr></thead>
                <tbody>@for (teacher of enseignants(); track teacher.id) {
                  <tr><td>{{ teacher.nom }}</td><td>{{ teacher.email }}</td><td class="text-nowrap">
                    <button class="btn btn-sm btn-outline-primary me-2" type="button"
                      (click)="editTeacher(teacher)">Modifier</button>
                    <button class="btn btn-sm btn-outline-danger" type="button"
                      (click)="deleteTeacher(teacher)">Supprimer</button>
                  </td></tr>
                }</tbody>
              </table></div>
            }
          </div></section>
        }

        @if (section() === 'entreprises') {
          <section class="card section-card mb-4"><div class="card-body p-4">
            <h3 class="h5">{{ companyForm.id ? 'Modifier l’entreprise' : 'Ajouter une entreprise' }}</h3>
            <form #companyEditor="ngForm" (ngSubmit)="saveCompany(companyEditor)">
              <div class="row g-3">
                <div class="col-12 col-md-4">
                  <label class="form-label" for="company-name">Nom</label>
                  <input id="company-name" class="form-control" name="companyName" required
                    [(ngModel)]="companyForm.nom">
                </div>
                <div class="col-12 col-md-4">
                  <label class="form-label" for="company-address">Adresse</label>
                  <input id="company-address" class="form-control" name="companyAddress"
                    [(ngModel)]="companyForm.adresse">
                </div>
                <div class="col-12 col-md-4">
                  <label class="form-label" for="company-contact">Contact</label>
                  <input id="company-contact" class="form-control" name="companyContact"
                    [(ngModel)]="companyForm.contact">
                </div>
              </div>
              <div class="d-flex gap-2 mt-3">
                <button class="btn btn-primary" type="submit"
                  [disabled]="companyEditor.invalid || loading()">
                  {{ companyForm.id ? 'Enregistrer' : 'Ajouter' }}
                </button>
                @if (companyForm.id) {
                  <button class="btn btn-outline-secondary" type="button" (click)="resetCompany()">Annuler</button>
                }
              </div>
            </form>
          </div></section>
          <section class="card section-card"><div class="card-body p-4">
            <h3 class="h5">Entreprises d’accueil</h3>
            @if (entreprises().length === 0) {
              <p class="text-secondary mb-0">Aucune entreprise enregistrée.</p>
            } @else {
              <div class="table-responsive"><table class="table table-hover align-middle">
                <thead><tr><th>Nom</th><th>Adresse</th><th>Contact</th><th>Actions</th></tr></thead>
                <tbody>@for (company of entreprises(); track company.id) {
                  <tr><td>{{ company.nom }}</td><td>{{ company.adresse || '—' }}</td>
                    <td>{{ company.contact || '—' }}</td><td class="text-nowrap">
                      <button class="btn btn-sm btn-outline-primary me-2" type="button"
                        (click)="editCompany(company)">Modifier</button>
                      <button class="btn btn-sm btn-outline-danger" type="button"
                        (click)="deleteCompany(company)">Supprimer</button>
                    </td>
                  </tr>
                }</tbody>
              </table></div>
            }
          </div></section>
        }

        @if (section() === 'stages') {
          <section class="card section-card mb-4"><div class="card-body p-4">
            <h3 class="h5">Créer un stage</h3>
            <form #stageEditor="ngForm" (ngSubmit)="saveStage(stageEditor)">
              <div class="row g-3">
                <div class="col-12 col-lg-4">
                  <label class="form-label" for="stage-subject">Sujet</label>
                  <input id="stage-subject" class="form-control" name="stageSubject" required
                    [(ngModel)]="stageForm.sujet">
                </div>
                <div class="col-12 col-md-6 col-lg-2">
                  <label class="form-label" for="stage-start">Début</label>
                  <input id="stage-start" class="form-control" type="date" name="stageStart" required
                    [(ngModel)]="stageForm.dateDebut">
                </div>
                <div class="col-12 col-md-6 col-lg-2">
                  <label class="form-label" for="stage-end">Fin</label>
                  <input id="stage-end" class="form-control" type="date" name="stageEnd" required
                    [(ngModel)]="stageForm.dateFin">
                </div>
                <div class="col-12 col-md-6 col-lg-2">
                  <label class="form-label" for="stage-student">Étudiant</label>
                  <select id="stage-student" class="form-select" name="stageStudent" required
                    [(ngModel)]="stageForm.etudiantId">
                    <option [ngValue]="0">Choisir…</option>
                    @for (student of etudiants(); track student.id) {
                      <option [ngValue]="student.id">{{ student.nom }}</option>
                    }
                  </select>
                </div>
                <div class="col-12 col-md-6 col-lg-2">
                  <label class="form-label" for="stage-company">Entreprise</label>
                  <select id="stage-company" class="form-select" name="stageCompany" required
                    [(ngModel)]="stageForm.entrepriseId">
                    <option [ngValue]="0">Choisir…</option>
                    @for (company of entreprises(); track company.id) {
                      <option [ngValue]="company.id">{{ company.nom }}</option>
                    }
                  </select>
                </div>
              </div>
              <button class="btn btn-primary mt-3" type="submit"
                [disabled]="stageEditor.invalid || !stageForm.etudiantId || !stageForm.entrepriseId || loading()">
                Créer le stage
              </button>
            </form>
          </div></section>
          <section class="card section-card"><div class="card-body p-4">
            <h3 class="h5">Stages</h3>
            @if (stages().length === 0) {
              <p class="text-secondary mb-0">Aucun stage enregistré.</p>
            } @else {
              <div class="table-responsive"><table class="table table-hover align-middle">
                <thead><tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th>Période</th><th>Statut</th></tr></thead>
                <tbody>@for (stage of stages(); track stage.id) {
                  <tr>
                    <td>{{ stage.sujet }}</td><td>{{ stage.etudiantNom }}</td><td>{{ stage.entreprise }}</td>
                    <td>{{ stage.dateDebut | date:'dd/MM/yyyy' }} – {{ stage.dateFin | date:'dd/MM/yyyy' }}</td>
                    <td><select class="form-select form-select-sm" [name]="'status-' + stage.id"
                      [ngModel]="stage.statut" (change)="changeStatus(stage, $event)">
                      @for (status of statuses; track status) {
                        <option [value]="status">{{ statusLabel(status) }}</option>
                      }
                    </select></td>
                  </tr>
                }</tbody>
              </table></div>
            }
          </div></section>
        }
      }
    </div>
  `,
})
export class AdminPageComponent implements OnInit {
  private readonly api = inject(StageApiService);

  readonly section = signal<AdminSection>('etudiants');
  readonly etudiants = signal<AdminEtudiant[]>([]);
  readonly enseignants = signal<Enseignant[]>([]);
  readonly entreprises = signal<Entreprise[]>([]);
  readonly stages = signal<AdminStage[]>([]);
  readonly statistiques = signal<Statistiques>({ enAttente: 0, enCours: 0, termine: 0 });
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);
  readonly statuses = ['EN_ATTENTE', 'EN_COURS', 'TERMINE'] as const;

  studentForm = { id: null as number | null, nom: '', email: '', classe: '', motDePasse: '' };
  teacherForm = { id: null as number | null, nom: '', email: '', motDePasse: '' };
  companyForm = { id: null as number | null, nom: '', adresse: '', contact: '' };
  stageForm: StageRequest = { sujet: '', dateDebut: '', dateFin: '', etudiantId: 0, entrepriseId: 0 };

  ngOnInit(): void {
    void this.loadInitialData();
  }

  async saveStudent(form: { resetForm: () => void }): Promise<void> {
    const request: EtudiantRequest = {
      nom: this.studentForm.nom.trim(),
      email: this.studentForm.email.trim(),
      classe: this.studentForm.classe.trim(),
    };
    const id = this.studentForm.id;
    await this.perform(async () => {
      if (id === null) {
        await firstValueFrom(this.api.createEtudiant({
          ...request,
          motDePasse: this.studentForm.motDePasse,
        }));
      } else {
        await firstValueFrom(this.api.updateEtudiant(id, request));
      }
      this.resetStudent();
      form.resetForm();
    }, id === null ? 'Étudiant et compte créés.' : 'Étudiant modifié.');
  }

  editStudent(student: AdminEtudiant): void {
    this.studentForm = {
      id: student.id, nom: student.nom, email: student.email, classe: student.classe, motDePasse: '',
    };
  }

  resetStudent(): void {
    this.studentForm = { id: null, nom: '', email: '', classe: '', motDePasse: '' };
  }

  async assignTeacher(student: AdminEtudiant, teacherId: number | null): Promise<void> {
    if (teacherId === null || teacherId === student.encadrantId) return;
    await this.perform(
      () => firstValueFrom(this.api.assignEncadrant(student.id, teacherId)),
      'Encadrant affecté.');
  }

  async deleteStudent(student: AdminEtudiant): Promise<void> {
    if (!confirm(`Supprimer l’étudiant « ${student.nom} » ?`)) return;
    await this.perform(() => firstValueFrom(this.api.deleteEtudiant(student.id)), 'Étudiant supprimé.');
  }

  async saveTeacher(form: { resetForm: () => void }): Promise<void> {
    const request: EnseignantRequest = {
      nom: this.teacherForm.nom.trim(), email: this.teacherForm.email.trim(),
    };
    const id = this.teacherForm.id;
    await this.perform(async () => {
      if (id === null) {
        await firstValueFrom(this.api.createEnseignant({
          ...request,
          motDePasse: this.teacherForm.motDePasse,
        }));
      } else {
        await firstValueFrom(this.api.updateEnseignant(id, request));
      }
      this.resetTeacher();
      form.resetForm();
    }, id === null ? 'Enseignant et compte créés.' : 'Enseignant modifié.');
  }

  editTeacher(teacher: Enseignant): void {
    this.teacherForm = { id: teacher.id, nom: teacher.nom, email: teacher.email, motDePasse: '' };
  }

  resetTeacher(): void {
    this.teacherForm = { id: null, nom: '', email: '', motDePasse: '' };
  }

  async deleteTeacher(teacher: Enseignant): Promise<void> {
    if (!confirm(`Supprimer l’enseignant « ${teacher.nom} » ?`)) return;
    await this.perform(
      () => firstValueFrom(this.api.deleteEnseignant(teacher.id)), 'Enseignant supprimé.');
  }

  async saveCompany(form: { resetForm: () => void }): Promise<void> {
    const request: EntrepriseRequest = {
      nom: this.companyForm.nom.trim(),
      adresse: this.companyForm.adresse.trim(),
      contact: this.companyForm.contact.trim(),
    };
    const id = this.companyForm.id;
    await this.perform(async () => {
      if (id === null) await firstValueFrom(this.api.createEntreprise(request));
      else await firstValueFrom(this.api.updateEntreprise(id, request));
      this.resetCompany();
      form.resetForm();
    }, 'Entreprise enregistrée.');
  }

  editCompany(company: Entreprise): void {
    this.companyForm = {
      id: company.id, nom: company.nom, adresse: company.adresse ?? '', contact: company.contact ?? '',
    };
  }

  resetCompany(): void {
    this.companyForm = { id: null, nom: '', adresse: '', contact: '' };
  }

  async deleteCompany(company: Entreprise): Promise<void> {
    if (!confirm(`Supprimer l’entreprise « ${company.nom} » ?`)) return;
    await this.perform(
      () => firstValueFrom(this.api.deleteEntreprise(company.id)), 'Entreprise supprimée.');
  }

  async saveStage(form: { resetForm: () => void }): Promise<void> {
    const request = { ...this.stageForm, sujet: this.stageForm.sujet.trim() };
    await this.perform(async () => {
      await firstValueFrom(this.api.createStage(request));
      this.stageForm = { sujet: '', dateDebut: '', dateFin: '', etudiantId: 0, entrepriseId: 0 };
      form.resetForm();
    }, 'Stage créé.');
  }

  async changeStatus(stage: AdminStage, event: Event): Promise<void> {
    const select = event.target;
    if (!(select instanceof HTMLSelectElement)) return;
    const status = select.value;
    if (!this.statuses.includes(status as typeof this.statuses[number]) || status === stage.statut) return;
    await this.perform(
      () => firstValueFrom(this.api.updateStageStatus(stage.id, status)), 'Statut du stage mis à jour.');
  }

  statusLabel(status: string): string {
    return status === 'EN_ATTENTE' ? 'En attente' : status === 'EN_COURS' ? 'En cours' : 'Terminé';
  }

  private async loadInitialData(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      await this.refresh();
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  private async perform(action: () => Promise<unknown>, message: string): Promise<void> {
    this.error.set(null);
    this.success.set(null);
    this.loading.set(true);
    try {
      await action();
      await this.refresh();
      this.success.set(message);
    } catch (error: unknown) {
      this.error.set(this.errorMessage(error));
    } finally {
      this.loading.set(false);
    }
  }

  private async refresh(): Promise<void> {
    const [students, teachers, companies, stages, stats] = await Promise.all([
      firstValueFrom(this.api.getAdminEtudiants()),
      firstValueFrom(this.api.getAdminEnseignants()),
      firstValueFrom(this.api.getEntreprises()),
      firstValueFrom(this.api.getAdminStages()),
      firstValueFrom(this.api.getStatistiques()),
    ]);
    this.etudiants.set(students);
    this.enseignants.set(teachers);
    this.entreprises.set(companies);
    this.stages.set(stages);
    this.statistiques.set(stats);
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
