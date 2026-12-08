# Build Angular + nginx com fallback de SPA.
#
# URL da API configuravel em BUILD (embutida no bundle):
#   docker build --build-arg API_URL=https://api.exemplo.com .
#   docker build --build-arg API_URL= .   # vazio: usa proxy /api do nginx
# Padrao vazio: usa o proxy /api do nginx, funcionando em localhost e na rede local.
FROM node:20-alpine AS build
WORKDIR /app
ARG API_URL=
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN sed -i "s|apiUrl: '[^']*'|apiUrl: '${API_URL}'|" src/environments/environment.prod.ts \
 && npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/dark-kitchen-frontend/browser /usr/share/nginx/html
EXPOSE 80
