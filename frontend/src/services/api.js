const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:4000';
const TABLE = 'users';

const buildUserSelection = () => `user_id, username, name, last_name, mail, phone, promotions, rol`;

const fetchJson = async (path, options = {}) => {
    const response = await fetch(`${API_BASE_URL}${path}`, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
    });

    let payload;
    try {
        payload = await response.json();
    } catch {
        payload = null;
    }

    if (!response.ok) {
        throw new Error(payload?.error || response.statusText || 'Error en la consulta');
    }

    return payload;
};

const apiService = {
    // Verificación AJAX para username
    async verificarUsername(username) {
        if (!username || username.length < 3) return { available: false, message: 'Mínimo 3 caracteres' };

        const data = await fetchJson(`/api/users/exists?username=${encodeURIComponent(username)}`);

        return {
            available: data.available,
            message: !(data.available) ? 'Nombre de usuario disponible' : 'Nombre de usuario ya en uso'
        };
    },

    // Verificación AJAX para email
    async verificarEmail(email) {
        if (!email || !email.includes('@')) return { available: false, message: 'Correo inválido' };

        const data = await fetchJson(`/api/users/exists-email?email=${encodeURIComponent(email)}`);

        return {
            available: data.available,
            message: !(data.available) ? 'Correo disponible' : 'Correo ya registrado'
        };
    },

    async registrarUsuario(userData) {
        const response = await fetchJson('/api/users/register', {
            method: 'POST',
            body: JSON.stringify(userData),
        });

        return response.user;
    },

    async loginUsuario({ username, password }) {
        const response = await fetchJson('/api/users/login', {
            method: 'POST',
            body: JSON.stringify({ username, password }),
        });

        return response.user;
    },

    async getUsuarioPorId(user_id) {
        const response = await fetchJson(`/api/users/${user_id}`);
        return response.user;
    },

    async actualizarUsuario(user_id, fields) {
        const response = await fetchJson(`/api/users/${user_id}`, {
            method: 'PUT',
            body: JSON.stringify(fields),
        });

        return response.user;
    },

    async listarUsuarios() {
        const response = await fetchJson('/api/users');
        return response.users;
    },

    async eliminarUsuario(user_id) {
        await fetchJson(`/api/users/${user_id}`, {
            method: 'DELETE',
        });

        return true;
    },
};

export default apiService;
