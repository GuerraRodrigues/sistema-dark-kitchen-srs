import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { Page, toArray, toPage } from './models';

export type Params = Record<string, string | number | boolean | null | undefined>;

/**
 * Acesso ao backend. Base: environment.apiUrl (ex.: http://localhost:8080).
 * Metodos genericos + atalhos por dominio; respostas paginadas sao
 * normalizadas com toPage()/toArray() (ver models.ts).
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private base = environment.apiUrl.replace(/\/$/, '');

  constructor(private http: HttpClient) {}

  private url(path: string): string {
    return `${this.base}${path.startsWith('/') ? path : '/' + path}`;
  }
  private params(p?: Params): HttpParams {
    let hp = new HttpParams();
    for (const [k, v] of Object.entries(p ?? {})) {
      if (v !== null && v !== undefined && v !== '') hp = hp.set(k, String(v));
    }
    return hp;
  }

  get<T = any>(path: string, params?: Params): Observable<T> {
    return this.http.get<T>(this.url(path), { params: this.params(params) });
  }
  post<T = any>(path: string, body: any): Observable<T> { return this.http.post<T>(this.url(path), body); }
  put<T = any>(path: string, body: any): Observable<T> { return this.http.put<T>(this.url(path), body); }
  patch<T = any>(path: string, body: any): Observable<T> { return this.http.patch<T>(this.url(path), body); }
  delete<T = any>(path: string): Observable<T> { return this.http.delete<T>(this.url(path)); }

  getPage(path: string, params?: Params): Observable<Page> {
    return this.get(path, params).pipe(map(r => toPage(r)));
  }
  getList(path: string, params?: Params): Observable<any[]> {
    return this.get(path, params).pipe(map(r => toArray(r)));
  }

  /* Cardapio (publico) */
  cardapio(page = 0, size = 12, categoriaId?: number | null): Observable<Page> {
    return this.getPage('/api/cardapio', { page, size, categoriaId: categoriaId ?? undefined });
  }
  categoriasCardapio(): Observable<any[]> { return this.getList('/api/cardapio/categorias'); }
  pratoCardapio(id: number | string): Observable<any> { return this.get(`/api/cardapio/${id}`); }

  /* Pedidos do cliente */
  criarPedido(body: any): Observable<any> { return this.post('/api/pedidos', body); }
  meusPedidos(page = 0, size = 10): Observable<Page> {
    return this.getPage('/api/pedidos/meus', { page, size });
  }
  pedido(id: number | string): Observable<any> { return this.get(`/api/pedidos/${id}`); }
  pedidoStatus(id: number | string): Observable<any> { return this.get(`/api/pedidos/${id}/status`); }
  cancelarPedido(id: number | string, motivo: string): Observable<any> {
    return this.patch(`/api/pedidos/${id}/cancelar`, { motivo });
  }

  /* Admin: pedidos */
  adminPedidos(params: Params): Observable<Page> { return this.getPage('/api/admin/pedidos', params); }
  adminPedido(id: number | string): Observable<any> { return this.get(`/api/admin/pedidos/${id}`); }
  adminPedidoStatus(id: number | string, status: string): Observable<any> {
    return this.patch(`/api/admin/pedidos/${id}/status`, { status });
  }
  adminCancelarPedido(id: number | string, motivo: string): Observable<any> {
    return this.patch(`/api/admin/pedidos/${id}/cancelar`, { motivo });
  }

  /* Admin: CRUD paginado generico
     recurso: categorias | pratos | ingredientes | fornecedores | compras | usuarios */
  adminList(recurso: string, params?: Params): Observable<Page> {
    return this.getPage(`/api/admin/${recurso}`, params);
  }
  adminGet(recurso: string, id: number | string): Observable<any> {
    return this.get(`/api/admin/${recurso}/${id}`);
  }
  adminCreate(recurso: string, body: any): Observable<any> { return this.post(`/api/admin/${recurso}`, body); }
  adminUpdate(recurso: string, id: number | string, body: any): Observable<any> {
    return this.put(`/api/admin/${recurso}/${id}`, body);
  }
  adminDelete(recurso: string, id: number | string): Observable<any> {
    return this.delete(`/api/admin/${recurso}/${id}`);
  }

  /* Admin: pratos / ficha tecnica */
  pratoCusto(id: number | string): Observable<any> { return this.get(`/api/admin/pratos/${id}/custo`); }
  ficha(id: number | string): Observable<any> { return this.get(`/api/admin/pratos/${id}/ficha`); }
  criarFicha(id: number | string, body: any): Observable<any> {
    return this.post(`/api/admin/pratos/${id}/ficha`, body);
  }
  atualizarFicha(id: number | string, body: any): Observable<any> {
    return this.put(`/api/admin/pratos/${id}/ficha`, body);
  }

  uploadFotoPrato(id: number | string, arquivo: File): Observable<any> {
    const form = new FormData();
    form.append('arquivo', arquivo);
    return this.http.post(this.url(`/api/admin/pratos/${id}/foto`), form);
  }

  /* Admin: estoque */
  estoqueSaldo(params?: Params): Observable<any[]> { return this.getList('/api/admin/estoque/saldo', params); }
  estoqueAlertas(): Observable<any[]> { return this.getList('/api/admin/estoque/alertas'); }
  estoqueMovimentacoes(params?: Params): Observable<Page> {
    return this.getPage('/api/admin/estoque/movimentacoes', params);
  }
  estoqueMovimentar(body: any): Observable<any> { return this.post('/api/admin/estoque/movimentacao', body); }

  /* Admin: fornecedores */
  fornecedorProdutos(id: number | string): Observable<any[]> {
    return this.getList(`/api/admin/fornecedores/${id}/produtos`);
  }
  fornecedorProdutoCreate(id: number | string, body: any): Observable<any> {
    return this.post(`/api/admin/fornecedores/${id}/produtos`, body);
  }
  fornecedorProdutoUpdate(id: number | string, produtoId: number | string, body: any): Observable<any> {
    return this.put(`/api/admin/fornecedores/${id}/produtos/${produtoId}`, body);
  }
  fornecedorProdutoDelete(id: number | string, produtoId: number | string): Observable<any> {
    return this.delete(`/api/admin/fornecedores/${id}/produtos/${produtoId}`);
  }
  cotacao(ingredienteId: number | string): Observable<any[]> {
    return this.getList(`/api/admin/cotacao/${ingredienteId}`);
  }
  historicoPrecos(fornecedorId: number | string, ingredienteId?: number | string): Observable<any[]> {
    return this.getList(`/api/admin/fornecedores/${fornecedorId}/historico-precos`,
      { ingredienteId: ingredienteId ?? undefined });
  }

  /* Admin: compras */
  receberCompra(id: number | string, body: any = {}): Observable<any> {
    return this.post(`/api/admin/compras/${id}/receber`, body);
  }

  /* Admin: dashboard */
  dashboardResumo(): Observable<any> { return this.get('/api/admin/dashboard/resumo'); }
  dashboardTopPratos(limite = 5, params?: Params): Observable<any[]> {
    return this.getList('/api/admin/dashboard/top-pratos', { limite, ...params });
  }
  dashboardVendasPeriodo(params?: Params): Observable<any> {
    return this.get('/api/admin/dashboard/vendas-periodo', params);
  }
  dashboardAlertas(): Observable<any[]> { return this.getList('/api/admin/dashboard/alertas'); }
}
