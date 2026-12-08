/**
 * Ambiente de producao.
 *
 * A URL da API e configuravel em BUILD (nao em runtime, pois o Angular
 * embute este valor no bundle):
 *   docker build --build-arg API_URL=https://api.exemplo.com .
 * O Dockerfile substitui o valor abaixo antes do `ng build`.
 *
 * - API_URL=http://localhost:8080 (padrao): o navegador chama o backend direto.
 * - API_URL= (vazio): chamadas relativas /api/... , servidas pelo proxy
 *   reverso do nginx (ver nginx.conf, location /api/ -> backend:8080),
 *   util no docker compose sem expor a porta do backend ao navegador.
 */
export const environment = {
  production: true,
  apiUrl: 'http://localhost:8080'
};
