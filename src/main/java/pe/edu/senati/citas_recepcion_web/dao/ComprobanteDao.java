package pe.edu.senati.citas_recepcion_web.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;

/** DAO: todo el SQL de la tabla comprobantes está aquí y en ningún otro lugar. */
@Repository
public class ComprobanteDao {

	private final JdbcTemplate jdbc;

	public ComprobanteDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	/** Cómo se convierte una fila del resultado en un objeto Comprobante. */
	private static final RowMapper<Comprobante> FILA = (rs, numFila) -> {
		Comprobante x = new Comprobante();
		x.setId(rs.getLong("id"));
		x.setCitaId(rs.getObject("cita_id", Long.class));
		x.setClienteId(rs.getObject("cliente_id", Long.class));
		x.setTipo(rs.getObject("tipo", String.class));
		x.setSerie(rs.getObject("serie", String.class));
		x.setNumero(rs.getObject("numero", Integer.class));
		x.setFecha(rs.getObject("fecha", LocalDateTime.class));
		x.setSubtotal(rs.getObject("subtotal", BigDecimal.class));
		x.setIgv(rs.getObject("igv", BigDecimal.class));
		x.setTotal(rs.getObject("total", BigDecimal.class));
		x.setEstado(rs.getObject("estado", String.class));
		return x;
	};

	/** Todos, o solo los de ?clienteId=... */
	public List<Comprobante> listar(Long clienteId) {
		if (clienteId == null) {
			return jdbc.query("SELECT * FROM comprobantes ORDER BY fecha DESC", FILA);
		}
		return jdbc.query("SELECT * FROM comprobantes WHERE cliente_id = ? ORDER BY fecha DESC", FILA, clienteId);
	}

	public Optional<Comprobante> buscar(Long id) {
		return jdbc.query("SELECT * FROM comprobantes WHERE id = ?", FILA, id).stream().findFirst();
	}

	/** INSERT con PreparedStatement y devuelve el registro con el id que generó la base. */
	public Comprobante crear(Comprobante x) {
		KeyHolder clave = new GeneratedKeyHolder();
		jdbc.update(con -> {
			PreparedStatement ps = con.prepareStatement(
				"INSERT INTO comprobantes (cita_id, cliente_id, tipo, serie, numero, fecha, subtotal, igv, total, estado) "
					+ "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, ?, ?, 'EMITIDO')",
				new String[] {"id"});
			Object[] valores = {x.getCitaId(), x.getClienteId(), x.getTipo(), x.getSerie(), x.getNumero(),
				x.getSubtotal(), x.getIgv(), x.getTotal()};
			for (int i = 0; i < valores.length; i++) {
				ps.setObject(i + 1, valores[i]);
			}
			return ps;
		}, clave);
		Number key = clave.getKey();
		if (key == null) {
			throw new IllegalStateException("La base de datos no devolvió el id del comprobante");
		}
		x.setId(key.longValue());
		x.setFecha(LocalDateTime.now());
		x.setEstado("EMITIDO");
		return x;
	}
}
