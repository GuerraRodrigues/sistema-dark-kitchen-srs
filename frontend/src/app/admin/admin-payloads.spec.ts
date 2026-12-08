import { CONFIGS, montarBody } from './admin-crud.component';
import { transicoesPermitidas } from './admin-orders.component';

describe('payloads do CRUD admin (nomes dos DTOs do backend)', () => {
  it('novo prato envia precoVenda/tempoPreparoMin/status, sem campos desconhecidos', () => {
    const body = montarBody(CONFIGS['pratos'].campos, {
      nome: 'Prato Teste', descricao: 'desc', precoVenda: '25.90', fotoUrl: '',
      categoriaId: 3, tempoPreparoMin: '20', ativo: false
    });
    expect(body).toEqual({
      nome: 'Prato Teste', descricao: 'desc', precoVenda: 25.9,
      categoriaId: 3, tempoPreparoMin: 20, status: 'INATIVO'
    });
  });

  it('ingrediente envia unidadePadrao e status', () => {
    const body = montarBody(CONFIGS['ingredientes'].campos, {
      nome: 'Farinha', unidadePadrao: 'KG', custoUnitario: 5, estoqueMinimo: 2, ativo: true
    });
    expect(body).toEqual({
      nome: 'Farinha', unidadePadrao: 'KG', custoUnitario: 5, estoqueMinimo: 2, status: 'ATIVO'
    });
  });

  it('fornecedor envia razaoSocial/categoriasProdutos e status', () => {
    const body = montarBody(CONFIGS['fornecedores'].campos, {
      razaoSocial: 'Distribuidora', cnpj: '11.222.333/0001-81', email: '', telefone: '',
      categoriasProdutos: 'secos', ativo: true
    });
    expect(body).toEqual({
      razaoSocial: 'Distribuidora', cnpj: '11.222.333/0001-81',
      categoriasProdutos: 'secos', status: 'ATIVO'
    });
  });
});

describe('transicoes de status oferecidas na UI de pedidos', () => {
  it('cozinheiro so avanca CONFIRMADO->EM_PREPARO->PRONTO', () => {
    expect(transicoesPermitidas('COZINHEIRO', 'RECEBIDO')).toEqual([]);
    expect(transicoesPermitidas('COZINHEIRO', 'CONFIRMADO')).toEqual(['EM_PREPARO']);
    expect(transicoesPermitidas('COZINHEIRO', 'EM_PREPARO')).toEqual(['PRONTO']);
    expect(transicoesPermitidas('COZINHEIRO', 'PRONTO')).toEqual([]);
  });

  it('admin/gerente avancam um passo por vez', () => {
    expect(transicoesPermitidas('ADMIN', 'RECEBIDO')).toEqual(['CONFIRMADO']);
    expect(transicoesPermitidas('GERENTE', 'PRONTO')).toEqual(['SAIU_ENTREGA']);
    expect(transicoesPermitidas('ADMIN', 'FINALIZADO')).toEqual([]);
    expect(transicoesPermitidas('ADMIN', 'CANCELADO')).toEqual([]);
    expect(transicoesPermitidas('CLIENTE', 'RECEBIDO')).toEqual([]);
  });
});

import { resolverFotoUrl } from '../core/models';

describe('URL da foto do prato', () => {
  it('resolve caminho da foto enviada contra a base da API', () => {
    expect(resolverFotoUrl('/api/cardapio/7/foto?v=1', 'https://api.exemplo.com'))
      .toBe('https://api.exemplo.com/api/cardapio/7/foto?v=1');
    expect(resolverFotoUrl('/api/cardapio/7/foto?v=1', ''))
      .toBe('/api/cardapio/7/foto?v=1');
  });

  it('mantem URL externa e vazio como estao', () => {
    expect(resolverFotoUrl('https://cdn.exemplo.com/foto.jpg', 'https://api.exemplo.com'))
      .toBe('https://cdn.exemplo.com/foto.jpg');
    expect(resolverFotoUrl('', 'https://api.exemplo.com')).toBe('');
  });
});
