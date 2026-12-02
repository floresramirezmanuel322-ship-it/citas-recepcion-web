package pe.edu.senati.citas_recepcion_web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(
	webEnvironment = WebEnvironment.RANDOM_PORT,
	properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("demo")
class ClienteJpaAcceptanceTests {
	@Autowired
	private TestRestTemplate rest;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Test
	@SuppressWarnings("unchecked")
	void endpointsYPaginaDeClientesConPersistenciaJpa() {
		HttpHeaders loginHeaders = new HttpHeaders();
		loginHeaders.setContentType(MediaType.APPLICATION_JSON);
		ResponseEntity<Map> login = rest.postForEntity(
			"/api/auth/login",
			new HttpEntity<>(Map.of("email", "rosa.medina@terapias.pe", "password", "Clave123"), loginHeaders),
			Map.class);
		assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);

		String setCookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
		assertThat(setCookie).contains("JSESSIONID");
		HttpHeaders authHeaders = new HttpHeaders();
		authHeaders.setContentType(MediaType.APPLICATION_JSON);
		authHeaders.add(HttpHeaders.COOKIE, setCookie.split(";", 2)[0]);

		String dni = String.format("%08d", Math.floorMod(System.nanoTime(), 100_000_000L));
		Map<String, Object> original = datosCliente(dni, "Cliente JPA " + dni);
		ResponseEntity<Map> creada = rest.exchange(
			"/api/clientes", HttpMethod.POST, new HttpEntity<>(original, authHeaders), Map.class);
		assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		Long id = ((Number) creada.getBody().get("id")).longValue();

		ResponseEntity<Map> encontrada = rest.exchange(
			"/api/clientes/" + id, HttpMethod.GET, new HttpEntity<>(authHeaders), Map.class);
		assertThat(encontrada.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(encontrada.getBody().get("dni")).isEqualTo(dni);

		Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
		Map<String, Object> actualizada = datosCliente(dni, "Cliente actualizado " + dni);
		statistics.clear();
		ResponseEntity<Map> putConCambios = rest.exchange(
			"/api/clientes/" + id, HttpMethod.PUT, new HttpEntity<>(actualizada, authHeaders), Map.class);
		assertThat(putConCambios.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(statistics.getEntityUpdateCount()).isEqualTo(1);

		statistics.clear();
		ResponseEntity<Map> putSinCambios = rest.exchange(
			"/api/clientes/" + id, HttpMethod.PUT, new HttpEntity<>(actualizada, authHeaders), Map.class);
		assertThat(putSinCambios.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(statistics.getEntityUpdateCount()).isZero();

		ResponseEntity<Map> duplicada = rest.exchange(
			"/api/clientes", HttpMethod.POST, new HttpEntity<>(original, authHeaders), Map.class);
		assertThat(duplicada.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

		ResponseEntity<String> pagina = rest.exchange(
			"/web/clientes", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(pagina.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(pagina.getBody()).contains("Cliente actualizado " + dni, dni);
	}

	private Map<String, Object> datosCliente(String dni, String nombres) {
		return Map.of(
			"nombres", nombres,
			"apellidos", "Integracion JPA",
			"dni", dni,
			"fechaNacimiento", "1990-01-02",
			"telefono", "999999999",
			"correo", "cliente-" + dni + "@example.com");
	}
}
