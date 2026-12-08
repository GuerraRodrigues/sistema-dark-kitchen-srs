import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { UiService } from '../core/ui.service';
import { PaginationComponent, StatusBadgeComponent } from '../core/shared.component';
import * as M from '../core/models';

interface Campo {
  nome: string; rotulo: string;
  tipo?: 'text' | 'number' | 'textarea' | 'select' | 'checkbox' | 'email' | 'password' | 'date';
  opcoes?: { valor: any; rotulo: string }[];
  opcoesDe?: 'categorias' | 'fornecedores' | 'ingredientes';
  obrigatorio?: boolean; passo?: string; aliases?: string[]; dica?: string; valorPadrao?: any;
}
interface Coluna { rotulo: string; valor: (row: any) => string; moeda?: boolean; badge?: boolean; foto?: boolean; }
interface Config {
  recurso: string; titulo: string; singular: string;
  colunas: Coluna[]; campos: Campo[];
  acaoExtra?: { rotulo: string; rota: (row: any) => any[] };
}

const ativoCol: Coluna = {
  rotulo: 'Status', badge: true,
  valor: r => M.dishActive(r) ? 'ATIVO' : 'INATIVO'
};
const ativoCampo: Campo = { nome: 'ativo', rotulo: 'Ativo', tipo: 'checkbox' };
// Prato novo nasce INATIVO: o backend so aceita ATIVO com ficha tecnica (RN01).
const ativoCampoPrato: Campo = { ...ativoCampo, valorPadrao: false,
  dica: 'Novo prato nasce inativo: salve, monte a ficha tecnica e depois ative.' };

/**
 * CRUD paginado generico (categorias, pratos, ingredientes, fornecedores,
 * usuarios) configurado por rota (data.entity). Compras tem tela propria
 * por causa dos itens/recebimento; prato e fornecedor ganham acao extra
 * (ficha tecnica / catalogo).
 */
const CONFIGS: Record<string, Config> = {
  categorias: {
    recurso: 'categorias', titulo: 'Categorias', singular: 'categoria',
    colunas: [
      { rotulo: 'Nome', valor: r => M.str(M.pick(r, 'nome')) },
      { rotulo: 'Descricao', valor: r => M.str(M.pick(r, 'descricao')) },
      ativoCol
    ],
    campos: [
      { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
      { nome: 'descricao', rotulo: 'Descricao', tipo: 'textarea' },
      ativoCampo
    ]
  },
  pratos: {
    recurso: 'pratos', titulo: 'Pratos', singular: 'prato',
    colunas: [
      { rotulo: 'Foto', valor: r => M.dishPhoto(r), foto: true },
      { rotulo: 'Nome', valor: r => M.dishName(r) },
      { rotulo: 'Categoria', valor: r => M.dishCategoryName(r) || '-' },
      { rotulo: 'Preco', valor: r => String(M.dishPrice(r)), moeda: true },
      { rotulo: 'Preparo (min)', valor: r => M.str(M.dishTime(r), '-') },
      ativoCol
    ],
    campos: [
      { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
      { nome: 'descricao', rotulo: 'Descricao', tipo: 'textarea' },
      { nome: 'precoVenda', rotulo: 'Preco de venda (R$)', tipo: 'number', passo: '0.01', obrigatorio: true,
        aliases: ['precoVenda', 'preco', 'valor'] },
      { nome: 'fotoUrl', rotulo: 'URL da foto (ou envie o arquivo abaixo)', dica: 'Deixe em branco se for enviar a foto pelo seletor de arquivo.', aliases: ['fotoUrl', 'imagemUrl', 'foto', 'imagem'] },
      { nome: 'categoriaId', rotulo: 'Categoria', tipo: 'select', opcoesDe: 'categorias',
        obrigatorio: true, aliases: ['categoriaId', 'categoria.id'] },
      { nome: 'tempoPreparoMin', rotulo: 'Tempo de preparo (min)', tipo: 'number',
        aliases: ['tempoPreparoMin', 'tempoPreparoMinutos', 'tempoPreparo'] },
      ativoCampoPrato
    ],
    acaoExtra: { rotulo: 'Ficha tecnica', rota: r => ['/admin/pratos', M.pick(r, 'id'), 'ficha'] }
  },
  ingredientes: {
    recurso: 'ingredientes', titulo: 'Ingredientes', singular: 'ingrediente',
    colunas: [
      { rotulo: 'Nome', valor: r => M.str(M.pick(r, 'nome')) },
      { rotulo: 'Unidade', valor: r => M.str(M.pick(r, 'unidadePadrao', 'unidade', 'unidadeMedida')) },
      { rotulo: 'Custo unit.', valor: r => String(M.num(M.pick(r, 'custoUnitario', 'precoUnitario', 'custo'))), moeda: true },
      { rotulo: 'Estoque min.', valor: r => M.str(M.pick(r, 'estoqueMinimo', 'quantidadeMinima'), '-') },
      ativoCol
    ],
    campos: [
      { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
      { nome: 'unidadePadrao', rotulo: 'Unidade', tipo: 'select', obrigatorio: true,
        opcoes: ['KG', 'G', 'L', 'ML', 'UN'].map(u => ({ valor: u, rotulo: u })),
        aliases: ['unidadePadrao', 'unidade', 'unidadeMedida'] },
      { nome: 'custoUnitario', rotulo: 'Custo unitario (R$)', tipo: 'number', passo: '0.0001',
        obrigatorio: true, aliases: ['custoUnitario', 'precoUnitario', 'custo'] },
      { nome: 'estoqueMinimo', rotulo: 'Estoque minimo', tipo: 'number', passo: '0.001',
        obrigatorio: true, aliases: ['estoqueMinimo', 'quantidadeMinima'] },
      ativoCampo
    ]
  },
  fornecedores: {
    recurso: 'fornecedores', titulo: 'Fornecedores', singular: 'fornecedor',
    colunas: [
      { rotulo: 'Nome', valor: r => M.str(M.pick(r, 'nome', 'razaoSocial', 'nomeFantasia')) },
      { rotulo: 'CNPJ', valor: r => M.str(M.pick(r, 'cnpj'), '-') },
      { rotulo: 'E-mail', valor: r => M.str(M.pick(r, 'email'), '-') },
      { rotulo: 'Telefone', valor: r => M.str(M.pick(r, 'telefone'), '-') },
      ativoCol
    ],
    campos: [
      { nome: 'razaoSocial', rotulo: 'Nome / razao social', obrigatorio: true,
        aliases: ['razaoSocial', 'nome', 'nomeFantasia'] },
      { nome: 'cnpj', rotulo: 'CNPJ', obrigatorio: true, dica: '00.000.000/0000-00' },
      { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
      { nome: 'telefone', rotulo: 'Telefone' },
      { nome: 'categoriasProdutos', rotulo: 'Categorias de produtos', tipo: 'textarea',
        aliases: ['categoriasProdutos'] },
      ativoCampo
    ],
    acaoExtra: { rotulo: 'Catalogo/cotacao', rota: r => ['/admin/fornecedores', M.pick(r, 'id')] }
  },
  usuarios: {
    recurso: 'usuarios', titulo: 'Usuarios', singular: 'usuario',
    colunas: [
      { rotulo: 'Nome', valor: r => M.str(M.pick(r, 'nome')) },
      { rotulo: 'E-mail', valor: r => M.str(M.pick(r, 'email')) },
      { rotulo: 'Perfil', valor: r => M.normalizePerfil(M.pick(r, 'perfil', 'role')) },
      ativoCol
    ],
    campos: [
      { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
      { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
      { nome: 'senha', rotulo: 'Senha', tipo: 'password',
        dica: 'Obrigatoria ao criar; deixe em branco para manter ao editar.' },
      { nome: 'perfil', rotulo: 'Perfil', tipo: 'select', obrigatorio: true,
        opcoes: ['ADMIN', 'GERENTE', 'COZINHEIRO', 'CLIENTE'].map(p => ({ valor: p, rotulo: p })) },
      ativoCampo
    ]
  }
};

/** Payload exatamente com os nomes dos DTOs do backend (ativo -> status). */
export function montarBody(campos: Campo[], valores: Record<string, any>): Record<string, any> {
  const body: Record<string, any> = {};
  for (const campo of campos) {
    let v = valores[campo.nome];
    if (v === null || v === undefined || v === '') continue;
    if (campo.tipo === 'number' || campo.opcoesDe) v = Number(v);
    body[campo.nome] = v;
  }
  if ('ativo' in body) {
    body['status'] = body['ativo'] === false ? 'INATIVO' : 'ATIVO';
    delete body['ativo'];
  }
  return body;
}
export { CONFIGS };

@Component({
  selector: 'app-admin-crud',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, PaginationComponent, StatusBadgeComponent],
  template: `
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
      <h1 class="h3 fw-bold mb-0">{{ config.titulo }}</h1>
      <button class="btn btn-accent" (click)="novo()">Novo {{ config.singular }}</button>
    </div>
    <div class="row g-2 mb-3">
      <div class="col-12 col-md-5">
        <input class="form-control" type="search" placeholder="Buscar nesta pagina..."
               [value]="busca" (input)="busca = $any($event.target).value" aria-label="Buscar">
      </div>
    </div>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>
    <div class="card shadow-sm"><div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead><tr>
          <th *ngFor="let c of config.colunas">{{ c.rotulo }}</th><th class="text-end">Acoes</th>
        </tr></thead>
        <tbody>
          <tr *ngFor="let row of filtrados">
            <td *ngFor="let c of config.colunas">
              <app-status-badge *ngIf="c.badge" [status]="c.valor(row)"></app-status-badge>
              <img *ngIf="c.foto && c.valor(row)" [src]="c.valor(row)" alt=""
                   style="width:56px;height:42px;object-fit:cover;border-radius:6px">
              <span *ngIf="c.foto && !c.valor(row)" class="text-muted">-</span>
              <span *ngIf="!c.badge && !c.foto && c.moeda">{{ +c.valor(row) | currency:'BRL' }}</span>
              <span *ngIf="!c.badge && !c.foto && !c.moeda">{{ c.valor(row) }}</span>
            </td>
            <td class="text-end text-nowrap">
              <a *ngIf="config.acaoExtra" class="btn btn-sm btn-outline-primary me-1"
                 [routerLink]="config.acaoExtra.rota(row)">{{ config.acaoExtra.rotulo }}</a>
              <button class="btn btn-sm btn-outline-secondary me-1" (click)="editar(row)">Editar</button>
              <button class="btn btn-sm btn-outline-danger" (click)="excluir(row)">Excluir</button>
            </td>
          </tr>
          <tr *ngIf="!filtrados.length">
            <td [attr.colspan]="config.colunas.length + 1" class="text-muted">Nenhum registro encontrado.</td>
          </tr>
        </tbody>
      </table>
    </div></div>
    <div class="d-flex justify-content-between align-items-center mt-3 flex-wrap gap-2">
      <span class="text-muted small">{{ totalElements }} registro(s)</span>
      <app-pagination [page]="page" [totalPages]="totalPages"
                      (pageChange)="page = $event; carregar()"></app-pagination>
    </div>

    <div class="modal-backdrop-dk" *ngIf="formAberto">
      <div class="card modal-card shadow" role="dialog" aria-modal="true">
        <div class="card-header d-flex justify-content-between align-items-center">
          <strong>{{ editando ? 'Editar' : 'Novo' }} {{ config.singular }}</strong>
          <button class="btn-close" (click)="formAberto = false" aria-label="Fechar"></button>
        </div>
        <form [formGroup]="form" (ngSubmit)="salvar()" novalidate>
          <div class="card-body">
            <div class="mb-3" *ngFor="let campo of config.campos">
              <div *ngIf="campo.tipo === 'checkbox'" class="form-check form-switch">
                <input class="form-check-input" type="checkbox" [id]="'f-' + campo.nome"
                       [formControlName]="campo.nome">
                <label class="form-check-label" [for]="'f-' + campo.nome">{{ campo.rotulo }}</label>
                <div class="form-text" *ngIf="campo.dica">{{ campo.dica }}</div>
              </div>
              <ng-container *ngIf="campo.tipo !== 'checkbox'">
                <label class="form-label" [for]="'f-' + campo.nome">
                  {{ campo.rotulo }}<span *ngIf="campo.obrigatorio"> *</span></label>
                <textarea *ngIf="campo.tipo === 'textarea'" class="form-control" rows="2"
                          [id]="'f-' + campo.nome" [formControlName]="campo.nome"></textarea>
                <select *ngIf="campo.tipo === 'select'" class="form-select"
                        [id]="'f-' + campo.nome" [formControlName]="campo.nome"
                        [class.is-invalid]="invalido(campo.nome)">
                  <option [ngValue]="null">Selecione...</option>
                  <option *ngFor="let op of opcoes(campo)" [ngValue]="op.valor">{{ op.rotulo }}</option>
                </select>
                <input *ngIf="campo.tipo !== 'textarea' && campo.tipo !== 'select'"
                       class="form-control" [type]="campo.tipo ?? 'text'"
                       [step]="campo.passo" [id]="'f-' + campo.nome"
                       [formControlName]="campo.nome" [class.is-invalid]="invalido(campo.nome)">
                <div class="form-text" *ngIf="campo.dica">{{ campo.dica }}</div>
                <div class="invalid-feedback d-block" *ngIf="invalido(campo.nome)">Campo obrigatorio/invalido.</div>
              </ng-container>
            </div>
            <div class="mb-3" *ngIf="config.recurso === 'pratos'">
              <label class="form-label" for="f-foto-arquivo">Enviar foto do prato</label>
              <input class="form-control" type="file" id="f-foto-arquivo"
                     accept="image/jpeg,image/png,image/webp" (change)="selecionarFoto($event)">
              <div class="form-text">JPEG, PNG ou WebP, até 5 MB. A foto é enviada ao salvar.</div>
              <img *ngIf="fotoPreview" [src]="fotoPreview" alt="Pré-visualização da foto do prato"
                   class="mt-2" style="max-width:220px;max-height:160px;object-fit:cover;border-radius:8px">
            </div>
            <div class="alert alert-danger" *ngIf="erroForm">{{ erroForm }}</div>
          </div>
          <div class="card-footer d-flex justify-content-end gap-2">
            <button type="button" class="btn btn-outline-secondary" (click)="formAberto = false">Cancelar</button>
            <button class="btn btn-accent" [disabled]="salvando">{{ salvando ? 'Salvando...' : 'Salvar' }}</button>
          </div>
        </form>
      </div>
    </div>`
})
export class AdminCrudComponent implements OnInit {
  config!: Config;
  rows: any[] = []; page = 0; totalPages = 1; totalElements = 0;
  busca = ''; erro = ''; erroForm = '';
  formAberto = false; editando: any = null; salvando = false;
  fotoArquivo: File | null = null; fotoPreview = '';
  form!: FormGroup;
  private opcoesCache: Record<string, { valor: any; rotulo: string }[]> = {};

  constructor(private route: ActivatedRoute, private fb: FormBuilder,
              private api: ApiService, private ui: UiService) {}

  ngOnInit(): void {
    const entity = this.route.snapshot.data['entity'] as string;
    this.config = CONFIGS[entity];
    this.form = this.fb.group(Object.fromEntries(this.config.campos.map(c => [
      c.nome,
      [c.valorPadrao ?? (c.tipo === 'checkbox' ? true : null),
       c.obrigatorio ? [Validators.required] : []]
    ])));
    for (const campo of this.config.campos) {
      if (campo.opcoesDe) this.carregarOpcoes(campo.opcoesDe);
    }
    this.carregar();
  }

  get filtrados(): any[] {
    const q = this.busca.trim().toLowerCase();
    if (!q) return this.rows;
    return this.rows.filter(r =>
      this.config.colunas.some(c => c.valor(r).toLowerCase().includes(q)));
  }
  opcoes(campo: Campo): { valor: any; rotulo: string }[] {
    return campo.opcoes ?? (campo.opcoesDe ? this.opcoesCache[campo.opcoesDe] ?? [] : []);
  }
  invalido(nome: string): boolean {
    const c = this.form.get(nome);
    return !!c && c.invalid && (c.touched || c.dirty);
  }

  carregar(): void {
    this.erro = '';
    this.api.adminList(this.config.recurso, { page: this.page, size: 10 }).subscribe({
      next: pg => { this.rows = pg.content; this.totalPages = pg.totalPages; this.totalElements = pg.totalElements; },
      error: e => this.erro = M.errorMessage(e, `Nao foi possivel carregar ${this.config.titulo.toLowerCase()}.`)
    });
  }
  private carregarOpcoes(recurso: string): void {
    this.api.adminList(recurso, { page: 0, size: 200 }).subscribe({
      next: pg => this.opcoesCache[recurso] = pg.content.map(r => ({
        valor: M.pick(r, 'id'), rotulo: M.str(M.pick(r, 'nome', 'razaoSocial'), String(M.pick(r, 'id')))
      })),
      error: () => this.opcoesCache[recurso] = []
    });
  }

  selecionarFoto(event: Event): void {
    const arquivo = (event.target as HTMLInputElement).files?.[0] ?? null;
    this.fotoArquivo = arquivo;
    if (arquivo) {
      const leitor = new FileReader();
      leitor.onload = () => this.fotoPreview = String(leitor.result ?? '');
      leitor.readAsDataURL(arquivo);
    }
  }

  novo(): void {
    this.editando = null; this.erroForm = '';
    this.fotoArquivo = null; this.fotoPreview = '';
    this.form.reset(Object.fromEntries(
      this.config.campos.map(c => [c.nome, c.valorPadrao ?? (c.tipo === 'checkbox' ? true : null)])));
    this.formAberto = true;
  }
  editar(row: any): void {
    this.editando = row; this.erroForm = '';
    this.fotoArquivo = null;
    this.fotoPreview = this.config.recurso === 'pratos' ? M.dishPhoto(row) : '';
    const valores: Record<string, any> = {};
    for (const campo of this.config.campos) {
      if (campo.tipo === 'password') { valores[campo.nome] = ''; continue; }
      if (campo.tipo === 'checkbox') { valores[campo.nome] = M.dishActive(row); continue; }
      valores[campo.nome] = M.pick(row, ...(campo.aliases ?? [campo.nome])) ?? null;
      if (campo.nome === 'fotoUrl' && String(valores[campo.nome] ?? '').startsWith('/api/cardapio/')) {
        valores[campo.nome] = null;
      }
    }
    this.form.reset(valores);
    this.formAberto = true;
  }
  salvar(): void {
    if (this.config.recurso === 'usuarios' && !this.editando && !this.form.value.senha) {
      this.erroForm = 'Informe a senha do novo usuario.'; return;
    }
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const body = montarBody(this.config.campos, this.form.value);
    this.salvando = true; this.erroForm = '';
    const req$ = this.editando
      ? this.api.adminUpdate(this.config.recurso, M.pick(this.editando, 'id'), body)
      : this.api.adminCreate(this.config.recurso, body);
    req$.subscribe({
      next: (salvo: any) => {
        const pratoId = M.pick(salvo, 'id') ?? M.pick(this.editando, 'id');
        if (this.config.recurso === 'pratos' && this.fotoArquivo && pratoId) {
          this.api.uploadFotoPrato(pratoId, this.fotoArquivo).subscribe({
            next: () => {
              this.salvando = false; this.formAberto = false;
              this.ui.success('Prato salvo com a foto.');
              this.carregar();
            },
            error: e => {
              this.salvando = false;
              this.erroForm = 'Prato salvo, mas a foto não foi enviada: '
                + M.errorMessage(e, 'tente novamente.');
              this.carregar();
            }
          });
          return;
        }
        this.salvando = false; this.formAberto = false;
        this.ui.success(`${this.config.singular} salvo com sucesso.`);
        this.carregar();
      },
      error: e => { this.salvando = false; this.erroForm = M.errorMessage(e, 'Nao foi possivel salvar.'); }
    });
  }
  excluir(row: any): void {
    const nome = M.str(M.pick(row, 'nome', 'razaoSocial', 'email'), 'registro');
    if (!confirm(`Excluir ${this.config.singular} "${nome}"?`)) return;
    this.api.adminDelete(this.config.recurso, M.pick(row, 'id')).subscribe({
      next: () => { this.ui.success('Registro excluido.'); this.carregar(); },
      error: e => this.ui.error(M.errorMessage(e, 'Nao foi possivel excluir.'))
    });
  }
}
