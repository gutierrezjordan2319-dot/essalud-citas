package pe.edu.utp.essalud.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.dao.TurnoDAO;
import pe.edu.utp.essalud.model.Turno;

public class TurnoDAOImpl implements TurnoDAO {

    private static final String BASE =
        "SELECT t.id_turno, t.fecha, t.hora_inicio, t.hora_fin, t.disponible, t.bloqueado, t.ambiente, t.id_agenda, "
      + "m.id_medico, CONCAT(m.nombres, ' ', m.apellidos) AS medico, e.id_especialidad, e.nombre AS especialidad, "
      + "CONCAT(s.nombres, ' ', s.apellidos) AS paciente, COALESCE(s.condicion_vulnerabilidad, FALSE) AS vulnerable "
      + "FROM turno t "
      + "JOIN agenda_medica a ON a.id_agenda = t.id_agenda "
      + "JOIN medico m ON m.id_medico = a.id_medico "
      + "JOIN especialidad e ON e.id_especialidad = m.id_especialidad "
      + "LEFT JOIN cita_medica c ON c.id_turno = t.id_turno AND c.estado <> 'CANCELADA' "
      + "LEFT JOIN asegurado s ON s.id_asegurado = c.id_asegurado ";

    private static Turno mapear(ResultSet rs) throws SQLException {
        Turno t = new Turno();
        t.setIdTurno(rs.getInt("id_turno"));
        t.setFecha(rs.getObject("fecha", LocalDate.class));
        t.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        t.setHoraFin(rs.getObject("hora_fin", LocalTime.class));
        t.setDisponible(rs.getBoolean("disponible"));
        t.setBloqueado(rs.getBoolean("bloqueado"));
        t.setAmbiente(rs.getString("ambiente"));
        t.setIdAgenda(rs.getInt("id_agenda"));
        t.setIdMedico(rs.getInt("id_medico"));
        t.setMedico(rs.getString("medico"));
        t.setIdEspecialidad(rs.getInt("id_especialidad"));
        t.setEspecialidad(rs.getString("especialidad"));
        t.setPaciente(rs.getString("paciente"));
        t.setVulnerable(rs.getBoolean("vulnerable"));
        return t;
    }

    @Override
    public Optional<Turno> buscarPorId(int idTurno) {
        return Jdbc.consultar(BASE + "WHERE t.id_turno = ?", TurnoDAOImpl::mapear, idTurno).stream().findFirst();
    }

    @Override
    public List<Turno> buscarDisponibles(Integer idEspecialidad, Integer idMedico, LocalDate fecha) {
        StringBuilder sql = new StringBuilder(BASE)
            .append("WHERE t.disponible = TRUE AND (t.fecha > ? OR (t.fecha = ? AND t.hora_inicio > ?)) ");
        List<Object> p = new ArrayList<>();
        LocalDate hoy = LocalDate.now();
        p.add(hoy);
        p.add(hoy);
        p.add(LocalTime.now().withNano(0));
        if (idEspecialidad != null) { sql.append("AND e.id_especialidad = ? "); p.add(idEspecialidad); }
        if (idMedico != null)       { sql.append("AND m.id_medico = ? ");       p.add(idMedico); }
        if (fecha != null)          { sql.append("AND t.fecha = ? ");           p.add(fecha); }
        sql.append("ORDER BY t.fecha, t.hora_inicio, medico LIMIT 100");
        return Jdbc.consultar(sql.toString(), TurnoDAOImpl::mapear, p.toArray());
    }

    @Override
    public List<Turno> listarAgenda(Integer idMedico, LocalDate fecha) {
        StringBuilder sql = new StringBuilder(BASE).append("WHERE t.fecha = ? ");
        List<Object> p = new ArrayList<>();
        p.add(fecha);
        if (idMedico != null) { sql.append("AND m.id_medico = ? "); p.add(idMedico); }
        sql.append("ORDER BY m.apellidos, t.hora_inicio");
        return Jdbc.consultar(sql.toString(), TurnoDAOImpl::mapear, p.toArray());
    }

    @Override
    public int insertar(Turno t, int idAgenda) {
        return Jdbc.insertar(
            "INSERT INTO turno (fecha, hora_inicio, hora_fin, disponible, bloqueado, ambiente, id_agenda) "
          + "VALUES (?, ?, ?, TRUE, FALSE, ?, ?)",
            t.getFecha(), t.getHoraInicio(), t.getHoraFin(), t.getAmbiente(), idAgenda);
    }

    @Override
    public boolean existenTurnos(int idMedico, LocalDate fecha) {
        return Jdbc.contar(
            "SELECT COUNT(*) FROM turno t JOIN agenda_medica a ON a.id_agenda = t.id_agenda "
          + "WHERE a.id_medico = ? AND t.fecha = ?", idMedico, fecha) > 0;
    }

    @Override
    public boolean existeSolape(int idMedico, LocalDate fecha, LocalTime inicio, LocalTime fin) {
        return Jdbc.contar(
            "SELECT COUNT(*) FROM turno t JOIN agenda_medica a ON a.id_agenda = t.id_agenda "
          + "WHERE a.id_medico = ? AND t.fecha = ? AND t.hora_inicio < ? AND t.hora_fin > ?",
            idMedico, fecha, fin, inicio) > 0;
    }

    @Override
    public boolean ocupar(int idTurno) {
        // UPDATE condicional: si dos personas reservan a la vez, solo una obtiene "1 fila actualizada".
        return Jdbc.actualizar(
            "UPDATE turno SET disponible = FALSE WHERE id_turno = ? AND disponible = TRUE AND bloqueado = FALSE",
            idTurno) == 1;
    }

    @Override
    public void liberar(int idTurno) {
        Jdbc.actualizar("UPDATE turno SET disponible = TRUE, bloqueado = FALSE WHERE id_turno = ?", idTurno);
    }

    @Override
    public boolean bloquear(int idTurno) {
        return Jdbc.actualizar(
            "UPDATE turno SET disponible = FALSE, bloqueado = TRUE WHERE id_turno = ? AND disponible = TRUE",
            idTurno) == 1;
    }

    @Override
    public boolean desbloquear(int idTurno) {
        return Jdbc.actualizar(
            "UPDATE turno SET disponible = TRUE, bloqueado = FALSE WHERE id_turno = ? AND bloqueado = TRUE",
            idTurno) == 1;
    }
}
