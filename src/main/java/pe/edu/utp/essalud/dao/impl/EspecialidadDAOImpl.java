package pe.edu.utp.essalud.dao.impl;

import java.util.List;
import pe.edu.utp.essalud.dao.EspecialidadDAO;
import pe.edu.utp.essalud.model.Especialidad;

public class EspecialidadDAOImpl implements EspecialidadDAO {

    private static Especialidad mapear(java.sql.ResultSet rs) throws java.sql.SQLException {
        Especialidad e = new Especialidad();
        e.setIdEspecialidad(rs.getInt("id_especialidad"));
        e.setNombre(rs.getString("nombre"));
        e.setDescripcion(rs.getString("descripcion"));
        return e;
    }

    @Override
    public List<Especialidad> listar() {
        return Jdbc.consultar("SELECT id_especialidad, nombre, descripcion FROM especialidad ORDER BY nombre",
            EspecialidadDAOImpl::mapear);
    }

    @Override
    public int insertar(Especialidad e) {
        return Jdbc.insertar("INSERT INTO especialidad (nombre, descripcion) VALUES (?, ?)",
            e.getNombre(), e.getDescripcion());
    }

    @Override
    public int contar() {
        return Jdbc.contar("SELECT COUNT(*) FROM especialidad");
    }
}
