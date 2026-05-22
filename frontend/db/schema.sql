-- Esquema para la tabla de usuarios usada por el backend local
CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    mail TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    phone TEXT,
    promotions BOOLEAN DEFAULT FALSE,
    rol TEXT NOT NULL DEFAULT 'ROLE_USER'
);