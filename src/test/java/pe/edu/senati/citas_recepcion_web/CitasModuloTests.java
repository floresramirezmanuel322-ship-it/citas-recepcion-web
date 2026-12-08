
package pe.edu.senati.citas_recepcion_web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class CitasModuloTests {

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_RESPONSE =
        new ParameterizedTypeReference<>() {};

    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_RESPONSE =
        new ParameterizedTypeReference<>() {};

    @Autowired
    private TestRestTemplate rest;

    @Test
    void flujoCompletoCitasEstadoYListeners() {

        // /api/estado es pública y refleja InicioListener + SesionListener
        ResponseEntity<Map<String, Object>> estadoInicial = rest.exchange(
            "/api/estado", HttpMethod.GET, HttpEntity.EMPTY, MAP_RESPONSE);

        assertThat(estadoInicial.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(estadoInicial.getBody()).containsKeys("inicio", "sesionesActivas");

        int sesionesAntes = ((Number) estadoInicial.getBody().get("sesionesActivas")).intValue();

        // Sin sesión debe devolver 401
        ResponseEntity<Map<String, Object>> sinSesion = rest.exchange(
            "/api/citas", HttpMethod.GET, HttpEntity.EMPTY, MAP_RESPONSE);

        assertThat(sinSesion.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        // Login como recepcionista
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<Map<String, Object>> loginResp = rest.exchange(
            "/api/auth/login",
            HttpMethod.POST,
            new HttpEntity<>(Map.of("email", "rosa.medina@terapias.pe", "password", "Clave123"), headers),
            MAP_RESPONSE);

        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        String setCookie = loginResp.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).contains("JSESSIONID");

        String cookie = setCookie.split(";", 2)[0];

        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
        authHeaders.add(HttpHeaders.COOKIE, cookie);

        // Con sesión activa, /api/estado incrementa sesionesActivas
        ResponseEntity<Map<String, Object>> estadoConSesion = rest.exchange(
            "/api/estado", HttpMethod.GET, HttpEntity.EMPTY, MAP_RESPONSE);

        assertThat(((Number) estadoConSesion.getBody().get("sesionesActivas")).intValue())
            .isGreaterThanOrEqualTo(1);

        // Consultas GET
        ResponseEntity<List<Map<String, Object>>> listaHoy = rest.exchange(
            "/api/citas", HttpMethod.GET, new HttpEntity<>(authHeaders), LIST_RESPONSE);

        assertThat(listaHoy.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<List<Map<String, Object>>> atenciones = rest.exchange(
            "/api/citas/atenciones", HttpMethod.GET, new HttpEntity<>(authHeaders), LIST_RESPONSE);

        assertThat(atenciones.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Map<String, Object>> fechaInvalida = rest.exchange(
            "/api/citas?fecha=2026-13-01", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);

        assertThat(fechaInvalida.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<Map<String, Object>> cita1 = rest.exchange(
            "/api/citas/1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);

        assertThat(cita1.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<Map<String, Object>> noExiste = rest.exchange(
            "/api/citas/99999", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);

        assertThat(noExiste.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map<String, Object>> idInvalido = rest.exchange(
            "/api/citas/abc", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);

        assertThat(idInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // POST fecha pasada -> 400
        ResponseEntity<Map<String, Object>> fechaPasada = rest.exchange(
            "/api/citas",
            HttpMethod.POST,
            new HttpEntity<>(Map.of(
                "clienteId", 1,
                "terapistaId", 1,
                "servicioId", 1,
                "horaProgramada", "2020-01-01T10:00:00"), authHeaders),
            MAP_RESPONSE);

        assertThat(fechaPasada.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // POST válido -> 201
        String horaFutura = LocalDateTime.now()
            .plusDays(45)
            .withHour(10)
            .withMinute(0)
            .withSecond(0)
            .withNano(0)
            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        Map<String, Object> nuevaCita = Map.of(
            "clienteId", 1,
            "terapistaId", 1,
            "servicioId", 1,
            "horaProgramada", horaFutura);

        ResponseEntity<Map<String, Object>> creada = rest.exchange(
            "/api/citas", HttpMethod.POST, new HttpEntity<>(nuevaCita, authHeaders), MAP_RESPONSE);

        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creada.getBody().get("estado")).isEqualTo("RESERVADA");

        Number nuevoId = (Number) creada.getBody().get("id");

        // POST duplicado mismo terapista/hora -> 409
        ResponseEntity<Map<String, Object>> duplicada = rest.exchange(
            "/api/citas", HttpMethod.POST, new HttpEntity<>(nuevaCita, authHeaders), MAP_RESPONSE);

        assertThat(duplicada.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        // POST con referencia inexistente -> 400
        ResponseEntity<Map<String, Object>> fkInvalida = rest.exchange(
            "/api/citas",
            HttpMethod.POST,
            new HttpEntity<>(Map.of(
                "clienteId", 99999,
                "terapistaId", 1,
                "servicioId", 1,
                "horaProgramada", horaFutura), authHeaders),
            MAP_RESPONSE);

        assertThat(fkInvalida.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // PUT /iniciar -> 200 y luego 409
        ResponseEntity<Map<String, Object>> iniciada = rest.exchange(
            "/api/citas/" + nuevoId + "/iniciar",
            HttpMethod.PUT,
            new HttpEntity<>(authHeaders),
            MAP_RESPONSE);

        assertThat(iniciada.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(iniciada.getBody().get("estado")).isEqualTo("EN_ATENCION");

        ResponseEntity<Map<String, Object>> iniciadaOtraVez = rest.exchange(
            "/api/citas/" + nuevoId + "/iniciar",
            HttpMethod.PUT,
            new HttpEntity<>(authHeaders),
            MAP_RESPONSE);

        assertThat(iniciadaOtraVez.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        // Logout invalida sesión y SesionListener descuenta sesionesActivas
        ResponseEntity<Void> logout = rest.exchange(
            "/api/auth/logout",
            HttpMethod.POST,
            new HttpEntity<>(authHeaders),
            Void.class);

        assertThat(logout.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map<String, Object>> estadoFinal = rest.exchange(
            "/api/estado", HttpMethod.GET, HttpEntity.EMPTY, MAP_RESPONSE);

        assertThat(((Number) estadoFinal.getBody().get("sesionesActivas")).intValue())
            .isEqualTo(sesionesAntes);
    }
}
