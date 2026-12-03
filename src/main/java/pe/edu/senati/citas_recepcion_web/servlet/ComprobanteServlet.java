package pe.edu.senati.citas_recepcion_web.servlet;

import java.math.BigDecimal;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.dao.ComprobanteDao;
import pe.edu.senati.citas_recepcion_web.dto.PagoDTO;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;

/**
 * Servlet de comprobantes:
 * GET  /api/comprobantes?clienteId=..
 * GET  /api/comprobantes/{id}
 * POST /api/comprobantes
 * GET  /api/comprobantes/resumen      NUEVO
 * GET  /api/comprobantes/{id}/pagos   NUEVO
 * POST /api/comprobantes/{id}/pagos   NUEVO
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
            if ("/resumen".equals(req.getPathInfo())) {
                json.enviar(resp, 200, dao.resumen());
                return;
            }
            Long id = json.idDeRuta(req);
            if (id == null) {
                Long filtro = req.getParameter("clienteId") == null ? null : Long.valueOf(req.getParameter("clienteId"));
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            if ("pagos".equals(json.subruta(req))) {
                if (dao.buscar(id).isEmpty()) {
                    json.error(resp, 404, "No existe el comprobante " + id);
                } else {
                    json.enviar(resp, 200, dao.pagos(id));
                }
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
            Long id = json.idDeRuta(req);
            if (id != null && "pagos".equals(json.subruta(req))) {
                PagoDTO datos = json.leer(req, PagoDTO.class);
                validarPago(datos);
                dao.agregarPago(id, datos).ifPresentOrElse(
                    a -> json.enviar(resp, 201, a),
                    () -> json.error(resp, 404, "No existe el comprobante " + id));
                return;
            }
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
        if (comprobante.getTipo() != null && !comprobante.getTipo().matches("BOLETA|FACTURA")) {
            throw new IllegalArgumentException("El tipo es BOLETA o FACTURA");
        }
        if (comprobante.getSerie() == null || comprobante.getSerie().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Serie");
        }
        if (comprobante.getSerie() != null && !comprobante.getSerie().matches("[BF]\\d{3}")) {
            throw new IllegalArgumentException("La serie es B001 o F001");
        }
        if (comprobante.getNumero() == null) {
            throw new IllegalArgumentException("Falta el campo Número");
        }
        if (comprobante.getNumero() != null && comprobante.getNumero() < 1) {
            throw new IllegalArgumentException("Número: mínimo 1");
        }
        if (comprobante.getSubtotal() == null) {
            throw new IllegalArgumentException("Falta el campo Subtotal");
        }
        if (comprobante.getSubtotal() != null && comprobante.getSubtotal().compareTo(new BigDecimal("0.0")) < 0) {
            throw new IllegalArgumentException("Subtotal: no puede ser menor que 0.0");
        }
        if (comprobante.getIgv() == null) {
            throw new IllegalArgumentException("Falta el campo IGV");
        }
        if (comprobante.getIgv() != null && comprobante.getIgv().compareTo(new BigDecimal("0.0")) < 0) {
            throw new IllegalArgumentException("IGV: no puede ser menor que 0.0");
        }
        if (comprobante.getTotal() == null) {
            throw new IllegalArgumentException("Falta el campo Total");
        }
        if (comprobante.getTotal() != null && comprobante.getTotal().compareTo(new BigDecimal("0.0")) < 0) {
            throw new IllegalArgumentException("Total: no puede ser menor que 0.0");
        }
    }

    private void validarPago(PagoDTO datos) {
        if (datos.metodo() == null || datos.metodo().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Método");
        }
        if (datos.metodo() != null && !datos.metodo().matches("EFECTIVO|TARJETA|YAPE|PLIN")) {
            throw new IllegalArgumentException("El método es EFECTIVO, TARJETA, YAPE o PLIN");
        }
        if (datos.monto() == null) {
            throw new IllegalArgumentException("Falta el campo Monto");
        }
        if (datos.monto() != null && datos.monto().compareTo(new BigDecimal("0.01")) < 0) {
            throw new IllegalArgumentException("Monto: no puede ser menor que 0.01");
        }
        if (datos.nroOperacion() != null && datos.nroOperacion().length() > 30) {
            throw new IllegalArgumentException("N.º de operación: máximo 30 caracteres");
        }
    }
}