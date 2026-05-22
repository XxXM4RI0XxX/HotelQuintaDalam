package backend_qd.service;

import backend_qd.model.User;
import backend_qd.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // =======================
    // CREAR USUARIO
    // =======================
    public User guardar(User user) throws Exception {
        if (repository.existsByUsername(user.getUsername())) {
            throw new Exception("El nombre de usuario ya está en uso");
        }
        if (repository.existsByMail(user.getMail())) {
            throw new Exception("El correo ya está registrado");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRol() == null || user.getRol().isEmpty()) {
            user.setRol("ROLE_USER");
        }
        return repository.save(user);
    }

    // =======================
    // LISTAR USUARIOS
    // =======================
    public List<User> listar() {
        return repository.findAll();
    }

    //Verificar existencia de usuario
    public boolean existsByUsername(String username) {
        return repository.existsByUsername(username);
    }

    public boolean existsByMail(String mail) {
        return repository.existsByMail(mail);
    }

    public Optional<User> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Optional<User> login(String username, String password) {
        return repository.findByUsername(username)
                .filter(user -> passwordMatches(user, password));
    }

    private boolean passwordMatches(User user, String password) {
        String storedPassword = user.getPassword();

        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(password, storedPassword);
        }

        boolean legacyPasswordMatches = storedPassword.equals(password);
        if (legacyPasswordMatches) {
            user.setPassword(passwordEncoder.encode(password));
            repository.save(user);
        }
        return legacyPasswordMatches;
    }

    // =======================
    // ACTUALIZAR USUARIO
    // =======================
    public User actualizar(Long id, User userActualizado) throws Exception {
        Optional<User> optional = repository.findById(id);
        if (!optional.isPresent()) {
            throw new Exception("User no encontrado");
        }

        User user = optional.get();
        if (userActualizado.getUsername() != null && !userActualizado.getUsername().isEmpty()) {
            user.setUsername(userActualizado.getUsername());
        }
        if (userActualizado.getName() != null && !userActualizado.getName().isEmpty()) {
            user.setName(userActualizado.getName());
        }
        if (userActualizado.getLastName() != null && !userActualizado.getLastName().isEmpty()) {
            user.setLastName(userActualizado.getLastName());
        }
        if (userActualizado.getMail() != null && !userActualizado.getMail().isEmpty()) {
            user.setMail(userActualizado.getMail());
        }
        if (userActualizado.getPhone() != null && !userActualizado.getPhone().isEmpty()) {
            user.setPhone(userActualizado.getPhone());
        }
        user.setPromotions(userActualizado.isPromotions());
        if (userActualizado.getPassword() != null && !userActualizado.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userActualizado.getPassword()));
        }
        if (userActualizado.getRol() != null && !userActualizado.getRol().isEmpty()) {
            user.setRol(userActualizado.getRol());
        }
        return repository.save(user);
    }

    // =======================
    // ELIMINAR USUARIO
    // =======================
    public void eliminar(Long id) throws Exception {
        if (!repository.existsById(id)) {
            throw new Exception("User no encontrado");
        }
        repository.deleteById(id);
    }

    // =======================
    // VERIFICAR EXISTENCIA
    // =======================
    public boolean existeUser(String username) {
        return repository.existsByUsername(username);
    }

}
