import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ApiService } from '../core/api.service';
import { pick, str } from '../core/models';

interface MenuItem { rota: string; rotulo: string; perfis: string[]; badge?: boolean; }

/**
 * Layout do painel administrativo.
 * RBAC na UI: COZINHEIRO ve somente Pedidos; GERENTE ve tudo menos
 * Usuarios; ADMIN ve tudo. Badge com alertas de estoque no menu.
 */
@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="admin-shell">
      <aside class="admin-sidebar">
        <div class="p-3 text-white border-bottom border-secondary">
          <div class="fw-bold">Painel administrativo</div>
          <div class="small text-secondary">{{ nomeUsuario }} &middot; {{ auth.perfil }}</div>
        </div>
        <nav aria-label="Menu administrativo">
          <a *ngFor="let item of menuVisivel" [routerLink]="item.rota" routerLinkActive="active">
            <span>{{ item.rotulo }}</span>
            <span class="badge text-bg-danger" *ngIf="item.badge && alertasEstoque > 0"
                  [attr.aria-label]="alertasEstoque + ' alertas de estoque'">{{ alertasEstoque }}</span>
          </a>
          <a routerLink="/cardapio"><span>Ver cardapio</span></a>
        </nav>
      </aside>
      <main class="admin-main"><router-outlet></router-outlet></main>
    </div>`
})
export class AdminLayoutComponent implements OnInit {
  alertasEstoque = 0;
  private menu: MenuItem[] = [
    { rota: '/admin/dashboard', rotulo: 'Dashboard', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/pedidos', rotulo: 'Pedidos', perfis: ['ADMIN', 'GERENTE', 'COZINHEIRO'] },
    { rota: '/admin/categorias', rotulo: 'Categorias', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/pratos', rotulo: 'Pratos', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/ingredientes', rotulo: 'Ingredientes', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/estoque', rotulo: 'Estoque', perfis: ['ADMIN', 'GERENTE'], badge: true },
    { rota: '/admin/fornecedores', rotulo: 'Fornecedores', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/compras', rotulo: 'Compras', perfis: ['ADMIN', 'GERENTE'] },
    { rota: '/admin/usuarios', rotulo: 'Usuarios', perfis: ['ADMIN'] }
  ];
  constructor(public auth: AuthService, private api: ApiService) {}
  get menuVisivel(): MenuItem[] { return this.menu.filter(m => this.auth.hasRole(...m.perfis)); }
  get nomeUsuario(): string { return str(pick(this.auth.usuario, 'nome', 'email'), 'Usuario'); }
  ngOnInit(): void {
    if (this.auth.hasRole('ADMIN', 'GERENTE')) {
      this.api.estoqueAlertas().subscribe({
        next: a => this.alertasEstoque = a.length,
        error: () => this.alertasEstoque = 0
      });
    }
  }
}

/** /admin redireciona conforme o perfil (cozinheiro -> pedidos). */
@Component({ selector: 'app-admin-home', standalone: true, template: '' })
export class AdminHomeComponent implements OnInit {
  constructor(private auth: AuthService, private router: Router) {}
  ngOnInit(): void {
    this.router.navigateByUrl(this.auth.hasRole('COZINHEIRO') ? '/admin/pedidos' : '/admin/dashboard',
      { replaceUrl: true });
  }
}
