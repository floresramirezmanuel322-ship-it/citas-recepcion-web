package pe.edu.senati.citas_recepcion_web.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.modelo.Cliente;

@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class ClienteDaoJpaTests {
	@Autowired
	private ClienteDao dao;

	@Test
	void listaBuscaCreaYActualizaClientes() {
		String dni = dniUnico();
		Cliente nuevo = cliente(dni, "Nombres iniciales");

		Cliente creado = dao.crear(nuevo);

		assertThat(creado.getId()).isNotNull();
		assertThat(dao.buscar(creado.getId()))
			.get()
			.satisfies(encontrado -> assertThat(encontrado.getDni()).isEqualTo(dni));
		assertThat(dao.listar(dni.substring(0, 4)))
			.extracting(Cliente::getDni)
			.contains(dni);

		assertThat(dao.actualizar(creado.getId(), cliente(dni, "Nombres actualizados"))).isTrue();
		assertThat(dao.buscar(creado.getId()))
			.get()
			.satisfies(encontrado -> assertThat(encontrado.getNombres()).isEqualTo("Nombres actualizados"));
		assertThat(dao.actualizar(Long.MAX_VALUE, nuevo)).isFalse();
	}

	@Test
	void crearFallaEnFlushCuandoElDniYaExiste() {
		String dni = dniUnico();
		dao.crear(cliente(dni, "Cliente original"));

		assertThatThrownBy(() -> dao.crear(cliente(dni, "Cliente duplicado")))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private Cliente cliente(String dni, String nombres) {
		Cliente cliente = new Cliente();
		cliente.setNombres(nombres);
		cliente.setApellidos("Prueba JPA");
		cliente.setDni(dni);
		cliente.setFechaNacimiento(LocalDate.of(1990, 1, 1));
		return cliente;
	}

	private String dniUnico() {
		return String.format("%08d", Math.floorMod(System.nanoTime(), 100_000_000L));
	}
}
