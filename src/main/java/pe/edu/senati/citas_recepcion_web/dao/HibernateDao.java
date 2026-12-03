package pe.edu.senati.citas_recepcion_web.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.Map;
import org.hibernate.CacheMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

/** Lo propio de Hibernate (fuera del estándar JPA): se obtiene con unwrap. */
@Repository
public class HibernateDao {
	@PersistenceContext
	private EntityManager em;

	private Statistics estadisticas() {
		return em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
	}

	public Map<String, Object> resumen() {
		Statistics st = estadisticas();
		Map<String, Object> datos = new LinkedHashMap<>();
		datos.put("consultasSql", st.getPrepareStatementCount());
		datos.put("entidadesCargadas", st.getEntityLoadCount());
		datos.put("cache2Aciertos", st.getSecondLevelCacheHitCount());
		datos.put("cache2Fallos", st.getSecondLevelCacheMissCount());
		datos.put("cache2Guardados", st.getSecondLevelCachePutCount());
		return datos;
	}

	public void reiniciar() {
		estadisticas().clear();
	}

	@Transactional(readOnly = true)
	public Map<String, Object> primerNivel(Long id) {
		em.getEntityManagerFactory().getCache().evict(Cliente.class, id);
		Session session = em.unwrap(Session.class);
		session.setCacheMode(CacheMode.IGNORE);
		Statistics st = estadisticas();
		long antes = st.getPrepareStatementCount();
		Cliente a = em.find(Cliente.class, id);
		Cliente b = em.find(Cliente.class, id);
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				em.getEntityManagerFactory().getCache().evict(Cliente.class, id);
			}
		});

		Map<String, Object> datos = new LinkedHashMap<>();
		datos.put("mismoObjeto", a == b);
		datos.put("consultasSql", st.getPrepareStatementCount() - antes);
		return datos;
	}
}
