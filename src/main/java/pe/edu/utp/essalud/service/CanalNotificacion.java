package pe.edu.utp.essalud.service;

/** Punto de extension: aqui se conectaria un proveedor real de correo o SMS. */
public interface CanalNotificacion {
    void enviar(String canal, String destino, String mensaje);
}
