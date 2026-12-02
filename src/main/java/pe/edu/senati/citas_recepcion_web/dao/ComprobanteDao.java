package pe.edu.senati.citas_recepcion_web.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class ComprobanteDao {

    @PersistenceContext
    private EntityManager em;

    public List<Comprobante> listar(Long clienteId) {
        if (clienteId == null) {
            return em.createQuery("SELECT c FROM Comprobante c ORDER BY c.fecha DESC", Comprobante.class)
                     .getResultList();
        }
        return em.createQuery("SELECT c FROM Comprobante c WHERE c.clienteId = :clienteId ORDER BY c.fecha DESC", Comprobante.class)
                 .setParameter("clienteId", clienteId)
                 .getResultList();
    }

    public Optional<Comprobante> buscar(Long id) {
        return Optional.ofNullable(em.find(Comprobante.class, id));
    }

    @Transactional
    public Comprobante crear(Comprobante x) {
        x.setId(null);
        x.setFecha(LocalDateTime.now());
        x.setEstado("EMITIDO");
        em.persist(x);
        em.flush();
        return x;
    }
}