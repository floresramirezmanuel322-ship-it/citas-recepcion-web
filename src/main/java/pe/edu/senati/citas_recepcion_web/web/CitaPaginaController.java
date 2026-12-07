package pe.edu.senati.citas_recepcion_web.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.dao.CitaDao;
import pe.edu.senati.citas_recepcion_web.dao.CitaRechazadaException;
import pe.edu.senati.citas_recepcion_web.dao.ClienteDao;
import pe.edu.senati.citas_recepcion_web.dto.CitaDTO;
import pe.edu.senati.citas_recepcion_web.dto.CitaNuevaDTO;
import pe.edu.senati.citas_recepcion_web.dto.ReporteDTO;
import pe.edu.senati.citas_recepcion_web.modelo.Servicio;
import pe.edu.senati.citas_recepcion_web.modelo.Terapista;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

@Controller
@RequestMapping("/citas")
public class CitaPaginaController {

    private final CitaDao dao;
    private final ClienteDao clienteDao;

    @PersistenceContext
    private EntityManager em;

    public CitaPaginaController(CitaDao dao, ClienteDao clienteDao) {
        this.dao = dao;
        this.clienteDao = clienteDao;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String fecha,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }

        LocalDate filtro = LocalDate.now();
        if (fecha != null && !fecha.isBlank()) {
            try {
                filtro = LocalDate.parse(fecha.trim());
            } catch (DateTimeParseException e) {
                model.addAttribute("error", "La fecha debe tener el formato AAAA-MM-DD");
            }
        }

        model.addAttribute("fecha", filtro.toString());
        model.addAttribute("citas", dao.listar(filtro));
        return "citas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }

        model.addAttribute("clientes", clienteDao.listar(null));
        model.addAttribute("terapistas", em.createQuery(
                "SELECT t FROM Terapista t WHERE t.activo = true ORDER BY t.apellidos, t.nombres",
                Terapista.class).getResultList());
        model.addAttribute("servicios", em.createQuery(
                "SELECT s FROM Servicio s ORDER BY s.titulo",
                Servicio.class).getResultList());
        return "citas/nuevo";
    }

    @PostMapping
    public String crear(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long terapistaId,
            @RequestParam(required = false) Long servicioId,
            @RequestParam(required = false) String horaProgramada,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }

        try {
            CitaNuevaDTO datos = validarYConstruir(clienteId, terapistaId, servicioId, horaProgramada);
            CitaDTO creada = dao.crear(datos);
            redirectAttributes.addFlashAttribute("mensaje", "Cita #" + creada.id() + " registrada");
            return "redirect:/citas?fecha=" + creada.horaProgramada().toLocalDate();
        } catch (CitaRechazadaException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", mensajeConflicto(e));
        }
        return "redirect:/citas/nuevo";
    }

    @PostMapping("/{id}/iniciar")
    public String iniciar(
            @PathVariable Long id,
            @RequestParam(required = false) String fecha,
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }

        CitaDTO actual = dao.buscar(id).orElse(null);
        if (actual == null) {
            redirectAttributes.addFlashAttribute("error", "No existe la cita " + id);
        } else if (!"RESERVADA".equals(actual.estado())) {
            redirectAttributes.addFlashAttribute("error",
                    "Solo se puede iniciar si está RESERVADA; está " + actual.estado());
        } else {
            dao.cambiarEstado(id, "EN_ATENCION");
            redirectAttributes.addFlashAttribute("mensaje", "Cita #" + id + " iniciada");
        }

        if (fecha != null && !fecha.isBlank()) {
            return "redirect:/citas?fecha=" + fecha.trim();
        }
        return "redirect:/citas";
    }

    @GetMapping("/reporte")
    public String reporte(
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }

        List<ReporteDTO> filas = dao.reporte();
        long maximo = filas.stream().mapToLong(ReporteDTO::cantidad).max().orElse(1);
        model.addAttribute("filas", filas);
        model.addAttribute("maximo", Math.max(maximo, 1));
        return "citas/reporte";
    }

    private CitaNuevaDTO validarYConstruir(
            Long clienteId,
            Long terapistaId,
            Long servicioId,
            String horaProgramada) {
        if (clienteId == null) {
            throw new IllegalArgumentException("Falta el campo Cliente");
        }
        if (terapistaId == null) {
            throw new IllegalArgumentException("Falta el campo Terapista");
        }
        if (servicioId == null) {
            throw new IllegalArgumentException("Falta el campo Servicio");
        }
        if (horaProgramada == null || horaProgramada.isBlank()) {
            throw new IllegalArgumentException("Falta el campo Fecha y hora");
        }
        LocalDateTime fechaHora;
        try {
            fechaHora = LocalDateTime.parse(horaProgramada.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha y hora inválida");
        }
        if (!fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Fecha y hora: debe ser en el futuro");
        }
        return new CitaNuevaDTO(clienteId, terapistaId, servicioId, fechaHora);
    }

    private String mensajeConflicto(DataIntegrityViolationException e) {
        Throwable causa = e.getMostSpecificCause();
        String detalle = causa == null || causa.getMessage() == null ? "" : causa.getMessage().toLowerCase();
        if (detalle.contains("fk_citas_")) {
            return "No se pudo registrar la cita: cliente, terapista o servicio no existe";
        }
        return "El terapista ya tiene una cita a esa hora";
    }

    private UsuarioSesion usuarioAutorizado(
            HttpSession session,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        Object usuario = session.getAttribute(Sesion.USUARIO);
        if (!(usuario instanceof UsuarioSesion usuarioSesion)) {
            response.sendRedirect(request.getContextPath() + "/web/login");
            return null;
        }
        if (!"RECEPCIONISTA".equals(usuarioSesion.rol())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return usuarioSesion;
    }
}
