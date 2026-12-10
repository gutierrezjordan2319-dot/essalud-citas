package pe.edu.utp.essalud.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import pe.edu.utp.essalud.dao.AseguradoDAO;
import pe.edu.utp.essalud.model.Asegurado;

public class AseguradoDAOImpl implements AseguradoDAO {

    private static final String BASE =
        "SELECT id_asegurado, dni, nombres, apellidos, tipo_afiliacion, fecha_nacimiento, telefono, correo, "
      + "condicion_vulnerabilidad FROM asegurado ";

    private static Asegurado mapear(ResultSet rs) throws SQLException {
        Asegurado a = new Asegurado();
        a.setIdAsegurado(rs.getInt("id_asegurado"));
        a.setDni(rs.getString("dni"));
        a.setNombres(rs.getString("nombres"));
        a.setApellidos(rs.getString("apellidos"));
        a.setTipoAfiliacion(rs.getString("tipo_afiliacion"));
        a.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        a.setTelefono(rs.getString("telefono"));
        a.setCorreo(rs.getString("correo"));
        a.setCondicionVulnerabilidad(rs.getBoolean("condicion_vulnerabilidad"));
        return a;
    }

    @Override
    public Optional<Asegurado> buscarPorId(int idAsegurado) {
        return Jdbc.consultar(BASE + "WHERE id_asegurado = ?", AseguradoDAOImpl::mapear, idAsegurado)
            .stream().findFirst();
    }

    @Override
    public Optional<Asegurado> buscarPorDni(String dni) {
        return Jdbc.consultar(BASE + "WHERE dni = ?", AseguradoDAOImpl::mapear, dni).stream().findFirst();
    }

    @Override
    public int insertar(Asegurado a) {
        return Jdbc.insertar(
            "INSERT INTO asegurado (dni, nombres, apellidos, tipo_afiliacion, fecha_nacimiento, telefono, correo, "
          + "condicion_vulnerabilidad) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            a.getDni(), a.getNombres(), a.getApellidos(), a.getTipoAfiliacion(), a.getFechaNacimiento(),
            a.getTelefono(), a.getCorreo(), a.isCondicionVulnerabilidad());
    }
}
