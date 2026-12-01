package pe.edu.senati.citas_recepcion_web.modelo;

import java.time.LocalDate;

public class Cliente {
	private Long id;
	private String nombres;
	private String apellidos;
	private String dni;
	private LocalDate fechaNacimiento;
	private String telefono;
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
