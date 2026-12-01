package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeParseException;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.dao.ClienteDao;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

/** Páginas HTML para listar clientes y consultar su detalle. */
@WebServlet("/web/clientes")
public class ClienteWebServlet extends HttpServlet {
	private final ClienteDao dao;

	public ClienteWebServlet(ClienteDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		try {
			Long id = Html.id(req);
			if (id == null) {
				lista(req, resp);
			} else {
				detalle(req, resp, id);
			}
		} catch (NumberFormatException | DateTimeParseException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Html.enviar(req, resp, "Clientes",
				Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
		}
	}

	private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtro = Html.param(req, "dni");
		String action = Html.esc(req.getContextPath() + "/web/clientes");
		StringBuilder html = new StringBuilder();
		html.append("<form method=\"get\" action=\"").append(action).append("\">")
			.append("<label for=\"dni\">DNI (empieza con)</label>")
			.append("<input id=\"dni\" name=\"dni\" value=\"").append(Html.esc(filtro)).append("\">")
			.append("<button type=\"submit\">Filtrar</button> ")
			.append("<a class=\"boton\" href=\"").append(action).append("\">Quitar filtro</a>")
			.append("</form>");
		html.append("<table><thead><tr>")
			.append("<th>Id</th><th>Nombres</th><th>Apellidos</th><th>DNI</th>")
			.append("<th>Fecha de nacimiento</th><th>Teléfono</th><th>Correo</th><th>Acción</th>")
			.append("</tr></thead><tbody>");
		for (Cliente cliente : dao.listar(filtro)) {
			html.append("<tr><td>").append(cliente.getId()).append("</td>")
				.append("<td>").append(Html.esc(cliente.getNombres())).append("</td>")
				.append("<td>").append(Html.esc(cliente.getApellidos())).append("</td>")
				.append("<td>").append(Html.esc(cliente.getDni())).append("</td>")
				.append("<td>").append(Html.esc(cliente.getFechaNacimiento())).append("</td>")
				.append("<td>").append(Html.esc(cliente.getTelefono())).append("</td>")
				.append("<td>").append(Html.esc(cliente.getCorreo())).append("</td>")
				.append("<td><a href=\"").append(action).append("?id=").append(cliente.getId())
				.append("\">Ver</a></td></tr>");
		}
		html.append("</tbody></table>");
		Html.enviar(req, resp, "Clientes", html.toString());
	}

	private void detalle(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
		Cliente cliente = dao.buscar(id).orElse(null);
		if (cliente == null) {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "No encontrado", Html.error("No existe el cliente " + id));
			return;
		}

		StringBuilder html = new StringBuilder("<table><tbody>");
		fila(html, "Id", cliente.getId());
		fila(html, "Nombres", cliente.getNombres());
		fila(html, "Apellidos", cliente.getApellidos());
		fila(html, "DNI", cliente.getDni());
		fila(html, "Fecha de nacimiento", cliente.getFechaNacimiento());
		fila(html, "Teléfono", cliente.getTelefono());
		fila(html, "Correo", cliente.getCorreo());
		html.append("</tbody></table><a class=\"boton\" href=\"")
			.append(Html.esc(req.getContextPath())).append("/web/clientes\">Volver</a>");
		Html.enviar(req, resp, cliente.getNombres() + " " + cliente.getApellidos(), html.toString());
	}

	private void fila(StringBuilder html, String etiqueta, Object valor) {
		html.append("<tr><th>").append(Html.esc(etiqueta)).append("</th><td>")
			.append(Html.esc(valor)).append("</td></tr>");
	}
}
