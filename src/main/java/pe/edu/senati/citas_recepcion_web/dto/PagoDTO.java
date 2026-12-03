package pe.edu.senati.citas_recepcion_web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Lo que se envía en el JSON: sin el objeto Comprobante (evita el ciclo comprobante -> pago -> comprobante...). */
public record PagoDTO(Long id, String metodo, BigDecimal monto, LocalDateTime fecha, String nroOperacion) {
}