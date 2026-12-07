package pe.edu.senati.citas_recepcion_web.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.dao.HibernateDao;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

@Controller
@RequestMapping("/hibernate")
public class HibernatePaginaController {
    private final HibernateDao dao;

    public HibernatePaginaController(HibernateDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String pagina(HttpSession session, HttpServletRequest request,
                         HttpServletResponse response, Model model) throws IOException {
        UsuarioSesion usuario = usuarioAutorizado(session, request, response);
        if (usuario == null) {
            return null;
        }

        Map<String, Object> resumen = dao.resumen();
        List<Fila> filas = List.of(
                new Fila("Consultas SQL", resumen.get("consultasSql"), "Sentencias preparadas ejecutadas por Hibernate."),
                new Fila("Entidades cargadas", resumen.get("entidadesCargadas"), "Entidades leídas desde la base de datos."),
                new Fila("Guardados en caché de segundo nivel", resumen.get("cache2Guardados"), "Elementos incorporados a la caché compartida."),
                new Fila("Aciertos de caché", resumen.get("cache2Aciertos"), "Lecturas resueltas desde la caché de segundo nivel."),
                new Fila("Fallos de caché", resumen.get("cache2Fallos"), "Lecturas que no encontraron el dato en esa caché."));

        model.addAttribute("filas", filas);
        model.addAttribute("primer", dao.primerNivel(1L));
        model.addAttribute("usuarioSesion", usuario);
        return "hibernate";
    }

    @PostMapping("/reiniciar")
    public String reiniciar(HttpSession session, HttpServletRequest request,
                            HttpServletResponse response, RedirectAttributes redirectAttributes) throws IOException {
        if (usuarioAutorizado(session, request, response) == null) {
            return null;
        }
        dao.reiniciar();
        redirectAttributes.addFlashAttribute("mensaje", "Contadores en cero");
        return "redirect:/hibernate";
    }

    private UsuarioSesion usuarioAutorizado(HttpSession session, HttpServletRequest request,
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

    public record Fila(String texto, Object valor, String significado) {
    }
}
