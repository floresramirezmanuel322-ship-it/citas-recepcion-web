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
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletConfig;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class CitaWebServletTests {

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
	void inicioSinSesionMuestraEnlaceALoginYMuestraDatosDelContexto() throws Exception {
		MockServletContext ctx = new MockServletContext();
		ctx.setAttribute("inicio", "2026-12-01T08:00:00");
		ctx.setAttribute("sesionesActivas", new AtomicInteger(2));

		InicioWebServlet servlet = new InicioWebServlet();
		servlet.init(new MockServletConfig(ctx));

		MockHttpServletRequest req = new MockHttpServletRequest(ctx, "GET", "/web/inicio");
		MockHttpServletResponse resp = new MockHttpServletResponse();
		servlet.doGet(req, resp);

		assertThat(resp.getStatus()).isEqualTo(200);
		assertThat(resp.getContentAsString())
			.contains("No has iniciado sesión", "/web/login", "2026-12-01T08:00:00", "2");
	}

	@Test
	void inicioYCitasWebConSesionFuncionanYLlamanApiIniciar() throws Exception {
		HttpClient cliente = nuevoCliente();

		// Sin sesión el filtro redirige a /web/login
		HttpResponse<String> sinSesion = get(cliente, "/web/citas");
		assertThat(sinSesion.statusCode()).isEqualTo(302);
		assertThat(sinSesion.headers().firstValue("Location")).contains("/web/login");

		// Login como recepcionista
		HttpResponse<String> loginOk = postForm(cliente, "/web/login",
			Map.of("email", "rosa.medina@terapias.pe", "password", "Clave123"));
		assertThat(loginOk.statusCode()).isEqualTo(302);
		assertThat(loginOk.headers().firstValue("Location")).contains("/web/inicio");

		// /web/inicio muestra saludo, menú y estado de listeners
		HttpResponse<String> inicio = get(cliente, "/web/inicio");
		assertThat(inicio.statusCode()).isEqualTo(200);
		assertThat(inicio.body())
			.contains("rosa.medina@terapias.pe", "RECEPCIONISTA")
			.contains("/web/clientes", "/web/recepcionistas", "/web/comprobantes", "/web/citas")
			.contains("Hora de arranque", "Sesiones activas");

		// /web/citas lista las citas de hoy con botón Iniciar para RESERVADA
		HttpResponse<String> citasHoy = get(cliente, "/web/citas");
		assertThat(citasHoy.statusCode()).isEqualTo(200);
		assertThat(citasHoy.body())
			.contains("type=\"date\"", LocalDate.now().toString())
			.contains("RESERVADA")
			.contains("api('PUT', '/api/citas/24/iniciar', null, location.href)");

		// Fecha inválida devuelve 400 con mensaje de error
		HttpResponse<String> fechaInvalida = get(cliente, "/web/citas?fecha=2026-13-01");
		assertThat(fechaInvalida.statusCode()).isEqualTo(400);
		assertThat(fechaInvalida.body()).contains("La fecha debe tener el formato AAAA-MM-DD");

		// Ejecutar PUT /api/citas/24/iniciar con la misma sesión cambia el estado a EN_ATENCION
		HttpRequest iniciarReq = HttpRequest.newBuilder(URI.create(url("/api/citas/24/iniciar")))
			.PUT(HttpRequest.BodyPublishers.noBody())
			.build();
		HttpResponse<String> iniciada = cliente.send(iniciarReq, BodyHandlers.ofString());
		assertThat(iniciada.statusCode()).isEqualTo(200);
		assertThat(iniciada.body()).contains("EN_ATENCION");

		HttpResponse<String> citasActualizadas = get(cliente, "/web/citas");
		assertThat(citasActualizadas.statusCode()).isEqualTo(200);
		assertThat(citasActualizadas.body())
			.doesNotContain("/api/citas/24/iniciar");
	}
}
