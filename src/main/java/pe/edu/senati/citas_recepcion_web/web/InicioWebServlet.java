package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

/** Página principal HTML con saludo de sesión, accesos del módulo y estado de listeners. */
@WebServlet("/web/inicio")
public class InicioWebServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String contexto = req.getContextPath();
		StringBuilder html = new StringBuilder();

		HttpSession sesion = req.getSession(false);
		Object attr = sesion == null ? null : sesion.getAttribute(Sesion.USUARIO);
		if (attr instanceof UsuarioSesion u) {
			html.append("<p class=\"ok\">Bienvenido, <strong>")
				.append(Html.esc(u.email()))
				.append("</strong> (rol: ")
				.append(Html.esc(u.rol()))
				.append(").</p>");
		} else {
			html.append("<p>No has iniciado sesión. <a class=\"boton\" href=\"")
				.append(Html.esc(contexto + "/web/login"))
				.append("\">Iniciar sesión</a></p>");
		}

		html.append("<h2>Módulo Recepción</h2><p>")
			.append(enlace(contexto, "/web/clientes", "Clientes")).append(" ")
			.append(enlace(contexto, "/web/recepcionistas", "Recepcionistas")).append(" ")
			.append(enlace(contexto, "/web/comprobantes", "Comprobantes")).append(" ")
			.append(enlace(contexto, "/web/citas", "Citas"))
			.append("</p>");

		Object inicio = getServletContext().getAttribute("inicio");
		Object sesionesObj = getServletContext().getAttribute("sesionesActivas");
		int sesionesActivas = sesionesObj instanceof AtomicInteger ai ? ai.get() : 0;

		html.append("<h2>Estado del servidor</h2><table><tbody>")
			.append("<tr><th>Hora de arranque</th><td>").append(Html.esc(inicio)).append("</td></tr>")
			.append("<tr><th>Sesiones activas</th><td>").append(Html.esc(sesionesActivas)).append("</td></tr>")
			.append("</tbody></table>");

		Html.enviar(req, resp, "Inicio", html.toString());
	}

	private String enlace(String contexto, String ruta, String texto) {
		return "<a class=\"boton\" href=\"" + Html.esc(contexto + ruta) + "\">" + Html.esc(texto) + "</a>";
	}
}
