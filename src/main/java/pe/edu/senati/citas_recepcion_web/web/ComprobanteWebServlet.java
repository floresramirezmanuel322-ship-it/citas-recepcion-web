package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.dao.ComprobanteDao;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;

/** Páginas HTML para listar y registrar comprobantes. */
@WebServlet("/web/comprobantes/*")
public class ComprobanteWebServlet extends HttpServlet {

	private final ComprobanteDao dao;

	public ComprobanteWebServlet(ComprobanteDao dao) {
		this.dao = dao;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		if (path == null || "/".equals(path)) {
			lista(req, resp);
		} else if ("/nuevo".equals(path)) {
			mostrarFormulario(req, resp, "", valoresVacios());
		} else {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "No encontrado", Html.error("Ruta no encontrada"));
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		if (!"/nuevo".equals(req.getPathInfo())) {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "No encontrado", Html.error("Ruta no encontrada"));
			return;
		}

		Map<String, String> valores = leerValores(req);
		try {
			Comprobante comprobante = construirYValidar(valores);
			dao.crear(comprobante);
			resp.sendRedirect(req.getContextPath() + "/web/comprobantes?ok");
		} catch (IllegalArgumentException e) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			mostrarFormulario(req, resp, Html.error(e.getMessage()), valores);
		} catch (DataIntegrityViolationException e) {
			resp.setStatus(HttpServletResponse.SC_CONFLICT);
			mostrarFormulario(req, resp, Html.error(mensajeConflicto(e)), valores);
		}
	}

	private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String filtroTexto = Html.param(req, "clienteId");
		String base = Html.esc(req.getContextPath() + "/web/comprobantes");
		String nuevo = Html.esc(req.getContextPath() + "/web/comprobantes/nuevo");
		StringBuilder html = new StringBuilder();
		html.append("<form method=\"get\" action=\"").append(base).append("\">")
			.append("<label for=\"clienteId\">Filtrar por id de cliente</label>")
			.append("<input id=\"clienteId\" name=\"clienteId\" value=\"").append(Html.esc(filtroTexto)).append("\">")
			.append("<button type=\"submit\">Filtrar</button> ")
			.append("<a class=\"boton\" href=\"").append(base).append("\">Quitar filtro</a> ")
			.append("<a class=\"boton\" href=\"").append(nuevo).append("\">Nuevo comprobante</a>")
			.append("</form>");

		Long filtro = null;
		if (filtroTexto != null) {
			try {
				filtro = Long.valueOf(filtroTexto);
			} catch (NumberFormatException e) {
				resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				html.append(Html.error("El id de cliente debe ser un número válido"));
				Html.enviar(req, resp, "Comprobantes", html.toString());
				return;
			}
		}

		html.append("<table><thead><tr>")
			.append("<th>Id</th><th>Cita</th><th>Cliente</th><th>Tipo</th><th>Serie</th>")
			.append("<th>Número</th><th>Fecha</th><th>Subtotal</th><th>IGV</th><th>Total</th><th>Estado</th>")
			.append("</tr></thead><tbody>");
		for (Comprobante c : dao.listar(filtro)) {
			html.append("<tr>")
				.append("<td>").append(Html.esc(c.getId())).append("</td>")
				.append("<td>").append(Html.esc(c.getCitaId())).append("</td>")
				.append("<td>").append(Html.esc(c.getClienteId())).append("</td>")
				.append("<td>").append(Html.esc(c.getTipo())).append("</td>")
				.append("<td>").append(Html.esc(c.getSerie())).append("</td>")
				.append("<td>").append(Html.esc(c.getNumero())).append("</td>")
				.append("<td>").append(Html.esc(c.getFecha())).append("</td>")
				.append("<td>").append(Html.esc(c.getSubtotal())).append("</td>")
				.append("<td>").append(Html.esc(c.getIgv())).append("</td>")
				.append("<td>").append(Html.esc(c.getTotal())).append("</td>")
				.append("<td>").append(Html.esc(c.getEstado())).append("</td>")
				.append("</tr>");
		}
		html.append("</tbody></table>");
		Html.enviar(req, resp, "Comprobantes", html.toString());
	}

	private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, String aviso,
			Map<String, String> v) throws IOException {
		String action = Html.esc(req.getContextPath() + "/web/comprobantes/nuevo");
		String volver = Html.esc(req.getContextPath() + "/web/comprobantes");
		String tipo = v.getOrDefault("tipo", "");

		StringBuilder html = new StringBuilder();
		if (aviso != null && !aviso.isEmpty()) {
			html.append(aviso);
		}
		html.append("<form method=\"post\" action=\"").append(action).append("\">")
			.append(campo("citaId", "Id de cita", v.get("citaId"), "number"))
			.append(campo("clienteId", "Id de cliente", v.get("clienteId"), "number"))
			.append("<label for=\"tipo\">Tipo</label>")
			.append("<select id=\"tipo\" name=\"tipo\">")
			.append("<option value=\"BOLETA\"").append("BOLETA".equals(tipo) ? " selected" : "").append(">BOLETA</option>")
			.append("<option value=\"FACTURA\"").append("FACTURA".equals(tipo) ? " selected" : "").append(">FACTURA</option>")
			.append("</select>")
			.append(campo("serie", "Serie (ej. B001 o F001)", v.get("serie"), "text"))
			.append(campo("numero", "Número", v.get("numero"), "number"))
			.append(campo("subtotal", "Subtotal", v.get("subtotal"), "text"))
			.append(campo("igv", "IGV", v.get("igv"), "text"))
			.append(campo("total", "Total", v.get("total"), "text"))
			.append("<button type=\"submit\">Guardar</button> ")
			.append("<a class=\"boton\" href=\"").append(volver).append("\">Cancelar</a>")
			.append("</form>");
		Html.enviar(req, resp, "Nuevo comprobante", html.toString());
	}

	private String campo(String nombre, String etiqueta, String valor, String tipoInput) {
		return "<label for=\"" + Html.esc(nombre) + "\">" + Html.esc(etiqueta) + "</label>"
			+ "<input id=\"" + Html.esc(nombre) + "\" name=\"" + Html.esc(nombre)
			+ "\" type=\"" + Html.esc(tipoInput) + "\" value=\"" + Html.esc(valor) + "\">";
	}

	private Map<String, String> valoresVacios() {
		Map<String, String> v = new LinkedHashMap<>();
		v.put("tipo", "BOLETA");
		return v;
	}

	private Map<String, String> leerValores(HttpServletRequest req) {
		Map<String, String> v = new LinkedHashMap<>();
		v.put("citaId", Html.param(req, "citaId"));
		v.put("clienteId", Html.param(req, "clienteId"));
		v.put("tipo", Html.param(req, "tipo"));
		v.put("serie", Html.param(req, "serie"));
		v.put("numero", Html.param(req, "numero"));
		v.put("subtotal", Html.param(req, "subtotal"));
		v.put("igv", Html.param(req, "igv"));
		v.put("total", Html.param(req, "total"));
		return v;
	}

	private Comprobante construirYValidar(Map<String, String> v) {
		Comprobante c = new Comprobante();
		c.setCitaId(parseLong(v.get("citaId"), "Falta el campo Cita", "Cita debe ser un número"));
		c.setClienteId(parseLong(v.get("clienteId"), "Falta el campo Cliente", "Cliente debe ser un número"));

		String tipo = v.get("tipo");
		if (tipo == null) {
			throw new IllegalArgumentException("Falta el campo Tipo");
		}
		if (!tipo.matches("BOLETA|FACTURA")) {
			throw new IllegalArgumentException("El tipo es BOLETA o FACTURA");
		}
		c.setTipo(tipo);

		String serie = v.get("serie");
		if (serie == null) {
			throw new IllegalArgumentException("Falta el campo Serie");
		}
		if (!serie.matches("[BF]\\d{3}")) {
			throw new IllegalArgumentException("La serie es B001 o F001");
		}
		c.setSerie(serie);

		Integer numero = parseInt(v.get("numero"), "Falta el campo Número", "Número debe ser un número entero");
		if (numero < 1) {
			throw new IllegalArgumentException("Número: mínimo 1");
		}
		c.setNumero(numero);

		BigDecimal subtotal = parseDecimal(v.get("subtotal"), "Falta el campo Subtotal", "Subtotal debe ser un número");
		if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Subtotal: no puede ser menor que 0.0");
		}
		c.setSubtotal(subtotal);

		BigDecimal igv = parseDecimal(v.get("igv"), "Falta el campo IGV", "IGV debe ser un número");
		if (igv.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("IGV: no puede ser menor que 0.0");
		}
		c.setIgv(igv);

		BigDecimal total = parseDecimal(v.get("total"), "Falta el campo Total", "Total debe ser un número");
		if (total.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Total: no puede ser menor que 0.0");
		}
		c.setTotal(total);

		return c;
	}

	private Long parseLong(String valor, String msgFalta, String msgFormato) {
		if (valor == null) {
			throw new IllegalArgumentException(msgFalta);
		}
		try {
			return Long.valueOf(valor);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(msgFormato);
		}
	}

	private Integer parseInt(String valor, String msgFalta, String msgFormato) {
		if (valor == null) {
			throw new IllegalArgumentException(msgFalta);
		}
		try {
			return Integer.valueOf(valor);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(msgFormato);
		}
	}

	private BigDecimal parseDecimal(String valor, String msgFalta, String msgFormato) {
		if (valor == null) {
			throw new IllegalArgumentException(msgFalta);
		}
		try {
			return new BigDecimal(valor);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(msgFormato);
		}
	}

	private String mensajeConflicto(DataIntegrityViolationException e) {
		Throwable causa = e.getMostSpecificCause();
		String detalle = causa == null || causa.getMessage() == null ? "" : causa.getMessage().toLowerCase();
		if (detalle.contains("fk_comprobantes_")) {
			return "No se pudo guardar: la cita o el cliente no existe";
		}
		return "Ya existe un comprobante con esa serie y número";
	}
}
