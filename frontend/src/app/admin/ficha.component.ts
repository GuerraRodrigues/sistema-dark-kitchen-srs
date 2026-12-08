import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import * as M from '../core/models';

/**
 * Ficha tecnica do prato: FormArray de ingredientes, modo de preparo,
 * custo e food cost calculados em tempo real (verde <= 30%, amarelo
 * <= 35%, vermelho acima de 35% com alerta).
 */
@Component({
  selector: 'app-ficha',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <a routerLink="/admin/pratos" class="text-decoration-none">&larr; Pratos</a>
    <h1 class="h3 fw-bold mt-2 mb-3">Ficha tecnica<span *ngIf="prato"> &middot; {{ nomePrato }}</span></h1>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>

    <div class="row g-3">
      <div class="col-12 col-xl-8">
        <form [formGroup]="form" (ngSubmit)="salvar()" novalidate>
          <div class="card shadow-sm mb-3"><div class="card-body">
            <div class="d-flex justify-content-between align-items-center mb-2">
              <h2 class="h5 mb-0">Ingredientes</h2>
              <button type="button" class="btn btn-sm btn-outline-primary" (click)="adicionarItem()">
                + Ingrediente</button>
            </div>
            <div formArrayName="itens">
              <div class="row g-2 align-items-end py-2 border-bottom"
                   *ngFor="let item of itens.controls; let i = index" [formGroupName]="i">
                <div class="col-12 col-md-5">
                  <label class="form-label" [for]="'ing-' + i">Ingrediente</label>
                  <select class="form-select" [id]="'ing-' + i" formControlName="ingredienteId">
                    <option [ngValue]="null">Selecione...</option>
                    <option *ngFor="let ing of ingredientes" [ngValue]="idIng(ing)">
                      {{ nomeIng(ing) }} ({{ unidadeIng(ing) }})</option>
                  </select>
                </div>
                <div class="col-5 col-md-2">
                  <label class="form-label" [for]="'qtd-' + i">Quantidade</label>
                  <input class="form-control" type="number" min="0" step="0.001"
                         [id]="'qtd-' + i" formControlName="quantidade">
                </div>
                <div class="col-4 col-md-2">
                  <label class="form-label" [for]="'un-' + i">Unidade</label>
                  <select class="form-select" [id]="'un-' + i" formControlName="unidade">
                    <option *ngFor="let u of unidades" [value]="u">{{ u }}</option>
                  </select>
                </div>
                <div class="col-3 col-md-2 text-end">
                  <span class="text-muted small d-block">Custo</span>
                  <strong>{{ custoItem(i) | currency:'BRL' }}</strong>
                </div>
                <div class="col-12 col-md-1 text-end">
                  <button type="button" class="btn btn-sm btn-outline-danger"
                          (click)="removerItem(i)" aria-label="Remover ingrediente">&times;</button>
                </div>
              </div>
              <p class="text-muted mb-0" *ngIf="!itens.length">
                Nenhum ingrediente. Clique em "+ Ingrediente".</p>
            </div>
          </div></div>

          <div class="card shadow-sm mb-3"><div class="card-body">
            <div class="row g-2">
              <div class="col-12 col-md-4">
                <label class="form-label" for="rendimento">Rendimento (porcoes)</label>
                <input id="rendimento" class="form-control" type="number" min="1" step="1"
                       formControlName="rendimento">
              </div>
              <div class="col-12">
                <label class="form-label" for="modoPreparo">Modo de preparo</label>
                <textarea id="modoPreparo" class="form-control" rows="5"
                          formControlName="modoPreparo"
                          placeholder="Descreva o passo a passo do preparo..."></textarea>
              </div>
            </div>
          </div></div>
          <button class="btn btn-accent" [disabled]="salvando">
            {{ salvando ? 'Salvando...' : (fichaExiste ? 'Atualizar ficha' : 'Salvar ficha') }}</button>
        </form>
      </div>

      <div class="col-12 col-xl-4">
        <div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Custo e food cost</h2>
          <div class="d-flex justify-content-between"><span>Preco de venda</span>
            <strong>{{ precoVenda | currency:'BRL' }}</strong></div>
          <div class="d-flex justify-content-between"><span>Custo dos ingredientes</span>
            <strong>{{ custoTotal | currency:'BRL' }}</strong></div>
          <div class="d-flex justify-content-between" *ngIf="custoServidor !== null">
            <span class="text-muted">Custo (servidor)</span>
            <span>{{ custoServidor | currency:'BRL' }}</span></div>
          <hr>
          <div class="text-center">
            <div class="display-6 fw-bold" [ngClass]="corFoodCost">{{ foodCost | number:'1.1-1' }}%</div>
            <div class="text-muted small">food cost (custo / preco de venda)</div>
            <div class="progress mt-2" role="progressbar" [attr.aria-valuenow]="foodCost"
                 aria-valuemin="0" aria-valuemax="100">
              <div class="progress-bar" [ngClass]="barraFoodCost"
                   [style.width.%]="min(foodCost, 100)"></div>
            </div>
          </div>
          <div class="alert alert-danger mt-3 mb-0" *ngIf="foodCost > 35">
            <strong>Alerta:</strong> food cost acima de 35%. Revise preco ou quantidades.</div>
          <div class="alert alert-warning mt-3 mb-0" *ngIf="foodCost > 30 && foodCost <= 35">
            Food cost entre 30% e 35%: fique de olho na margem.</div>
          <div class="alert alert-success mt-3 mb-0" *ngIf="foodCost <= 30 && custoTotal > 0">
            Food cost saudavel (ate 30%).</div>
        </div></div>
      </div>
    </div>`
})
export class FichaComponent implements OnInit {
  prato: any = null; ingredientes: any[] = [];
  fichaExiste = false; salvando = false; erro = '';
  custoServidor: number | null = null;
  readonly unidades = ['KG', 'G', 'L', 'ML', 'UN'];
  readonly min = Math.min;
  form = this.fb.group({
    rendimento: [1, [Validators.min(1)]],
    modoPreparo: [''],
    itens: this.fb.array<FormGroup>([])
  });

  constructor(private fb: FormBuilder, private route: ActivatedRoute,
              private api: ApiService, private ui: UiService) {}

  get pratoId(): string { return this.route.snapshot.paramMap.get('id') ?? ''; }
  get itens(): FormArray<FormGroup> { return this.form.get('itens') as FormArray<FormGroup>; }
  get nomePrato(): string { return M.dishName(this.prato); }
  get precoVenda(): number { return M.dishPrice(this.prato); }
  readonly idIng = (i: any) => M.pick(i, 'id');
  readonly nomeIng = (i: any) => M.str(M.pick(i, 'nome'));
  readonly unidadeIng = (i: any) => M.str(M.pick(i, 'unidadePadrao', 'unidade', 'unidadeMedida'), 'UN');

  ngOnInit(): void {
    this.api.adminGet('pratos', this.pratoId).subscribe({
      next: p => this.prato = p,
      error: () => this.api.pratoCardapio(this.pratoId).subscribe({
        next: p => this.prato = p, error: () => {}
      })
    });
    this.api.adminList('ingredientes', { page: 0, size: 200 }).subscribe({
      next: pg => this.ingredientes = pg.content,
      error: e => this.erro = M.errorMessage(e, 'Nao foi possivel carregar os ingredientes.')
    });
    this.api.ficha(this.pratoId).subscribe({
      next: ficha => {
        if (!ficha) return;
        const lista = M.toArray(M.pick(ficha, 'itens', 'ingredientes') ?? ficha);
        this.fichaExiste = true;
        this.form.patchValue({
          rendimento: M.num(M.pick(ficha, 'rendimento', 'porcoes'), 1),
          modoPreparo: M.str(M.pick(ficha, 'modoPreparo', 'preparo', 'descricao'))
        });
        lista.forEach(item => this.adicionarItem(item));
      },
      error: () => { this.fichaExiste = false; } // 404 = ainda sem ficha
    });
    this.carregarCustoServidor();
  }

  adicionarItem(item?: any): void {
    this.itens.push(this.fb.group({
      ingredienteId: [item ? M.pick(item, 'ingredienteId', 'ingrediente.id', 'id') : null,
                      Validators.required],
      quantidade: [item ? M.num(M.pick(item, 'quantidade', 'qtd')) : 0,
                   [Validators.required, Validators.min(0)]],
      unidade: [item ? M.str(M.pick(item, 'unidade', 'unidadeMedida'), 'UN') : 'UN']
    }));
  }
  removerItem(i: number): void { this.itens.removeAt(i); }

  private custoUnitario(ingredienteId: any): number {
    const ing = this.ingredientes.find(x => String(M.pick(x, 'id')) === String(ingredienteId));
    return ing ? M.num(M.pick(ing, 'custoUnitario', 'precoUnitario', 'custo', 'preco')) : 0;
  }
  custoItem(i: number): number {
    const v = this.itens.at(i)?.value;
    if (!v) return 0;
    return this.custoUnitario(v.ingredienteId) * M.num(v.quantidade);
  }
  get custoTotal(): number {
    return this.itens.controls.reduce((s, _c, i) => s + this.custoItem(i), 0);
  }
  get foodCost(): number {
    return this.precoVenda > 0 ? (this.custoTotal / this.precoVenda) * 100 : 0;
  }
  get corFoodCost(): string {
    return this.foodCost > 35 ? 'text-danger' : this.foodCost > 30 ? 'text-warning' : 'text-success';
  }
  get barraFoodCost(): string {
    return this.foodCost > 35 ? 'bg-danger' : this.foodCost > 30 ? 'bg-warning' : 'bg-success';
  }

  private carregarCustoServidor(): void {
    this.api.pratoCusto(this.pratoId).subscribe({
      next: r => {
        const v = typeof r === 'number' ? r
          : M.pick(r, 'custoTotal', 'custo', 'valor', 'custoIngredientes');
        this.custoServidor = v === undefined ? null : M.num(v);
      },
      error: () => this.custoServidor = null
    });
  }

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); this.ui.warning('Verifique os itens da ficha.'); return; }
    const v = this.form.getRawValue();
    const body = {
      rendimento: v.rendimento,
      modoPreparo: v.modoPreparo?.trim() || undefined,
      itens: (v.itens ?? []).map((i: any) => ({
        ingredienteId: Number(i.ingredienteId),
        quantidade: Number(i.quantidade),
        unidade: i.unidade,
        fatorCorrecao: 1
      }))
    };
    this.salvando = true;
    const req$ = this.fichaExiste
      ? this.api.atualizarFicha(this.pratoId, body)
      : this.api.criarFicha(this.pratoId, body);
    req$.subscribe({
      next: () => {
        this.salvando = false; this.fichaExiste = true;
        this.ui.success('Ficha tecnica salva.');
        this.carregarCustoServidor();
      },
      error: e => { this.salvando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel salvar a ficha.')); }
    });
  }
}
