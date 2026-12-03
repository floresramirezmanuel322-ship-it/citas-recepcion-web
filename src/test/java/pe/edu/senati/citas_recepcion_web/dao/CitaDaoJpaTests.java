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
import pe.edu.senati.citas_recepcion_web.dto.CitaDTO;
import pe.edu.senati.citas_recepcion_web.dto.CitaNuevaDTO;

@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class CitaDaoJpaTests {

	@Autowired
	private CitaDao dao;

	@Test
	void listaBuscaCreaYCambiaEstadoDeCitas() {
		LocalDate fecha = LocalDate.now().plusDays(90);
		CitaDTO creadaTarde = dao.crear(cita(1L, 1L, 1L, fecha.atTime(15, 0)));
		CitaDTO creadaTemprano = dao.crear(cita(1L, 1L, 1L, fecha.atTime(9, 30)));
		dao.crear(cita(1L, 1L, 1L, fecha.plusDays(1).atTime(8, 0)));

		assertThat(creadaTarde.id()).isNotNull();
		assertThat(creadaTarde.estado()).isEqualTo("RESERVADA");
		assertThat(creadaTarde.valoracion()).isNull();
		assertThat(creadaTarde.cliente()).isNotBlank();
		assertThat(creadaTarde.terapista()).isNotBlank();
		assertThat(creadaTarde.servicio()).isNotBlank();

		assertThat(dao.buscar(creadaTarde.id()))
			.get()
			.satisfies(encontrada -> assertThat(encontrada.horaProgramada()).isEqualTo(fecha.atTime(15, 0)));
		assertThat(dao.buscar(Long.MAX_VALUE)).isEmpty();

		List<CitaDTO> delDia = dao.listar(fecha);
		assertThat(delDia)
			.extracting(CitaDTO::id)
			.containsExactly(creadaTemprano.id(), creadaTarde.id());

		assertThat(dao.cambiarEstado(creadaTarde.id(), "EN_ATENCION")).isTrue();
		assertThat(dao.buscar(creadaTarde.id()))
			.get()
			.satisfies(actualizada -> assertThat(actualizada.estado()).isEqualTo("EN_ATENCION"));
		assertThat(dao.cambiarEstado(Long.MAX_VALUE, "EN_ATENCION")).isFalse();
	}

	@Test
	void crearFallaEnFlushCuandoDuplicaTerapistaYRechazaReferenciasInexistentes() {
		LocalDateTime hora = LocalDate.now().plusDays(95).atTime(11, 0);
		dao.crear(cita(1L, 1L, 1L, hora));

		assertThatThrownBy(() -> dao.crear(cita(1L, 1L, 1L, hora)))
			.isInstanceOf(DataIntegrityViolationException.class);

		assertThatThrownBy(() -> dao.crear(cita(99999L, 1L, 1L, hora.plusHours(1))))
			.isInstanceOf(CitaRechazadaException.class)
			.hasMessage("No existe: revisa cliente, terapista o servicio");
	}

	private CitaNuevaDTO cita(Long clienteId, Long terapistaId, Long servicioId, LocalDateTime horaProgramada) {
		return new CitaNuevaDTO(clienteId, terapistaId, servicioId, horaProgramada);
	}
}
