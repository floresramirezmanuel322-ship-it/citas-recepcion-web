package pe.edu.senati.citas_recepcion_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.dao.ComprobanteDao;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;

/**
 * Servlet de comprobantes:
 * GET /api/comprobantes?clienteId=...
 * GET /api/comprobantes/{id}
 * POST /api/comprobantes
 */
@WebServlet("/api/comprobantes/*")
public class ComprobanteServlet extends HttpServlet {

	private final ComprobanteDao dao;
	private final Json json;

	public ComprobanteServlet(ComprobanteDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				String clienteIdParam = req.getParameter("clienteId");
				Long filtro = (clienteIdParam == null || clienteIdParam.isBlank())
					? null
					: Long.valueOf(clienteIdParam);
				json.enviar(resp, 200, dao.listar(filtro));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
				comprobante -> json.enviar(resp, 200, comprobante),
				() -> json.error(resp, 404, "No existe el comprobante " + id));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Comprobante comprobante = json.leer(req, Comprobante.class);
			validar(comprobante);
			json.enviar(resp, 201, dao.crear(comprobante));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "Ya existe un comprobante con esa serie y número");
		}
	}

	/** Con Servlets las validaciones se escriben a mano. */
	private void validar(Comprobante comprobante) {
		if (comprobante.getCitaId() == null) {
			throw new IllegalArgumentException("Falta el campo Cita");
		}
		if (comprobante.getClienteId() == null) {
			throw new IllegalArgumentException("Falta el campo Cliente");
		}
		if (comprobante.getTipo() == null || comprobante.getTipo().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Tipo");
		}
		if (!comprobante.getTipo().matches("BOLETA|FACTURA")) {
			throw new IllegalArgumentException("El tipo es BOLETA o FACTURA");
		}
		if (comprobante.getSerie() == null || comprobante.getSerie().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Serie");
		}
		if (!comprobante.getSerie().matches("[BF]\\d{3}")) {
			throw new IllegalArgumentException("La serie es B001 o F001");
		}
		if (comprobante.getNumero() == null) {
			throw new IllegalArgumentException("Falta el campo Número");
		}
		if (comprobante.getNumero() < 1) {
			throw new IllegalArgumentException("Número: mínimo 1");
		}
		if (comprobante.getSubtotal() == null) {
			throw new IllegalArgumentException("Falta el campo Subtotal");
		}
		if (comprobante.getSubtotal().compareTo(new BigDecimal("0.0")) < 0) {
			throw new IllegalArgumentException("Subtotal: no puede ser menor que 0.0");
		}
		if (comprobante.getIgv() == null) {
			throw new IllegalArgumentException("Falta el campo IGV");
		}
		if (comprobante.getIgv().compareTo(new BigDecimal("0.0")) < 0) {
			throw new IllegalArgumentException("IGV: no puede ser menor que 0.0");
		}
		if (comprobante.getTotal() == null) {
			throw new IllegalArgumentException("Falta el campo Total");
		}
		if (comprobante.getTotal().compareTo(new BigDecimal("0.0")) < 0) {
			throw new IllegalArgumentException("Total: no puede ser menor que 0.0");
		}
	}
}
