package pe.edu.senati.citas_recepcion_web.dao;

import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {

    @PersistenceContext
    private EntityManager em;

    /** JPQL con "SELECT new": arma un objeto UsuarioLogin con columnas de dos entidades. */
    public Optional<UsuarioLogin> buscarPorEmail(String email) {
        return em.createQuery("""
                SELECT new pe.edu.senati.citas_recepcion_web.modelo.UsuarioLogin(
                    u.id, u.email, u.password, u.activo, r.nombre
                )
                FROM Usuario u, Rol r
                WHERE r.id = u.rolId AND u.email = :email
                """, UsuarioLogin.class)
                .setParameter("email", email)
                .getResultList()
                .stream()
                .findFirst();
    }
}