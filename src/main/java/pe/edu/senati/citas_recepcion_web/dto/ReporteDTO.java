package pe.edu.senati.citas_recepcion_web.dto;

import java.math.BigDecimal;

public record ReporteDTO(String nombre, Long cantidad, BigDecimal total) {
}
