package pe.edu.senati.citas_recepcion_web.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.senati.citas_recepcion_web.service.RecepcionistaService;

@Controller
@RequestMapping("/recepcionistas")
public class RecepcionistaPaginaController {
	private final RecepcionistaService service;

	public RecepcionistaPaginaController(RecepcionistaService service) {
		this.service = service;
	}

	@GetMapping
	public String lista(@RequestParam(required = false) String turno, Model model) {
		if (turno != null && !turno.isBlank()
				&& !turno.equals("MANANA") && !turno.equals("TARDE")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El turno debe ser MAÑANA o TARDE.");
		}
		model.addAttribute("recepcionistas", service.listar(turno == null || turno.isBlank() ? null : turno));
		model.addAttribute("turno", turno);
		return "recepcionistas/lista";
	}

	@GetMapping("/{id}")
	public String detalle(@PathVariable Long id, Model model) {
		model.addAttribute("x", service.buscar(id));
		model.addAttribute("cuenta", service.cuenta(id)); // reto 4: Thymeleaf recibe la cuenta, sin fetch
		return "recepcionistas/detalle";
	}
}
