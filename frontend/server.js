import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import pg from 'pg';
import { createHash } from 'crypto';

dotenv.config();

const { Pool } = pg;
const pool = new Pool({ connectionString: process.env.DATABASE_URL });

const app = express();
app.use(cors());
app.use(express.json());

const USER_FIELDS = 'user_id, username, name, last_name, mail, phone, promotions, rol';

const hashPassword = (password) => createHash('sha256').update(password).digest('hex');

const query = async (text, params) => {
    const client = await pool.connect();
    try {
        return await client.query(text, params);
    } finally {
        client.release();
    }
};

app.get('/api/users/exists', async (req, res) => {
    try {
        const { username } = req.query;
        if (!username) return res.status(400).json({ error: 'El nombre de usuario es requerido' });

        const { rows } = await query('SELECT 1 FROM users WHERE username = $1 LIMIT 1', [username]);
        return res.json({ available: rows.length === 0 });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.get('/api/users/exists-email', async (req, res) => {
    try {
        const { email } = req.query;
        if (!email) return res.status(400).json({ error: 'El correo es requerido' });

        const { rows } = await query('SELECT 1 FROM users WHERE mail = $1 LIMIT 1', [email]);
        return res.json({ available: rows.length === 0 });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.post('/api/users/register', async (req, res) => {
    try {
        const { username, name, last_name, mail, password, phone, promotions = false, rol = 'ROLE_USER' } = req.body;

        if (!username || !name || !last_name || !mail || !password) {
            return res.status(400).json({ error: 'Faltan datos obligatorios para el registro' });
        }

        const { rows: existingUsername } = await query('SELECT 1 FROM users WHERE username = $1 LIMIT 1', [username]);
        if (existingUsername.length > 0) {
            return res.status(409).json({ error: 'El nombre de usuario ya está en uso' });
        }

        const { rows: existingEmail } = await query('SELECT 1 FROM users WHERE mail = $1 LIMIT 1', [mail]);
        if (existingEmail.length > 0) {
            return res.status(409).json({ error: 'El correo ya está registrado' });
        }

        const hashedPassword = hashPassword(password);
        const { rows } = await query(
            `INSERT INTO users (username, name, last_name, mail, password, phone, promotions, rol)
        VALUES ($1, $2, $3, $4, $5, $6, $7, $8)
        RETURNING ${USER_FIELDS}`,
            [username, name, last_name, mail, hashedPassword, phone || null, promotions, rol]
        );

        return res.status(201).json({ user: rows[0] });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.post('/api/users/login', async (req, res) => {
    try {
        const { username, password } = req.body;
        if (!username || !password) {
            return res.status(400).json({ error: 'Nombre de usuario y contraseña son requeridos' });
        }

        const hashedPassword = hashPassword(password);
        const { rows } = await query(
            `SELECT ${USER_FIELDS} FROM users WHERE username = $1 AND password = $2 LIMIT 1`,
            [username, hashedPassword]
        );

        if (rows.length === 0) {
            return res.status(401).json({ error: 'Usuario o contraseña incorrectos' });
        }

        return res.json({ user: rows[0] });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.get('/api/users/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const { rows } = await query(`SELECT ${USER_FIELDS} FROM users WHERE user_id = $1`, [id]);
        if (rows.length === 0) return res.status(404).json({ error: 'Usuario no encontrado' });
        return res.json({ user: rows[0] });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.put('/api/users/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const allowedFields = ['username', 'name', 'last_name', 'mail', 'password', 'phone', 'promotions'];
        const updates = [];
        const values = [];

        allowedFields.forEach((field) => {
            if (Object.prototype.hasOwnProperty.call(req.body, field)) {
                if (field === 'password' && req.body.password) {
                    values.push(hashPassword(req.body.password));
                    updates.push('password = $' + values.length);
                } else if (field !== 'password') {
                    values.push(req.body[field]);
                    updates.push(`${field} = $${values.length}`);
                }
            }
        });

        if (updates.length === 0) {
            return res.status(400).json({ error: 'No se enviaron campos válidos para actualizar' });
        }

        values.push(id);
        const { rows } = await query(
            `UPDATE users SET ${updates.join(', ')} WHERE user_id = $${values.length} RETURNING ${USER_FIELDS}`,
            values
        );

        if (rows.length === 0) return res.status(404).json({ error: 'Usuario no encontrado' });
        return res.json({ user: rows[0] });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.get('/api/users', async (req, res) => {
    try {
        const { rows } = await query(`SELECT ${USER_FIELDS} FROM users ORDER BY user_id ASC`);
        return res.json({ users: rows });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

app.delete('/api/users/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const result = await query('DELETE FROM users WHERE user_id = $1', [id]);
        if (result.rowCount === 0) return res.status(404).json({ error: 'Usuario no encontrado' });
        return res.json({ success: true });
    } catch (error) {
        return res.status(500).json({ error: error.message });
    }
});

const port = process.env.PORT || 4000;
app.listen(port, () => {
    console.log(`Backend de PostgreSQL local corriendo en http://localhost:${port}`);
});
