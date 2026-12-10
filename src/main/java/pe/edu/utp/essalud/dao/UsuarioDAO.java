package pe.edu.utp.essalud.dao;

import java.util.Optional;
import pe.edu.utp.essalud.model.Usuario;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorDni(String dni);
    boolean existePorDni(String dni);
    int insertar(Usuario u);
    int contar();
}
