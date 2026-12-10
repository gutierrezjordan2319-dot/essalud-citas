package pe.edu.utp.essalud.dao;

public interface NotificacionDAO {
    void insertar(Integer idCita, String canal, String mensaje, String estado);
}
