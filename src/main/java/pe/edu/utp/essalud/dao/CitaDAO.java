package pe.edu.utp.essalud.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.model.CitaMedica;

public interface CitaDAO {
    int insertar(CitaMedica c);
    Optional<CitaMedica> buscarPorId(int idCita);
    List<CitaMedica> listarPorAsegurado(int idAsegurado);
    void actualizarEstado(int idCita, String estado);
    void reasignarTurno(int idCita, int idTurno, LocalDate fechaCita, String estado);
    boolean existeCitaActivaEnHorario(int idAsegurado, LocalDate fecha, LocalTime horaInicio, int excluirIdCita);
}
