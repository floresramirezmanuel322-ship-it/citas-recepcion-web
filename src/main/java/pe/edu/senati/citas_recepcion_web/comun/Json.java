package pe.edu.senati.citas_recepcion_web.comun;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class Json {
	private final ObjectMapper mapper;

	public Json(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public <T> T leer(HttpServletRequest req, Class<T> tipo) {
		try {
			return mapper.readValue(req.getInputStream(), tipo);
		} catch (IOException e) {
			throw new IllegalArgumentException("El JSON enviado no es válido");
		}
	}

	public void enviar(HttpServletResponse resp, int estado, Object cuerpo) {
		try {
			resp.setStatus(estado);
			resp.setContentType("application/json");
			resp.setCharacterEncoding("UTF-8");
			mapper.writeValue(resp.getWriter(), cuerpo);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public void error(HttpServletResponse resp, int estado, String mensaje) {
		Map<String, Object> cuerpo = new LinkedHashMap<>();
		cuerpo.put("status", estado);
		cuerpo.put("message", mensaje);
		enviar(resp, estado, cuerpo);
	}

	public Long idDeRuta(HttpServletRequest req) {
		String[] partes = partes(req);
		if (partes.length == 0) {
			return null;
		}
		try {
			return Long.valueOf(partes[0]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("El id de la ruta debe ser un número");
		}
	}

	public String subruta(HttpServletRequest req) {
		String[] partes = partes(req);
		return partes.length > 1 ? partes[1] : null;
	}

	private String[] partes(HttpServletRequest req) {
		String info = req.getPathInfo();
		if (info == null || info.equals("/")) {
			return new String[0];
		}
		return info.substring(1).split("/");
	}
}
