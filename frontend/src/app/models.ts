export interface Etudiant {
  id: number;
  nom: string;
  classe: string;
}

export interface Stage {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  statut: string;
  entreprise: string;
  encadrant: string | null;
}

export type StatutEtape = 'A_FAIRE' | 'DECLAREE' | 'VALIDEE';

export interface Etape {
  id: number;
  titre: string;
  avancement: number;
  travaux: string | null;
  statut: StatutEtape;
}

export interface AvancementRequest {
  avancement: number;
  travaux: string;
}

export interface Livrable {
  id: number;
  titre: string;
  url: string;
  dateDepot: string;
}

export interface LivrableRequest {
  titre: string;
  url: string;
}

export interface Observation {
  id: number;
  texte: string;
  recommandation: string | null;
  date: string;
}

export interface AdminEtudiant extends Etudiant {
  email: string;
  encadrantId: number | null;
  encadrantNom: string | null;
}

export interface EtudiantRequest {
  nom: string;
  email: string;
  classe: string;
}

export interface EtudiantCreationRequest extends EtudiantRequest {
  motDePasse: string;
}

export interface Enseignant {
  id: number;
  nom: string;
  email: string;
}

export interface EnseignantRequest {
  nom: string;
  email: string;
}

export interface EnseignantCreationRequest extends EnseignantRequest {
  motDePasse: string;
}

export interface Entreprise {
  id: number;
  nom: string;
  adresse: string | null;
  contact: string | null;
}

export interface EntrepriseRequest {
  nom: string;
  adresse: string;
  contact: string;
}

export interface AdminStage {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  statut: string;
  etudiantId: number;
  etudiantNom: string;
  entrepriseId: number;
  entreprise: string;
  encadrantId: number | null;
  encadrant: string | null;
}

export interface StageRequest {
  sujet: string;
  dateDebut: string;
  dateFin: string;
  etudiantId: number;
  entrepriseId: number;
}

export interface EtudiantEnseignant {
  id: number;
  nom: string;
  email: string;
  classe: string;
  stages: StageResume[];
}

export interface StageResume {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  statut: string;
}

export interface StageEnseignant {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  statut: string;
  etudiantId: number;
  etudiantNom: string;
  etudiantClasse: string;
  entreprise: string;
}

export interface Reunion {
  id: number;
  date: string;
  compteRendu: string;
}

export interface ReunionRequest {
  date: string;
  compteRendu: string;
}

export interface ObservationRequest {
  texte: string;
  recommandation: string;
}

export interface EtapeRequest {
  titre: string;
}

export interface Statistiques {
  enAttente: number;
  enCours: number;
  termine: number;
}

export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

export interface AuthUser {
  email: string;
  nom: string;
  role: Role;
  profilId: number;
}

export interface LoginRequest {
  email: string;
  motDePasse: string;
}
