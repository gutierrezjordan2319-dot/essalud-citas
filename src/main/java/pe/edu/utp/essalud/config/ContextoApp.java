package pe.edu.utp.essalud.config;

import pe.edu.utp.essalud.dao.*;
import pe.edu.utp.essalud.dao.impl.*;
import pe.edu.utp.essalud.service.*;

/** Ensambla las capas (DAO -> Servicios) y las entrega a los controladores. */
public final class ContextoApp {
    public final EspecialidadDAO especialidadDAO = new EspecialidadDAOImpl();
    public final MedicoDAO medicoDAO = new MedicoDAOImpl();
    public final AseguradoDAO aseguradoDAO = new AseguradoDAOImpl();
    public final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();
    public final AgendaDAO agendaDAO = new AgendaDAOImpl();
    public final TurnoDAO turnoDAO = new TurnoDAOImpl();
    public final CitaDAO citaDAO = new CitaDAOImpl();
    public final NotificacionDAO notificacionDAO = new NotificacionDAOImpl();

    public final NotificacionService notificaciones =
        new NotificacionService(notificacionDAO, aseguradoDAO, new CanalSimulado());
    public final AutenticacionService autenticacion = new AutenticacionService(usuarioDAO, aseguradoDAO);
    public final DisponibilidadService disponibilidad =
        new DisponibilidadService(turnoDAO, especialidadDAO, medicoDAO);
    public final CitaService citas = new CitaService(citaDAO, turnoDAO, notificaciones);
    public final AgendaService agenda = new AgendaService(agendaDAO, turnoDAO, medicoDAO);
}
