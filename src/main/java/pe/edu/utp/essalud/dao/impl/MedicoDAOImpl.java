package pe.edu.utp.essalud.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.dao.MedicoDAO;
import pe.edu.utp.essalud.model.Medico;

public class MedicoDAOImpl implements MedicoDAO {

    private static final String BASE =
        "SELECT m.id_medico, m.colegiatura, m.nombres, m.apellidos, m.correo, m.id_especialidad, "
      + "e.nombre AS especialidad FROM medico m JOIN especialidad e ON e.id_especialidad = m.id_especialidad ";

    private static Medico mapear(ResultSet rs) throws SQLException {
        Medico m = new Medico();
        m.setIdMedico(rs.getInt("id_medico"));
        m.setColegiatura(rs.getString("colegiatura"));
        m.setNombres(rs.getString("nombres"));
        m.setApellidos(rs.getString("apellidos"));
        m.setCorreo(rs.getString("correo"));
        m.setIdEspecialidad(rs.getInt("id_especialidad"));
        m.setEspecialidad(rs.getString("especialidad"));
        return m;
    }

    @Override
    public List<Medico> listar() {
        return Jdbc.consultar(BASE + "ORDER BY e.nombre, m.apellidos", MedicoDAOImpl::mapear);
    }

    @Override
    public Optional<Medico> buscarPorId(int idMedico) {
        return Jdbc.consultar(BASE + "WHERE m.id_medico = ?", MedicoDAOImpl::mapear, idMedico).stream().findFirst();
    }

    @Override
    public int insertar(Medico m) {
        return Jdbc.insertar(
            "INSERT INTO medico (colegiatura, nombres, apellidos, correo, id_especialidad) VALUES (?, ?, ?, ?, ?)",
            m.getColegiatura(), m.getNombres(), m.getApellidos(), m.getCorreo(), m.getIdEspecialidad());
    }
}
