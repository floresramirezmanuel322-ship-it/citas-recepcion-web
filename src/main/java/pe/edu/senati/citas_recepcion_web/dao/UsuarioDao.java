package pe.edu.senati.citas_recepcion_web.dao;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioLogin;

/** DAO: consultas de autenticación sobre usuarios y roles. */
@Repository
public class UsuarioDao {

	private final JdbcTemplate jdbc;

	public UsuarioDao(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Optional<UsuarioLogin> buscarPorEmail(String email) {
		return jdbc.query("""
			SELECT u.id, u.email, u.password, u.activo, r.nombre AS rol
			FROM usuarios u JOIN roles r ON r.id = u.rol_id
			WHERE u.email = ?
			""",
			(rs, n) -> new UsuarioLogin(
				rs.getLong("id"),
				rs.getString("email"),
				rs.getString("password"),
				rs.getBoolean("activo"),
				rs.getString("rol")),
			email).stream().findFirst();
	}
}
