package pe.edu.utp.essalud.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import pe.edu.utp.essalud.config.Transaccion;
import pe.edu.utp.essalud.dao.AgendaDAO;
import pe.edu.utp.essalud.dao.MedicoDAO;
import pe.edu.utp.essalud.dao.TurnoDAO;
import pe.edu.utp.essalud.model.Medico;
import pe.edu.utp.essalud.model.Turno;
import pe.edu.utp.essalud.util.ReglaNegocioException;

/** RF-07: gestion de la agenda medica (crear, consultar y bloquear turnos). */
public class AgendaService {

    private final AgendaDAO agendaDAO;
    private final TurnoDAO turnoDAO;
    private final MedicoDAO medicoDAO;

    public AgendaService(AgendaDAO agendaDAO, TurnoDAO turnoDAO, MedicoDAO medicoDAO) {
        this.agendaDAO = agendaDAO;
        this.turnoDAO = turnoDAO;
        this.medicoDAO = medicoDAO;
    }

    public List<Medico> listarMedicos() { return medicoDAO.listar(); }

    public List<Turno> listarAgenda(Integer idMedico, LocalDate fecha) {
        return turnoDAO.listarAgenda(idMedico, fecha);
    }

    /** Crea turnos consecutivos de "duracion" minutos entre inicio y fin. Devuelve cuantos creo. */
    public int crearTurnos(int idMedico, LocalDate fecha, LocalTime inicio, LocalTime fin, int duracionMin,
                           String ambiente) {
        if (fecha.isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("No se pueden crear turnos en una fecha pasada.");
        }
        if (!fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La hora de fin debe ser mayor que la hora de inicio.");
        }
        if (duracionMin < 10 || duracionMin > 120) {
            throw new ReglaNegocioException("La duración del turno debe estar entre 10 y 120 minutos.");
        }
        Medico medico = medicoDAO.buscarPorId(idMedico)
            .orElseThrow(() -> new ReglaNegocioException("El médico seleccionado no existe."));
        if (turnoDAO.existeSolape(idMedico, fecha, inicio, fin)) {
            throw new ReglaNegocioException("Existe un conflicto de horarios: el médico ya tiene turnos en ese rango.");
        }
        return Transaccion.ejecutar(() -> {
            int idAgenda = agendaDAO.buscarOCrear(idMedico, medico.getIdEspecialidad(),
                fecha.getMonthValue(), fecha.getYear());
            int creados = 0;
            LocalTime actual = inicio;
            while (!actual.plusMinutes(duracionMin).isAfter(fin) && actual.plusMinutes(duracionMin).isAfter(actual)) {
                Turno t = new Turno();
                t.setFecha(fecha);
                t.setHoraInicio(actual);
                t.setHoraFin(actual.plusMinutes(duracionMin));
                t.setAmbiente(ambiente);
                turnoDAO.insertar(t, idAgenda);
                creados++;
                actual = actual.plusMinutes(duracionMin);
            }
            if (creados == 0) {
                throw new ReglaNegocioException("El rango horario es menor que la duración de un turno.");
            }
            return creados;
        });
    }

    public void bloquear(int idTurno) {
        if (!turnoDAO.bloquear(idTurno)) {
            throw new ReglaNegocioException(
                "No se puede bloquear: el turno ya tiene una cita asignada o ya está bloqueado.");
        }
    }

    public void desbloquear(int idTurno) {
        if (!turnoDAO.desbloquear(idTurno)) {
            throw new ReglaNegocioException("El turno seleccionado no está bloqueado.");
        }
    }
}
