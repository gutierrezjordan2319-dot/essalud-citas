package pe.edu.utp.essalud.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.model.Turno;

public interface TurnoDAO {
    Optional<Turno> buscarPorId(int idTurno);
    List<Turno> buscarDisponibles(Integer idEspecialidad, Integer idMedico, LocalDate fecha);
    List<Turno> listarAgenda(Integer idMedico, LocalDate fecha);
    int insertar(Turno t, int idAgenda);
    boolean existenTurnos(int idMedico, LocalDate fecha);
    boolean existeSolape(int idMedico, LocalDate fecha, LocalTime inicio, LocalTime fin);

    /** Reserva el turno de forma atomica; false si ya estaba ocupado o bloqueado. */
    boolean ocupar(int idTurno);
    void liberar(int idTurno);
    boolean bloquear(int idTurno);
    boolean desbloquear(int idTurno);
}
