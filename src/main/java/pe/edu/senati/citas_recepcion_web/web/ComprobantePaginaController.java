package pe.edu.senati.citas_recepcion_web.web;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.senati.citas_recepcion_web.dao.ComprobanteDao;
import pe.edu.senati.citas_recepcion_web.dto.ResumenDTO;

/** Páginas de comprobantes con Thymeleaf (Reto 4). */
@Controller
@RequestMapping("/comprobantes")
public class ComprobantePaginaController {

    private final ComprobanteDao dao;

    public ComprobantePaginaController(ComprobanteDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) Long clienteId, Model model) {
        model.addAttribute("comprobantes", dao.listar(clienteId));
        model.addAttribute("clienteId", clienteId);
        return "comprobantes/lista";
    }

    /**
     * Reto 4 · GET /comprobantes/resumen: cada comprobante con su cantidad de pagos, en UNA consulta (sin N+1).
     */
    @GetMapping("/resumen")
    public String resumen(Model model) {
        List<ResumenDTO> filas = dao.resumen();
        model.addAttribute("filas", filas);
        model.addAttribute("total", filas.stream().mapToLong(ResumenDTO::cantidad).sum());
        return "comprobantes/resumen";
    }
}