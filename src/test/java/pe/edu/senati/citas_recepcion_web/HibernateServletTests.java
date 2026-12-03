package pe.edu.senati.citas_recepcion_web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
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
class HibernateServletTests {
	private static final ParameterizedTypeReference<Map<String, Object>> MAP_RESPONSE =
		new ParameterizedTypeReference<>() {};

	@Autowired
	private TestRestTemplate rest;

	@Test
	void demuestraCacheDePrimerYSegundoNivelYActualizaLaCache() {
		HttpHeaders authHeaders = iniciarSesion();
		Map<String, Object> original = obtenerClienteUno(authHeaders);

		ResponseEntity<Void> reinicio = rest.exchange(
			"/api/hibernate/estadisticas", HttpMethod.DELETE, new HttpEntity<>(authHeaders), Void.class);
		assertThat(reinicio.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

		ResponseEntity<Map<String, Object>> primerNivel = rest.exchange(
			"/api/hibernate/primer-nivel?id=1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(primerNivel.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(primerNivel.getBody().get("mismoObjeto")).isEqualTo(true);
		assertThat(((Number) primerNivel.getBody().get("consultasSql")).longValue()).isEqualTo(1L);

		rest.exchange(
			"/api/hibernate/estadisticas", HttpMethod.DELETE, new HttpEntity<>(authHeaders), Void.class);
		ResponseEntity<Map<String, Object>> primerGet = rest.exchange(
			"/api/clientes/1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		ResponseEntity<Map<String, Object>> segundoGet = rest.exchange(
			"/api/clientes/1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(primerGet.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(segundoGet.getStatusCode()).isEqualTo(HttpStatus.OK);

		ResponseEntity<Map<String, Object>> estadisticas = rest.exchange(
			"/api/hibernate/estadisticas", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(((Number) estadisticas.getBody().get("cache2Guardados")).longValue()).isEqualTo(1L);
		assertThat(((Number) estadisticas.getBody().get("cache2Aciertos")).longValue()).isEqualTo(1L);

		Map<String, Object> actualizado = new LinkedHashMap<>(original);
		String nombresActualizados = "Cliente actualizado por prueba";
		actualizado.put("nombres", nombresActualizados);
		try {
			ResponseEntity<Map<String, Object>> put = rest.exchange(
				"/api/clientes/1", HttpMethod.PUT, new HttpEntity<>(actualizado, authHeaders), MAP_RESPONSE);
			assertThat(put.getStatusCode()).isEqualTo(HttpStatus.OK);

			ResponseEntity<Map<String, Object>> despuesDelPut = rest.exchange(
				"/api/clientes/1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
			assertThat(despuesDelPut.getBody().get("nombres")).isEqualTo(nombresActualizados);
		} finally {
			rest.exchange(
				"/api/clientes/1", HttpMethod.PUT, new HttpEntity<>(original, authHeaders), MAP_RESPONSE);
		}
	}

	@Test
	void validaRutasEIdsDeHibernate() {
		HttpHeaders authHeaders = iniciarSesion();
		ResponseEntity<Map<String, Object>> idInvalido = rest.exchange(
			"/api/hibernate/primer-nivel?id=abc", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(idInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

		ResponseEntity<Map<String, Object>> rutaInvalida = rest.exchange(
			"/api/hibernate/desconocida", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(rutaInvalida.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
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

	private Map<String, Object> obtenerClienteUno(HttpHeaders authHeaders) {
		ResponseEntity<Map<String, Object>> respuesta = rest.exchange(
			"/api/clientes/1", HttpMethod.GET, new HttpEntity<>(authHeaders), MAP_RESPONSE);
		assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
		return respuesta.getBody();
	}
}
