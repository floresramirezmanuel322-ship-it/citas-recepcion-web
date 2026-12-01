package pe.edu.senati.citas_recepcion_web.modelo;

import java.time.LocalDateTime;

/** Una fila de la tabla citas. */
public class Cita {

	private Long id;
	private Long clienteId;
	private Long terapistaId;
	private Long servicioId;
	private LocalDateTime horaProgramada;
	private String estado;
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
