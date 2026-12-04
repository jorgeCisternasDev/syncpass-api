package cl.duoc.syncpass.config;

import cl.duoc.syncpass.auth.model.Usuario;
import cl.duoc.syncpass.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

/**
 * Siembra los usuarios de demostracion cuando el modo es local.
 *
 * La app Android muestra las credenciales @syncpass.demo; el panel y la
 * documentacion usan @syncpass.cl. Se crean ambos juegos para que las dos
 * vitrinas funcionen sobre la misma base, sin duplicar si ya existen.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.auth.mode:local}")
    private String authMode;

    @Override
    public void run(String... args) {
        if (!"local".equalsIgnoreCase(authMode)) {
            return;
        }

        // Credenciales que muestra la app Android.
        crearSiNoExiste("coordinador@syncpass.demo", "demo1234", "Camila Rojas", Set.of("Coordinador"));
        crearSiNoExiste("monitor@syncpass.demo", "demo1234", "Diego Fuentes", Set.of("Monitor"));
        crearSiNoExiste("vecino@syncpass.demo", "demo1234", "Valentina Soto", Set.of("Asistente"));

        // Compatibilidad con el panel y la documentacion existente.
        crearSiNoExiste("coordinador@syncpass.cl", "Coord.2026", "Camila Rojas", Set.of("Coordinador"));
        crearSiNoExiste("monitor@syncpass.cl", "Monitor.2026", "Diego Fuentes", Set.of("Monitor"));
        crearSiNoExiste("asistente@syncpass.cl", "Asist.2026", "Valentina Soto", Set.of("Asistente"));
    }

    private void crearSiNoExiste(String email, String password, String nombre, Set<String> roles) {
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .id(UUID.randomUUID().toString())
                .email(email)
                .nombre(nombre)
                .passwordHash(passwordEncoder.encode(password))
                .roles(roles)
                .activo(true)
                .build());
    }
}
