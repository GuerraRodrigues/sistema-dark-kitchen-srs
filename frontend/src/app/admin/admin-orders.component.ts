import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { UiService } from '../core/ui.service';
import { OrderTimelineComponent, PaginationComponent, StatusBadgeComponent } from '../core/shared.component';
import * as M from '../core/models';

/** Proxima transicao valida de cada status (espelho do backend). */
const PROXIMO_STATUS: Record<string, string> = {
  RECEBIDO: 'CONFIRMADO', CONFIRMADO: 'EM_PREPARO', EM_PREPARO: 'PRONTO',
  PRONTO: 'SAIU_ENTREGA', SAIU_ENTREGA: 'FINALIZADO'
};
/**
 * Transicoes que a UI pode oferecer: admin/gerente avancam um passo;
 * cozinheiro so CONFIRMADO->EM_PREPARO->PRONTO (regra do SRS no backend).
 */
export function transicoesPermitidas(perfil: string, statusAtual: string): string[] {
  const proximo = PROXIMO_STATUS[statusAtual];
  if (!proximo) return [];
  if (perfil === 'COZINHEIRO') {
    return (statusAtual === 'CONFIRMADO' || statusAtual === 'EM_PREPARO') ? [proximo] : [];
  }
  return (perfil === 'ADMIN' || perfil === 'GERENTE') ? [proximo] : [];
}

/** Pedidos (admin/gerente/cozinheiro): filtros, paginacao, detalhe,
 *  mudanca de status e cancelamento com motivo. */
@Component({
  selector: 'app-admin-orders',
  standalone: true,
  imports: [CommonModule, FormsModule, PaginationComponent, StatusBadgeComponent, OrderTimelineComponent],
  template: `
    <h1 class="h3 fw-bold mb-3">Pedidos</h1>
    <form class="card shadow-sm mb-3" (ngSubmit)="page = 0; carregar()"><div class="card-body">
      <div class="row g-2 align-items-end">
        <div class="col-6 col-md-3">
          <label class="form-label" for="f-status">Status</label>
          <select id="f-status" class="form-select" [(ngModel)]="status" name="status">
            <option value="">Todos</option>
            <option *ngFor="let s of statusList" [value]="s">{{ label(s) }}</option>
          </select>
        </div>
        <div class="col-6 col-md-2">
          <label class="form-label" for="f-canal">Canal</label>
          <select id="f-canal" class="form-select" [(ngModel)]="canal" name="canal">
            <option value="">Todos</option>
            <option value="SITE">Site</option><option value="WHATSAPP">WhatsApp</option>
            <option value="MARKETPLACE">Marketplace</option><option value="TELEFONE">Telefone</option>
          </select>
        </div>
        <div class="col-6 col-md-2">
          <label class="form-label" for="f-inicio">De</label>
          <input id="f-inicio" type="date" class="form-control" [(ngModel)]="dataInicio" name="dataInicio">
        </div>
        <div class="col-6 col-md-2">
          <label class="form-label" for="f-fim">Ate</label>
          <input id="f-fim" type="date" class="form-control" [(ngModel)]="dataFim" name="dataFim">
        </div>
        <div class="col-12 col-md-2">
          <label class="form-label" for="f-busca">Buscar</label>
          <input id="f-busca" class="form-control" [(ngModel)]="busca" name="busca"
                 placeholder="Cliente ou numero">
        </div>
        <div class="col-12 col-md-1">
          <button class="btn btn-accent w-100" type="submit">Filtrar</button>
        </div>
      </div>
    </div></form>

    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
    <div class="card shadow-sm"><div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr>
          <th>Pedido</th><th>Cliente</th><th>Canal</th><th>Data</th>
          <th>Status</th><th class="text-end">Total</th><th></th>
        </tr></thead>
        <tbody>
          <tr *ngFor="let p of pedidos">
            <td>#{{ id(p) }}</td><td>{{ cliente(p) }}</td><td>{{ canalDe(p) }}</td>
            <td>{{ data(p) | date:'dd/MM HH:mm' }}</td>
            <td><app-status-badge [status]="statusDe(p)"></app-status-badge></td>
            <td class="text-end">{{ total(p) | currency:'BRL' }}</td>
            <td class="text-end">
              <button class="btn btn-sm btn-outline-secondary" (click)="abrirDetalhe(p)">Detalhe</button>
            </td>
          </tr>
          <tr *ngIf="!pedidos.length"><td colspan="7" class="text-muted">Nenhum pedido encontrado.</td></tr>
        </tbody>
      </table>
    </div></div>
    <div class="d-flex justify-content-between align-items-center mt-3 flex-wrap gap-2">
      <span class="text-muted small">{{ totalElements }} pedido(s)</span>
      <app-pagination [page]="page" [totalPages]="totalPages"
                      (pageChange)="page = $event; carregar()"></app-pagination>
    </div>

    <div class="modal-backdrop-dk" *ngIf="detalhe" (click)="detalhe = null">
      <div class="card modal-card shadow" (click)="$event.stopPropagation()" role="dialog"
           aria-modal="true" [attr.aria-label]="'Pedido ' + id(detalhe)">
        <div class="card-header d-flex justify-content-between align-items-center">
          <strong>Pedido #{{ id(detalhe) }}</strong>
          <button class="btn-close" (click)="detalhe = null" aria-label="Fechar"></button>
        </div>
        <div class="card-body">
          <app-order-timeline [pedido]="detalhe"></app-order-timeline>
          <p class="mb-1"><strong>Cliente:</strong> {{ cliente(detalhe) }}</p>
          <p class="mb-1"><strong>Endereco:</strong> {{ endereco(detalhe) || '-' }}</p>
          <p class="mb-2" *ngIf="obs(detalhe)"><strong>Obs.:</strong> {{ obs(detalhe) }}</p>
          <div class="d-flex justify-content-between py-1 border-bottom" *ngFor="let i of itens(detalhe)">
            <span>{{ qtd(i) }}x {{ nomeItem(i) }}
              <span class="text-muted small" *ngIf="obsItem(i)">({{ obsItem(i) }})</span></span>
            <span>{{ subtotalItem(i) | currency:'BRL' }}</span>
          </div>
          <div class="d-flex justify-content-between fw-bold mt-2">
            <span>Total</span><span>{{ total(detalhe) | currency:'BRL' }}</span></div>
          <hr>
          <div class="alert alert-info mb-2" *ngIf="orientacaoStatus">{{ orientacaoStatus }}</div>
          <div class="row g-2 align-items-end" *ngIf="transicoes.length">
            <div class="col-12 col-sm-7">
              <label class="form-label" for="novo-status">Alterar status</label>
              <select id="novo-status" class="form-select" [(ngModel)]="novoStatus">
                <option *ngFor="let s of transicoes" [value]="s">{{ label(s) }}</option>
              </select>
            </div>
            <div class="col-12 col-sm-5">
              <button class="btn btn-accent w-100" (click)="salvarStatus()" [disabled]="salvando">
                Salvar status</button>
            </div>
          </div>
          <div class="row g-2 align-items-end mt-2" *ngIf="podeCancelar">
            <div class="col-12 col-sm-7">
              <label class="form-label" for="motivo-cancel">Motivo do cancelamento</label>
              <input id="motivo-cancel" class="form-control" [(ngModel)]="motivoCancelamento">
            </div>
            <div class="col-12 col-sm-5">
              <button class="btn btn-outline-danger w-100" (click)="cancelar()" [disabled]="salvando">
                Cancelar pedido</button>
            </div>
          </div>
        </div>
      </div>
    </div>`
})
export class AdminOrdersComponent implements OnInit {
  pedidos: any[] = []; detalhe: any = null;
  page = 0; totalPages = 1; totalElements = 0; erro = ''; salvando = false;
  status = ''; canal = ''; dataInicio = ''; dataFim = ''; busca = '';
  novoStatus = ''; motivoCancelamento = '';
  readonly statusList = M.STATUS_PEDIDO;
  readonly label = M.statusLabel; readonly id = M.orderId; readonly total = M.orderTotal;
  readonly data = M.orderDate; readonly statusDe = M.orderStatus; readonly itens = M.orderItems;
  readonly nomeItem = M.itemName; readonly qtd = M.itemQty; readonly subtotalItem = M.itemSubtotal;
  readonly endereco = M.orderAddress;
  readonly cliente = (p: any) => M.str(M.pick(p, 'clienteNome', 'cliente.nome', 'usuarioNome', 'nomeCliente'), '-');
  readonly canalDe = (p: any) => M.str(M.pick(p, 'canal'), '-');
  readonly obs = (p: any) => M.str(M.pick(p, 'observacoes', 'observacao'));
  readonly obsItem = (i: any) => M.pick(i, 'observacoes', 'observacao');

  constructor(private api: ApiService, private ui: UiService, private auth: AuthService) {}
  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.erro = '';
    this.api.adminPedidos({
      page: this.page, size: 10,
      status: this.status || undefined, canal: this.canal || undefined,
      dataInicio: this.dataInicio || undefined, dataFim: this.dataFim || undefined,
      busca: this.busca.trim() || undefined
    }).subscribe({
      next: pg => { this.pedidos = pg.content; this.totalPages = pg.totalPages; this.totalElements = pg.totalElements; },
      error: e => this.erro = M.errorMessage(e, 'Nao foi possivel carregar os pedidos.')
    });
  }
  get perfil(): string { return this.auth.perfil; }
  get transicoes(): string[] {
    return this.detalhe ? transicoesPermitidas(this.perfil, M.orderStatus(this.detalhe)) : [];
  }
  get podeCancelar(): boolean {
    if (!this.detalhe || (this.perfil !== 'ADMIN' && this.perfil !== 'GERENTE')) return false;
    return !['SAIU_ENTREGA', 'FINALIZADO', 'CANCELADO'].includes(M.orderStatus(this.detalhe));
  }
  get orientacaoStatus(): string {
    if (!this.detalhe || this.transicoes.length) return '';
    const atual = M.orderStatus(this.detalhe);
    if (atual === 'FINALIZADO' || atual === 'CANCELADO') {
      return 'Pedido ' + this.label(atual).toLowerCase() + ': sem novas transicoes.';
    }
    if (this.perfil === 'COZINHEIRO' && atual === 'RECEBIDO') {
      return 'Pedido aguardando confirmacao da gerencia. Apos confirmado, ele aparece para preparo.';
    }
    if (this.perfil === 'COZINHEIRO') {
      return 'Proxima etapa e da gerencia/entrega; a cozinha atua em pedidos confirmados e em preparo.';
    }
    return '';
  }
  private sincronizarNovoStatus(): void {
    this.novoStatus = this.transicoes[0] ?? '';
  }
  abrirDetalhe(p: any): void {
    this.detalhe = p; this.motivoCancelamento = ''; this.sincronizarNovoStatus();
    this.api.adminPedido(M.orderId(p)).subscribe({
      next: d => { this.detalhe = d; this.sincronizarNovoStatus(); },
      error: () => { /* mantem os dados da listagem */ }
    });
  }
  salvarStatus(): void {
    if (!this.detalhe || !this.transicoes.includes(this.novoStatus)) return;
    this.salvando = true;
    this.api.adminPedidoStatus(M.orderId(this.detalhe), this.novoStatus).subscribe({
      next: () => { this.salvando = false; this.ui.success('Status atualizado.'); this.detalhe = null; this.carregar(); },
      error: e => { this.salvando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel alterar o status.')); }
    });
  }
  cancelar(): void {
    if (!this.detalhe) return;
    if (!this.motivoCancelamento.trim()) { this.ui.warning('Informe o motivo do cancelamento.'); return; }
    this.salvando = true;
    this.api.adminCancelarPedido(M.orderId(this.detalhe), this.motivoCancelamento.trim()).subscribe({
      next: () => { this.salvando = false; this.ui.success('Pedido cancelado.'); this.detalhe = null; this.carregar(); },
      error: e => { this.salvando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel cancelar.')); }
    });
  }
}
