package pe.edu.senati.citas_recepcion_web.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_recepcion_web.dto.PagoDTO;
import pe.edu.senati.citas_recepcion_web.dto.ResumenDTO;
import pe.edu.senati.citas_recepcion_web.modelo.Comprobante;
import pe.edu.senati.citas_recepcion_web.modelo.Pago;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class ComprobanteDao {

    @PersistenceContext
    private EntityManager em;

    public List<Comprobante> listar(Long clienteId) {
        if (clienteId == null) {
            return em.createQuery("SELECT c FROM Comprobante c ORDER BY c.fecha desc", Comprobante.class)
                     .getResultList();
        }
        return em.createQuery("SELECT c FROM Comprobante c WHERE c.clienteId = :clienteId ORDER BY c.fecha desc", Comprobante.class)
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

    /** join fetch: trae el comprobante y sus pagos en UNA sola consulta. */
    @Transactional(readOnly = true)
    public List<PagoDTO> pagos(Long id) {
        return em.createQuery("select distinct p from Comprobante p left join fetch p.pagos where p.id = :id", Comprobante.class)
                 .setParameter("id", id)
                 .getResultStream()
                 .findFirst()
                 .map(p -> p.getPagos().stream()
                            .map(a -> new PagoDTO(a.getId(), a.getMetodo(), a.getMonto(), a.getFecha(), a.getNroOperacion()))
                            .toList())
                 .orElse(List.of());
    }

    /** cascade = ALL: no se llama a em.persist(hijo); se guarda al guardar el comprobante. */
    @Transactional
    public Optional<PagoDTO> agregarPago(Long id, PagoDTO datos) {
        Comprobante p = em.find(Comprobante.class, id);
        if (p == null) {
            return Optional.empty();
        }
        Pago a = new Pago();
        a.setMetodo(datos.metodo());
        a.setMonto(datos.monto());
        a.setNroOperacion(datos.nroOperacion());
        a.setFecha(datos.fecha() == null ? LocalDateTime.now() : datos.fecha());
        p.agregarPago(a);
        em.flush(); // aquí Hibernate hace el INSERT en pagos
        return Optional.of(new PagoDTO(a.getId(), a.getMetodo(), a.getMonto(), a.getFecha(), a.getNroOperacion()));
    }

    /**
     * Resumen: cada comprobante con cuántos pagos tiene.
     * MAL (N+1): listar y llamar p.getPagos().size() en un for -> 1 consulta + 1 por comprobante.
     * BIEN: una sola consulta HQL con join y count.
     */
    public List<ResumenDTO> resumen() {
        return em.createQuery("""
                select new pe.edu.senati.citas_recepcion_web.dto.ResumenDTO(
                    p.id, concat(p.serie, '-', cast(p.numero as String)), count(a)
                )
                from Comprobante p left join p.pagos a
                group by p.id, p.serie, p.numero
                order by p.serie, p.numero
                """, ResumenDTO.class)
                .getResultList();
    }
}