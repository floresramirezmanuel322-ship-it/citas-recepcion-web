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
		* { box-sizing: border-box; }
		body { font-family: system-ui, -apple-system, 'Segoe UI', Roboto, sans-serif; margin: 0; background: #F8FAFC; color: #0F172A; line-height: 1.5; -webkit-font-smoothing: antialiased; }
		nav { background: linear-gradient(135deg, #0F172A 0%, #1E3A8A 100%); padding: 12px 28px; display: flex; gap: 8px; align-items: center; box-shadow: 0 2px 10px rgba(15, 23, 42, 0.12); position: sticky; top: 0; z-index: 10; flex-wrap: wrap; }
		nav a { color: #E2E8F0; text-decoration: none; font-weight: 500; font-size: 14px; padding: 7px 12px; border-radius: 8px; transition: background 0.15s, color 0.15s; }
		nav a:hover { background: rgba(255, 255, 255, 0.14); color: #FFFFFF; }
		nav .usuario { margin-left: auto; color: #BFDBFE; font-size: 13px; background: rgba(255, 255, 255, 0.1); padding: 5px 12px; border-radius: 999px; }
		main { max-width: 1080px; margin: 28px auto; background: #FFFFFF; padding: 28px 32px; border-radius: 14px; border: 1px solid #E2E8F0; box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.06); }
		h1 { margin: 0 0 20px 0; font-size: 24px; font-weight: 700; color: #0F172A; padding-bottom: 12px; border-bottom: 1px solid #E2E8F0; }
		h2 { font-size: 18px; color: #1E293B; margin-top: 24px; }
		form { margin-bottom: 20px; }
		form[method="get"] { display: flex; flex-wrap: wrap; gap: 10px; align-items: flex-end; background: #F8FAFC; padding: 14px 16px; border-radius: 10px; border: 1px solid #E2E8F0; }
		form[method="get"] label { margin-top: 0; font-size: 13px; color: #475569; }
		form[method="get"] input { width: auto; min-width: 180px; }
		form[method="get"] button, form[method="get"] .boton { margin-top: 0; }
		table { border-collapse: separate; border-spacing: 0; width: 100%; margin-top: 12px; border: 1px solid #E2E8F0; border-radius: 10px; overflow: hidden; }
		th, td { border-bottom: 1px solid #E2E8F0; padding: 11px 14px; text-align: left; font-size: 14px; }
		th { background: #F1F5F9; color: #475569; font-weight: 600; font-size: 12px; text-transform: uppercase; letter-spacing: 0.04em; }
		tr:last-child td { border-bottom: none; }
		tbody tr:hover td { background: #F8FAFC; }
		label { display: block; margin-top: 14px; margin-bottom: 5px; font-weight: 600; font-size: 13px; color: #334155; }
		input, select { padding: 8px 12px; width: 100%; max-width: 380px; border: 1px solid #CBD5E1; border-radius: 8px; font-size: 14px; color: #0F172A; background: #FFFFFF; transition: border-color 0.15s, box-shadow 0.15s; }
		input:focus, select:focus { outline: none; border-color: #2563EB; box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15); }
		input[type=checkbox] { width: auto; accent-color: #2563EB; }
		button, .boton { background: #2563EB; color: #FFFFFF; border: 0; padding: 8px 16px; border-radius: 8px; cursor: pointer; text-decoration: none; display: inline-block; margin-top: 12px; font-size: 14px; font-weight: 500; transition: background 0.15s, transform 0.05s, box-shadow 0.15s; box-shadow: 0 1px 2px rgba(15, 23, 42, 0.08); }
		button:hover, .boton:hover { background: #1D4ED8; }
		button:active, .boton:active { transform: translateY(1px); }
		td button, td .boton { margin-top: 0; padding: 6px 12px; font-size: 13px; }
		.peligro { background: #DC2626; }
		.peligro:hover { background: #B91C1C; }
		.ok { background: #ECFDF5; color: #065F46; padding: 11px 14px; border-radius: 8px; border-left: 4px solid #10B981; font-size: 14px; }
		.error { background: #FEF2F2; color: #991B1B; padding: 11px 14px; border-radius: 8px; border-left: 4px solid #EF4444; font-size: 14px; }
		footer { text-align: center; color: #64748B; font-size: 12px; margin: 24px 0 32px; }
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
