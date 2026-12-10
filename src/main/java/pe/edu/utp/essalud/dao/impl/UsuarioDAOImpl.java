package pe.edu.utp.essalud.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import pe.edu.utp.essalud.dao.UsuarioDAO;
import pe.edu.utp.essalud.model.Usuario;

public class UsuarioDAOImpl implements UsuarioDAO {

    private static Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setDni(rs.getString("dni"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(rs.getString("rol"));
        u.setNombre(rs.getString("nombre"));
        int idAsegurado = rs.getInt("id_asegurado");
        u.setIdAsegurado(rs.wasNull() ? null : idAsegurado);
        int idMedico = rs.getInt("id_medico");
        u.setIdMedico(rs.wasNull() ? null : idMedico);
        return u;
    }

    @Override
    public Optional<Usuario> buscarPorDni(String dni) {
        return Jdbc.consultar(
            "SELECT id_usuario, dni, password_hash, rol, nombre, id_asegurado, id_medico FROM usuario WHERE dni = ?",
            UsuarioDAOImpl::mapear, dni).stream().findFirst();
    }

    @Override
    public boolean existePorDni(String dni) {
        return Jdbc.contar("SELECT COUNT(*) FROM usuario WHERE dni = ?", dni) > 0;
    }

    @Override
    public int insertar(Usuario u) {
        return Jdbc.insertar(
            "INSERT INTO usuario (dni, password_hash, rol, nombre, id_asegurado, id_medico) VALUES (?, ?, ?, ?, ?, ?)",
            u.getDni(), u.getPasswordHash(), u.getRol(), u.getNombre(), u.getIdAsegurado(), u.getIdMedico());
    }

    @Override
    public int contar() {
        return Jdbc.contar("SELECT COUNT(*) FROM usuario");
    }
}
