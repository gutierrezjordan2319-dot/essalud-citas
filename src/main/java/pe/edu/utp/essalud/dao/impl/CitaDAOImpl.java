package pe.edu.utp.essalud.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.dao.CitaDAO;
import pe.edu.utp.essalud.model.CitaMedica;

public class CitaDAOImpl implements CitaDAO {

    private static final String BASE =
        "SELECT c.id_cita, c.fecha_cita, c.estado, c.fecha_registro, c.motivo_consulta, c.id_asegurado, c.id_turno, "
      + "t.hora_inicio, t.ambiente, CONCAT(m.nombres, ' ', m.apellidos) AS medico, e.id_especialidad, "
      + "e.nombre AS especialidad, CONCAT(s.nombres, ' ', s.apellidos) AS paciente, s.dni, "
      + "s.condicion_vulnerabilidad "
      + "FROM cita_medica c "
      + "JOIN turno t ON t.id_turno = c.id_turno "
      + "JOIN agenda_medica a ON a.id_agenda = t.id_agenda "
      + "JOIN medico m ON m.id_medico = a.id_medico "
      + "JOIN especialidad e ON e.id_especialidad = m.id_especialidad "
      + "JOIN asegurado s ON s.id_asegurado = c.id_asegurado ";

    private static CitaMedica mapear(ResultSet rs) throws SQLException {
        CitaMedica c = new CitaMedica();
        c.setIdCita(rs.getInt("id_cita"));
        c.setFechaCita(rs.getObject("fecha_cita", LocalDate.class));
        c.setEstado(rs.getString("estado"));
        c.setFechaRegistro(rs.getObject("fecha_registro", LocalDateTime.class));
        c.setMotivoConsulta(rs.getString("motivo_consulta"));
        c.setIdAsegurado(rs.getInt("id_asegurado"));
        c.setIdTurno(rs.getInt("id_turno"));
        c.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        c.setAmbiente(rs.getString("ambiente"));
        c.setMedico(rs.getString("medico"));
        c.setIdEspecialidad(rs.getInt("id_especialidad"));
        c.setEspecialidad(rs.getString("especialidad"));
        c.setPaciente(rs.getString("paciente"));
        c.setDniPaciente(rs.getString("dni"));
        c.setVulnerable(rs.getBoolean("condicion_vulnerabilidad"));
        return c;
    }

    @Override
    public int insertar(CitaMedica c) {
        return Jdbc.insertar(
            "INSERT INTO cita_medica (fecha_cita, estado, fecha_registro, motivo_consulta, id_asegurado, id_turno) "
          + "VALUES (?, ?, ?, ?, ?, ?)",
            c.getFechaCita(), c.getEstado(), LocalDateTime.now().withNano(0), c.getMotivoConsulta(),
            c.getIdAsegurado(), c.getIdTurno());
    }

    @Override
    public Optional<CitaMedica> buscarPorId(int idCita) {
        return Jdbc.consultar(BASE + "WHERE c.id_cita = ?", CitaDAOImpl::mapear, idCita).stream().findFirst();
    }

    @Override
    public List<CitaMedica> listarPorAsegurado(int idAsegurado) {
        return Jdbc.consultar(BASE + "WHERE c.id_asegurado = ? ORDER BY c.fecha_cita DESC, t.hora_inicio DESC",
            CitaDAOImpl::mapear, idAsegurado);
    }

    @Override
    public void actualizarEstado(int idCita, String estado) {
        Jdbc.actualizar("UPDATE cita_medica SET estado = ? WHERE id_cita = ?", estado, idCita);
    }

    @Override
    public void reasignarTurno(int idCita, int idTurno, LocalDate fechaCita, String estado) {
        Jdbc.actualizar("UPDATE cita_medica SET id_turno = ?, fecha_cita = ?, estado = ? WHERE id_cita = ?",
            idTurno, fechaCita, estado, idCita);
    }

    @Override
    public boolean existeCitaActivaEnHorario(int idAsegurado, LocalDate fecha, LocalTime horaInicio, int excluirIdCita) {
        return Jdbc.contar(
            "SELECT COUNT(*) FROM cita_medica c JOIN turno t ON t.id_turno = c.id_turno "
          + "WHERE c.id_asegurado = ? AND c.estado <> 'CANCELADA' AND t.fecha = ? AND t.hora_inicio = ? "
          + "AND c.id_cita <> ?", idAsegurado, fecha, horaInicio, excluirIdCita) > 0;
    }
}
