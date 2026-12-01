package pe.edu.senati.citas_recepcion_web.modelo;

import java.io.Serializable;

/** Lo que se guarda en la sesión HTTP después del login (nunca la contraseña). */
public record UsuarioSesion(Long id, String email, String rol) implements Serializable {
}
