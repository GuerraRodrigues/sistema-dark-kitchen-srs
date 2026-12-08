import { TestBed } from '@angular/core/testing';
import { Router, UrlTree } from '@angular/router';
import { authGuard, roleGuard } from './guards';
import { AuthService } from './auth.service';
import { UiService } from './ui.service';

describe('guards', () => {
  let auth: { autenticado: boolean; isStaff: boolean; hasRole: jest.Mock };
  let router: { createUrlTree: jest.Mock };

  function setup(autenticado: boolean, perfilOk: boolean, isStaff = false): void {
    auth = { autenticado, isStaff, hasRole: jest.fn().mockReturnValue(perfilOk) };
    router = { createUrlTree: jest.fn((commands: any[], extras: any) =>
      ({ commands, extras } as unknown as UrlTree)) };
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: auth },
        { provide: Router, useValue: router },
        { provide: UiService, useValue: { warning: jest.fn() } }
      ]
    });
  }
  const run = (guard: any, route: any = { data: {} }, state: any = { url: '/checkout' }) =>
    TestBed.runInInjectionContext(() => guard(route, state));

  it('authGuard libera logado e redireciona deslogado com returnUrl', () => {
    setup(true, true);
    expect(run(authGuard)).toBe(true);
    TestBed.resetTestingModule();
    setup(false, false);
    const result: any = run(authGuard);
    expect(result.commands).toEqual(['/login']);
    expect(result.extras.queryParams.returnUrl).toBe('/checkout');
  });

  it('roleGuard libera perfil permitido', () => {
    setup(true, true, true);
    expect(run(roleGuard, { data: { roles: ['ADMIN'] } }, { url: '/admin/usuarios' })).toBe(true);
    expect(auth.hasRole).toHaveBeenCalledWith('ADMIN');
  });

  it('roleGuard barra cliente no admin e manda ao cardapio', () => {
    setup(true, false, false);
    const result: any = run(roleGuard, { data: { roles: ['ADMIN', 'GERENTE'] } },
      { url: '/admin/dashboard' });
    expect(result.commands).toEqual(['/cardapio']);
  });

  it('roleGuard manda staff sem permissao para pedidos (ex.: cozinheiro/gerente)', () => {
    setup(true, false, true);
    const result: any = run(roleGuard, { data: { roles: ['ADMIN'] } },
      { url: '/admin/usuarios' });
    expect(result.commands).toEqual(['/admin/pedidos']);
  });
});
