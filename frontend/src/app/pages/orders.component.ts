import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import { OrderTimelineComponent, PaginationComponent, StatusBadgeComponent } from '../core/shared.component';
import * as M from '../core/models';

@Component({
  selector: 'app-my-orders',
  standalone: true,
  imports: [CommonModule, RouterLink, PaginationComponent, StatusBadgeComponent],
  template: `
    <section class="py-4">
      <h1 class="fw-bold mb-3">Meus pedidos</h1>
      <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
      <div class="alert alert-info" *ngIf="!erro && !pedidos.length && !carregando">
        Voce ainda nao fez pedidos. <a routerLink="/cardapio">Ver cardapio</a></div>
      <div class="card shadow-sm" *ngIf="pedidos.length"><div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead><tr><th>Pedido</th><th>Data</th><th>Status</th><th class="text-end">Total</th><th></th></tr></thead>
          <tbody>
            <tr *ngFor="let p of pedidos">
              <td>#{{ id(p) }}</td>
              <td>{{ data(p) | date:'dd/MM/yyyy HH:mm' }}</td>
              <td><app-status-badge [status]="status(p)"></app-status-badge></td>
              <td class="text-end">{{ total(p) | currency:'BRL' }}</td>
              <td class="text-end"><a class="btn btn-sm btn-outline-secondary"
                                      [routerLink]="['/pedido', id(p)]">Acompanhar</a></td>
            </tr>
          </tbody>
        </table>
      </div></div>
      <div class="d-flex justify-content-center mt-3">
        <app-pagination [page]="page" [totalPages]="totalPages"
                        (pageChange)="page = $event; carregar()"></app-pagination>
      </div>
    </section>`
})
export class MyOrdersComponent implements OnInit {
  pedidos: any[] = []; page = 0; totalPages = 1; carregando = false; erro = '';
  readonly id = M.orderId; readonly status = M.orderStatus;
  readonly total = M.orderTotal; readonly data = M.orderDate;
  constructor(private api: ApiService) {}
  ngOnInit(): void { this.carregar(); }
  carregar(): void {
    this.carregando = true; this.erro = '';
    this.api.meusPedidos(this.page, 10).subscribe({
      next: pg => { this.pedidos = pg.content; this.totalPages = pg.totalPages; this.carregando = false; },
      error: e => { this.erro = M.errorMessage(e, 'Nao foi possivel carregar seus pedidos.'); this.carregando = false; }
    });
  }
}

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, OrderTimelineComponent, StatusBadgeComponent],
  template: `
    <section class="py-4" *ngIf="pedido">
      <a routerLink="/meus-pedidos" class="text-decoration-none">&larr; Meus pedidos</a>
      <div class="d-flex flex-wrap justify-content-between align-items-center mt-2 mb-3 gap-2">
        <h1 class="h3 fw-bold mb-0">Pedido #{{ id(pedido) }}</h1>
        <app-status-badge [status]="statusAtual"></app-status-badge>
      </div>
      <div class="card shadow-sm mb-3"><div class="card-body">
        <app-order-timeline [status]="statusAtual"></app-order-timeline>
        <p class="text-muted small mb-0" *ngIf="motivoCancelamento">
          Motivo do cancelamento: {{ motivoCancelamento }}</p>
      </div></div>
      <div class="row g-3">
        <div class="col-12 col-lg-7"><div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Itens</h2>
          <div class="d-flex justify-content-between py-1 border-bottom" *ngFor="let i of itens(pedido)">
            <span>{{ qtd(i) }}x {{ nomeItem(i) }}
              <span class="text-muted small" *ngIf="obsItem(i)">({{ obsItem(i) }})</span></span>
            <span>{{ subtotalItem(i) | currency:'BRL' }}</span>
          </div>
          <div class="d-flex justify-content-between fw-bold mt-2">
            <span>Total</span><span>{{ total(pedido) | currency:'BRL' }}</span></div>
        </div></div></div>
        <div class="col-12 col-lg-5"><div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Entrega</h2>
          <p class="mb-1">{{ endereco(pedido) || '-' }}</p>
          <p class="text-muted small" *ngIf="obsPedido">Obs.: {{ obsPedido }}</p>
          <p class="text-muted small">Feito em {{ data(pedido) | date:'dd/MM/yyyy HH:mm' }}</p>
          <button class="btn btn-outline-secondary btn-sm" (click)="atualizarStatus()">Atualizar status</button>
          <div *ngIf="cancelavel" class="mt-3">
            <label class="form-label" for="motivo">Cancelar pedido</label>
            <input id="motivo" class="form-control mb-2" [(ngModel)]="motivo"
                   placeholder="Motivo do cancelamento">
            <button class="btn btn-outline-danger btn-sm" (click)="cancelar()" [disabled]="cancelando">
              Cancelar pedido</button>
          </div>
        </div></div></div>
      </div>
    </section>
    <div class="py-5 text-center text-muted" *ngIf="!pedido && !erro">Carregando...</div>
    <div class="alert alert-danger my-4" *ngIf="erro">{{ erro }}</div>`
})
export class OrderDetailComponent implements OnInit, OnDestroy {
  pedido: any = null; statusAtual = ''; motivo = ''; cancelando = false; erro = '';
  private timer: any = null;
  readonly id = M.orderId; readonly total = M.orderTotal; readonly data = M.orderDate;
  readonly itens = M.orderItems; readonly nomeItem = M.itemName; readonly qtd = M.itemQty;
  readonly subtotalItem = M.itemSubtotal; readonly endereco = M.orderAddress;
  readonly obsItem = (i: any) => M.pick(i, 'observacoes', 'observacao');
  constructor(private route: ActivatedRoute, private api: ApiService, private ui: UiService) {}

  get pedidoId(): string { return this.route.snapshot.paramMap.get('id') ?? ''; }
  get cancelavel(): boolean { return ['RECEBIDO', 'CONFIRMADO'].includes(this.statusAtual); }
  get motivoCancelamento(): string {
    return M.str(M.pick(this.pedido, 'motivoCancelamento', 'cancelamento.motivo'));
  }
  get obsPedido(): string { return M.str(M.pick(this.pedido, 'observacoes', 'observacao')); }

  ngOnInit(): void {
    this.carregar();
    // Acompanhamento: consulta o status a cada 20s ate estado terminal.
    this.timer = setInterval(() => {
      if (!['FINALIZADO', 'CANCELADO', 'ENTREGUE'].includes(this.statusAtual)) this.atualizarStatus(true);
    }, 20000);
  }
  ngOnDestroy(): void { if (this.timer) clearInterval(this.timer); }

  carregar(): void {
    this.api.pedido(this.pedidoId).subscribe({
      next: p => { this.pedido = p; this.statusAtual = M.orderStatus(p); },
      error: e => this.erro = M.errorMessage(e, 'Pedido nao encontrado.')
    });
  }
  atualizarStatus(silencioso = false): void {
    this.api.pedidoStatus(this.pedidoId).subscribe({
      next: r => {
        const s = typeof r === 'string' ? r : M.pick(r, 'status', 'situacao');
        if (s) this.statusAtual = String(s).toUpperCase();
        if (this.pedido) this.pedido = { ...this.pedido, status: this.statusAtual };
      },
      error: () => { if (!silencioso) this.carregar(); }
    });
  }
  cancelar(): void {
    if (!this.motivo.trim()) { this.ui.warning('Informe o motivo do cancelamento.'); return; }
    this.cancelando = true;
    this.api.cancelarPedido(this.pedidoId, this.motivo.trim()).subscribe({
      next: () => { this.cancelando = false; this.ui.success('Pedido cancelado.'); this.carregar(); },
      error: e => { this.cancelando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel cancelar.')); }
    });
  }
}
