package pe.edu.utp.essalud.util;

/** Error tecnico de acceso a la base de datos. */
public class DatosException extends RuntimeException {
    public DatosException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
