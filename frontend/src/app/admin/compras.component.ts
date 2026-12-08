import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import { PaginationComponent, StatusBadgeComponent } from '../core/shared.component';
import * as M from '../core/models';

/** Compras: CRUD com itens (FormArray), status e recebimento
 *  (PATCH /api/admin/compras/{id}/receber, que alimenta o estoque). */
@Component({
  selector: 'app-compras',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, PaginationComponent, StatusBadgeComponent],
  template: `
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
      <h1 class="h3 fw-bold mb-0">Compras</h1>
      <button class="btn btn-accent" (click)="nova()">Nova compra</button>
    </div>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
    <div class="card shadow-sm"><div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr><th>#</th><th>Fornecedor</th><th>Data</th><th>Status</th>
          <th class="text-end">Total</th><th class="text-end">Acoes</th></tr></thead>
        <tbody>
          <tr *ngFor="let c of compras">
            <td>{{ idDe(c) }}</td><td>{{ fornecedorNome(c) }}</td>
            <td>{{ dataDe(c) | date:'dd/MM/yyyy' }}</td>
            <td><app-status-badge [status]="statusDe(c)"></app-status-badge></td>
            <td class="text-end">{{ totalDe(c) | currency:'BRL' }}</td>
            <td class="text-end text-nowrap">
              <button class="btn btn-sm btn-outline-success me-1"
                      *ngIf="statusDe(c) !== 'RECEBIDO' && statusDe(c) !== 'CANCELADO'"
                      (click)="receber(c)">Receber</button>
              <button class="btn btn-sm btn-outline-secondary me-1" (click)="editar(c)">Editar</button>
              <button class="btn btn-sm btn-outline-danger" (click)="excluir(c)">Excluir</button>
            </td>
          </tr>
          <tr *ngIf="!compras.length"><td colspan="6" class="text-muted">Nenhuma compra registrada.</td></tr>
        </tbody>
      </table>
    </div></div>
    <div class="d-flex justify-content-between align-items-center mt-3 flex-wrap gap-2">
      <span class="text-muted small">{{ totalElements }} compra(s)</span>
      <app-pagination [page]="page" [totalPages]="totalPages"
                      (pageChange)="page = $event; carregar()"></app-pagination>
    </div>

    <div class="modal-backdrop-dk" *ngIf="formAberto">
      <div class="card modal-card shadow" role="dialog" aria-modal="true">
        <div class="card-header d-flex justify-content-between align-items-center">
          <strong>{{ editando ? 'Editar' : 'Nova' }} compra</strong>
          <button class="btn-close" (click)="formAberto = false" aria-label="Fechar"></button>
        </div>
        <form [formGroup]="form" (ngSubmit)="salvar()" novalidate>
          <div class="card-body">
            <div class="row g-2">
              <div class="col-12 col-md-6">
                <label class="form-label" for="c-fornecedor">Fornecedor *</label>
                <select id="c-fornecedor" class="form-select" formControlName="fornecedorId">
                  <option [ngValue]="null">Selecione...</option>
                  <option *ngFor="let f of fornecedores" [ngValue]="idDe(f)">{{ nomeDe(f) }}</option>
                </select>
              </div>
              <div class="col-6 col-md-3">
                <label class="form-label" for="c-status">Status</label>
                <select id="c-status" class="form-select" formControlName="status">
                  <option *ngFor="let s of statusList" [value]="s">{{ label(s) }}</option>
                </select>
              </div>
              <div class="col-6 col-md-3">
                <label class="form-label" for="c-data">Previsao</label>
                <input id="c-data" type="date" class="form-control" formControlName="dataPrevisao">
              </div>
            </div>
            <div class="d-flex justify-content-between align-items-center mt-3 mb-2">
              <h3 class="h6 mb-0">Itens</h3>
              <button type="button" class="btn btn-sm btn-outline-primary" (click)="adicionarItem()">
                + Item</button>
            </div>
            <div formArrayName="itens">
              <div class="row g-2 align-items-end py-2 border-bottom"
                   *ngFor="let item of itens.controls; let i = index" [formGroupName]="i">
                <div class="col-12 col-md-5">
                  <label class="form-label" [for]="'ci-ing-' + i">Ingrediente</label>
                  <select class="form-select" [id]="'ci-ing-' + i" formControlName="ingredienteId">
                    <option [ngValue]="null">Selecione...</option>
                    <option *ngFor="let ing of ingredientes" [ngValue]="idDe(ing)">{{ nomeDe(ing) }}</option>
                  </select>
                </div>
                <div class="col-4 col-md-2">
                  <label class="form-label" [for]="'ci-qtd-' + i">Qtd.</label>
                  <input class="form-control" type="number" min="0" step="0.001"
                         [id]="'ci-qtd-' + i" formControlName="quantidade">
                </div>
                <div class="col-4 col-md-3">
                  <label class="form-label" [for]="'ci-preco-' + i">Preco unit. (R$)</label>
                  <input class="form-control" type="number" min="0" step="0.0001"
                         [id]="'ci-preco-' + i" formControlName="precoUnitario">
                </div>
                <div class="col-4 col-md-2 text-end">
                  <strong>{{ subtotalItem(i) | currency:'BRL' }}</strong>
                  <button type="button" class="btn btn-sm btn-outline-danger ms-1"
                          (click)="itens.removeAt(i)" aria-label="Remover item">&times;</button>
                </div>
              </div>
            </div>
            <div class="d-flex justify-content-between fw-bold mt-3">
              <span>Total da compra</span><span>{{ totalForm | currency:'BRL' }}</span></div>
            <div class="mt-3">
              <label class="form-label" for="c-obs">Observacoes</label>
              <textarea id="c-obs" class="form-control" rows="2" formControlName="observacoes"></textarea>
            </div>
            <div class="alert alert-danger mt-3" *ngIf="erroForm">{{ erroForm }}</div>
          </div>
          <div class="card-footer d-flex justify-content-end gap-2">
            <button type="button" class="btn btn-outline-secondary" (click)="formAberto = false">Cancelar</button>
            <button class="btn btn-accent" [disabled]="salvando">{{ salvando ? 'Salvando...' : 'Salvar' }}</button>
          </div>
        </form>
      </div>
    </div>`
})
export class ComprasComponent implements OnInit {
  compras: any[] = []; fornecedores: any[] = []; ingredientes: any[] = [];
  page = 0; totalPages = 1; totalElements = 0; erro = ''; erroForm = '';
  formAberto = false; editando: any = null; salvando = false;
  readonly statusList = ['RASCUNHO', 'ENVIADO', 'RECEBIDO', 'CANCELADO'];
  readonly label = M.statusLabel;
  form = this.fb.group({
    fornecedorId: [null as number | null, Validators.required],
    status: ['RASCUNHO'], dataPrevisao: [''], observacoes: [''],
    itens: this.fb.array<FormGroup>([])
  });
  readonly idDe = (x: any) => M.pick(x, 'id');
  readonly nomeDe = (x: any) => M.str(M.pick(x, 'nome', 'razaoSocial'));
  readonly fornecedorNome = (c: any) =>
    M.str(M.pick(c, 'fornecedorNome', 'fornecedor.nome', 'fornecedor.razaoSocial'), '-');
  readonly dataDe = (c: any) => M.pick(c, 'dataPrevisao', 'dataCompra', 'criadoEm', 'data');
  readonly statusDe = (c: any) => M.str(M.pick(c, 'status', 'situacao'), 'RASCUNHO').toUpperCase();
  readonly totalDe = (c: any) => M.num(M.pick(c, 'valorTotal', 'total', 'valor'));

  constructor(private fb: FormBuilder, private api: ApiService, private ui: UiService) {}
  get itens(): FormArray<FormGroup> { return this.form.get('itens') as FormArray<FormGroup>; }
  subtotalItem(i: number): number {
    const v = this.itens.at(i)?.value;
    return v ? M.num(v.quantidade) * M.num(v.precoUnitario) : 0;
  }
  get totalForm(): number {
    return this.itens.controls.reduce((s, _c, i) => s + this.subtotalItem(i), 0);
  }

  ngOnInit(): void {
    this.api.adminList('fornecedores', { page: 0, size: 200 }).subscribe({
      next: pg => this.fornecedores = pg.content, error: () => {}
    });
    this.api.adminList('ingredientes', { page: 0, size: 200 }).subscribe({
      next: pg => this.ingredientes = pg.content, error: () => {}
    });
    this.carregar();
  }
  carregar(): void {
    this.erro = '';
    this.api.adminList('compras', { page: this.page, size: 10 }).subscribe({
      next: pg => { this.compras = pg.content; this.totalPages = pg.totalPages; this.totalElements = pg.totalElements; },
      error: e => this.erro = M.errorMessage(e, 'Nao foi possivel carregar as compras.')
    });
  }
  adicionarItem(item?: any): void {
    this.itens.push(this.fb.group({
      ingredienteId: [item ? M.pick(item, 'ingredienteId', 'ingrediente.id') : null, Validators.required],
      quantidade: [item ? M.num(M.pick(item, 'quantidade', 'qtd')) : 0, [Validators.required, Validators.min(0)]],
      precoUnitario: [item ? M.num(M.pick(item, 'precoUnitario', 'preco', 'valorUnitario')) : 0,
                      [Validators.required, Validators.min(0)]]
    }));
  }
  nova(): void {
    this.editando = null; this.erroForm = '';
    this.form.reset({ fornecedorId: null, status: 'RASCUNHO', dataPrevisao: '', observacoes: '' });
    this.itens.clear(); this.adicionarItem();
    this.formAberto = true;
  }
  editar(c: any): void {
    this.editando = c; this.erroForm = '';
    const preencher = (compra: any) => {
      this.form.reset({
        fornecedorId: M.pick(compra, 'fornecedorId', 'fornecedor.id') ?? null,
        status: this.statusDe(compra),
        dataPrevisao: M.str(M.pick(compra, 'dataPrevisao')).slice(0, 10),
        observacoes: M.str(M.pick(compra, 'observacoes'))
      });
      this.itens.clear();
      M.toArray(M.pick(compra, 'itens') ?? []).forEach(i => this.adicionarItem(i));
      if (!this.itens.length) this.adicionarItem();
      this.formAberto = true;
    };
    this.api.adminGet('compras', M.pick(c, 'id')).subscribe({
      next: preencher, error: () => preencher(c)
    });
  }
  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); this.erroForm = 'Verifique os campos obrigatorios.'; return; }
    const v = this.form.getRawValue();
    const body = {
      fornecedorId: Number(v.fornecedorId), status: v.status,
      dataPrevisao: v.dataPrevisao || undefined,
      observacoes: v.observacoes?.trim() || undefined,
      valorTotal: this.totalForm,
      itens: (v.itens ?? []).map((i: any) => ({
        ingredienteId: Number(i.ingredienteId),
        quantidade: Number(i.quantidade),
        precoUnitario: Number(i.precoUnitario)
      }))
    };
    this.salvando = true; this.erroForm = '';
    const req$ = this.editando
      ? this.api.adminUpdate('compras', M.pick(this.editando, 'id'), body)
      : this.api.adminCreate('compras', body);
    req$.subscribe({
      next: () => { this.salvando = false; this.formAberto = false; this.ui.success('Compra salva.'); this.carregar(); },
      error: e => { this.salvando = false; this.erroForm = M.errorMessage(e, 'Nao foi possivel salvar a compra.'); }
    });
  }
  receber(c: any): void {
    if (!confirm(`Confirmar recebimento da compra #${M.pick(c, 'id')}? O estoque sera atualizado.`)) return;
    this.api.receberCompra(M.pick(c, 'id')).subscribe({
      next: () => { this.ui.success('Compra recebida e estoque atualizado.'); this.carregar(); },
      error: e => this.ui.error(M.errorMessage(e, 'Nao foi possivel receber a compra.'))
    });
  }
  excluir(c: any): void {
    if (!confirm(`Excluir a compra #${M.pick(c, 'id')}?`)) return;
    this.api.adminDelete('compras', M.pick(c, 'id')).subscribe({
      next: () => { this.ui.success('Compra excluida.'); this.carregar(); },
      error: e => this.ui.error(M.errorMessage(e, 'Nao foi possivel excluir.'))
    });
  }
}
