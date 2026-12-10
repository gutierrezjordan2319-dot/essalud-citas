package pe.edu.utp.essalud.dao.impl;

import java.time.LocalDateTime;
import pe.edu.utp.essalud.dao.NotificacionDAO;

public class NotificacionDAOImpl implements NotificacionDAO {

    @Override
    public void insertar(Integer idCita, String canal, String mensaje, String estado) {
        Jdbc.actualizar(
            "INSERT INTO notificacion (id_cita, canal, mensaje, estado, fecha_envio) VALUES (?, ?, ?, ?, ?)",
            idCita, canal, mensaje, estado, LocalDateTime.now().withNano(0));
    }
}
