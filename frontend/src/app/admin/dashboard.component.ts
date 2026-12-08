import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NgChartsModule } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { ApiService } from '../core/api.service';
import * as M from '../core/models';

/** Dashboard: KPIs, top 5 pratos (barras), vendas no periodo (linha),
 *  tabela de vendas e alertas de estoque. Chart.js via ng2-charts. */
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, NgChartsModule],
  template: `
    <h1 class="h3 fw-bold mb-3">Dashboard</h1>
    <div class="alert alert-danger" *ngIf="erro">{{ erro }}</div>

    <div class="row g-3 mb-3">
      <div class="col-6 col-lg-3" *ngFor="let kpi of kpis">
        <div class="card kpi-card shadow-sm h-100"><div class="card-body">
          <div class="text-muted small">{{ kpi.rotulo }}</div>
          <div class="kpi-value">{{ kpi.valor }}</div>
        </div></div>
      </div>
    </div>

    <div class="row g-3">
      <div class="col-12 col-xl-6"><div class="card shadow-sm h-100"><div class="card-body">
        <h2 class="h5">Top 5 pratos</h2>
        <div style="height:280px">
          <canvas baseChart [data]="topChart" [options]="chartOptions" type="bar"></canvas>
        </div>
        <p class="text-muted small mb-0" *ngIf="!topPratos.length">Sem dados de vendas ainda.</p>
      </div></div></div>
      <div class="col-12 col-xl-6"><div class="card shadow-sm h-100"><div class="card-body">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
          <h2 class="h5 mb-0">Vendas no periodo</h2>
          <span class="d-flex gap-1 align-items-center">
            <input type="date" class="form-control form-control-sm" [(ngModel)]="dataInicio" aria-label="Data inicial">
            <input type="date" class="form-control form-control-sm" [(ngModel)]="dataFim" aria-label="Data final">
            <button class="btn btn-sm btn-accent" (click)="carregarVendas()">Filtrar</button>
          </span>
        </div>
        <div style="height:280px">
          <canvas baseChart [data]="vendasChart" [options]="chartOptions" type="line"></canvas>
        </div>
      </div></div></div>
    </div>

    <div class="row g-3 mt-1">
      <div class="col-12 col-xl-7"><div class="card shadow-sm"><div class="card-body">
        <h2 class="h5">Vendas por dia</h2>
        <div class="table-responsive"><table class="table table-sm align-middle mb-0">
          <thead><tr><th>Data</th><th class="text-end">Pedidos</th><th class="text-end">Total</th></tr></thead>
          <tbody>
            <tr *ngFor="let v of vendas">
              <td>{{ vendaData(v) }}</td>
              <td class="text-end">{{ vendaPedidos(v) }}</td>
              <td class="text-end">{{ vendaTotal(v) | currency:'BRL' }}</td>
            </tr>
            <tr *ngIf="!vendas.length"><td colspan="3" class="text-muted">Sem vendas no periodo.</td></tr>
          </tbody>
        </table></div>
      </div></div></div>
      <div class="col-12 col-xl-5"><div class="card shadow-sm"><div class="card-body">
        <h2 class="h5">Alertas de estoque
          <span class="badge text-bg-danger" *ngIf="alertas.length">{{ alertas.length }}</span></h2>
        <ul class="list-group list-group-flush" *ngIf="alertas.length">
          <li class="list-group-item d-flex justify-content-between" *ngFor="let a of alertas">
            <span>{{ alertaNome(a) }}</span>
            <span class="text-danger fw-semibold">{{ alertaSaldo(a) }} / min. {{ alertaMinimo(a) }} {{ alertaUnidade(a) }}</span>
          </li>
        </ul>
        <p class="text-muted mb-0" *ngIf="!alertas.length">Nenhum alerta de estoque.</p>
        <a class="btn btn-sm btn-outline-secondary mt-2" routerLink="/admin/estoque">Ir para o estoque</a>
      </div></div></div>
    </div>`
})
export class DashboardComponent implements OnInit {
  resumo: any = {}; topPratos: any[] = []; vendas: any[] = []; alertas: any[] = [];
  erro = ''; dataInicio = ''; dataFim = '';
  chartOptions: ChartConfiguration['options'] = {
    responsive: true, maintainAspectRatio: false,
    plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } }
  };
  topChart: ChartConfiguration<'bar'>['data'] = { labels: [], datasets: [] };
  vendasChart: ChartConfiguration<'line'>['data'] = { labels: [], datasets: [] };

  constructor(private api: ApiService) {}

  get kpis(): { rotulo: string; valor: string }[] {
    const r = this.resumo ?? {};
    const brl = (v: any) => v.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
    return [
      { rotulo: 'Vendas (periodo)', valor: brl(M.num(M.pick(r, 'faturamentoDia', 'totalVendas', 'vendas', 'receitaTotal', 'faturamento'))) },
      { rotulo: 'Pedidos', valor: String(M.num(M.pick(r, 'totalPedidosDia', 'totalPedidos', 'pedidos', 'quantidadePedidos'))) },
      { rotulo: 'Ticket medio', valor: brl(M.num(M.pick(r, 'ticketMedio', 'valorMedio'))) },
      { rotulo: 'Food cost medio', valor: `${M.num(M.pick(r, 'foodCostMedioPercentual')).toFixed(1)}%` }
    ];
  }
  readonly vendaData = (v: any) => M.str(M.pick(v, 'data', 'dia', 'dataVenda'));
  readonly vendaTotal = (v: any) => M.num(M.pick(v, 'faturamento', 'total', 'valor', 'totalVendas', 'receita'));
  readonly vendaPedidos = (v: any) => M.num(M.pick(v, 'pedidos', 'quantidadePedidos', 'totalPedidos'));
  readonly alertaNome = (a: any) => M.str(M.pick(a, 'ingredienteNome', 'nome', 'ingrediente.nome'), 'Ingrediente');
  readonly alertaSaldo = (a: any) => M.num(M.pick(a, 'saldoAtual', 'quantidadeAtual', 'saldo', 'quantidade'));
  readonly alertaMinimo = (a: any) => M.num(M.pick(a, 'estoqueMinimo', 'quantidadeMinima', 'minimo'));
  readonly alertaUnidade = (a: any) => M.str(M.pick(a, 'unidade', 'unidadeMedida'));

  ngOnInit(): void {
    this.api.dashboardResumo().subscribe({
      next: r => this.resumo = r,
      error: e => this.erro = M.errorMessage(e, 'Nao foi possivel carregar o dashboard.')
    });
    this.api.dashboardTopPratos(5, { dataInicio: this.dataInicio || undefined, dataFim: this.dataFim || undefined }).subscribe({
      next: top => {
        this.topPratos = top.slice(0, 5);
        this.topChart = {
          labels: this.topPratos.map(p => M.str(M.pick(p, 'nome', 'pratoNome', 'prato.nome'), 'Prato')),
          datasets: [{
            label: 'Quantidade vendida',
            data: this.topPratos.map(p => M.num(M.pick(p, 'quantidade', 'totalVendido', 'quantidadeVendida', 'pedidos'))),
            backgroundColor: '#e8590c'
          }]
        };
      },
      error: () => {}
    });
    this.api.dashboardAlertas().subscribe({
      next: a => this.alertas = a,
      error: () => this.api.estoqueAlertas().subscribe({ next: a => this.alertas = a, error: () => {} })
    });
    this.carregarVendas();
  }

  carregarVendas(): void {
    this.api.dashboardTopPratos(5, { dataInicio: this.dataInicio || undefined, dataFim: this.dataFim || undefined }).subscribe({ next: top => { this.topPratos = top.slice(0,5); this.topChart = { labels: this.topPratos.map(p => M.str(M.pick(p, 'nome', 'pratoNome', 'prato.nome'), 'Prato')), datasets: [{ label: 'Quantidade vendida', data: this.topPratos.map(p => M.num(M.pick(p, 'quantidade', 'totalVendido', 'quantidadeVendida', 'pedidos'))), backgroundColor: '#e8590c' }] }; }, error: () => {} });
    this.api.dashboardVendasPeriodo({
      dataInicio: this.dataInicio || undefined, dataFim: this.dataFim || undefined
    }).subscribe({
      next: resposta => {
        const vendas = Array.isArray(resposta) ? resposta : (resposta?.dias ?? []);
        this.vendas = vendas;
        this.vendasChart = {
          labels: vendas.map((v: any) => this.vendaData(v)),
          datasets: [{
            label: 'Vendas (R$)', data: vendas.map((v: any) => this.vendaTotal(v)),
            borderColor: '#e8590c', backgroundColor: 'rgba(232,89,12,.15)',
            fill: true, tension: 0.3
          }]
        };
      },
      error: () => {}
    });
  }
}
