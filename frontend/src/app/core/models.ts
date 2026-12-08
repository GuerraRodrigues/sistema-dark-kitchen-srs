/**
 * Modelos e helpers defensivos.
 * Os DTOs do backend usam nomes em portugues, mas variacoes sao provaveis
 * (ex.: preco/precoVenda/valor, fotoUrl/imagemUrl). Por isso as telas leem
 * os campos atraves destes helpers em vez de assumir um unico nome.
 */
import { environment } from '../../environments/environment';

export type Perfil = 'ADMIN' | 'GERENTE' | 'COZINHEIRO' | 'CLIENTE' | string;

export interface Usuario { id?: number; nome?: string; email?: string; perfil?: Perfil; [k: string]: any; }
export interface AuthResponse { token: string; usuario: Usuario; }
export interface Page<T = any> { content: T[]; totalElements: number; totalPages: number; number: number; size: number; }
export interface CartItem {
  pratoId: number; nome: string; preco: number; fotoUrl?: string;
  quantidade: number; observacoes?: string;
}

export const STATUS_PEDIDO = [
  'RECEBIDO', 'CONFIRMADO', 'EM_PREPARO', 'PRONTO', 'SAIU_ENTREGA', 'FINALIZADO', 'CANCELADO'
] as const;

export const STATUS_LABEL: Record<string, string> = {
  RECEBIDO: 'Recebido', CONFIRMADO: 'Confirmado', EM_PREPARO: 'Em preparo',
  PRONTO: 'Pronto', SAIU_ENTREGA: 'Saiu para entrega', FINALIZADO: 'Finalizado',
  CANCELADO: 'Cancelado', ENTREGUE: 'Entregue', PENDENTE: 'Pendente',
  ATIVO: 'Ativo', INATIVO: 'Inativo', RASCUNHO: 'Rascunho', ENVIADO: 'Enviado',
  PAGO: 'Pago', ABERTO: 'Aberto'
};

export function statusLabel(s: any): string {
  const k = String(s ?? '').toUpperCase();
  return STATUS_LABEL[k] ?? (k ? k.replace(/_/g, ' ') : '-');
}

/** Primeiro valor presente entre os nomes candidatos (aceita caminho com ponto). */
export function pick(obj: any, ...names: string[]): any {
  if (!obj || typeof obj !== 'object') return undefined;
  for (const n of names) {
    let v: any = obj;
    for (const part of n.split('.')) v = v?.[part];
    if (v !== undefined && v !== null && v !== '') return v;
  }
  return undefined;
}

export function num(v: any, fallback = 0): number {
  const n = typeof v === 'string' ? Number(v.replace(',', '.')) : Number(v);
  return Number.isFinite(n) ? n : fallback;
}

export function str(v: any, fallback = ''): string {
  return v === undefined || v === null ? fallback : String(v);
}

/** Normaliza respostas paginadas (Spring Page) ou listas simples. */
export function toPage<T = any>(resp: any): Page<T> {
  if (Array.isArray(resp)) {
    return { content: resp, totalElements: resp.length, totalPages: 1, number: 0, size: resp.length };
  }
  const content = resp?.content ?? resp?.itens ?? resp?.items ?? resp?.dados ?? [];
  const list = Array.isArray(content) ? content : [];
  return {
    content: list,
    totalElements: num(pick(resp, 'totalElements', 'total', 'totalRegistros'), list.length),
    totalPages: Math.max(1, num(pick(resp, 'totalPages', 'paginas'), 1)),
    number: num(pick(resp, 'number', 'pagina', 'page'), 0),
    size: num(pick(resp, 'size', 'tamanho'), list.length)
  };
}

export function toArray(resp: any): any[] {
  if (Array.isArray(resp)) return resp;
  return toPage(resp).content;
}

/* ---------- Leitores de DTO (nomes alternativos) ---------- */
export const dishId = (p: any) => num(pick(p, 'id', 'pratoId'));
export const dishName = (p: any) => str(pick(p, 'nome', 'titulo', 'descricaoCurta'), 'Prato');
export const dishDesc = (p: any) => str(pick(p, 'descricao', 'detalhes'));
export const dishPrice = (p: any) => num(pick(p, 'preco', 'precoVenda', 'valor', 'precoUnitario'));
/** Foto enviada pelo painel vem como caminho relativo (/api/...): resolve
 *  contra a base da API (outro dominio no Render; vazio = proxy do nginx). */
export function resolverFotoUrl(url: string, apiUrl: string = environment.apiUrl): string {
  if (!url) return '';
  if (url.startsWith('/api/')) return apiUrl.replace(/\/$/, '') + url;
  return url;
}
export const dishPhoto = (p: any) =>
  resolverFotoUrl(str(pick(p, 'fotoUrl', 'imagemUrl', 'foto', 'imagem', 'urlFoto')));
export const dishCategoryId = (p: any) => pick(p, 'categoriaId', 'categoria.id');
export const dishCategoryName = (p: any) => str(pick(p, 'categoriaNome', 'categoria.nome', 'categoria'));
export const dishTime = (p: any) => pick(p, 'tempoPreparoMinutos', 'tempoPreparo', 'tempoMedioPreparo');
export const dishActive = (p: any): boolean => {
  const v = pick(p, 'ativo', 'disponivel', 'status');
  if (typeof v === 'boolean') return v;
  if (typeof v === 'string') return !['INATIVO', 'INDISPONIVEL', 'CANCELADO'].includes(v.toUpperCase());
  return true;
};

export const orderId = (p: any) => pick(p, 'id', 'pedidoId');
export const orderStatus = (p: any) => str(pick(p, 'status', 'situacao'), 'RECEBIDO').toUpperCase();
export const orderTotal = (p: any) => num(pick(p, 'total', 'valorTotal', 'valor', 'subtotal'));
export const orderDate = (p: any) => pick(p, 'criadoEm', 'dataPedido', 'dataCriacao', 'createdAt', 'data');
export const orderItems = (p: any): any[] => toArray(pick(p, 'itens', 'items') ?? []);
export const itemName = (i: any) => str(pick(i, 'pratoNome', 'nome', 'prato.nome', 'descricao'), 'Item');
export const itemQty = (i: any) => num(pick(i, 'quantidade', 'qtd'), 1);
export const itemPrice = (i: any) => num(pick(i, 'precoUnitario', 'preco', 'valorUnitario', 'valor'));
export const itemSubtotal = (i: any) => num(pick(i, 'subtotal', 'valorTotal', 'total'), itemQty(i) * itemPrice(i));

export function orderAddress(p: any): string {
  const e = pick(p, 'enderecoEntrega', 'endereco');
  if (!e) return '';
  if (typeof e === 'string') return e;
  return [pick(e, 'logradouro', 'rua'), pick(e, 'numero'), pick(e, 'bairro'),
          pick(e, 'cidade'), pick(e, 'cep')].filter(Boolean).join(', ');
}

export function errorMessage(err: any, fallback = 'Algo deu errado. Tente novamente.'): string {
  const body = err?.error;
  if (typeof body === 'string' && body.trim()) return body;
  return str(pick(body, 'mensagem', 'message', 'erro', 'detail', 'titulo'), fallback);
}

export function normalizePerfil(p: any): string {
  const v = str(p).toUpperCase().replace(/^ROLE_/, '');
  if (['ADMINISTRADOR', 'ADMIN'].includes(v)) return 'ADMIN';
  if (['GERENTE', 'MANAGER'].includes(v)) return 'GERENTE';
  if (['COZINHEIRO', 'COZINHA', 'CHEF'].includes(v)) return 'COZINHEIRO';
  return v || 'CLIENTE';
}
