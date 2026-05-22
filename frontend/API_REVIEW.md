# API Review - Hotel Quinta PW

Este documento recoge las configuraciones y líneas relevantes del backend local y del frontend que consume la API.

## 1. Backend local (server.js)

Ruta del archivo: `server.js`

- Usa `express`, `cors`, `dotenv`, `pg` y `crypto`.
- Conexión PostgreSQL: `process.env.DATABASE_URL`
- Endpoints expuestos:
  - `GET /api/users/exists?username=...`
  - `GET /api/users/exists-email?email=...`
  - `POST /api/users/register`
  - `POST /api/users/login`
  - `GET /api/users/:id`
  - `PUT /api/users/:id`
  - `GET /api/users`
  - `DELETE /api/users/:id`

Lógica importante:

- `hashPassword` usa SHA-256.
- El registro revisa duplicados por `username` y `mail`.
- El login compara usuario + contraseña hasheada.
- `UPDATE` solo modifica los campos permitidos: `username`, `name`, `last_name`, `mail`, `password`, `phone`, `promotions`.

Puerto de escucha:

- `const port = process.env.PORT || 4000;`
- Salida de consola: `Backend de PostgreSQL local corriendo en http://localhost:${port}`

## 2. Frontend API client (src/services/api.js)

Ruta del archivo: `src/services/api.js`

- URL base usada en frontend:
  - `const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';`
- Endpoint consumidos:
  - `/api/users/exists`
  - `/api/users/exists-email`
  - `/api/users/register`
  - `/api/users/login`
  - `/api/users/:id`
  - `/api/users`
  - `/api/users/:id` (DELETE)

Función de transporte:

- `fetchJson(path, options = {})`
- Siempre envía `Content-Type: application/json`
- Parseo de JSON, y error si `response.ok` es falso

Rutas notables:

- `verificarUsername(username)` -> `GET /api/users/exists?username=...`
- `verificarEmail(email)` -> `GET /api/users/exists-email?email=...`
- `registrarUsuario(userData)` -> `POST /api/users/register`
- `loginUsuario({ username, password })` -> `POST /api/users/login`
- `getUsuarioPorId(user_id)` -> `GET /api/users/:id`
- `actualizarUsuario(user_id, fields)` -> `PUT /api/users/:id`
- `listarUsuarios()` -> `GET /api/users`
- `eliminarUsuario(user_id)` -> `DELETE /api/users/:id`

## 3. Configuración de proyecto (package.json)

Ruta del archivo: `package.json`

- Script para backend local:
  - `"server": "node server.js"`
- Dependencias principales relacionadas con API/backend:
  - `express`
  - `cors`
  - `dotenv`
  - `pg`

## 4. Variables de entorno actuales (.env)

Ruta del archivo: `.env`

Contenido actual:

```env
# Configura aquí tu base de datos PostgreSQL local
DATABASE_URL=postgresql://postgres:qwerty@localhost:5432/hotel_quinta

# URL del backend local desde el frontend
VITE_API_BASE_URL=http://localhost:8080
```

## 5. Discrepancias importantes detectadas

1. `API_BASE_URL` por defecto en `src/services/api.js` es `http://localhost:8080`, pero el backend local arranca en `4000` si no se define `PORT`.
   - Esto puede causar fallos si la variable `VITE_API_BASE_URL` no está definida o si el backend realmente se ejecuta en `http://localhost:4000`.

2. `.env` actual apunta a `VITE_API_BASE_URL=http://localhost:8080`, lo cual no coincide con el puerto predeterminado del backend local (`4000`).
   - Si el backend se ejecuta con `npm run server` y no se establece `PORT`, la API quedará en `http://localhost:4000`.

3. El script `package.json` no expone `PORT` ni documentación de `dotenv` en el `README` para el backend local.

## 6. Recomendaciones para el encargado de API

- Revisar y unificar el puerto usado por el backend y el frontend.
  - O bien cambiar `src/services/api.js` a `http://localhost:4000` por defecto,
  - o bien ejecutar el backend en `PORT=8080` si el frontend depende de ese valor.
- Confirmar que la tabla `users` en PostgreSQL tiene las columnas requeridas: `user_id`, `username`, `name`, `last_name`, `mail`, `password`, `phone`, `promotions`, `rol`.
- Verificar que el esquema SQL y la base real estén sincronizados.
- Considerar agregar validación en `server.js` para el formato `mail` y la longitud mínima de `password` si se desea.

## 7. Archivos relevantes

- `server.js`
- `src/services/api.js`
- `package.json`
- `.env`
- `db/schema.sql`
