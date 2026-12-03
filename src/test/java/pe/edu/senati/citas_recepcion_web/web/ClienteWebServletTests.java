package pe.edu.senati.citas_recepcion_web.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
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

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class ClienteWebServletTests {
	@Autowired
	private TestRestTemplate rest;

	@Test
	void listaMuestraClientesYFiltraPorPrefijoDni() {
		HttpHeaders authHeaders = iniciarSesion();
		ResponseEntity<String> lista = rest.exchange(
			"/web/clientes", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(lista.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(lista.getHeaders().getContentType().toString()).startsWith("text/html");
		assertThat(lista.getBody()).contains("Ana María", "DNI (empieza con)", "Ver");

		ResponseEntity<String> filtrada = rest.exchange(
			"/web/clientes?dni=701", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(filtrada.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(filtrada.getBody()).contains("70123451").doesNotContain("70234562");
	}

	@Test
	void detalleMuestraClienteYDevuelveErroresParaIdsInvalidosOInexistentes() {
		HttpHeaders authHeaders = iniciarSesion();
		ResponseEntity<String> detalle = rest.exchange(
			"/web/clientes?id=1", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(detalle.getBody()).contains("Ana María", "951000001", "ana.quispe@correo.com");

		ResponseEntity<String> noExiste = rest.exchange(
			"/web/clientes?id=99999", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(noExiste.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(noExiste.getBody()).contains("No existe el cliente 99999");

		ResponseEntity<String> idInvalido = rest.exchange(
			"/web/clientes?id=abc", HttpMethod.GET, new HttpEntity<>(authHeaders), String.class);
		assertThat(idInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(idInvalido.getBody()).contains("Revisa la URL");
	}

	private HttpHeaders iniciarSesion() {
		HttpHeaders loginHeaders = new HttpHeaders();
		loginHeaders.setContentType(MediaType.APPLICATION_JSON);
		ResponseEntity<Void> login = rest.postForEntity(
			"/api/auth/login",
			new HttpEntity<>(Map.of("email", "rosa.medina@terapias.pe", "password", "Clave123"), loginHeaders),
			Void.class);
		assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);

		String setCookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
		assertThat(setCookie).contains("JSESSIONID");
		HttpHeaders authHeaders = new HttpHeaders();
		authHeaders.add(HttpHeaders.COOKIE, setCookie.split(";", 2)[0]);
		return authHeaders;
	}
}
