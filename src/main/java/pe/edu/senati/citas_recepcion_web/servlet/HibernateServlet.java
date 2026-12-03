package pe.edu.senati.citas_recepcion_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.dao.HibernateDao;

/**
 * GET /api/hibernate/estadisticas reports SQL and cache statistics.
 * DELETE /api/hibernate/estadisticas resets the counters.
 * GET /api/hibernate/primer-nivel?id=1 demonstrates the first-level cache.
 */
@WebServlet("/api/hibernate/*")
public class HibernateServlet extends HttpServlet {
	private final HibernateDao dao;
	private final Json json;

	public HibernateServlet(HibernateDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		String ruta = req.getPathInfo();
		if ("/estadisticas".equals(ruta)) {
			json.enviar(resp, HttpServletResponse.SC_OK, dao.resumen());
		} else if ("/primer-nivel".equals(ruta)) {
			try {
				String idParam = req.getParameter("id");
				Long id = idParam == null ? 1L : Long.valueOf(idParam);
				json.enviar(resp, HttpServletResponse.SC_OK, dao.primerNivel(id));
			} catch (NumberFormatException e) {
				json.error(resp, HttpServletResponse.SC_BAD_REQUEST, "El id debe ser un número válido");
			}
		} else {
			json.error(resp, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
		}
	}

	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
		if (!"/estadisticas".equals(req.getPathInfo())) {
			json.error(resp, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada");
			return;
		}
		dao.reiniciar();
		resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
	}
}
