package pe.edu.senati.citas_recepcion_web.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.senati.citas_recepcion_web.dao.RecepcionistaDao;
import pe.edu.senati.citas_recepcion_web.dto.CuentaDTO;
import pe.edu.senati.citas_recepcion_web.modelo.Recepcionista;

@Service
public class RecepcionistaService {
	private final RecepcionistaDao dao;

	public RecepcionistaService(RecepcionistaDao dao) {
		this.dao = dao;
	}

	public List<Recepcionista> listar(String turno) {
		return dao.listar(turno);
	}

	public Recepcionista buscar(Long id) {
		return dao.buscar(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	public CuentaDTO cuenta(Long id) {
		return dao.cuenta(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
