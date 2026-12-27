import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

export const authenticatedGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.user() !== null) return true;
  return inject(Router).createUrlTree(['/connexion'], {
    queryParams: { returnUrl: state.url },
  });
};

export function roleGuard(role: Role): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const user = auth.user();
    if (user === null) return inject(Router).createUrlTree(['/connexion']);
    if (user.role === role) return true;
    return inject(Router).createUrlTree([auth.homeFor(user.role)]);
  };
}
