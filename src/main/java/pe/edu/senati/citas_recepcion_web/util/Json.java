package pe.edu.senati.citas_recepcion_web.util;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class Json {
    private final ObjectMapper mapper = new ObjectMapper();

    public Long idDeRuta(HttpServletRequest req) {
        String path = req.getPathInfo();
        if (path == null || path.length() < 2) {
            throw new IllegalArgumentException("Falta el ID en la ruta");
        }
        try {
            return Long.valueOf(path.substring(1));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El ID debe ser numérico", ex);
        }
    }

    public <T> T leer(HttpServletRequest req, Class<T> tipo) throws IOException {
        return mapper.readValue(req.getInputStream(), tipo);
    }

    public void enviar(HttpServletResponse resp, int codigo, Object objeto) throws IOException {
        resp.setStatus(codigo);
        resp.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(resp.getOutputStream(), objeto);
    }

    public void error(HttpServletResponse resp, int codigo, String mensaje) throws IOException {
        enviar(resp, codigo, java.util.Map.of("error", mensaje));
    }
}
