package pe.edu.senati.citas_recepcion_web.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Una fila de la tabla comprobantes. */
public class Comprobante {

	private Long id;
	private Long citaId;
	private Long clienteId;
	private String tipo;
	private String serie;
	private Integer numero;
	private LocalDateTime fecha;
	private BigDecimal subtotal;
	private BigDecimal igv;
	private BigDecimal total;
	private String estado;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getCitaId() { return citaId; }
	public void setCitaId(Long citaId) { this.citaId = citaId; }
	public Long getClienteId() { return clienteId; }
	public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
	public String getTipo() { return tipo; }
	public void setTipo(String tipo) { this.tipo = tipo; }
	public String getSerie() { return serie; }
	public void setSerie(String serie) { this.serie = serie; }
	public Integer getNumero() { return numero; }
	public void setNumero(Integer numero) { this.numero = numero; }
	public LocalDateTime getFecha() { return fecha; }
	public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
	public BigDecimal getSubtotal() { return subtotal; }
	public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
	public BigDecimal getIgv() { return igv; }
	public void setIgv(BigDecimal igv) { this.igv = igv; }
	public BigDecimal getTotal() { return total; }
	public void setTotal(BigDecimal total) { this.total = total; }
	public String getEstado() { return estado; }
	public void setEstado(String estado) { this.estado = estado; }
}
