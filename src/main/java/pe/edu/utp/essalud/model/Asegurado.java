package pe.edu.utp.essalud.model;

import java.time.LocalDate;

public class Asegurado {

    private Integer idAsegurado;
    private String dni;
    private String nombres;
    private String apellidos;
    private String tipoAfiliacion;
    private LocalDate fechaNacimiento;
    private String telefono;
    private String correo;
    private boolean condicionVulnerabilidad;

    public Integer getIdAsegurado() { return idAsegurado; }
    public void setIdAsegurado(Integer idAsegurado) { this.idAsegurado = idAsegurado; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTipoAfiliacion() { return tipoAfiliacion; }
    public void setTipoAfiliacion(String tipoAfiliacion) { this.tipoAfiliacion = tipoAfiliacion; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public boolean isCondicionVulnerabilidad() { return condicionVulnerabilidad; }
    public void setCondicionVulnerabilidad(boolean condicionVulnerabilidad) { this.condicionVulnerabilidad = condicionVulnerabilidad; }
}
