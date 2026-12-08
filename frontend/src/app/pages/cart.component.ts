import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CartService } from '../core/cart.service';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="py-4">
      <h1 class="fw-bold mb-3">Carrinho</h1>
      <div *ngIf="!cart.items.length" class="alert alert-info">
        Seu carrinho esta vazio. <a routerLink="/cardapio">Ver cardapio</a>
      </div>
      <div class="row g-3" *ngIf="cart.items.length">
        <div class="col-12 col-lg-8">
          <div class="card shadow-sm"><div class="card-body">
            <div class="row align-items-center g-2 py-2 border-bottom"
                 *ngFor="let item of cart.items; let i = index">
              <div class="col-12 col-sm-5">
                <strong>{{ item.nome }}</strong>
                <div class="text-muted small">{{ item.preco | currency:'BRL' }} / un.</div>
                <input class="form-control form-control-sm mt-1" placeholder="Observacoes do item"
                       [ngModel]="item.observacoes ?? ''"
                       (ngModelChange)="cart.setObservacoes(i, $event)"
                       [attr.aria-label]="'Observacoes de ' + item.nome">
              </div>
              <div class="col-6 col-sm-3">
                <div class="input-group input-group-sm">
                  <button class="btn btn-outline-secondary"
                          (click)="cart.setQuantity(i, item.quantidade - 1)" aria-label="Diminuir">-</button>
                  <input class="form-control text-center" type="number" min="0"
                         [ngModel]="item.quantidade"
                         (ngModelChange)="cart.setQuantity(i, +$event)" aria-label="Quantidade">
                  <button class="btn btn-outline-secondary"
                          (click)="cart.setQuantity(i, item.quantidade + 1)" aria-label="Aumentar">+</button>
                </div>
              </div>
              <div class="col-4 col-sm-2 text-end fw-semibold">
                {{ item.preco * item.quantidade | currency:'BRL' }}</div>
              <div class="col-2 col-sm-2 text-end">
                <button class="btn btn-sm btn-outline-danger" (click)="cart.remove(i)">Remover</button>
              </div>
            </div>
            <button class="btn btn-link text-danger px-0 mt-2" (click)="cart.clear()">Limpar carrinho</button>
          </div></div>
        </div>
        <div class="col-12 col-lg-4">
          <div class="card shadow-sm"><div class="card-body">
            <h2 class="h5">Resumo</h2>
            <div class="d-flex justify-content-between"><span>Itens</span><span>{{ cart.count }}</span></div>
            <div class="d-flex justify-content-between fw-bold fs-5 mt-2">
              <span>Subtotal</span><span>{{ cart.subtotal | currency:'BRL' }}</span></div>
            <p class="text-muted small">Taxa de entrega e pagamento sao definidos no checkout.</p>
            <a class="btn btn-accent w-100" routerLink="/checkout">Finalizar pedido</a>
            <a class="btn btn-outline-secondary w-100 mt-2" routerLink="/cardapio">Continuar comprando</a>
          </div></div>
        </div>
      </div>
    </section>`
})
export class CartComponent {
  constructor(public cart: CartService) {}
}
