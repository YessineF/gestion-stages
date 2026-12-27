import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="container py-5">
      <section class="card section-card mx-auto" style="max-width: 32rem">
        <div class="card-body p-4 p-md-5">
          <p class="text-uppercase small fw-semibold text-secondary mb-1">Espace sécurisé</p>
          <h2 class="h3 mb-4">Connexion</h2>
          @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
          <form #form="ngForm" (ngSubmit)="submit()">
            <div class="mb-3">
              <label class="form-label" for="email">Adresse e-mail</label>
              <input class="form-control" id="email" name="email" type="email" required email
                autocomplete="username" [(ngModel)]="email" #emailInput="ngModel"
                [class.is-invalid]="emailInput.invalid && emailInput.touched">
              @if (emailInput.invalid && emailInput.touched) {
                <div class="invalid-feedback">Saisissez une adresse e-mail valide.</div>
              }
            </div>
            <div class="mb-3">
              <label class="form-label" for="password">Mot de passe</label>
              <input class="form-control" id="password" name="password" type="password"
                autocomplete="current-password" required [(ngModel)]="motDePasse">
            </div>
            <button class="btn btn-primary w-100" type="submit" [disabled]="form.invalid || loading()">
              @if (loading()) { <span class="spinner-border spinner-border-sm me-2"></span> }
              Se connecter
            </button>
          </form>
        </div>
      </section>
    </div>
  `,
})
export class LoginPageComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  email = '';
  motDePasse = '';
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  async submit(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const user = await this.auth.login({ email: this.email.trim(), motDePasse: this.motDePasse });
      const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
      const target = returnUrl?.startsWith('/') && !returnUrl.startsWith('//')
        ? returnUrl : this.auth.homeFor(user.role);
      await this.router.navigateByUrl(target);
    } catch (error: unknown) {
      this.error.set(this.auth.messageFor(error));
    } finally {
      this.loading.set(false);
    }
  }
}
