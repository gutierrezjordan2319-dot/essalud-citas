package pe.edu.utp.essalud.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Administra la conexion JDBC a MySQL (XAMPP). Lee los datos de config/db.properties. */
public final class Conexion {
    private static final Properties PROPS = cargar();
    private static Connection conexion;

    private Conexion() { }

    private static Properties cargar() {
        Properties p = new Properties();
        p.setProperty("db.url", "jdbc:mysql://localhost:3306/essalud_citas?createDatabaseIfNotExist=true"
            + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima&characterEncoding=UTF-8");
        p.setProperty("db.user", "root");
        p.setProperty("db.password", "");
        try (FileInputStream in = new FileInputStream("config/db.properties")) {
            p.load(in);
        } catch (IOException e) {
            System.out.println("Aviso: no se encontro config/db.properties, se usan los valores por defecto de XAMPP.");
        }
        return p;
    }

    public static synchronized Connection get() throws SQLException {
        if (conexion == null || conexion.isClosed() || !conexion.isValid(2)) {
            conexion = DriverManager.getConnection(
                PROPS.getProperty("db.url"), PROPS.getProperty("db.user"), PROPS.getProperty("db.password"));
        }
        return conexion;
    }
}
