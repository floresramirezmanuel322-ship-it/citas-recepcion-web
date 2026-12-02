package pe.edu.senati.citas_recepcion_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.modelo.Cita;

/** DAO: toda la persistencia de la tabla citas con EntityManager y JPQL. */
@Repository
public class CitaDao {

	@PersistenceContext
	private EntityManager em;

	/** Las citas de un día: desde las 00:00 hasta antes de las 00:00 del día siguiente. */
	public List<Cita> listar(LocalDate fecha) {
		return em.createQuery(
			"SELECT c FROM Cita c WHERE c.horaProgramada >= :desde AND c.horaProgramada < :hasta ORDER BY c.horaProgramada",
			Cita.class)
			.setParameter("desde", fecha.atStartOfDay())
			.setParameter("hasta", fecha.plusDays(1).atStartOfDay())
			.getResultList();
	}

	public Optional<Cita> buscar(Long id) {
		return Optional.ofNullable(em.find(Cita.class, id));
	}

	/** Inserta la cita con estado inicial RESERVADA y valoración nula, y hace flush para obtener el id generado. */
	@Transactional
	public Cita crear(Cita x) {
		x.setId(null);
		x.setEstado("RESERVADA");
		x.setValoracion(null);
		em.persist(x);
		em.flush();
		return x;
	}

	@Transactional
	public boolean cambiarEstado(Long id, String valor) {
		Cita actual = em.find(Cita.class, id);
		if (actual == null) {
			return false;
		}
		actual.setEstado(valor);
		em.flush();
		return true;
	}
}
