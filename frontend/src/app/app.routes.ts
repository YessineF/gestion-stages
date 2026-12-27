import { Routes } from '@angular/router';
import { AdminPageComponent } from './admin-page.component';
import { HomePageComponent } from './home-page.component';
import { StudentPageComponent } from './student-page.component';
import { TeacherPageComponent } from './teacher-page.component';
import { authenticatedGuard, roleGuard } from './auth.guards';
import { LoginPageComponent } from './login-page.component';

export const appRoutes: Routes = [
  { path: '', component: HomePageComponent, title: 'Accueil | Gestion des stages' },
  { path: 'connexion', component: LoginPageComponent, title: 'Connexion | Gestion des stages' },
  { path: 'admin', component: AdminPageComponent, canActivate: [authenticatedGuard, roleGuard('ADMIN')],
    title: 'Administrateur | Gestion des stages' },
  { path: 'enseignant', component: TeacherPageComponent, canActivate: [authenticatedGuard, roleGuard('ENSEIGNANT')],
    title: 'Enseignant | Gestion des stages' },
  { path: 'etudiant', component: StudentPageComponent, canActivate: [authenticatedGuard, roleGuard('ETUDIANT')],
    title: 'Étudiant | Gestion des stages' },
  { path: '**', redirectTo: '' },
];
