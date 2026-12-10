package pe.edu.utp.essalud.model;

public class Medico {

    private Integer idMedico;
    private String colegiatura;
    private String nombres;
    private String apellidos;
    private String correo;
    private Integer idEspecialidad;
    private String especialidad;

    public Integer getIdMedico() { return idMedico; }
    public void setIdMedico(Integer idMedico) { this.idMedico = idMedico; }
    public String getColegiatura() { return colegiatura; }
    public void setColegiatura(String colegiatura) { this.colegiatura = colegiatura; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Integer getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Integer idEspecialidad) { this.idEspecialidad = idEspecialidad; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getNombreCompleto() { return nombres + " " + apellidos; }

    @Override
    public String toString() {
        return idMedico == null ? nombres : getNombreCompleto() + " (" + especialidad + ")";
    }
}
