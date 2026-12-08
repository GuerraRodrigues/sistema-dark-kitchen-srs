import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards';

const STAFF = ['ADMIN', 'GERENTE', 'COZINHEIRO'];
const GESTAO = ['ADMIN', 'GERENTE'];

/**
 * Rotas com lazy loading.
 * Cliente: cardapio publico, detalhe, carrinho, login/cadastro,
 * checkout e pedidos (authGuard, com retorno pos-login).
 * Admin: roleGuard por perfil - COZINHEIRO so pedidos, GERENTE sem
 * usuarios, CLIENTE sem acesso ao painel.
 */
export const routes: Routes = [
  { path: '', redirectTo: 'cardapio', pathMatch: 'full' },
  {
    path: 'cardapio',
    loadComponent: () => import('./pages/menu.component').then(m => m.MenuComponent)
  },
  {
    path: 'prato/:id',
    loadComponent: () => import('./pages/menu.component').then(m => m.DishDetailComponent)
  },
  {
    path: 'carrinho',
    loadComponent: () => import('./pages/cart.component').then(m => m.CartComponent)
  },
  {
    path: 'login', data: { mode: 'login' },
    loadComponent: () => import('./pages/auth.component').then(m => m.AuthComponent)
  },
  {
    path: 'cadastro', data: { mode: 'cadastro' },
    loadComponent: () => import('./pages/auth.component').then(m => m.AuthComponent)
  },
  {
    path: 'checkout', canActivate: [authGuard],
    loadComponent: () => import('./pages/checkout.component').then(m => m.CheckoutComponent)
  },
  {
    path: 'meus-pedidos', canActivate: [authGuard],
    loadComponent: () => import('./pages/orders.component').then(m => m.MyOrdersComponent)
  },
  {
    path: 'pedido/:id', canActivate: [authGuard],
    loadComponent: () => import('./pages/orders.component').then(m => m.OrderDetailComponent)
  },
  {
    path: 'admin', canActivate: [roleGuard], data: { roles: STAFF },
    loadComponent: () => import('./admin/admin-layout.component').then(m => m.AdminLayoutComponent),
    children: [
      {
        path: '', pathMatch: 'full',
        loadComponent: () => import('./admin/admin-layout.component').then(m => m.AdminHomeComponent)
      },
      {
        path: 'dashboard', canActivate: [roleGuard], data: { roles: GESTAO },
        loadComponent: () => import('./admin/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'pedidos', canActivate: [roleGuard], data: { roles: STAFF },
        loadComponent: () => import('./admin/admin-orders.component').then(m => m.AdminOrdersComponent)
      },
      {
        path: 'categorias', canActivate: [roleGuard], data: { roles: GESTAO, entity: 'categorias' },
        loadComponent: () => import('./admin/admin-crud.component').then(m => m.AdminCrudComponent)
      },
      {
        path: 'pratos', canActivate: [roleGuard], data: { roles: GESTAO, entity: 'pratos' },
        loadComponent: () => import('./admin/admin-crud.component').then(m => m.AdminCrudComponent)
      },
      {
        path: 'pratos/:id/ficha', canActivate: [roleGuard], data: { roles: GESTAO },
        loadComponent: () => import('./admin/ficha.component').then(m => m.FichaComponent)
      },
      {
        path: 'ingredientes', canActivate: [roleGuard], data: { roles: GESTAO, entity: 'ingredientes' },
        loadComponent: () => import('./admin/admin-crud.component').then(m => m.AdminCrudComponent)
      },
      {
        path: 'estoque', canActivate: [roleGuard], data: { roles: GESTAO },
        loadComponent: () => import('./admin/estoque.component').then(m => m.EstoqueComponent)
      },
      {
        path: 'fornecedores', canActivate: [roleGuard], data: { roles: GESTAO, entity: 'fornecedores' },
        loadComponent: () => import('./admin/admin-crud.component').then(m => m.AdminCrudComponent)
      },
      {
        path: 'fornecedores/:id', canActivate: [roleGuard], data: { roles: GESTAO },
        loadComponent: () => import('./admin/fornecedor.component').then(m => m.FornecedorComponent)
      },
      {
        path: 'compras', canActivate: [roleGuard], data: { roles: GESTAO },
        loadComponent: () => import('./admin/compras.component').then(m => m.ComprasComponent)
      },
      {
        path: 'usuarios', canActivate: [roleGuard], data: { roles: ['ADMIN'], entity: 'usuarios' },
        loadComponent: () => import('./admin/admin-crud.component').then(m => m.AdminCrudComponent)
      },
      { path: '**', redirectTo: '' }
    ]
  },
  { path: '**', redirectTo: 'cardapio' }
];
