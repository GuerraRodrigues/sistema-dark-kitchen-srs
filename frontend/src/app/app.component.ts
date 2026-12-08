import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';
import { CartService } from './core/cart.service';
import { UiService } from './core/ui.service';
import { pick, str } from './core/models';

/** Shell: navbar responsiva (Bootstrap), badge do carrinho, loading
 *  global e pilha de toasts. */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="loading-bar" *ngIf="ui.loading$ | async" aria-hidden="true"></div>
    <header class="navbar navbar-expand-md navbar-dark bg-dark sticky-top">
      <div class="container">
        <a class="navbar-brand fw-bold" routerLink="/cardapio">&#127869; Dark Kitchen</a>
        <button class="navbar-toggler" type="button" (click)="menuAberto = !menuAberto"
                [attr.aria-expanded]="menuAberto" aria-label="Abrir menu">
          <span class="navbar-toggler-icon"></span>
        </button>
        <nav class="collapse navbar-collapse" [class.show]="menuAberto">
          <ul class="navbar-nav me-auto">
            <li class="nav-item"><a class="nav-link" routerLink="/cardapio"
                                    routerLinkActive="active" (click)="menuAberto = false">Cardapio</a></li>
            <li class="nav-item" *ngIf="auth.autenticado && !auth.isStaff">
              <a class="nav-link" routerLink="/meus-pedidos" routerLinkActive="active"
                 (click)="menuAberto = false">Meus pedidos</a></li>
            <li class="nav-item" *ngIf="auth.isStaff">
              <a class="nav-link" routerLink="/admin" routerLinkActive="active"
                 (click)="menuAberto = false">Painel</a></li>
          </ul>
          <ul class="navbar-nav align-items-md-center">
            <li class="nav-item">
              <a class="nav-link position-relative" routerLink="/carrinho" (click)="menuAberto = false">
                Carrinho
                <span class="badge rounded-pill text-bg-warning ms-1"
                      *ngIf="(cart.count$ | async) as qtd">{{ qtd }}</span>
              </a>
            </li>
            <ng-container *ngIf="!auth.autenticado">
              <li class="nav-item"><a class="nav-link" routerLink="/login"
                                      (click)="menuAberto = false">Entrar</a></li>
              <li class="nav-item"><a class="btn btn-accent btn-sm ms-md-2" routerLink="/cadastro"
                                      (click)="menuAberto = false">Cadastre-se</a></li>
            </ng-container>
            <ng-container *ngIf="auth.autenticado">
              <li class="nav-item"><span class="nav-link disabled">{{ nomeUsuario }}</span></li>
              <li class="nav-item">
                <button class="btn btn-outline-light btn-sm ms-md-2" (click)="sair()">Sair</button>
              </li>
            </ng-container>
          </ul>
        </nav>
      </div>
    </header>

    <main [class.container]="!rotaAdmin" [class.px-0]="rotaAdmin">
      <router-outlet></router-outlet>
    </main>

    <footer class="text-center text-muted small py-4" *ngIf="!rotaAdmin">
      Dark Kitchen &middot; peca pelo site e acompanhe seu pedido.
    </footer>

    <div class="toast-stack" aria-live="polite">
      <div *ngFor="let toast of ui.toasts$ | async"
           class="alert alert-{{ toast.tipo }} alert-dismissible shadow mb-2" role="alert">
        {{ toast.mensagem }}
        <button type="button" class="btn-close" (click)="ui.dismiss(toast.id)"
                aria-label="Fechar aviso"></button>
      </div>
    </div>`
})
export class AppComponent {
  menuAberto = false;
  constructor(public auth: AuthService, public cart: CartService,
              public ui: UiService, private router: Router) {}
  get nomeUsuario(): string { return str(pick(this.auth.usuario, 'nome', 'email')); }
  get rotaAdmin(): boolean { return this.router.url.startsWith('/admin'); }
  sair(): void {
    this.auth.logout();
    this.menuAberto = false;
    this.ui.success('Voce saiu da conta.');
    this.router.navigateByUrl('/cardapio');
  }
}
