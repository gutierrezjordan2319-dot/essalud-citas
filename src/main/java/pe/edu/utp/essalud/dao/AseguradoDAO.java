package pe.edu.utp.essalud.dao;

import java.util.Optional;
import pe.edu.utp.essalud.model.Asegurado;

public interface AseguradoDAO {
    Optional<Asegurado> buscarPorId(int idAsegurado);
    Optional<Asegurado> buscarPorDni(String dni);
    int insertar(Asegurado a);
}
