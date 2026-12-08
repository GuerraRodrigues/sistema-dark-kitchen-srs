import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import { PaginationComponent } from '../core/shared.component';
import * as M from '../core/models';

/** Estoque: saldo, alertas, movimentacoes e lancamento de
 *  entrada / saida / perda (com motivos). */
@Component({
  selector: 'app-estoque',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, PaginationComponent],
  template: `
    <h1 class="h3 fw-bold mb-3">Estoque</h1>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
    <div class="alert alert-warning" *ngIf="alertas.length">
      <strong>{{ alertas.length }} alerta(s):</strong>
      <span *ngFor="let a of alertas; let ultimo = last">
        {{ nome(a) }} ({{ saldo(a) }}/{{ minimo(a) }} {{ unidade(a) }})<span *ngIf="!ultimo">; </span>
      </span>
    </div>

    <div class="row g-3">
      <div class="col-12 col-xl-7">
        <div class="card shadow-sm mb-3"><div class="card-body">
          <h2 class="h5">Saldo atual</h2>
          <div class="table-responsive"><table class="table table-sm align-middle mb-0">
            <thead><tr><th>Ingrediente</th><th class="text-end">Saldo</th>
              <th class="text-end">Minimo</th><th>Unidade</th><th></th></tr></thead>
            <tbody>
              <tr *ngFor="let s of saldos" [class.table-danger]="abaixoMinimo(s)">
                <td>{{ nome(s) }}</td>
                <td class="text-end">{{ saldo(s) }}</td>
                <td class="text-end">{{ minimo(s) }}</td>
                <td>{{ unidade(s) }}</td>
                <td><span class="badge text-bg-danger" *ngIf="abaixoMinimo(s)">Baixo</span></td>
              </tr>
              <tr *ngIf="!saldos.length"><td colspan="5" class="text-muted">Sem saldo registrado.</td></tr>
            </tbody>
          </table></div>
        </div></div>

        <div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Movimentacoes</h2>
          <div class="table-responsive"><table class="table table-sm align-middle mb-0">
            <thead><tr><th>Data</th><th>Ingrediente</th><th>Tipo</th>
              <th class="text-end">Qtd.</th><th>Motivo</th></tr></thead>
            <tbody>
              <tr *ngFor="let m of movimentacoes">
                <td>{{ dataMov(m) | date:'dd/MM HH:mm' }}</td>
                <td>{{ nome(m) }}</td>
                <td><span class="badge" [ngClass]="classeTipo(m)">{{ tipoMov(m) }}</span></td>
                <td class="text-end">{{ qtdMov(m) }}</td>
                <td>{{ motivoMov(m) }}</td>
              </tr>
              <tr *ngIf="!movimentacoes.length">
                <td colspan="5" class="text-muted">Nenhuma movimentacao.</td></tr>
            </tbody>
          </table></div>
          <div class="d-flex justify-content-center mt-3">
            <app-pagination [page]="page" [totalPages]="totalPages"
                            (pageChange)="page = $event; carregarMovimentacoes()"></app-pagination>
          </div>
        </div></div>
      </div>

      <div class="col-12 col-xl-5">
        <form class="card shadow-sm" [formGroup]="form" (ngSubmit)="movimentar()" novalidate>
          <div class="card-body">
            <h2 class="h5">Nova movimentacao</h2>
            <div class="mb-3">
              <label class="form-label" for="mov-tipo">Tipo</label>
              <select id="mov-tipo" class="form-select" formControlName="tipo">
                <option value="ENTRADA">Entrada</option>
                <option value="SAIDA">Saida</option>
                <option value="PERDA">Perda</option>
                <option value="AJUSTE">Ajuste</option>
              </select>
            </div>
            <div class="mb-3">
              <label class="form-label" for="mov-ing">Ingrediente</label>
              <select id="mov-ing" class="form-select" formControlName="ingredienteId"
                      [class.is-invalid]="invalido('ingredienteId')">
                <option [ngValue]="null">Selecione...</option>
                <option *ngFor="let ing of ingredientes" [ngValue]="idIng(ing)">
                  {{ nome(ing) }} ({{ unidade(ing) }})</option>
              </select>
            </div>
            <div class="mb-3">
              <label class="form-label" for="mov-qtd">Quantidade</label>
              <input id="mov-qtd" class="form-control" type="number" min="0" step="0.001"
                     formControlName="quantidade" [class.is-invalid]="invalido('quantidade')">
            </div>
            <div class="mb-3" *ngIf="form.value.tipo === 'PERDA'">
              <label class="form-label" for="mov-motivo-perda">Motivo da perda</label>
              <select id="mov-motivo-perda" class="form-select" formControlName="motivo">
                <option value="">Selecione...</option>
                <option *ngFor="let m of motivosPerda" [value]="m.valor">{{ m.rotulo }}</option>
              </select>
            </div>
            <div class="mb-3" *ngIf="form.value.tipo === 'SAIDA'">
              <label class="form-label" for="mov-motivo">Motivo</label>
              <select id="mov-motivo" class="form-select" formControlName="motivo">
                <option value="">Selecione...</option>
                <option value="USO_INTERNO">Uso interno / producao</option>
                <option value="DESPERDICIO">Desperdicio</option>
                <option value="AJUSTE">Ajuste de inventario</option>
              </select>
            </div>
            <button class="btn btn-accent w-100" [disabled]="salvando">
              {{ salvando ? 'Lancando...' : 'Lancar movimentacao' }}</button>
          </div>
        </form>
      </div>
    </div>`
})
export class EstoqueComponent implements OnInit {
  saldos: any[] = []; alertas: any[] = []; movimentacoes: any[] = []; ingredientes: any[] = [];
  page = 0; totalPages = 1; erro = ''; salvando = false;
  readonly motivosPerda = [
    { valor: 'VENCIMENTO', rotulo: 'Vencimento' },
    { valor: 'DESPERDICIO', rotulo: 'Estragado / erro de preparo' },
    { valor: 'QUEBRA', rotulo: 'Quebra/derramamento' },
    { valor: 'USO_INTERNO', rotulo: 'Uso interno' }
  ];
  form = this.fb.group({
    tipo: ['ENTRADA', Validators.required],
    ingredienteId: [null as number | null, Validators.required],
    quantidade: [null as number | null, [Validators.required, Validators.min(0.001)]],
    motivo: ['']
  });
  readonly nome = (x: any) => M.str(M.pick(x, 'ingredienteNome', 'nome', 'ingrediente.nome'), '-');
  readonly saldo = (x: any) => M.num(M.pick(x, 'saldoAtual', 'quantidadeAtual', 'saldo', 'quantidade'));
  readonly minimo = (x: any) => M.num(M.pick(x, 'estoqueMinimo', 'quantidadeMinima', 'minimo'));
  readonly unidade = (x: any) => M.str(M.pick(x, 'unidadePadrao', 'unidade', 'unidadeMedida'), '');
  readonly idIng = (x: any) => M.pick(x, 'id');
  readonly dataMov = (m: any) => M.pick(m, 'criadoEm', 'data', 'dataMovimentacao', 'createdAt');
  readonly tipoMov = (m: any) => M.str(M.pick(m, 'tipo', 'tipoMovimentacao'), '-').toUpperCase();
  readonly qtdMov = (m: any) => M.num(M.pick(m, 'quantidade', 'qtd'));
  readonly motivoMov = (m: any) => M.str(M.pick(m, 'motivo', 'observacao', 'descricao'), '-');

  constructor(private fb: FormBuilder, private api: ApiService, private ui: UiService) {}

  ngOnInit(): void { this.carregarTudo(); }
  abaixoMinimo(s: any): boolean { return this.minimo(s) > 0 && this.saldo(s) <= this.minimo(s); }
  classeTipo(m: any): string {
    switch (this.tipoMov(m)) {
      case 'ENTRADA': return 'text-bg-success';
      case 'PERDA': return 'text-bg-danger';
      case 'SAIDA': return 'text-bg-warning';
      default: return 'text-bg-secondary';
    }
  }
  invalido(campo: string): boolean {
    const c = this.form.get(campo);
    return !!c && c.invalid && (c.touched || c.dirty);
  }
  carregarTudo(): void {
    this.erro = '';
    this.api.estoqueSaldo().subscribe({
      next: s => this.saldos = s,
      error: e => this.erro = M.errorMessage(e, 'Nao foi possivel carregar o saldo.')
    });
    this.api.estoqueAlertas().subscribe({ next: a => this.alertas = a, error: () => {} });
    this.api.adminList('ingredientes', { page: 0, size: 200 }).subscribe({
      next: pg => this.ingredientes = pg.content, error: () => {}
    });
    this.carregarMovimentacoes();
  }
  carregarMovimentacoes(): void {
    this.api.estoqueMovimentacoes({ page: this.page, size: 10 }).subscribe({
      next: pg => { this.movimentacoes = pg.content; this.totalPages = pg.totalPages; },
      error: () => {}
    });
  }
  movimentar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    if ((v.tipo === 'PERDA' || v.tipo === 'SAIDA') && !v.motivo) {
      this.ui.warning('Informe o motivo.'); return;
    }
    // Backend: tipo ENTRADA/SAIDA e motivo enum (perda = SAIDA com motivo).
    const tipo = v.tipo === 'PERDA' ? 'SAIDA' : v.tipo === 'AJUSTE' ? 'ENTRADA' : v.tipo;
    const motivo = v.tipo === 'ENTRADA' ? 'COMPRA'
      : v.tipo === 'AJUSTE' ? 'AJUSTE' : v.motivo;
    this.salvando = true;
    this.api.estoqueMovimentar({
      tipo, ingredienteId: Number(v.ingredienteId),
      quantidade: Number(v.quantidade), motivo
    }).subscribe({
      next: () => {
        this.salvando = false; this.ui.success('Movimentacao lancada.');
        this.form.patchValue({ quantidade: null, motivo: '' });
        this.carregarTudo();
      },
      error: e => { this.salvando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel lancar.')); }
    });
  }
}
