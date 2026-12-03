package pe.edu.senati.citas_recepcion_web.modelo;

import java.math.BigDecimal;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidad de apoyo de solo lectura para las relaciones del módulo. */
@Entity
@Table(name = "servicios")
public class Servicio {
	@Id
	private Long id;
	private String titulo;
	private BigDecimal costo;
	private Integer duracion;

	public Long getId() { return id; }
	public String getTitulo() { return titulo; }
	public BigDecimal getCosto() { return costo; }
	public Integer getDuracion() { return duracion; }
}
