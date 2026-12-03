package pe.edu.senati.citas_recepcion_web.dao;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_recepcion_web.modelo.Recepcionista;
import pe.edu.senati.citas_recepcion_web.dto.CuentaDTO;

@Repository
public class RecepcionistaDao {
    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public List<Recepcionista> listar(String turno) {
        if (turno == null) {
            return em.createQuery("SELECT r FROM Recepcionista r ORDER BY r.apellidos, r.nombres", Recepcionista.class)
                    .getResultList();
        }
        return em.createQuery("SELECT r FROM Recepcionista r WHERE r.turno = :turno ORDER BY r.apellidos, r.nombres",
                        Recepcionista.class)
                .setParameter("turno", turno)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public Optional<Recepcionista> buscar(Long id) {
        return Optional.ofNullable(em.find(Recepcionista.class, id));
    }

    @Transactional(readOnly = true)
    public Optional<CuentaDTO> cuenta(Long id) {
        return Optional.ofNullable(em.find(Recepcionista.class, id))
                .map(x -> new CuentaDTO(
                        x.getUsuario().getId(),
                        x.getUsuario().getEmail(),
                        x.getUsuario().getActivo()
                ));
    }

    @Transactional
    public boolean actualizar(Long id, Recepcionista x) {
        Recepcionista existente = em.find(Recepcionista.class, id);
        if (existente == null) {
            return false;
        }

        existente.setTelefono(x.getTelefono());
        existente.setTurno(x.getTurno());
        em.flush();
        return true;
    }
}
