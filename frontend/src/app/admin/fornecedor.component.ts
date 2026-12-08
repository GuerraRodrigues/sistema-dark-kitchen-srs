import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NgChartsModule } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import * as M from '../core/models';

/** Fornecedor: dados (CNPJ etc.), catalogo de produtos, cotacao por
 *  ingrediente entre fornecedores e historico de precos (grafico). */
@Component({
  selector: 'app-fornecedor',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, RouterLink, NgChartsModule],
  template: `
    <a routerLink="/admin/fornecedores" class="text-decoration-none">&larr; Fornecedores</a>
    <h1 class="h3 fw-bold mt-2">{{ nomeFornecedor || 'Fornecedor' }}</h1>
    <p class="text-muted" *ngIf="fornecedor">
      CNPJ: {{ cnpj || '-' }} &middot; {{ email || '-' }} &middot; {{ telefone || '-' }}
      <span *ngIf="endereco"><br>{{ endereco }}</span>
    </p>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>

    <div class="row g-3">
      <div class="col-12 col-xl-7">
        <div class="card shadow-sm mb-3"><div class="card-body">
          <div class="d-flex justify-content-between align-items-center mb-2">
            <h2 class="h5 mb-0">Catalogo de produtos</h2>
            <button class="btn btn-sm btn-outline-primary" (click)="novoProduto()">+ Produto</button>
          </div>
          <div class="table-responsive"><table class="table table-sm align-middle mb-0">
            <thead><tr><th>Produto/ingrediente</th><th class="text-end">Preco</th>
              <th>Unidade</th><th class="text-end">Acoes</th></tr></thead>
            <tbody>
              <tr *ngFor="let p of produtos">
                <td>{{ nomeProduto(p) }}</td>
                <td class="text-end">{{ precoProduto(p) | currency:'BRL' }}</td>
                <td>{{ unidadeProduto(p) }}</td>
                <td class="text-end text-nowrap">
                  <button class="btn btn-sm btn-outline-secondary me-1" (click)="editarProduto(p)">Editar</button>
                  <button class="btn btn-sm btn-outline-danger" (click)="excluirProduto(p)">Excluir</button>
                </td>
              </tr>
              <tr *ngIf="!produtos.length"><td colspan="4" class="text-muted">Catalogo vazio.</td></tr>
            </tbody>
          </table></div>

          <form *ngIf="formAberto" [formGroup]="form" (ngSubmit)="salvarProduto()"
                class="border rounded p-3 mt-3" novalidate>
            <h3 class="h6">{{ editando ? 'Editar' : 'Novo' }} produto do catalogo</h3>
            <div class="row g-2">
              <div class="col-12 col-md-5">
                <label class="form-label" for="fp-ing">Ingrediente</label>
                <select id="fp-ing" class="form-select" formControlName="ingredienteId">
                  <option [ngValue]="null">Selecione...</option>
                  <option *ngFor="let ing of ingredientes" [ngValue]="idDe(ing)">{{ nomeDe(ing) }}</option>
                </select>
              </div>
              <div class="col-12 col-md-4">
                <label class="form-label" for="fp-nome">Nome no catalogo</label>
                <input id="fp-nome" class="form-control" formControlName="nome">
              </div>
              <div class="col-6 col-md-3">
                <label class="form-label" for="fp-preco">Preco (R$)</label>
                <input id="fp-preco" class="form-control" type="number" min="0" step="0.0001"
                       formControlName="preco">
              </div>
              <div class="col-6 col-md-3">
                <label class="form-label" for="fp-unidade">Unidade</label>
                <select id="fp-unidade" class="form-select" formControlName="unidade">
                  <option *ngFor="let u of unidades" [value]="u">{{ u }}</option>
                </select>
              </div>
            </div>
            <div class="d-flex gap-2 mt-3">
              <button class="btn btn-accent btn-sm" [disabled]="salvando">Salvar</button>
              <button type="button" class="btn btn-outline-secondary btn-sm"
                      (click)="formAberto = false">Cancelar</button>
            </div>
          </form>
        </div></div>

        <div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Historico de precos</h2>
          <div style="height:260px">
            <canvas baseChart [data]="historicoChart" [options]="chartOptions" type="line"></canvas>
          </div>
          <p class="text-muted small mb-0" *ngIf="!historico.length">Sem historico de precos.</p>
        </div></div>
      </div>

      <div class="col-12 col-xl-5">
        <div class="card shadow-sm"><div class="card-body">
          <h2 class="h5">Cotacao por ingrediente</h2>
          <label class="form-label" for="cot-ing">Ingrediente</label>
          <div class="input-group mb-3">
            <select id="cot-ing" class="form-select" [(ngModel)]="ingredienteCotacao">
              <option [ngValue]="null">Selecione...</option>
              <option *ngFor="let ing of ingredientes" [ngValue]="idDe(ing)">{{ nomeDe(ing) }}</option>
            </select>
            <button class="btn btn-accent" (click)="cotar()" [disabled]="!ingredienteCotacao">Cotar</button>
          </div>
          <div class="table-responsive" *ngIf="cotacao.length">
            <table class="table table-sm align-middle mb-0">
              <thead><tr><th>Fornecedor</th><th class="text-end">Preco</th><th></th></tr></thead>
              <tbody>
                <tr *ngFor="let c of cotacao; let i = index" [class.table-success]="i === 0">
                  <td>{{ nomeFornecedorCotacao(c) }}</td>
                  <td class="text-end">{{ precoProduto(c) | currency:'BRL' }}</td>
                  <td><span class="badge text-bg-success" *ngIf="i === 0">Menor preco</span></td>
                </tr>
              </tbody>
            </table>
          </div>
          <p class="text-muted small mb-0" *ngIf="cotacaoBuscada && !cotacao.length">
            Nenhum fornecedor com este ingrediente no catalogo.</p>
        </div></div>
      </div>
    </div>`
})
export class FornecedorComponent implements OnInit {
  fornecedor: any = null; produtos: any[] = []; ingredientes: any[] = [];
  cotacao: any[] = []; historico: any[] = [];
  ingredienteCotacao: number | null = null; cotacaoBuscada = false;
  formAberto = false; editando: any = null; salvando = false; erro = '';
  readonly unidades = ['KG', 'G', 'L', 'ML', 'UN'];
  form = this.fb.group({
    ingredienteId: [null as number | null], nome: [''],
    preco: [null as number | null, [Validators.required, Validators.min(0)]],
    unidade: ['UN']
  });
  chartOptions: ChartConfiguration['options'] = {
    responsive: true, maintainAspectRatio: false,
    plugins: { legend: { display: false } }, scales: { y: { beginAtZero: false } }
  };
  historicoChart: ChartConfiguration<'line'>['data'] = { labels: [], datasets: [] };

  constructor(private fb: FormBuilder, private route: ActivatedRoute,
              private api: ApiService, private ui: UiService) {}

  get fornecedorId(): string { return this.route.snapshot.paramMap.get('id') ?? ''; }
  get nomeFornecedor(): string { return M.str(M.pick(this.fornecedor, 'nome', 'razaoSocial', 'nomeFantasia')); }
  get cnpj(): string { return M.str(M.pick(this.fornecedor, 'cnpj')); }
  get email(): string { return M.str(M.pick(this.fornecedor, 'email')); }
  get telefone(): string { return M.str(M.pick(this.fornecedor, 'telefone')); }
  get endereco(): string { return M.str(M.pick(this.fornecedor, 'endereco')); }
  readonly idDe = (x: any) => M.pick(x, 'id');
  readonly nomeDe = (x: any) => M.str(M.pick(x, 'nome'));
  readonly nomeProduto = (p: any) =>
    M.str(M.pick(p, 'nome', 'ingredienteNome', 'ingrediente.nome', 'produtoNome'), '-');
  readonly precoProduto = (p: any) => M.num(M.pick(p, 'preco', 'precoUnitario', 'valor', 'custoUnitario'));
  readonly unidadeProduto = (p: any) => M.str(M.pick(p, 'unidade', 'unidadeMedida'), '-');
  readonly nomeFornecedorCotacao = (c: any) =>
    M.str(M.pick(c, 'fornecedorNome', 'fornecedor.nome', 'nomeFornecedor', 'nome'), '-');

  ngOnInit(): void {
    this.api.adminGet('fornecedores', this.fornecedorId).subscribe({
      next: f => this.fornecedor = f,
      error: e => this.erro = M.errorMessage(e, 'Fornecedor nao encontrado.')
    });
    this.api.adminList('ingredientes', { page: 0, size: 200 }).subscribe({
      next: pg => this.ingredientes = pg.content, error: () => {}
    });
    this.carregarProdutos();
    this.carregarHistorico();
  }
  carregarProdutos(): void {
    this.api.fornecedorProdutos(this.fornecedorId).subscribe({
      next: p => this.produtos = p, error: () => this.produtos = []
    });
  }
  carregarHistorico(): void {
    this.api.historicoPrecos(this.fornecedorId).subscribe({
      next: h => {
        this.historico = h;
        this.historicoChart = {
          labels: h.map(x => M.str(M.pick(x, 'data', 'criadoEm', 'dataRegistro'))),
          datasets: [{
            label: 'Preco (R$)',
            data: h.map(x => this.precoProduto(x)),
            borderColor: '#e8590c', backgroundColor: 'rgba(232,89,12,.15)',
            fill: true, tension: 0.3
          }]
        };
      },
      error: () => {}
    });
  }
  novoProduto(): void {
    this.editando = null; this.form.reset({ ingredienteId: null, nome: '', preco: null, unidade: 'UN' });
    this.formAberto = true;
  }
  editarProduto(p: any): void {
    this.editando = p;
    this.form.reset({
      ingredienteId: M.pick(p, 'ingredienteId', 'ingrediente.id') ?? null,
      nome: this.nomeProduto(p), preco: this.precoProduto(p),
      unidade: this.unidadeProduto(p) === '-' ? 'UN' : this.unidadeProduto(p)
    });
    this.formAberto = true;
  }
  salvarProduto(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const body: any = { preco: Number(v.preco), precoUnitario: Number(v.preco), unidade: v.unidade };
    if (v.ingredienteId) body.ingredienteId = Number(v.ingredienteId);
    if (v.nome?.trim()) body.nome = v.nome.trim();
    this.salvando = true;
    const req$ = this.editando
      ? this.api.fornecedorProdutoUpdate(this.fornecedorId, M.pick(this.editando, 'id'), body)
      : this.api.fornecedorProdutoCreate(this.fornecedorId, body);
    req$.subscribe({
      next: () => {
        this.salvando = false; this.formAberto = false;
        this.ui.success('Produto do catalogo salvo.');
        this.carregarProdutos(); this.carregarHistorico();
      },
      error: e => { this.salvando = false; this.ui.error(M.errorMessage(e, 'Nao foi possivel salvar.')); }
    });
  }
  excluirProduto(p: any): void {
    if (!confirm(`Excluir "${this.nomeProduto(p)}" do catalogo?`)) return;
    this.api.fornecedorProdutoDelete(this.fornecedorId, M.pick(p, 'id')).subscribe({
      next: () => { this.ui.success('Produto excluido.'); this.carregarProdutos(); },
      error: e => this.ui.error(M.errorMessage(e, 'Nao foi possivel excluir.'))
    });
  }
  cotar(): void {
    if (!this.ingredienteCotacao) return;
    this.cotacaoBuscada = true;
    this.api.cotacao(this.ingredienteCotacao).subscribe({
      next: c => this.cotacao = [...c].sort((a, b) => this.precoProduto(a) - this.precoProduto(b)),
      error: e => { this.cotacao = []; this.ui.error(M.errorMessage(e, 'Nao foi possivel cotar.')); }
    });
  }
}
