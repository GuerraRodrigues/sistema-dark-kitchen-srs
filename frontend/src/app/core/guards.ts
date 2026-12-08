import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { UiService } from './ui.service';

/** Exige login; redireciona ao /login com returnUrl. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.autenticado) return true;
  return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

/**
 * Exige um dos perfis informados em route.data['roles'].
 * RBAC da UI: ADMIN tudo; GERENTE sem usuarios; COZINHEIRO so pedidos;
 * CLIENTE sem acesso ao admin. (O backend continua sendo a autoridade.)
 */
export const roleGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const ui = inject(UiService);
  const roles: string[] = route.data?.['roles'] ?? [];
  if (!auth.autenticado) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }
  if (!roles.length || auth.hasRole(...roles)) return true;
  ui.warning('Voce nao tem permissao para acessar esta area.');
  return router.createUrlTree([auth.isStaff ? '/admin/pedidos' : '/cardapio']);
};
