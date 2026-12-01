package pe.edu.senati.citas_recepcion_web.dao;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_web.modelo.Cita;

/** DAO: todo el SQL de la tabla citas está aquí y en ningún otro lugar. */
@Repository
public class CitaDao {

	private final JdbcTemplate jdbc;

	public CitaDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Cómo se convierte una fila del resultado en un objeto Cita. */
	private static final RowMapper<Cita> FILA = (rs, numFila) -> {
		Cita x = new Cita();
		x.setId(rs.getLong("id"));
		x.setClienteId(rs.getObject("cliente_id", Long.class));
		x.setTerapistaId(rs.getObject("terapista_id", Long.class));
		x.setServicioId(rs.getObject("servicio_id", Long.class));
		x.setHoraProgramada(rs.getObject("hora_programada", LocalDateTime.class));
		x.setEstado(rs.getObject("estado", String.class));
		x.setValoracion(rs.getObject("valoracion", Integer.class));
		return x;
	};

	/** Las citas de un día: desde las 00:00 hasta antes de las 00:00 del día siguiente. */
	public List<Cita> listar(LocalDate fecha) {
		return jdbc.query(
			"SELECT * FROM citas WHERE hora_programada >= ? AND hora_programada < ? ORDER BY hora_programada",
			FILA,
			fecha.atStartOfDay(),
			fecha.plusDays(1).atStartOfDay());
	}

	public Optional<Cita> buscar(Long id) {
		return jdbc.query("SELECT * FROM citas WHERE id = ?", FILA, id).stream().findFirst();
	}

	/** INSERT con PreparedStatement y devuelve el registro con el id que generó la base. */
	public Cita crear(Cita x) {
		KeyHolder clave = new GeneratedKeyHolder();
		jdbc.update(con -> {
			PreparedStatement ps = con.prepareStatement(
				"INSERT INTO citas (cliente_id, terapista_id, servicio_id, hora_programada, estado, valoracion) "
					+ "VALUES (?, ?, ?, ?, 'RESERVADA', NULL)",
				new String[] {"id"});
			Object[] valores = {x.getClienteId(), x.getTerapistaId(), x.getServicioId(), x.getHoraProgramada()};
			for (int i = 0; i < valores.length; i++) {
				ps.setObject(i + 1, valores[i]);
			}
			return ps;
		}, clave);
		Number key = clave.getKey();
		if (key == null) {
			throw new IllegalStateException("La base de datos no devolvió el id de la cita");
		}
		x.setId(key.longValue());
		x.setEstado("RESERVADA");
		x.setValoracion(null);
		return x;
	}

	public boolean cambiarEstado(Long id, String valor) {
		return jdbc.update("UPDATE citas SET estado = ? WHERE id = ?", valor, id) == 1;
	}
}
