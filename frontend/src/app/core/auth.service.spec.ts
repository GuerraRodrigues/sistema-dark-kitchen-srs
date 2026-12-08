import { of } from 'rxjs';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let http: { post: jest.Mock };
  let auth: AuthService;
  beforeEach(() => {
    localStorage.clear();
    http = { post: jest.fn() };
    auth = new AuthService(http as any);
  });

  it('login salva token/usuario e expoe perfil', done => {
    http.post.mockReturnValue(of({
      token: 'abc', usuario: { id: 1, nome: 'Ana', email: 'ana@x.com', perfil: 'GERENTE' }
    }));
    auth.login('ana@x.com', '123456').subscribe(() => {
      expect(http.post).toHaveBeenCalledWith(
        expect.stringContaining('/api/auth/login'),
        { email: 'ana@x.com', senha: '123456' });
      expect(auth.token).toBe('abc');
      expect(auth.autenticado).toBe(true);
      expect(auth.perfil).toBe('GERENTE');
      expect(auth.hasRole('ADMIN', 'GERENTE')).toBe(true);
      expect(auth.hasRole('ADMIN')).toBe(false);
      expect(auth.isStaff).toBe(true);
      done();
    });
  });

  it('normaliza perfil ROLE_ADMIN e logout limpa a sessao', done => {
    http.post.mockReturnValue(of({
      token: 'xyz', usuario: { id: 2, nome: 'Bob', email: 'b@x.com', perfil: 'ROLE_ADMIN' }
    }));
    auth.register('Bob', 'b@x.com', '123456').subscribe(() => {
      expect(auth.perfil).toBe('ADMIN');
      auth.logout();
      expect(auth.token).toBeNull();
      expect(auth.autenticado).toBe(false);
      expect(auth.hasRole('ADMIN')).toBe(false);
      done();
    });
  });

  it('cliente nao e staff', done => {
    http.post.mockReturnValue(of({
      token: 't', usuario: { id: 3, nome: 'Cli', email: 'c@x.com', perfil: 'CLIENTE' }
    }));
    auth.login('c@x.com', '123456').subscribe(() => {
      expect(auth.isStaff).toBe(false);
      done();
    });
  });
});
