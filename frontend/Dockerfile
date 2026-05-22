# Dockerfile para el proyecto Hotel-Quinta-PW
# Este contenedor arranca el backend Express y el frontend Vite en modo desarrollo.

FROM node:20-alpine

WORKDIR /app

# Copiar dependencias primero para aprovechar la cache
COPY package*.json ./
RUN npm install

# Copiar el resto de la aplicación
COPY . ./

# Variables que ayudan en el contenedor
ENV NODE_ENV=development
ENV VITE_API_BASE_URL=http://localhost:4000

EXPOSE 4000 5173

# Ejecuta backend + frontend en el mismo contenedor
CMD ["sh", "-c", "npm run server & npm run dev -- --host 0.0.0.0"]
