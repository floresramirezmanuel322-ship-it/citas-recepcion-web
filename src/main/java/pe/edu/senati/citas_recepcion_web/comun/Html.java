package pe.edu.senati.citas_recepcion_web.comun;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

/** Ayuda para escribir páginas HTML desde un Servlet. */
public final class Html {
	private static final String[][] MENU = {
		{"/web/inicio", "Inicio"},
		{"/web/clientes", "Clientes"},
		{"/web/recepcionistas", "Recepcionistas"},
		{"/web/comprobantes", "Comprobantes"},
		{"/web/citas", "Citas"}
	};

	private static final String ESTILOS = """
		body { font-family: Segoe UI, Arial, sans-serif; margin: 0; background: #F3F4F6; color: #111827; }
		nav { background: #1E3A8A; padding: 10px 20px; display: flex; gap: 16px; align-items: center; }
		nav a { color: white; text-decoration: none; font-weight: 600; }
		nav .usuario { margin-left: auto; color: #BFDBFE; }
		main { max-width: 1000px; margin: 20px auto; background: white; padding: 20px 28px; border-radius: 10px; }
		table { border-collapse: collapse; width: 100%; }
		th, td { border-bottom: 1px solid #E5E7EB; padding: 6px 8px; text-align: left; }
		th { background: #EFF6FF; }
		label { display: block; margin-top: 10px; font-weight: 600; }
		input, select { padding: 6px; width: 100%; max-width: 360px; }
		input[type=checkbox] { width: auto; }
		button, .boton { background: #2563EB; color: white; border: 0; padding: 7px 14px; border-radius: 6px; cursor: pointer; text-decoration: none; display: inline-block; margin-top: 10px; }
		.peligro { background: #DC2626; }
		.ok { background: #DCFCE7; color: #166534; padding: 8px; border-radius: 6px; }
		.error { background: #FEE2E2; color: #991B1B; padding: 8px; border-radius: 6px; }
		footer { text-align: center; color: #6B7280; font-size: 13px; margin: 20px; }
		""";

	private static final String SCRIPT = """
		async function api(metodo, url, datos, volverA) {
			const opciones = { method: metodo, headers: {} };
			if (datos) {
				opciones.headers["Content-Type"] = "application/json";
				opciones.body = JSON.stringify(datos);
			}
			const respuesta = await fetch(url, opciones);
			if (respuesta.ok) {
				location.href = volverA;
				return;
			}
			let texto = "Error " + respuesta.status;
			try {
				const cuerpo = await respuesta.json();
				texto = cuerpo.message || cuerpo.error || texto;
			} catch (e) {
				// Algunas respuestas de error no incluyen JSON.
			}
			const caja = document.getElementById("msg");
			caja.textContent = texto;
			caja.className = "error";
		}

		function datosDe(form) {
			const datos = Object.fromEntries(new FormData(form));
			for (const clave in datos) {
				if (datos[clave] === "") datos[clave] = null;
			}
			form.querySelectorAll("input[type=checkbox]").forEach(c => datos[c.name] = c.checked);
			return datos;
		}
		""";

	private Html() {
	}

	/** Escribe la página completa: cabecera, menú, cuerpo, pie y scripts. */
	public static void enviar(
		HttpServletRequest req,
		HttpServletResponse resp,
		String titulo,
		String cuerpo
	) throws IOException {
		resp.setContentType("text/html;charset=UTF-8");
		PrintWriter out = resp.getWriter();
		out.println("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">");
		out.println("<title>" + esc(titulo) + " · citas-recepcion-web</title>");
		out.println("<style>" + ESTILOS + "</style></head><body>");
		out.println(menu(req));
		out.println("<main><h1>" + esc(titulo) + "</h1>");
		if (req.getParameter("ok") != null) {
			out.println("<p class=\"ok\">Listo: los cambios se guardaron.</p>");
		}
		out.println("<p id=\"msg\"></p>");
		out.println(cuerpo);
		out.println("</main><footer>citas-recepcion-web · página escrita con out.println desde un Servlet</footer>");
		out.println("<script>" + SCRIPT + "</script></body></html>");
	}

	private static String menu(HttpServletRequest req) {
		StringBuilder sb = new StringBuilder("<nav>");
		String contexto = req.getContextPath();
		for (String[] enlace : MENU) {
			sb.append("<a href=\"")
				.append(esc(contexto + enlace[0]))
				.append("\">")
				.append(esc(enlace[1]))
				.append("</a>");
		}
		HttpSession sesion = req.getSession(false);
		Object usuario = sesion == null ? null : sesion.getAttribute(Sesion.USUARIO);
		if (usuario instanceof UsuarioSesion u) {
			sb.append("<span class=\"usuario\">")
				.append(esc(u.email()))
				.append(" (")
				.append(esc(u.rol()))
				.append(")</span>");
			sb.append("<a href=\"")
				.append(esc(contexto))
				.append("/web/salir\">Salir</a>");
		} else {
			sb.append("<a href=\"")
				.append(esc(contexto))
				.append("/web/login\">Iniciar sesión</a>");
		}
		return sb.append("</nav>").toString();
	}

	/** Escapa texto para que se muestre como texto y no como HTML. */
	public static String esc(Object valor) {
		if (valor == null) {
			return "";
		}
		return valor.toString()
			.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;")
			.replace("\"", "&quot;")
			.replace("'", "&#39;");
	}

	/** Parámetro del formulario o de la URL; null si no vino o está vacío. */
	public static String param(HttpServletRequest req, String nombre) {
		String valor = req.getParameter(nombre);
		return valor == null || valor.isBlank() ? null : valor.trim();
	}

	/** El ?id=5 de la URL; null si no vino. */
	public static Long id(HttpServletRequest req) {
		String valor = param(req, "id");
		return valor == null ? null : Long.valueOf(valor);
	}

	public static String error(String texto) {
		return "<p class=\"error\">" + esc(texto) + "</p>";
	}
}
