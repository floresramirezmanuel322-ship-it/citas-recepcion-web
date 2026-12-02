package pe.edu.senati.citas_recepcion_web.modelo;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidad JPA: una fila de la tabla citas. */
@Entity
@Table(name = "citas")
public class Cita {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "cliente_id", nullable = false)
	private Long clienteId;

	@Column(name = "terapista_id", nullable = false)
	private Long terapistaId;

	@Column(name = "servicio_id", nullable = false)
	private Long servicioId;

	@Column(name = "hora_programada", nullable = false)
	private LocalDateTime horaProgramada;

	@Column(nullable = false, length = 12)
	private String estado;

	@Column
	private Integer valoracion;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getClienteId() { return clienteId; }
	public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
	public Long getTerapistaId() { return terapistaId; }
	public void setTerapistaId(Long terapistaId) { this.terapistaId = terapistaId; }
	public Long getServicioId() { return servicioId; }
	public void setServicioId(Long servicioId) { this.servicioId = servicioId; }
	public LocalDateTime getHoraProgramada() { return horaProgramada; }
	public void setHoraProgramada(LocalDateTime horaProgramada) { this.horaProgramada = horaProgramada; }
	public String getEstado() { return estado; }
	public void setEstado(String estado) { this.estado = estado; }
	public Integer getValoracion() { return valoracion; }
	public void setValoracion(Integer valoracion) { this.valoracion = valoracion; }
}
