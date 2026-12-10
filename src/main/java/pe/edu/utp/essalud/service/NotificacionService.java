package pe.edu.utp.essalud.service;

import pe.edu.utp.essalud.dao.AseguradoDAO;
import pe.edu.utp.essalud.dao.NotificacionDAO;
import pe.edu.utp.essalud.model.Asegurado;
import pe.edu.utp.essalud.model.CitaMedica;
import pe.edu.utp.essalud.util.Fechas;

/** RF-04: confirmacion de la cita. Una falla de notificacion NUNCA cancela la cita. */
public class NotificacionService {

    private final NotificacionDAO notificacionDAO;
    private final AseguradoDAO aseguradoDAO;
    private final CanalNotificacion canal;

    public NotificacionService(NotificacionDAO notificacionDAO, AseguradoDAO aseguradoDAO, CanalNotificacion canal) {
        this.notificacionDAO = notificacionDAO;
        this.aseguradoDAO = aseguradoDAO;
        this.canal = canal;
    }

    /** @return true si la notificacion se envio. */
    public boolean notificar(CitaMedica cita, String tipo) {
        try {
            String mensaje = armarMensaje(cita, tipo);
            Asegurado a = aseguradoDAO.buscarPorId(cita.getIdAsegurado()).orElse(null);
            String nombreCanal;
            String destino;
            if (a != null && a.getCorreo() != null && !a.getCorreo().isBlank()) {
                nombreCanal = "CORREO";
                destino = a.getCorreo();
            } else if (a != null && a.getTelefono() != null && !a.getTelefono().isBlank()) {
                nombreCanal = "SMS";
                destino = a.getTelefono();
            } else {
                notificacionDAO.insertar(cita.getIdCita(), "NINGUNO", mensaje, "FALLIDO");
                return false;
            }
            canal.enviar(nombreCanal, destino, mensaje);
            notificacionDAO.insertar(cita.getIdCita(), nombreCanal, mensaje, "ENVIADO");
            return true;
        } catch (RuntimeException e) {
            System.out.println("No se pudo enviar la notificacion: " + e.getMessage());
            return false;
        }
    }

    private String armarMensaje(CitaMedica c, String tipo) {
        String accion = switch (tipo) {
            case "REPROGRAMADA" -> "ha sido reprogramada";
            case "CANCELADA" -> "ha sido cancelada";
            default -> "ha sido programada";
        };
        return "Su cita de " + c.getEspecialidad() + " con " + c.getMedico() + " " + accion
            + ". Fecha: " + Fechas.fecha(c.getFechaCita()) + ", hora: " + Fechas.hora(c.getHoraInicio())
            + ", ambiente: " + c.getAmbiente() + ".";
    }
}
