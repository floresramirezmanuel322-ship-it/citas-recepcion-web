package pe.edu.senati.citas_recepcion_web.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/** Listener de sesiones: cuenta cuántas sesiones HTTP hay abiertas. */
@WebListener
public class SesionListener implements HttpSessionListener {

	@Override
	public void sessionCreated(HttpSessionEvent evento) {
		contador(evento).incrementAndGet();
	}

	@Override
	public void sessionDestroyed(HttpSessionEvent evento) {
		AtomicInteger sesiones = contador(evento);
		if (sesiones != null) {
			sesiones.updateAndGet(actual -> actual > 0 ? actual - 1 : 0);
		}
	}

	private AtomicInteger contador(HttpSessionEvent evento) {
		var ctx = evento.getSession().getServletContext();
		AtomicInteger sesiones = (AtomicInteger) ctx.getAttribute("sesionesActivas");
		if (sesiones == null) {
			sesiones = new AtomicInteger(0);
			ctx.setAttribute("sesionesActivas", sesiones);
		}
		return sesiones;
	}
}
