package pe.edu.utp.essalud.dao;

import java.util.List;
import java.util.Optional;
import pe.edu.utp.essalud.model.Medico;

public interface MedicoDAO {
    List<Medico> listar();
    Optional<Medico> buscarPorId(int idMedico);
    int insertar(Medico m);
}
