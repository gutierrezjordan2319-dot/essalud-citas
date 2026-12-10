package pe.edu.utp.essalud.config;

import java.sql.SQLException;
import java.sql.Statement;
import pe.edu.utp.essalud.util.DatosException;

/** Crea las tablas del modelo fisico (seccion 3.6 del informe) si todavia no existen. */
public final class DatabaseInitializer {

    private static final String SCRIPT = """
        CREATE TABLE IF NOT EXISTS especialidad (
            id_especialidad INT AUTO_INCREMENT PRIMARY KEY,
            nombre VARCHAR(100) NOT NULL UNIQUE,
            descripcion VARCHAR(255)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS medico (
            id_medico INT AUTO_INCREMENT PRIMARY KEY,
            colegiatura VARCHAR(20) NOT NULL UNIQUE,
            nombres VARCHAR(100) NOT NULL,
            apellidos VARCHAR(100) NOT NULL,
            correo VARCHAR(120),
            id_especialidad INT NOT NULL,
            FOREIGN KEY (id_especialidad) REFERENCES especialidad(id_especialidad)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS agenda_medica (
            id_agenda INT AUTO_INCREMENT PRIMARY KEY,
            mes TINYINT NOT NULL,
            anio SMALLINT NOT NULL,
            estado_agenda VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
            id_medico INT NOT NULL,
            id_especialidad INT NOT NULL,
            UNIQUE (id_medico, mes, anio),
            FOREIGN KEY (id_medico) REFERENCES medico(id_medico),
            FOREIGN KEY (id_especialidad) REFERENCES especialidad(id_especialidad)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS turno (
            id_turno INT AUTO_INCREMENT PRIMARY KEY,
            fecha DATE NOT NULL,
            hora_inicio TIME NOT NULL,
            hora_fin TIME NOT NULL,
            disponible BOOLEAN NOT NULL DEFAULT TRUE,
            bloqueado BOOLEAN NOT NULL DEFAULT FALSE,
            ambiente VARCHAR(50),
            id_agenda INT NOT NULL,
            FOREIGN KEY (id_agenda) REFERENCES agenda_medica(id_agenda)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS asegurado (
            id_asegurado INT AUTO_INCREMENT PRIMARY KEY,
            dni CHAR(8) NOT NULL UNIQUE,
            nombres VARCHAR(100) NOT NULL,
            apellidos VARCHAR(100) NOT NULL,
            tipo_afiliacion VARCHAR(50) NOT NULL,
            fecha_nacimiento DATE,
            telefono VARCHAR(15),
            correo VARCHAR(120),
            condicion_vulnerabilidad BOOLEAN NOT NULL DEFAULT FALSE
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS usuario (
            id_usuario INT AUTO_INCREMENT PRIMARY KEY,
            dni CHAR(8) NOT NULL UNIQUE,
            password_hash VARCHAR(200) NOT NULL,
            rol VARCHAR(20) NOT NULL,
            nombre VARCHAR(150) NOT NULL,
            id_asegurado INT NULL,
            id_medico INT NULL,
            FOREIGN KEY (id_asegurado) REFERENCES asegurado(id_asegurado),
            FOREIGN KEY (id_medico) REFERENCES medico(id_medico)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS cita_medica (
            id_cita INT AUTO_INCREMENT PRIMARY KEY,
            fecha_cita DATE NOT NULL,
            estado VARCHAR(20) NOT NULL,
            fecha_registro DATETIME NOT NULL,
            motivo_consulta VARCHAR(255),
            id_asegurado INT NOT NULL,
            id_turno INT NOT NULL,
            FOREIGN KEY (id_asegurado) REFERENCES asegurado(id_asegurado),
            FOREIGN KEY (id_turno) REFERENCES turno(id_turno)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

        CREATE TABLE IF NOT EXISTS notificacion (
            id_notificacion INT AUTO_INCREMENT PRIMARY KEY,
            id_cita INT NULL,
            canal VARCHAR(10) NOT NULL,
            mensaje VARCHAR(500) NOT NULL,
            estado VARCHAR(20) NOT NULL,
            fecha_envio DATETIME NOT NULL,
            FOREIGN KEY (id_cita) REFERENCES cita_medica(id_cita)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """;

    private DatabaseInitializer() { }

    public static void inicializar() {
        try (Statement st = Conexion.get().createStatement()) {
            for (String sentencia : SCRIPT.split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new DatosException(e.getMessage(), e);
        }
    }
}
