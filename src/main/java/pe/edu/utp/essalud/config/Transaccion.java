package pe.edu.utp.essalud.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;
import pe.edu.utp.essalud.util.DatosException;

/** Ejecuta varias operaciones DAO como una sola transaccion (todo o nada). */
public final class Transaccion {

    private Transaccion() { }

    public static <T> T ejecutar(Supplier<T> trabajo) {
        Connection c;
        try {
            c = Conexion.get();
            c.setAutoCommit(false);
        } catch (SQLException e) {
            throw new DatosException("No se pudo iniciar la transaccion: " + e.getMessage(), e);
        }
        try {
            T resultado = trabajo.get();
            c.commit();
            return resultado;
        } catch (RuntimeException e) {
            try { c.rollback(); } catch (SQLException ex) { e.addSuppressed(ex); }
            throw e;
        } catch (SQLException e) {
            try { c.rollback(); } catch (SQLException ex) { e.addSuppressed(ex); }
            throw new DatosException("No se pudo confirmar la transaccion: " + e.getMessage(), e);
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignored) { }
        }
    }

    public static void ejecutarSinResultado(Runnable trabajo) {
        ejecutar(() -> {
            trabajo.run();
            return Boolean.TRUE;
        });
    }
}
