package pe.edu.senati.citas_recepcion_web.dao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.modelo.Cita;

@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class CitaDaoJpaTests {

	@Autowired
	private CitaDao dao;

	@Test
	void listaBuscaCreaYCambiaEstadoDeCitas() {
		LocalDate fecha = LocalDate.now().plusDays(90);
		Cita tarde = cita(1L, 1L, 1L, fecha.atTime(15, 0));
		tarde.setId(999L);
		tarde.setEstado("ATENDIDA");
		tarde.setValoracion(5);

		Cita creadaTarde = dao.crear(tarde);
		Cita creadaTemprano = dao.crear(cita(1L, 1L, 1L, fecha.atTime(9, 30)));
		dao.crear(cita(1L, 1L, 1L, fecha.plusDays(1).atTime(8, 0)));

		assertThat(creadaTarde.getId()).isNotNull().isNotEqualTo(999L);
		assertThat(creadaTarde.getEstado()).isEqualTo("RESERVADA");
		assertThat(creadaTarde.getValoracion()).isNull();

		assertThat(dao.buscar(creadaTarde.getId()))
			.get()
			.satisfies(encontrada -> assertThat(encontrada.getHoraProgramada()).isEqualTo(fecha.atTime(15, 0)));
		assertThat(dao.buscar(Long.MAX_VALUE)).isEmpty();

		List<Cita> delDia = dao.listar(fecha);
		assertThat(delDia)
			.extracting(Cita::getId)
			.containsExactly(creadaTemprano.getId(), creadaTarde.getId());

		assertThat(dao.cambiarEstado(creadaTarde.getId(), "EN_ATENCION")).isTrue();
		assertThat(dao.buscar(creadaTarde.getId()))
			.get()
			.satisfies(actualizada -> assertThat(actualizada.getEstado()).isEqualTo("EN_ATENCION"));
		assertThat(dao.cambiarEstado(Long.MAX_VALUE, "EN_ATENCION")).isFalse();
	}

	@Test
	void crearFallaEnFlushCuandoDuplicaTerapistaYHoraOConFkInvalida() {
		LocalDateTime hora = LocalDate.now().plusDays(95).atTime(11, 0);
		dao.crear(cita(1L, 1L, 1L, hora));

		assertThatThrownBy(() -> dao.crear(cita(1L, 1L, 1L, hora)))
			.isInstanceOf(DataIntegrityViolationException.class);

		assertThatThrownBy(() -> dao.crear(cita(99999L, 1L, 1L, hora.plusHours(1))))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private Cita cita(Long clienteId, Long terapistaId, Long servicioId, LocalDateTime horaProgramada) {
		Cita c = new Cita();
		c.setClienteId(clienteId);
		c.setTerapistaId(terapistaId);
		c.setServicioId(servicioId);
		c.setHoraProgramada(horaProgramada);
		return c;
	}
}
