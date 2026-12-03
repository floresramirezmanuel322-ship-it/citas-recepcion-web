package pe.edu.senati.citas_recepcion_web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

@SpringBootTest
@ActiveProfiles("demo")
class ClienteSecondLevelCacheTests {
	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Test
	void reutilizaClienteDesdeLaCacheDeSegundoNivel() {
		SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
		Statistics statistics = sessionFactory.getStatistics();
		sessionFactory.getCache().evictEntityData(Cliente.class);
		statistics.clear();

		EntityManager primeraSesion = entityManagerFactory.createEntityManager();
		primeraSesion.getTransaction().begin();
		assertThat(primeraSesion.find(Cliente.class, 1L)).isNotNull();
		primeraSesion.getTransaction().commit();
		primeraSesion.close();
		assertThat(statistics.getSecondLevelCachePutCount()).isGreaterThan(0);

		long consultasAntes = statistics.getPrepareStatementCount();
		EntityManager segundaSesion = entityManagerFactory.createEntityManager();
		segundaSesion.getTransaction().begin();
		assertThat(segundaSesion.find(Cliente.class, 1L)).isNotNull();
		segundaSesion.getTransaction().commit();
		segundaSesion.close();

		assertThat(statistics.getSecondLevelCacheHitCount()).isGreaterThan(0);
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(consultasAntes);
	}
}
