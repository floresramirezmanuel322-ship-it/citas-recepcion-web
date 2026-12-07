package pe.edu.senati.citas_recepcion_web.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

/** Filtro: sin sesión corta /api/* con 401 y redirige páginas a /web/login; con otro rol responde 403. */
@WebFilter({"/api/*", "/web/*", "/recepcionistas/*"})
public class AuthFiltro implements Filter {

	/** Roles que pueden usar esta API y sus páginas web. */
	private static final Set<String> ROLES = Set.of("RECEPCIONISTA");

	private final Json json;

	public AuthFiltro(Json json) {
		this.json = json;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;

		String ruta = rutaSinContexto(req);
		if (esPublica(req, ruta)) {
			chain.doFilter(request, response);
			return;
		}

		boolean esWeb = ruta.equals("/web") || ruta.startsWith("/web/")
			|| ruta.equals("/recepcionistas") || ruta.startsWith("/recepcionistas/");
		HttpSession sesion = req.getSession(false);
		if (sesion == null || sesion.getAttribute(Sesion.USUARIO) == null) {
			if (esWeb) {
				resp.sendRedirect(req.getContextPath() + "/web/login");
			} else {
				json.error(resp, 401, "Primero inicia sesión en POST /api/auth/login");
			}
			return;
		}

		UsuarioSesion usuario = (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);
		if (!ROLES.contains(usuario.rol())) {
			if (esWeb) {
				resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
				Html.enviar(req, resp, "Acceso denegado",
					Html.error("Tu rol (" + usuario.rol() + ") no puede acceder al módulo Recepción")
						+ "<p><a class=\"boton\" href=\""
						+ Html.esc(req.getContextPath() + "/web/salir")
						+ "\">Cerrar sesión</a></p>");
			} else {
				json.error(resp, 403, "Tu rol (" + usuario.rol() + ") no puede usar esta API");
			}
			return;
		}

		chain.doFilter(request, response);
	}

	private String rutaSinContexto(HttpServletRequest req) {
		String contexto = req.getContextPath();
		String uri = req.getRequestURI();
		return contexto.isEmpty() ? uri : uri.substring(contexto.length());
	}

	private boolean esPublica(HttpServletRequest req, String ruta) {
		String metodo = req.getMethod();
		return (metodo.equals("POST") && ruta.equals("/api/auth/login"))
			|| (metodo.equals("GET") && ruta.equals("/login"))
			|| ruta.equals("/web/login")
			|| ruta.equals("/web/salir")
			|| (metodo.equals("GET") && ruta.startsWith("/api/clientes"))
			|| (metodo.equals("GET") && ruta.equals("/api/estado"));
	}
}
