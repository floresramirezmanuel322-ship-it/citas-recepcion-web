package pe.edu.senati.citas_recepcion_web.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import pe.edu.senati.citas_recepcion_web.comun.Sesion;
import pe.edu.senati.citas_recepcion_web.modelo.UsuarioSesion;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class RecepcionistaPaginaControllerTests {
	@Autowired
	private MockMvc mvc;

	@Test
	void detalleRenderizaCuentaEnServidorSinFetch() throws Exception {
		mvc.perform(get("/recepcionistas/1").session(sesionRecepcionista()))
			.andExpect(status().isOk())
			.andExpect(view().name("recepcionistas/detalle"))
			.andExpect(content().string(containsString("rosa.medina@terapias.pe")))
			.andExpect(content().string(containsString("Activa")))
			.andExpect(content().string(not(containsString("fetch("))));
	}

	@Test
	void recepcionistaInexistenteDevuelve404() throws Exception {
		mvc.perform(get("/recepcionistas/99999").session(sesionRecepcionista()))
			.andExpect(status().isNotFound());
	}

	@Test
	void listadoMuestraAccionesVerYEditar() throws Exception {
		mvc.perform(get("/recepcionistas").session(sesionRecepcionista()))
			.andExpect(status().isOk())
			.andExpect(view().name("recepcionistas/lista"))
			.andExpect(content().string(containsString("Ver")))
			.andExpect(content().string(containsString("/recepcionistas/1")))
			.andExpect(content().string(containsString("Editar")))
			.andExpect(content().string(containsString("/web/recepcionistas/editar?id=1")));
	}

	@Test
	void listadoExigeSesionYLoginTieneAliasRaiz() throws Exception {
		mvc.perform(get("/recepcionistas"))
			.andExpect(status().isFound())
			.andExpect(header().string("Location", "/web/login"));

		mvc.perform(get("/login"))
			.andExpect(status().isFound())
			.andExpect(header().string("Location", "/web/login"));

	}

	private MockHttpSession sesionRecepcionista() {
		MockHttpSession session = new MockHttpSession();
		session.setAttribute(Sesion.USUARIO, new UsuarioSesion(10L, "rosa.medina@terapias.pe", "RECEPCIONISTA"));
		return session;
	}
}
