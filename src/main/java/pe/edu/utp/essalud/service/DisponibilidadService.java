package pe.edu.utp.essalud.service;

import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.essalud.dao.EspecialidadDAO;
import pe.edu.utp.essalud.dao.MedicoDAO;
import pe.edu.utp.essalud.dao.TurnoDAO;
import pe.edu.utp.essalud.model.Especialidad;
import pe.edu.utp.essalud.model.Medico;
import pe.edu.utp.essalud.model.Turno;

/** RF-02: consulta de disponibilidad filtrando por especialidad, medico y fecha. */
public class DisponibilidadService {

    private final TurnoDAO turnoDAO;
    private final EspecialidadDAO especialidadDAO;
    private final MedicoDAO medicoDAO;

    public DisponibilidadService(TurnoDAO turnoDAO, EspecialidadDAO especialidadDAO, MedicoDAO medicoDAO) {
        this.turnoDAO = turnoDAO;
        this.especialidadDAO = especialidadDAO;
        this.medicoDAO = medicoDAO;
    }

    public List<Turno> consultar(Integer idEspecialidad, Integer idMedico, LocalDate fecha) {
        return turnoDAO.buscarDisponibles(idEspecialidad, idMedico, fecha);
    }

    public List<Especialidad> listarEspecialidades() { return especialidadDAO.listar(); }

    public List<Medico> listarMedicos() { return medicoDAO.listar(); }
}
