# React + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the ESLint configuration

If you are developing a production application, we recommend using TypeScript with type-aware lint rules enabled. Check out the [TS template](https://github.com/vitejs/vite/tree/main/packages/create-vite/template-react-ts) for information on how to integrate TypeScript and [`typescript-eslint`](https://typescript-eslint.io) in your project.

## Backend local con PostgreSQL

Este proyecto ahora usa un backend local de Node/Express para consultas de usuarios en PostgreSQL, en lugar de Supabase.

Pasos rápidos:

1. Copia `.env.example` a `.env`.
2. Ajusta `DATABASE_URL` a tu conexión local de PostgreSQL.
3. Ejecuta `npm run server` para arrancar el backend.
4. En otra terminal, ejecuta `npm run dev` para levantar Vite.

La tabla de usuarios se crea con el script `db/schema.sql`.
