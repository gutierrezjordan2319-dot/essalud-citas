package pe.edu.utp.essalud.util;

/** Error de regla de negocio: su mensaje se muestra tal cual al usuario. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
