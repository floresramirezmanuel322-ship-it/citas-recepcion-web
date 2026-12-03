package pe.edu.senati.citas_recepcion_web.modelo;

import java.time.LocalDate;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/** Entidad JPA cacheada en segundo nivel: se lee mucho y cambia poco. */
@Entity
@Table(name = "clientes")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Cliente {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 60)
	private String nombres;

	@Column(nullable = false, length = 60)
	private String apellidos;

	@Column(nullable = false, unique = true)
	private String dni;

	@Column(nullable = false)
	private LocalDate fechaNacimiento;

	@Column(length = 15)
	private String telefono;

	@Column(length = 100)
	private String correo;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getNombres() { return nombres; }
	public void setNombres(String nombres) { this.nombres = nombres; }
	public String getApellidos() { return apellidos; }
	public void setApellidos(String apellidos) { this.apellidos = apellidos; }
	public String getDni() { return dni; }
	public void setDni(String dni) { this.dni = dni; }
	public LocalDate getFechaNacimiento() { return fechaNacimiento; }
	public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
	public String getTelefono() { return telefono; }
	public void setTelefono(String telefono) { this.telefono = telefono; }
	public String getCorreo() { return correo; }
	public void setCorreo(String correo) { this.correo = correo; }
}
