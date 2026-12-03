package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.dao.CitaDao;
import pe.edu.senati.citas_recepcion_web.dto.CitaDTO;

/** Página HTML para listar citas por día e iniciar la atención de citas reservadas. */
@WebServlet("/web/citas")
public class CitaWebServlet extends HttpServlet {

	private final CitaDao dao;

	public CitaWebServlet(CitaDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String fechaParam = Html.param(req, "fecha");
		String contexto = req.getContextPath();
		String rutaBase = Html.esc(contexto + "/web/citas");

		LocalDate fecha;
		try {
			fecha = fechaParam == null ? LocalDate.now() : LocalDate.parse(fechaParam);
		} catch (NumberFormatException | DateTimeParseException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			StringBuilder errorHtml = new StringBuilder();
			errorHtml.append(formularioFiltro(rutaBase, fechaParam == null ? "" : fechaParam))
				.append(Html.error("La fecha debe tener el formato AAAA-MM-DD"));
			Html.enviar(req, resp, "Citas", errorHtml.toString());
			return;
		}

		StringBuilder html = new StringBuilder();
		html.append(formularioFiltro(rutaBase, fecha.toString()));
		html.append("<table><thead><tr>")
			.append("<th>Id</th><th>Cliente</th><th>Terapista</th><th>Servicio</th>")
			.append("<th>Fecha y hora</th><th>Estado</th><th>Valoración</th><th>Acción</th>")
			.append("</tr></thead><tbody>");

		for (CitaDTO cita : dao.listar(fecha)) {
			html.append("<tr>")
				.append("<td>").append(Html.esc(cita.id())).append("</td>")
				.append("<td>").append(Html.esc(cita.cliente())).append("</td>")
				.append("<td>").append(Html.esc(cita.terapista())).append("</td>")
				.append("<td>").append(Html.esc(cita.servicio())).append("</td>")
				.append("<td>").append(Html.esc(cita.horaProgramada())).append("</td>")
				.append("<td>").append(Html.esc(cita.estado())).append("</td>")
				.append("<td>").append(Html.esc(cita.valoracion())).append("</td>")
				.append("<td>");
			if ("RESERVADA".equals(cita.estado())) {
				String urlApi = contexto + "/api/citas/" + cita.id() + "/iniciar";
				html.append("<button type=\"button\" onclick=\"api('PUT', '")
					.append(Html.esc(urlApi))
					.append("', null, location.href)\">Iniciar</button>");
			}
			html.append("</td></tr>");
		}
		html.append("</tbody></table>");

		Html.enviar(req, resp, "Citas", html.toString());
	}

	private String formularioFiltro(String rutaBase, String valorFecha) {
		return "<form method=\"get\" action=\"" + rutaBase + "\">"
			+ "<label for=\"fecha\">Fecha</label>"
			+ "<input id=\"fecha\" name=\"fecha\" type=\"date\" value=\"" + Html.esc(valorFecha) + "\">"
			+ "<button type=\"submit\">Filtrar</button> "
			+ "<a class=\"boton\" href=\"" + rutaBase + "\">Hoy</a>"
			+ "</form>";
	}
}
