package pe.edu.senati.citas_recepcion_web.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Solo las columnas que necesita el login (una entidad no está obligada a mapear todas). */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private Long id;
    private String email;
    private String password;
    private Long rolId;
    private Boolean activo;

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Long getRolId() { return rolId; }
    public Boolean getActivo() { return activo; }
}