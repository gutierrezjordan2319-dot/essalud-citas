package pe.edu.utp.essalud.service;

import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.essalud.config.Transaccion;
import pe.edu.utp.essalud.dao.CitaDAO;
import pe.edu.utp.essalud.dao.TurnoDAO;
import pe.edu.utp.essalud.model.CitaMedica;
import pe.edu.utp.essalud.model.Turno;
import pe.edu.utp.essalud.util.ReglaNegocioException;

/** RF-03, RF-05 y RF-06: programar, reprogramar y cancelar citas con reglas de negocio. */
public class CitaService {

    private final CitaDAO citaDAO;
    private final TurnoDAO turnoDAO;
    private final NotificacionService notificacionService;

    public CitaService(CitaDAO citaDAO, TurnoDAO turnoDAO, NotificacionService notificacionService) {
        this.citaDAO = citaDAO;
        this.turnoDAO = turnoDAO;
        this.notificacionService = notificacionService;
    }

    public List<CitaMedica> listarDelAsegurado(int idAsegurado) {
        return citaDAO.listarPorAsegurado(idAsegurado);
    }

    public CitaMedica programar(int idAsegurado, int idTurno, String motivo) {
        Integer idCita = Transaccion.ejecutar(() -> {
            Turno t = turnoDAO.buscarPorId(idTurno)
                .orElseThrow(() -> new ReglaNegocioException("El turno seleccionado no existe."));
            if (t.getFecha().isBefore(LocalDate.now())) {
                throw new ReglaNegocioException("No se puede reservar un turno con fecha pasada.");
            }
            if (citaDAO.existeCitaActivaEnHorario(idAsegurado, t.getFecha(), t.getHoraInicio(), 0)) {
                throw new ReglaNegocioException("Usted ya tiene otra cita en ese mismo día y hora.");
            }
            // Evita la doble reserva: solo uno logra ocupar el turno.
            if (!turnoDAO.ocupar(idTurno)) {
                throw new ReglaNegocioException("El turno ya no está disponible. Elija otro horario.");
            }
            CitaMedica c = new CitaMedica();
            c.setFechaCita(t.getFecha());
            c.setEstado(CitaMedica.PROGRAMADA);
            c.setMotivoConsulta(motivo == null || motivo.isBlank() ? null : motivo.trim());
            c.setIdAsegurado(idAsegurado);
            c.setIdTurno(idTurno);
            return citaDAO.insertar(c);
        });
        return finalizar(idCita, "PROGRAMADA");
    }

    public CitaMedica reprogramar(int idCita, int idAsegurado, int idNuevoTurno) {
        Transaccion.ejecutarSinResultado(() -> {
            CitaMedica c = obtenerPropia(idCita, idAsegurado);
            if (!c.isModificable()) {
                throw new ReglaNegocioException("Esta cita ya no se puede reprogramar.");
            }
            if (c.getIdTurno() == idNuevoTurno) {
                throw new ReglaNegocioException("Seleccione un horario distinto al actual.");
            }
            Turno nuevo = turnoDAO.buscarPorId(idNuevoTurno)
                .orElseThrow(() -> new ReglaNegocioException("El nuevo turno no existe."));
            if (!nuevo.getIdEspecialidad().equals(c.getIdEspecialidad())) {
                throw new ReglaNegocioException("El nuevo turno debe ser de la misma especialidad.");
            }
            if (citaDAO.existeCitaActivaEnHorario(idAsegurado, nuevo.getFecha(), nuevo.getHoraInicio(), idCita)) {
                throw new ReglaNegocioException("Usted ya tiene otra cita en ese mismo día y hora.");
            }
            if (!turnoDAO.ocupar(idNuevoTurno)) {
                throw new ReglaNegocioException("El nuevo turno ya no está disponible. Se conserva su cita original.");
            }
            turnoDAO.liberar(c.getIdTurno());
            citaDAO.reasignarTurno(idCita, idNuevoTurno, nuevo.getFecha(), CitaMedica.REPROGRAMADA);
        });
        return finalizar(idCita, "REPROGRAMADA");
    }

    public CitaMedica cancelar(int idCita, int idAsegurado) {
        Transaccion.ejecutarSinResultado(() -> {
            CitaMedica c = obtenerPropia(idCita, idAsegurado);
            if (!c.isModificable()) {
                throw new ReglaNegocioException("Esta cita ya no se puede cancelar.");
            }
            citaDAO.actualizarEstado(idCita, CitaMedica.CANCELADA);
            turnoDAO.liberar(c.getIdTurno());
        });
        return finalizar(idCita, "CANCELADA");
    }

    private CitaMedica obtenerPropia(int idCita, int idAsegurado) {
        CitaMedica c = citaDAO.buscarPorId(idCita)
            .orElseThrow(() -> new ReglaNegocioException("La cita no existe."));
        if (c.getIdAsegurado() != idAsegurado) {
            throw new ReglaNegocioException("La cita no pertenece al usuario.");
        }
        return c;
    }

    /** Despues de confirmar la transaccion: notifica; la cita queda CONFIRMADA si el aviso se envio. */
    private CitaMedica finalizar(int idCita, String tipo) {
        CitaMedica c = citaDAO.buscarPorId(idCita)
            .orElseThrow(() -> new ReglaNegocioException("La cita no existe."));
        boolean enviado = notificacionService.notificar(c, tipo);
        if (enviado && "PROGRAMADA".equals(tipo)) {
            citaDAO.actualizarEstado(idCita, CitaMedica.CONFIRMADA);
            c.setEstado(CitaMedica.CONFIRMADA);
        }
        return c;
    }
}
