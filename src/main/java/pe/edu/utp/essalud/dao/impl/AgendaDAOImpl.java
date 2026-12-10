package pe.edu.utp.essalud.dao.impl;

import java.util.List;
import pe.edu.utp.essalud.dao.AgendaDAO;

public class AgendaDAOImpl implements AgendaDAO {

    private static final String BUSCAR =
        "SELECT id_agenda FROM agenda_medica WHERE id_medico = ? AND mes = ? AND anio = ?";

    @Override
    public int buscarOCrear(int idMedico, int idEspecialidad, int mes, int anio) {
        List<Integer> existente = Jdbc.consultar(BUSCAR, rs -> rs.getInt(1), idMedico, mes, anio);
        if (!existente.isEmpty()) {
            return existente.get(0);
        }
        return Jdbc.insertar(
            "INSERT INTO agenda_medica (mes, anio, estado_agenda, id_medico, id_especialidad) "
          + "VALUES (?, ?, 'ACTIVA', ?, ?)", mes, anio, idMedico, idEspecialidad);
    }
}
