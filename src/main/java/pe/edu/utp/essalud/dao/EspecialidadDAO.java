package pe.edu.utp.essalud.dao;

import java.util.List;
import pe.edu.utp.essalud.model.Especialidad;

public interface EspecialidadDAO {
    List<Especialidad> listar();
    int insertar(Especialidad e);
    int contar();
}
