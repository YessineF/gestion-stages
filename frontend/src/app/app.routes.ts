import { Routes } from '@angular/router';
import { AdminPageComponent } from './admin-page.component';
import { HomePageComponent } from './home-page.component';
import { StudentPageComponent } from './student-page.component';
import { TeacherPageComponent } from './teacher-page.component';

export const appRoutes: Routes = [
  { path: '', component: HomePageComponent, title: 'Accueil | Gestion des stages' },
  { path: 'admin', component: AdminPageComponent, title: 'Administrateur | Gestion des stages' },
  { path: 'enseignant', component: TeacherPageComponent, title: 'Enseignant | Gestion des stages' },
  { path: 'etudiant', component: StudentPageComponent, title: 'Étudiant | Gestion des stages' },
  { path: '**', redirectTo: '' },
];
