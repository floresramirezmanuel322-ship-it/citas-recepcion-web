package pe.edu.senati.citas_recepcion_web.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_recepcion_web.modelo.Recepcionista;

@Repository
public class RecepcionistaDao {
    private static final RowMapper<Recepcionista> MAPPER = RecepcionistaDao::mapear;
    private final JdbcTemplate jdbc;

    public RecepcionistaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Recepcionista> listar(String turno) {
        if (turno == null) {
            return jdbc.query("SELECT * FROM recepcionistas ORDER BY apellidos, nombres", MAPPER);
        }
        return jdbc.query("SELECT * FROM recepcionistas WHERE turno = ? ORDER BY apellidos, nombres", MAPPER, turno);
    }

    public Optional<Recepcionista> buscar(Long id) {
        return jdbc.query("SELECT * FROM recepcionistas WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    public boolean actualizar(Long id, Recepcionista x) {
        return jdbc.update("UPDATE recepcionistas SET telefono = ?, turno = ? WHERE id = ?",
                x.getTelefono(), x.getTurno(), id) > 0;
    }

    private static Recepcionista mapear(ResultSet rs, int row) throws SQLException {
        Recepcionista x = new Recepcionista();
        x.setId(rs.getLong("id"));
        x.setUsuarioId(rs.getLong("usuario_id"));
        x.setNombres(rs.getString("nombres"));
        x.setApellidos(rs.getString("apellidos"));
        x.setDni(rs.getString("dni"));
        x.setTelefono(rs.getString("telefono"));
        x.setTurno(rs.getString("turno"));
        return x;
    }
}
