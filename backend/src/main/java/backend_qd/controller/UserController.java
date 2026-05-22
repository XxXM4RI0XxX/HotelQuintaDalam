package backend_qd.controller;

import backend_qd.model.User;
import backend_qd.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // =======================
    // REGISTRAR USUARIO
    // =======================
    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody User user) {
        try {
            if (user.getUsername() == null || user.getUsername().isBlank()
                    || user.getPassword() == null || user.getPassword().isBlank()
                    || user.getMail() == null || user.getMail().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Faltan datos obligatorios para el registro"));
            }

            if (user.getRol() == null || user.getRol().isEmpty()) {
                user.setRol("ROLE_USER");
            }

            User userGuardado = service.guardar(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("user", userGuardado));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/register")
    public ResponseEntity<?> registerRequiresPost() {
        return ResponseEntity.status(405).body(Map.of("message", "Usa POST /api/users/register con un cuerpo JSON"));
    }

    // =======================
    // LOGIN
    // =======================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.username() == null || request.password() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username y password son obligatorios"));
        }

        return service.login(request.username(), request.password())
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(Map.of("user", user)))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "Usuario o contraseña incorrectos")));
    }

    @GetMapping("/login")
    public ResponseEntity<?> loginRequiresPost() {
        return ResponseEntity.status(405).body(Map.of("message", "Usa POST /api/users/login con username y password en JSON"));
    }

    // =======================
    // LISTAR USUARIOS (ADMIN y USER)
    // =======================
    @GetMapping
    public Map<String, List<User>> listar() {
        return Map.of("users", service.listar());
    }

    // =======================
    // OBTENER USUARIO POR ID
    // =======================
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(Map.of("user", user)))
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado")));
    }

    //Verificar existencia de usuarios
    @GetMapping("/exists")
    public Map<String, Boolean> exists(@RequestParam String username) {
        return Map.of("available", service.existsByUsername(username));
    }

    @GetMapping("/exists-email")
    public Map<String, Boolean> existsEmail(@RequestParam String email) {
        return Map.of("available", service.existsByMail(email));
    }

    // =======================
    // EDITAR USUARIO (ADMIN)
    // =======================
    @PutMapping("/{id}")
    public ResponseEntity<?> editar(@PathVariable Long id, @RequestBody User user) {
        try {
            User u = service.actualizar(id, user);
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // =======================
    // ELIMINAR USUARIO (ADMIN)
    // =======================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            service.eliminar(id);
            return ResponseEntity.ok(Map.of("message", "Usuario eliminado correctamente"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    public record LoginRequest(String username, String password) {
    }
}
