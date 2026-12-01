package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.dao.UsuarioDao;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

/** Páginas HTML para iniciar y cerrar sesión con HttpSession. */
@WebServlet({"/web/login", "/web/salir"})
public class LoginWebServlet extends HttpServlet {

	private final UsuarioDao dao;

	public LoginWebServlet(UsuarioDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		if ("/web/salir".equals(req.getServletPath())) {
			HttpSession sesion = req.getSession(false);
			if (sesion != null) {
				sesion.invalidate();
			}
			resp.sendRedirect(req.getContextPath() + "/web/login?salio");
			return;
		}
		String aviso = req.getParameter("salio") != null
			? "<p class=\"ok\">Sesión cerrada correctamente.</p>"
			: "";
		mostrarFormulario(req, resp, aviso, "");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		if (!"/web/login".equals(req.getServletPath())) {
			resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
			return;
		}

		String email = Html.param(req, "email");
		String password = req.getParameter("password");

		UsuarioLogin usuario = dao.buscarPorEmail(email == null ? "" : email)
			.filter(u -> password != null && password.equals(u.password()))
			.orElse(null);

		if (usuario == null || !Boolean.TRUE.equals(usuario.activo())) {
			resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			mostrarFormulario(req, resp,
				Html.error("Correo o contraseña incorrectos, o usuario inactivo"),
				email);
			return;
		}

		HttpSession sesion = req.getSession(true);
		sesion.setAttribute(Sesion.USUARIO, new UsuarioSesion(usuario.id(), usuario.email(), usuario.rol()));
		resp.sendRedirect(req.getContextPath() + "/web/inicio");
	}

	private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, String mensaje, String email)
			throws IOException {
		String action = Html.esc(req.getContextPath() + "/web/login");
		StringBuilder html = new StringBuilder();
		if (mensaje != null && !mensaje.isEmpty()) {
			html.append(mensaje);
		}
		html.append("<form method=\"post\" action=\"").append(action).append("\">")
			.append("<label for=\"email\">Correo electrónico</label>")
			.append("<input id=\"email\" name=\"email\" type=\"email\" required value=\"")
			.append(Html.esc(email)).append("\">")
			.append("<label for=\"password\">Contraseña</label>")
			.append("<input id=\"password\" name=\"password\" type=\"password\" required>")
			.append("<button type=\"submit\">Ingresar</button>")
			.append("</form>");
		Html.enviar(req, resp, "Iniciar sesión", html.toString());
	}
}
