package pe.edu.senati.citas_recepcion_web.dao;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

@Repository
public class ClienteDao {
	private final JdbcTemplate jdbc;

	public ClienteDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	private static final RowMapper<Cliente> FILA = (rs, numFila) -> {
		Cliente x = new Cliente();
		x.setId(rs.getLong("id"));
		x.setNombres(rs.getObject("nombres", String.class));
		x.setApellidos(rs.getObject("apellidos", String.class));
		x.setDni(rs.getObject("dni", String.class));
		java.sql.Date fecha = rs.getDate("fecha_nacimiento");
		x.setFechaNacimiento(fecha == null ? null : fecha.toLocalDate());
		x.setTelefono(rs.getObject("telefono", String.class));
		x.setCorreo(rs.getObject("correo", String.class));
		return x;
	};

	public List<Cliente> listar(String dni) {
		if (dni == null || dni.isBlank()) {
			return jdbc.query("SELECT * FROM clientes ORDER BY apellidos, nombres", FILA);
		}
		return jdbc.query("SELECT * FROM clientes WHERE dni LIKE ? ORDER BY apellidos, nombres",
			FILA, dni + "%");
	}

	public Optional<Cliente> buscar(Long id) {
		return jdbc.query("SELECT * FROM clientes WHERE id = ?", FILA, id).stream().findFirst();
	}

	public Cliente crear(Cliente x) {
		KeyHolder clave = new GeneratedKeyHolder();
		jdbc.update(con -> {
			PreparedStatement ps = con.prepareStatement(
				"INSERT INTO clientes (nombres, apellidos, dni, fecha_nacimiento, telefono, correo) "
					+ "VALUES (?, ?, ?, ?, ?, ?)", new String[] {"id"});
			Object[] valores = {x.getNombres(), x.getApellidos(), x.getDni(),
				x.getFechaNacimiento(), x.getTelefono(), x.getCorreo()};
			for (int i = 0; i < valores.length; i++) {
				ps.setObject(i + 1, valores[i]);
			}
			return ps;
		}, clave);
		Number key = clave.getKey();
		if (key == null) {
			throw new IllegalStateException("La base de datos no devolvio el id del cliente");
		}
		x.setId(key.longValue());
		return x;
	}

	public boolean actualizar(Long id, Cliente x) {
		return jdbc.update(
			"UPDATE clientes SET nombres = ?, apellidos = ?, dni = ?, fecha_nacimiento = ?, "
				+ "telefono = ?, correo = ? WHERE id = ?",
			x.getNombres(), x.getApellidos(), x.getDni(), x.getFechaNacimiento(),
			x.getTelefono(), x.getCorreo(), id) == 1;
	}
}
