package pe.edu.utp.essalud.dao.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import pe.edu.utp.essalud.config.Conexion;
import pe.edu.utp.essalud.util.DatosException;

/** Metodos auxiliares para ejecutar SQL con PreparedStatement (evita inyeccion SQL). */
final class Jdbc {

    @FunctionalInterface
    interface Mapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private Jdbc() { }

    static <T> List<T> consultar(String sql, Mapper<T> mapper, Object... params) {
        try (PreparedStatement ps = Conexion.get().prepareStatement(sql)) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapper.map(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    static int actualizar(String sql, Object... params) {
        try (PreparedStatement ps = Conexion.get().prepareStatement(sql)) {
            asignar(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    /** Ejecuta un INSERT y devuelve el ID autogenerado. */
    static int insertar(String sql, Object... params) {
        try (PreparedStatement ps = Conexion.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new DatosException("El INSERT no devolvio un ID.", null);
            }
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    static int contar(String sql, Object... params) {
        List<Integer> r = consultar(sql, rs -> rs.getInt(1), params);
        return r.isEmpty() ? 0 : r.get(0);
    }

    private static void asignar(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
