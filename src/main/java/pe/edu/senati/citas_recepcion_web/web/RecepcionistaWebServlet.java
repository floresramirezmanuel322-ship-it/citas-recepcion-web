package pe.edu.senati.citas_recepcion_web.web;

import java.io.IOException;
import java.util.List;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_recepcion_web.comun.Html;
import pe.edu.senati.citas_recepcion_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_recepcion_web.modelo.Recepcionista;

@WebServlet("/web/recepcionistas/*")
public class RecepcionistaWebServlet extends HttpServlet {
	private transient RecepcionistaDao dao;

	@Override
	public void init() throws ServletException {
		WebApplicationContext context = WebApplicationContextUtils
			.getRequiredWebApplicationContext(getServletContext());
		dao = context.getBean(RecepcionistaDao.class);
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String path = req.getPathInfo();
		if (path == null || path.isEmpty() || "/".equals(path)) {
			listar(req, resp);
		} else if ("/editar".equals(path)) {
			editar(req, resp);
		} else {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "Recepcionistas", Html.error("La ruta solicitada no existe."));
		}
	}

	private void listar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String turno = Html.param(req, "turno");
		if (turno != null && !List.of("MANANA", "TARDE").contains(turno)) {
			Html.enviar(req, resp, "RECEPCIONISTAS", Html.error("El turno debe ser MAÑANA o TARDE."));
			return;
		}
		List<Recepcionista> filas;
		try {
			filas = dao.listar(turno);
		} catch (RuntimeException ex) {
			Html.enviar(req, resp, "RECEPCIONISTAS", Html.error("No se pudo cargar la lista de recepcionistas."));
			return;
		}

		String contexto = req.getContextPath();
		StringBuilder html = new StringBuilder();
		html.append("<form method=\"get\" action=\"").append(Html.esc(contexto + "/web/recepcionistas")).append("\">")
			.append("<label for=\"turno\">Filtro por turno</label><select id=\"turno\" name=\"turno\">")
			.append("<option value=\"\">Todos</option>");
		for (String[] opcion : new String[][] {{"MANANA", "MAÑANA"}, {"TARDE", "TARDE"}}) {
			html.append("<option value=\"").append(opcion[0]).append("\"")
				.append(opcion[0].equals(turno) ? " selected" : "").append(">")
				.append(opcion[1]).append("</option>");
		}
		html.append("</select><button type=\"submit\">FILTRAR</button> ")
			.append("<a class=\"boton\" href=\"").append(Html.esc(contexto + "/web/recepcionistas"))
			.append("\">QUITAR FILTRO</a></form>")
			.append("<table><thead><tr><th>Id</th><th>Usuario</th><th>Nombres</th><th>Apellidos</th><th>DNI</th><th>Teléfono</th><th>Turno</th><th>Acción</th></tr></thead><tbody>");
		for (Recepcionista r : filas) {
			html.append("<tr><td>").append(Html.esc(r.getId())).append("</td><td>").append(Html.esc(r.getUsuarioId()))
				.append("</td><td>").append(Html.esc(r.getNombres())).append("</td><td>").append(Html.esc(r.getApellidos()))
				.append("</td><td>").append(Html.esc(r.getDni())).append("</td><td>").append(Html.esc(r.getTelefono()))
				.append("</td><td>").append(Html.esc(mostrarTurno(r.getTurno()))).append("</td><td><a class=\"boton\" href=\"")
				.append(Html.esc(contexto + "/recepcionistas/" + r.getId())).append("\">VER</a> <a class=\"boton\" href=\"")
				.append(Html.esc(contexto + "/web/recepcionistas/editar?id=" + r.getId())).append("\">EDITAR</a></td></tr>");
		}
		html.append("</tbody></table>");
		Html.enviar(req, resp, "RECEPCIONISTAS", html.toString());
	}

	private void editar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		final Long id;
		try {
			id = Html.id(req);
			if (id == null || id <= 0) throw new NumberFormatException();
		} catch (NumberFormatException ex) {
			resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			Html.enviar(req, resp, "Editar recepcionista", Html.error("Indica un ID numérico válido para editar."));
			return;
		}
		final Recepcionista r;
		try {
			r = dao.buscar(id).orElse(null);
		} catch (RuntimeException ex) {
			Html.enviar(req, resp, "Editar recepcionista", Html.error("No se pudo consultar la recepcionista."));
			return;
		}
		if (r == null) {
			resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
			Html.enviar(req, resp, "Editar recepcionista", Html.error("No existe una recepcionista con ese ID."));
			return;
		}

		StringBuilder html = new StringBuilder("<form id=\"edicion\">");
		campo(html, "Nombres", "nombres", r.getNombres(), true);
		campo(html, "Apellidos", "apellidos", r.getApellidos(), true);
		campo(html, "DNI", "dni", r.getDni(), true);
		campo(html, "Teléfono", "telefono", r.getTelefono(), false);
		html.append("<label for=\"turno\">Turno</label><select id=\"turno\" name=\"turno\" required>");
		for (String[] opcion : new String[][] {{"MANANA", "MAÑANA"}, {"TARDE", "TARDE"}}) {
			html.append("<option value=\"").append(opcion[0]).append("\"")
				.append(opcion[0].equals(r.getTurno()) ? " selected" : "").append(">")
				.append(opcion[1]).append("</option>");
		}
		String base = req.getContextPath();
		html.append("</select><button type=\"submit\">GUARDAR</button><a class=\"boton\" href=\"")
			.append(Html.esc(base + "/web/recepcionistas")).append("\">CANCELAR</a></form>")
			.append("<script>document.getElementById('edicion').addEventListener('submit', async function(e) {")
			.append("e.preventDefault(); const msg=document.getElementById('msg'); msg.textContent=''; msg.className='';")
			.append("try { const res=await fetch('").append(js(base + "/api/recepcionistas/" + id))
			.append("',{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify({telefono:this.elements.telefono.value.trim()||null,turno:this.elements.turno.value})});")
			.append("if(res.ok){location.href='").append(js(base + "/web/recepcionistas?ok=1")).append("';return;}")
			.append("let detalle='Error HTTP '+res.status; try{const cuerpo=await res.json();detalle=cuerpo.error||cuerpo.message||detalle;}catch(_){}")
			.append("if(res.status===401) detalle='La API respondió 401. Inicia sesión para guardar los cambios';")
			.append("msg.textContent=detalle;msg.className='error';")
			.append("}catch(_){msg.textContent='No se pudo conectar con la API.';msg.className='error';}});</script>");
		Html.enviar(req, resp, "Editar recepcionista", html.toString());
	}

	private static void campo(StringBuilder html, String etiqueta, String nombre, String valor, boolean readonly) {
		html.append("<label for=\"").append(nombre).append("\">").append(etiqueta).append("</label><input id=\"")
			.append(nombre).append("\" name=\"").append(nombre).append("\" value=\"").append(Html.esc(valor))
			.append("\" type=\"text\"").append(readonly ? " readonly" : "").append(">");
	}

	private static String mostrarTurno(String turno) {
		return "MANANA".equals(turno) ? "MAÑANA" : turno;
	}

	private static String js(String texto) {
		return texto.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\r", "\\r").replace("<", "\\x3C");
	}
}
