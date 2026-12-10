package pe.edu.utp.essalud.dao;

public interface AgendaDAO {
    /** Devuelve el id de la agenda mensual del medico; si no existe, la crea. */
    int buscarOCrear(int idMedico, int idEspecialidad, int mes, int anio);
}
