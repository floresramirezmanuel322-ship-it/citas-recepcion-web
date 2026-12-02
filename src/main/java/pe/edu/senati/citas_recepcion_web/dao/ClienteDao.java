package pe.edu.senati.citas_recepcion_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

/** El mismo DAO de la clase 1, con EntityManager y JPQL en lugar de SQL. */
@Repository
public class ClienteDao {
	@PersistenceContext
	private EntityManager em;

	public List<Cliente> listar(String dni) {
		if (dni == null || dni.isBlank()) {
			return em.createQuery(
				"SELECT c FROM Cliente c ORDER BY c.apellidos, c.nombres",
				Cliente.class).getResultList();
		}
		return em.createQuery(
			"SELECT c FROM Cliente c WHERE c.dni LIKE :dni ORDER BY c.apellidos, c.nombres",
			Cliente.class)
			.setParameter("dni", dni + "%")
			.getResultList();
	}

	public Optional<Cliente> buscar(Long id) {
		return Optional.ofNullable(em.find(Cliente.class, id));
	}

	@Transactional
	public Cliente crear(Cliente x) {
		x.setId(null);
		em.persist(x);
		em.flush();
		return x;
	}

	@Transactional
	public boolean actualizar(Long id, Cliente x) {
		Cliente actual = em.find(Cliente.class, id);
		if (actual == null) {
			return false;
		}
		actual.setNombres(x.getNombres());
		actual.setApellidos(x.getApellidos());
		actual.setDni(x.getDni());
		actual.setFechaNacimiento(x.getFechaNacimiento());
		actual.setTelefono(x.getTelefono());
		actual.setCorreo(x.getCorreo());
		em.flush();
		return true;
	}
}
