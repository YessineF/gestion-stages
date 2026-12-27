import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AvancementRequest,
  AdminEtudiant,
  AdminStage,
  Etape,
  EtapeRequest,
  EtudiantEnseignant,
  EtudiantCreationRequest,
  EtudiantRequest,
  Enseignant,
  EnseignantCreationRequest,
  EnseignantRequest,
  Entreprise,
  EntrepriseRequest,
  Etudiant,
  Livrable,
  LivrableRequest,
  Observation,
  ObservationRequest,
  Reunion,
  ReunionRequest,
  StageEnseignant,
  StageRequest,
  Statistiques,
  Stage,
} from './models';

@Injectable({ providedIn: 'root' })
export class StageApiService {
  private readonly http = inject(HttpClient);

  getEtudiants(): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>('/api/etudiants');
  }

  getStage(etudiantId: number): Observable<Stage> {
    return this.http.get<Stage>(`/api/etudiants/${etudiantId}/stage`);
  }

  getMonStage(): Observable<Stage> {
    return this.http.get<Stage>('/api/etudiants/me/stage');
  }

  getEtapes(stageId: number): Observable<Etape[]> {
    return this.http.get<Etape[]>(`/api/stages/${stageId}/etapes`);
  }

  updateAvancement(etapeId: number, request: AvancementRequest): Observable<Etape> {
    return this.http.put<Etape>(`/api/etapes/${etapeId}/avancement`, request);
  }

  getLivrables(stageId: number): Observable<Livrable[]> {
    return this.http.get<Livrable[]>(`/api/stages/${stageId}/livrables`);
  }

  addLivrable(stageId: number, request: LivrableRequest): Observable<Livrable> {
    return this.http.post<Livrable>(`/api/stages/${stageId}/livrables`, request);
  }

  getObservations(stageId: number): Observable<Observation[]> {
    return this.http.get<Observation[]>(`/api/stages/${stageId}/observations`);
  }

  getAdminEtudiants(): Observable<AdminEtudiant[]> {
    return this.http.get<AdminEtudiant[]>('/api/admin/etudiants');
  }

  createEtudiant(request: EtudiantCreationRequest): Observable<AdminEtudiant> {
    return this.http.post<AdminEtudiant>('/api/admin/etudiants', request);
  }

  updateEtudiant(id: number, request: EtudiantRequest): Observable<AdminEtudiant> {
    return this.http.put<AdminEtudiant>(`/api/admin/etudiants/${id}`, request);
  }

  deleteEtudiant(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/etudiants/${id}`);
  }

  assignEncadrant(etudiantId: number, enseignantId: number): Observable<AdminEtudiant> {
    return this.http.put<AdminEtudiant>(`/api/admin/etudiants/${etudiantId}/encadrant`, { enseignantId });
  }

  getAdminEnseignants(): Observable<Enseignant[]> {
    return this.http.get<Enseignant[]>('/api/admin/enseignants');
  }

  createEnseignant(request: EnseignantCreationRequest): Observable<Enseignant> {
    return this.http.post<Enseignant>('/api/admin/enseignants', request);
  }

  updateEnseignant(id: number, request: EnseignantRequest): Observable<Enseignant> {
    return this.http.put<Enseignant>(`/api/admin/enseignants/${id}`, request);
  }

  deleteEnseignant(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/enseignants/${id}`);
  }

  getEntreprises(): Observable<Entreprise[]> {
    return this.http.get<Entreprise[]>('/api/admin/entreprises');
  }

  createEntreprise(request: EntrepriseRequest): Observable<Entreprise> {
    return this.http.post<Entreprise>('/api/admin/entreprises', request);
  }

  updateEntreprise(id: number, request: EntrepriseRequest): Observable<Entreprise> {
    return this.http.put<Entreprise>(`/api/admin/entreprises/${id}`, request);
  }

  deleteEntreprise(id: number): Observable<void> {
    return this.http.delete<void>(`/api/admin/entreprises/${id}`);
  }

  getAdminStages(): Observable<AdminStage[]> {
    return this.http.get<AdminStage[]>('/api/admin/stages');
  }

  createStage(request: StageRequest): Observable<AdminStage> {
    return this.http.post<AdminStage>('/api/admin/stages', request);
  }

  updateStageStatus(id: number, statut: string): Observable<AdminStage> {
    return this.http.put<AdminStage>(`/api/admin/stages/${id}/statut`, { statut });
  }

  getStatistiques(): Observable<Statistiques> {
    return this.http.get<Statistiques>('/api/admin/statistiques');
  }

  getEnseignants(): Observable<Enseignant[]> {
    return this.http.get<Enseignant[]>('/api/enseignants');
  }

  getEtudiantsEncadres(enseignantId: number): Observable<EtudiantEnseignant[]> {
    return this.http.get<EtudiantEnseignant[]>(`/api/enseignants/${enseignantId}/etudiants`);
  }

  getStageEnseignant(enseignantId: number, stageId: number): Observable<StageEnseignant> {
    return this.http.get<StageEnseignant>(`/api/enseignants/${enseignantId}/stages/${stageId}`);
  }

  getReunions(enseignantId: number, stageId: number): Observable<Reunion[]> {
    return this.http.get<Reunion[]>(`${this.stageUrl(enseignantId, stageId)}/reunions`);
  }

  createReunion(enseignantId: number, stageId: number, request: ReunionRequest): Observable<Reunion> {
    return this.http.post<Reunion>(`${this.stageUrl(enseignantId, stageId)}/reunions`, request);
  }

  updateReunion(enseignantId: number, stageId: number, reunionId: number,
      request: ReunionRequest): Observable<Reunion> {
    return this.http.put<Reunion>(
      `${this.stageUrl(enseignantId, stageId)}/reunions/${reunionId}`, request);
  }

  deleteReunion(enseignantId: number, stageId: number, reunionId: number): Observable<void> {
    return this.http.delete<void>(`${this.stageUrl(enseignantId, stageId)}/reunions/${reunionId}`);
  }

  getObservationsEnseignant(enseignantId: number, stageId: number): Observable<Observation[]> {
    return this.http.get<Observation[]>(`${this.stageUrl(enseignantId, stageId)}/observations`);
  }

  createObservation(enseignantId: number, stageId: number,
      request: ObservationRequest): Observable<Observation> {
    return this.http.post<Observation>(`${this.stageUrl(enseignantId, stageId)}/observations`, request);
  }

  getEtapesEnseignant(enseignantId: number, stageId: number): Observable<Etape[]> {
    return this.http.get<Etape[]>(`${this.stageUrl(enseignantId, stageId)}/etapes`);
  }

  createEtape(enseignantId: number, stageId: number, request: EtapeRequest): Observable<Etape> {
    return this.http.post<Etape>(`${this.stageUrl(enseignantId, stageId)}/etapes`, request);
  }

  validateEtape(enseignantId: number, stageId: number, etapeId: number): Observable<Etape> {
    return this.http.put<Etape>(
      `${this.stageUrl(enseignantId, stageId)}/etapes/${etapeId}/valider`, {});
  }

  getLivrablesEnseignant(enseignantId: number, stageId: number): Observable<Livrable[]> {
    return this.http.get<Livrable[]>(`${this.stageUrl(enseignantId, stageId)}/livrables`);
  }

  private stageUrl(enseignantId: number, stageId: number): string {
    return `/api/enseignants/${enseignantId}/stages/${stageId}`;
  }
}
