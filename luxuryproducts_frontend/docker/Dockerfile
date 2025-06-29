FROM node:18 AS build
WORKDIR /app
COPY ../ .
RUN npm install
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist/sound-zone-webshop/browser /usr/share/nginx/html
COPY docker/nginx.conf /etc/nginx/nginx.conf