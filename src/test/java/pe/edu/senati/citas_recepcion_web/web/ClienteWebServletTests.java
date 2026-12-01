package pe.edu.senati.citas_recepcion_web.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class ClienteWebServletTests {
	@Autowired
	private TestRestTemplate rest;

	@Test
	void listaMuestraClientesYFiltraPorPrefijoDni() {
		ResponseEntity<String> lista = rest.getForEntity("/web/clientes", String.class);
		assertThat(lista.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(lista.getHeaders().getContentType().toString()).startsWith("text/html");
		assertThat(lista.getBody()).contains("Ana María", "DNI (empieza con)", "Ver");

		ResponseEntity<String> filtrada = rest.getForEntity("/web/clientes?dni=701", String.class);
		assertThat(filtrada.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(filtrada.getBody()).contains("70123451").doesNotContain("70234562");
	}

	@Test
	void detalleMuestraClienteYDevuelveErroresParaIdsInvalidosOInexistentes() {
		ResponseEntity<String> detalle = rest.getForEntity("/web/clientes?id=1", String.class);
		assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(detalle.getBody()).contains("Ana María", "951000001", "ana.quispe@correo.com");

		ResponseEntity<String> noExiste = rest.getForEntity("/web/clientes?id=99999", String.class);
		assertThat(noExiste.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
		assertThat(noExiste.getBody()).contains("No existe el cliente 99999");

		ResponseEntity<String> idInvalido = rest.getForEntity("/web/clientes?id=abc", String.class);
		assertThat(idInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(idInvalido.getBody()).contains("Revisa la URL");
	}
}
