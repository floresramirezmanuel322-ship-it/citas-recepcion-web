package pe.edu.senati.citas_recepcion_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.dto.CitaDTO;
import pe.edu.senati.citas_recepcion_web.dto.CitaNuevaDTO;
import pe.edu.senati.citas_recepcion_web.dto.ReporteDTO;
import pe.edu.senati.citas_recepcion_web.modelo.Cita;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;
import pe.edu.senati.citas_recepcion_web.modelo.Servicio;
import pe.edu.senati.citas_recepcion_web.modelo.Terapista;

/** DAO: persistencia y consultas de citas con EntityManager. */
@Repository
public class CitaDao {

	@PersistenceContext
	private EntityManager em;

	/** Lista las citas del día junto con sus relaciones en una sola consulta. */
	@Transactional(readOnly = true)
	public List<CitaDTO> listar(LocalDate fecha) {
		return em.createQuery(
			"SELECT c FROM Cita c JOIN FETCH c.cliente JOIN FETCH c.terapista JOIN FETCH c.servicio "
				+ "WHERE c.horaProgramada >= :desde AND c.horaProgramada < :hasta ORDER BY c.horaProgramada",
			Cita.class)
			.setParameter("desde", fecha.atStartOfDay())
			.setParameter("hasta", fecha.plusDays(1).atStartOfDay())
			.getResultList()
			.stream()
			.map(CitaDTO::de)
			.toList();
	}

	@Transactional(readOnly = true)
	public Optional<CitaDTO> buscar(Long id) {
		return Optional.ofNullable(em.find(Cita.class, id)).map(CitaDTO::de);
	}

	@Transactional
	public CitaDTO crear(CitaNuevaDTO datos) {
		Cliente cliente = em.find(Cliente.class, datos.clienteId());
		Terapista terapista = em.find(Terapista.class, datos.terapistaId());
		Servicio servicio = em.find(Servicio.class, datos.servicioId());
		if (cliente == null || terapista == null || servicio == null) {
			throw new CitaRechazadaException(400, "No existe: revisa cliente, terapista o servicio");
		}

		Cita x = new Cita();
		x.setCliente(cliente);
		x.setTerapista(terapista);
		x.setServicio(servicio);
		x.setHoraProgramada(datos.horaProgramada());
		x.setEstado("RESERVADA");
		x.setValoracion(null);
		em.persist(x);
		em.flush();
		return CitaDTO.de(x);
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

	@Transactional(readOnly = true)
	public List<ReporteDTO> reporte() {
		List<?> filas = em.createNativeQuery("""
			SELECT CONCAT(r.nombres, ' ', r.apellidos), COUNT(*)
			FROM citas c
			JOIN recepcionistas r ON r.id = c.recepcionista_id
			GROUP BY r.id, r.nombres, r.apellidos
			ORDER BY 2 DESC
			""").getResultList();
		return filas.stream()
			.map(fila -> {
				Object[] columnas = (Object[]) fila;
				return new ReporteDTO(
					(String) columnas[0],
					((Number) columnas[1]).longValue(),
					null
				);
			})
			.toList();
	}
}
