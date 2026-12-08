import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { CartService } from '../core/cart.service';
import { UiService } from '../core/ui.service';
import { PaginationComponent } from '../core/shared.component';
import * as M from '../core/models';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, PaginationComponent],
  template: `
    <section class="py-4">
      <div class="text-center mb-4">
        <h1 class="fw-bold">Cardapio</h1>
        <p class="text-muted">Peca pelo site e acompanhe seu pedido em tempo real.</p>
      </div>
      <div class="row g-2 mb-3">
        <div class="col-12 col-md-8">
          <div class="d-flex flex-wrap gap-2" role="group" aria-label="Filtrar por categoria">
            <button class="btn btn-sm" [class.btn-accent]="categoriaId === null"
                    [class.btn-outline-secondary]="categoriaId !== null"
                    (click)="filtrar(null)">Todas</button>
            <button *ngFor="let c of categorias" class="btn btn-sm"
                    [class.btn-accent]="categoriaId === id(c)"
                    [class.btn-outline-secondary]="categoriaId !== id(c)"
                    (click)="filtrar(id(c))">{{ nome(c) }}</button>
          </div>
        </div>
        <div class="col-12 col-md-4">
          <input class="form-control" type="search" placeholder="Buscar prato..."
                 [(ngModel)]="busca" (ngModelChange)="page = 0" aria-label="Buscar prato">
        </div>
      </div>

      <div *ngIf="erro" class="alert alert-danger">{{ erro }}
        <button class="btn btn-sm btn-outline-danger ms-2" (click)="carregar()">Tentar de novo</button>
      </div>
      <div *ngIf="!carregando && !erro && !filtrados.length" class="alert alert-info">
        Nenhum prato encontrado.</div>

      <div class="row g-3">
        <div class="col-12 col-sm-6 col-lg-4 col-xl-3" *ngFor="let p of filtrados">
          <article class="card card-dish h-100 shadow-sm">
            <img *ngIf="foto(p)" [src]="foto(p)" [alt]="nome(p)" loading="lazy">
            <div *ngIf="!foto(p)" class="dish-placeholder" aria-hidden="true">&#127869;</div>
            <div class="card-body d-flex flex-column">
              <span class="badge text-bg-light align-self-start mb-1" *ngIf="catNome(p)">{{ catNome(p) }}</span>
              <h2 class="h5 card-title">{{ nome(p) }}</h2>
              <p class="card-text text-muted small flex-grow-1">{{ desc(p) }}</p>
              <p class="small text-muted mb-2" *ngIf="tempo(p)">&#9201; {{ tempo(p) }} min</p>
              <div class="d-flex justify-content-between align-items-center">
                <strong class="text-accent">{{ preco(p) | currency:'BRL' }}</strong>
                <span>
                  <a class="btn btn-sm btn-outline-secondary me-1" [routerLink]="['/prato', id(p)]">Detalhes</a>
                  <button class="btn btn-sm btn-accent" (click)="adicionar(p)"
                          [disabled]="!ativo(p)">{{ ativo(p) ? 'Adicionar' : 'Indisponivel' }}</button>
                </span>
              </div>
            </div>
          </article>
        </div>
      </div>
      <div class="d-flex justify-content-center mt-4">
        <app-pagination [page]="page" [totalPages]="totalPages"
                        (pageChange)="page = $event; carregar()"></app-pagination>
      </div>
    </section>`
})
export class MenuComponent implements OnInit {
  pratos: any[] = []; categorias: any[] = [];
  categoriaId: number | null = null; busca = '';
  page = 0; totalPages = 1; carregando = false; erro = '';
  readonly id = (x: any) => M.num(M.pick(x, 'id'));
  readonly nome = M.dishName; readonly desc = M.dishDesc; readonly preco = M.dishPrice;
  readonly foto = M.dishPhoto; readonly catNome = M.dishCategoryName;
  readonly tempo = M.dishTime; readonly ativo = M.dishActive;

  constructor(private api: ApiService, private cart: CartService, private ui: UiService) {}

  ngOnInit(): void {
    this.api.categoriasCardapio().subscribe({ next: c => this.categorias = c, error: () => {} });
    this.carregar();
  }
  get filtrados(): any[] {
    const q = this.busca.trim().toLowerCase();
    return q ? this.pratos.filter(p =>
      (M.dishName(p) + ' ' + M.dishDesc(p)).toLowerCase().includes(q)) : this.pratos;
  }
  filtrar(categoriaId: number | null): void { this.categoriaId = categoriaId; this.page = 0; this.carregar(); }
  carregar(): void {
    this.carregando = true; this.erro = '';
    this.api.cardapio(this.page, 12, this.categoriaId).subscribe({
      next: pg => { this.pratos = pg.content; this.totalPages = pg.totalPages; this.carregando = false; },
      error: e => { this.erro = M.errorMessage(e, 'Nao foi possivel carregar o cardapio.'); this.carregando = false; }
    });
  }
  adicionar(p: any): void {
    this.cart.add({ pratoId: M.dishId(p), nome: M.dishName(p), preco: M.dishPrice(p), fotoUrl: M.dishPhoto(p) });
    this.ui.success(`${M.dishName(p)} adicionado ao carrinho.`);
  }
}

@Component({
  selector: 'app-dish-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="py-4" *ngIf="prato">
      <a routerLink="/cardapio" class="text-decoration-none">&larr; Voltar ao cardapio</a>
      <div class="row g-4 mt-1">
        <div class="col-12 col-md-6">
          <img *ngIf="foto(prato)" [src]="foto(prato)" [alt]="nome(prato)"
               class="img-fluid rounded shadow-sm w-100" style="max-height:420px;object-fit:cover">
          <div *ngIf="!foto(prato)" class="dish-placeholder rounded" style="height:320px">&#127869;</div>
        </div>
        <div class="col-12 col-md-6">
          <span class="badge text-bg-light" *ngIf="catNome(prato)">{{ catNome(prato) }}</span>
          <h1 class="fw-bold mt-2">{{ nome(prato) }}</h1>
          <p class="text-muted">{{ desc(prato) }}</p>
          <p *ngIf="tempo(prato)">&#9201; Tempo de preparo: {{ tempo(prato) }} min</p>
          <p class="h3 text-accent">{{ preco(prato) | currency:'BRL' }}</p>
          <div class="mb-3">
            <label class="form-label" for="obs">Observacoes</label>
            <textarea id="obs" class="form-control" rows="2" [(ngModel)]="observacoes"
                      placeholder="Ex.: sem cebola, ponto da carne..."></textarea>
          </div>
          <div class="d-flex align-items-center gap-2 flex-wrap">
            <div class="input-group" style="width:140px">
              <button class="btn btn-outline-secondary" (click)="qtd = max(1, qtd - 1)" aria-label="Diminuir">-</button>
              <input class="form-control text-center" type="number" min="1" [(ngModel)]="qtd" aria-label="Quantidade">
              <button class="btn btn-outline-secondary" (click)="qtd = qtd + 1" aria-label="Aumentar">+</button>
            </div>
            <button class="btn btn-accent" (click)="adicionar()" [disabled]="!ativo(prato)">
              Adicionar &middot; {{ preco(prato) * qtd | currency:'BRL' }}</button>
            <a class="btn btn-outline-secondary" routerLink="/carrinho">Ver carrinho</a>
          </div>
        </div>
      </div>
    </section>
    <div class="py-5 text-center text-muted" *ngIf="!prato && !erro">Carregando...</div>
    <div class="alert alert-danger my-4" *ngIf="erro">{{ erro }}</div>`
})
export class DishDetailComponent implements OnInit {
  prato: any = null; qtd = 1; observacoes = ''; erro = '';
  readonly nome = M.dishName; readonly desc = M.dishDesc; readonly preco = M.dishPrice;
  readonly foto = M.dishPhoto; readonly catNome = M.dishCategoryName;
  readonly tempo = M.dishTime; readonly ativo = M.dishActive; readonly max = Math.max;
  constructor(private route: ActivatedRoute, private api: ApiService,
              private cart: CartService, private ui: UiService) {}
  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') ?? '';
    this.api.pratoCardapio(id).subscribe({
      next: p => this.prato = p,
      error: e => this.erro = M.errorMessage(e, 'Prato nao encontrado.')
    });
  }
  adicionar(): void {
    this.cart.add({ pratoId: M.dishId(this.prato), nome: M.dishName(this.prato),
      preco: M.dishPrice(this.prato), fotoUrl: M.dishPhoto(this.prato),
      observacoes: this.observacoes.trim() || undefined }, Math.max(1, this.qtd));
    this.ui.success('Item adicionado ao carrinho.');
  }
}
