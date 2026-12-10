package pe.edu.utp.essalud.model;

public class Usuario {

    private Integer idUsuario;
    private String dni;
    private String passwordHash;
    private String rol;
    private String nombre;
    private Integer idAsegurado;
    private Integer idMedico;

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getIdAsegurado() { return idAsegurado; }
    public void setIdAsegurado(Integer idAsegurado) { this.idAsegurado = idAsegurado; }
    public Integer getIdMedico() { return idMedico; }
    public void setIdMedico(Integer idMedico) { this.idMedico = idMedico; }

    public static final String PACIENTE = "PACIENTE";
    public static final String ADMISION = "ADMISION";
    public static final String MEDICO = "MEDICO";

    public boolean isPaciente() { return PACIENTE.equals(rol); }
    public boolean isAdmision() { return ADMISION.equals(rol); }
    public boolean isMedico() { return MEDICO.equals(rol); }
}
