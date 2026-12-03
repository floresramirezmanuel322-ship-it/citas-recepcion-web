package pe.edu.senati.citas_recepcion_web.modelo;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Entidad JPA: una fila de la tabla citas. */
@Entity
@Table(name = "citas")
public class Cita {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false)
	private Cliente cliente;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "terapista_id", nullable = false)
	private Terapista terapista;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "servicio_id", nullable = false)
	private Servicio servicio;

	@Column(name = "hora_programada", nullable = false)
	private LocalDateTime horaProgramada;

	@Column(nullable = false, length = 12)
	private String estado;

	@Column
	private Integer valoracion;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Cliente getCliente() { return cliente; }
	public void setCliente(Cliente cliente) { this.cliente = cliente; }
	public Terapista getTerapista() { return terapista; }
	public void setTerapista(Terapista terapista) { this.terapista = terapista; }
	public Servicio getServicio() { return servicio; }
	public void setServicio(Servicio servicio) { this.servicio = servicio; }
	public LocalDateTime getHoraProgramada() { return horaProgramada; }
	public void setHoraProgramada(LocalDateTime horaProgramada) { this.horaProgramada = horaProgramada; }
	public String getEstado() { return estado; }
	public void setEstado(String estado) { this.estado = estado; }
	public Integer getValoracion() { return valoracion; }
	public void setValoracion(Integer valoracion) { this.valoracion = valoracion; }
}
