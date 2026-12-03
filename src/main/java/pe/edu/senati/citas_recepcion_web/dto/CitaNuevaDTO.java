package pe.edu.senati.citas_recepcion_web.dto;

import java.time.LocalDateTime;

public record CitaNuevaDTO(Long clienteId, Long terapistaId, Long servicioId, LocalDateTime horaProgramada) {
}
