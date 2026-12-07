package pe.edu.senati.citas_recepcion_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginAliasController {
	@GetMapping("/login")
	public String login() {
		return "redirect:/web/login";
	}
}
