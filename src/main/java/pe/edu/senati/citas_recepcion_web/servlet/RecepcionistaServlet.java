package pe.edu.senati.citas_recepcion_web.servlet;

import java.io.IOException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_recepcion_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_recepcion_web.modelo.Recepcionista;
import pe.edu.senati.citas_recepcion_web.util.Json;

@WebServlet("/api/recepcionistas/*")
public class RecepcionistaServlet extends HttpServlet {
    private transient RecepcionistaDao dao;
    private final Json json = new Json();

    @Override
    public void init() throws ServletException {
        WebApplicationContext context = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());
        dao = context.getBean(RecepcionistaDao.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/") || path.isEmpty()) {
            json.enviar(resp, 200, dao.listar(req.getParameter("turno")));
            return;
        }
        try {
            String[] segmentos = path.substring(1).split("/");
            Long id = Long.valueOf(segmentos[0]);
            if (segmentos.length == 2 && segmentos[1].equals("cuenta")) {
                var cuenta = dao.cuenta(id);
                if (cuenta.isPresent()) json.enviar(resp, 200, cuenta.get());
                else json.error(resp, 404, "Recepcionista no encontrada");
                return;
            }
            var found = dao.buscar(id);
            if (found.isPresent()) json.enviar(resp, 200, found.get());
            else json.error(resp, 404, "Recepcionista no encontrada");
        } catch (NumberFormatException ex) {
            json.error(resp, 400, ex.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        final Long id;
        final Recepcionista datos;
        try {
            id = json.idDeRuta(req);
            datos = json.leer(req, Recepcionista.class);
        } catch (IllegalArgumentException | IOException ex) {
            json.error(resp, 400, "ID o JSON inválido");
            return;
        }

        if (datos == null || datos.getTurno() == null || datos.getTurno().isBlank()
                || !(datos.getTurno().equals("MANANA") || datos.getTurno().equals("TARDE"))
                || (datos.getTelefono() != null && datos.getTelefono().length() > 15)) {
            json.error(resp, 400, "Teléfono inválido o turno obligatorio (MANANA/TARDE)");
            return;
        }
        if (dao.buscar(id).isEmpty()) {
            json.error(resp, 404, "Recepcionista no encontrada");
            return;
        }
        try {
            if (!dao.actualizar(id, datos)) {
                json.error(resp, 404, "Recepcionista no encontrada");
                return;
            }
            json.enviar(resp, 200, dao.buscar(id).orElseThrow());
        } catch (DataIntegrityViolationException ex) {
            json.error(resp, 409, "Conflicto de integridad de datos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
