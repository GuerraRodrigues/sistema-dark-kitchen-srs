import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { STATUS_LABEL, orderStatus, statusLabel } from './models';

@Component({
  selector: 'app-pagination',
  standalone: true,
  imports: [CommonModule],
  template: `
    <nav *ngIf="totalPages > 1" aria-label="Paginacao">
      <ul class="pagination pagination-sm flex-wrap mb-0">
        <li class="page-item" [class.disabled]="page <= 0">
          <button class="page-link" (click)="go(page - 1)" [disabled]="page <= 0">Anterior</button>
        </li>
        <li class="page-item" *ngFor="let p of pages" [class.active]="p === page">
          <button class="page-link" (click)="go(p)">{{ p + 1 }}</button>
        </li>
        <li class="page-item" [class.disabled]="page >= totalPages - 1">
          <button class="page-link" (click)="go(page + 1)" [disabled]="page >= totalPages - 1">Proxima</button>
        </li>
      </ul>
    </nav>`
})
export class PaginationComponent {
  @Input() page = 0;
  @Input() totalPages = 1;
  @Output() pageChange = new EventEmitter<number>();
  get pages(): number[] {
    const total = Math.max(1, this.totalPages);
    const start = Math.max(0, Math.min(this.page - 2, total - 5));
    return Array.from({ length: Math.min(5, total) }, (_, i) => start + i).filter(p => p < total);
  }
  go(p: number): void { if (p >= 0 && p < this.totalPages && p !== this.page) this.pageChange.emit(p); }
}

@Component({
  selector: 'app-status-badge',
  standalone: true,
  imports: [CommonModule],
  template: `<span class="badge" [ngClass]="cls">{{ label }}</span>`
})
export class StatusBadgeComponent {
  @Input() status: any;
  get label(): string { return statusLabel(this.status); }
  get cls(): string {
    switch (String(this.status ?? '').toUpperCase()) {
      case 'FINALIZADO': case 'ENTREGUE': case 'RECEBIDO': case 'ATIVO': case 'PAGO': return 'text-bg-success';
      case 'CANCELADO': case 'INATIVO': return 'text-bg-danger';
      case 'EM_PREPARO': case 'SAIU_ENTREGA': case 'ENVIADO': return 'text-bg-warning';
      case 'PRONTO': case 'CONFIRMADO': return 'text-bg-info';
      default: return 'text-bg-secondary';
    }
  }
}

/** Linha do tempo do pedido: RECEBIDO > CONFIRMADO > EM_PREPARO > PRONTO >
 *  SAIU_ENTREGA (+ FINALIZADO / CANCELADO como estados terminais). */
@Component({
  selector: 'app-order-timeline',
  standalone: true,
  imports: [CommonModule],
  template: `
    <ol class="timeline" aria-label="Acompanhamento do pedido">
      <li *ngFor="let step of steps; let i = index"
          [class.done]="!cancelled && i < currentIndex"
          [class.current]="!cancelled && i === currentIndex"
          [class.cancelled]="cancelled && i === 0">
        {{ cancelled && i === 0 ? 'Cancelado' : label(step) }}
      </li>
    </ol>`
})
export class OrderTimelineComponent {
  @Input() pedido: any;
  @Input() status: any;
  readonly steps = ['RECEBIDO', 'CONFIRMADO', 'EM_PREPARO', 'PRONTO', 'SAIU_ENTREGA', 'FINALIZADO'];
  get current(): string {
    return (this.status ? String(this.status) : orderStatus(this.pedido)).toUpperCase();
  }
  get cancelled(): boolean { return this.current === 'CANCELADO'; }
  get currentIndex(): number {
    const idx = this.steps.indexOf(this.current === 'ENTREGUE' ? 'FINALIZADO' : this.current);
    return idx >= 0 ? idx : 0;
  }
  label(s: string): string { return STATUS_LABEL[s] ?? s; }
}
