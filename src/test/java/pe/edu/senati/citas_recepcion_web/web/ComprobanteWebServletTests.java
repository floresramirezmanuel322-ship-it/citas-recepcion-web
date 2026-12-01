package pe.edu.senati.citas_recepcion_web.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class ComprobanteWebServletTests {

	@LocalServerPort
	private int puerto;

	private String url(String ruta) {
		return "http://localhost:" + puerto + ruta;
	}

	private HttpClient nuevoCliente() {
		return HttpClient.newBuilder()
			.cookieHandler(new CookieManager())
			.followRedirects(Redirect.NEVER)
			.build();
	}

	private HttpResponse<String> get(HttpClient cliente, String ruta) throws Exception {
		HttpRequest req = HttpRequest.newBuilder(URI.create(url(ruta))).GET().build();
		return cliente.send(req, BodyHandlers.ofString());
	}

	private HttpResponse<String> postForm(HttpClient cliente, String ruta, Map<String, String> campos)
			throws Exception {
		String cuerpo = campos.entrySet().stream()
			.map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
				+ "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
			.collect(Collectors.joining("&"));
		HttpRequest req = HttpRequest.newBuilder(URI.create(url(ruta)))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(HttpRequest.BodyPublishers.ofString(cuerpo))
			.build();
		return cliente.send(req, BodyHandlers.ofString());
	}

	@Test
	void filtroYLoginWebControlanAccesoYRedirecciones() throws Exception {
		HttpClient cliente = nuevoCliente();

		// Sin sesión: /web/* redirige a /web/login; /api/* devuelve 401
		HttpResponse<String> webSinSesion = get(cliente, "/web/comprobantes");
		assertThat(webSinSesion.statusCode()).isEqualTo(302);
		assertThat(webSinSesion.headers().firstValue("Location")).contains("/web/login");

		HttpResponse<String> apiSinSesion = get(cliente, "/api/comprobantes");
		assertThat(apiSinSesion.statusCode()).isEqualTo(401);
		assertThat(apiSinSesion.body()).contains("POST /api/auth/login");

		// GET /web/login y ?salio
		HttpResponse<String> loginPage = get(cliente, "/web/login?salio");
		assertThat(loginPage.statusCode()).isEqualTo(200);
		assertThat(loginPage.body()).contains("Iniciar sesión", "Sesión cerrada correctamente");

		// Login fallido conserva correo escapado y responde 401
		HttpResponse<String> loginFallido = postForm(cliente, "/web/login",
			Map.of("email", "<script>x@correo.pe", "password", "mal"));
		assertThat(loginFallido.statusCode()).isEqualTo(401);
		assertThat(loginFallido.body())
			.contains("Correo o contraseña incorrectos")
			.contains("&lt;script&gt;x@correo.pe")
			.doesNotContain("<script>x@correo.pe");

		// Login con rol CLIENTE -> 403 tanto en /web/* como en /api/*
		HttpResponse<String> loginCliente = postForm(cliente, "/web/login",
			Map.of("email", "ana.quispe@correo.com", "password", "Clave123"));
		assertThat(loginCliente.statusCode()).isEqualTo(302);
		assertThat(loginCliente.headers().firstValue("Location")).contains("/web/inicio");

		HttpResponse<String> webProhibido = get(cliente, "/web/comprobantes");
		assertThat(webProhibido.statusCode()).isEqualTo(403);
		assertThat(webProhibido.body()).contains("Acceso denegado", "CLIENTE");

		HttpResponse<String> apiProhibido = get(cliente, "/api/comprobantes");
		assertThat(apiProhibido.statusCode()).isEqualTo(403);
		assertThat(apiProhibido.body()).contains("CLIENTE");

		// Salir invalida sesión y redirige a /web/login?salio
		HttpResponse<String> salir = get(cliente, "/web/salir");
		assertThat(salir.statusCode()).isEqualTo(302);
		assertThat(salir.headers().firstValue("Location")).contains("/web/login?salio");
	}

	@Test
	void comprobanteWebListaFiltraYCreaConValidaciones() throws Exception {
		HttpClient cliente = nuevoCliente();

		HttpResponse<String> loginOk = postForm(cliente, "/web/login",
			Map.of("email", "rosa.medina@terapias.pe", "password", "Clave123"));
		assertThat(loginOk.statusCode()).isEqualTo(302);
		assertThat(loginOk.headers().firstValue("Location")).contains("/web/inicio");

		// Lista y filtro válido / inválido
		HttpResponse<String> lista = get(cliente, "/web/comprobantes");
		assertThat(lista.statusCode()).isEqualTo(200);
		assertThat(lista.body()).contains("Comprobantes", "/web/comprobantes/nuevo", "B001");

		HttpResponse<String> filtrada = get(cliente, "/web/comprobantes?clienteId=1");
		assertThat(filtrada.statusCode()).isEqualTo(200);
		assertThat(filtrada.body()).contains("B001");

		HttpResponse<String> filtroInvalido = get(cliente, "/web/comprobantes?clienteId=abc");
		assertThat(filtroInvalido.statusCode()).isEqualTo(400);
		assertThat(filtroInvalido.body()).contains("El id de cliente debe ser un número válido");

		// Formulario nuevo
		HttpResponse<String> nuevoForm = get(cliente, "/web/comprobantes/nuevo");
		assertThat(nuevoForm.statusCode()).isEqualTo(200);
		assertThat(nuevoForm.body()).contains("Nuevo comprobante", "citaId", "clienteId", "subtotal");

		// Validación 400 conservando valores escapados
		HttpResponse<String> invalido = postForm(cliente, "/web/comprobantes/nuevo", Map.of(
			"citaId", "3",
			"clienteId", "1",
			"tipo", "BOLETA",
			"serie", "<bad>",
			"numero", "777",
			"subtotal", "67.80",
			"igv", "12.20",
			"total", "80.00"
		));
		assertThat(invalido.statusCode()).isEqualTo(400);
		assertThat(invalido.body())
			.contains("La serie es B001 o F001")
			.contains("&lt;bad&gt;")
			.doesNotContain("<bad>");

		// Creación válida (PRG -> /web/comprobantes?ok)
		Map<String, String> valido = Map.of(
			"citaId", "3",
			"clienteId", "1",
			"tipo", "BOLETA",
			"serie", "B001",
			"numero", "999",
			"subtotal", "67.80",
			"igv", "12.20",
			"total", "80.00"
		);
		HttpResponse<String> creado = postForm(cliente, "/web/comprobantes/nuevo", valido);
		assertThat(creado.statusCode()).isEqualTo(302);
		assertThat(creado.headers().firstValue("Location")).contains("/web/comprobantes?ok");

		HttpResponse<String> listaOk = get(cliente, "/web/comprobantes?ok");
		assertThat(listaOk.statusCode()).isEqualTo(200);
		assertThat(listaOk.body()).contains("Listo: los cambios se guardaron.", "999");

		// Duplicado -> 409 conservando valores
		HttpResponse<String> duplicado = postForm(cliente, "/web/comprobantes/nuevo", valido);
		assertThat(duplicado.statusCode()).isEqualTo(409);
		assertThat(duplicado.body()).contains("Ya existe un comprobante con esa serie y número", "999");
	}
}
