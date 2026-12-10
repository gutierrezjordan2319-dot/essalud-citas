package pe.edu.utp.essalud.service;

/** Simula el envio (lo muestra en la consola) porque el proyecto no tiene un proveedor SMS/correo contratado. */
public class CanalSimulado implements CanalNotificacion {
    @Override
    public void enviar(String canal, String destino, String mensaje) {
        System.out.println("[NOTIFICACION SIMULADA] " + canal + " -> " + destino + ": " + mensaje);
    }
}
