package pe.edu.senati.citas_recepcion_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_recepcion_web.comun.Json;
import pe.edu.senati.citas_recepcion_web.dao.ClienteDao;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

@WebServlet("/api/clientes/*")
public class ClienteServlet extends HttpServlet {
	private final ClienteDao dao;
	private final Json json;

	public ClienteServlet(ClienteDao dao, Json json) {
		this.dao = dao;
		this.json = json;
	}

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.enviar(resp, 200, dao.listar(req.getParameter("dni")));
				return;
			}
			dao.buscar(id).ifPresentOrElse(
				cliente -> json.enviar(resp, 200, cliente),
				() -> json.error(resp, 404, "No existe el cliente " + id));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Cliente cliente = json.leer(req, Cliente.class);
			validar(cliente);
			json.enviar(resp, 201, dao.crear(cliente));
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "Ya existe un cliente con ese DNI");
		}
	}

	@Override
	protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
		try {
			Long id = json.idDeRuta(req);
			if (id == null) {
				json.error(resp, 400, "Falta el id en la ruta: /api/clientes/{id}");
				return;
			}
			Cliente cliente = json.leer(req, Cliente.class);
			validar(cliente);
			if (!dao.actualizar(id, cliente)) {
				json.error(resp, 404, "No existe el cliente " + id);
				return;
			}
			json.enviar(resp, 200, dao.buscar(id).orElseThrow());
		} catch (IllegalArgumentException e) {
			json.error(resp, 400, e.getMessage());
		} catch (DataIntegrityViolationException e) {
			json.error(resp, 409, "Ya existe un cliente con ese DNI");
		}
	}

	private void validar(Cliente cliente) {
		if (cliente.getNombres() == null || cliente.getNombres().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Nombres");
		}
		if (cliente.getNombres().length() > 60) {
			throw new IllegalArgumentException("Nombres: máximo 60 caracteres");
		}
		if (cliente.getApellidos() == null || cliente.getApellidos().isBlank()) {
			throw new IllegalArgumentException("Falta el campo Apellidos");
		}
		if (cliente.getApellidos().length() > 60) {
			throw new IllegalArgumentException("Apellidos: máximo 60 caracteres");
		}
		if (cliente.getDni() == null || cliente.getDni().isBlank()) {
			throw new IllegalArgumentException("Falta el campo DNI");
		}
		if (!cliente.getDni().matches("\\d{8}")) {
			throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
		}
		if (cliente.getFechaNacimiento() == null) {
			throw new IllegalArgumentException("Falta el campo Fecha de nacimiento");
		}
		if (!cliente.getFechaNacimiento().isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("Fecha de nacimiento: debe ser una fecha pasada");
		}
		if (cliente.getTelefono() != null && cliente.getTelefono().length() > 15) {
			throw new IllegalArgumentException("Teléfono: máximo 15 caracteres");
		}
		if (cliente.getCorreo() != null && cliente.getCorreo().length() > 100) {
			throw new IllegalArgumentException("Correo: máximo 100 caracteres");
		}
		if (cliente.getCorreo() != null
			&& !cliente.getCorreo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new IllegalArgumentException("Correo: no es un correo válido");
		}
	}
}
