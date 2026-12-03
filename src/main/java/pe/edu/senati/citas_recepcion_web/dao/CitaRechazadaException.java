package pe.edu.senati.citas_recepcion_web.dao;

public class CitaRechazadaException extends RuntimeException {
	private final int status;

	public CitaRechazadaException(int status, String message) {
		super(message);
		this.status = status;
	}

	public int getStatus() {
		return status;
	}
}
