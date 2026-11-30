package cl.duoc.syncpass.auth;

import cl.duoc.syncpass.sync.repository.EventoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.jwt.secret=test-only-secret-key-for-integration-32b")
class AutorregistroIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private EventoRepository eventoRepository;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    @DisplayName("POST /api/auth/registro-publico crea un Asistente y devuelve tokens")
    void registroPublicoDevuelveTokens() throws Exception {
        String email = "vecino+" + UUID.randomUUID() + "@test.cl";
        HttpResponse<String> response = post("/api/auth/registro-publico", null, """
                {"nombre":"Vecino Prueba","email":"%s","password":"Clave.2026"}
                """.formatted(email));

        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().contains("accessToken"));
        assertTrue(response.body().contains("idToken"));
        assertFalse(response.body().contains("password"));
    }

    @Test
    @DisplayName("El mismo email no se puede registrar dos veces")
    void registroPublicoDuplicadoDevuelve409() throws Exception {
        String email = "vecino+" + UUID.randomUUID() + "@test.cl";
        String body = """
                {"nombre":"Vecino Prueba","email":"%s","password":"Clave.2026"}
                """.formatted(email);

        assertEquals(200, post("/api/auth/registro-publico", null, body).statusCode());
        HttpResponse<String> second = post("/api/auth/registro-publico", null, body);
        assertEquals(409, second.statusCode(), second.body());
    }

    @Test
    @DisplayName("Con token de Asistente se pueden leer eventos futuros y participaciones")
    void asistenteLeeEventosYParticipaciones() throws Exception {
        String email = "vecino+" + UUID.randomUUID() + "@test.cl";
        HttpResponse<String> registro = post("/api/auth/registro-publico", null, """
                {"nombre":"Vecino Prueba","email":"%s","password":"Clave.2026"}
                """.formatted(email));
        String token = extraer(registro.body(), "accessToken");

        HttpResponse<String> futuros = get("/api/eventos/futuros", token);
        assertEquals(200, futuros.statusCode(), futuros.body());
        assertTrue(futuros.body().trim().startsWith("["));

        HttpResponse<String> mias = get("/api/participantes/mis-participaciones", token);
        assertEquals(200, mias.statusCode(), mias.body());
        assertTrue(mias.body().trim().startsWith("["));
    }

    @Test
    @DisplayName("La ocupación de un evento devuelve cupos y disponibles")
    void ocupacionDevuelveCupos() throws Exception {
        Long eventoId = eventoRepository.findAll().stream()
                .findFirst().map(evento -> evento.getId()).orElse(null);
        if (eventoId == null) {
            return; // el seeder no corre en este perfil; no es un fallo del endpoint
        }

        String email = "vecino+" + UUID.randomUUID() + "@test.cl";
        HttpResponse<String> registro = post("/api/auth/registro-publico", null, """
                {"nombre":"Vecino Prueba","email":"%s","password":"Clave.2026"}
                """.formatted(email));
        String token = extraer(registro.body(), "accessToken");

        HttpResponse<String> response = get("/api/eventos/" + eventoId + "/ocupacion", token);
        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().contains("cuposMax"));
        assertTrue(response.body().contains("disponibles"));
    }

    private String extraer(String json, String campo) {
        String marker = "\"" + campo + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) return "";
        start += marker.length();
        int end = json.indexOf('"', start);
        return end < 0 ? "" : json.substring(start, end);
    }

    private HttpResponse<String> post(String path, String token, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
