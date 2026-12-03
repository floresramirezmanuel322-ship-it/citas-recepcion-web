package pe.edu.senati.citas_recepcion_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.dao.CitaDao;
import pe.edu.senati.citas_recepcion_web.dao.CitaRechazadaException;
import pe.edu.senati.citas_recepcion_web.dto.CitaDTO;
import pe.edu.senati.citas_recepcion_web.dto.CitaNuevaDTO;

/**
 * Servlet de citas:
 * GET  /api/citas?fecha=AAAA-MM-DD
 * GET  /api/citas/{id}
 * GET  /api/citas/atenciones
 * POST /api/citas
 * PUT  /api/citas/{id}/iniciar
 */
@WebServlet("/api/citas/*")
public class CitaServlet extends HttpServlet {

	private final CitaDao dao;
	private final Json json;

	public CitaServlet(CitaDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			if ("/atenciones".equals(req.getPathInfo())) {
				json.enviar(resp, 200, dao.reporte());
				return;
			}
			Long id = json.idDeRuta(req);
			if (id == null) {
				String fechaParam = req.getParameter("fecha");
				LocalDate filtro = (fechaParam == null || fechaParam.isBlank())
					? LocalDate.now()
					: LocalDate.parse(fechaParam);
				json.enviar(resp, 200, dao.listar(filtro));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
				cita -> json.enviar(resp, 200, cita),
				() -> json.error(resp, 404, "No existe la cita " + id));
		} catch (DateTimeParseException e) {
			json.error(resp, 400, "La fecha debe tener el formato AAAA-MM-DD");
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
		try {
			CitaNuevaDTO datos = json.leer(req, CitaNuevaDTO.class);
			validar(datos);
			json.enviar(resp, 201, dao.crear(datos));
		} catch (CitaRechazadaException e) {
			json.error(resp, e.getStatus(), e.getMessage());
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, mensajeConflicto(e));
		}
	}

	@Override
	protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.error(resp, 400, "Falta el id en la ruta: /api/citas/{id}");
				return;
			}
			if ("iniciar".equals(json.subruta(req))) {
				CitaDTO actual = dao.buscar(id).orElse(null);
				if (actual == null) {
					json.error(resp, 404, "No existe la cita " + id);
				} else if (!"RESERVADA".equals(actual.estado())) {
					json.error(resp, 409, "Solo se puede iniciar si está RESERVADA; está " + actual.estado());
				} else {
					dao.cambiarEstado(id, "EN_ATENCION");
					json.enviar(resp, 200, dao.buscar(id).orElseThrow());
				}
				return;
			}
			json.error(resp, 404, "Usa PUT /api/citas/{id}/iniciar");
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	private String mensajeConflicto(DataIntegrityViolationException e) {
		Throwable causa = e.getMostSpecificCause();
		String detalle = causa == null || causa.getMessage() == null ? "" : causa.getMessage().toLowerCase();
		if (detalle.contains("fk_citas_")) {
			return "No se pudo registrar la cita: cliente, terapista o servicio no existe";
		}
		return "El terapista ya tiene una cita a esa hora";
	}

	private void validar(CitaNuevaDTO datos) {
		if (datos == null) {
			throw new IllegalArgumentException("Falta el cuerpo de la cita");
		}
		if (datos.clienteId() == null) {
			throw new IllegalArgumentException("Falta el campo Cliente");
		}
		if (datos.terapistaId() == null) {
			throw new IllegalArgumentException("Falta el campo Terapista");
		}
		if (datos.servicioId() == null) {
			throw new IllegalArgumentException("Falta el campo Servicio");
		}
		if (datos.horaProgramada() == null) {
			throw new IllegalArgumentException("Falta el campo Fecha y hora");
		}
		if (!datos.horaProgramada().isAfter(LocalDateTime.now())) {
			throw new IllegalArgumentException("Fecha y hora: debe ser en el futuro");
		}
	}
}
