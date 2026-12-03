package pe.edu.senati.citas_recepcion_web.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidad de apoyo de solo lectura para las relaciones del módulo. */
@Entity
@Table(name = "terapistas")
public class Terapista {
	@Id
	private Long id;
	private String nombres;
	private String apellidos;
	private Boolean activo;

	public Long getId() { return id; }
	public String getNombres() { return nombres; }
	public String getApellidos() { return apellidos; }
	public Boolean getActivo() { return activo; }
}
