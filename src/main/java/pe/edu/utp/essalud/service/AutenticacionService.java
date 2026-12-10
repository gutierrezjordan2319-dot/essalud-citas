package pe.edu.utp.essalud.service;

import java.time.LocalDate;
import pe.edu.utp.essalud.config.Transaccion;
import pe.edu.utp.essalud.dao.AseguradoDAO;
import pe.edu.utp.essalud.dao.UsuarioDAO;
import pe.edu.utp.essalud.model.Asegurado;
import pe.edu.utp.essalud.model.Usuario;
import pe.edu.utp.essalud.util.Fechas;
import pe.edu.utp.essalud.util.ReglaNegocioException;
import pe.edu.utp.essalud.util.Seguridad;

/** RF-01: autenticacion con DNI y contrasena, y registro de nuevos asegurados. */
public class AutenticacionService {

    private final UsuarioDAO usuarioDAO;
    private final AseguradoDAO aseguradoDAO;

    public AutenticacionService(UsuarioDAO usuarioDAO, AseguradoDAO aseguradoDAO) {
        this.usuarioDAO = usuarioDAO;
        this.aseguradoDAO = aseguradoDAO;
    }

    public Usuario autenticar(String dni, String password) {
        if (dni == null || dni.isBlank() || password == null || password.isEmpty()) {
            throw new ReglaNegocioException("Ingrese su DNI y su contraseña.");
        }
        Usuario u = usuarioDAO.buscarPorDni(dni.trim()).orElse(null);
        if (u == null || !Seguridad.verificar(password, u.getPasswordHash())) {
            throw new ReglaNegocioException("DNI o contraseña incorrectos.");
        }
        return u;
    }

    public void registrarAsegurado(String dni, String nombres, String apellidos, String tipoAfiliacion,
                                   String fechaNacimiento, String telefono, String correo,
                                   boolean vulnerable, String password, String confirmacion) {
        if (dni == null || !dni.trim().matches("\\d{8}")) {
            throw new ReglaNegocioException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new ReglaNegocioException("Ingrese sus nombres y apellidos.");
        }
        LocalDate nacimiento = Fechas.parseFecha(fechaNacimiento, "Fecha de nacimiento");
        if (nacimiento.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de nacimiento no puede ser futura.");
        }
        if (correo != null && !correo.isBlank() && !correo.contains("@")) {
            throw new ReglaNegocioException("El correo electrónico no es válido.");
        }
        if (telefono != null && !telefono.isBlank() && !telefono.trim().matches("\\d{6,15}")) {
            throw new ReglaNegocioException("El teléfono debe tener solo dígitos (6 a 15).");
        }
        if (password == null || password.length() < 6) {
            throw new ReglaNegocioException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (!password.equals(confirmacion)) {
            throw new ReglaNegocioException("Las contraseñas no coinciden.");
        }
        String dniLimpio = dni.trim();
        if (usuarioDAO.existePorDni(dniLimpio) || aseguradoDAO.buscarPorDni(dniLimpio).isPresent()) {
            throw new ReglaNegocioException("Ya existe un usuario registrado con ese DNI.");
        }

        Transaccion.ejecutarSinResultado(() -> {
            Asegurado a = new Asegurado();
            a.setDni(dniLimpio);
            a.setNombres(nombres.trim());
            a.setApellidos(apellidos.trim());
            a.setTipoAfiliacion(tipoAfiliacion);
            a.setFechaNacimiento(nacimiento);
            a.setTelefono(telefono == null || telefono.isBlank() ? null : telefono.trim());
            a.setCorreo(correo == null || correo.isBlank() ? null : correo.trim());
            a.setCondicionVulnerabilidad(vulnerable);
            int idAsegurado = aseguradoDAO.insertar(a);

            Usuario u = new Usuario();
            u.setDni(dniLimpio);
            u.setPasswordHash(Seguridad.hash(password));
            u.setRol(Usuario.PACIENTE);
            u.setNombre(nombres.trim() + " " + apellidos.trim());
            u.setIdAsegurado(idAsegurado);
            usuarioDAO.insertar(u);
        });
    }
}
