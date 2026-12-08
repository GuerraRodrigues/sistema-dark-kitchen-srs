/**
 * Ambiente de desenvolvimento.
 * apiUrl = base do backend (sem /api no final); os servicos montam `${apiUrl}/api/...`.
 * Ex.: http://localhost:8080 -> GET http://localhost:8080/api/cardapio
 */
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080'
};
