package pe.edu.senati.citas_recepcion_web.dto;

import java.time.LocalDateTime;
import pe.edu.senati.citas_recepcion_web.modelo.Cita;

public record CitaDTO(
	Long id,
	LocalDateTime horaProgramada,
	String estado,
	Integer valoracion,
	String cliente,
	String terapista,
	String servicio
) {
	public static CitaDTO de(Cita x) {
		return new CitaDTO(
			x.getId(),
			x.getHoraProgramada(),
			x.getEstado(),
			x.getValoracion(),
			x.getCliente().getNombres() + " " + x.getCliente().getApellidos(),
			x.getTerapista().getNombres() + " " + x.getTerapista().getApellidos(),
			x.getServicio().getTitulo()
		);
	}
}
